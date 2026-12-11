#!/usr/bin/env python3
"""第十七轮无损图标转换/复核；默认只复核，从不构建 APK。

--write 只替换 drawable-nodpi/soft_liquid_*.png；默认从 d8536ba 读取
原 PNG，与工作树 WebP 的全部 RGBA 字节比较，包括全透明像素的 RGB。
使用系统 libwebp，exact=1，防止简易 lossless API 清空透明像素的 RGB。
"""
from pathlib import Path
import argparse
import ctypes as c
import hashlib
import json
import runpy
import subprocess

ROOT = Path(__file__).resolve().parents[2]
decode_png = runpy.run_path(str(ROOT / 'docs/round16/lossless-webp.py'))['decode_png']


class Config(c.Structure):
    _fields_ = [('lossless', c.c_int), ('quality', c.c_float),
                ('method', c.c_int), ('image_hint', c.c_int),
                ('target_size', c.c_int), ('target_PSNR', c.c_float),
                *[(name, c.c_int) for name in '''segments sns_strength
                filter_strength filter_sharpness filter_type autofilter
                alpha_compression alpha_filtering alpha_quality pass_
                show_compressed preprocessing partitions partition_limit
                emulate_jpeg_size thread_level low_memory near_lossless exact
                use_delta_palette use_sharp_yuv qmin qmax'''.split()]]


class Picture(c.Structure):
    # ABI prefix through the writer; the library owns the reserved tail.
    _fields_ = [('use_argb', c.c_int), ('colorspace', c.c_int),
                ('width', c.c_int), ('height', c.c_int),
                ('y', c.c_void_p), ('u', c.c_void_p), ('v', c.c_void_p),
                ('y_stride', c.c_int), ('uv_stride', c.c_int),
                ('a', c.c_void_p), ('a_stride', c.c_int),
                ('pad1', c.c_uint32 * 2), ('argb', c.c_void_p),
                ('argb_stride', c.c_int), ('pad2', c.c_uint32 * 3),
                ('writer', c.c_void_p), ('custom_ptr', c.c_void_p),
                ('reserved', c.c_byte * 1024)]


lib = c.CDLL('libwebp.so.7')
lib.WebPConfigInitInternal.argtypes = [c.POINTER(Config), c.c_int, c.c_float, c.c_int]
lib.WebPPictureInitInternal.argtypes = [c.POINTER(Picture), c.c_int]
lib.WebPPictureImportRGBA.argtypes = [c.POINTER(Picture), c.c_void_p, c.c_int]
lib.WebPEncode.argtypes = [c.POINTER(Config), c.POINTER(Picture)]
lib.WebPPictureFree.argtypes = [c.POINTER(Picture)]
lib.WebPDecodeRGBA.argtypes = [c.c_void_p, c.c_size_t, c.POINTER(c.c_int), c.POINTER(c.c_int)]
lib.WebPDecodeRGBA.restype = c.c_void_p
lib.WebPFree.argtypes = [c.c_void_p]


def encode(width, height, rgba):
    config, picture = Config(), Picture()
    assert lib.WebPConfigInitInternal(c.byref(config), 0, 100.0, 0x020f)
    config.lossless, config.exact, config.method = 1, 1, 6
    assert lib.WebPPictureInitInternal(c.byref(picture), 0x020f)
    picture.use_argb, picture.width, picture.height = 1, width, height
    chunks = []

    @c.CFUNCTYPE(c.c_int, c.c_void_p, c.c_size_t, c.c_void_p)
    def writer(data, size, _picture):
        chunks.append(c.string_at(data, size))
        return 1

    picture.writer = c.cast(writer, c.c_void_p)
    try:
        assert lib.WebPPictureImportRGBA(c.byref(picture), rgba, width * 4)
        assert lib.WebPEncode(c.byref(config), c.byref(picture))
        return b''.join(chunks)
    finally:
        lib.WebPPictureFree(c.byref(picture))


def decode(data):
    width, height = c.c_int(), c.c_int()
    pixels = lib.WebPDecodeRGBA(data, len(data), c.byref(width), c.byref(height))
    assert pixels
    try:
        return width.value, height.value, c.string_at(pixels, width.value * height.value * 4)
    finally:
        lib.WebPFree(pixels)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--write', action='store_true')
    ap.add_argument('--baseline', default='d8536ba')
    ap.add_argument('--output', type=Path)
    args = ap.parse_args()
    candidates = sorted(subprocess.check_output(
        ['git', 'ls-tree', '-r', '--name-only', args.baseline,
         'app/src/main/res/drawable-nodpi'], cwd=ROOT, text=True).splitlines())
    records = []
    for relative in candidates:
        png = ROOT / relative
        if not (png.name.startswith('soft_liquid_') and png.suffix == '.png'):
            continue
        original = subprocess.check_output(['git', 'show', args.baseline + ':' + relative], cwd=ROOT)
        width, height, rgba = decode_png(original)
        target = png.with_suffix('.webp')
        if args.write:
            assert png.is_file() and png.read_bytes() == original
            assert not target.exists()
            encoded = encode(width, height, rgba)
        else:
            encoded = target.read_bytes()
        assert decode(encoded) == (width, height, rgba), relative
        assert len(encoded) < len(original), relative
        if args.write:
            target.write_bytes(encoded)
            png.unlink()
        records.append(dict(resource=png.stem, width=width, height=height,
                            beforeBytes=len(original), afterBytes=len(encoded),
                            bytesRemoved=len(original) - len(encoded),
                            pngSha256=hashlib.sha256(original).hexdigest(),
                            webpSha256=hashlib.sha256(encoded).hexdigest(),
                            rgbaSha256=hashlib.sha256(rgba).hexdigest(),
                            exactRgbaIncludingTransparentPixels=True))
    assert len(records) == 14
    report = dict(baseline=args.baseline, resourceCount=len(records),
                  beforeBytes=sum(r['beforeBytes'] for r in records),
                  afterBytes=sum(r['afterBytes'] for r in records),
                  bytesRemoved=sum(r['bytesRemoved'] for r in records),
                  fullRgbaEquality=True, apkBuilt=False, records=records)
    data = json.dumps(report, ensure_ascii=False, indent=2) + '\n'
    if args.output:
        args.output.write_text(data)
    print(data, end='')


if __name__ == '__main__':
    main()
