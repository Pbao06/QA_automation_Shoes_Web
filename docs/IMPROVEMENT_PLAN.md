# Automation Test Project — Evaluation & Improvement Plan

Scope reviewed: `demo/src/main`, `demo/src/test`, `demo/pom.xml`, `demo/testng.xml`, `README.md` (excluded `target/` and compiler/output folders).

## Job-readiness verdict
**Current level:** junior / entry-level automation portfolio (solid foundation, not yet strongly hire-ready).  
**Good base:** Page Object Model, `BasePage`/`BaseTest`/`BaseFlowTest`, TestNG groups + data providers + suite, admin + user flows, fluent page navigation.  
**To be competitive:** fix correctness/stability issues and add config, reporting, CI, stable test data/locators, and clean documentation.

## Strengths (keep)
- POM separation: `page/`, `models/`, `testing/`.
- Reusable base: explicit waits/helpers in `BasePage`; independent vs shared-browser lifecycles in `BaseTest`/`BaseFlowTest`.
- TestNG usage: groups, `@DataProvider`, `testng.xml` suite.
- Emerging resilience: `safeClick`/stale+overlay handling and row-based verification in `CategoryAdminPage`; admin status business guard in `OrderAdminPage.changeStatus`.

## Critical issues (fix first)
- [ ] **Group-filtered config must always run:** `@Before/@After` in bases now use `alwaysRun=true` (`BaseTest`, `BaseFlowTest`). Audit any new config methods.
- [ ] **String comparison bugs:** `OrderCustomerPage.checkinformationProduct` uses `!=` for `String`/size and mixed checks — replace with `.equals(...)`/`.equalsIgnoreCase(...)` and proper numeric/normalized comparisons.
- [ ] **Broken test:** `CustomerFlowTesting.testSubmitOrderAndVerifyError` references missing `dataProvider="checkoutDataProvider"` — add provider or remove/disable intentionally.
- [ ] **Brittle/state-coupled locators & data:** hardcoded IDs/indexes (e.g., `order-card-1`, item `1-2`, `/product/3`, fixed admin order `203`). Locate by dynamic data/relative rows; avoid dependence on pre-existing records.
- [ ] **Hardcoded secrets/URLs:** `baseUrl` and credentials (`admin@example.com` / `Admin@123`) are scattered in code — externalize (see P1) and never commit real secrets.
- [ ] **Auth/navigation coupling:** `LoginPage.typeLogin` always waits for `/home` and returns `HomePage`, limiting negative/admin reuse — add a generic login + flow-specific post-conditions/helpers.
- [ ] **Selector/flow bug to verify:** `OrderAdminPage.changeStatus` view-order button XPath/CSS construction and status/redirect handling — verify selector format and stabilize waits.
- [ ] **Environment coupling:** tests mutate a shared live site with no cleanup/unique data — results depend on existing state.

## Gaps vs. hiring expectations
- No externalized config (base URL, browser, headless, credentials, timeouts).
- No reporting/diagnostics (Allure/Extent), no screenshot-on-failure listener, weak logging (`System.out`).
- No CI (e.g., GitHub Actions running headless `mvn test` + publishing reports).
- Commented-out/dead code, naming inconsistency, README not fully aligned with current suite/state.
- Global 50s waits everywhere; Chrome-only; no driver factory/capabilities abstraction.

## Refactor roadmap
### P0 — Correctness & stability (before sharing)
1. Fix `OrderCustomerPage` comparisons and remove hardcoded order/item IDs (resolve by dynamic order/product data).
2. Fix/remove `CustomerFlowTesting` missing data provider; ensure all smoke/regression tests can run cleanly by intent.
3. Refactor login/navigation: `loginAs(user, pass)` without forced `/home`, plus explicit post-conditions per flow; separate admin login helper.
4. Stabilize locators (prefer stable `data-testid`, relative XPaths) and verify `OrderAdminPage` selectors/waits.

### P1 — Professional framework (highest resume impact)
1. **Config:** `src/test/resources/config.properties` + env/CI overrides (`base.url`, `browser`, `headless`, `timeout`, credentials). Keep secrets out of git.
2. **Driver/BaseTest:** `DriverFactory` (Chrome/Firefox, headless), `ThreadLocal<WebDriver>` for future parallelism, consistent timeout policy.
3. **Reporting:** Allure (or Extent) + TestNG `ITestListener` for screenshot/log/page-source on failure.
4. **Test data:** unique data per run (timestamp/UUID) for create flows; avoid fixed shared IDs; isolate destructive admin tests or use a controlled test environment.

### P2 — Quality & polish
1. **CI:** GitHub Actions workflow (`mvn -B test -Dheadless=true`) and upload Surefire/Allure artifacts.
2. **Suite hygiene:** make `testng.xml` authoritative (smoke/regression/admin), remove dead/commented code, consistent naming, clear assertions/messages.
3. **Coverage strategy:** focused smoke + meaningful negative/edge cases per feature; document automated vs. environment-limited/manual areas.
4. **Docs:** update `README.md` (accurate structure, config/run commands, groups, reports, known live-env limitations).

## Resume highlights (after refactor)
- Page Object Model + base abstraction and explicit-wait strategy.
- Data-driven TestNG with group-based suites.
- Resilient interaction patterns (e.g., `safeClick`/stale handling) and stable locators.
- Externalized config, failure screenshots/reporting, and CI execution (P1/P2).
- Transparent note: targets a live demo environment with mitigations (stable selectors, non-destructive/data-isolated approach).
