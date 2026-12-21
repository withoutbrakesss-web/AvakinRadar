# Avakin Radar — progress log

## 2026-11-23

### Completed
- Merged PR #1 to `main` (commit `d01c6cadb5d1da1c33caf403e9c8b0bb3d8d0de9`): actual Kotlin/Jetpack Compose Android app source, public storefront monitor, snapshot/history pipeline, notifications, settings, and build workflows.
- The monitoring client uses a dedicated public WebView profile with cookies disabled. Main-frame monitoring navigation is restricted to the official HTTPS host `store.avakin.com`; no sign-in, private APIs, CAPTCHA bypass, or purchase actions.
- Parser recognizes the rendered Xsolla article-card layout with stable SKU identifiers; the earlier generic parser remains as a fallback.
- First successful scan is treated as a baseline: baseline cards are not counted as alert-worthy new offers.
- Added manual Android API 35 emulator workflow for live catalog integration test (not yet executed).
- CI on PR head `3bacd39548c0e1ac5ca9bf04f4199d0230d4a8af` passed unit tests and debug APK assembly (run 91). The merged main-branch build is run 92 and was still in progress when this log was written.

### APK
- Verified CI artifact ZIP contains `app-debug.apk` (18 MB), and APK ZIP integrity test passed.
- SHA-256: `8a45cbc7f87e718d859280b426d8d32f13c0e62c8883d7351c0c4f58bf19d70d`.
- Debug APK is for testing only; it has not been installed on a physical Xiaomi 14T Pro yet.

### Next
1. Run **Live public catalog emulator test** manually in GitHub Actions; review live response and second-scan comparison.
2. Install APK on Xiaomi 14T Pro and verify first scan, status display, notifications, battery/background behavior.
3. Add a value-per-price metric (Crowns/Avacoins per displayed price) and a best-value comparison, with currency-aware grouping and tests.
4. Continue refining the parser only from observed public page structures; preserve the last valid snapshot on any failure.

## Constraints
Only the anonymous public store is observed. Do not authenticate, collect personal data, probe private APIs, bypass anti-bot/access controls, or perform purchase actions.


## 2026-12-11 — integrated candidate verification and diagnostic wiring

### Verified GitHub Actions state
- Candidate branch: `fix/portrait-store-responsive-integrated`, commit before diagnostics: `5e95f909aedc677156df07375c2dd235c25cc001`.
- Android unit tests + debug APK job succeeded (run `48777849391`). Artifact `AvakinRadar-debug-APK`, artifact ID `16518098698`, size 17,604,013 bytes, SHA-256 `e249b00662497bccf424bf3dcdb174e29ccd5e0438892554c2e170ec3c34a402`.
- Separate live public catalog emulator job failed at emulator infrastructure/device availability; no live catalog pass is claimed.
- Important integration finding: the diagnostic implementation from branch `diagnose/store-portrait-viewport` was not present in the newer integrated candidate branch. The prior candidate APK therefore did not contain the on-screen viewport diagnostic despite the separate PR #13 existing.

### Corrective integration
- On 2026-12-11, copied the read-only diagnostic state, callback, Store screen line, and viewport measurement script into the integrated candidate branch in commit `6ee047cf6c2364eb8eb406f47c772a3f6da482bd`.
- Captured values: `innerWidth`, `outerWidth`, `screen.width`, document `clientWidth` / `scrollWidth`, DPR, viewport meta content, and navigator User-Agent.
- The script only reads page values; it does not change DOM, CSS, viewport, cookies, account state, or navigation.
- Android CI for this new commit is pending at the time of this log update. Do not distribute the earlier artifact as the diagnostic build.

### Next
1. Verify Android CI and download artifact for commit `6ee047c` (or its subsequent commit if progress-log update triggers a newer build).
2. Install only that diagnostic build on Xiaomi 14T Pro and photograph the Store screen including the diagnostic line.
3. Use measured values to select one targeted WebView setting change; retain official storefront responsiveness and navigation safety.
4. Investigate WorkManager cancellation separately with persisted stop-reason and attempt timeline; do not convert cancellation into an undifferentiated network/parser error.


## 2026-12-17 — diagnostic integration candidate

- Android CI trigger rules were corrected to run for `diagnose/**` pushes and PRs targeting `fix/**`.
- Diagnostic branch build completed successfully: workflow run 137, commit `0e48506eca62b9ab79f51dd8e1ff001eebbfec01`; unit tests and debug APK assembly passed (41 Gradle tasks).
- Artifact `AvakinRadar-debug-APK` uploaded (17,609,846 bytes; artifact ID `17097212484`). This is a diagnostic-branch APK, not yet the final integrated candidate.
- A clean integration candidate is being prepared from the latest portrait-responsive baseline. Only the expanded read-only Store diagnostics and bounded WorkManager cancellation persistence are being ported; the latest responsive WebView baseline is preserved.
- Physical Xiaomi 14T Pro validation remains outstanding. Do not treat CI success as proof of the Store layout fix or background scheduling behavior on hardware.


## 2026-12-19 — emulator test compile blocker isolated and corrected

- Reviewed the failed Android emulator workflow run `50016751534` for integrated commit `dec26efe`.
- The emulator itself booted successfully. The workflow did not reach storefront/network execution: Android test Kotlin compilation stopped at `PublicCatalogMonitorIntegrationTest.kt` line 4 because `androidx.compose.ui.test.assertExists` is an unresolved import.
- `assertExists()` is already available on the Compose test interaction used by this test; the import is unnecessary. Removed only that import, preserving all test assertions and the production app code.
- Fix committed to the existing PR #17 branch as `7aac06dd3482451fde98c9e210a47fcf429b5879`.
- Validation after the fix: awaiting a new CI run on the updated PR head. No emulator pass or new APK is claimed from this fix yet.
- Next: verify Android test compilation; then inspect any genuine public-store response or parser failure if the test reaches execution. Physical Xiaomi 14T Pro checks remain required.


## 2026-12-21 — emulator failure classified from full Actions log

### Verified evidence
- Android unit-test + debug APK workflow run `50481573980` on commit `c5fcfdda99c15e25b85ba27be0381156fd6a2b36` completed successfully. Artifact `AvakinRadar-debug-APK` (ID `17306604581`, 17,610,304 bytes) is present and not expired.
- The paired live-emulator workflow run `50481573908` failed in the emulator action, not in an observed storefront assertion. The job log reports `Unable to connect to adb daemon on port: 5037`, repeated adb exit code 1, then service `Broken pipe (32)` and final adb exit code 224 during emulator setup/teardown.
- No connected Android test-results directory was produced; therefore no live catalog fetch, parser result, or second-snapshot comparison can be claimed from this run.
- PR #18 removes the invalid Compose `assertExists` import, but its head currently has no associated pull_request workflow run in the queried Actions history. Do not treat the PR itself as proof that the emulator test passed.

### Interpretation
The current blocker is Android Emulator / adb runner stability. The available log does not establish a storefront, network, or parser defect. Keep those as untested until instrumentation actually starts.

### Next
1. Stabilize the emulator action/ADB lifecycle (capture emulator diagnostics and ensure the runner waits for a healthy device before invoking Gradle).
2. Re-run `connectedDebugAndroidTest` and preserve test result artifacts even on failure.
3. Only after instrumentation executes, diagnose public catalog behavior and second-scan diff semantics.
4. Install the existing verified debug APK on Xiaomi 14T Pro for physical portrait/WebView and WorkManager validation; CI success is not device validation.
