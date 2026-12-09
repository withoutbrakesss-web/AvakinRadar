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


## 2026-12-09 — Xiaomi 14T Pro field report and portrait diagnostics

### Confirmed on physical device
- User tested the APK from Android workflow run #119 / PR #12. Offer overview still displays 50 offers and a successful scan; baseline comparison reports 50 unchanged on the captured successful check.
- Store tab remains unusable in portrait: desktop-like category sidebar and product columns are squeezed into narrow widths. Therefore removal of the injected viewport/body width mutation alone did not fix the issue.
- Manual monitor attempt still intermittently ends as Android-stopped/cancelled before a result; a subsequent attempt can succeed. Last-good snapshot remains visible after failure.

### CI evidence
- Android unit-test + debug APK job for run #119 succeeded; artifact ID 16279480444, SHA-256 6d0a3237ed619df3f4da4bc11488e3f921b150be627c6e8d5f3b2c5a2cea433c.
- Separate live public catalog emulator job failed because the GitHub-hosted runner never brought up emulator-5554 (adb: device 'emulator-5554' not found, then Timeout waiting for emulator to boot). This is runner infrastructure failure, not a storefront assertion. No emulator result artifact was produced.

### Current diagnostic change — PR #13
- Added a compact, read-only WebView diagnostic line after the official storefront page finishes loading.
- Captures innerWidth, outerWidth, screen.width, document client/scroll widths, DPR, existing viewport meta, and WebView user-agent.
- Does not rewrite the official page DOM, viewport, CSS, cookies, or account state.
- Next device observation should use this data to distinguish bad viewport metadata, desktop breakpoint selection, UA behavior, and host WebView sizing before choosing a rendering change.

### Next
1. Verify PR #13 Android CI and APK artifact.
2. Install diagnostic APK on Xiaomi 14T Pro and capture the diagnostic line while the Store tab is squeezed.
3. Based on measured widths/viewport/UA, make one targeted WebView configuration change and add a regression check; do not guess by injecting arbitrary CSS.
4. Separately inspect the manual WorkManager cancellation timeline and Android stop reason; do not conflate system cancellation with DNS or parser errors.
5. Re-run physical portrait and manual-monitor tests before marking either issue fixed.
