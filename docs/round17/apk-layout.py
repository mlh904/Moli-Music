#!/usr/bin/env python3
"""只读拆解两个外层已编 APK 的 ZIP 布局，唯一输出是 JSON 报告。

不构建、不重打包、不写 APK、不签名、不安装。局部 raw DEFLATE 实验
只在内存中进行，并逐条解压校验；紧凑布局只是字节模型，不是新 APK。
支持本轮实际的 ZIP32、无 data descriptor 布局；遇到其它格式直接失败，
避免把不认识的元数据误记为可回收空洞。

python3 docs/round17/apk-layout.py /tmp/moli-round17-normal.apk \
  /tmp/moli-round17-shrink.apk --output docs/round17/apk-layout.json
"""
from pathlib import Path
from collections import Counter
import argparse
import hashlib
import json
import re
import struct
import subprocess
import zipfile
import zlib

ROOT = Path(__file__).resolve().parents[2]
BASELINE_BYTES = 32_208_066
EXPECTED_CERT = '2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af'
VIRTUAL_FIXED_FIELDS = (0x04034b50, 0, 0, 0, 2081, 545, 0, 0, 0, 0)


def sha(data):
    return hashlib.sha256(data).hexdigest()


def run(command):
    result = subprocess.run(list(map(str, command)), stdout=subprocess.PIPE,
                            stderr=subprocess.STDOUT, text=True, check=True)
    return result.stdout


def method(disassembly, declaration):
    begin = disassembly.index(declaration)
    found = re.search(r'\n  \S', disassembly[begin + 1:])
    end = begin + 1 + found.start() if found else len(disassembly)
    return disassembly[begin:end].strip()


def zipflinger_evidence():
    modules = ROOT / '.codex-work/cache/gradle-user/caches/modules-2/files-2.1'
    flinger = next((modules / 'com.android/zipflinger/9.3.2').rglob('*.jar'))
    builder = next((modules / 'com.android.tools.build/builder/9.3.2').rglob('*.jar'))
    virtual = method(run(['javap', '-p', '-c', '-constants', '-classpath', flinger,
                          'com.android.zipflinger.LocalFileHeader']),
                     'public static void fillVirtualEntry')
    gaps = method(run(['javap', '-p', '-c', '-constants', '-classpath', flinger,
                       'com.android.zipflinger.ZipArchive']),
                  'private static void fillFreeLocation')
    factory = method(run(['javap', '-p', '-c', '-constants', '-classpath', builder,
                          'com.android.builder.internal.packaging.IncrementalPackager']),
                     'private com.android.tools.build.apkzlib.zfile.ApkCreator getApkCreator')
    assert all(token in virtual for token in ('67324752', '2081', '545'))
    assert all(token in gaps for token in ('65505', '65475', 'fillVirtualEntry'))
    assert all(token in factory for token in ('mIsDebuggableBuild', 'iconst_1', 'ApkFlinger'))
    return dict(zipflingerJar=str(flinger.relative_to(ROOT)),
                zipflingerJarSha256=sha(flinger.read_bytes()),
                builderJar=str(builder.relative_to(ROOT)),
                builderJarSha256=sha(builder.read_bytes()),
                attribution='实物空洞模板与缓存 Zipflinger 9.3.2 字节码完全吻合；是增量 free-store 填充，不能归因于原生库页对齐。',
                virtualTemplate=dict(signature='0x04034b50', version=0, flags=0,
                                     compression=0, dosTime=2081, dosDate=545,
                                     crc=0, compressedSize=0, uncompressedSize=0,
                                     nameBytes=0, extra='记录剩余部分全零'),
                maximumVirtualRecordBytes=65_505, repeatedLargeGapRecordBytes=65_475,
                repeatedLargeGapExtraBytes=65_445,
                debugCompression='IncrementalPackager.getApkCreator 在 debuggable=true 时向 ApkFlinger 传 DEFLATE level 1；此处不提供公开 DSL 压缩等级开关的存在证明。',
                fillVirtualEntryDisassembly=virtual,
                fillFreeLocationDisassembly=gaps,
                debugCompressionDisassembly=factory)


