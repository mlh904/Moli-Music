#!/usr/bin/env python3
"""Reproducible render-site inventory; not a runtime RenderNode/GPU measurement.

The three revisions are inventoried over the same main UI source glob. A scenario
is only a declared list of path files: it deliberately is not called a same-screen
count because composition state, lazy layouts, overlays and renderer-created
nodes cannot be established from source expressions alone.
"""
from pathlib import Path
import argparse
import json
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
UI = 'app/src/main/java/com/songguomusic/app/ui/'
ORIGINAL = 'ac051fc9d06412c5238e444256f8c22f0ab0aefd'
BASELINE = '8f8a474eea2adc5068f1cfc2481bd418437bf925'
PATTERNS = {
    'graphicsLayer_allocations': r'\brememberGraphicsLayer\s*\(',
    'graphicsLayer_blocks': r'\.graphicsLayer\s*\{',
    'graphicsLayer_empty': r'\.graphicsLayer\s*\(\s*\)',
    'create_graphics_layer_calls': r'\bcreateGraphicsLayer\s*\(',
    'offscreen_compositing_assignments': r'compositingStrategy\s*=\s*CompositingStrategy\.Offscreen',
    'graphics_layer_record_calls': r'\.record\s*(?:\(|\)\s*\{)',
    'glass_backdrop_capture_calls': r'(?<!fun Modifier\.)\bcaptureGlassBackdrop\s*\(',
    'demo_glass_calls': r'(?<!fun Modifier\.)\.demoLiquidGlass\s*\(',
    'clear_glass_calls': r'(?<!fun Modifier\.)\bclearLiquidGlass\s*\(',
    'explicit_shadow_calls': r'(?<!fun Modifier\.)\.shadow\s*\(',
    'glass_outline_shadow_calls': r'(?<!fun Modifier\.)\bglassOutlineShadow\s*\(',
    'unified_glass_shadow_calls': r'(?<!fun Modifier\.)\bunifiedPlaybackGlassShadow\s*\(',
    'clip_modifier_calls': r'\.clip\s*\(',
    'clip_layer_assignments': r'\bclip\s*=\s*(?:true|p\s*<\s*1f)',
    'clip_to_bounds_calls': r'\.clipToBounds\s*\(',
    'canvas_nodes': r'(?<![A-Za-z])\bCanvas\s*\(',
    'explicit_save_layer_calls': r'\.saveLayer\s*\(',
    'draw_with_content': r'\.drawWithContent\s*\{',
    'draw_with_cache': r'\.drawWithCache\s*\{',
    'artwork_image_calls': r'\bArtworkImage\s*\(',
    'async_image_calls': r'\bAsyncImage\s*\(',
    'image_calls': r'(?<![A-Za-z])\bImage\s*\(',
    'offscreen_card_cache_calls': r'(?<!fun Modifier\.)\.cacheHomeCardRaster\s*\(',
    'mosaic_live_tile_calls': r'(?<!fun )\bRecommendationCoverTiles\s*\(',
    'playlist_wall_artwork_calls': r'(?<!fun )\bPlaylistWallArtwork\s*\(',
    'runtime_shader_construction_sites': r'\bRuntimeShader\s*\(',
    'runtime_shader_effect_sites': r'createRuntimeShaderEffect\s*\(',
    'runtime_shader_uniform_updates': r'\.set(?:Float|Int)Uniform\s*\(',
    'runtime_shader_uniform_buffers': r'\.setUniformBuffer\s*\(',
    'runtime_shader_effect_applications': r'\brenderEffect\s*=',
    'blur_effect_construction_sites': r'createBlurEffect\s*\(',
    'agsl_main_entrypoints': r'\b(?:half4|float4)\s+main\s*\(',
    'shader_uniform_declarations': r'\buniform\s+shader\s+\w+\s*;',
    'agsl_texture_eval_calls': r'\b\w+\s*\.\s*eval\s*\(',
}
SCENARIOS = {
    'HOME_PATH_FILES': [
        'ui/AppRoot.kt', 'ui/screens/home/HomeScreen.kt',
        'ui/components/HomeFlowBackground.kt',
        'ui/components/chrome/SongChromeBottomNavigation.kt',
    ],
    'HOME_RECOMMENDATION_PATH_FILES': ['ui/screens/home/HomeScreen.kt'],
    'HOME_WEEKLY_WALL_PATH_FILES': [
        'ui/screens/home/HomeScreen.kt', 'ui/screens/home/HomeListeningWall.kt',
        'ui/screens/home/HomeListeningWallSongGallery.kt',
        'ui/components/HomeFlowBackground.kt',
    ],
    'SETTINGS_MENU_PATH_FILES': [
        'ui/screens/settings/SettingsScreen.kt',
        'screens/settings/SettingsCategoryExpansion.kt',
        'ui/screens/settings/SettingsNavigationHeader.kt',
        'ui/screens/settings/SettingsCategories.kt',
    ],
    'SETTINGS_MUSIC_SOURCES_DETAIL_PATH_FILES': [
        'ui/screens/settings/SettingsScreen.kt',
        'screens/settings/SettingsCategoryExpansion.kt',
        'ui/screens/settings/SettingsNavigationHeader.kt',
        'ui/screens/settings/MusicDataSourcesSection.kt',
    ],
    'PLAYLIST_DETAIL_PATH_FILES': [
        'screens/playlist/PlaylistWallScene.kt',
        'screens/playlist/PlaylistWallArtwork.kt',
        'screens/playlist/PlaylistWallDrawing.kt',
        'ui/screens/playlist/PlaylistDetailChrome.kt',
    ],
    'ARCHIVE_WALL_PATH_FILES': [
        'ui/screens/home/MusicTimeArchiveScreen.kt',
        'ui/screens/home/HomeArchiveCoverCalendar.kt',
        'ui/screens/home/ArchiveSectionCards.kt',
        'ui/screens/home/ArchiveFullSections.kt',
        'ui/components/HomeFlowBackground.kt',
    ],
}
RENDER_CORE_FILES = [
    'components/DemoLiquidGlass.kt',
    'components/LiquidGlassMaterial.kt',
    'components/GlassOpticsAndBackdrop.kt',
    'components/GlassDialogAndSceneHelpers.kt',
    'components/CoverAmbientGlass.kt',
    'motion/SurfaceAndPageMotion.kt',
    'screens/settings/SettingsCategoryExpansion.kt',
    'screens/playlist/PlaylistWallArtwork.kt',
    'screens/playlist/PlaylistWallDrawing.kt',
    'screens/playlist/PlaylistWallScene.kt',
    'screens/home/HomeArchiveCoverCalendar.kt',
    'components/SoftLiquidIcons.kt',
]

