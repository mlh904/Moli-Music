#!/usr/bin/env python3
"""Reproduce/verify the exact used Material Icons 1.7.8 geometry, offline.

The cached upstream AAR's classes.jar is an input, never a generated build dependency.
No decompiler or network is needed: javap exposes the original PathBuilder commands.
"""
import argparse
import hashlib
import json
import re
import subprocess
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PREFIX = 'androidx/compose/material/icons/'
COMMANDS = {
    'moveTo': 'M', 'moveToRelative': 'm', 'lineTo': 'L', 'lineToRelative': 'l',
    'horizontalLineTo': 'H', 'horizontalLineToRelative': 'h',
    'verticalLineTo': 'V', 'verticalLineToRelative': 'v',
    'curveTo': 'C', 'curveToRelative': 'c', 'reflectiveCurveTo': 'S',
    'reflectiveCurveToRelative': 's', 'quadTo': 'Q', 'quadToRelative': 'q',
    'reflectiveQuadTo': 'T', 'reflectiveQuadToRelative': 't', 'close': 'Z',
}


def used_icons():
    # Include every source set/module; explicit imports also catch aliases.
    sources = [p for p in ROOT.glob('*/src/**/*.kt') if '/build/' not in str(p)]
    text = '\n'.join(p.read_text() for p in sources)
    used = set(re.findall(r'Icons\.((?:AutoMirrored\.)?(?:Filled|Rounded|Outlined|Sharp|TwoTone)\.\w+)', text))
    for dotted in re.findall(r'^import androidx\.compose\.material\.icons\.([\w.]+)', text, re.M):
        if dotted.endswith(('.', '.*')) or '.' not in dotted:
            continue
        parts = dotted.split('.')
        if parts[0] == 'automirrored':
            used.add('AutoMirrored.' + parts[1].title() + '.' + parts[2])
        elif parts[0] in ('filled', 'rounded', 'outlined', 'sharp', 'twotone'):
            used.add(parts[0].title() + '.' + parts[1])
    return sorted(used)


def class_name(icon):
    parts = icon.split('.')
    return PREFIX + '/'.join([p.lower() for p in parts[:-1]] + [parts[-1] + 'Kt'])


def geometry(jar, icon):
    output = subprocess.check_output(['javap', '-c', '-p', '-classpath', str(jar), class_name(icon).replace('/', '.')], text=True)
    instructions = [m.group(1) for m in re.finditer(r'^\s*\d+: (.*)$', output, re.M)]
    paths, arguments = [], []
    for ins in instructions:
        if 'PathBuilder."<init>"' in ins:
            paths.append([])
        # Each upstream command loads its receiver then literal float arguments.
        if re.match(r'aload(?:_\d|\s)', ins):
            arguments = []
        match = re.search(r'// float (-?[\d.Ee+-]+)f$', ins)
        if match:
            arguments.append(match.group(1))
        match = re.match(r'fconst_([012])$', ins)
        if match:
            arguments.append(match.group(1) + '.0')
        match = re.search(r'PathBuilder\.(\w+):\(([^)]*)\)', ins)
        if match and match.group(1) not in ('getNodes',):
            name, signature = match.groups()
            assert name in COMMANDS, (icon, name)
            assert signature == 'F' * len(arguments), (icon, name, signature, arguments)
            paths[-1].append(COMMANDS[name] + ' '.join(arguments))
            arguments = []
    assert paths and all(paths), (icon, paths)
    assert output.count('VectorKt.getDefaultFillType') == len(paths), icon
    assert 'getBlack-0d7_KjU' in output and 'getButt-KaPHkGw' in output and 'getBevel-LxFBmk8' in output, icon
    # Ensure the generated builder dimensions and mirroring match upstream.
    assert '// String ' + icon in output, icon
    header = instructions[:instructions.index(next(i for i in instructions if 'ImageVector$Builder."<init>"' in i))]
    assert sum('// float 24.0f' in i for i in header) == 4, icon
    mirror = 'AutoMirrored.' in icon
    assert ('iconst_1' if mirror else 'iconst_0') == header[8], (icon, header[:12])
    return [''.join(path) for path in paths]


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--jar', type=Path, required=True)
    ap.add_argument('--core-jar', type=Path, required=True)
    ap.add_argument('--write', action='store_true', help='Regenerate source and manifest; default verifies them')
    args = ap.parse_args()
    core = set(zipfile.ZipFile(args.core_jar).namelist())
    extended = set(zipfile.ZipFile(args.jar).namelist())
    used = used_icons()
    extracted = {}
    for icon in used:
        name = class_name(icon) + '.class'
        if name not in core:
            assert name in extended, (icon, 'not found in pinned upstream artifacts')
            extracted[icon] = geometry(args.jar, icon)
    generated = {}
    for group in sorted(set(i.rsplit('.', 1)[0] for i in extracted)):
        package = 'androidx.compose.material.icons.' + group.lower()
        lines = [
            '// Copyright 2018 The Android Open Source Project',
            '// SPDX-License-Identifier: Apache-2.0',
            '// Used icon subset from material-icons-extended 1.7.8; exact upstream path coordinates.',
            '// Reproduce/verify with docs/round16/extract-material-icons.py. See assets/licenses/material-icons-NOTICE.txt.',
            f'package {package}', '',
            'import androidx.compose.material.icons.Icons',
            'import androidx.compose.ui.graphics.vector.ImageVector',
            'import com.songguomusic.app.ui.icons.materialIcon', '',
        ]
        for icon, path in extracted.items():
            if icon.rsplit('.', 1)[0] != group:
                continue
            name = icon.rsplit('.', 1)[1]
            lines += [f'val Icons.{icon}: ImageVector get() = cached{name}',
                      f'private val cached{name}: ImageVector by lazy {{',
                      f'    materialIcon("{icon}", {str(icon.startswith("AutoMirrored.")).lower()}, ' + ', '.join(json.dumps(p) for p in path) + ')' , '}', '']
        target = ROOT / 'app/src/main/java/androidx/compose/material/icons' / group.lower().replace('.', '/') / 'UsedMaterialIcons.kt'
        generated[target] = '\n'.join(lines)
    data = {
        'upstream': 'androidx.compose.material:material-icons-extended-android:1.7.8',
        'upstream_classes_jar_sha256': hashlib.sha256(args.jar.read_bytes()).hexdigest(),
        'used_icons': used, 'core_count': len(used) - len(extracted),
        'subset_count': len(extracted), 'subset_geometry': extracted,
    }
    target = ROOT / 'docs/round16/material-icons.json'
    generated[target] = json.dumps(data, ensure_ascii=False, indent=2) + '\n'
    for path, text in generated.items():
        if args.write:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text)
        else:
            assert path.read_text() == text, f'Generated file differs: {path}'
    print(json.dumps({'used': len(used), 'core': len(used) - len(extracted), 'subset': len(extracted), 'verified_files': len(generated)}, ensure_ascii=False))


if __name__ == '__main__':
    main()