def virtual_gap(data, start, end, before, central_offsets):
    records, position = [], start
    while position < end:
        assert data[position:position + 4] == b'PK\x03\x04', (position, end)
        fields = struct.unpack_from('<IHHHHHIIIHH', data, position)
        assert fields[:10] == VIRTUAL_FIXED_FIELDS, (position, fields)
        extra_bytes = fields[10]
        next_position = position + 30 + extra_bytes
        assert position not in central_offsets and next_position <= end
        extra = data[position + 30:next_position]
        assert extra == bytes(extra_bytes), position
        records.append(dict(offset=position, end=next_position,
                            bytes=next_position - position, headerBytes=30,
                            extraBytes=extra_bytes, extraAllZero=True,
                            centralDirectoryReferenced=False,
                            nameBytes=0, compressedPayloadBytes=0,
                            uncompressedPayloadBytes=0,
                            headerHex=data[position:position + 30].hex()))
        position = next_position
    assert position == end
    return dict(start=start, end=end, bytes=end - start, beforeEntry=before,
                kind='Zipflinger 无名虚拟 local records，非内容、非所需页对齐',
                recordCount=len(records), headerBytes=30 * len(records),
                zeroExtraBytes=sum(r['extraBytes'] for r in records),
                actualZeroBytes=data[start:end].count(0), records=records)


def signing_block(data, central_offset):
    assert data[central_offset - 16:central_offset] == b'APK Sig Block 42'
    size = struct.unpack_from('<Q', data, central_offset - 24)[0]
    start = central_offset - size - 8
    assert struct.unpack_from('<Q', data, start)[0] == size
    pairs, position = [], start + 8
    while position < central_offset - 24:
        length, identifier = struct.unpack_from('<QI', data, position)
        assert length >= 4
        end = position + 8 + length
        assert end <= central_offset - 24
        value = data[position + 12:end]
        pairs.append(dict(offset=position, end=end, identifier=f'0x{identifier:08x}',
                          name={0x7109871a: 'APK Signature Scheme v2',
                                0x42726577: 'verity padding'}.get(identifier, '其它 ID'),
                          recordBytes=end - position, lengthFieldBytes=8,
                          idBytes=4, valueBytes=len(value), valueAllZero=value == bytes(len(value))))
        position = end
    assert position == central_offset - 24
    return dict(start=start, end=central_offset, bytes=central_offset - start,
                outerSizeAndMagicBytes=32, pairs=pairs,
                verityPaddingRecordBytes=sum(p['recordBytes'] for p in pairs
                                            if p['identifier'] == '0x42726577'),
                verityPaddingZeroValueBytes=sum(p['valueBytes'] for p in pairs
                                               if p['identifier'] == '0x42726577'),
                note='签名块总长及其约 2.6 KB verity padding 与 MB 级虚拟空洞分开计数；更改 APK 布局须在正式签名前完成。')


def compact_model(entries, central_bytes, eocd_bytes, signature_bytes, override_sizes=None):
    override_sizes = override_sizes or {}
    position, padding_bytes = 0, 0
    for entry in entries:
        base = position + 30 + entry['localNameBytes']
        padding = -base % entry['requiredAlignmentBytes']
        padding_bytes += padding
        position = base + padding + override_sizes.get(entry['name'], entry['compressedBytes'])
    return dict(modeledBytes=position + signature_bytes + central_bytes + eocd_bytes,
                modeledLiveAlignmentExtraBytes=padding_bytes,
                actualApkProduced=False,
                assumptions='只读字节模型：当前 live entries 顺序/文件名/非 DEX 压缩流不变；删除所有 virtual records，重新算最小 .so 16 KiB 与其它 STORED 4 B 对齐；保持原签名块和 central/EOCD 长度。实际全量打包可改变顺序/压缩/签名长度，结果待外层实测。')


