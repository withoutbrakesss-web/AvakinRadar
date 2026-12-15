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

## 2026-12-14 — Xiaomi 14T Pro field-test findings and follow-up diagnostics

### User field test (APK from integrated candidate, run 48839792034)
- First successful baseline: 55 public offers saved at 2026-12-14 05:46 local device time; history shows 0 new / 0 changed / 0 removed / 55 unchanged. This is expected for a first baseline and confirms the snapshot/history UI is working.
- A subsequent manual check was initially stopped before a result; UI showed WorkManager ENQUEUED, attempt 2, stop reason presented as “user or system”. A retry later completed successfully. Previous correct snapshot remained available. This is intermittent worker cancellation, not a catalog/parser failure established by the screenshots.
- Store tab still has severely narrow product columns and a large left category rail on the 376 CSS-pixel viewport.
- Read-only diagnostics from device: innerWidth=375, outerWidth=376, screen.width=376, documentElement.clientWidth=375, scrollWidth=375, DPR=3.25; viewport meta is width=device-width,initial-scale=1,maximum-scale=1,shrink-to-fit=no,viewport-fit=cover. This rules out a simple oversized document/WebView viewport as the cause. The actual store layout internal container/grid/sidebar sizing needs inspection.

### Follow-up code on branch diagnose/store-layout-workmanager-stopreason
- Improved Store-tab diagnostics: the JS callback now returns an object (not a JSON-stringified string), so Android displays readable JSON; additionally records common responsive media-query matches and geometry/computed layout of visible main/aside/nav/product/card/catalog/category/offer elements. Read-only only; no CSS/DOM modification.
- Worker cancellation now persists Android numeric stop reason, WorkManager runAttemptCount and isStopped state in the failure summary and event timeline (API 31+ stop reason; older versions record -1).
- No WebView scaling/CSS fix has been applied yet: current measurements show the viewport is already mobile-sized. Next fix must be based on the new internal element geometry.
- No APK from this follow-up branch is claimed yet; CI must pass before any test build is offered.

### Next
1. Confirm Kotlin/Android CI on the follow-up branch.
2. If CI passes, test diagnostic build on Xiaomi and inspect the element geometry report to identify the narrow sidebar/grid container and relevant responsive breakpoint.
3. Use the actual stop-reason code and attempt timeline to determine why the first manual worker is cancelled. Only then change scheduling policy; preserve the last valid snapshot on cancellation.

## 2026-12-15 — cancellation diagnostic persistence hardening

- Updated `MonitorWorker` cancellation handling on the diagnostic branch.
- Stop reason, attempt count, failure summary, and event append are now attempted inside `withContext(NonCancellable)`, bounded by `withTimeoutOrNull(3_000L)`.
- The original `CancellationException` is rethrown after the bounded diagnostic attempt; a slow/failing persistence operation cannot indefinitely hold the worker or replace the original cancellation.
- Commit: `4c1753e075b8bafc419580b13097c0a1303161bd`.
- Validation: source change committed; CI for this new HEAD has not yet been observed. No APK is claimed.
- Remaining: branch is still diverged from its PR base; reconcile/rebase before relying on PR checks. Then run Android unit tests/build and review cancellation persistence behavior.
