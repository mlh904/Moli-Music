#!/usr/bin/env python3
"""Read-only APK ZIP/DEX audit. Never invokes Gradle, modifies or repacks an APK."""
import argparse
import collections
import hashlib
import json
import struct
import zlib
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def category(name):
    lower = name.lower()
    if lower.endswith('.dex'):
        return 'dex'
    if name.startswith('lib/'):
        return 'native'
    if name == 'resources.arsc':
        return 'resource_table'
    if lower.endswith(('.ttf', '.otf', '.woff', '.woff2')):
        return 'fonts'
    if lower.endswith(('.png', '.webp', '.jpg', '.jpeg', '.gif', '.avif')):
        return 'images'
    if name.startswith(('nlp/', 'data/dictionary/')):
        return 'conversion_and_nlp_dictionaries'
    if name.startswith('assets/'):
        return 'other_assets'
    if name.startswith('res/'):
        return 'other_android_resources'
    return 'manifest_metadata_and_other'


def class_counts(data):
    strings_count, strings_offset, types_count, types_offset = struct.unpack_from('<4I', data, 56)
    string_offsets = struct.unpack_from(f'<{strings_count}I', data, strings_offset)
    def string(index):
        offset = string_offsets[index]
        while data[offset] & 128:
            offset += 1
        offset += 1
        return data[offset:data.find(b'\0', offset)].decode('utf-8', 'replace')
    types = [string(index) for index in struct.unpack_from(f'<{types_count}I', data, types_offset)]
    count, offset = struct.unpack_from('<2I', data, 96)
    names = [types[struct.unpack_from('<I', data, offset + index * 32)[0]] for index in range(count)]
    groups = collections.Counter('/'.join(name.lstrip('L').split('/')[:3]) for name in names)
    return count, groups


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('apk', type=Path)
    ap.add_argument('--output', type=Path)
    ap.add_argument('--estimate-round16', action='store_true', help='Use existing isolated cached dependency DEX to estimate this round; no build')
    args = ap.parse_args()
    data = args.apk.read_bytes()
    archive = zipfile.ZipFile(args.apk)
    groups = {key: dict(entries=0, uncompressed_bytes=0, zip_payload_bytes=0) for key in (
        'dex', 'native', 'resource_table', 'fonts', 'images', 'conversion_and_nlp_dictionaries',
        'other_assets', 'other_android_resources', 'manifest_metadata_and_other')}
    entries, ranges, packages, dex = [], [], collections.Counter(), []
    for entry in archive.infolist():
        group = groups[category(entry.filename)]
        group['entries'] += 1
        group['uncompressed_bytes'] += entry.file_size
        group['zip_payload_bytes'] += entry.compress_size
        entries.append(dict(name=entry.filename, uncompressed_bytes=entry.file_size, zip_payload_bytes=entry.compress_size))
        name_length, extra_length = struct.unpack_from('<HH', data, entry.header_offset + 26)
        start = entry.header_offset + 30 + name_length + extra_length
        ranges.append((entry.header_offset, start + entry.compress_size, entry.filename))
        if entry.filename.endswith('.dex'):
            count, counts = class_counts(archive.read(entry))
            packages.update(counts)
            dex.append(dict(name=entry.filename, classes=count, uncompressed_bytes=entry.file_size, zip_payload_bytes=entry.compress_size))
    gaps, previous_end = [], 0
    for start, end, name in sorted(ranges):
        if start > previous_end:
            gaps.append(dict(bytes=start - previous_end, before_entry=name))
        previous_end = end
    payload = sum(e['zip_payload_bytes'] for e in entries)
    result = dict(
        apk=str(args.apk), bytes=len(data), sha256=hashlib.sha256(data).hexdigest(),
        zip_entries=len(entries), categories=groups, zip_payload_bytes=payload,
        physical_bytes_outside_entry_payload=len(data) - payload,
        gaps_between_live_entries_bytes=sum(g['bytes'] for g in gaps),
        largest_gaps=sorted(gaps, key=lambda g: g['bytes'], reverse=True)[:15],
        signing_or_trailing_local_area_bytes=archive.start_dir - previous_end,
        largest_entries=sorted(entries, key=lambda e: e['zip_payload_bytes'], reverse=True)[:25],
        dex=sorted(dex, key=lambda e: e['zip_payload_bytes'], reverse=True),
        largest_dex_packages_by_class_count=packages.most_common(15),
        native_entries=[e for e in entries if e['name'].startswith('lib/')],
        notes=[
            'ZIP payload is the compressed entry size; native libraries, PNG/WebP and resources.arsc are STORED in this baseline.',
            'Gaps include incremental packaging free areas and alignment; they are not dependency/feature bytes and not guaranteed savings.',
            'Entry/package counts cannot predict merged DEX compression exactly.',
        ])
    if args.estimate_round16:
        dependencies = []
        transforms = ROOT / '.codex-work/cache/gradle-user/caches/9.7.1/transforms'
        for name in ['material-icons-extended-release-runtime', 'ui-tooling-runtime', 'ui-tooling-data-runtime', 'ui-tooling-preview-runtime']:
            matches = list(transforms.glob(f'*/transformed/{name}/{name}_dex/classes.dex'))
            assert len(matches) == 1, (name, matches)
            raw = matches[0].read_bytes()
            compressed = zlib.compressobj(6, zlib.DEFLATED, -15)
            size = len(compressed.compress(raw) + compressed.flush())
            dependencies.append(dict(artifact=name, isolated_dex_bytes=len(raw), raw_deflate_level6_bytes=size))
        dictionary = archive.getinfo('nlp/word_freq_dict.txt').compress_size
        image = json.loads((ROOT / 'docs/round16/lossless-webp.json').read_text())
        replacements = 32768  # conservative budget for 28 cached source vectors + builder + notice
        stable = sum(d['raw_deflate_level6_bytes'] for d in dependencies) + dictionary + image['saved_bytes'] - replacements
        after = len(data) - stable
        result['round16_estimate'] = dict(
            status='estimate_only_pending_outer_assembleDebug_measurement', removed_dependency_dex=dependencies,
            removed_dictionary_zip_bytes=dictionary, exact_lossless_image_saving_bytes=image['saved_bytes'],
            replacement_vectors_and_notice_budget_bytes=replacements,
            stable_saving_estimate_bytes=stable, after_estimate_bytes=after,
            saving_estimate_percent=100 * stable / len(data),
            with_possible_5_5MB_incremental_gap_recovery_estimate_bytes=after - 5500000,
            with_possible_5_5MB_incremental_gap_recovery_saving_percent=100 * (stable + 5500000) / len(data),
            estimate_limits='Isolated library DEX compression is not identical to merged APK DEX. New pager/dead-code edits, ZIP reuse, compression, alignment and signing overhead can change the result. Gap recovery is optional packaging behavior, not a claimed code deletion.',
            half_target_bytes=len(data) // 2, half_target_met=False,
        )
    output = json.dumps(result, ensure_ascii=False, indent=2) + '\n'
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(output)
    else:
        print(output, end='')


if __name__ == '__main__':
    main()
