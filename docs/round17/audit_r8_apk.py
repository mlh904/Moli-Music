#!/usr/bin/env python3
"""Read-only paired APK/R8 audit; no Gradle, signing, install, or device actions.

Uses the DEX class/method/annotation tables, not a strings-only search. Requires
the Android SDK apkanalyzer/aapt2 binaries to decode Manifest/resources.
"""

import argparse
import hashlib
import json
import re
import struct
import subprocess
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path


def sha(data):
    return hashlib.sha256(data).hexdigest()


class Dex:
    def __init__(self, data):
        self.data = data
        assert data[:4] == b"dex\n", "Not a standard DEX file"
        string_count, string_off, type_count, type_off, proto_count, proto_off = self.u32(56, 6)
        self.strings = []
        for i in range(string_count):
            off = self.u32(string_off + 4 * i)[0]
            _, off = self.uleb(off)
            end = data.index(0, off)
            self.strings.append(data[off:end].decode("utf-8", errors="replace"))
        self.types = [self.strings[self.u32(type_off + 4 * i)[0]] for i in range(type_count)]
        self.protos = []
        for i in range(proto_count):
            _, ret, params_off = self.u32(proto_off + 12 * i, 3)
            count = self.u32(params_off)[0] if params_off else 0
            params = struct.unpack_from("<" + "H" * count, data, params_off + 4) if count else ()
            self.protos.append("(" + "".join(self.types[t] for t in params) + ")" + self.types[ret])
        field_count, field_off = self.u32(80, 2)
        self.fields = []
        for i in range(field_count):
            owner, field_type, name = struct.unpack_from("<HHI", data, field_off + 8 * i)
            self.fields.append((self.types[owner], self.strings[name], self.types[field_type]))
        method_count, method_off, class_count, class_off = self.u32(88, 4)
        self.methods = []
        for i in range(method_count):
            owner, proto, name = struct.unpack_from("<HHI", data, method_off + 8 * i)
            self.methods.append((self.types[owner], self.strings[name], self.protos[proto]))
        self.classes = {}
        for i in range(class_count):
            owner, flags, super_idx, _, _, ann_off, class_data_off, _ = self.u32(class_off + 32 * i, 8)
            class_anns, method_anns, parameter_anns = set(), {}, {}
            method_values, parameter_values = {}, {}
            if ann_off:
                class_ann, fields_size, methods_size, params_size = self.u32(ann_off, 4)
                class_anns = self.annotation_types(class_ann)
                off = ann_off + 16 + fields_size * 8
                for j in range(methods_size):
                    idx, ann = self.u32(off + j * 8, 2)
                    method_anns[idx] = self.annotation_types(ann)
                    method_values[idx] = self.retrofit_annotation_values(ann)
                off += methods_size * 8
                for j in range(params_size):
                    idx, ann = self.u32(off + j * 8, 2)
                    count = self.u32(ann)[0]
                    parameter_anns[idx] = [sorted(self.annotation_types(self.u32(ann + 4 + k * 4)[0])) for k in range(count)]
                    parameter_values[idx] = [self.retrofit_annotation_values(self.u32(ann + 4 + k * 4)[0]) for k in range(count)]
            methods = []
            if class_data_off:
                off = class_data_off
                counts = []
                for _ in range(4):
                    value, off = self.uleb(off)
                    counts.append(value)
                for _ in range(counts[0] + counts[1]):
                    _, off = self.uleb(off)
                    _, off = self.uleb(off)
                for count in counts[2:]:
                    idx = 0
                    for _ in range(count):
                        diff, off = self.uleb(off)
                        method_flags, off = self.uleb(off)
                        _, off = self.uleb(off)
                        idx += diff
                        _, name, proto = self.methods[idx]
                        methods.append({"name": name, "descriptor": proto, "access_flags": method_flags,
                                        "annotations": sorted(method_anns.get(idx, set())),
                                        "parameter_annotations": parameter_anns.get(idx, []),
                                        "retrofit_annotation_values": method_values.get(idx, {}),
                                        "retrofit_parameter_values": parameter_values.get(idx, [])})
            self.classes[self.types[owner]] = {"access_flags": flags,
                "super": self.types[super_idx] if super_idx != 0xFFFFFFFF else None,
                "annotations": sorted(class_anns), "methods": methods}

    def u32(self, off, count=1):
        return struct.unpack_from("<" + "I" * count, self.data, off)

    def uleb(self, off):
        value, shift = 0, 0
        while True:
            byte = self.data[off]
            off += 1
            value |= (byte & 127) << shift
            if byte < 128:
                return value, off
            shift += 7
            assert shift < 35, "Bad ULEB128"

    def annotation_types(self, off):
        if not off:
            return set()
        result = set()
        for i in range(self.u32(off)[0]):
            item = self.u32(off + 4 + 4 * i)[0]
            annotation_type, _ = self.uleb(item + 1)  # Skip visibility byte.
            result.add(self.types[annotation_type])
        return result

    def retrofit_annotation_values(self, off):
        if not off:
            return {}
        result = {}
        for i in range(self.u32(off)[0]):
            item = self.u32(off + 4 + 4 * i)[0]
            annotation_type, _ = self.uleb(item + 1)
            kind = self.types[annotation_type]
            if kind.startswith("Lretrofit2/http/") or kind == "Ldalvik/annotation/Signature;":
                value, _ = self.encoded_annotation(item + 1)
                result[kind] = value
        return result

    def encoded_annotation(self, off):
        annotation_type, off = self.uleb(off)
        count, off = self.uleb(off)
        values = {}
        for _ in range(count):
            name, off = self.uleb(off)
            value, off = self.encoded_value(off)
            values[self.strings[name]] = value
        return {"type": self.types[annotation_type], "elements": values}, off

    def encoded_value(self, off):
        header = self.data[off]
        off += 1
        kind, arg = header & 31, header >> 5
        if kind == 0x1C:  # VALUE_ARRAY
            count, off = self.uleb(off)
            value = []
            for _ in range(count):
                item, off = self.encoded_value(off)
                value.append(item)
        elif kind == 0x1D:  # VALUE_ANNOTATION
            value, off = self.encoded_annotation(off)
        elif kind == 0x1E:  # VALUE_NULL
            value = None
        elif kind == 0x1F:  # VALUE_BOOLEAN
            value = bool(arg)
        else:
            value = int.from_bytes(self.data[off:off + arg + 1], "little")
            off += arg + 1
            if kind == 0x17:
                value = self.strings[value]
            elif kind == 0x18:
                value = self.types[value]
            elif kind in (0x19, 0x1B):
                value = self.fields[value]
            elif kind == 0x1A:
                value = self.methods[value]
            # Preserve primitive value encoding to compare exactly, including
            # float/double bit patterns and signed integer representations.
        return {"kind": kind, "value": value}, off