def git(*args):
    return subprocess.check_output(['git', *args], cwd=ROOT, text=True)


def files(ref):
    if ref == 'worktree':
        return sorted(p for p in (ROOT / UI).rglob('*.kt'))
    return [ROOT / p for p in git('ls-tree', '-r', '--name-only', ref, '--', UI).splitlines()
            if p.endswith('.kt')]


def sources(ref):
    return {str(p.relative_to(ROOT)): p.read_text() if ref == 'worktree'
            else git('show', f'{ref}:{str(p.relative_to(ROOT))}') for p in files(ref)}


def source_path(path):
    return path if path.startswith(UI) else UI + path.removeprefix('ui/')


def line_number(text, offset):
    return text.count('\n', 0, offset) + 1


def count_sites(text, pattern):
    return [line_number(text, match.start()) for match in re.finditer(pattern, text)]


def metric(texts, paths, pattern):
    sites = {path: count_sites(texts[path], pattern) for path in paths if path in texts}
    sites = {path: lines for path, lines in sites.items() if lines}
    return {'calls': sum(map(len, sites.values())), 'sourceFiles': len(sites), 'sites': sites}


def inventory(ref):
    texts = sources(ref)
    return {
        'kind': 'MAIN_UI_SOURCE_CALL_EXPRESSIONS',
        'sourceFiles': len(texts),
        'metrics': {name: metric(texts, texts, pattern) for name, pattern in PATTERNS.items()},
    }


def scenario(texts, name):
    paths = [source_path(path) for path in SCENARIOS[name]]
    return {
        'kind': 'DECLARED_PATH_FILES_NOT_SIMULTANEOUS_SCREEN',
        'files': paths,
        'missingFiles': [path for path in paths if path not in texts],
        'metrics': {name: metric(texts, paths, pattern) for name, pattern in PATTERNS.items()},
    }


def added_expression_counts(before, after):
    if after == 'worktree':
        before_data = sources(before)
        after_data = sources(after)
        import difflib
        added = '\n'.join(line[1:] for path in sorted(after_data)
                          if path in before_data
                          for line in difflib.unified_diff(before_data[path].splitlines(),
                              after_data[path].splitlines(), n=0)
                          if line.startswith('+') and not line.startswith('+++'))
    else:
        diff = git('diff', '--unified=0', before, after, '--', UI)
        added = '\n'.join(line[1:] for line in diff.splitlines()
                          if line.startswith('+') and not line.startswith('+++'))
    return {name: len(re.findall(pattern, added)) for name, pattern in PATTERNS.items()}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--output', type=Path)
    args = parser.parse_args()
    refs = (ORIGINAL, BASELINE, 'worktree')
    texts = {ref: sources(ref) for ref in refs}
    report = {
        'kind': 'SOURCE_STATIC_INVENTORY_NOT_RUNTIME_HWUI_OR_GPU_TRACE',
        'originalCommit': ORIGINAL,
        'baselineCommit': BASELINE,
        'workingTreeHead': git('rev-parse', 'HEAD').strip(),
        'scope': UI + '**/*.kt',
        'runtimeSameScreenCounts': None,
        'limitations': [
            'Counts are source call expressions, not RenderNodes, GPU passes or simultaneous layers.',
            'Path-file scenarios include helpers, inactive branches and mutually exclusive branches.',
            'Compose/renderers can create internal layers and sample backdrops that have no matching source expression.',
            'Lazy lists, window overlays and navigation transitions make simultaneous counts state-dependent.',
            'Runtime counts require a device composition/RenderNode dump and GPU trace; neither was available.',
            'No APK, device, FrameMetrics, Perfetto or systrace sample was produced by this script.',
        ],
        'revisions': {ref: inventory(ref) for ref in refs},
        'pathFileScenarios': {
            name: {ref: scenario(texts[ref], name) for ref in refs} for name in SCENARIOS
        },
        'addedExpressionCounts': {
            'original_to_round22': added_expression_counts(ORIGINAL, BASELINE),
            'round22_to_worktree': added_expression_counts(BASELINE, 'worktree'),
        },
        'renderCoreFiles': {
            ref: {
                path: {
                    'sha256': __import__('hashlib').sha256(texts[ref][source_path(path)].encode()).hexdigest(),
                    'lineCount': len(texts[ref][source_path(path)].splitlines()),
                }
                for path in RENDER_CORE_FILES if source_path(path) in texts[ref]
            }
            for ref in refs
        },
    }
    text = json.dumps(report, indent=2, ensure_ascii=False) + '\n'
    if args.output:
        args.output.write_text(text)
    else:
        print(text, end='')

if __name__ == '__main__':
    main()
