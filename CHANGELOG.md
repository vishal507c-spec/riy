# Changelog

## v3.14.0 - 2026-12-03
- Added a **Blockers** tab with two clear tools: permanent website rules and a scheduled app blocker.
- Website blocker: save a site once and the DNS filter blocks it, its `www` host and every subdomain until you remove it. Rules survive reboots and updates, and they never trigger the adult-content 2-hour lock because they are focus rules, not detections.
- App blocker: choose apps and a daily closed window (for example 22:00 → 07:00). During that window Android suspends the apps through Device Owner; outside it only the packages RIY suspended are restored. Phone, emergency dialer, keyboard, wallets, Telegram and RIY itself can never be selected.
- The app blocker is honest about its requirement: without Device Owner it shows the one-time `dpm set-device-owner` command and never claims blocking is active. Boundaries are alarm-driven and re-evaluated after boot, updates and timezone changes.
- Inner Flame is calmer and clearer: today's check-in comes first, the duplicate monthly card is merged into one month card with plain counts and calendar, and the copy is shorter.
- Navigation now reads Inner Flame / Protection / Blockers so each screen's purpose is explicit.

## v3.13.0 - 2026-12-01
- Removed the "Pay now — pause filter for 10 min" button and countdown from the Shield screen: the shield stays a single-purpose protection surface; payment pause backend is retained.
- Polished the Inner Flame tracker: consistent navy surfaces, professional header, improved calendar/answer buttons.

## v3.12.2 - 2026-11-29
- Fixed the payment pause being undone by RIY's own self-heal: returning to the app or a watchdog tick no longer re-applies the always-on VPN while a UPI payment is in progress.
- Paytm, Paytm Payments Bank, Google Pay and PhonePe are now permanently exempt from hide/suspend hardening, so a payment app can never be left disabled by protection.
- "Fix protection" is also ignored during a payment pause; the expiry alarm is the only restore path.

## v3.12.1 - 2026-11-29
- Removed the top R-logo/headline strip from every screen, and removed the Export data button (the settings card is gone entirely).

## v3.12.0 - 2026-11-29
- Added a bounded "Pay now" action on Shield so UPI apps (Paytm, GPay, PhonePe) can complete payments while RIY is installed. UPI apps block payments when a device-wide VPN is active; RIY has no Accessibility Service.
- The pause removes the always-on VPN for 10 minutes, shows a live countdown and a Restore button, and re-applies protection automatically via a system alarm — including after a reboot mid-payment.
- The user's protection-on choice, lock deadline and uninstall protection are preserved; live restrictions are reconciled again when protection returns.
- Removed the "Clear all data & start today" reset action and the PRIVACY block from the Inner Flame settings card.

## v3.11.0 - 2026-11-26
- Root-caused "Running — Not Verified" / "Not confirmed": the end-to-end self-test ran only once at startup, the filter loop could die while leaving a stale `running` flag and CONNECTED phase, and the "Fix protection" button called a plain start that is a no-op while that flag is set.
- Added a real fix path: `Fix protection` now tears down and re-establishes the tunnel, then performs a genuine self-test. Repeated taps are serialized and ignored while a check is in flight.
- Added bounded verification retries (2s/4s/8s, max 3), a 5-minute periodic re-verification, and re-verification on Wi-Fi/mobile network changes, foreground resume, and the existing watchdog.
- A filter-loop death is now reported honestly and recovered through the watchdog instead of leaving a dead filter looking connected.
- Simplified Shield to four truthful states — PROTECTED / CHECKING / NOT VERIFIED / NOT PROTECTED — with the last successful verification time and the exact failure reason. The foreground notification no longer claims "ON" while unverified.
- Fixed the duplicate "Not Recorded" button in the daily check-in sheet.
- Moved the UI backend refresh off the main thread and reduced its cadence.
- Inner Flame records, storage format, naming and backup compatibility are unchanged.

## v3.10.0 - 2026-11-26
- Fresh start: all previous tracker history, streak state, reminders and prompt flags are wiped automatically on the first launch of this version. Tracking begins from today, and the automatic "yesterday" check-in is suppressed so no old date is asked about. The wipe runs only once.
- Added a manual "Clear all data & start today" action in Settings, behind a confirmation dialog, for a fresh start at any time.
- Added an Inner Flame hero card showing the current run, best run, clean days and leak days from real saved records.
- Fixed a stray character in the tracker legend string resource.

