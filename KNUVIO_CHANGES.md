# knuvio changes

Everything knuvio adds on top of [NuvioMedia/NuvioTV](https://github.com/NuvioMedia/NuvioTV). Each entry says why the change
exists, which files it touches, and how to remove it. Read this first when an upstream merge conflicts.

Files under `app/src/full/res`, `app/src/fullDebug/res`, `knuvio-branding/` and the knuvio workflow are knuvio-only and cannot
conflict. **Upstream files that knuvio edits** are the ones to watch:

| Upstream file | Changed by |
|---|---|
| `app/build.gradle.kts` | [K-02](#k-02-application-ids-and-updater-source), [K-12](#k-12-embedded-art-profile-and-compilation-status) |
| `app/src/main/java/com/nuvio/tv/updater/VersionUtils.kt` | [K-05](#k-05-knuvio-revisions-in-the-updater) |
| `PlayerRuntimeController{,Initialization}.kt`, `MetaDetailsViewModel.kt`, `StreamScreenViewModel.kt` | [K-10](#k-10-prewarm-the-first-playback-upstream-pr-4701) |
| `ui/screens/settings/UpdateChannelSettings.kt` (one line) | [K-12](#k-12-embedded-art-profile-and-compilation-status) |
| Player screen, AutoSync preferences, status and settings | K-17 |
| `PlayerRuntimeControllerSubtitleTiming.kt`, `PlayerRuntimeControllerTrackSelection.kt`, `PlayerSidecarSubtitles.kt`, `values{,-pt-rPT}/strings.xml` | K-21 |
| `core/player/DolbyVision{ExtractorsFactory,MatroskaTransformer}.kt`, `core/player/dvmkv/MatroskaExtractor.java`, `cpp/dovi_bridge.cpp`, `DoviBridge.kt` | [K-24](#k-24-dv7-fel-handling-with-hybrid-hdr10-fallback-upstream-pr-5100), [K-25](#k-25-hdr10-to-dolby-vision-81-conversion) |
| `PlayerRuntimeController{,Initialization,PlaybackEvents}.kt`, `DeviceLocalPlayerPreferences.kt`, `PlaybackSettings*.kt`, `PlaybackVideoSettings.kt`, `values/strings.xml` | K-24, K-25 |
| `HevcHdr10PlusStripper.kt`, `HevcDvRpuStripper.kt`, `HardwareVideoDecoderSelector.kt`, `PlayerRuntimeControllerObservers.kt` | K-24, K-25 |
| Tracking/ratings files (`TrackingRatings.kt`, `TraktSettingsDataStore.kt`, `MetaDetailsScreen.kt`, `NuvioNavHost.kt`, `TrackingSettings*.kt`) | K-26 |
| `core/di/NetworkModule.kt`, `data/repository/SimklIdResolver.kt`, `data/simkl/{AndroidSimklAuthStorage,OkHttpSimklEngine,SimklApiClient,SimklApiMetadata,SimklAuthModels,SimklAuthRepository,SimklAuthStorage,SimklSyncRepository}.kt`, `ui/screens/settings/{SimklSettingsConnectionPolicy,SimklSettingsViewModel,TrackingProviderDialogs,TrackingSettingsScreen}.kt`, `values/strings.xml`, `local.example.properties` | [K-28](#k-28-simkl-auth-v2-dual-client-support-upstream-pr-5082) |
| `data/simkl/SimklRewatchMode.kt`, `values/strings.xml` (one string) | [K-32](#k-32-watched-threshold-before-a-late-credits-marker-upstream-pr-5548) |
| `core/calendar/CalendarTargets.kt` and its tests | [K-33](#k-33-own-mdblist-lists-stay-out-of-the-calendar) |

Upstream status: **knuvio only** = not meant for upstream; **upstream PR #N** = proposed; **in upstream since X** = the change
can be dropped from knuvio after merging X.

`1.2.0-beta.5` fails three of its own unit tests here: `HeroMetadataFormatterTest` (two, since `android.icu` returns null under `unitTests.isReturnDefaultValues`) and `SearchViewModelSuggestionsTest` (clearing the field keeps the suggestions). Those files match upstream exactly, so they are not merge regressions; the updater tests pass and the release build is unaffected.

Dropped because upstream now has them: K-07 built-in Usenet streaming (#4679), K-08 Blu-ray clips and discs in ExoPlayer
(#696) and K-11 AutoSync on Blu-ray clips (#4756), all in upstream since 1.2.0-beta.4; K-09 Cues reading (#4700),
K-13 result details (#4821), K-14 formatter templates (#4823), K-15 chapters with Play Next Episode (#4824), K-16 result
ordering (#4926), K-18 episode calendar (#4945), K-19 same-name series (#4883), K-20 one-word series titles (#4957) and
K-22 namesake air dates (#4991), all in 1.2.0-beta.5. K-21's archive reader is in 1.2.0-beta.5 too; only its toast stays.
K-23 Dolby Vision RPU metadata (#5094) is in 1.2.0-beta.6, where K-24 and K-25 were rebased onto it in merge `56232ae17`.
K-27 Usenet engine memory and provider in the stats HUD (#5284) is in 1.2.0-beta.10. K-30 low-RAM launch animation (#5392) was
closed upstream on 2026-12-22 in favour of #5405, also in 1.2.0-beta.10; its files match upstream again. K-06 was never used.

`main` followed release tags; the `f656d5452` dev merge made for `1.2.0-beta.4+k.1` is contained in `1.2.0-beta.5`, and
`1.2.0-beta.6` merged normally on 2026-12-09 with K-24 and K-25 rebased onto #5094. `1.2.0-beta.7` (2026-12-16) contains
#5030, #5159 and #5167, so those parts of K-26 were dropped; it also removed the "Thorough Auto Sync Search" toggle, and
the merge keeps K-17's on-screen status rows in its place. `1.2.0-beta.9` merged on 2026-12-20; its only conflict was the
`LibassRenderMode` import in `PlayerSidecarSubtitles.kt`, where both imports are kept, and the `skipClearancePx` read in
K-17's AutoSync OSD, which now needs `.floatValue` after upstream turned that variable into a `FloatState`. None of the open
PR entries above reached that release.

`1.2.0-beta.10` merged on 2026-12-25. K-24 and K-25 conflicted with the DV 8.03 seek priming (#5422) in
`MatroskaExtractor.java` and in the imports of `HardwareVideoDecoderSelector.kt`, and with the full-buffer rebuild in
`scheduleDeferredPlayerReinitialize`. Both sides are kept: upstream's `analyzePendingTracksEarly` (DTS and DV primer) runs
before the DV7 FEL and HDR10+ scans, each of which resets the peek position first, and the helper takes both
`flushPlaybackState` and `startPaused`. Upstream now publishes the declared MKV frame rate on the `Format` (`311e6e1c2`), so
promoted K-25 tracks carry it too; `MatroskaHdr10PlusDv81Test` expects that instead of an unset rate.

`1.2.0-beta.11` merged on 2026-12-31. The automatic sync had failed since 2026-12-29 because K-31 and upstream's own fix for
laced DTS-HD (`bc88cbf17`, `7bd4f2a33`) changed the same scan in `MatroskaExtractor.java`. K-31 was reverted before the merge
and is retired. The one conflict left was two groups of new functions at the same place, the K-24 and K-25 scans and upstream's
`peekDtsMimeType` and `withDtsHeader`; both are kept. None of the open PR entries above reached that release.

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
  versionName stamping, disabling inherited workflows, signed release build and GitHub release.
- **Files:** `.github/workflows/knuvio-sync-release.yml`.
- **Commits:** `08f38f567`, `2ce5024ec`, `d89acd56a`, `720c09f89`.
- **Remove:** delete the workflow; releases then have to be built by hand.
- **Upstream status:** knuvio only.

## K-04 Project notes

- **Why:** keep how knuvio works, and why each change exists, next to the code.
- **Files:** `KNUVIO_CHANGES.md`. Working notes live in the local `AGENTS.md`, which upstream's `.gitignore` ignores.
  `.claude/CLAUDE.md` was removed on 2026-12-21: it was outdated and kept `AGENTS.md` from being read.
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

## K-17 On-screen AutoSync status (upstream PR #4929)

- **Why:** users can see the outcome of subtitle synchronisation during playback without opening the subtitle panel.
- **What:** an opt-in player overlay shows progress and results, with transparency and dot-only settings.
  After the first success, short rechecks stay quiet. A running sync pulses twice, then dims to 20 % opacity
  (never below the chosen transparency) until its result, which shows at the chosen opacity (`9a4014708` and
  `49903c9d4`, cherry-picked as `cdbd32406` and `ce376414f`).
- **Files:** `PlayerScreen.kt`, `player/autosync/AutoSync{Preferences,StatusOsd,SyncedLabel}.kt`,
  `AutoSyncSettingsItems.kt`, and English and Portuguese (Portugal) strings.
- **Upstream status:** [#4929](https://github.com/NuvioMedia/NuvioTV/pull/4929) is open at `49903c9d4`.
- **Watch:** `1.2.0-beta.7` removed the thorough-search toggle from `AutoSyncSettingsItems.kt`; the OSD rows now follow
  the tolerance slider directly, and its strings sit next to upstream's subtitle-sync panel strings.
- **Remove:** reverse the upstream diff from `21c0e2475` to `49903c9d4` or retire this entry once a release includes it.

## K-21 Toast for an unreadable subtitle archive

- **Why:** when a subtitle URL serves a RAR or 7z archive, or a ZIP holding no readable subtitle, the player used to stay
  silently blank; nothing told the viewer why.
- **What:** the archive reader is upstream since 1.2.0-beta.5
  ([NuvioMedia/NuvioTV#4963](https://github.com/NuvioMedia/NuvioTV/pull/4963)). knuvio keeps the toast that says why
  the subtitle cannot be used, from the player download, the mpv subtitle cache and the sidecar path, and the download
  retries it skips.
- **Files:** `ui/screens/player/{PlayerRuntimeControllerSubtitleTiming,PlayerRuntimeControllerTrackSelection,PlayerSidecarSubtitles}.kt`
  and `values{,-pt-rPT}/strings.xml`.
- **Upstream status:** the toast and its two strings are knuvio only; the archive reader is in 1.2.0-beta.5.
- **Remove:** drop the `showSubtitleArchiveError` calls and function and the two strings.

- **Watch:** cherry-pick new commits (`git rev-list --reverse --no-merges a6f23c6dc..<new head> ^upstream/dev`).

## K-24 DV7 FEL handling with hybrid HDR10+ fallback (upstream PR #5100)

- **Why:** Profile 7 FEL MKV streams lose the full enhancement layer when converted to DV 8.1, and hybrid FEL streams
  that also carry HDR10+ can look better in native HDR10+ on a TV that supports it.
- **What:** [NuvioMedia/NuvioTV#5100](https://github.com/NuvioMedia/NuvioTV/pull/5100) by kernexshadow (open): a
  device-local "DV7 FEL Handling" setting (Off, "Prefer HDR10+ (hybrid FEL)", "HDR10 / HDR10+ (all FEL)"), active in
  the Auto and Convert to DV8.1 modes. An opt-in early peek of the leading Profile 7 RPU and HDR10+ SEI samples before
  `endTracks()` keeps MEL in Dolby Vision and routes FEL tracks by policy, per Matroska track, with late fallback on
  unlaced HEVC IRAP keyframes. `5a3c263ca` keeps the deferred supplemental size prefix across an IOException resume;
  `398442942` clarifies the Stream Info labels for DV base-layer and hybrid HDR10+ fallback.
- **Files:** new tests `DolbyVisionFelFallbackTest`, `MatroskaDolbyVisionFelFallbackTest`. Upstream files edited:
  `core/player/{DolbyVisionExtractorsFactory,DolbyVisionMatroskaTransformer,DolbyVisionRpuMetadata,HevcDvRpuStripper,HevcHdr10PlusStripper}.kt`,
  `core/player/dvmkv/MatroskaExtractor.java`, `data/local/DeviceLocalPlayerPreferences.kt`,
  `ui/screens/player/PlayerRuntimeController{Initialization,PlaybackEvents}.kt`,
  `ui/screens/settings/{PlaybackSettingsModel,PlaybackSettingsScreen,PlaybackSettingsSections,PlaybackSettingsViewModel,PlaybackVideoSettings}.kt`,
  `values/strings.xml` (eight strings) and the tests `PlaybackSettingsOrganizationTest`, `DeviceLocalPlayerPreferencesTest`.
- **Commits:** the cherry-picks of `9954c709d`, `5a3c263ca` and `398442942` as `201a7c3d8`, `7170718bd` and
  `2f7586a05`, rebased onto `1.2.0-beta.6` in merge `56232ae17`.
- **Remove:** revert K-25 first, then the K-24 changes on top of the `1.2.0-beta.6` merge (`7170718bd` and `201a7c3d8`).
- **Upstream status:** upstream PR #5100 (open, head `398442942`); `5a3c263ca` is included in the branch.
- **Watch:** cherry-pick new commits (`git rev-list --reverse --no-merges 398442942..<new head> ^upstream/dev`).

## K-25 HDR10+ to Dolby Vision 8.1 conversion

- **Why:** a Dolby Vision display without HDR10+ shows HDR10+ streams as static HDR10; converting the HDR10+ dynamic
  metadata into a Profile 8.1 RPU keeps per-scene tone mapping on those displays.
- **What:** a device-local "Convert HDR10+ to Dolby Vision" setting (Off; Auto for Dolby Vision displays without
  HDR10+ on Android 10+; Always when DV 8.1 can be output). An HEVC Main 10 PQ MKV track with HDR10+ and no native DV
  signalling is promoted to `video/dolby-vision` (`dvhe.08.LL`) before `endTracks()`: ST 2094-40 SEI is removed and
  every access unit ends with a bit-exact Profile 8.1 CMv2.9 RPU (L1, L5, L6) mapped from HDR10+. Promoted tracks are
  decoded DV-only; a circuit breaker rebuilds the stream once as plain HEVC at the same position on a conversion or
  decoder failure. Stream info and the HDR label report the conversion. With the setting off nothing changes.
  `77c279808` adds a read-only libdovi JNI field dump and an instrumented test that checks the RPU serializer against
  libdovi; `5751a1628` addresses the review findings (same content as `005ccde22` on the rebased branch).
- **Files:** new `core/player/{DolbyVisionLevelResolver,DolbyVisionProfile81RpuEncoder,Hdr10PlusSeiParser,Hdr10PlusToDolbyVisionMapper,HevcSpsColorParser,Hdr10PlusDv81Promotion,Hdr10PlusToDv81Config}.kt`,
  `ui/screens/player/{Hdr10PlusDv81DecoderSelection,Hdr10PlusDv81Playback}.kt`, their unit tests and
  `androidTest/.../DolbyVisionProfile81RpuEncoderLibdoviTest.kt`. Upstream files edited: `cpp/dovi_bridge.cpp`,
  `core/player/{DoviBridge,DolbyVisionExtractorsFactory,DolbyVisionMatroskaTransformer,HevcHdr10PlusStripper}.kt`,
  `core/player/dvmkv/MatroskaExtractor.java`, `data/local/DeviceLocalPlayerPreferences.kt`,
  `ui/screens/player/{HardwareVideoDecoderSelector,PlayerRuntimeController,PlayerRuntimeControllerInitialization,PlayerRuntimeControllerObservers,PlayerRuntimeControllerPlaybackEvents}.kt`,
  the five `ui/screens/settings/Playback*` files of K-24 and `values/strings.xml` (eight strings after the DV7 FEL block).
- **Commits:** the cherry-picks of `711dffd0c`, `bea93dc46`, `44346a55c`, `77c279808` and `5751a1628` as `b706742d3`,
  `064d99acc`, `d65ce35cc`, `9ca8fbe12` and `37230a7e5`, rebased onto `1.2.0-beta.6` in merge `56232ae17`.
- **Remove:** revert `37230a7e5`, `9ca8fbe12`, `d65ce35cc`, `064d99acc` and `b706742d3`, in that order; resolve against
  the `1.2.0-beta.6` merge where the context moved.
- **Upstream status:** upstream PR #5126 (open, head `005ccde22`, rebased onto `dev` on top of #5100); its content
  matches the cherry-picked `5751a1628`.
- **Watch:** cherry-pick new commits (`git rev-list --reverse --no-merges 005ccde22..<new head> ^upstream/dev`).

## K-26 Rating PRs shipped after 1.2.0-beta.6

- **Why:** the user asked for a knuvio revision carrying their latest work without waiting for the next upstream release.
  #5030, #5159 and #5167 were part of this entry too; they are in `1.2.0-beta.7`, where the merged files match upstream.
- **What:** [NuvioMedia/NuvioTV#5173](https://github.com/NuvioMedia/NuvioTV/pull/5173) adds "Rate on all connected
  services" and [#5176](https://github.com/NuvioMedia/NuvioTV/pull/5176) adds "Rate after watching". The two PRs touch the
  same files and were merged into one state by hand: `TrackingRatings` carries both flows, setters and the after-watch
  prompt rule, `TraktSettingsDataStore` both preferences, and the tracking screen both toggles, so keep both halves when
  resolving a conflict.
- **Files:** `core/tracking/TrackingRatings.kt`, `data/local/TraktSettingsDataStore.kt`,
  `ui/screens/detail/{MetaDetailsScreen,RatingPanel,RatingViewModel}.kt`, new `ui/screens/detail/AfterWatchRating.kt`,
  `ui/navigation/NuvioNavHost.kt`, `ui/screens/settings/TrackingSettings{Screen,ViewModel}.kt`,
  `values/strings_ratings.xml` and the tracking tests.
- **Commits:** `143fdb282` and `7f2a9bfce` (#5173), `765a0799e` (#5176, with the union resolution).
- **Remove:** revert `765a0799e`, `7f2a9bfce` and `143fdb282`, in that order, once the upstream release in use contains
  both PRs; drop only one of the two halves if a release includes one feature without the other.
- **Upstream status:** #5173 (head `c0c8ffe50`) and #5176 (head `c00332606`) are open.
- **Watch:** cherry-pick new commits (`git rev-list --reverse --no-merges c0c8ffe50..<new head> ^upstream/dev`, and from
  `c00332606` for #5176) and fold them into the combined resolution instead of reverting it.

## K-28 Simkl AUTH V2 dual-client support (upstream PR #5082)

- **Why:** Simkl is retiring AUTH V1 around April 2027; the PR moves new sign-ins to AUTH V2 device flow with refresh tokens while keeping existing V1 sessions valid, and adds a V1-to-V2 reconnect flow.
- **What:** [NuvioMedia/NuvioTV#5082](https://github.com/NuvioMedia/NuvioTV/pull/5082) by kernexshadow (open, head `ce53cd444`): adds the optional `SIMKL_V2_CLIENT_ID` build field (`SIMKL_CLIENT_ID` stays as V1 and fallback), RFC 8628 device flow (`/oauth2/device`, `/oauth2/token`), encrypted refresh-token rotation and revocation (`/oauth2/revoke`), proactive/reactive refresh in `SimklApiClient`, cancellable `OkHttpSimklEngine`, and the Settings → Tracking reconnect card for V1 sessions. Without `SIMKL_V2_CLIENT_ID` in `local.properties`/CI secrets the app keeps using AUTH V1 unchanged.
- **Files:** `app/build.gradle.kts` (one line), `local.example.properties`, `core/di/NetworkModule.kt`, `data/repository/SimklIdResolver.kt`, `data/simkl/{AndroidSimklAuthStorage,OkHttpSimklEngine,SimklApiClient,SimklApiMetadata,SimklAuthModels,SimklAuthRepository,SimklAuthStorage,SimklSyncRepository}.kt`, `ui/screens/settings/{SimklSettingsConnectionPolicy,SimklSettingsViewModel,TrackingProviderDialogs,TrackingSettingsScreen}.kt`, `values/strings.xml`, and their tests (`OkHttpSimklEngineTest`, `SimklApiClientTest`, `SimklAuthRepositoryTest`, `SimklSyncRepositoryStorageTest`, `SimklSettingsConnectionPolicyTest`).
- **Commits:** `8e6448cca` (cherry-pick of `ce53cd444`). Conflict in `SimklSyncRepository.refreshSnapshot` keeps upstream's `382c1e531` behavior (a failed load stays visible until the retry succeeds) alongside the PR's pending-reconnect reconciliation; the imports in `SimklSyncRepositoryStorageTest` are merged.
- **Remove:** drop the entry once an upstream release includes #5082; otherwise revert `8e6448cca`.
- **Upstream status:** upstream PR #5082 (open, head `ce53cd444`, conflicting with `dev` on 2026-12-19).
- **Watch:** cherry-pick new PR commits when the branch is reset/rebased; add `SIMKL_V2_CLIENT_ID` to `KNUVIO_LOCAL_PROPERTIES_BASE64` (and `KNUVIO_LOCAL_DEV_PROPERTIES_BASE64` for dev builds) once the V2 app registration is ready.

## K-32 Watched threshold before a late credits marker (upstream PR #5548)

- **Why:** an IntroDB credits marker replaced the user's "Watched threshold" on Simkl and MDBList, even when it was higher. With
  a marker that is late for the release being played, an episode left during its credits was sent as a pause and stayed in
  Continue Watching.
- **What:** [NuvioMedia/NuvioTV#5548](https://github.com/NuvioMedia/NuvioTV/pull/5548) by kernexshadow (open, issue #5549): the
  earlier of the marker and the user's threshold decides, so the marker can only finish a playback sooner. The English
  subtitle of the setting says so; the translations keep upstream's text.
- **Files:** `data/simkl/SimklRewatchMode.kt`, `values/strings.xml` and the tests `SimklRewatchPolicyTest`,
  `SimklTrackingScrobblerTest` and `MdbListTrackingScrobblerTest`.
- **Commits:** `1215760ee` (cherry-pick of `0fe4f8597`).
- **Remove:** drop the entry once an upstream release includes #5548; otherwise revert `1215760ee`.
- **Upstream status:** upstream PR #5548 (open, head `0fe4f8597`).
- **Watch:** cherry-pick new commits (`git rev-list --reverse --no-merges 0fe4f8597..<new head> ^upstream/dev`).

## K-33 Own MDBList lists stay out of the calendar

- **Why:** upstream treats every series on the user's own MDBList lists as followed. The user keeps lists there to browse, filled
  by a script, so series they never chose to follow appeared in the episode calendar.
- **What:** the user's own MDBList lists no longer make a series followed, like the dynamic, external and liked lists that
  upstream already skips. The MDBList watchlist still does, and so does watching the series. The same rule decides the premiere
  cards in Continue Watching, so those lists no longer add any there. The lists stay in the Library. There is no setting for it:
  an own list can still feed the calendar by putting its series on the watchlist.
- **Files:** `core/calendar/CalendarTargets.kt` (`isFollowedList`) and the tests `CalendarTargetsTest` and `CalendarPremieresTest`.
- **Remove:** take `MDBLIST_LIST_KEY_PREFIX` out of `unfollowedMdbListPrefixes` and restore the two tests.
- **Upstream status:** knuvio only. Upstream counts own lists on purpose (`09d266946`).
