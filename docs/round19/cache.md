# Round 19 cache implementation

## Scope and behavior

- `SettingsCacheSection` adds a playback-settings card with current cover-cache and audio-cache disk usage, separate clear actions, and the existing playback-cache preference. The cache status is refreshed every two seconds only while this section is active. File scans and SimpleCache calls run on `Dispatchers.IO`.
- The cover cache uses Coil's live cache API, clears its in-memory entries, then clears and reopens the same disk-cache owner. This preserves writes through already-created image loaders. The legacy disposable `image_cache` directory is cleared separately.
- The audio cache keeps the active Media3 `SimpleCache` and index open. Clearing removes its current resource keys under the existing cache-writer mutex, so active playback is not forced to reopen a deleted directory. Playback can repopulate immediately. Audio cache configuration was made suspend/IO so creating or resizing the Media3 cache cannot initialize its database on a page-gesture caller.
- The clear actions only touch disposable artwork and neighbor-audio caches. They retain downloaded music, manual covers, playlist/library snapshots, account data, and operation-log files.
- Recommendation rendering reads the retained Navidrome snapshot first and publishes it to Home immediately. A new-day/forced sync follows; successful rows replace the old display and transient errors leave the retained display intact. Home requests both recommendation collections concurrently. Navidrome recommendation work pauses and cancels in-flight requests when the settled Home surface is inactive; cached UI state remains visible on return. Navidrome playlist and playlist-song code already reads account-scoped local snapshots first and schedules stale refresh in its verification scope.

## Offline tests

Added ten JVM tests:

- `CacheFileOperationsTest` covers recursive byte totals, idempotent clearing, clear-then-write, missing-cache creation, and symlink isolation.
- `ReusableArtworkDiskCacheTest` exercises clear/reopen/rewrite several times using the same Coil cache owner.
- `CacheFirstRecommendationTest` covers stale-cache publication before a suspended sync, fresh-cache-only load, failed-sync retention, forced-refresh ordering, and refill after a missing cleared snapshot.

The Gradle test command attempted in this sandbox was:

```text
./gradlew testDebugUnitTest --tests com.songguomusic.app.data.cache.CacheFileOperationsTest --tests com.songguomusic.app.util.ReusableArtworkDiskCacheTest --tests com.songguomusic.app.data.sources.CacheFirstRecommendationTest --offline
```

It stopped before Gradle started tasks with `FileLockContentionHandler: Could not determine a usable wildcard IP for this machine`. The repository's round-19 offline compiler then compiled all current main Kotlin and Android-test Kotlin sources (both compilation logs exit 0). Its JUnit run executed 167 tests: 164 passed and 3 existing `NavidromeLocalHttpTest` cases failed because the sandbox rejects loopback `ServerSocket` binding (`Operation not permitted`). An isolated JUnit run passed all ten new cache tests (10 passed, 0 failed). This cached-dependency fallback is not a Gradle/AGP build; no APK was assembled.

## Validation limits

- No device is attached to this cache work, so cover/audio sizes, clear-and-refill playback, page gestures during Navidrome refresh, and account-level recommendation behavior are not device-tested.
- Cache usage is sampled every two seconds while settings is open. The displayed value is a disk snapshot and can move while background image loads/playback continue.
- Clear operations intentionally affect disposable media caches, not durable account-scoped playlist and recommendation snapshots. Navidrome playlist/song cache remains available to seed display after the user clears the media cache.