## v3.9.0 - 2026-11-25
- Improved tracker clarity: the daily check-in now states exactly what is tracked ("did you have a leak today?") and explains Leak / No Leak / Not Recorded.
- Removed the reminder controls from the tracker UI and settings card.
- Removed the top "RIY" frame header from the tracker screen for a cleaner look.
- Removed unused reminder UI code from the tracker screen.

## v3.8.0 - 2026-11-25
- Reordered the bottom navigation so **Inner Flame** is the first tab and **Shield** is the second.
- The app now opens on Inner Flame by default.
- Removed Call/Telegram and 2-hour app-limit concepts from the Shield dashboard UI, along with the advanced details toggle.
- Shield now focuses only on the clear protection status: adult sites are blocked or not blocked, with one action button when attention is needed.
- Renamed the shield status card to "PROTECTION STATUS" and simplified its wording.

## v3.7.0 - 2026-11-25
- Complete INNER FLAME simplification and functional upgrade per the audit spec.
- Dashboard now has exactly: Daily Check-in, Monthly Overview, Activity Calendar, Recent History, Settings.
- Removed Flame History card, trend charts, repeated stats, insights, freeze toggle, bulk month marking, duplicate check-in controls and daily-note clutter from the main dashboard.
- Daily check-in now asks one question with two prominent buttons: Leak and No Leak. Missing responses stay Not Recorded.
- Monthly overview counts No Leak days, Leak days and Not Recorded days for the selected month.
- Activity calendar disables future dates and keeps month navigation.
- Recent history lists date, status, edit and delete, newest first.
- Settings now contains the daily reminder, reminder time, privacy disclosure and data export.
- Default reminder time changed to 07:00 for new or unset preferences.
- Morning notification now shows INNER FLAME / Yesterday's check-in with YES and NO actions that save directly for yesterday, dismiss after success and never overwrite an existing answer.
- A dedicated notification action receiver binds each action to its original target date.
- All user-visible "masturbation" terminology removed; status words are now Leak / No Leak / Not Recorded.
- Pure AMOLED black tracker background and simpler cards.
- All unit tests, Android lint and debug compilation pass.

## v3.6.0 - 2026-11-25
- Plain-language redesign of both main pages so anyone can understand them at a glance.
- **Shield page**: one honest status card, one button only when attention is needed, a simple "What's working" list (adult websites + calls/Telegram) and the daily-tracker entry. Every technical check (phone protection, app limits, website blocking, system check, the six shield layers and the four-step pipeline) moved behind a single "See every check" toggle that is closed by default. Status wording rewritten in plain words ("Adult websites are blocked", "You slipped, so apps are paused for 2 hours", "Protection needs a check", etc.).
- **Inner Flame page**: today's answer is now three full-width buttons ("Stayed clean / Slipped / Not sure") right under the question "How did today go?"; the flame card answers "when did I keep it and when did it break" with real dates; one "Your journey" card with three plain numbers (days clean, days slipped, best run); one 15-day picture with a colour key; the flame history ("when you kept it"); and a month calendar whose bulk actions are hidden behind "Month tools". Reminder, streak pause and sharing live in a closed-by-default "Settings" card.
- Status words and the legend now use plain language ("Stayed clean / Slipped / Not sure / No answer" instead of YES/NO), and the calendar legend moved next to the calendar.
- Freeze is now a real pause: the run number is captured when you pause it and displayed as "Run paused at N days", while the live streak keeps being computed honestly. Nothing is invented.
- The check-in screen now asks "How did that day go?" with the same plain answers, and every date is shown more gently.

## v3.5.1 - 2026-11-25
- Deeper UX polish for Inner Flame: the four metric tiles are now ONE grouped "Your numbers" card (four competing surfaces became one calm surface, and a duplicated caption line was removed), insights became a single swipeable chip row instead of five stacked rows, the trend chart gained a faint baseline plus "15 days ago → Today" labels, the legend moved next to the calendar where it is needed, and today's calendar cell gets a bright cyan ring so positioning in the month is instant.
- The flame now feels alive: 🔥 breathes with a gentle pulse while the flame is burning, stays still when broken, and the card's colours animate smoothly between kept and broken states.
- Redundant subtitle paragraph removed — the status line already carries that information.