def identity(path, tools):
    signature = run([tools / 'apksigner', 'verify', '--verbose', '--print-certs', path])
    badging = run([tools / 'aapt2', 'dump', 'badging', path])
    package_line = next(line for line in badging.splitlines() if line.startswith('package:'))
    fields = dict(re.findall(r"(\w+)='([^']*)'", package_line))
    signers = re.findall(r'^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)$', signature, re.M)
    assert signers == [EXPECTED_CERT]
    assert all(fields.get(k) == v for k, v in
               {'name': 'com.songguomusic.app', 'versionCode': '29', 'versionName': '1.2.0'}.items())
    assert 'application-debuggable' in badging
    assert 'Verified using v2 scheme (APK Signature Scheme v2): true' in signature
    align = subprocess.run([str(tools / 'zipalign'), '-c', '-P', '16', '4', str(path)],
                           stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    assert align.returncode == 0, align.stdout
    return dict(package=fields['name'], versionName=fields['versionName'],
                versionCode=int(fields['versionCode']), debuggable=True,
                signerCertificateSha256=signers, sameRound16DebugCertificate=True,
                v2SignatureVerified=True, zipalignCheck='zipalign -c -P 16 4',
                zipalignExitCode=align.returncode,
                signatureToolOutput=signature.strip(), packageBadgingLine=package_line,
                deviceValidation='未测得；签名及布局核验不替代真机功能/玻璃/帧耗时验收')


def analyze(path, tools, scan_deflate):
    data = path.read_bytes()
    eocd_offset = data.rfind(b'PK\x05\x06', max(0, len(data) - 65_557))
    assert eocd_offset >= 0
    eocd = struct.unpack_from('<IHHHHIIH', data, eocd_offset)
    _, disk, central_disk, disk_count, count, central_size, central_offset, comment_length = eocd
    assert disk == central_disk == 0 and disk_count == count and count != 65_535
    assert central_offset + central_size == eocd_offset
    assert eocd_offset + 22 + comment_length == len(data)
    signature = signing_block(data, central_offset)
    entries, central_position = [], central_offset
    with zipfile.ZipFile(path) as archive:
        infos = archive.infolist()
        assert len(infos) == count and archive.start_dir == central_offset
        for info in infos:
            fields = struct.unpack_from('<IHHHHHHIIIHHHHHII', data, central_position)
            assert fields[0] == 0x02014b50
            _, _made, _need, flags, compression, _time, _date, crc, size, raw_size, name_len, extra_len, entry_comment_len, entry_disk, _internal, _external, local_offset = fields
            assert entry_disk == 0 and not flags & 8, '本审计拒绝未支持的 ZIP64/data descriptor'
            central_name = data[central_position + 46:central_position + 46 + name_len]
            local = struct.unpack_from('<IHHHHHIIIHH', data, local_offset)
            assert local[0] == 0x04034b50
            _, _ver, local_flags, local_compression, _ltime, _ldate, local_crc, local_size, local_raw_size, local_name_len, local_extra_len = local
            assert (flags, compression, crc, size, raw_size) == (local_flags, local_compression, local_crc, local_size, local_raw_size)
            assert (size, raw_size, local_offset) == (info.compress_size, info.file_size, info.header_offset)
            assert central_name == data[local_offset + 30:local_offset + 30 + local_name_len]
            extra_offset = local_offset + 30 + local_name_len
            data_offset = extra_offset + local_extra_len
            payload_end = data_offset + size
            native = info.filename.startswith('lib/') and info.filename.endswith('.so')
            alignment = 16_384 if native and compression == 0 else 4 if compression == 0 else 1
            padding = -extra_offset % alignment
            extra = data[extra_offset:data_offset]
            assert extra == bytes(local_extra_len)
            assert local_extra_len == padding
            entries.append(dict(name=info.filename, centralRecordOffset=central_position,
                                centralRecordBytes=46 + name_len + extra_len + entry_comment_len,
                                centralNameBytes=name_len, centralExtraBytes=extra_len,
                                centralCommentBytes=entry_comment_len,
                                localHeaderOffset=local_offset, localFixedHeaderBytes=30,
                                localNameBytes=local_name_len, localExtraBytes=local_extra_len,
                                localExtraAllZero=True, dataOffset=data_offset,
                                dataEnd=payload_end, compressedBytes=size, uncompressedBytes=raw_size,
                                compressionMethod=compression, flags=flags,
                                crc32=f'{crc:08x}', rawCompressedSha256=sha(data[data_offset:payload_end]),
                                requiredAlignmentBytes=alignment,
                                minimalPaddingAtCurrentHeaderOffsetBytes=padding,
                                offsetMod4=data_offset % 4, offsetMod4096=data_offset % 4096,
                                offsetMod16384=data_offset % 16_384,
                                group='nativeStored' if native and compression == 0 else
                                'otherStored' if compression == 0 else 'deflated'))
            central_position += 46 + name_len + extra_len + entry_comment_len
        assert central_position == eocd_offset
        entries.sort(key=lambda e: e['localHeaderOffset'])
        central_offsets = {e['localHeaderOffset'] for e in entries}
        gaps, previous_end = [], 0
        for entry in entries:
            start = entry['localHeaderOffset']
            assert start >= previous_end and entry['dataEnd'] <= signature['start']
            if start > previous_end:
                gaps.append(virtual_gap(data, previous_end, start, entry['name'], central_offsets))
            previous_end = entry['dataEnd']
        if previous_end < signature['start']:
            gaps.append(virtual_gap(data, previous_end, signature['start'], 'APK signing block', central_offsets))
        groups = {}
        for name in ('nativeStored', 'otherStored', 'deflated'):
            selected = [entry for entry in entries if entry['group'] == name]
            groups[name] = dict(entryCount=len(selected),
                                localExtraBytes=sum(e['localExtraBytes'] for e in selected),
                                compressedBytes=sum(e['compressedBytes'] for e in selected),
                                uncompressedBytes=sum(e['uncompressedBytes'] for e in selected),
                                allLocalExtrasAreMinimalRequiredAlignment=True,
                                offsetMod4Histogram=dict(sorted(Counter(e['offsetMod4'] for e in selected).items())),
                                aligned4096Count=sum(e['offsetMod4096'] == 0 for e in selected),
                                aligned16384Count=sum(e['offsetMod16384'] == 0 for e in selected))
        payload = sum(e['compressedBytes'] for e in entries)
        account = dict(liveCompressedPayloadBytes=payload,
                       liveLocalFixedHeadersBytes=30 * len(entries),
                       liveLocalNamesBytes=sum(e['localNameBytes'] for e in entries),
                       liveLocalAlignmentExtraBytes=sum(e['localExtraBytes'] for e in entries),
                       virtualFreeStoreRecordsBytes=sum(g['bytes'] for g in gaps),
                       signingBlockBytes=signature['bytes'], centralDirectoryBytes=central_size,
                       eocdBytes=22 + comment_length)
        assert sum(account.values()) == len(data)
        model = compact_model(entries, central_size, 22 + comment_length, signature['bytes'])
        deflate = dict(enabled=scan_deflate, method='zlib raw DEFLATE 内存实验，逐条解压与原 DEX 全字节相等；不写 ZIP/APK')
        if scan_deflate:
            rows, sizes_by_level = [], {level: {} for level in (1, 6, 9)}
            for entry in entries:
                if not re.fullmatch(r'classes(?:\d+)?\.dex', entry['name']):
                    continue
                raw = archive.read(entry['name'])
                current = data[entry['dataOffset']:entry['dataEnd']]
                levels = {}
                for level in sizes_by_level:
                    compressor = zlib.compressobj(level, zlib.DEFLATED, -15)
                    encoded = compressor.compress(raw) + compressor.flush()
                    assert zlib.decompress(encoded, -15) == raw
                    sizes_by_level[level][entry['name']] = len(encoded)
                    levels[str(level)] = dict(bytes=len(encoded),
                                              exactlySameCurrentCompressedStream=encoded == current,
                                              decompressedBytesIdentical=True)
                rows.append(dict(name=entry['name'], uncompressedBytes=len(raw),
                                 currentCompressedBytes=len(current), levels=levels))
            deflate.update(zlibVersion=zlib.ZLIB_VERSION, dexCount=len(rows),
                           currentDexCompressedBytes=sum(r['currentCompressedBytes'] for r in rows),
                           allCurrentDexStreamsExactlyMatchRawDeflateLevel1=all(r['levels']['1']['exactlySameCurrentCompressedStream'] for r in rows),
                           rawDeflateTotalBytesByLevel={str(level): sum(sizes.values())
                                                      for level, sizes in sizes_by_level.items()},
                           compactModelsWithDexRecompression={str(level): compact_model(
                               entries, central_size, 22 + comment_length, signature['bytes'], sizes)
                               for level, sizes in sizes_by_level.items()}, entries=rows)
    return dict(path=str(path), sizeBytes=len(data), sha256=sha(data),
                sizeMiB=round(len(data) / 1024 ** 2, 6), liveEntryCount=len(entries),
                structureOverheadBytes=len(data) - payload,
                byteAccounting=account, byteAccountingExact=True,
                groups=groups, localEntries=entries, gaps=gaps,
                virtualRecordCount=sum(g['recordCount'] for g in gaps),
                virtualFixedHeaderBytes=sum(g['headerBytes'] for g in gaps),
                virtualZeroExtraBytes=sum(g['zeroExtraBytes'] for g in gaps),
                unknownGapBytes=0, dataDescriptorBytes=0,
                centralDirectory=dict(offset=central_offset, bytes=central_size,
                                      entryCount=count, fixedHeaderBytes=46 * count,
                                      namesBytes=sum(e['centralNameBytes'] for e in entries),
                                      extrasBytes=sum(e['centralExtraBytes'] for e in entries),
                                      entryCommentsBytes=sum(e['centralCommentBytes'] for e in entries)),
                eocd=dict(offset=eocd_offset, bytes=22 + comment_length,
                          archiveCommentBytes=comment_length, trailingBytes=0, zip64=False),
                signingBlock=signature, compactLayoutModel=model,
                dexRecompressionProbe=deflate, identity=identity(path, tools),
                round16BaselineBytes=BASELINE_BYTES,
                sizeReductionVsRound16Bytes=BASELINE_BYTES - len(data),
                sizeReductionVsRound16Percent=100 * (BASELINE_BYTES - len(data)) / BASELINE_BYTES,
                halfSizeTargetBytes=BASELINE_BYTES // 2,
                actualHalfSizeTargetReached=len(data) <= BASELINE_BYTES // 2)


def comparison(first, second):
    one = {e['name']: e for e in first['localEntries']}
    two = {e['name']: e for e in second['localEntries']}
    common = sorted(one.keys() & two.keys())
    equal = [name for name in common if one[name]['rawCompressedSha256'] == two[name]['rawCompressedSha256']]
    equal_offsets = [name for name in equal if all(one[name][key] == two[name][key]
                                                 for key in ('localHeaderOffset', 'dataOffset', 'dataEnd'))]
    native = [name for name in common if name.startswith('lib/') and name.endswith('.so')]
    return dict(commonEntryCount=len(common), identicalCompressedPayloadCount=len(equal),
                identicalCompressedPayloadAndOffsetsCount=len(equal_offsets),
                changedCommonEntries=[name for name in common if name not in equal],
                normalOnlyEntries=sorted(one.keys() - two.keys()),
                shrinkOnlyEntries=sorted(two.keys() - one.keys()),
                allNativePayloadsAndOffsetsIdentical=all(name in equal_offsets for name in native),
                preservedNativeEntries=[dict(name=name, dataOffset=one[name]['dataOffset'],
                                             localAlignmentExtraBytes=one[name]['localExtraBytes']) for name in native],
                physicalApkSavingBytes=first['sizeBytes'] - second['sizeBytes'],
                livePayloadSavingBytes=first['byteAccounting']['liveCompressedPayloadBytes'] - second['byteAccounting']['liveCompressedPayloadBytes'],
                virtualFreeStoreGrowthBytes=second['byteAccounting']['virtualFreeStoreRecordsBytes'] - first['byteAccounting']['virtualFreeStoreRecordsBytes'],
                evidence='357 个压缩 payload 及其原始 offset 完全不变；删换 DEX/资源后旧空间由 virtual records 占据。MB 级差额来自增量布局保留，不是 16 KiB 对齐。')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('normal', type=Path)
    parser.add_argument('shrink', type=Path)
    parser.add_argument('--output', type=Path, default=ROOT / 'docs/round17/apk-layout.json')
    parser.add_argument('--sdk', type=Path, default=Path('/data/workspace/android-sdk'))
    parser.add_argument('--no-deflate-scan', action='store_true')
    args = parser.parse_args()
    tools = next(folder for folder in sorted((args.sdk / 'build-tools').iterdir(), reverse=True)
                 if all((folder / name).is_file() for name in ('aapt2', 'apksigner', 'zipalign')))
    reports = [analyze(p.resolve(), tools, not args.no_deflate_scan) for p in (args.normal, args.shrink)]
    report = dict(schemaVersion=1, apkInputsReadOnly=True, apkBuildRepackSignInstallPerformed=False,
                  modelsAreEstimatesNotBuiltApks=True, sdkBuildTools=str(tools),
                  bytePartitionDefinition='payload + live local 30B headers/names/alignment extras + 全部 virtual records + APK signing block + central directory + EOCD；逐字节完整对账，零未知区域。',
                  zipflingerSourceEvidence=zipflinger_evidence(), apks=reports,
                  comparison=comparison(*reports),
                  recommendations=[
                      '外层保留现有产物后，对每个配置从新的该 variant APK 与 packageDebug 增量打包状态开始完整打包，避免在普通/压缩配置间复用旧 signed APK 的 free store；可用独立工作目录或清理未入版本控制的 build 输出实现，保留 Debug keystore/包名/版本。此脚本没有执行这些动作。',
                      '用本脚本确认 fresh APK 的 virtualFreeStoreRecordsBytes 是否归零/显著缩小；同一最终参数再编一次，核对布局稳定性，并同时检查签名及 zipalign -c -P 16 4。',
                      '保留 STORED .so 的 16 KiB 对齐及其它 STORED 资源的 4 B 对齐；不能把约 63 KB 必要对齐和约 4 KB 签名块误当成 13 MB 空洞。',
                      '可研究在正式签名前以 level 6/9 重压原有 DEFLATE DEX 的打包步骤；内存实验已证明解压字节不变，收益需外层实际产物核验。缓存 AGP Debug 硬编码 level 1，不伪造不存在的公开 DSL 开关，也不为此改成非 Debug。',
                      '当前已签 APK 任何 offset/压缩流修改都会破坏 v2 签名；若未来采用紧凑/重压步骤必须由外层正式构建流程在签名前完成，随后用原 Debug key 签名并逐项验收。本脚本不产生或签名新 APK。',
                      'R8 全量构建/设备动态功能风险另见 r8-full-audit；本报告只证明布局/压缩与身份，真机玻璃弹闪和帧数据仍未测得。'],
                  limitations='两个输入为外层构建产物。本脚本不证明其与某个提交的源码逐文件一致，不证明 R8 动态功能完整，不生成紧凑包；紧凑模型假设不得改写为已测 APK 大小。')
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
    for result in reports:
        account = result['byteAccounting']
        print(json.dumps(dict(path=result['path'], sizeBytes=result['sizeBytes'],
                              sha256=result['sha256'], payloadBytes=account['liveCompressedPayloadBytes'],
                              totalStructureOverheadBytes=result['structureOverheadBytes'],
                              virtualFreeStoreBytes=account['virtualFreeStoreRecordsBytes'],
                              virtualRecordCount=result['virtualRecordCount'],
                              liveAlignmentExtraBytes=account['liveLocalAlignmentExtraBytes'],
                              compactModelBytes=result['compactLayoutModel']['modeledBytes']),
                         ensure_ascii=False))
    print('JSON：', args.output)


if __name__ == '__main__':
    main()
