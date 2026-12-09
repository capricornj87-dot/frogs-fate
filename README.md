# 운명의 도약 · FROG'S FATE
v0.2.0 — offline Android board game. All chips are free, non-redeemable virtual game points. No account, network, purchases or cash-out.

- Single: independent persistent ledger, resumes until player bankruptcy or frog unable to pay.
- Multi: 2–4 local players, sequential turns, explicit start after all finish; new game resets multi only.
- Common defaults: 10,000C per player, 11×11, 16–20 hops, 1 s per hop, stay 20%.
- Exact finite-state distribution by dynamic programming; payout includes stake, rounded down to 2 decimal places. Single margin 4%, multi 6%. Frog initial bankroll 20× single / 12× combined multi stakes. These are proposed gameplay defaults, not empirically optimized.
- Accept bets only when every possible outcome can be fully paid. Optional liability cap (default 3%/8%) is relaxed for a minimum 1C bet if needed; never above available assets. No mid-round odds or outcome changes.
- Explicit tile stacks, player colors, undo/withdraw current turn, frog eating animation and payout animation. Original SVG source and Android vector equivalents; illustrative concept art is not a pixel-exact UI asset.
- Single/multi settings apply to next new session, common animation speed applies immediately. Save each accepted state using AtomicFile; no old v0.1.0 migration because the economic rules differ.
- Build: JDK 17, Gradle 8.9, SDK 35. Run bash tests/run.sh then gradle :app:assembleDebug. Android Actions artifact frogs-fate-debug-apk.
- Actual Android build and device visual acceptance must be checked separately. No claim of tested frame rate or completed APK until CI passes.