## v3.5.0 - 2026-11-25
- The tracker is now **INNER FLAME**: renamed across the screen header, check-in header, entry button and bottom navigation.
- The flame status hero answers "when did I keep it and when did it break" directly: a burning flame shows the current run length and the exact date it was kept since; a broken flame shows the exact date it went out, with the last-break line always visible. Real record dates only — nothing invented.
- New flame history card: the recent kept runs as `start → end · N day(s)` rows, so the user can see at a glance when the flame was kept over time.
- Legend updated: green now reads as "flame kept (NO)".

## v3.4.0 - 2026-11-25
- Tracker UX rebuilt for lower cognitive load: a "Today" hero card answers the day in one tap without hunting through the calendar, one 15-day trend chart replaces the text ribbons, streak facts sit in a single card, settings (reminder + export) are parked at the bottom so they never interrupt logging, and destructive actions sit behind a confirmation dialog.
- Ten new tracker features: Today quick-answer card, 15-day trend chart, streak-freeze toggle (display pause only — counts are never inflated), per-day private notes (journal field in the check-in, dot marker on the calendar), mark-all-of-this-month bulk action (NO/YES/NOT SURE, confirmed), clear-this-month bulk delete (confirmed), 5-second undo of the last save, in-app reminder settings (enable + HH:MM stepper that re-arms the existing alarm), streak breakdown card, and CSV export through the system share sheet (nothing leaves the device unless the user picks a receiving app).
- Persistence unchanged: notes ride in the existing tracker payload (codec v2, v1 payloads still decode) and every write still flows through the single Drive snapshot path — no second database, no second backup.
- All numbers stay honest: streaks freeze only the display, notes and bulk actions never fabricate answers, and unrecorded days are still never counted as NO.

## v3.3.0 - 2026-11-17
- Final safety pass for release: encrypted-DNS inspection, SafeSearch pinning, lock-store hardening, package-state watcher and protection-state store tightened; UI truthfulness tests updated.

## v3.2.0 - 2026-11-17
- Invariants are now enforced at build time (`InvariantEnforcementTest`): no accessibility service, no removed guard symbols, no token in release, and the invariant document must stay complete.
- Self-test validates DNS transaction ID and QR flag before trusting a reply; dedup is clock-skew safe; update checks refuse authenticated redirects; unknown version codes fail closed; version-tag stripping matches Gradle.
- Filter failure tears down the tun instead of blackholing DNS; IPv6 upstream resolvers added; Drive snapshot creation time is stable (no false generation bumps); duplicate bypass host removed.

## v3.1.0 - 2026-11-17
- Full enterprise-style UI: one design system across dashboard, lock screen, tracker, check-in and navigation; standard bottom navigation; calm Material 3 surfaces.
- Ten honest tracker insights: 7-day and 14-day ribbons, NO days this week, answered days, best recent run, current/best-ever run, recorded days, days since last YES/NO, next milestone and today's status. All are counts of real answers — no estimates, scores, percentages or health claims.
- All prior safety invariants preserved.

## v3.0.0 - 2026-11-17
- Full dashboard redesign: a calm shield console with a new brand header, a breathing status hero, a single readable status card, quick truthful fact cards, a clear tracker entry, and softer rounded Material 3 surfaces. Refreshed colour palette and typography.
- All prior state-truthfulness rules are preserved: only a verified filter is painted green, the single authoritative shield status drives every surface, and the one enable action stays gated behind system VPN consent.

## v2.9.3 - 2026-11-17
- Removed the WhatsApp Status blocker and its Accessibility Service completely: RIY no longer declares, requests or enables any Accessibility Service. Adult DNS filtering, the 2-hour lock, Device Owner/admin policies and all other guards are unchanged.
- Self-update safety: no GitHub token in release APKs; install results are delivered to a stable Activity host so "blocked by admin" correctly routes to USB; USB choice survives download failures; transient refusals no longer permanently disable the Device Owner exemption; the momentary unknown-sources lift is always restored.
- Restriction lifecycle: explicit OFF now releases the private-DNS and protected-mode restrictions; a system alarm reconciles the restriction exactly when the 2-hour deadline passes; a failed platform restore no longer drops the persisted session; API 24/25 verifies allowlist membership per package instead of oscillating on an unreadable allowlist.
- UI truthfulness: one authoritative shield status (no parallel derivation), unverified filters are never painted green, and the daily in-app check-in prompt works.

