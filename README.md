# 운명의 도약 v0.6.5 — timed variable item match
Free local virtual-point game. No payments, accounts, network, cash or rewards.
- Actual approved reference artwork is stored in royal-art.zip (41 independent files). Home/headers, buttons, avatars, tiles, chip faces, footer ornaments are raster assets extracted from the approved reference. SVG/vector settings and action resources remain for functional controls; reference illustration is intentionally not reduced to flat SVG.
- Main gameplay board and balances are live views, not screenshots. All tap locations, selected chips, turns, outcomes, ledger and assets remain dynamic. Tile motifs are decorative.
- Frog: hand-separated illustrated head, torso, cape, forelegs and hindlegs, 16 distinct joint-rotated poses packed into a 4×4 sprite sheet; runtime selects anticipation, push-off, flight, landing and recovery poses with smooth parabolic translation, shadow and optional trail. Hesitation runs a short pose sequence before the actual hop. No whole-character repeated squash/scale.
- Full themed settings screen with cream panels, live plus/minus and direct numeric fields, real switches, defaults restore and save. Active rules snapshot remains unchanged; next new game uses new defaults. Fixed 11×11 and 2–4 multi are preserved rather than presenting unsupported board sizes or five/six players shown in concept mockup. Autosave always on; explicit modal for changing session count retained.
- Single/multi existing v2 ledger files and Game.java remain unchanged. Existing debug signing/install behavior depends on CI key.
- Build: JDK17/SDK35/Gradle8.9; bash tests/run.sh; gradle :app:assembleDebug. CI validates archive hash, extracts actual images, runs engine tests, builds APK. Device UI/animation acceptance not yet performed.

## v0.5.5 UI-only update
- Shared RoyalUI button states, typography, spacing and framed scrollable dialogs for classic and arena modes.
- Home uses seven live controls with equal margins; title illustration and original asset archive retained.
- Arena participant selection, saved-game choice, name entry, rules, restart confirmation and report player filter no longer use stock gray lists.
- No engine, scoring, saved-game format, audio or animation changes. Physical-device visual and keyboard acceptance remains required.

## v0.5.6
- TitleStage retains the approved static hero illustration and renders independent animated sprite hops, coin motion, glints, particles and occasional bubbles; tap interaction and motion toggle. Rendering pauses when hidden or unfocused. Original hero body is not independently rigged.
- ModeGuide provides eight-mode descriptions, setup, flow, scoring and cautions from the current engines, accessible in home help, mode selection and in-game rules. No engine/save/audio changes.

## v0.5.7
- Builds on v0.5.6 TitleStage and preserves the eight-mode ModeGuide. Adds local mesh movement to the original hero: head, chest, hand and foot. Keeps lettering and image edges fixed. Glints follow actual source-art coordinates; raised hand tosses a separate spinning gold coin automatically and on tap. Existing foreground frog hops and optional bubbles retained. No audio, game or save changes. Mesh math regression test added; actual device visual and FPS review pending.

## v0.5.8
- Replaces the v0.5.7 full-poster mesh with 18 separately generated raster assets (background, 15 visible parts/foreground and two eyelids). Hierarchical motion links body, head, hat, arms, finger, chip, cape, legs and jewelry. The red chip follows a return arc; blink, glints, touch response and motion toggle remain.
- Exact neutral pixel reconstruction checked during generation. Occluded pixels are approximated by inpainting/edge bleed; closed eyelids are derived overlays, not original PSD layers. Animated seam and visual quality require device review. Original archive, gameplay, sound, save format and eight-mode help retained. Build requires Python 3 with Pillow, NumPy and OpenCV; CI verifies packaged asset hashes.

## v0.6.0
- Territory: cancel/reselect anchors before start; exact expected visit counts from the central random walk, including neutral cells and boundaries. Score = round(100 * actual visits / expected visits).
- Variable: 2–3 hops, directional weights change after 1–2 hops; display normalized next-hop probabilities.
- Footprint: 60 simultaneous half-second hops, colored tile overwrite, collision bounce, four-neighbor component scoring (size minus one). Background pauses. Reports retain signed score deltas and show final colors and replay. Old saves keep original rules and series scoring.
- Arena mode selection no longer duplicates help buttons; in-game and main help retained. v0.5.8 artwork/audio and classic modes unchanged.

## v0.6.1
- All mode selectors (single, multiplayer, arena) now show only name and short description. No duplicate per-mode help buttons or participant labels in selection dialogs.
- All eight full rule descriptions remain available from home help and each in-game `게임 규칙` button. No engine, scoring, graphics, audio, or save-format changes from v0.6.0.

## v0.6.2
- Creator credit: 조준영 / Instagram @krj_s, shown in 제작 및 음원 정보. Existing audio credits retained. No gameplay, graphics, audio or save changes.

## v0.6.3
- Title frog alternates accepted touch bubbles between `개굴!` and `준영 제작!`. Existing idle bubble, chip toss, animation and chatter settings retained.

## v0.6.4
- Shared board viewport for all eight live gameplay modes: focus-centered 1–3× pinch zoom, bounded one-finger pan at zoom, inverse-transformed tile taps, reset button. Pinch/pan cannot trigger tile selection. At 1× normal parent scrolling remains. No game rules, scoring or saved data changes. Viewport geometry regression test; physical gesture acceptance pending.

## v0.6.5
- New Variable rules (2): 5 exclusive selections per player, editable until start; 30 one-second hops; 10 automatic random items on hops divisible by 3. Gust boosts directional weight to 7, Spring moves up to three cells, Warp moves to a random cell at Manhattan distance >=4, Gold doubles landing score. Normal hit +1, gold hit +2, exact final hit additional +3. Existing rules-0/1 saves keep original mechanics. HUD item preview, colored tile marks, item animation, scoring effects and report/export event fields. No other game rules changed. Device animation and balancing pending.
