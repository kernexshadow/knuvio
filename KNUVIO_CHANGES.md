# knuvio changes

Everything knuvio adds on top of [NuvioMedia/NuvioTV](https://github.com/NuvioMedia/NuvioTV). Each entry says why the change
exists, which files it touches, and how to remove it. Read this first when an upstream merge conflicts.

Files under `app/src/full/res`, `app/src/fullDebug/res`, `knuvio-branding/` and the knuvio workflow are knuvio-only and cannot
conflict. **Upstream files that knuvio edits** are the ones to watch:

| Upstream file | Changed by |
|---|---|
| `app/build.gradle.kts` | [K-02](#k-02-application-ids-and-updater-source), [K-12](#k-12-embedded-art-profile-and-compilation-status) |
| `app/src/main/java/com/nuvio/tv/updater/VersionUtils.kt` | [K-05](#k-05-knuvio-revisions-in-the-updater) |
| `core/player/dvmkv/{DefaultEbmlReader,EbmlProcessor,MatroskaExtractor}.java`, `baseline-prof.txt` | [K-09](#k-09-read-mkv-cues-in-one-go-upstream-pr-4700) |
| `PlayerRuntimeController{,Initialization}.kt`, `MetaDetailsViewModel.kt`, `StreamScreenViewModel.kt` | [K-10](#k-10-prewarm-the-first-playback-upstream-pr-4701) |
| `ui/screens/settings/UpdateChannelSettings.kt` (one line) | [K-12](#k-12-embedded-art-profile-and-compilation-status) |
| Usenet result, stream ranking and formatter files listed in K-13 and K-14 | [K-13](#k-13-usenet-result-details-upstream-pr-4821), [K-14](#k-14-template-formatting-for-usenet-results-upstream-pr-4823) |
| Player chapter files listed in K-15 | [K-15](#k-15-keep-chapters-with-play-next-episode-upstream-pr-4824) |
| Usenet sorting, ranking and phone preview files | K-16 |
| `core/usenet/{BuiltInUsenetService,NewznabProtocol}.kt`, `data/remote/api/TmdbApi.kt` | K-19, K-20, K-22 |
| Player screen, AutoSync preferences, status and settings | K-17 |
| `MainActivity.kt`, `ui/navigation/{NuvioNavHost,Screen}.kt`, `values/strings.xml` | K-17, K-18 |
| `core/player/SubtitleFileCache.kt`, `PlayerRuntimeControllerSubtitleTiming.kt`, `PlayerSidecarSubtitles.kt`, `PlayerRuntimeControllerTrackSelection.kt`, `autosync/{AutoSyncSubtitleHttp,AutomaticSubtitleSync}.kt`, `values{,-pt-rPT}/strings.xml` | K-21 |

Upstream status: **knuvio only** = not meant for upstream; **upstream PR #N** = proposed; **in upstream since X** = the change
can be dropped from knuvio after merging X.

Dropped because upstream now has them: K-07 built-in Usenet streaming (#4679), K-08 Blu-ray clips and discs in ExoPlayer
(#696) and K-11 AutoSync on Blu-ray clips (#4756), all in upstream since 1.2.0-beta.4. K-06 was never used.

`main` also holds upstream `dev` at `f656d5452` (33 commits after 1.2.0-beta.4), merged on request for `1.2.0-beta.4+k.1`,
an exception to merging only release tags. The next upstream release tag contains it and merges normally.

---

## K-01 Branding: icons, banner, app name, wordmarks

- **Why:** knuvio must be recognisable next to the official app on the same TV.
- **What:**
  - K launcher icon (all densities), splash mark (`app_logo_mark`), TV banner.
  - App name "knuvio" in every locale; debug builds show "knuvio Debug".
  - In-app wordmark (`app_logo_wordmark` plus the five themed variants) with the K mark.
  - The five alternative launcher icons and banners (arctic blue, emerald, rose gold, copper, graphite), recoloured K.
- **Files:** `app/src/full/res/**` (`mipmap-*`, `drawable/`, `drawable-nodpi/`, `values*/strings_knuvio.xml`),
  `app/src/fullDebug/res/values/strings_knuvio.xml`, `knuvio-branding/**` (source artwork and generator scripts).
- **Commits:** `a8d06b712`, `dce6f721c`, `f7e032b73`, `17e90709f`, `45174c883`.
- **Remove:** delete the files; the upstream resources in `app/src/main/res` take over.
- **Upstream status:** knuvio only.
- **Watch:** a new upstream locale with `app_name` needs its own `strings_knuvio.xml`; a new theme or icon option needs a
  regenerated variant (see `knuvio-branding/`). An overlay only replaces an upstream resource with the same qualifiers: if
  upstream moves an image to another folder (as 1.1.0-beta.9 moved the logos to `drawable-nodpi`), move the overlay and the
  script paths with it, or upstream's image wins on some screen densities.

## K-02 Application IDs and updater source

- **Why:** knuvio installs next to the official app, is signed with its own key, and must update from knuvio releases.
- **What:** `com.knuvio.tv` (full), `com.knuvio.app` (playstore), debug `com.knuviodebug.com` / `com.knuvio.appdebug`;
  `GITHUB_OWNER`/`GITHUB_REPO` = `kernexshadow`/`knuvio`.
- **Files:** `app/build.gradle.kts` (5 lines: two `applicationId`, the debug `variant.applicationId`, `GITHUB_OWNER`, `GITHUB_REPO`).
- **Commits:** `b3a8f4708`.
- **Remove:** revert the commit. Installed knuvio apps would then be replaced by, or conflict with, the official app.
- **Upstream status:** knuvio only. A configurable owner/repo (Gradle property with NuvioMedia as default) could be proposed
  upstream to shrink this diff.

## K-03 Upstream sync and release workflow

- **Why:** follow upstream releases without manual work, and publish signed APKs.
- **What:** `.github/workflows/knuvio-sync-release.yml`: scheduled merge of upstream release tags, manual `+k.N` revision builds,
  versionName stamping, disabling inherited workflows, signed release build and GitHub release. Details in `.claude/CLAUDE.md`.
- **Files:** `.github/workflows/knuvio-sync-release.yml`.
- **Commits:** `08f38f567`, `2ce5024ec`, `d89acd56a`, `720c09f89`.
- **Remove:** delete the workflow; releases then have to be built by hand.
- **Upstream status:** knuvio only.

## K-04 Project notes

- **Why:** keep how knuvio works, and why each change exists, next to the code.
- **Files:** `.claude/CLAUDE.md` (force-added: upstream's `.gitignore` ignores `CLAUDE.md`), `KNUVIO_CHANGES.md`.
- **Upstream status:** knuvio only.

## K-05 knuvio revisions in the updater

- **Why:** manual knuvio builds of the same upstream version (`+k.1`, `+k.2`, …) must be offered as updates, for betas and
  stable versions alike, while any newer upstream version still wins.
- **What:** `SemanticVersion` gets `knuvioRevision`, parsed from `+k` / `+k.N` build metadata and compared only when everything
  else is equal. Other build metadata stays ignored, so upstream's tests still pass.
- **Files:** `app/src/main/java/com/nuvio/tv/updater/VersionUtils.kt` (upstream file),
  `app/src/test/java/com/nuvio/tv/updater/KnuvioRevisionTest.kt` (knuvio-only tests).
- **Commits:** `42314d583`.
- **Remove:** revert the commit and stop publishing `+k.N` builds (the workflow's manual mode depends on it).
- **Upstream status:** knuvio only.
- **Watch:** upstream edits to `VersionUtils.kt` will conflict. Keep the `knuvioRevision` comparison as the last tie-breaker
  and run `:app:testFullDebugUnitTest --tests 'com.nuvio.tv.updater.*'`.

## K-09 Read MKV Cues in one go (upstream PR #4700)

- **Why:** a remux's Cues (seek index) holds 200,000 to 500,000 tiny elements, each fetched with several small reads:
  0.3-1.4 s before playback could start, on a SHIELD and a Strong Leap.
- **What:** [NuvioMedia/NuvioTV#4700](https://github.com/NuvioMedia/NuvioTV/pull/4700) by kernexshadow (head
  `a80fe6c5a`), cherry-picked unchanged: the Matroska extractor peeks the whole Cues element (up to 16 MiB) and walks it
  in memory; Cues it would not handle exactly as the reader does go back to the old element-by-element read.
- **Files:** upstream files edited: `core/player/dvmkv/{DefaultEbmlReader,EbmlProcessor,MatroskaExtractor}.java`,
  `app/src/main/baseline-prof.txt`. New tests `core/player/dvmkv/MatroskaWholeCuesTest.kt` and
  `app/src/test/java/android/util/SparseArray.java`.
- **Commits:** the cherry-pick of `a80fe6c5a`.
- **Remove:** revert that commit.
- **Upstream status:** upstream PR #4700 (open).
- **Watch:** cherry-pick new commits of the PR (`git rev-list --reverse --no-merges a80fe6c5a..<new head> ^upstream/dev`).

## K-10 Prewarm the first playback (upstream PR #4701)

- **Why:** the first playback after the app starts did one-time work before the first frame (codec and HDR caps for the
  Dolby Vision decision, native libraries, the playback HTTP client): 250-550 ms on a Strong Leap, 150 ms on a SHIELD.
- **What:** [NuvioMedia/NuvioTV#4701](https://github.com/NuvioMedia/NuvioTV/pull/4701) by kernexshadow (head
  `0ae8110fa`): that work runs once per process on a background thread when a details or stream screen opens, and the
  fixed 120 ms settle delay before building ExoPlayer is skipped when there is no previous player.
- **Files:** new `ui/screens/player/PlayerStartupPrewarm.kt`. Upstream files edited:
  `ui/screens/player/PlayerRuntimeController{,Initialization}.kt`, `ui/screens/detail/MetaDetailsViewModel.kt`,
  `ui/screens/stream/StreamScreenViewModel.kt`.
- **Commits:** the cherry-pick of `0ae8110fa`. Its conflict in `StreamScreenViewModel.init` with K-07 keeps both: the
  prewarm call first, as in the PR, then the Usenet blocks (in upstream since 1.2.0-beta.4). The 1.2.0-beta.3 merge's conflict in
  `MetaDetailsViewModel.init` also keeps both: the prewarm call first, then upstream's `applyTrailerHandoff()`.
- **Remove:** revert that commit.
- **Upstream status:** upstream PR #4701 (open).
- **Watch:** cherry-pick new commits of the PR (`git rev-list --reverse --no-merges 0ae8110fa..<new head> ^upstream/dev`).

## K-12 Embedded ART profile and compilation status

- **Why:** an update the user installs through Android's installer screen keeps that screen up and offers "Open"
  afterwards, but it carries no dex metadata, so ART only verifies the app at install time and the first launches are
  slow until background dexopt. ART Service (Android 14+, recent ART module) also reads a profile embedded in the APK at
  `assets/art-profile/baseline.prof` when there is no .dm. On a Google TV emulator (API 36), installing through the
  installer screen gave `speed-profile` with the embedded profile and `verify` without it. This tests the same on real
  Android 14 devices.
- **What:** the task that embeds the updater's per-API .dm files also copies the newest-format profile
  (`primary.prof`/`primary.profm` of the open-ended .dm entry) to `assets/art-profile/baseline.prof`/`.profm`, about
  44 KB. Settings → About gets an "App compilation (ART)" row below "Optimize updates during install": compiler filter,
  compilation reason (`install` with `speed-profile` = embedded profile used, `install-dm` = the updater's .dm,
  `verify` = no profile), ART module version and instruction set, read from the first 64 KB of the app's odex.
  Selecting the row reads it again.
- **Files:** new `ui/screens/settings/KnuvioArtCompilationRow.kt`, `res/values/strings_knuvio_art.xml`. Upstream files
  edited: `app/build.gradle.kts` (`EmbedUpdateDexMetadataTask`), `ui/screens/settings/UpdateChannelSettings.kt` (one line).
- **Remove:** revert its commit.
- **Results:** Google TV emulator API 36, ART module 360499999: `speed-profile`, reason `install`. Strong Leap S3 Pro,
  Android 14, ART module 340090000 (no mainline ART update): `verify`, reason `install`, so that ART ignores the embedded
  profile. Support depends on the ART module version, not the Android version.
- **Upstream status:** knuvio only, for now. The embedded profile costs about 44 KB and helps only devices with a recent
  ART module; using the installer screen for manual updates would need a per-device check, not just Android 14+.

## K-13 Usenet result details (upstream PR #4821)

- **Why:** a built-in Usenet result was named `4K • Usenet • <indexer>`, without the detail addon formatters give their
  results.
- **What:** [NuvioMedia/NuvioTV#4821](https://github.com/NuvioMedia/NuvioTV/pull/4821) by kernexshadow (head
  `27cc9a13c`), cherry-picked unchanged onto 1.2.0-beta.4: the name describes the video (resolution, service, quality,
  DV/HDR, codec, quality tier) and the details add the main audio track, up to two languages and the bitrate. With size
  badges on, a single video's size is left to its badge.
- **Files:** upstream files edited: `core/streams/StreamRanking.kt`, `core/usenet/{BuiltInUsenetService,NewznabProtocol,
  UsenetReleaseLabels}.kt`, `res/values{,-vi}/usenet_sources.xml`, and their tests.
- **Commits:** the cherry-picks of `655bccb78`, `65d80756e`, `27cc9a13c`.
- **Remove:** nothing to revert once upstream has it; the upstream merge already made the code identical.
- **Upstream status:** merged upstream as #4821, in upstream `dev` (merged into knuvio at `f656d5452`); drop this entry
  once a release contains it.
- **Watch:** cherry-pick new commits of the PR (`git rev-list --reverse --no-merges 27cc9a13c..<new head> ^upstream/dev`).

## K-14 Template formatting for Usenet results (upstream PR #4823)

- **Why:** users with built-in Usenet or media servers can customise their result text with the same templates as Debrid users.
- **What:** built-in Usenet and media servers have separate opt-in switches. Plex, Jellyfin, Emby and Silo supply
  stream details alongside the file name. The web editor offers a Detailed Preset and is available without a Debrid account.
- **Files:** `core/usenet`, `core/debrid`, the formatter web editor and config server, `data/mediaserver` providers,
  Debrid preferences, stream repository, settings screens, string resources, tests and `BUILT_IN_USENET.md`.
- **Commits:** replaced the earlier import through `952754769`, including its live preview, with the revised series
  `6774a62e1`, `5faa3f23e`, `d07346871`.
- **Upstream status:** [#4823](https://github.com/NuvioMedia/NuvioTV/pull/4823) is open at `d07346871`.
- **Remove:** reverse the upstream diff from `3c14893c1` to `d07346871` to remove the feature. Retire this entry once a release includes it.

## K-15 Keep chapters with Play Next Episode (upstream PR #4824)

- **Why:** when binging with Play Next Episode, chapters (the list and chapter-based skip intro) stopped showing after one
  or two episodes.
- **What:** [NuvioMedia/NuvioTV#4824](https://github.com/NuvioMedia/NuvioTV/pull/4824) by kernexshadow (head
  `3feea816d`), cherry-picked unchanged: mpv re-reads chapters on `chapter-list` changes once the new file is loaded;
  ExoPlayer's Matroska chapter probe retries transient failures; the HTTP episode switch resets the playback timeline.
- **Files:** upstream files edited: `ui/screens/player/{MatroskaChapterLoader,NuvioMpvSurfaceView}.kt` and the
  `PlayerRuntimeController*.kt` files (base, Chapters, Lifecycle, Mpv, MpvEvents, Observers, PlaybackEvents, Streams), and
  their tests.
- **Commits:** the cherry-pick of `3feea816d`.
- **Remove:** revert that commit.
- **Upstream status:** upstream PR #4824 (open).
- **Watch:** cherry-pick new commits of the PR (`git rev-list --reverse --no-merges 3feea816d..<new head> ^upstream/dev`).

## K-16 Usenet result ordering (upstream PR #4926)

- **Why:** equal-priority indexers should contribute results in size order. A byte-level difference between two
  results with the same displayed size should allow the next sorting key to decide.
- **What:** Best resolution first sorts by resolution, displayed size and numeric indexer priority. The phone preview
  uses the same size precision. Indexer list order still decides which duplicate is kept.
- **Files:** `core/usenet/NewznabProtocol.kt`, `core/streams/StreamRanking.kt`, the Usenet ranking and configuration
  under `core/server`, and their tests.
- **Upstream status:** [#4926](https://github.com/NuvioMedia/NuvioTV/pull/4926) merged into dev at `21c0e2475`.
- **Remove:** reverse the patch from `a0887f347` or retire this entry once a release includes it.

## K-17 On-screen AutoSync status (upstream PR #4929)

- **Why:** users can see the outcome of subtitle synchronisation during playback without opening the subtitle panel.
- **What:** an opt-in player overlay shows progress and results, with transparency and dot-only settings.
  After the first success, short rechecks stay quiet. A running sync pulses twice, then dims to 20 % opacity
  (never below the chosen transparency) until its result, which shows at the chosen opacity (`9a4014708` and
  `49903c9d4`, cherry-picked as `cdbd32406` and `ce376414f`).
- **Files:** `PlayerScreen.kt`, `player/autosync/AutoSync{Preferences,StatusOsd,SyncedLabel}.kt`,
  `AutoSyncSettingsItems.kt`, and English and Portuguese (Portugal) strings.
- **Upstream status:** [#4929](https://github.com/NuvioMedia/NuvioTV/pull/4929) is open at `49903c9d4`.
- **Remove:** reverse the upstream diff from `21c0e2475` to `49903c9d4` or retire this entry once a release includes it.

## K-18 Episode calendar (upstream PR #4945)

- **Why:** the library shows which shows are followed but not when their next episodes air, so following a series
  meant opening each one to look for new episodes.
- **What:** [NuvioMedia/NuvioTV#4945](https://github.com/NuvioMedia/NuvioTV/pull/4945) by tapframe (head
  `09d266946`), cherry-picked unchanged: a Calendar destination in the sidebar with Month and Agenda views. It
  follows up to 150 series — watched in the last 90 days first, then library entries — asks the installed meta
  addons for slim episode schedules and rechecks only series that are due or stale, with a backoff on failures.
  Up to 60 episodes are kept, from 62 days back, split around today. Snapshots are stored per profile and sync
  through the `sync_push_calendar_series` / `sync_pull_calendar_series` RPCs; without those functions the calendar
  stays local and the failure is logged. Later commits blur only unwatched episodes, follow the Continue Watching
  thumbnail and blur settings, list a repeated anime episode once, leave out dropped series, ask the next addon
  when a meta is empty, recheck schedules when the Continue Watching cache is cleared, and follow finished
  episodes and Simkl library statuses. The commits of skoruppa's PR #4993 (merged into the PR branch) follow up to
  50 recent never watched library series outside the cap and show their S1E1 in Continue Watching from a week
  before the premiere to 60 days after it, show the premiere badge in the agenda, and mark only S1E1 as a premiere
  while a later season's first episode gets the orange New Season colour. `09d266946` leaves out series that are
  only on MDBList dynamic, external or liked lists, fills the remaining places with the Next Up seeds of the
  progress source (series between seasons), keeps a series past the cap while a new episode is announced, counts
  one series under several ids once, and rechecks ended schedules monthly.
- **Files:** new `core/calendar/**`, `data/local/CalendarStore.kt`, `data/mapper/EpisodeScheduleMapper.kt`,
  `data/remote/dto/MetaScheduleResponseDto.kt`, `data/remote/supabase/SupabaseCalendarRemoteDataSource.kt`,
  `ui/screens/calendar/**`, `ui/screens/home/HomeLibraryPremieres.kt` and their tests. Upstream files edited:
  `MainActivity.kt`, `ui/navigation/{NuvioNavHost,Screen}.kt`, `MetaRepository{,Impl}.kt`,
  `LayoutPreferenceDataStore.kt`, `AccountLocalDataResetService.kt`, `ContinueWatchingSection.kt`,
  `HomeViewModelContinueWatching.kt`, `ui/screens/home/{HomeEpisodeShuffle,HomeScreen,HomeUiState,HomeViewModel,
  ModernHomeModels}.kt`, `LayoutCardSettings.kt`, `NetworkSettingsScreen.kt`, `ui/util/AirDateUtils.kt`,
  `values/strings.xml`, `values-pl/strings.xml`, and three Home tests that build `HomeViewModel`.
- **Commits:** the cherry-picks of `9056c26e9`, `67d9b24ea`, `6f35be29a`, `54c41a3ef` onto `537166240`
  (1.2.0-beta.4+k.2), applied without conflicts. The 11 commits of `54c41a3ef..7907e2964` — `46899452c`,
  `4a352b380`, `924b44cdd`, `28216f2ca`, `d3e3349b5`, `b5fda2f03`, `b60dfefd8`, `f6062d84c`, `7d9297252`,
  `bfaeb77e9`, `7907e2964`, without the `c8b73c41a` dev merge — were cherry-picked onto `9a68ac2a5`
  (1.2.0-beta.4+k.10), also without conflicts. `6ecf6c654`, `90641c968`, `d52915115` (from #4993) and
  `09d266946` were cherry-picked onto `4b820f523` (1.2.0-beta.4+k.12), without conflicts.
- **Tested:** the calendar, episode-schedule and Continue Watching image tests passed: 72 tests, 0 failures. The
  whole app compiled; the `c8b73c41a` dev merge was not imported. After the `09d266946` import, the calendar,
  episode-schedule, library premiere and Home enrichment tests passed: 92 tests, 0 failures. The calendar files
  match the PR head.
- **Remove:** revert those cherry-picks.
- **Upstream status:** upstream PR #4945 (open, head `09d266946`). Its base `3c14893c10` is 21 commits after the
  `f656d5452` merge, so the next upstream release tag may include it; retire this entry once one does.
- **Watch:** cherry-pick new commits (`git rev-list --reverse --no-merges 09d266946..<new head> ^upstream/dev`).
  Expect conflicts in `NuvioNavHost.kt`, `Screen.kt` and `values/strings.xml`, where knuvio also carries K-17
  strings. The calendar-sync contract test only guards JSON column names, not the deployed RPCs.

## K-19 Another series of the same name in Usenet results (upstream PR #4883)

- **Why:** when an ID search finds nothing, an episode is searched by title, which also returns other series of
  that name and releases whose episode is named like the series. Indexers also file one series under another's ID.
- **What:** [NuvioMedia/NuvioTV#4883](https://github.com/NuvioMedia/NuvioTV/pull/4883) (`e9764e9d3`),
  cherry-picked unchanged. A series' results whose name gives only years more than one away from its first air
  year or the searched season's are dropped, and so are another country's tags when TMDB knows a series of that
  name. Bare names go to a far better-known older namesake once one result names the newer series with its year
  or country. A series title that only follows the episode number no longer matches.
- **Files:** `core/usenet/{BuiltInUsenetService,NewznabProtocol}.kt`, `data/remote/api/TmdbApi.kt` and their tests.
- **Commits:** `9294349eb` onto `3e054822a` (1.2.0-beta.4+k.3), without conflicts.
- **Upstream status:** merged into dev at `0689d764f`; retire this entry once a release includes it.
- **Remove:** revert `9294349eb` (revert K-20 first).

## K-20 Longer names than a one-word series title (upstream PR #4957)

- **Why:** for a one-word series title, a title search returns every series whose name ends with that word, and
  the title check accepted any words before it. A one-word series listed dozens of other series' releases of the
  same episode number, some at 2160p.
- **What:** [NuvioMedia/NuvioTV#4957](https://github.com/NuvioMedia/NuvioTV/pull/4957) (`d7f4eaad7`),
  cherry-picked unchanged. A one-word series title takes at most one word before it, never an article. Numbers
  such as an upload's part count are not words of the name. A release of another series with a single word before
  the title still matches.
- **Files:** `core/usenet/NewznabProtocol.kt` and its test.
- **Commits:** `cbbe101a4`, on top of K-19, without conflicts.
- **Upstream status:** upstream PR #4957 (open).
- **Remove:** revert `cbbe101a4`.
- **Watch:** cherry-pick new commits (`git rev-list --reverse --no-merges d7f4eaad7..<new head> ^upstream/dev`).

## K-21 Subtitles delivered as ZIP archives (upstream PR #4963)

- **Why:** some subtitle addons serve a ZIP holding one subtitle under a subtitle URL and MIME type. The player read
  the archive as text and found no cues, so the subtitle stayed blank and AutoSync had no timings to align.
- **What:** a downloaded subtitle is recognised by its signature and a ZIP is extracted in memory. Other files and
  macOS metadata are skipped. When several `srt`, `vtt`, `ass`, `ssa`, `ttml` or `dfxp` files remain and their names
  carry episode tags (`S01E02`, `1x02`, `E02`), only the playing episode's count; none means no subtitle rather than
  another episode's. Otherwise the largest is used (the first of equal ones), so forced-only files lose to full ones
  and every caller picks the same file; AutoSync then aligns a subtitle made for another release. The playing season
  and episode reach every reader, and AutoSync's parsed-subtitle cache key, since a pack can share one URL. The archive and its expanded content are capped at
  8 MB, and AutoSync keeps its 4 MB cap on the subtitle. The player, AutoSync, audio sync and the external-player
  cache share this reader. RAR and 7z archives, ZIPs without a readable subtitle and oversized ZIPs raise
  `SubtitleArchiveException`: the player shows a toast instead of a silently blank subtitle, skips its download
  retries, and mpv no longer falls back to the archive URL.
- **Files:** new `core/player/SubtitleDownloadBody.kt`; edited `core/player/SubtitleFileCache.kt`,
  `ui/screens/player/{PlayerRuntimeControllerSubtitleTiming,PlayerSidecarSubtitles,PlayerRuntimeControllerTrackSelection}.kt`,
  `ui/screens/player/autosync/{AutoSyncSubtitleHttp,AutomaticSubtitleSync}.kt`,
  `ui/screens/player/PlayerRuntimeControllerAutomaticSubtitleSync.kt`, `PlayerViewModel.kt`,
  `audiosync/{AudioSyncFallback,AudioSubtitleSyncController}.kt`, `ui/screens/stream/StreamScreenViewModel.kt`,
  `AutoSyncSubtitleHttpTest.kt`, new `SubtitleSeasonPackTest.kt`, and two English and Portuguese (Portugal) strings.
- **Tested:** a real single-subtitle ZIP (Windows-1252 SRT) gave 0 cues before and 1296 cues after, in both the
  player parser and AutoSync, identical to the extracted file. One movie's 25 results from a Portuguese subtitle
  addon on 2026-12-01: 3 plain SRT, 22 ZIP, no RAR. Of the ZIPs, 13 hold one subtitle and 9 several; three of those
  look like CD1/CD2 halves only, where the largest is still just the first half. Season packs: on the TV emulator, a
  three-episode ZIP served from one URL, ordered E03 (largest), E02, E01, gave S01E01 its own subtitle.
- **Upstream status:** [#4962](https://github.com/NuvioMedia/NuvioTV/issues/4962) /
  [#4963](https://github.com/NuvioMedia/NuvioTV/pull/4963) (open, head `e3df2ce0d`, season packs added on review) carries the archive reader without the
  toast and its two strings, which stay knuvio only. When it merges, keep the toast on top of the upstream code.
- **Remove:** revert the three K-21 commits.

## K-22 Same-name series' episodes told apart by air date and name (upstream PR #4991)

- **Why:** #4883 drops bare names only when the newer namesake is far better known, and two series of one name can be
  about equally known. Groups then post both without a year, so each series' list showed the other's episode.
- **What:** [NuvioMedia/NuvioTV#4991](https://github.com/NuvioMedia/NuvioTV/pull/4991) (`871cb1c07`, `a6f23c6dc`),
  cherry-picked unchanged. When another series of the name has the searched episode number, its episode and the
  series' own are looked up on TMDB (best known first, at most three, waiting at most 1.5 s inside the existing 3 s).
  A bare name that gives one episode's name goes to that series. Otherwise a release posted before an episode aired is
  not that episode. One posted in the 90 days after a later namesake's episode aired is taken for it when that series
  has at least half the votes. Later bare names are re-posts of either series, and go to the later one only when it has
  twice the votes. Tagged and obfuscated names, and packs of several seasons, are decided as before.
- **Files:** `core/usenet/{BuiltInUsenetService,NewznabProtocol}.kt` and their tests.
- **Commits:** `1ae7ce046` onto `a3c398513` (1.2.0-beta.4+k.9), then `90ecd1c88` onto `4cddcb282` (after +k.11), both
  without conflicts. The second keeps the older series' re-posts: a tester found the older series' season 1 Blu-ray
  remuxes missing, because the later series' season 1 had aired before they were posted.
- **Tested:** `:app:testFullDebugUnitTest --tests 'com.nuvio.tv.core.usenet.*'` passed: 236 tests, 0 failures, both
  times. On the first commit, the first run crashed in the C2 compiler thread of the Microsoft OpenJDK 21 (unrelated
  `NntpProviderTunerTest`); the rerun with `-XX:TieredStopAtLevel=1` passed.
- **Upstream status:** upstream PR #4991 (open, draft at `a6f23c6dc`).
- **Remove:** revert `90ecd1c88`, then `1ae7ce046`.
- **Watch:** cherry-pick new commits (`git rev-list --reverse --no-merges a6f23c6dc..<new head> ^upstream/dev`).
