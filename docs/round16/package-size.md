# 第十六轮 APK 拆包与删减

本文件所有大小均为字节。**没有运行 `assembleDebug`，没有生成本轮 APK。** 后置实测由外层终端完成。

## 基线实测

- 文件：`app/build/outputs/apk/debug/app-debug.apk`，46,874,750 bytes。
- SHA256：`5638df7fc7de3b7066bf274e0667117ac0179fa116b0fb1fd8be6b7e91644472`。
- 445 个有效 ZIP 条目。条目压缩后内容合计 41,054,745 bytes；物理文件另有 5,820,005 bytes 的 ZIP 头、签名、对齐及增量打包空闲区。逐条 local header 核算的条目间 gap 合计 5,673,188 bytes，其中包含对齐，不能把它全当作删功能或删代码的收益。
- 机器可读完整数据：[`apk-analysis.json`](apk-analysis.json)。

| 类别 | 解压后 | ZIP 内实际内容占用 | 条目数 |
|---|---:|---:|---:|
| DEX | 103,236,588 | 35,023,528 | 20 |
| 原生库 | 67,480 | 67,480 | 8 |
| Android 资源表 | 701,080 | 701,080 | 1 |
| 图片 | 1,828,769 | 1,828,769 | 65 |
| 字体 | 0 | 0 | 0 |
| 繁简转换及 NLP 词表 | 6,621,390 | 2,413,571 | 10 |
| 其他 assets | 2,975,365 | 891,748 | 50 |
| 其他 Android 资源（XML 等） | 181,652 | 81,792 | 172 |
| Manifest、元信息及其他 | 151,228 | 46,777 | 119 |

DEX 占 APK 文件约 74.72%，是主要来源。图片、原生库及资源表在基线以 ZIP STORED 方式存放，表中的两列因此相同。

| 大条目（按 ZIP 内容占用排序） | 解压后 | ZIP 内占用 |
|---|---:|---:|
| `classes.dex` | 41,225,800 | 10,309,433 |
| `classes18.dex` | 15,083,104 | 5,921,730 |
| `classes19.dex` | 10,599,820 | 4,401,627 |
| `classes20.dex` | 10,150,436 | 3,969,894 |
| `classes9.dex` | 6,524,180 | 2,626,843 |
| `classes16.dex` | 4,929,656 | 1,957,418 |
| `nlp/word_freq_dict.txt` | 5,420,827 | 1,922,459 |
| `classes5.dex` | 4,006,064 | 1,629,262 |
| `classes6.dex` | 2,842,396 | 1,101,197 |
| `res/drawable-nodpi-v4/kugou_music_logo.png` | 992,997 | 992,997 |

资源/素材中后续较大的条目还有 `resources.arsc`（701,080）、`data/dictionary/STPhrases.txt`（压缩后 406,190）、每日推荐 `model.glb`（291,999）、Emily Three.js（181,486）及歌词脚本（120,495）。后四项有实际功能引用，均保留。

## 本轮实际删减

1. 删除整库 `material-icons-extended` 依赖及其 11,105 个图标类；保留 `material-icons-core`。全模块/全 source set、显式 import（含 alias）和 `Icons.*` 使用扫描得到 53 种图标：25 个来自 core，28 个 extended 图标转为本地可审源码。四种原包名扩展属性保留原 API、24 dp / 24×24 viewport、逐条路径坐标/路径分段、黑色填充、描边默认和 AutoMirrored。首次读取建立矢量后缓存；SVG 路径首次解析存在一次性开销。未重画或删界面图标。版权和 Apache 2.0 许可保留。
2. 删除无实际 `@Preview` 或 tooling import 的 `ui-tooling`、`ui-tooling-preview` 直接依赖；一并省去 tooling-data 传递内容。不会删除崩溃抓取、渲染跟踪代码或帧率开关。
3. 仅在 APK 资源打包阶段精确排除 `nlp/word_freq_dict.txt`。这是 NLP 通用分词频率表；应用实际使用的 OpenCC 自有 ST/TS/TW 映射、配置、代码和其余资源均保留。下节有独立、直接调用转换库的实测证据。
4. `kugou_music_logo.png` 转为同资源名的**无损** WebP：1254×1254、992,997 → 716,164，减少 276,833（27.88%）。用 libwebp 解码结果逐字节比较所有 RGBA 通道，完全一致；不是缩分辨率或有损转换。`R.drawable.kugou_music_logo` 引用未变。全部 launcher/adaptive-icon 资源未改动。

原生库总共只有 67,480 bytes，四个 ABI 分别为 arm64-v8a 20,472、armeabi-v7a 13,116、x86 15,708、x86_64 18,184。为保留手机、旧 ARM 和模拟器兼容性，本轮保留四 ABI；没有为不足 0.15% 的收益砍架构。未启用 Debug R8/shrinkResources、未改签名、applicationId、版本、minSdk 或目标 SDK。需要播放/登录/数据库/玻璃/毛玻璃的依赖保留。

## 词频表排除验证

