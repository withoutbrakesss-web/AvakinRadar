# Engineering follow-up — 2026-12-04

## Scope
Review of PR #9 (DNS diagnostics and seasonal-store guard) plus fresh public storefront/status inspection. No account login, checkout, cookies, private endpoints, personal data, or protection bypasses were used.

## Confirmed CI baseline
- PR head before this follow-up: `f52c7172cd55b57b227fb054081e5c4d194e5d20`.
- GitHub Actions run #112 (`47161732966`) completed successfully on 2026-12-03.
- Job `test-and-build`: unit tests and debug APK build succeeded; artifact `AvakinRadar-debug-APK` uploaded (17,601,431 bytes; expires 2027-03-03).
- This CI result does not prove Xiaomi 14T Pro behavior.

## Code review finding and correction
The rendered storefront WebView is created with the application context and is not attached to a window. The previous implementation scheduled the initial DOM inspection, repeated polling, and cancellation cleanup using `View.postDelayed/post`. For a view that is never attached, view-posted work may remain queued until attachment, which never occurs in this headless parsing flow.

Changed `RenderedStoreClient.kt` to use a main-looper `Handler` for:
- initial DOM inspection after `onPageFinished`;
- bounded repeated DOM polling;
- cancellation cleanup on the main thread.

This preserves WebView main-thread requirements without requiring a visible or attached WebView. New commit: `888ce6e90f2ad706eb6dab9274718b776603c6fb`.

## Fresh public storefront observation (2026-12-04)
- Official status page reported all services online; `store.avakin.com` operational, with 100% uptime shown over the displayed 30-day window.
- Public storefront shows a Christmas header, “10% more Crowns than in-app”, and Advent Calendar tiles. The German-locale page currently still renders USD prices, demonstrating that page language must not be used to infer checkout currency.
- The current German page exposes product fields such as title, Crowns amount, bonus, in-app comparison amount, price, and Web Exclusive / Early Access labels.
- Calendar gift tiles are visibly separate from paid offers and should remain excluded from the paid catalogue when they lack a purchase price.

## Required validation before merge
1. Wait for a new CI run on commit `888ce6e`; confirm unit tests and APK build.
2. On Xiaomi 14T Pro, verify event sequence `webview_loaded` -> `cards_parsed` (or bounded `parse_failed`), not a permanent wait.
3. Force a DNS failure and verify the last-good snapshot timestamp, offer list, and history remain unchanged; no false disappearance events.
4. Restore connectivity and verify the next scan succeeds.
5. Check Store tab in portrait and landscape.

## Sources
- https://store.avakin.com/
- https://store.avakin.com/de-DE/
- https://status.avakin.com/

## Limitation
This is a source review and public-page observation, not a real-device test. The new Handler change is not yet CI-verified at the time this note is written.