## v2.9.2 - 2026-11-14
- Keep protection alive across reboot, task removal and self-update.

## v2.9.1 - 2026-11-14
- Never suspend WhatsApp during protection.

## v2.9.0 - 2026-10-09
- Make the UI readable and explain the tracker.

## v2.8.6 - 2026-10-09
- Fix "No internet" caused by the filter breaking Android's Private DNS.

## v2.8.4 - 2026-10-09
- Fix "Enable Protection" button being a no-op.

## v2.8.0 - 2026-10-09
- Daily check-in tracker with a private streak calendar and one morning reminder.

## v2.7.0 - 2026-10-04
- WhatsApp Status / Updates blocker: a new on-device UI guard stops the Status surface while leaving WhatsApp itself completely normal — chats, individual and group messages, calls, notifications, in-chat photos and videos, search and settings all keep working. Official WhatsApp is never modified, patched, decompiled, root-required or network-intercepted, and no manifest permission was added.
- Generic, reusable blocking engine (`guard/`): `UiGuardRule` + `UiGuardEngine` are the single blocking system, and WhatsApp Status is just one target/rule (`WhatsAppStatusRule`). Adding another blocked surface means adding a rule, not a second blocker.
- Version-resilient detection with no hard-coded coordinates: independent weighted indicators (status activity component, status resource-id package, selected Status/Updates nav tab, status-tab content labels, exact Status/Updates entry label, structural reply-bar viewer). Confirmation threshold is only crossed by strong evidence; anything uncertain is logged and left alone, because a false positive on a normal screen is worse than a missed block.
- Safest available action only: a tapped entry merely arms the guard, the Status destination is exited with one in-app back-out (never a force-close, never a blind back-out on a normal screen), and back-outs are capped per attempt.
- Accessibility service scoped to `com.whatsapp` only, with window-state/content/clicked events and no other capability; inspection is bounded (80 nodes / 14 levels) and nothing is recorded, stored or transmitted.
- New dashboard card on the main screen: WhatsApp Status / BLOCKED, a Status Blocking toggle, WhatsApp / Protected, a plain-language explanation, and an onboarding card that explains exactly why accessibility access is needed and links straight to it. "Protection Active" appears only when the system confirms access.
- Controlled debug logging for the four specified lines (`WhatsApp detected`, `Status candidate detected`, `Status blocked`, `Normal WhatsApp screen allowed`) lives in a debug-only source set, so none of it ships in the release APK; no message text or conversation content is ever logged.
- 63 new JVM unit tests (detection, look-alike safety, action policy, full event-by-event user journey, UI mapping) alongside the existing 419 — all 482 pass.

## v2.6.3 - 2026-10-02
- Fix self-update blocked by own hardening: the Device Owner unknown-sources restriction (system shows "Blocked by your IT admin") also stopped RIY's verified update — the updater now lifts only that restriction for its own install, and reconciliation re-raises it automatically afterwards

## v2.6.2 - 2026-10-02
- Device Owner grant/revocation now triggers immediate reconciliation: the admin receiver funnels into the single reconciliation entry point, so a live restriction is re-applied (or honestly reported unverifiable) the moment privileges change

## v2.6.1 - 2026-10-02
- Fix release build: correct `Stroke` import for the lock-screen countdown ring (`androidx.compose.ui.graphics.drawscope`)

## v2.6.0 - 2026-10-02
- Advanced shield console UI: breathing status orb (pulses while the filter runs), six tappable guard layers with live Active/Ready/Unavailable statuses plus second-depth detail lines, four-step How-It-Works pipeline, countdown progress ring on the lock screen (same single deadline, no second timer)
- Zero-confusion contract intact: plain human language only, no package names/domains/logs/counts, no Disable/Pause control, lock screen still non-dismissible

## v2.5.0 - 2026-10-02
- Telegram stays usable during protection: new COMMUNICATION allowlist category (verified installed + enabled + launcher-backed Telegram identities, never denylisted, message/media content never inspected)
- TeraBox / file-sharing bypass closed via layered Device Owner enforcement: maintainable blocked-app policy (package + label metadata, not one hardcoded name), hide + suspend of bypass packages, suspension of unauthorized sideloads, unknown-source / Private-DNS / VPN-config user restrictions, install-time + boot + foreground reconciliation through one entry point, bypass-transport DNS sinkholing (TeraBox CDN + encrypted-DNS endpoints, no porn-lock arming)
- RIY self-update flow always exempt (same-package updates verified, never blocked); existing tests untouched, 15 new JVM unit tests (policy, enforcement, DNS filter)