静态入口：应用仅 `ArtworkAndTextUtils.kt` 的 `ZhConv` 调用 `ZhConverterUtil.toSimple`；所有应用源码中没有 `CommonSegments`/`DefaultTrieTreeMap` 入口。缓存库字节码显示 `FastForwardSegment`/`TwFastForwardSegment` 调用有参 `CommonSegments.fastForward(OpenccTrieTreeMap/TwOpenccTrieTreeMap)`，这两个树从 OpenCC ST/TS/TW 转换表取词；无参 `fastForward()` → `DefaultTrieTreeMap` 才读取被排除的词频表。

实验证据：[`OpenccResourceProbe.java`](OpenccResourceProbe.java) 创建原始和仅剔除该文件的两套隔离 URLClassLoader。它直接调用 `ZhConverterUtil` 与 `ZhTwConverterUtil` 的 `toSimple` / `toTraditional`，**不经过应用捕获异常的 fallback**。从 OpenCC 全部 8 个字典文件取得所有 key/value 单词，加繁简/台用语/歌词/标点/emoji/扩展汉字样本，得到 96,125 个唯一样本，每变体 384,500 次、共 769,000 次转换。

- 两变体异常均为 0，输出 SHA256 相同：`e827502714557c2bdf1cf42de44833875aab4b57efcf6e07deef7d80ab2597d3`。
- 全量样本 SHA256：`119e7910283cfd265dfc4febe37660ec0d0628d9b8f50131bc78fba0d6696683`。
- ClassLoader 资源访问追踪两变体均只请求 `STCharacters.txt`、`STPhrases.txt`、`TSCharacters.txt`、`TSPhrases.txt`、`TWPhrases.txt`、`TWVariants.txt`，都没有请求 `word_freq_dict.txt`。
- 完整输出：[`opencc-resource-probe.txt`](opencc-resource-probe.txt)。

## 包大小预估与限制

**砍后 APK 大小、签名、版本、SHA256 均待外层 `./gradlew assembleDebug` 后实测。** 半包目标为 23,437,375 bytes；本轮没有达到这一目标的证据。

对缓存的、已存在的单依赖 DEX 做 raw DEFLATE level 6 统计（没有编译 DEX/APK）可得以下压缩量近似：extended 5,515,438；tooling 96,372；tooling-data 24,296；tooling-preview 9,065。再加词频表 1,922,459、图片实减 276,833，扣除替代图标和 notice 的保守 32,768 bytes 预算，**稳定删减预估约 7,811,695 bytes（16.67%），砍后约 39,063,055 bytes（39.06 MB / 37.25 MiB）**。

这是单依赖 DEX 近似，最终 merged DEX 的字串共享、压缩、代码变更和 ZIP 复用会改变结果。基线另有大量增量打包空闲区，若外层打包回收其中约 5.5 MB，则可能约 33,563,055 bytes（总减约 28.40%）；这部分是打包行为带来的潜在额外收益，**不能保证、不能计作本轮稳定删减、更不能说已实测达到该数值**。

剩余主要是实际应用代码、Compose/Material/Navigation、播放器、网络、Room/DataStore、歌词舞台等功能依赖。本轮没有启用缺乏真机和完整 Gradle 构建验证的 Debug 全量 R8，也没有删音源、舞台、推荐、雷达或语言转换来凑一半。单靠 ABI/字体/小图无法补足差额。

## 复现

以下均只读分析或 JVM 探针，不构建 APK，也不联网。

```bash
python3 docs/round16/analyze-apk.py app/build/outputs/apk/debug/app-debug.apk --estimate-round16

python3 docs/round16/extract-material-icons.py \
  --jar .codex-work/cache/gradle-user/caches/9.7.1/transforms/16e0a65b78922b6d0eb08621a668d2d7/transformed/material-icons-extended-release/jars/classes.jar \
  --core-jar .codex-work/cache/gradle-user/caches/9.7.1/transforms/0d331d395b0d25ed5cff9f4cdb3c5c31/transformed/material-icons-core-release/jars/classes.jar

java docs/round16/OpenccResourceProbe.java \
  .codex-work/cache/gradle-user/caches/modules-2/files-2.1/com.github.houbb/opencc4j/1.8.0/46fb249852f802704100c83a2f6617cb5d41b25f/opencc4j-1.8.0.jar \
  .codex-work/cache/gradle-user/caches/modules-2/files-2.1/com.github.houbb/heaven/0.1.169/a755816c26f3e7f46de7d170bca93e5f78af05f4/heaven-0.1.169.jar \
  .codex-work/cache/gradle-user/caches/modules-2/files-2.1/com.github.houbb/nlp-common/0.0.4/dd044b1ebc1237704e1d79ba455d67654f497f9e/nlp-common-0.0.4.jar \
  .codex-work/round16-validation/opencc
```

无损图片复现：从 `git show d2d6656:app/src/main/res/drawable-nodpi/kugou_music_logo.png` 写到临时 PNG，再运行 `python3 docs/round16/lossless-webp.py /tmp/<临时文件>.png`。默认仅分析，不写文件。像素/文件摘要见 [`lossless-webp.json`](lossless-webp.json)。
