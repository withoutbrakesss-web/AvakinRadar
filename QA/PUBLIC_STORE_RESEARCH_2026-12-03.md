# Public Store Research — 2026-12-03

## Scope and safety
Research used only the public Avakin web store and public service-status page. No account login, checkout, cookies, private endpoints, personal data, or protection bypasses were used.

## Observations
- Lockwood status page reported all services online on 2026-12-03; its store.avakin.com service tile showed 100% uptime over the displayed 30-day window.
- Public store search indexing returned a populated storefront with Featured Offers and the categories The Statement Edit, Fantasy & Magic, Character Favourites, The Bundle Vault, Currency Bundles, Crowns, and Avacoins.
- Public product tiles expose useful fields in rendered content: title, Crowns amount, bonus amount, in-app comparison amount, price, and flags such as Web Exclusive / Early Access.
- The storefront is locale/currency dependent: a German-locale result showed prices in dollars despite German text. Do not treat a search-indexed page as proof of the device's active checkout currency.
- A public page result included an old invoice query parameter. Radar must ignore invoice/order/session-like query parameters and use the canonical public storefront URL; never ingest or persist transaction identifiers.
- Community posts dated 2026-12-02 mention an Advent Calendar. This is not sufficient to infer that calendar tiles are paid offers or that Radar can monitor reward claims. Keep unpriced gift tiles out of the paid-offer catalogue.

## Engineering implications
1. Prefer rendered public storefront data, and retain provenance: locale, retrieval time, source URL without query parameters, and whether values were actually present.
2. Model price, currency amount, bonus, comparison amount, and promotional flags as independent optional fields. Missing price is not zero.
3. Treat categories and labels as discovered values, not a closed enum. Preserve unknown categories.
4. Only compare snapshots after a successful, sufficiently complete fetch. DNS/timeout/maintenance failures must not update the last-good snapshot or emit removals.
5. A changed currency/locale or incomplete product tile must not be interpreted as a product price change without stable product identity and comparable currency.

## Sources checked
- https://status.avakin.com/
- https://store.avakin.com/
- https://store.avakin.com/de-DE
- https://www.reddit.com/r/AvakinOfficial/comments/1yapytr/dont_miss_out_theres_an_advent_calendar_at_the/

## Limitations
Search-indexed storefront content can be cached and may differ from a live device session. This research is not a live parser integration test. Verify against the app's own public WebView/network response and on Xiaomi 14T Pro before claiming device behavior.