def dex_classes(apk):
    result, dex = {}, []
    with zipfile.ZipFile(apk) as z:
        for name in sorted(z.namelist()):
            if re.fullmatch(r"classes\d*\.dex", name):
                data = z.read(name)
                parsed = Dex(data)
                assert not result.keys() & parsed.classes.keys(), "Duplicate class definitions"
                result.update(parsed.classes)
                dex.append({"entry": name, "bytes": len(data), "sha256": sha(data), "defined_classes": len(parsed.classes)})
    return result, dex


def tool(binary, *args):
    return subprocess.check_output([str(binary), *map(str, args)], text=True)


def resource_names(dump):
    return set(re.findall(r"resource 0x[0-9a-f]+ ([^\s]+/[^\s]+)", dump))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--normal", type=Path, default=Path("/tmp/moli-round17-normal.apk"))
    parser.add_argument("--shrink", type=Path, default=Path("/tmp/moli-round17-shrink.apk"))
    parser.add_argument("--mapping-dir", type=Path, default=Path("app/build/outputs/mapping/debug"))
    parser.add_argument("--sdk", type=Path, default=Path("/data/workspace/android-sdk"))
    parser.add_argument("--project-root", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--output", type=Path, default=Path("docs/round17/r8-full-audit.json"))
    args = parser.parse_args()
    normal, normal_dex = dex_classes(args.normal)
    shrink, shrink_dex = dex_classes(args.shrink)
    checks = []

    def check(name, passed, **detail):
        checks.append({"name": name, "passed": bool(passed), **detail})

    mapping = {}
    mapping_source = args.mapping_dir / "mapping.prt"
    if mapping_source.exists():
        with zipfile.ZipFile(mapping_source) as z:
            for entry in z.namelist():
                if entry == "METADATA":
                    continue
                for original, target in re.findall(r"^([^ #\n]+) -> ([^:\n]+):$", z.read(entry).decode(), re.M):
                    mapping[original] = target
    else:
        mapping_source = args.mapping_dir / "mapping.txt"
        for original, target in re.findall(r"^([^ #\n]+) -> ([^:\n]+):$", mapping_source.read_text(), re.M):
            mapping[original] = target

    def mapped(desc):
        name = desc[1:-1].replace("/", ".")
        return "L" + mapping.get(name, name).replace(".", "/") + ";"

    def methods_with_annotation(classes, prefix):
        return [(cls, m) for cls, data in classes.items() for m in data["methods"]
                if any(a.startswith(prefix) for a in m["annotations"])]

    bridge_rows = []
    for cls, method in methods_with_annotation(normal, "Landroid/webkit/JavascriptInterface;"):
        target_cls = mapped(cls)
        matches = [m for m in shrink.get(target_cls, {}).get("methods", [])
                   if m["name"] == method["name"] and m["descriptor"] == method["descriptor"]]
        preserved = len(matches) == 1 and "Landroid/webkit/JavascriptInterface;" in matches[0]["annotations"] and matches[0]["access_flags"] & 1
        bridge_rows.append({"class": cls, "target_class": target_cls, "method": method["name"],
                            "descriptor": method["descriptor"], "public_name_signature_annotation_preserved": bool(preserved)})
    check("all_normal_apk_javascript_interfaces_retained", bool(bridge_rows) and all(r["public_name_signature_annotation_preserved"] for r in bridge_rows), methods=bridge_rows)

    serializable = sorted(c for c, d in normal.items() if c.startswith("Lcom/songguomusic/app/") and "Lkotlinx/serialization/Serializable;" in d["annotations"])
    serializers = sorted(c for c in normal if c.startswith("Lcom/songguomusic/app/") and c.endswith("$$serializer;"))
    missing_serializable = [c for c in serializable if mapped(c) not in shrink]
    missing_serializers = [c for c in serializers if mapped(c) not in shrink]
    missing_serialization_methods = []
    serialization_method_count = 0
    for cls in sorted(set(serializable + serializers)):
        for method in normal[cls]["methods"]:
            serialization_method_count += 1
            if not any(m["name"] == method["name"] and m["descriptor"] == method["descriptor"] for m in shrink.get(mapped(cls), {}).get("methods", [])):
                missing_serialization_methods.append({"class": cls, "name": method["name"], "descriptor": method["descriptor"]})
    serializer_entrypoints = [(c, m) for c, data in normal.items() if c.startswith("Lcom/songguomusic/app/")
                             for m in data["methods"] if m["name"] == "serializer" and m["descriptor"].endswith("Lkotlinx/serialization/KSerializer;")]
    missing_entrypoints = [{"class": c, "descriptor": method["descriptor"]} for c, method in serializer_entrypoints
                           if not any(m["name"] == method["name"] and m["descriptor"] == method["descriptor"] for m in shrink.get(mapped(c), {}).get("methods", []))]
    check("app_serializable_and_generated_serializers_retained", bool(serializable) and bool(serializers) and not missing_serializable and not missing_serializers and not missing_serialization_methods and not missing_entrypoints,
          serializable_count=len(serializable), serializer_count=len(serializers), serializable_classes=serializable,
          missing_serializable=missing_serializable, missing_serializers=missing_serializers,
          checked_original_method_count=serialization_method_count, missing_methods=missing_serialization_methods,
          serializer_entrypoint_count=len(serializer_entrypoints), missing_serializer_entrypoints=missing_entrypoints)

    room = sorted(c for c in normal if c.startswith("Lcom/songguomusic/app/data/") and (c.endswith("_Impl;") or c.endswith("/AppDatabase;")))
    room_missing = [c for c in room if mapped(c) not in shrink or not any(m["name"] == "<init>" for m in shrink[mapped(c)]["methods"])]
    check("room_database_and_generated_impl_constructors_retained", bool(room) and not room_missing, classes=room, missing=room_missing)

    retrofit_rows = []
    for cls, method in methods_with_annotation(normal, "Lretrofit2/http/"):
        if not cls.startswith("Lcom/songguomusic/app/"):
            continue
        matches = [m for m in shrink.get(mapped(cls), {}).get("methods", [])
                   if m["name"] == method["name"] and m["descriptor"] == method["descriptor"]]
        annotations = [a for a in method["annotations"] if a.startswith("Lretrofit2/http/")]
        preserved = len(matches) == 1 and set(annotations) <= set(matches[0]["annotations"]) and matches[0]["parameter_annotations"] == method["parameter_annotations"] and matches[0]["retrofit_annotation_values"] == method["retrofit_annotation_values"] and matches[0]["retrofit_parameter_values"] == method["retrofit_parameter_values"]
        retrofit_rows.append({"class": cls, "method": method["name"], "descriptor": method["descriptor"],
                              "http_annotations": annotations, "signature_and_annotation_types_preserved": preserved,
                              "http_parameter_and_generic_signature_values": method["retrofit_annotation_values"],
                              "parameter_values": method["retrofit_parameter_values"]})
    check("retrofit_app_method_signature_and_annotation_types_retained", bool(retrofit_rows) and all(r["signature_and_annotation_types_preserved"] for r in retrofit_rows),
          method_count=len(retrofit_rows), methods=retrofit_rows,
          scope="Checks HTTP and parameter annotation types, values and placement, method descriptor and generic Signature values; does not prove server responses.")

    apkanalyzer = args.sdk / "cmdline-tools/latest/bin/apkanalyzer"
    aapt2 = args.sdk / "build-tools/36.0.0/aapt2"
    manifests = [tool(apkanalyzer, "manifest", "print", p) for p in (args.normal, args.shrink)]
    ns = "{http://schemas.android.com/apk/res/android}"

    def manifest_summary(body):
        root = ET.fromstring(body)
        app = root.find("application")
        components = []
        for e in [app, *app]:
            if e.tag in {"application", "activity", "activity-alias", "service", "provider", "receiver"}:
                components.append({"tag": e.tag, "name": e.attrib.get(ns + "name"),
                    "exported": e.attrib.get(ns + "exported"), "process": e.attrib.get(ns + "process"),
                    "authorities": e.attrib.get(ns + "authorities"),
                    "metadata": [dict(m.attrib) for m in e.findall("meta-data")]})
        return {"package": root.attrib["package"], "versionCode": root.attrib[ns + "versionCode"],
                "versionName": root.attrib[ns + "versionName"], "debuggable": app.attrib[ns + "debuggable"],
                "appComponentFactory": app.attrib.get(ns + "appComponentFactory"),
                "components": components}

    normal_manifest, shrink_manifest = map(manifest_summary, manifests)
    # Numeric resource IDs can legitimately differ after resource optimization.
    def without_resource_metadata(summary):
        result = json.loads(json.dumps(summary))
        for c in result["components"]:
            for m in c["metadata"]:
                m.pop(ns + "resource", None)
        return result

    missing_components = []
    for c in shrink_manifest["components"]:
        name = c["name"]
        if name and "L" + name.replace(".", "/") + ";" not in shrink:
            missing_components.append(name)
    factory = shrink_manifest["appComponentFactory"]
    if factory and "L" + factory.replace(".", "/") + ";" not in shrink:
        missing_components.append(factory)
    check("manifest_identity_components_and_startup_metadata_retained", manifests[0] == manifests[1] and without_resource_metadata(normal_manifest) == without_resource_metadata(shrink_manifest) and not missing_components,
          manifest=shrink_manifest, missing_component_classes=missing_components,
          decoded_manifest_exactly_equal=manifests[0] == manifests[1],
          scope="Complete decoded XML equality, including intent filters and resource IDs; component and AppComponentFactory definitions also checked in DEX.")
    startup_names = [m[ns + "name"] for c in shrink_manifest["components"] for m in c["metadata"] if m.get(ns + "value") == "androidx.startup"]
    missing_startup = [n for n in startup_names if "L" + n.replace(".", "/") + ";" not in shrink]
    check("startup_initializer_classes_present", bool(startup_names) and not missing_startup, classes=startup_names, missing=missing_startup)

    normal_resources, shrink_resources = [resource_names(tool(aapt2, "dump", "resources", p)) for p in (args.normal, args.shrink)]
    required_resources = sorted(n for n in normal_resources if n.split(":", 1)[-1].startswith(("mipmap/", "xml/", "style/Theme.SongguoMusic", "drawable/soft_liquid_", "drawable/netease", "drawable/qq_", "drawable/kugou", "drawable/qishui", "drawable/local_music", "drawable/ic_notification")))
    missing_required = sorted(set(required_resources) - shrink_resources)
    check("launcher_config_provider_theme_soft_liquid_source_notification_resources_present", bool(required_resources) and not missing_required,
          required_resources=required_resources, missing=missing_required,
          normal_named_resource_count=len(normal_resources), shrink_named_resource_count=len(shrink_resources),
          removed_named_resources=sorted(normal_resources - shrink_resources))
    source_resources = set()
    for path in (args.project_root / "app/src/main/res").rglob("*"):
        if not path.is_file():
            continue
        resource_type = path.parent.name.split("-", 1)[0]
        if resource_type == "values":
            for node in ET.parse(path).getroot():
                if node.get("name"):
                    source_resources.add((node.get("type") if node.tag == "item" else node.tag) + "/" + node.get("name"))
        else:
            source_resources.add(resource_type + "/" + path.stem)
    check("every_project_source_resource_name_present_in_both_apks", bool(source_resources) and source_resources <= normal_resources and source_resources <= shrink_resources,
          source_name_count=len(source_resources), source_names=sorted(source_resources),
          missing_normal=sorted(source_resources - normal_resources), missing_shrink=sorted(source_resources - shrink_resources))

    with zipfile.ZipFile(args.normal) as a, zipfile.ZipFile(args.shrink) as b:
        a_names, b_names = set(a.namelist()), set(b.namelist())
        for label, predicate in [
            ("all_assets", lambda n: n.startswith("assets/")),
            ("native_libraries", lambda n: n.startswith("lib/") and n.endswith(".so")),
            ("opencc_dictionary_and_nlp_data", lambda n: n.startswith(("data/dictionary/", "nlp/"))),
            ("java_service_descriptors", lambda n: n.startswith("META-INF/services/")),
        ]:
            paths = sorted(n for n in a_names if predicate(n) and not n.endswith("/"))
            changed = [n for n in paths if n not in b_names or a.read(n) != b.read(n)]
            check(label + "_byte_identical", bool(paths) and not changed, entry_count=len(paths), bytes=sum(a.getinfo(n).file_size for n in paths),
                  changed_or_missing=changed, entries=[{"path": n, "sha256": sha(a.read(n))} for n in paths])
        common_res = sorted(n for n in a_names & b_names if n.startswith("res/") and not n.endswith("/"))
        changed_res = [n for n in common_res if a.read(n) != b.read(n)]
        check("all_common_compiled_resource_files_byte_identical", bool(common_res) and not changed_res,
              entry_count=len(common_res), changed=changed_res,
              removed_library_resource_files=sorted(n for n in a_names - b_names if n.startswith("res/")))

    prefix_keep = {}
    for prefix in ("Lcom/github/houbb/opencc4j/", "Lcom/github/houbb/heaven/", "Lcom/kyant/backdrop/", "Lcom/kyant/shapes/"):
        classes = sorted(c for c in normal if c.startswith(prefix))
        missing = [c for c in classes if mapped(c) not in shrink]
        prefix_keep[prefix] = {"normal_count": len(classes), "missing": missing}
    check("opencc_and_glass_library_classes_retained", all(v["normal_count"] and not v["missing"] for v in prefix_keep.values()), prefixes=prefix_keep)

    seeds = (args.mapping_dir / "seeds.txt").read_text().splitlines()
    seed_classes = set(line for line in seeds if ": " not in line)
    seed_bridge_missing = []
    for cls, method in methods_with_annotation(normal, "Landroid/webkit/JavascriptInterface;"):
        name = cls[1:-1].replace("/", ".")
        pattern = re.compile(r"^" + re.escape(name) + r": .*\b" + re.escape(method["name"]) + r"\(")
        if not any(pattern.search(line) for line in seeds):
            seed_bridge_missing.append(name + "." + method["name"])
    critical = set(serializable + serializers + room + [r["class"] for r in bridge_rows])
    critical_names = {c[1:-1].replace("/", ".") for c in critical}
    missing_seed_classes = sorted(critical_names - seed_classes)
    usage = (args.mapping_dir / "usage.txt").read_text().splitlines()
    completely_removed_classes = {line for line in usage if line and not line.startswith(" ") and not line.endswith(":")}
    critical_removed = sorted(critical_names & completely_removed_classes)
    check("seeds_cover_critical_classes_and_js_methods_usage_removes_none_whole", not missing_seed_classes and not seed_bridge_missing and not critical_removed,
          critical_class_count=len(critical_names), missing_seed_classes=missing_seed_classes,
          missing_js_method_seeds=seed_bridge_missing, completely_removed_critical_classes=critical_removed,
          usage_whole_removed_class_count=len(completely_removed_classes),
          interpretation="A usage.txt class header ending ':' lists removed members, not removal of the whole class. DEX definitions remain the primary retention evidence.")

    outputs = []
    for path in [*sorted(args.mapping_dir.glob("*.txt")), mapping_source]:
        outputs.append({"path": str(path), "bytes": path.stat().st_size, "sha256": sha(path.read_bytes())})
    configuration = (args.mapping_dir / "configuration.txt").read_text()
    resource_report = (args.mapping_dir / "resources.txt").read_text().splitlines()
    reachable_names = {match.group(1) + "/" + match.group(2) for line in resource_report
                       if (match := re.match(r"([^:]+):([^:]+):\d+ reachable", line))}
    source_without_reachability = sorted(n for n in source_resources if n.replace(".", "_") not in reachable_names)
    check("resource_shrinker_report_marks_every_project_resource_reachable", not source_without_reachability,
          source_name_count=len(source_resources), missing_reachability=source_without_reachability)
    required_rule_markers = ["@android.webkit.JavascriptInterface <methods>;", "com.songguomusic.app.**$$serializer", "@kotlinx.serialization.Serializable class com.songguomusic.app.**", "com.songguomusic.app.data.**_Impl", "com.github.houbb.opencc4j.**", "com.github.houbb.heaven.**", "com.kyant.backdrop.**", "com.kyant.shapes.**", "-if interface * { @retrofit2.http.*"]
    missing_markers = [r for r in required_rule_markers if r not in configuration]
    check("merged_r8_configuration_contains_project_and_retrofit_consumer_rules", not missing_markers, missing_markers=missing_markers)
    live_renames = {a: b for a, b in mapping.items() if a != b and not b.startswith("R8$$REMOVED$$CLASS$$")}
    result = {"audit_kind": "read-only static paired APK and full-app R8-output audit", "device_execution": "未测得",
              "recommend_default_debug_shrink": False,
              "recommendation": "Keep song.debugShrink=false by default; retain explicit opt-in for device regression validation. Static passes do not establish runtime equivalence.",
              "apk": [{"path": str(p), "bytes": p.stat().st_size, "sha256": sha(p.read_bytes()), "dex": dex} for p, dex in [(args.normal, normal_dex), (args.shrink, shrink_dex)]],
              "defined_classes": {"normal": len(normal), "shrink": len(shrink)},
              "r8_outputs": outputs, "mapping_class_count": len(mapping), "live_class_renames": live_renames,
              "debug_log_rule": {"applies_to_shrink_debug": "-assumenosideeffects class android.util.Log" in configuration,
                                 "methods": ["android.util.Log.v", "android.util.Log.d"],
                                 "effect": "Existing shared rules permit removal of verbose/debug logging in opt-in shrink Debug as well as release."},
              "all_static_checks_passed": all(c["passed"] for c in checks), "checks": checks,
              "limits": ["No APK build, signing, install, launch, login, playback, Room database open/migration, JSON round trip, WebView callback, shader run, crash export, or device frame measurement was performed by this script.",
                         "Retained class/method/annotation/resource presence and paired byte identity prove artifact retention only, not dynamic behavior or absence of optimizer bugs.",
                         "Mapping/usage/seeds describe optimizer decisions; an absent usage class is not automatically a functional regression because inlining and dead-code elimination are expected."]}
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n")
    print(json.dumps({"output": str(args.output), "all_static_checks_passed": result["all_static_checks_passed"],
                      "checks": [{"name": c["name"], "passed": c["passed"]} for c in checks]}, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