## v2.4.2 - 2026-10-01
- Diagnose Drive login failures instead of swallowing them: sign-in cancel vs failure now logged distinctly; network observer gets the missing ACCESS_NETWORK_STATE permission (fixes register SecurityException on strict OEMs)

## v2.4.1 - 2026-10-01
- Fix Drive login persistence: silent-first session restore (stored + platform + token validation), platform silent sign-in adoption, single-retry 401 token refresh, explicit sign-out — account picker now appears only when re-authentication is genuinely required

## v2.4.0 - 2026-10-01
- Sci-fi cockpit UI: always-dark deep-space theme, neon-cyan holograms, plasma-magenta lockdown, targeting-corner brackets, radar scan-sweep animation, glowing status orb, terminal-monospace countdown
- Synthesized soundboard (offline, bundled WAVs): UI blip, shield engage sweep, lockdown klaxon, release chime — all fire-and-forget, never break protection logic
- Protection strings, icons, state mapping and lock behavior unchanged (zero-confusion contract intact)

## v2.3.1 - 2026-10-01
- Fix scheduler wiring compile error in MainActivity (backup lambda passed as named `backupFn`)

## v2.3.0 - 2026-10-01
- Google Drive backup for protection state (cloned from the reference app's data platform): all six SharedPreferences stores (lock deadline, session, events, escalation, observations, VPN intent) snapshot into one canonical SHA-256-bound JSON VAULT in a dedicated `RiyBackup` Drive folder, plus `_latest_verified.json` pointer
- Secretless OAuth (Google Sign-In + `drive.file` scope, no hardcoded secrets); search-before-create folder resolver per account; candidate → verify → promote → confirm publication with anti-rollback and same-generation conflict preservation
- Debounced single-flight auto-backup after every store write; startup auto-restore only on fresh installs (valid local data never overwritten); persistent pending-sync queue replayed on foreground and connectivity return; offline-safe throughout
- 27 new JVM unit tests (snapshot codec, coordinator, folder resolver, scheduler) alongside the existing suite

## v2.2.1 - 2026-10-01
- Restored the GitHub auto-update system removed in v2.0.0 (exact v1.2.1 implementation): startup update check against `GET /repos/{owner}/{repo}/releases/latest`, numeric version comparison, draft/prerelease rejection, pinned-repo APK asset validation, authenticated private-repo download with trusted-CDN redirect allowlist, APK verification (package name + no downgrade) and handoff to the system installer via FileProvider
- Throttled to one lightweight check per interval; every failure mode no-ops gracefully and never breaks the app
- 20 update unit tests (release parsing, version math, download helpers) restored alongside the existing protection test suite

## v2.2.0 - 2026-09-22
- Phase 10 — Multi-signal protection intelligence with evidence correlation and a zero-confusion UI, feeding the existing Phase 1–9 pipeline (no duplicate authority anywhere)
- New `protection/intelligence` layer: `BlocklistMatch` (DEFINITIVE/SUSPECT), `SignalObservation` + `ObservationStore` (max 24 observations, persistence holds only `domain | matchClass | timestamp | policyVersion` — no URLs, queries, messages or search text), `ProtectionCorrelationWindow` (5-min window, 60-s repeat dedup mirroring `LockEngine.DEDUP_WINDOW_MS`), `EvidenceCorrelator`, `ProtectionIntelligence`
- Classification rule: DEFINITIVE (explicit blocklist rule / adult TLD / brand substring) arms immediately; SUSPECT (whole-label token) needs independent corroboration. Ordinary and medical domains (`sussex.ac.uk`, `adultswim.com`, `xxxlutz.com`, `mayoclinic.org`) never match
- Correlation: backward-looking only; corroboration only among SUSPECTs (distinct domain within 5 min, or same domain ≥60 s apart); definitive observations never corroborate suspects; duplicates inside the dedup window produce no new event
- New evidence type `ProtectionEvidenceType.CORROBORATED_ADULT_CONTENT`; `DefaultRiskEngine` gained an exhaustive CONFIRMED arm; `ProtectionEscalationEngine` now qualifies on `isAdultDomainEvidence && isActionable`
- Self-healing `ProtectionConsistency`: DETECT → RECONCILE → RESTORE → READ BACK → VERIFY; a divergent session mirror is repaired from the LockEngine deadline and verified on a second read; an unverifiable repair is reported as an ERROR, never as success; expired session with a leftover deadline is not alarmed; LockEngine is never written
- `DefaultIntegrityEngine` now returns real `policyConsistent`/`sessionConsistent`/`lockTaskConsistent` verdicts (previously hardcoded `true` — genuine defect fixed)
- Zero-confusion UI: titles "You're Protected" / "Restricted Mode" / "Extra Protection" / "Restoring Protection" / "Protection Needs Attention"; precedence mismatch → recovering → HARDENED → restricted → protected; shared `ProtectionDetailsCard`; friendly app labels (never package names); one countdown from `LockEngine.formatRemainingBrief()`; no pause/bypass/disable control anywhere; no developer state name reaches a title
- 315 unit tests + 3 instrumented tests passing; debug (19 MB) and release (13 MB) APKs built locally
- Separate finding: no update checker exists in the tracked tree (deleted in v2.0.0); not resurrected

## v2.1.0 - 2026-09-21
- Phase 7 — Protection UI integration. The Compose UI now observes the REAL backend protection state through a one-way data flow: `authoritative backend → ProtectionStateBridge → ProtectionUiState → Compose UI`. The UI is rendering-only; it can never become a security authority
- New `DefaultProtectionStateBridge`: the single read-only translator combining the protection state store, the LockEngine/LockStore deadline (sole authority), the live enforcement read-back, the integrity engine, the app-policy resolver and the event store. It writes nothing, computes no deadline and exposes no disable/pause/bypass
- `ProtectionUiState` minimally extended with `enforcementStatus` plus derived `isRecovering` / `enforcementVerified` / `enforcementMismatch`. The existing `ProtectionState` enum is reused — no second state machine
- The lock screen now distinguishes Restricted Mode vs Hardened Mode, shows the escalation message and the honest enforcement status. HARDENED reuses the SAME deadline as RESTRICTED — there is deliberately no second timer
- A recovery/reconciling backend shows a non-bypassable "Restoring Protection…" screen; an enforcement mismatch shows "Protection Warning" and is never labelled as protected
- The countdown is derived from the authoritative LockEngine deadline (`LockEngine.remainingMillis`), never recomputed; the display ticker only re-reads it
- Process death / reboot: the UI reconstructs itself from the persisted backend state — a fresh bridge reading the same stores reproduces the screen
- Removed the superseded `LockViewModel` so there is exactly one countdown owner
- 262 unit tests + 3 instrumented tests passing; debug and release builds verified; release APK confirmed to contain no debug test seam

## v2.0.0 - 2026-09-16
- Riy is now exactly one thing: a **porn blocker + automatic 2-hour device lock**. Every unrelated feature is gone — no in-app browser, no address bar/search UI, no image-search tier, no on-device NSFW classifier (model + TFLite dependency removed), no GitHub auto-update, no awareness pause/trigger/metrics flow, no maintenance window, no extra dashboards or settings
- Blocking is unchanged and proven: DNS-filtering VPN answers adult-domain lookups with 0.0.0.0 before any connection (works for HTTPS too, no TLS interception), plus enforced Google/Bing/DuckDuckGo/Yandex SafeSearch and YouTube Restricted Mode at DNS level
- New lock: an adult-domain detection arms a lock of EXACTLY 2 hours from the trigger moment. The deadline is a persisted wall-clock value, so it survives app restart, force-stop and device reboot; only the deadline clears it
- Non-dismissible lock screen (🛡️ Protection Active · HH:MM:SS countdown · "Porn search detected." · "Use this time to step away from the urge."): no close button, no back-button bypass, no notification bypass
- Honest detection point (unchanged, now the only trigger): a keyword typed in external Chrome is inside encrypted HTTPS and invisible to any non-MITM app, so no fake keyword detection exists. What IS detected is the adult-domain DNS lookup that must precede every porn-site visit
- Minimal single-screen UI: protection status (real service state) + Enable Protection; the lock screen replaces it while locked
- 67 unit tests + 3 instrumented tests passing; release build verified


## v1.4.0 - 2026-09-01
- Adult search-keyword policy layer: search-engine URLs (Google, Bing, DuckDuckGo, Yandex, Yahoo, Ecosia, Startpage, Brave, Qwant, Mojeek) are inspected in the app's protected browsing and adult queries are BLOCKED before the results page is ever fetched — a real request-level block with an "Adult Search Blocked" page
- 45+ explicit adult keywords as whole-word tokens (porn, xxx, sex, nude, naked, hentai, rule34, nsfw, erotic, ... ) — lookalikes (Essex, sexton, dickens, analysis) never match
- Context-aware combo rules: hot/sexy/adult + girl/photo/pics/images/woman/women/content block together ("hot photo" blocked; "hot weather", "hot coffee", "adult education", "girl education", "fashion photo" allowed)
- Bypass hardening: URL-encoding (%20, double-encoded %2520), '+' separators, any letter case, extra separators (hot...girl) all normalized and caught
- Unit tests for every requirement example; on-device verified: Google 'hot photo' and Bing 'sexy photo' show "Adult Search Blocked", 'adult education' loads normally
- Honest limitation unchanged: queries typed in external browsers (Chrome) are inside TLS and invisible to any non-MITM app — those searches rely on enforced SafeSearch + DNS layers only


## v1.3.1 - 2026-09-01
- Strict NSFW tier on Google Images result pages: the "highly suggestive but non-explicit" band (0.35-0.60 classifier score) that Google SafeSearch leaves visible ("hot photo" / "sexy photo" results) is now blocked inside the app's protected browsing
- Normal threshold (0.60) everywhere else — fashion/celebrity/beach photography keeps working without false positives
- Verified on-device: hot photo (2), sexy photo (1), hot girl (4), sexy girl (2), nude (2) images blocked live; fashion dress (0) — no false positives; Chrome limitation unchanged (external browsers rely on SafeSearch + DNS layers only)


## v1.3.0 - 2026-09-01
- On-device NSFW image classifier (Yahoo OpenNSFW TFLite, bundled) — images rendered inside the app's WebView are classified at pixel level; explicit imagery is blocked even when it comes from non-adult hosts (e.g. SafeSearch-filtered "hot girl" Google Images results)
- Threshold tuned high (0.60) so swimwear/celebrity/fashion photography stays allowed
- playboy.com added to DNS blocklist
- New test entries: Google Images "hot girl" classifier check, suggestive-photos classifier check, Wikimedia explicit check
- 74 unit tests passing; end-to-end verified on emulator (4 suggestive images blocked live on a Google Images page)


## v1.2.1 - 2026-09-01
- Stricter filtering: suggestive/softcore adult categories added (79 -> 116 blocklist rules)
- Adult brand substring heuristics (xhamster, redtube, chaturbate, onlyfans, rule34, ...) catch mirror TLDs automatically
- New whole-label tokens (nsfw, sexy, boobs, erotic, escort, horny) with false-positive safety (nsfwjs.com, escortedtours.com, sexyhair.com stay allowed)
- In-app WebView URL-level content filter: adult pages and explicit adult assets (images) blocked without any TLS interception
- Google Images explicit searches verified returning SafeSearch-filtered results in Chrome



## v1.2.0 - 2026-09-01
- Google SafeSearch enforced at DNS level (forcesafesearch.google.com VIP pinning) — cannot be disabled from browser/Google settings
- Bing Strict, DuckDuckGo Safe, Yandex Family and YouTube Restricted mode enforced the same way
- Fixed tun idle-EOF bug that could stop DNS filtering on some devices
- Fixed SafeSearch VIP cache to handle CNAME chains and HTTPS-RR hint bypass
- Boot restore hardened: establish retries with backoff (12 x 10s window)
- Bypass hardening: more public resolver IPs routed (Level3, DNS.WATCH, Comodo, Dyn)
- 63 unit tests passing; end-to-end verified on emulator (search, incognito, direct URLs, subdomains, reboot)



## v1.1.0 - 2026-09-01
- Adult content blocker: DNS-filtering VPN service (no HTTPS interception)
- Jetpack Compose UI with real-time Protection ON/OFF status
- In-app "Check / Test Protection" with Content Blocked screen
- Protection persists after app close and is restored after reboot
- Boot-receiver with establish retry; self-heal on app open
- Built-in adult domain blocklist (subdomain + TLD/keyword heuristics)


## v1.0.1 - 2026-08-31
- Verified auto-update check


## v1.0.2 - 2026-08-31
- Auto-update patch

