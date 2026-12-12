#!/usr/bin/env python3
"""外层 build host 编完后核对新 Debug APK；不构建、安装、签名或发布。

默认拒绝基线及修复前两个 APK，并要求本次无损打包报告。--build-started-at 必须传外层构建前保存的
Unix 时间，防止误把旧路径下别轮产物当作本轮。--allow-baseline 仅用于
只读复核原基线，结果明确标记不可交付，不覆盖本轮产物报告。
"""
from pathlib import Path
import argparse
import datetime
import hashlib
import json
import re
import struct
import sys
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[2]
BASELINE_BYTES = 32_208_066
BASELINE_SHA256 = '7ddc882a75447db408e01120caf8a2fae44ecbe95d3988a4fe8eb606caecd266'
DEBUG_CERT = '2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af'
PRE_FIX_SHA256 = {
    'e021d759ff382756f6a7cce475bb4e5b45309c945bedc4dd347a7ea674df5786',
    'b0c8a01e908613083c0e81152f489d58fc048d05df483d8c62f11309c333d74a',
}


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('apk', nargs='?', type=Path,
                    default=ROOT / 'app/build/outputs/apk/debug/app-debug.apk')
    ap.add_argument('--build-started-at', type=float)
    ap.add_argument('--allow-baseline', action='store_true')
    ap.add_argument('--expect-shrunk', action='store_true')
    args = ap.parse_args()
    apk = args.apk.resolve()
    with apk.open('rb') as stream:
        sha256 = hashlib.file_digest(stream, 'sha256').hexdigest()
    is_baseline = sha256 == BASELINE_SHA256
    if is_baseline and not args.allow_baseline:
        raise SystemExit('拒绝旧第十六轮 APK：请先在外层 build host 终端编本轮 Debug APK。')
    if args.allow_baseline and not is_baseline:
        raise SystemExit('--allow-baseline 仅用于已知第十六轮 APK。')
    if sha256 in PRE_FIX_SHA256:
        raise SystemExit('拒绝修复前 APK：请在外层重编，原包调查请用 apk-layout.py。')
    packaging_report = None
    if not is_baseline:
        if args.build_started_at is None:
            raise SystemExit('需传 --build-started-at <外层构建前保存的 Unix 秒>，防止旧产物冒充本轮。')
        if apk.stat().st_mtime + 1 < args.build_started_at:
            raise SystemExit('APK 时间早于本次外层构建开始，拒绝旧产物。')
        report_path = apk.with_suffix('.apk.packaging.json')
        if not report_path.is_file() or report_path.stat().st_mtime + 1 < args.build_started_at:
            raise SystemExit('缺少本次 packageDebug 无损打包报告。')
        packaging_report = json.loads(report_path.read_text())
        if (packaging_report.get('finalSha256') != sha256
                or packaging_report.get('finalBytes') != apk.stat().st_size
                or packaging_report.get('probeOnly') is not False
                or packaging_report.get('signatureAndIdentityVerified') is not True
                or packaging_report.get('decodedContentAndMethodsEqual') is not True):
            raise SystemExit('无损打包报告与当前 APK 不符。')
        if packaging_report.get('shrinkingEnabledByGradle') is not args.expect_shrunk:
            raise SystemExit('R8 模式不符：普通交付不能使用实验包；实验包请显式加 --expect-shrunk。')
    sdk = Path(next(line.removeprefix('sdk.dir=') for line in
                    (ROOT / 'local.properties').read_text().splitlines() if line.startswith('sdk.dir=')))
    build_tools = next(folder for folder in sorted((sdk / 'build-tools').iterdir(), reverse=True)
                       if (folder / 'aapt2').is_file() and (folder / 'apksigner').is_file())
    badging = subprocess.check_output([str(build_tools / 'aapt2'), 'dump', 'badging', str(apk)], text=True)
    fields = dict(re.findall(r"(\w+)='([^']*)'", next(line for line in badging.splitlines()
                                                   if line.startswith('package:'))))
    expected = {'name': 'com.songguomusic.app', 'versionName': '1.2.0', 'versionCode': '29'}
    if any(fields.get(key) != value for key, value in expected.items()):
        raise SystemExit('包名或版本不符。')
    if 'application-debuggable' not in badging:
        raise SystemExit('APK 必须保留 Debug debuggable。')
    signature = subprocess.check_output([str(build_tools / 'apksigner'), 'verify', '--verbose',
                                         '--print-certs', str(apk)], text=True)
    signers = re.findall(r'^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)$', signature, re.M)
    if [signer.lower() for signer in signers] != [DEBUG_CERT]:
        raise SystemExit('Debug 证书与第十六轮不一致，不能确认可覆盖安装。')
    with zipfile.ZipFile(apk) as archive:
        entries = archive.infolist()
        names = {entry.filename for entry in entries}
        required_assets = {'assets/daily_cd/index.html', 'assets/daily_cd/renderer.js',
                           'assets/daily_cd/model.glb', 'assets/music_plugins_runtime/host.js',
                           'assets/qishui_auth/security_host.html', 'assets/qishui_auth/security_seed.html',
                           'assets/emily/index.html', 'assets/emily/vendor/three.r128.min.js'}
        if required_assets - names:
            raise SystemExit('缺少关键动态 assets：' + ', '.join(sorted(required_assets - names)))
        abis = sorted({info.filename.split('/')[1] for info in entries
                       if info.filename.startswith('lib/') and info.filename.endswith('.so')})
        dex_bytes = sum(info.compress_size for info in entries if info.filename.endswith('.dex'))
        # 以资源表名字为准，兼容压缩器缩短 ZIP 内资源文件路径。
        soft_liquid = json.loads((ROOT / 'docs/round17/lossless-icons.json').read_text())['records']
        expected_icons = {record['resource'] for record in soft_liquid}
        resources = subprocess.check_output(
            [str(build_tools / 'aapt2'), 'dump', 'resources', str(apk)], text=True)
        retained_icons = set(re.findall(r'drawable/(soft_liquid_[A-Za-z_]+)', resources))
        if expected_icons - retained_icons:
            raise SystemExit('缺少软液态图标资源：' + ', '.join(sorted(expected_icons - retained_icons)))
    expected_abis = ['arm64-v8a', 'armeabi-v7a', 'x86', 'x86_64']
    if abis != expected_abis:
        raise SystemExit('ABI 与第十六轮不符：' + ', '.join(abis))
    layout = None
    if not is_baseline:
        subprocess.run([str(build_tools / 'zipalign'), '-c', '-P', '16', '4', str(apk)], check=True,
                       stdout=subprocess.PIPE, stderr=subprocess.PIPE)
        from importlib.util import module_from_spec, spec_from_file_location
        sys.dont_write_bytecode = True
        spec = spec_from_file_location('compact_debug_apk', ROOT / 'tools/compact_debug_apk.py')
        helper = module_from_spec(spec)
        spec.loader.exec_module(helper)
        if helper.inventory(apk)[2] != packaging_report.get('decodedContentAggregateSha256'):
            raise SystemExit('APK 内容摘要与打包报告不符。')
        helper.assert_alignment(apk)
        previous_end = 0
        unused = 0
        with apk.open('rb') as stream:
            for entry in sorted(entries, key=lambda e: e.header_offset):
                if entry.flag_bits & 8:
                    raise SystemExit('不支持带 data descriptor 的交付 ZIP。')
                stream.seek(entry.header_offset + 26)
                name_bytes, extra_bytes = struct.unpack('<HH', stream.read(4))
                unused += entry.header_offset - previous_end
                previous_end = entry.header_offset + 30 + name_bytes + extra_bytes + entry.compress_size
        if unused:
            raise SystemExit(f'仍有 {unused} 字节条目间空洞。')
        layout = {'interEntryUnusedBytes': unused, 'nativeAlignmentBytes': 16384,
                  'payloadBytes': sum(e.compress_size for e in entries)}
    mapping_files = []
    if args.expect_shrunk:
        mapping_dir = ROOT / 'app/build/outputs/mapping/debug'
        mapping_files = [p for name in ('mapping.txt', 'mapping.prt')
                         if (p := mapping_dir / name).is_file()]
        if is_baseline or not mapping_files:
            raise SystemExit('实验包需保存 debug/mapping.txt 或 AGP 9 的 mapping.prt。')
        if packaging_report.get('shrinkingEnabledByGradle') is not True:
            raise SystemExit('打包报告没有确认本次开启 shrink。')
        recorded = packaging_report.get('r8MappingSha256', {})
        if any(recorded.get(p.name) != hashlib.sha256(p.read_bytes()).hexdigest() for p in mapping_files):
            raise SystemExit('R8 mapping 与本次打包报告不符，拒绝旧 mapping。')
        for mapping in mapping_files:
            if mapping.suffix == '.prt':
                with zipfile.ZipFile(mapping) as archive:
                    if (archive.testzip() is not None or 'METADATA' not in archive.namelist()
                            or len(archive.namelist()) < 2):
                        raise SystemExit('mapping.prt 分片 ZIP 无效。')
    size = apk.stat().st_size
    report = {
        'recordedAtUtc': datetime.datetime.now(datetime.timezone.utc).isoformat(),
        'apk': str(apk), 'sizeBytes': size, 'sizeMiB': round(size / 1024**2, 6),
        'sha256': sha256, 'package': fields['name'], 'versionName': fields['versionName'],
        'versionCode': int(fields['versionCode']), 'debuggable': True,
        'signatureVerified': True, 'signerCertificateSha256': signers,
        'signerContinuityWithRound16': True, 'nativeAbis': abis,
        'criticalDynamicAssetsPresent': True, 'dexZipBytes': dex_bytes,
        'round16Bytes': BASELINE_BYTES, 'round16Sha256': BASELINE_SHA256,
        'bytesRemoved': BASELINE_BYTES - size,
        'reductionPercent': round(100 * (BASELINE_BYTES - size) / BASELINE_BYTES, 6),
        'halfSizeTargetBytes': BASELINE_BYTES // 2,
        'halfSizeTargetReached': size <= BASELINE_BYTES / 2,
        'expectedExperimentalShrink': args.expect_shrunk,
        'mappingArtifacts': [str(p) for p in mapping_files],
        'mappingMatchesPackagingReport': bool(mapping_files),
        'losslessPackaging': packaging_report,
        'zipLayout': layout,
        'baselineInspectionOnly': is_baseline, 'round17ArtifactVerified': not is_baseline,
        'buildStartedAtUnix': args.build_started_at,
        'headCommit': subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip(),
        'worktreeStatus': subprocess.check_output(['git', 'status', '--short'], cwd=ROOT, text=True),
        'deviceValidation': '未测得；产物核验不替代设备功能、帧耗时与玻璃弹闪验收',
    }
    out = ROOT / '.codex-work' / ('round17-baseline-verification.json' if is_baseline
                                 else 'round17-apk-verification.json')
    out.parent.mkdir(exist_ok=True)
    out.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
    print(json.dumps(report, ensure_ascii=False, indent=2))
    print('报告已保存：', out)


if __name__ == '__main__':
    main()
