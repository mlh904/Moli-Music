#!/usr/bin/env python3
"""Convert RGB/RGBA 8-bit PNGs to smaller lossless WebP using installed libwebp.

No dependency download. By default only analyzes. --write replaces a PNG if the
round trip preserves every RGBA byte and dimensions and the output is smaller.
Launcher resources are intentionally untouched; this round only converts the
1254 x 1254 opaque Kugou logo. Run against git show d2d6656:<PNG> to reproduce.
"""
import argparse
import ctypes
import hashlib
import json
import struct
import zlib
from pathlib import Path


def decode_png(data):
    assert data[:8] == b'\x89PNG\r\n\x1a\n'
    offset, compressed = 8, bytearray()
    while offset < len(data):
        length = struct.unpack_from('>I', data, offset)[0]
        name = data[offset + 4:offset + 8]
        body = data[offset + 8:offset + 8 + length]
        if name == b'IHDR':
            width, height, depth, color, compression, filtering, interlace = struct.unpack('>IIBBBBB', body)
            assert depth == 8 and color in (2, 6) and compression == filtering == interlace == 0
        elif name == b'IDAT':
            compressed.extend(body)
        offset += length + 12
    channels = 3 if color == 2 else 4
    stride = width * channels
    filtered = zlib.decompress(compressed)
    assert len(filtered) == height * (stride + 1)
    rows, previous = [], bytearray(stride)
    for y in range(height):
        start = y * (stride + 1)
        kind, row = filtered[start], bytearray(filtered[start + 1:start + stride + 1])
        for i in range(stride):
            left = row[i - channels] if i >= channels else 0
            above = previous[i]
            upper_left = previous[i - channels] if i >= channels else 0
            if kind == 0:
                predictor = 0
            elif kind == 1:
                predictor = left
            elif kind == 2:
                predictor = above
            elif kind == 3:
                predictor = (left + above) // 2
            elif kind == 4:
                p = left + above - upper_left
                a, b, c = abs(p - left), abs(p - above), abs(p - upper_left)
                predictor = left if a <= b and a <= c else above if b <= c else upper_left
            else:
                raise AssertionError(kind)
            row[i] = (row[i] + predictor) & 255
        rows.append(row)
        previous = row
    raw = b''.join(rows)
    if channels == 4:
        rgba = raw
    else:
        rgba = b''.join(raw[i:i + 3] + b'\xff' for i in range(0, len(raw), 3))
    return width, height, rgba


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('png', type=Path)
    ap.add_argument('--write', action='store_true')
    args = ap.parse_args()
    original = args.png.read_bytes()
    width, height, rgba = decode_png(original)
    webp = ctypes.CDLL('libwebp.so.7')
    pointer = ctypes.POINTER(ctypes.c_uint8)
    webp.WebPEncodeLosslessRGBA.argtypes = [ctypes.c_void_p, ctypes.c_int, ctypes.c_int, ctypes.c_int, ctypes.POINTER(pointer)]
    webp.WebPEncodeLosslessRGBA.restype = ctypes.c_size_t
    webp.WebPDecodeRGBA.argtypes = [ctypes.c_void_p, ctypes.c_size_t, ctypes.POINTER(ctypes.c_int), ctypes.POINTER(ctypes.c_int)]
    webp.WebPDecodeRGBA.restype = pointer
    webp.WebPFree.argtypes = [ctypes.c_void_p]
    output = pointer()
    size = webp.WebPEncodeLosslessRGBA(rgba, width, height, width * 4, ctypes.byref(output))
    assert size > 0
    encoded = ctypes.string_at(output, size)
    webp.WebPFree(output)
    out_width, out_height = ctypes.c_int(), ctypes.c_int()
    decoded = webp.WebPDecodeRGBA(encoded, size, ctypes.byref(out_width), ctypes.byref(out_height))
    assert decoded
    round_trip = ctypes.string_at(decoded, out_width.value * out_height.value * 4)
    webp.WebPFree(decoded)
    assert (out_width.value, out_height.value) == (width, height)
    assert round_trip == rgba, 'Every RGBA channel must remain bit identical, including transparent pixels'
    result = dict(input=str(args.png), output=str(args.png.with_suffix('.webp')), width=width, height=height,
                  before_bytes=len(original), after_bytes=len(encoded), saved_bytes=len(original) - len(encoded),
                  rgba_sha256=hashlib.sha256(rgba).hexdigest(), png_sha256=hashlib.sha256(original).hexdigest(),
                  webp_sha256=hashlib.sha256(encoded).hexdigest(), exact_rgba_round_trip=True)
    if args.write:
        assert len(encoded) < len(original)
        args.png.with_suffix('.webp').write_bytes(encoded)
        args.png.unlink()
    print(json.dumps(result, ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
