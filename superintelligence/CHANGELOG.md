# Changelog - Superintelligence

All notable changes to the **Superintelligence module** are documented in this file.

This module is versioned independently of the game it wraps. The game is
[Shattered Pixel Dungeon](../README.md).

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- `sync-opencode-server.bat` and `superintelligence/tools/opencode-sync/` mirror the local OpenCode config, skill router, SQLite database, auth, storage and git repo to the home server under new paths with checksums, backups, atomic swaps, rollback, loopback-only service binding and a Linux `remote_setup.sh` that installs Node, JDK 24, OpenCode 2.2.7 and billion-context. Existing server directories are never overwritten without `--replace`, and the server sync has not been run yet.

### Changed
- Search spots now only count walls cardinally adjacent to the hero, because intentional search reveals hidden doors only inside the hero's field of view; previously diagonal walls were marked searched without being revealed, leaving hidden stairs unfound until the turn limit. Identify scrolls target the best unknown gear or potion, dew is collected only on depth 20 and later, and the retry search can chain DM300 and Dwarf King beams into the final depth. Added gate cases for identify targeting, dew collection and search-wall visibility; `tacticscheck` 13, `teachercheck` 50, 30-seed teacher averages 5.30 depth (0/180 wins), and EVAL-1 retries reach depth 16. Research notes and the AI gap report are in `reports/Shattered Pixel Dungeon AI strategy gaps.md`.
- Evasive movement in `Tactics`, `GooFight`, `Positioning` and retreat pathing avoids harmful gas, hazard tiles and active traps instead of stepping through them to kite or escape; stepping out of existing gas still takes the least dangerous adjacent tile. Added a gate case that fails without the fix; `tacticscheck` 13, `teachercheck` 46.
- Dwarf King's summon list now preserves level order, making retry search deterministic across runs. The teacher descends through depth 14 at 60% or more health instead of finishing item sweeps, walks directly toward DM300 and approaches its arena to trigger the seal on depth 15, and retries WARRIOR EVAL-1 reaches depth 15 at 76/85 health in 5000 attempts (0 wins); `tacticscheck` 12, `teachercheck` 46.
- Added `EndgameBeam`, an optional depth-25 search started by `SPD_RETRY_ENDGAME=1` from the best final checkpoint. It searches movement and item-use branches with the teacher as the deterministic branch, prioritizes killing fists and luring invulnerable fists away from Yog, kills the Rusted Fist through deferred Viscosity damage, dodges Yog's targeted final-phase beams, and guides the hero to the Last Level amulet. The first full-game win is `retry WARRIOR EVAL-0 endgame win depth=26` in 365.7 s (`superintelligence/out/retry-endgame-amulet.log`); `tacticscheck` 12, `teachercheck` 46.
- The teacher reads the Dwarf King's Crown, drinks Mind Vision at the final depth, prioritizes vulnerable Yog fists, plants Firebloom from half health to clear Soiled Fist grass, skips trap seeds against nearly dead adjacent enemies, and avoids reading the Unstable Spellbook while low on health beside the invulnerable final boss alone. `RetryDiag` traces medium-health depth-25 attempts and exposes Yog phase and fist casts in depth-25 traces; retry search on EVAL-0 with WARRIOR reaches depth 25 at 92 HP and 285.9M score in 5000 attempts (0 wins); `tacticscheck` 12, `teachercheck` 46.
- Combat lookahead is disabled by default because restoring its snapshot changed game state and broke replay determinism in the `boss.king20` scenario and in-process worker recordings; it also skips the Dwarf King when manually enabled. `scenariocheck`, `inprocesscheck`, `tacticscheck` 12, `teachercheck` 46, and `verifycheck` 19 pass again.
- Workflow directives now cover Linux bash, tiered fast-loop validation, trace truth with `perturbed=1`, picker warnings, subagent and A/B protocols; A/B runs are validated in separate worktrees with reports under `superintelligence/out/evidence/ab/`. `RetryDiag` prints `[TIMING] retry <hero> <seed> total=... restore=... pick=... policy=... trace=... step=... other=... attempts=... steps=...` on win and fail via `RetryTiming`, prints the executed action after perturbation with `perturbed=1` on the T line, skips GEAR/NEAR/MOBS/MAP/MAP24/INV/WATER/M18/H18/D25 blocks under `SPD_RETRY_TRACE_COMPACT=1`, and prints `[WARN] retry pick=<value> missing in beam depth=<d>` once when a non-auto `SPD_RETRY_PICK` misses; `RetryTrace` holds the trace printer and picker selection; `VerifyCheck` asserts the timing summary format (19 checks). Smoke run `SPD_RETRY_TRACE=last SPD_RETRY_TRACE_COMPACT=1` on `500 WARRIOR EVAL-0 0.03` logs `[TIMING] retry WARRIOR EVAL-0 total=21.794s restore=1.786s pick=0.010s policy=2.256s trace=0.028s step=14.454s other=3.260s attempts=500 steps=90899` with T lines and no INV lines.
- The teacher heals and activates Endure before throwing or fleeing while blind, treats visible Yog minions as unsafe neighbors in blind movement, targets vulnerable fists as well as other nearby minions, delays depth-25 Endure until Yog drops below 701, and does not rest or explore at depth 25 while an awake enemy is within 8 tiles. Retry search on EVAL-0 with WARRIOR reaches depth 25 at 120 HP and 286.7M score in 5000 attempts (0 wins); `tacticscheck` 12, `teachercheck` 46.
- The teacher now fights nearby Yog minions before rushing Yog, always clears adjacent enemies before striking Yog, targets nearby Rippers even while Yog is vulnerable, uses depth-25 blindness and trap/fire tactics, and `RetryDiag` weights depth-25 boss progress, supports `pos`/`turn`/`hp` pick modes, and prints depth-25 diagnostics. Retry search on EVAL-0 with WARRIOR reaches depth 25 at 69 HP with 283.6M score in 5000 attempts (0 wins); `tacticscheck` 12, `teachercheck` 46.
- The teacher no longer tries to read Scroll of Teleportation on a boss floor, where teleportation is blocked and the scroll is not consumed; it used to retry the scroll on every other decision during the Tengu fight. Added a teacher gate case that fails without the fix; `tacticscheck` 12, `teachercheck` 45.
- The teacher brews three matching seeds into a potion at an alchemy pot, drinks healing at depth 25 while starving, uses Stone of Flock and Stone of Shock against visible foes at depth 24, activates Endure at depth 24, and skips sleeping mobs while exploring there; `RetryDiag` reaches depth 25 on EVAL-0 with WARRIOR (0 wins in 5000 attempts). `tacticscheck` 12, `teachercheck` 45.
- The teacher runs bounded combat lookahead when wounded or surrounded, extends douse travel reach to 32 tiles, keeps Dwarf King invulnerable while shielded, and collects nearby dew at depth 20 and later; `RetryDiag` disables lookahead by default, weights depth-24 health, and traces depth-25 attempts. 30-seed teacherdiag per class averages 6.36 depth (0/180 wins) against 5.63 before; `tacticscheck` 12, `teachercheck` 44.
- The teacher plants Sungrass only at or below half health, and `RetryDiag` traces depth 24 attempts with nearby tiles, traps, plants, mobs, and waterskin volume, scores a carried Sungrass seed, and prints seed subtypes. `tacticscheck` 12, `teachercheck` 44.
- In Demon Halls and later the teacher eats only when starving, heals on a planted Sungrass seed (throwing one beside it and stepping onto it when none is planted), throws Stone of Shock when wounded or outnumbered, and rushes stairs when critically hurt; `RetryDiag` prints seed subtypes and traces depth 22 attempts. Retry search reaches depth 24 with 17 HP on EVAL-0 (0 wins in 5000 attempts); WARRIOR 30-seed teacherdiag 6.30 (0/30 wins); `tacticscheck` 12, `teachercheck` 44.
- The teacher uses a carried Stone of Enchantment on unenchanted weapon or armor when no foe is beside it, keeps attacking Dwarf King through his phase-two barrier, and `RetryDiag` scores Purity with Paralytic Gas, gear tier and level, hero level and max health; `tacticscheck` 12, `teachercheck` 44. Headless guards cover sprite nulls in Char death, Ghoul revival/fx, Dwarf King summon particles and GameScene.addSprite; retry search reaches Dwarf King at depth 20 on EVAL-0 (0 wins in 5000 attempts).
- The teacher equips Dwarf King's Crown, confirms the chosen armor ability, and activates non-targeting class armor abilities (Endure for Warrior, NaturesPower for Huntress, others when applicable); it uses Seal Shard remains at depth 20 and later, and `RetryDiag` keeps HP-weighted late-floor checkpoints with pick and trace controls. Retry search reaches depth 21 on EVAL-0 (0 wins in 5000 attempts), `tacticscheck` 12, `teachercheck` 44.
- The teacher spots visible foes through walls while out of sight, values far targets for Blink and wands, skips passive pylons and supercharged DM300, targets active pylons and DM300, and uses Mind Vision, Invisibility, gas throws, Stone of Blink, and Timekeepers Hourglass against bosses. `RetryDiag` keeps a beam of floor and mid-floor checkpoints with resource-aware scoring and trace output. WARRIOR 30-seed teacherdiag 6.47 (0/30 wins); `tacticscheck` 12, `teachercheck` 44.
- The teacher chooses Warlock for a Mage at the subclass prompt, values adjacent targets by expected turns to kill, uses Psionic Blast, Rage, Cleansing, Purity, Invisibility, Shielding, Earthen Armor and Retribution, and throws Paralytic or Toxic Gas while immune. Added `retrydiag` (floor-checkpoint retries with perturbed actions) and `rolloutdiag` (bounded rollout lookahead benchmark); WARRIOR 30-seed teacherdiag 6.50 (0/30 wins), `tacticscheck` 12, `teachercheck` 44.
- The teacher drinks a known healing potion when bleeding or poisoned and at or below 60% health even with no visible foe, steps out of water when it can escape a Piranha, and avoids gambling an unknown potion against a boss. `Positioning` now holds the Piranha escape. 30-seed teacherdiag: WARRIOR 6.47 (0/30 wins), against 6.23 before; `tacticscheck` 12, `teachercheck` 44.
- The teacher uses a carried wand or staff on an adjacent foe when wounded or when its melee accuracy trails the foe's evasion, keeps resting while starving when no food remains, and attacks a Piranha that corners it on land instead of waiting. `TengusMask` is used after Tengu when no subclass has been chosen yet, and Goo movement helpers moved to `GooFight`. 30-seed teacherdiag after the batch: WARRIOR 6.23, MAGE 5.40, ROGUE 5.43, HUNTRESS 5.70, DUELIST 5.00, CLERIC 5.50 (0/180 wins), against 5.60/4.93/4.43/5.43/4.37/5.30 before; `tacticscheck` 12, `teachercheck` 44.
- Boss approach now targets the nearest hunting boss (ignoring supercharged DM300), stops approaching bosses or ranged foes when holding a ranged attack, and skips invulnerable targets when checking shootable cells. The teacher also drinks from a non-empty waterskin when wounded, uses Mirror Image against bosses when no image is alive, searches every living necromancer when choosing a guardian, and picks a deterministic approach cell. 20-seed teacherdiag: WARRIOR 6.25, MAGE 4.90, ROGUE 4.85, HUNTRESS 6.00, DUELIST 5.10, CLERIC 6.25 (0/120 wins), against 5.05/4.70/4.10/5.30/5.55/5.65 before the change; `tacticscheck` 12, `teachercheck` 44.
- Merged Shattered Pixel Dungeon v4.0.3 (`0fbf411d7`). Scenario fixtures follow the new game rules: Crystal repairs while striking, Ring of Force bonus sampling stays off the gameplay RNG, Warlock's marked rat stays passive while the hero lands the hit, enhanced clobber targets the sturdy rat, and Yog fist fights level the hero's weapon so RottingFist's bleeding conversion can be observed. `HeadlessServices.SilentAudio.dispose` implements the new no-op API. `VerifyCheck` opens inventory twice so the empty-binding case still has a second slot step to exercise. `scenariocheck`: 895 scenarios verified twice, 0 failures.
- Re-recorded 33 rollout corpus recordings under v4.0.3 with `rerecord` and rebuilt the drop, throw, death and fall fixtures. `playbackcheck`: 29 checks passed; `viewcheck`: all 37 recordings played clean in the real viewer.
- Batched collection throughput on the RX 6900 XT rises from ~33K to 54.7K turns/s median (61.5K last round) at 48 environments and 4 OpenCL engines, with pure inference at 113K forwards/s and env-only at 139K turns/s (130 us core time a turn). Observation, action mask, travel, reward and collector paths reuse buffers and incremental deltas; OpenCL inference adds packed-grid conv, grouped reduce-concat, sliced trunk GEMM, a 512-thread LSTM/head kernel, async readback, and direct packed forwarding. `BatchedInference` defaults to 4 engines, 8 target rows, and 100 us gather/quiet windows. Verification: `scenariocheck` 895 passed, `playbackcheck` 29 passed, `gpucheck` batched within 2.8e-7, `SparseObservationCheck` sparse equals dense.
- The six rules in this batch measure together at 5.758 mean depth on EVAL-0..1499 at temperature 0.5, floor 4+ 1173, floor 6+ 864, turns 2027, teacher agreement 0.997, against 5.697 / floor 6+ 826 for the same weights and teacher with none of them (`out/evidence/session-1120/rules-eval.log`, baseline `train-1120a-eval.log`). That is +0.061 from necromancer precedence, keyed chests, the four indicator guards, the 1800 floor cap, the Mage boss weapon and focus fire together.
- Focus fire: among adjacent foes that may be attacked, the teacher hits the one with the lowest current HP, ties broken by the lowest cell index, instead of the first in `getVisibleEnemies()` order, except that an adjacent necromancer outranks any lower-HP foe. `Tactics.strike` holds the choice (called from `DescentBot.attack`), and `Tactics.weaker` holds the tie-break. `teachercheck` cases (`TeacherTargetCases.focusFire`, `focusFireTies`, and the adjacent half of `necromancerBeforeSkeleton`): one-hit rat against a full one, equal health with the higher cell placed first, and an adjacent necromancer against a rat at 1 of 8. Red with the ordering removed (landed on the full rat at 1268), with the cell tie-break removed (landed at 1269 instead of the lower cell 1268), and with the precedence reversed (landed at 1270 instead of the necromancer at 1269).
- While a boss hunts the hero, a Mage equips a carried melee weapon of a higher tier than the staff when strength permits and it is not known cursed, instead of keeping the staff by class rule. `DescentBot.betterWeapon` allows the swap only then, `Tactics.bossWeaponSlot` finds the slot and `DescentBot.world`/`useSlot` spend the action on it; outside a boss fight the staff is kept. `teachercheck` case (`TeacherTargetCases.mageSwapsToAWeaponAgainstABoss`): red without the exception, the staff stays in hand for 8 steps beside a hunting Goo; green, a tier-2 shortsword is equipped. `TeacherTargetCases.mageKeepsTheStaffOutsideABossFight` holds the other half: beside a rat with no boss hunting, a Mage carrying the same sword keeps the staff, and it is red when the `bossHunting()` clause is dropped. `TeacherConductCases` is split into `TeacherTargetCases` for the line limit.
- The floor turn cap is 1800, up from 1500 (`env.turn_limit_per_floor`, `EnvConfig.turnLimitPerFloor`, `.env.example`). The teacher's longest floors ran close enough to the old cap that a floor could end before it was explored; `configcheck` holds the file, the example and the compiled default in both directions.
- A keyed chest is a travel target. `Travel` closed every `LOCKED_CHEST` and `CRYSTAL_CHEST` cell, so the teacher never walked to a chest whose key it carried; it now leaves the cell open and offers `TRAVEL_ITEM` on it while the floor's own `GoldenKey` or `CrystalKey` is held and `Dungeon.branch == 0`, matching `Hero.actOpenChest`, and the existing heap press opens it on arrival. `Travel.RULES` 4 -> 5; older recordings read their own rule version and resolve as before. `travelcheck` case 11 (`checkKeyedChestsAreTravelTargets`): with no key the chest is not a target and its cell is closed, with only the other key still closed, off the main branch (`Dungeon.branch != 0`) still closed, with the key under rules 4 still closed, with the key under rules 5 the target and walkable, and the chest opens within 30 `TRAVEL_ITEM` steps; red without the rule (target -1, cell closed), and red for the branch and wrong-key clauses when they are dropped. Its early returns restore `Travel.rules`.
- The teacher hits a necromancer before its skeleton. `NecroSkeleton` is raised again by its `Necromancer`, so damaging the skeleton while the necromancer lives trades a hit for nothing; `Tactics.guardian` marks the skeleton as protected while a living `Necromancer` or `SpectralNecromancer` is visible, `DescentBot.attack` and `shootable` skip it, the sneak attack in `Tactics.act` skips it, and `Tactics.approach` walks the hero to a free cell beside the guardian rather than onto the skeleton. `teachercheck` case (`TeacherTargetCases.necromancerBeforeSkeleton`): red without the rule, `MOVE_NW` onto the skeleton; green, the necromancer is hit within 20 steps and the skeleton keeps its 20.

### Fixed
- A guarded skeleton beside the hero no longer stalls the teacher when the necromancer cannot be reached: `Tactics.strike` walks toward the guardian when there is a step, and otherwise attacks the adjacent guarded skeleton instead of returning null into `WAIT`. `teachercheck` case (`TeacherTargetCases.guardedSkeletonIsAttackedWhenWalledOff`): the necromancer stands two cells off with every other neighbour walled, so `Tactics.approach` has no step; red without the fallback, the skeleton is never attacked in 3 decisions; green, the first decision is an attack on its cell. `DescentBot.attack` now delegates the choice to `Tactics.strike` so both modules stay under the line limit.
- Four headless NullPointerExceptions in the game's own `TargetHealthIndicator` reads: `Char.defenseProc` (the non-Cleric `SHIELD_OF_LIGHT` cut), `Ratmogrify.activate` (the target reset), `Feint.activate` (the visual attack target) and `Pasty.satisfy` (the Pride charm). Each is a null guard and is a no-op with a scene. `scenariocheck` scenarios `guard.shield-of-light`, `guard.ratmogrify`, `guard.feint` and `guard.pasty-pride` reach each path with no indicator and fail with the NPE at the named line with the guard removed; the existing `armor-ability.Ratmogrify`, `armor-ability.Feint`, `spell.ShieldOfLight`, `talent1.SHIELD_OF_LIGHT` and `talent2.IRON_STOMACH` scenarios still pass.
- `viewcheck` no longer fails its continue-on-divergence diagnostic when the "on" child freezes after it has already played past the divergence. Two full runs on 2026-11-19 failed with that child silent after step 42 of 44 (heartbeat stopped at frame 480 of 646), so the comparison read `on=null`; it did not recur in two more full runs or 13 isolated ones. A stalled child now counts the step it reached, which is the evidence the check needs (42 against 10), and every stalled child is dumped (`jstack` plus its output) to `out/evidence/viewcheck-stalls/` before it is killed. The per-child stall line is `[WARN]`; the verdict stays with the caller. New diagnostic: a child stalled after step 42 counts as 42 (red with the count removed).

### Added
- Recordings carry the damage the hero took by source: `damage=Source:amount,...` for the whole run and `damage_tail=...` for the final 20 turns. `:superintelligence:damage --args="<replay|seed>"` prints the top causes of death, and `verifycheck` checks the recorder, header round-trip and query output. Old recordings without the fields still read and verify.
- Tengu bench and two Tengu rules (`policy.TenguArena`). Only 21 of 1500 EVAL runs reach him, so the rules were measured on an analysis bench (`out/analysis/fa1118/TenguBench.java`, `tengu.ps1`): 120 runs that start on floor 10 with a level-13 hero, mail armour +2, weapon +4, two healing potions and the cell key. (1) After phase one the level is in `FIGHT_PAUSE` and Tengu is gone; the hero has to walk back to row 8 to start the arena, but the floor is sealed and travel has no target, so the teacher stalled (51 of 120 bench runs with a weaker kit). It now walks to the nearest cell in row 8 or above: arena reached 11 -> 62 of 120. (2) Each jump in phase one lays a patch of hidden Tengu dart traps (shown for two seconds, never searchable, always with a clear path); the teacher's own pathing in `Tactics` now leaves them out: poison 5017 -> 335 of the damage taken over 120 fights. Bench wins 14 -> 25 of 120 with both. Measured and dropped: stepping off bomb blast cells, shocker and fire (13 wins with it against 25 without; the steps away from Tengu cost more shuriken damage than they saved), bombs only (19). EVAL-0..1499 5.711 -> 5.713, floor 12 reached 2 -> 5. Damage over 120 bench fights before the rules: Tengu at range 10458, poison 5017, Tengu beside 3422, shocker 2820, bombs 2302, fire 1176. `teachercheck` 38 (`diag.TenguCases`, red without the trap rule: `MOVE_W` onto the trap); scenario `prison.tengu-pause` (red without the walk: still `FIGHT_PAUSE` after 60 teacher steps). `prison.tengu-phase` shares its setup.

### Changed
- `issues.md` 41 is closed as not reproducible, not as fixed. Two full runs on the 30-plane network died about 20 minutes in: generation time climbed from about 2 s to 14-23 s from minute 5 to 9, workers sat in `clEnqueueReadBuffer`, the machine was about 20% busy with 27 s of GC in 20 minutes, and the watchdog fired after 180 s and 900 s with no worker progress and no driver reset logged. The watchdog and `TrainerWorkers.reportSlowest` landed to name what a stall is waiting on. Since then, with apps open: 1250 generations in 32 minutes (`clear-long`), 30 minutes at 21-25K turns/s (`post-review`, `post-review2`), and 2 hours, 1923 generations, 48 x 2 in-process at 23-26K turns/s with slowest generation 25 s (the first, warm-up) and slowest episode 21 s (`out/evidence/train-1118c.log`), none stalled. The cause was never established. A recurrence still prints every inference engine's stage, rows and elapsed time, the stacks that are not in a GPU read, and halts with status 3.
- The teacher closes on Tengu. He hits at accuracy 20 from range and 10 beside the hero, and the teacher waited two cells off while he threw (`p12-teacher` e11) or traded bow shots with him. Tengu joins the foes `Tactics.charge` walks up to. EVAL-0..1499: 21 runs reach floor 10 either way, 9 pass Tengu against 5; depth 5.708 -> 5.711. Also measured and dropped: not shooting at him at all (4 pass). `teachercheck` 37 (red without him in the list: `HUNT`).

### Added
- The Rogue cloaks before a foe arrives. With a hunting foe two cells off the teacher used to wait one turn; with the Cloak of Shadows equipped and charged it now spends that turn cloaking, so the first blow is a sneak attack (always hits, and the dagger rolls 75%-to-max). One activation costs one charge; the blow ends it. EVAL-0..1499 5.681 -> 5.708, Rogue 4.89 -> 5.06 (dead on floors 1-4 42% -> 40%). `teachercheck` 36 (red without the rule: `WAIT`, hero visible).

### Changed
- On a boss floor the teacher rests to full health whenever it is calm, not only below 90% (60% without food). Lost Goo fights started at 36 of 43 HP against 43 of 45 in won ones (`p12-teacher`). EVAL-0..1499 5.647 -> 5.681, floor 6+ 822 -> 835. Also measured on Goo and dropped: a higher cap on stepping out of a corner (8 -> 20 or 60 changed nothing; the cap never binds) and stepping to a neighbour from which a dodge exists (5.702 against 5.730 on EVAL-0..499). Charged Goo hits are 14.6 damage a lost fight against 4.4 a won one; 30 of 508 charged turns had no cell out of reach. `teachercheck` 35 (red without the rule: `TRAVEL_ITEM`).

### Added
- The teacher uses three class kits (`policy.ClassKit`). The Cleric casts Guiding Light from the Holy Tome at a foe in the line of fire (`USE`, tome, option 1 of `WndClericSpells`, aim; the `ITEM` macro already hands those three steps to the teacher). The Duelist lunges with her Rapier at a foe two cells off (`USE` on the equipped Rapier is its ability for her). The Mage zaps a foe beside her while the staff has charge, instead of a tier-1 swing (`aimed()` falls back to that foe; other ranged items still need range 2). EVAL-0..1499 teacher 5.325 -> 5.647, floor 6+ 750 -> 822; by class Cleric 4.64 -> 5.88 (dead on floors 1-4 50% -> 28%), Mage 4.41 -> 5.06 (51% -> 33%), Duelist 5.33 -> 5.47; the other three unchanged. The policy of `train-1119d`, not retrained, reads 5.273 -> 5.483 at temperature 0.5 with the first two. `teachercheck` 34: three cases in `diag.ClassKitCases`, each red with its clause removed.

### Changed
- The teacher's step out of harmful gas or fire is offered as `TACTIC`. The observation has no plane for gas or fire, and on the teacher's 2941 escape steps the policy of `train-1118c` did not move 49.5% of the time. `DescentBot.world` now sets `tacticStep` to the `escape()` step, so the label is `TACTIC` and the macro resolves to the move. The same weights, not retrained, read 3.540 -> 3.734 mean depth on EVAL-0..499 (floor 4+ 209 -> 232, floor 6+ 64 -> 69). `teachercheck` case 16: in toxic gas the label is `TACTIC` and it resolves to a direction (red: `MOVE_SW` and null).

### Changed
- After a `TACTIC` that opens the talent menu the teacher picks the talent, as it already picks the slot after `ITEM`. The policy pressed the macro but chose its own talent: with the teacher choosing slots and targets it read 5.324 against 5.166 on EVAL-0..499. `EpisodeCollector.teacherPicksNext( chosen, primitive )` now covers both macros. The policy of `train-1119d`, not retrained, reads 5.065 -> 5.188 on EVAL-0..1499, floor 6+ 640 -> 694. `teachercheck` 31 (red with the talent clause removed).

### Added
- The teacher spends its talent points. It never opened the talent menu: 88% of dead heroes held unspent points. With no foe in view and a point to spend it now opens the menu (`TACTIC`) and `policy.TalentChoice` picks by position within the tier: fourth, third, first, second, which for tier 1 is the defensive talent, the combat talent, the meal talent, then the intuition talent. On 2026-11-18 spending points on the first legal talent had measured no gain; with heroes living longer it does, and the order matters. EVAL-0..499 against 5.190: first legal 5.238, meal first 5.284-5.302, combat first 5.388, defensive first 5.368. EVAL-0..1499: defensive first 5.325 (floor 6+ 750), combat first 5.309, against 5.161 (688). `teachercheck` 30: a level-3 Warrior's two points go into Iron Will (red: `HUNT`, none spent). The policy of `train-1119d` reads 5.065 under it: it presses the macro but chooses its own talent until trained on the label. `toWater` and `unlock` moved from `DescentBot` to `Tactics`, which keeps `DescentBot` at 463 lines.

### Fixed
- The teacher closes on a foe that shoots. Against a DM-100 two or three cells off it waited for the foe to come, as it does for melee foes, or went on travelling, and was zapped where it stood: DM-100 was the largest single cause of death at 24fe80512, 78 of 500. `Tactics.charge` steps toward the nearest hunting Shaman, Trickster, DM-100, Eye, Warlock, Scorpio or Necromancer that is not adjacent, after the hero's own ranged attack and before the wait, as `TACTIC`. `teachercheck` 29 (red: `HUNT`). EVAL-0..1499: teacher 5.123 -> 5.161. Most of those deaths remain: the heroes that die there enter the fight at half health and starving (46%).
- Travel leaves skeleton remains and tombs alone (travel rules 4). A cursed item in remains raises a wraith, which a low-level hero can hardly hit: wraiths killed 34 of 500 teachers, most on floors 2-4. Dropping remains as a `TRAVEL_ITEM` target changed nothing (38), because every travel step onto a heap opens it; with their cells also closed to travel paths the wraith deaths leave the table. `Travel.collectable` refuses `SKELETON` heaps and `passThrough` closes `SKELETON` and `TOMB` cells. `travelcheck` 19: remains in view are no target and on no path, and under rules 3 they still are the target. EVAL-0..499 5.024 -> 5.158; EVAL-0..1499: teacher 4.974 -> 5.123, floor 4+ 1039, floor 6+ 688; the policy of `train-1119c` 4.879 -> 4.995.

### Added
- The teacher opens locked rooms, and every blow is `TACTIC`. Travel treats a locked door as a wall, so the laboratory's strength potion, the library's scroll, the armoury, crypt and treasury stayed shut: heroes reached floor 6 at 11.8 strength with 3.2 upgrades, half of them in cloth. With an iron key for the floor `DescentBot.unlock` walks to the nearest known locked door and into it (`TACTIC`); strength at floor 6+ rises to 12.2, armour tier 1.56 -> 1.78, weapon tier 1.64 -> 1.89, and on floor 10 it opens Tengu's cell. The first version cost depth (4.872 -> 4.654 on EVAL-0..499): it struck the statue of every statue room (27 deaths in 500) and alternated with travel whenever a harmless mob was in view. So a passive `Statue` is now `Travel.peaceful` like a passive exile, and the unlock and shop steps no longer wait for an empty view. The trained policy followed the teacher on 99.8% of calm steps but struck a different adjacent foe 13% of the time, 26% in the last ten steps before a death: `tacticStep` now carries `attack()`, and a hero that may not strike the foe beside it (charmed) waits instead of travelling into it. `teachercheck` 28, three cases red before.
- Travel rules 3 end three stalls found by tracing 1500 runs: `TRAVEL_STAIRS` into the locked exit of a sealed boss floor (10), onto the quest ghost standing on the stairs (7), and into a foe the hero is charmed by (4), each a step that spends no time. `Travel.stairs` has no target while `level.locked`, and `freshStep` returns no step onto an NPC or a peaceful mob. `travelcheck` 18. Recordings stamped 2 or lower replay as before. EVAL-0..1499 with both entries: teacher 4.802 -> 4.974, floor 4+ 989, floor 6+ 650, stalled endings 43 -> 10; the policy of `train-1119c`, not retrained on any of it, 4.495 -> 4.879, floor 6+ 621, agreement with the teacher 0.998.

### Fixed
- Tengu's second phase no longer throws headless. `PrisonBossLevel.progress` cleared `TargetHealthIndicator.instance` without checking it, and there is none without a scene: the first runs to bring Tengu to half health (the teacher, once it opened his cell) ended in a NullPointerException that took three of four evaluation processes down. The call is guarded like its other headless sites (`ENGINE-CHANGES.md`). New scenario `prison.tengu-phase`: a strong Warrior hits Tengu until the level leaves `FIGHT_START`, and the episode is still running (red: the exception at step 34).

### Changed
- `HUNT` now carries every calm-time choice of the teacher, not only its search for hidden doors. Resting and the three travel actions are where the policy leaves the teacher: it agrees on 88-92% of those labels against 99-100% on a macro, and on 2026-11-18 letting the teacher decide whenever no foe was in view was worth +0.225 +/- 0.035. `DescentBot.world` sets `huntStep` to `calmStep` (rest, `TRAVEL_ITEM`, `TRAVEL_EXPLORE`, rest before stairs, `TRAVEL_STAIRS`) and falls back to `hunt()` as before, so the label for those steps is `HUNT` and the macro resolves to them. The teacher's own play is unchanged (4.802 on EVAL-0..1499). The policy of `train-1119b`, which has never seen the new label, reads 4.487 -> 4.539; it needs training on it. `teachercheck` 25: calm at 40% health the label is `HUNT` resolving to `REST`, at full health to a travel action (red: `REST` and `TRAVEL_ITEM`, `HUNT` null).

### Added
- The teacher's step toward a shop item is offered as `TACTIC`. It was a plain move, a label the policy would have to learn cell by cell, while it takes `TACTIC` whenever it is offered (100% agreement on 14,965 such labels). `DescentBot.world` sets `tacticStep` to `Shopping.step`. The shop case of `teachercheck` also requires the label (red: `MOVE_NW`). The policy of `train-1119b`, not retrained, reads 4.426 -> 4.487 on EVAL-0..1499, agreement with the teacher 0.861 -> 0.881.
- A burning teacher goes to water. 38 of 40 burning deaths in 500 runs died with the fire still on them while the teacher explored, hunted for doors and rested: `escape()` leaves burning cells, but nothing put the hero out. With `Burning` on and no water underfoot, `DescentBot.world` now steps toward the nearest water within 8 cells over known passable ground (`toWater`), and offers the step as `TACTIC` so the policy takes it too. `teachercheck` 24: burning with water three cells off, the label is `TACTIC` and the hero stands in the water within 4 steps (red: `TRAVEL_ITEM`, 2 cells short). EVAL-0..499 by reach: 3 cells 4.824, 5 cells 4.866, 8 cells 4.872 against 4.708. EVAL-0..1499: teacher 4.621 -> 4.802, floor 4+ 922 -> 967, floor 6+ 546 -> 594; the policy of `train-1119b`, not retrained, 4.217 (at 91846e739) -> 4.426.
- The teacher shops, and reads its scrolls of identify. On floors 6-8 the teacher starved: 42%, 37% and 61% of deaths there were starving with 0.04-0.16 rations held, and it entered its last fight at 0.47, 0.57 and 0.38 of its health. It already bought, but only what a travel step happened to land on (92 of 151 runs reaching floor 6 answered a trade window). `policy.Shopping` now walks to a for-sale heap it wants and can afford, keeping other for-sale heaps out of its path: rations while fewer than 2 are held, then a healing potion, then armour and a weapon `betterArmor` and `betterWeapon` accept. 166 of 486 dead heroes held a scroll of identify they never read, since only unknown scrolls were read, while 24 of 41 burning deaths drank an unknown Liquid Flame as a last heal: a known `ScrollOfIdentify` is now read whenever an unknown potion is held and `target` aims it at the potion, and the last-resort drink of an unknown potion needs a foe beside the hero. `teachercheck` grew 3 cases, red before. EVAL-0..499: shop 4.552 -> 4.630, identify 4.608, both 4.698, with the gamble rule 4.708. EVAL-0..1499: teacher 4.455 -> 4.621, floor 6+ 496 -> 546. Resting was measured and left alone: thresholds of 80%, 70%, 60% and 100% of health with food all read lower (4.448, 4.410, 4.348, 4.354).

### Fixed
- Piranhas: the shore is closed too, a hero inside a hazard leaves first, and the teacher does not fight them. With pools and piranha water closed to travel, 41 of 500 teacher runs still died to a piranha: `TRAVEL_ITEM` fetched loot on the land beside the water, where a piranha bites; a hero already inside a hazard had every hazard cell opened to it and pathed across the pool; and beside one the teacher struck it and lost. Travel rules 2 (`Travel.RULES`, stamped into recordings; 1 and 0 replay as before): `TravelHazards` also marks the cells beside piranha water, and `Travel.freshStep` sends a hero standing in a hazard to the nearest cell outside it before any other target (`wayOut`). `DescentBot.attack` and the sneak attack skip a `Piranha` (`Tactics.leftAlone`). `travelcheck` 17: the shore closes, a hero on it steps away with a ration across the water, and what rules 1 and 0 close is held. `teachercheck` 20: beside a piranha the teacher does not strike and is away in 3 steps. EVAL-0..499: shore 4.330 -> 4.510, with leaving first 4.542, with no melee 4.552. EVAL-0..1499: teacher 4.255 -> 4.455, floor 4+ 840 -> 899, floor 6+ 423 -> 496.
- The teacher gets out of the way of Goo's charge. 219 evaluated Goo fights held 333 hits of 10 or more, 234 of them after three attacks in a row: `Tactics.fightGoo` stepped only to a neighbour farther from Goo, so with a wall behind it found none (45% of the decisions made while Goo was charging) and kept hitting. It now looks for a cell out of the charge's reach within the moves left, two when the charge starts and one after (`shelter`: more than 2 cells away, or with the line of fire blocked either way, as `Goo.canAttack` tests it), and takes the first step of the path there. Beside a Goo that is not charging, a teacher with no such cell walks to the most open neighbour first (at most 8 times a floor), and Goo is no longer met behind a door, where there is no room. `tacticscheck` grew 4 cases in a carved arena and its charge case now decides when the charge starts. On EVAL-0..499 the dodge alone reads 4.138 -> 4.198 mean depth, floor 6+ 96 -> 121; ignoring the line of fire costs 37 Goo kills in 1500.
- The teacher spends an upgrade to unlock the next tier, and heals earlier against a boss. At death 81 of 486 heroes carried leather armour and 36-44 each of the tier-2 weapons they were one strength short of, with their scrolls sunk into cloth; a tier-2 weapon won 51 of 71 Goo fights against 38 of 141. `DescentBot.target` now prefers armour, then a melee weapon, of a higher tier that one more level makes usable (`oneUpgradeShort`), and `improveSlot` equips it. `dying()` is half health while a boss hunts the hero: Goo's charged hit is 3-24, more than the third it waited for. `teachercheck` grew 3 cases, red before. With the Goo rules above, EVAL-0..1499: teacher 4.108 -> 4.255, floor 6+ 307 -> 423; the policy of `train-1119`, not retrained, 3.913 -> 4.072, floor 6+ 273 -> 397.
- A reset forgets a pending resurrection window. `Hero.die` sets `WndResurrect.instance` when the hero dies carrying an unblessed ankh, and nothing cleared it, so for the rest of the process `Dungeon.fail` skipped `updateLevelExplored` and `Rankings.submit` on every death. Nothing the trainer reads depends on either, but a tool that asks `Rankings` for the cause of death read a stale one: probing 500 teacher recordings in 4 processes gave 101 of 486 deaths a cause that was nowhere near the hero (69 of 111 "Swarm" deaths, every death in one process from episode 174 on). `RunState.clearRunStatics` clears it; `resetcheck` case 13, red without it. The death tables of 2026-11-18 in `out/evidence/failure-1118/` were read through the same leak; the fixes were chosen by removing a cause and re-measuring depth, which does not use the field. The unblessed ankh's revival itself is still not offered headless: the episode ends as a death.
- The teacher equips a better weapon and learns its potions before it is dying. `DescentBot.improveSlot` now returns a melee weapon of a higher tier than the one held when the hero has the strength for it and it is not known to be cursed (never in place of a Mage's staff), and an unknown potion when no foe is in view, health is full and the hero stands in water, which puts out the one that burns. Before, the starting weapon was held in nearly every evaluated episode, and unknown potions were first drunk below a third of health: Liquid Flame in 40 of 50 burning deaths. `teachercheck` grew 3 cases: the sword and the potion in water red before, the potion on dry ground red when the water condition is dropped. On EVAL-0..499 the teacher reads 3.830 -> 4.138 mean depth, floor 6+ 74 -> 96; the policy of `train-1118c`, not retrained, 3.540.
- The teacher leaves a passive Gnoll Exile alone. A `GnollExile` fights only once attacked, and the teacher provoked it in 75 of the 79 evaluated episodes that met one (35 deaths): by shooting it, by the sneak attack `Tactics.act` gives any unaware foe beside the hero, by a travel step onto its cell, and by the aim, which always took the nearest foe's seat whatever `shootable()` had chosen. `Travel.peaceful( Mob )` names it; `DescentBot.attack`, `shootable` and the sneak attack skip it, `Travel.passThrough` closes its cell like an NPC's (travel rules 1, so older recordings are unaffected), and the targeting step aims at the seat of the mob `shootable()` chose (`aimSeat`), with no ranged USE when that mob has no seat. `teachercheck` grew 3 cases and `travelcheck` 1, all red before; the aim case stays red with every other rule in place. Teacher on EVAL-0..499: 3.790 -> 3.830.
- Travel keeps out of hazards the hero has seen. `env.TravelHazards` marks every cell of a `PoolRoom`, `SentryRoom` or `ToxicGasRoom` once a cell inside it is known, and all water joined to a cell where a `Piranha` has been in view (kept by `Travel.remember()`). `Travel.item()` skips heaps there unless the hero stands on one, `frontier()` skips cells there, and `walkable()` closes them unless the hero stands in one, so it can always walk out. Piranhas killed the teacher in 88 of 500 evaluated episodes and sentries in 28, most after `TRAVEL_ITEM` walked in for the loot; the prototype of this rule took the teacher from 3.106 to 3.638 on EVAL-0..499 (`out/evidence/failure-1118/ledger.md`). `travelcheck` grew 5 cases (`diag.TravelHazardCases`): red for all three rooms' loot, the frontier and piranha water without the rule, red for an unseen room when rooms count before they are seen, red for a hero inside when the exception is dropped. `scenario.RoomForcing.special` is public for the cases.
- A recording replays its `TRAVEL_*` steps under the rules it was made with. The header gains `travel_rules` (`Replay.travelRules`, `EnvConfig.travelRules`, default `Travel.RULES` = 1); an absent key reads as 0, and `ActionMapper` sets `Travel.rules` from its config on every mask and every action, in the trainer and the viewer alike. Without it the hazard rule above diverged six corpus recordings (`alchemy-brew`, `goo-kill`, `mage-staff`, `pickup-travel`, `shot-after-armour`, `warrior-items`), and replaying their actions under the new rules left `goo-kill` stalled on depth 1 after 438 of 2027 steps (`out/evidence/fixes-1118/task2-playbackcheck.log`). No recording is re-recorded. `verifycheck` round-trips the field through the header (red: read back 1 for 15), `collectwirecheck` through `ReplayCodec`.
- The teacher no longer unequips a Mage's staff. `DescentBot.rangedSlot` returned the staff whenever a foe was in the line of fire; with no charge the game does not list ZAP, so `SlotAction.resolveAction` fell through to UNEQUIP, and the next USE re-equipped it. 83 of 84 teacher Mages on EVAL-0..499 did this and 53 ended bare-handed. The staff now counts as ranged only while `wand().curCharges > 0`. Prototype measure: teacher 3.106 -> 3.196. New `teachercheck` case (`TeacherConductCases`), red before the fix with `the teacher's step 2 took the staff out of the Mage's hand`.

### Added
- A scheduler step that bypasses `HeadlessScheduler` is refused. `diag.SchedulerStepScan` reads each class's constant pool for a `headlessStep` reference; `mobspritecheck` scans the trainer's classes and `playbackcheck` the viewer's. Red with `LevelPipeline` calling `Actor.headlessStep()` directly (`... instead of HeadlessScheduler.step() ... env.LevelPipeline`) and with `ReplayPlayer` doing the same (`... desktop.replay.ReplayPlayer`, while every corpus recording still played clean, so no other gate saw it).
- `AGENTS.md` no longer asks for `./gradlew test` after every change. No module has a unit-test source set, so every `:test` task is `NO-SOURCE` and the run checks only compilation, which every gate already does; the bare command also stops at `SDK location not found` for `:android` on a machine without an Android SDK. The rule now says the gates are the tests and that new logic needs a gate case or scenario that fails without it. Reasons recorded in `STATUS.md`.

### Changed
- `coveragecheck` has no ratchet. `coverage/pending.txt`, `Coverage.pending()`, `Coverage.stillPending()` and the `covered and still pending` check are deleted; a denominator key no scenario declares is `uncovered` and fails the gate. It prints `[OK]     coverage: 966 of 966 covered, 21 excluded`. Red with the `AlarmTrap` cover dropped from `trap.Alarm`: `uncovered: levels.traps.AlarmTrap`. Closes the mechanic coverage plan: full `scenariocheck`, full `scenarioview` and `viewcheck` green on this tree.

### Added
- Far-target seat and the talisman (`ActionMapper.FAR_TARGET`, `artifact.TalismanOfForesight`): an aimed action can now pick a free cell 3-5 tiles away in a clear line, appended after the self seat so no existing target index moves. The talisman scenario darkens that far cell, proves it unmapped, scries it and requires `mapped[cell]` to flip; because the cell sits outside the hero's `NEIGHBOURS9`, `Dungeon.observe` cannot account for it. The target mask grows by one, so saved checkpoints no longer load (accepted). Mutation: removing the scry's `mapped[cell] = true` turns it red with `the scry left cell 712 unmapped`. Coverage 964 of 966.
- Toxic gas potion scenario (`potion.ToxicGas`, `PotionScenarios`): the potion is thrown at a paralysed rat and the run requires `ToxicGas` blob volume above 0 plus the rat's HP below its pre-throw capture, against a capture taken before the throw. Completes the potion family (coverage 962 of 966, 4 pending). Red line: seeding the blob with 0 volume instead of 1000 fails `the toxic gas never poisoned the rat`.

### Fixed
- Every mob's slam and bolt land after its `act()` returns, not only a Yog fist's. `HeadlessScheduler.step()` replaces `HeadlessSprite.stepScheduler()`: the acting mob's own `attack` and `zap` completion is parked and run straight after `Actor.headlessStep()` returns; a completion asked for outside a step, or by a char that is not the acting mob, runs at once as before. The state lives in its own class because `HeadlessSprite.java` is the template for 21 generated stand-in sprites, so a static field there exists once per generated class and a completion parked by `HeadlessGhoulSprite` was never drained. A fault read from the code, which no existing recording reaches: `Monk.act` grants `Focus` after `super.act()` when `focusCooldown <= 0` and `Monk.spend` lowers that cooldown, so an inline slam granted `Focus` one act early headlessly. `mobspritecheck` gains six cases (18); red before the change: `a Rat's attack completed inside act()`, and the same for a Ghoul and a RedShaman. All 889 scenario recordings are byte-identical to the fist commit's, `paritycheck` 32 exact, `corpusplayback` 28 checks.
- A Yog fist's slam and bolt land after its `act()` returns, as in the rendered game. `HeadlessSprite` completed `attack` and `zap` inline, so headless spent the completion's draws before the rest of `BurningFist.act` and `SoiledFist.act`, which draw after `super.act()`; the rendered game finishes `act()` first, because the completion is an animation callback and the fist holds the scheduler until it runs. `HeadlessSprite.stepScheduler()` wraps `Actor.headlessStep()` and runs a fist's parked completion straight after that actor's `act()`, before any other actor; `LevelPipeline.runToHeroReady`, `ReplayPlayer.driveToHeroReady` and `mobspritecheck` step through it, so the trainer, headless playback and the viewer agree. `halls.fist.BurningFist` and `halls.fist.SoiledFist` are back, pinned to `SCN-0` and `SCN-2` by seed search (a level-1 hero needs a hit that beats the fist's armour within 20 swings), and play clean in the real viewer. The other 887 scenario recordings are byte-identical before and after (`out/evidence/mechanic-coverage/fist/replays-before.sha1`, `replays-after.sha1`), `paritycheck` 32 exact, `corpusplayback` 28 checks. Red with the bolt completed inline: `halls.fist.SoiledFist.replay ... rng baseDraws diverged at step 1: replayed 25, recorded 24 (delta +1)` in `scenarioview`; red with the slam completed inline: `halls.fist.BurningFist  FAIL  the BurningFist took no damage in 20 steps`. Coverage 966 of 966, 0 pending.
- Observation encoding no longer ends a brawler's stance. `HeroEncoder` called `RingOfForce.fightingUnarmed`, which clears an active stance when no ring of force is worn, so the trainer mutated state the viewer never touches. `observecheck` grew a 33rd check: with an active stance and no ring of force, encoding leaves it active (red against the old call: `encoding the hero ended an active brawler's stance worn without a ring of force`).
- `TALENT` and `ALCHEMY` no longer act on the hero's own cell. Both returned through the path that clicks the hero's cell, so opening the talent window on stairs took them and opening alchemy picked up a heap. They now return from the side-effect-free branch. `cancel.TALENT.on-stairs`, `cancel.TALENT.on-heap` and `cancel.ALCHEMY.on-heap` assert depth, position and heap unchanged (red without the fix: depth 3 to depth 2, and `entering TALENT disturbed the heap under the hero`). `test-replays/alchemy-brew.replay` was recorded with the old behaviour and is re-recorded for the real game; `:superintelligence:rerecord <file> --save <out>` is the new command that produced it.
- The alchemy screen offers every ingredient set the game allows. Sets were prefixes of backpack order, so carrying any potion hid three seeds alone and `Potion$SeedToPotion` could not be chosen; nothing was offered at 0 energy either. Sets are now drawn from any carried items, 0-cost recipes are offered at 0 energy, and the new options are appended so existing option indices stay stable. `brew.seeds-beside-potion` and `brew.no-energy` prove it (red with the old sets: `no offered recipe makes SeedToPotion`; red with the energy guard: `ALCHEMY is masked in WORLD`).

### Added
- Shop room coverage (`ShopRoomScenarios`, prefix `shop.`, Task S): `levels.rooms.special.ShopRoom` is forced on depth 6, the hero walks in and buys through `WndTradeItem.buy`, and the bought item is held while gold falls by `Shopkeeper.sellPrice` and the stock heap disappears, each against a capture taken just before the step. `ShopRoom.ChooseBag` now sorts its `HashMap` into a `LinkedHashMap`, so a recording and its replay stock the same bags (issue 51). Mutation: `sellPrice` returning 0 turns the buy red with `buying left gold at 10000`. Closes `issues.md` 51.
- Misc item and action-space coverage (`ItemScenarios`, prefix `item.`, 21 scenarios): `item.ArcaneResin` (wand level +1), `item.LiquidMetal` (missile durability restored), `item.BrokenSeal` (seal consumed, armour worn, seal affixed), `item.LostBackpack` (LostInventory cleared, torch restored), `item.Stylus` (glyph added), `item.Torch` (Light), four bags (item type inside the bag), six remains items (each doEffect observed), `item.CursedWand` (charge spent, world digest changed, `CursedWand.class` witnessed), `item.regrowth-plants` (Dewcatcher, Seedpod and Lotus appear), `item.WardSentry` (ward reaches sentry tier), `item.menu` and `item.indicator`. Action space: appended `ITEM_MENU` at ordinal 28, deleted `ITEM_ALT`, kept `INDICATOR`; self-target seat appended as `SELF_TARGET` (target index 13) so an aimed action can choose the hero's own cell, with `aimAction(0)` still `CANCEL`. Mutation: always masking `ITEM_MENU` fails `item.menu` with `ITEM_MENU is masked in WORLD`; breaking the self-target seat fails `item.self-target`.
- Artifact family `scenario/ArtifactScenarios` (Task 20): 13 artifact keys in 13 scenarios, each equipped by USE and its effect measured against a capture taken before the use: Toolkit brews with no pot, Cape of Thorns reflects, Chalice heals over its prick, Dried Rose summons a GhostHero, Horn of Plenty feeds, Lloyds Beacon SET then RETURN restores the cell, Armband steals, Sandals root a rat, Skeleton Key opens a door, Hourglass stasis (10 actor turns), Unstable Spellbook fires a real scroll, TimeStasis measured directly. `items.artifacts.TalismanOfForesight` was left pending here: the scry mapped only cells the trainer could aim at, which `Dungeon.observe` had already mapped. The far-target seat covers it (entry above). `AlchemyAction` treats an equipped Toolkit as a pot without moving existing option indices (paritycheck 32 exact). Mutation: `AC_RETURN` as a no-op gives `artifact.LloydsBeacon FAIL returning left the hero at 711, not 747`.
- Tier-2 talent coverage (`scenario/TalentTier2`, `TalentTier2Gear`, `TalentTier2Sense`, prefix `talent2.`, 30 scenarios) cover `talent:IRON_STOMACH LIQUID_WILLPOWER RUNIC_TRANSFERENCE LETHAL_MOMENTUM IMPROVISED_PROJECTILES ENERGIZING_MEAL INSCRIBED_POWER WAND_PRESERVATION ARCANE_VISION SHIELD_BATTERY MYSTICAL_MEAL INSCRIBED_STEALTH WIDE_SEARCH SILENT_STEPS ROGUES_FORESIGHT INVIGORATING_MEAL LIQUID_NATURE REJUVENATING_STEPS HEIGHTENED_SENSES DURABLE_PROJECTILES FOCUSED_MEAL LIQUID_AGILITY WEAPON_RECHARGING LETHAL_HASTE SWIFT_EQUIP ENLIGHTENING_MEAL RECALL_INSCRIPTION SUNRAY DIVINE_SENSE BLESS` and `actors.buffs.ScrollEmpower`. Each talent is chosen through TALENT and MENU_SELECT and its effect compared with a capture taken before the choice: meal times (measured, against the `Food.TIME_TO_EAT` captured before the choice), recharge and haste buffs, weapon and tome charge, shielding, high grass, trackers, `ScrollEmpower`'s remaining zaps, turn refunds for `LETHAL_MOMENTUM` (ten kills, each killing blow's cost compared with the attack delay captured before the choice: a proc makes that blow cost nothing, a blow that costs nothing without a kill fails, and 7 of the 10 kills refunded) and `LETHAL_HASTE`, glyph transfer with an uncommon glyph, thrown-weapon blindness, wand and staff preservation, self-zap shielding, a free weapon swap, charger gain under `Recharging`, missile durability, mind vision, a widened search ring, a far sleeper that does not wake, a grass step that springs up, the descent secret hint, and the cleric spells Sunray, Divine Sense and Bless. Helpers shared with tier 1 now live in `TalentFamily`. Gaps closed: `Action.ITEM_ALT` (ordinal 26, after `THROW`) and `SlotAction.alt` reach an item's non-default action, which is the only route to `MagesStaff.AC_IMBUE`; `ActionMapper.SELF_TARGET_ALIAS` names the last enemy target seat, which doubles as the hero's own cell when no fourth enemy fills it, so self-target wands and spells are representable; `LevelPipeline.secretHint` replicates `GameScene.create`'s arrival hint headless, which is `ROGUES_FORESIGHT`'s whole effect, and `transitioncheck` proves it is silent without the talent, on a branch floor and with every secret already found, fires with the talent and enough secrets found, and leaves the gameplay generator untouched on every one of those paths. Mutations: skipping `INSCRIBED_POWER` in `Talent.onScrollUsed` gives `[ERROR] talent2.INSCRIBED_POWER FAIL 11 steps, 44 ms the scroll left no scroll empower`; skipping the `LETHAL_MOMENTUM` refund in `Mob.die` gives `[ERROR] talent2.LETHAL_MOMENTUM  FAIL  24 steps, 53 ms  a killing blow cost a turn, or a blow that cost nothing killed nothing`; dropping `IRON_STOMACH` from `Food.eatingTime` gives `[ERROR] talent2.IRON_STOMACH  FAIL  11 steps, 39 ms  eating did not take the short meal time`; taking the hint's pushed seed from the gameplay generator gives `[ERROR] floor transitions: 2 of 16 checks failed` with `the secret hint drew from the gameplay generator: next draw 75229, the same seed without the call gives 491556`. Later, Task 19 deleted `ITEM_ALT` when `ITEM_MENU` replaced it (item entry above); `SELF_TARGET_ALIAS` remains beside the `SELF_TARGET` seat.
- Subclass scenarios (`scenario/SubclassScenarios`, prefix `subclass.`, 12 scenarios) cover `subclass:BERSERKER GLADIATOR BATTLEMAGE WARLOCK ASSASSIN FREERUNNER SNIPER WARDEN CHAMPION MONK PRIEST PALADIN` and `actors.buffs.Berserk Combo Momentum MonkEnergy Preparation SnipersMark SoulMark`. Each scenario wears `TengusMask`, picks its subclass through `WndChooseSubclass`, and then drives the subclass's own gate. A berserker at 2 HP of 4 takes a rat's hits, fills `Berserk` from them, and shields on the full-rage indicator; the gladiator builds `Combo` with six hits and finishers it through `WndCombo`; the battlemage's staff melee procs its wand; the warlock's zap marks a rat and a marked hit heals the hero; the assassin drinks `PotionOfInvisibility` after the choice so `Invisibility.attachTo` prepares the blink-strike, which must move the hero as well as hurt the rat; the freerunner's freerun doubles `Momentum` speed; the sniper's missile marks and its special shot hits; the warden's earthroot grants `Barkskin`; the champion swaps through its `Charger` indicator; a monk kill fills `MonkEnergy` before Focus spends it; and the priest and paladin cast Radiance and Smite from the tome. Gaps closed: `WndCombo` and `WndMonkAbilities` join `CHOICE_WINDOWS`, so both indicators are policy actions. Mutations: making the berserker branch of `Hero.defenseProc` unreachable turns `subclass.BERSERKER` red with `[ERROR] subclass.BERSERKER  FAIL  64 steps, 75 ms  sixty rat hits at low HP filled no berserker rage`; the same for the assassin branch of `Invisibility.attachTo` with `[ERROR] subclass.ASSASSIN  FAIL  6 steps, 49 ms  drinking invisibility as an assassin prepared nothing`; the monk branch of `Mob.destroy` with `[ERROR] subclass.MONK  FAIL  5 steps, 43 ms  killing a rat as a monk added no energy`; and skipping `Combo.hit`'s count with `[ERROR] subclass.GLADIATOR  FAIL  10 steps, 64 ms  the combo built no count in six hits`.
- Armour abilities (`AbilityScenarios`, `AbilityUseScenarios`, `AbilitySummonScenarios`, prefix `armor-ability.`, 25 scenarios): six crown scenarios choose an ability through `WndChooseAbility` and the crown's `WndOptions`, requiring the new class to be one of `heroClass.armorAbilities()` and the armour to have upgraded; nineteen use scenarios drive each ability from its class armour and measure the ability's own effect against a capture taken before the use: AscendedForm `AscendBuff`; Trinity `BodyForm` through its window; Challenge `DuelParticipant`; ElementalStrike and Shockwave rat HP; Feint draws an adjacent rat onto its `AfterImage` (`FeintConfusion`) and moves the hero; SpectralBlades, ElementalBlast and WildMagic's zaps take rat HP; DeathMark and WarpBeacon their trackers; Nature's Power its tracker; Endure the damage its tracker stores, which ends on the payback hit; HeroicLeap moves the hero and body-slams a rat; PowerOfMany's `LightAlly`, SpiritHawk's directed `HawkAlly` and ShadowClone's `ShadowAlly` each take a 100-HP rat within 8 steps; SmokeBomb blinds the adjacent rat and leaves a `NinjaLog`; Ratmogrify converts a skeleton into a hostile `TransmogRat` and Ratlomacy turns it into an ally. Covers 32 keys including the six class armours and `items.KingsCrown`. `Feint$AfterImage` joins `Coverage.extra()` and is witnessed: the image acts and dies inside the ability's own turn, so the harness can never sample it, and the confused rat is the effect asserted. `CharSprite.isJumping()` clears its tweener when the jump completes, so `ReplayPlayer.settle()` stops paying the 600-frame cap on every step after a hero jump. Mutations: dropping the AfterImage from `Feint.activate` gives `[ERROR] armor-ability.Feint  FAIL  no mob was drawn onto Feint's AfterImage`; emptying SpectralBlades' attack loop gives `[ERROR] armor-ability.SpectralBlades  FAIL  SpectralBlades left the rat at 100`; dropping `Buff.prolong(hero, EndureTracker.class, 12f)` gives `[ERROR] armor-ability.Endure  FAIL  Endure gave no EndureTracker; Endure stored no damage to pay back`.
- Alchemy spells (`SpellScenarios`, prefix `aspell.`, 11 scenarios) cover `items.spells.Alchemize BeaconOfReturning CurseInfusion MagicalInfusion PhaseShift ReclaimTrap Recycle SummonElemental TelekineticGrab UnstableSpell WildEnergy`, each with its `$Recipe`, and `actors.mobs.Elemental$AllyNewBornElemental` (23 keys). Each spell is brewed at a pot through `ALCHEMY` and its recipe's `MENU_SELECT`, then cast, and its effect is checked against a capture taken before the cast: Alchemize turns an item into energy, the beacon sets and returns, Curse Infusion curses a weapon, Magical Infusion upgrades a weapon and keeps its enchantment, Phase Shift teleports a rat, Reclaim Trap takes a trap and places it, Recycle transforms a potion, Summon Elemental's ally fights a rat, Telekinetic Grab pulls a heap into the pack, Unstable Spell fires a scroll effect and Wild Energy charges wands and artifacts. Gap closed: `WndAlchemizeItem` joins `WindowBridge.CHOICE_WINDOWS`. Merged as `869f1cd37` without a changelog entry; recorded 2026-11-18.
- Halls family (`HallsScenarios`, prefix `halls.`, 12 scenarios): `halls.Acidic`, `halls.DemonSpawner`, `halls.fist.*` for all six Yog fists, `halls.yog-minions`, `halls.descend`, `halls.amulet` (covering `items.Amulet` and `levels.LastLevel`) and `halls.ascent`. The Burning and Soiled fists joined after the scheduler fix (entries above). Two blockers were settled on the way: `Document.readPage` indexed past the end of `pagesStates` at depth 26 and threw, now guarded (engine fix approved by the user, `ENGINE-CHANGES.md`); and `levels.LastShopLevel` is excluded from coverage because `Dungeon.newLevel` has no case for it. `rngtrace --rng-trace-order <file>` writes the ordered draw log the fist divergence was diagnosed with. Merged as `d68fc820c` and `cba22205e` without a changelog entry; recorded 2026-11-18.
- Vault branch (`VaultScenarios`, `VaultRoomScenarios`, prefix `vault.`, 34 scenarios) cover 42 keys: the vault's mobs, devices and rooms, `VaultBossElemental` to its first phase, `EscapeCrystal` and `VaultBeacon`. `RunState` restores the shuffled solve-item arrays, so a vault recording replays. Merged as `e27af88c6` without a changelog entry; recorded 2026-11-18.
- Imp statue (`vault.ImpStatue`, `VaultScenarios`): leaving the vault through the escape crystal while carrying the statue scores a full 4000, measured as `Statistics.questScores[3]` rising by exactly 4000 against a capture taken before the use. The crystal asks which item to keep, so the drive answers that window and then the leave window. Mutation: disabling the statue check in `EscapeCrystal` turns the scenario red.
- Tier-4 talent scenarios (`TalentTier4Warrior Mage Rogue Huntress Duelist Cleric Rat`, prefix `talent4.`, 58 scenarios) cover every tier-4 talent key and `HEROIC_ENERGY` on a non-Warrior ability (coverage 796 -> 945 of 967). Each scenario chooses one talent point, uses the talent's armour ability at level 21 with 100 charge, and observes a delta against a capture taken before the ability: damage, a buff or tracker, a position or floor change, a stat or charge cost, or the spell list the Cleric talents unlock. Red line: with the effect branch unreachable, `talent4.BLAST_RADIUS` fails `the blast did not reach the outer cell`, `talent4.EXPANDING_WAVE` fails `the wave did not reach the distant rat`, and `talent4.FEAR_THE_REAPER` fails `the reaping crippled nothing`.
- Tier-3 talent scenarios (`TalentTier3`, `TalentTier3Mage`, `TalentTier3Rogue`, `TalentTier3Huntress`, `TalentTier3Duelist`, `TalentTier3Cleric`, prefix `talent3.`, 48 scenarios) cover `talent:HOLD_FAST STRONGMAN ENDLESS_RAGE DEATHLESS_FURY ENRAGED_CATALYST CLEAVE LETHAL_DEFENSE ENHANCED_COMBO DESPERATE_POWER ALLY_WARP EMPOWERED_STRIKE MYSTICAL_CHARGE EXCESS_CHARGE SOUL_EATER SOUL_SIPHON NECROMANCERS_MINIONS ENHANCED_RINGS LIGHT_CLOAK ENHANCED_LETHALITY ASSASSINS_REACH BOUNTY_HUNTER EVASIVE_ARMOR PROJECTILE_MOMENTUM SPEEDY_STEALTH POINT_BLANK SEER_SHOT FARSIGHT SHARED_ENCHANTMENT SHARED_UPGRADES DURABLE_TIPS BARKSKIN SHIELDING_DEW PRECISE_ASSAULT DEADLY_FOLLOWUP VARIED_CHARGE TWIN_UPGRADES COMBINED_LETHALITY UNENCUMBERED_SPIRIT MONASTIC_VIGOR COMBINED_ENERGY CLEANSE LIGHT_READING HOLY_LANCE HALLOWED_GROUND MNEMONIC_PRAYER LAY_ON_HANDS AURA_OF_PROTECTION WALL_OF_LIGHT` and `actors.buffs.EnhancedRings HoldFast RevealedArea` (coverage 629 -> 680 of 968). New `INDICATOR` action (appended after `THROW`, ordinal 26) with `WndCombo` as a choice window. `MNEMONIC_PRAYER` and `LAY_ON_HANDS` are driven on an adjacent ally/enemy; self-targeting is deferred to Task 19. Mutation: skipping HOLD_FAST's buff fails `talent3.HOLD_FAST` with `waiting gave no hold fast armour`.
- Caves and mines family (`scenario/CaveScenarios` and `scenario/CaveMineScenarios`, Task 27): 23 scenarios under `caves.` cover `actors.mobs.ArmoredBrute DM201 Pylon GnollGuard GnollSapper GnollGeomancer GnollExile FungalCore FungalSentry FungalSpinner CrystalGuardian CrystalSpire CrystalWisp DM300`, `items.quest.DarkGold Pickaxe MetalShard`, `levels.rooms.quest.BlacksmithRoom MineEntrance MineGiantRoom MineLargeRoom MineSecretRoom MineSmallRoom`, `levels.CavesLevel MiningLevel CavesBossLevel` (26 keys; coverage 616 of 968). Nine foes fight on depth 12 with a signature taken before the first step (Armored Brute enrages, DM-201 drops a metal shard, the Fungal Sentry poisons, the Fungal Spinner webs regrowth where the hero walked), while `caves.GnollGeomancer` holds still and requires a `GnollGeomancer$GnollRockFall` to mark the cells and strike the hero, then damages the geomancer below its capture. `caves.Pylon` fights DM-300 to a supercharge, which activates a pylon that zaps the paralysed rat beside it; `caves.dm300` is bot-free at depth 15. The mines are entered at depth 12 branch 1 with the Blacksmith quest forced through `Blacksmith.Quest.restoreFromBundle`, so no reflection: the hero lands on the `MineEntrance`, mines `DarkGold` out of `WALL_DECO` ore and a `MINE_BOULDER` out of the giant and small rooms, opens a secret room's chest (its type must leave `CHEST`), wears the crystal spire down with the pickaxe, kills the fungal core, and leaves through the branch entrance, answering its two-button warning and landing back on depth 12 at branch 0. `caves.blacksmith` walks `WndBlacksmith` to its smith button, `WndSmith` and the reward confirm. Closed reach gap: `MOVE` into `WALL`, `WALL_DECO`, `MINE_CRYSTAL` or `MINE_BOULDER` is legal when the hero holds a `Pickaxe` on a `MiningLevel` (`Surroundings.moveLegal`), so mining is a policy action and no action index moved. Mutations: wrapping `Heap.open`'s chest branch in a no-op turns `caves.MineSecret` red with `stepping onto the secret room's chest left it CHEST`; skipping the `GnollRockFall` spawn in `GnollGeomancer.prepRockFallAttack` turns `caves.GnollGeomancer` red with `the geomancer marked no cells with a Gnoll Rock Fall in 20 turns; 20 turns of marked cells left the hero at 1000 HP and unparalysed`. No reach gaps.
- City family `scenario/CityScenarios` (Task 28): 9 scenarios under `city.` cover `actors.mobs.Monk`, `Senior`, `Elemental$ChaosElemental`, `DwarfKing`, `DwarfKing$DKGhoul`, `$DKMonk`, `$DKWarlock`, `$DKGolem`, `actors.mobs.npcs.ImpShopkeeper`, `items.quest.DwarfToken`, `levels.CityLevel`, `CityBossLevel` and `levels.rooms.quest.AmbitiousImpRoom` (13 keys; coverage 629 of 968). Fight scenarios run on depth 17: the Monk must hold `Monk.Focus` before the first attack, the attack is parried with its HP unchanged and the buff detached, and a later hit takes HP; the Chaos Elemental's cursed zap must change the hero's HP, position, buff count or gold against a capture taken at the first step. Depth 20: `city.dwarf-king` is bot-free and drops the King's HP; `city.king-minions` attaches one `Summoning` buff per minion type to the King that `CityBossLevel.seal()` spawns and the hero fights one of each (mob HP below the capture plus hero HP loss or a negative buff). `city.imp-quest` sets the old quest from a bundle with every node `Imp.Quest.restoreFromBundle` reads, kills a Monk for its `DwarfToken`, hands five to the Imp, answers `WndImpOld` and requires the tokens gone, the quest completed, the reward held and `questScores[3] == 4000`. `city.ImpShopkeeper` moves into the Imp for its sell/talk window and then buys its stock through `WndTradeItem`, requiring gold down, the potion held and the heap gone. `city.AmbitiousImpRoom` enters the forced room and answers the branch exit, landing on `VaultLevel` branch 1; `city.descend` takes the stairs from 17 to 18. `items.quest.ImpStatue` stays pending: the class has no action and every property it exposes is a constant, so its vault-score role belongs to the vault task. No reach gaps. Mutations: dropping `Buff.affect( this, Focus.class )` from `Monk.act` gives `[ERROR] city.Monk  FAIL  6 steps, 82 ms  the Monk never focused in 6 turns`; making `Shopkeeper.sellPrice` return 0 gives `[ERROR] city.ImpShopkeeper  FAIL  10 steps, 72 ms  buying from the Imp left gold at 2000 of 2000`.
- Trinket family `scenario/TrinketScenarios` (Task 21): 19 scenarios under `trinket.` cover the 17 carried trinkets at level 3 (each dropped as a heap beside the hero, its static modifier getter captured before the pickup MOVE and required to move in the declared direction), `items.trinkets.ChaoticCenser` (gas appears within the tracker window), `items.trinkets.ShardOfOblivion` (unidentified gear yields a bonus), `items.trinkets.MimicTooth` (stealthy mimic revealed), `items.trinkets.TrinketCatalyst` and `TrinketCatalyst$Recipe` (brew a catalyst, answer `WndTrinket`, a trinket lands in the pack) and `items.trinkets.Trinket$UpgradeTrinket` (trinket level +1) (20 keys; coverage 649 of 968). `WndTrinket` joins `CHOICE_WINDOWS` and `OFF_SCENE_WINDOWS`. Closed reach gap: `MOVE` picks up the heap; `anyGas` requires a new or larger gas blob against a capture taken before the wait. Mutations: `RatSkull.exoticChanceMultiplier` ignoring its level turns `trinket.RatSkull` red; removing the gas blob turns `trinket.ChaoticCenser` red. The censer scenario is fixture-driven (`TargetHealthIndicator` is set in setup) and cannot regress in the policy. `AlchemyAction.craft` now returns false on a null brew.
- Prison family `scenario/PrisonScenarios` (Task 26): 11 scenarios under `prison.` cover `actors.mobs.Bandit`, `Skeleton`, `SpectralNecromancer`, `Necromancer$NecroSkeleton`, `Wraith`, `TormentedSpirit`, `RotHeart`, `RotLasher`, `Elemental$NewbornFireElemental`, `Tengu`, `items.quest.CeremonialCandle`, `CorpseDust`, `CorpseDust$DustWraith`, `Embers`, `levels.rooms.quest.MassGraveRoom`, `RitualSiteRoom`, `RotGardenRoom`, `levels.PrisonLevel` and `PrisonBossLevel` (19 keys; coverage 590 of 968). Foes fight on depth 7 (Bandit: steals and blinds; Spectral Necromancer: raises a Wraith; NecroSkeleton: raised by a Necromancer, then fought; TormentedSpirit: hit, then freed by Remove Curse, which drops its reward). The three Wandmaker quests run on depth 9, where the quest always spawns, with the room type pinned by seed: corpse dust picked up from the mass grave raises a dust wraith that hurts the hero and is zapped; four candles thrown round the ritual site summon a newborn fire elemental that is killed for its embers; a rot lasher is fought and the rot heart killed, which drops a rotberry seed and takes its lashers with it. `prison.descend` takes the stairs from 7 to 8. `prison.tengu` is bot-free: it unlocks Tengu's cell and walks in to wake him; Tengu must take damage and the hero must lose HP or gain a negative buff (with Tengu's attacks and dart traps disabled it is red with `Tengu never hurt or debuffed the hero in 40 steps`). No depth-6 landing (issue 51). Mutation: `Bandit.steal` without its Blindness turns `prison.Bandit` red with `the Bandit never stole from the hero and blinded him`. No reach gaps.
- Brew and elixir coverage (`BrewScenarios`, prefixes `brew.` and `elixir.`, 14 scenarios). Each brew or elixir is brewed at a pot through `ALCHEMY` and its recipe's `MENU_SELECT`, then thrown or drunk. Its effect is checked against a capture taken just before use: geyser water spreads and pushes the rat (Aqua), Blizzard chills (Blizzard), Ooze (Caustic), Inferno burns (Infernal), Electricity shocks (Shocking), a drinkable potion effect (Unstable), AquaHealing heals in water, arcane armour cuts a 10-damage `DM100.LightningBolt` on a detached dummy carrying the hero's arcane armour level, sampled under a pushed generator, from 10.0 to 7.56 HP, a FireImbue strike burns, a feather-fall chasm landing takes no damage, honeyed healing heals and feeds, a FrostImbue strike chills, Might gives STR +1 and an HTBoost, and ToxicImbue gas hurts an adjacent rat. FrostImbue and the feather buff are walked until they wear off. Covers 34 keys: the 6 brews and 8 elixirs with each `$Recipe`, `actors.blobs.Blizzard`, `actors.blobs.Inferno`, `actors.buffs.ArcaneArmor`, `FireImbue`, `FrostImbue` and `ToxicImbue`; coverage 571 of 968. No reach gaps. Mutation: dropping `hero.STR++` from `ElixirOfMight.apply` turns `elixir.ElixirOfMight` red with `the might added no strength point and no max HP`. Dropping the arcane-armour reduction in `Char.damage` turns `elixir.ElixirOfArcaneArmor` red with `a 10-damage lightning bolt took 10.0 HP on average under the hero's arcane armour against 10.0 before the drink`.
- Remaining buffs (`BuffScenarios`, prefix `buff.`, 12 scenarios): `actors.buffs.Degrade Fury GravityChaosTracker HeroDisguise Hex Invulnerability LifeLink Speed SuperNovaTracker SwarmIntelTracker Vulnerable Doom`. Each buff is applied in setup, and its quantity is checked against a capture taken just before it is applied: effective weapon level; a hit above the weapon's exact pre-buff maximum (Fury, Vulnerable, Doom); character positions; shown class; paired 400-sample hit rate under a pushed generator; HP under poison; step time; the nova blast after its countdown; swarm alert range plus a woken unseen sleeper (with the SWARM_INTELLIGENCE bit set in setup). Every FlavourBuff is seen to wear off. Coverage 537 of 968. Mutation: Vulnerable made a no-op in `Char.attack` gives `[ERROR] buff.Vulnerable  FAIL  22 steps, 52 ms  Vulnerable never lifted a hit above the 77 the weapon could deal before it; the best hit took 60`. No-ops of Fury, Hex, Doom, Speed, Invulnerability, LifeLink and Degrade each turned their scenario red too.
- Secret room scenarios (`SecretRoomScenarios`, prefix `secret.`, 13): every secret room is generated for real and its hidden door revealed with SEARCH before the room's feature is used. Twelve are forced at depth 3 through `.prepare( RoomForcing.secret( type ))`, Task 17's hook, run in `ScenarioSetup.jump` and therefore in the viewer: three copies of the room go ahead of the run's own `SecretRoom.runSecrets` queue and each region's secret count is raised to 4. `RatKingRoom` is played on depth 5, where `SewerBossLevel` always builds it. Features: Artillery, Hoard, Honeypot, Larder, Library and Runestone take the room's item; ChestChasm levitates to a key and opens a locked chest; Garden steps on the Starflower inside the room for Bless; Laboratory collects energy and brews at the pot; Maze opens the chest at the end; Summoning springs a trap and summons; Well drinks; Rat King is woken and declined through the crown MENU. Covers `levels.rooms.secret.RatKingRoom SecretArtilleryRoom SecretChestChasmRoom SecretGardenRoom SecretHoardRoom SecretHoneypotRoom SecretLaboratoryRoom SecretLarderRoom SecretLibraryRoom SecretMazeRoom SecretRunestoneRoom SecretSummoningRoom SecretWellRoom` and `actors.mobs.npcs.RatKing`; coverage 525 of 968. The room-leak self-test now runs twice from one method: `room.ArmoryRoom` then `melee` for `SpecialRoom.runSpecials`, and `secret.SecretWellRoom` then `melee` for `SecretRoom.runSecrets`; each requires no duplicate entries in its queue. `Dungeon.init` skipping `SecretRoom.initForRun()` once a queue exists turns it red with `self-test: after secret.SecretWellRoom and melee, SecretRoom.runSecrets still holds the forced queue [...]`. Mutation: removing the queue assignment from `RoomForcing.secret` gives `[ERROR] secret.SecretWellRoom  NOFIXTURE  0 steps, 54 ms  no seed gave a fixture: SCN-A=the floor has no SecretWellRoom ...` (5 of 13 failed, plus the self-test).
- Special-room scenarios (`RoomScenarios`, `RoomHazards`, prefix `room.`, 23 scenarios) cover `levels.rooms.special.ArmoryRoom`, `CryptRoom`, `CrystalChoiceRoom`, `CrystalPathRoom`, `CrystalVaultRoom`, `DemonSpawnerRoom`, `GardenRoom`, `LaboratoryRoom`, `LibraryRoom`, `MagicWellRoom`, `MagicalFireRoom`, `PitRoom`, `PoolRoom`, `RunestoneRoom`, `SacrificeRoom`, `SentryRoom`, `SentryRoom$Sentry`, `StatueRoom`, `StorageRoom`, `ToxicGasRoom`, `TrapsRoom`, `TreasuryRoom`, `WeakFloorRoom`, plus `actors.mobs.ArmoredStatue`, `actors.buffs.Shadows` and `actors.blobs.Alchemy`, `Foliage`, `SacrificialFire` (covered 511 of 968). `ShopRoom` stays pending (issue 51). New framework: `Scenario.prepare( Runnable )` and `Scenario.branch( int )`. `ScenarioSetup.jump()` runs `prepare` before the depth transition, for the trainer and `ReplayPlayer` alike, and transitions to `branch`; `landed()` checks the branch. `World.room( Class )` returns the room or throws NoFixture. `RoomForcing.special` puts three copies of the room ahead of the run's own `SpecialRoom.runSpecials` queue; three copies alone would empty `floorSpecials` for crystal-key and potion rooms and crash `createRoom`. `RoomForcing.secret` does the same for `SecretRoom.runSecrets` and raises each region's secret count to 4. Forced scenarios are pinned to a seed whose floor lacks the room unforced (`SCN-1`; `SCN-0` for Library and Pool). Each scenario interacts with its room's feature and checks the result against a capture taken just before: unlock and loot, open the tomb, open crystal doors and chests, brew at the lab pot, drink the well, frost the magical fire, sacrifice four rats for the altar's reward, take a sentry zap, cross the pool and the gas, trigger a trap, fall through the weak floor, break the demon spawner, melt into the garden's shadows. A new scenariocheck self-test runs `room.ArmoryRoom` then `melee` and requires `SpecialRoom.runSpecials` to hold no duplicates. It went red with `Dungeon.init` skipping `initForRun()` once a queue exists: `self-test: after room.ArmoryRoom and melee, SpecialRoom.runSpecials still holds the forced queue [...]`. No gaps closed. Mutation: `RoomForcing.special` as a no-op turns all 21 forced scenarios `NOFIXTURE` (`room.ArmoryRoom  NOFIXTURE  0 steps  no seed gave a fixture: SCN-1=no ArmoryRoom on depth 2`). `:desktop:viewcheck` ran once and the committed corpus played clean. `actors.blobs.Alchemy` is observed through `Notes.Landmark.ALCHEMY`, absent before the hero sees the laboratory and present after; with the blob removed `room.LaboratoryRoom` fails with `seeing the laboratory's alchemy did not note the pot in the journal`. `room.TrapsRoom` requires the trap active before the step and disarmed, a depth change, or a new negative buff after; with `Trap.trigger` disabled it fails with `stepping onto the flock trap set nothing off`.
- Cleric spells under scenario coverage (`ClericScenarios`, prefix `spell.`): all 27 `actors.hero.spells`
  keys plus `items.artifacts.HolyTome` and `heroclass:CLERIC`, each cast from the holy tome through
  `WndClericSpells` with the tome's charge falling and the spell's effect measured against a capture taken
  just before the cast (covered 483 of 968). `HeroKit` gains `ability( ArmorAbility )` and
  `talent( Talent, points )`. Gaps closed: `WndClericSpells` joins `CHOICE_WINDOWS` and `ICON_WINDOWS` (its
  spell icons become options) and `Trinity` joins `CHOICE_WINDOWS` (`WndItemtypeSelect`, `WndItemConfirm`).
  Headless window presses now carry temporary `QuickSlotButton`s, so a spell button's
  `QuickSlotButton.useTargeting` no longer throws. The viewer finishes a hero animation whose callback is
  pending (same change as the Duelist abilities), so Smite and Judgement no longer diverge with "engine time
  is 0.0, recording says 1.0". Mutation: Guiding Light's damage skipped gives
  `[ERROR] spell.GuidingLight  FAIL  13 steps, 42 ms  the guiding light left the rat unhurt or unlit`.
  Holy Weapon, Aura of Protection and Shield of Light are measured, not just present: `SpellProbes` samples
  the weapon's extra hit on a detached dummy, the damage a detached ally beside the hero takes, and the hero's
  defenseProc against the chosen rat, each under a pushed generator before and after the cast. Mutations of
  each consumer give `spell.HolyWeapon`, `spell.AuraOfProtection` and `spell.ShieldOfLight` FAIL. `Trinity`
  in `CHOICE_WINDOWS` also makes `WndUseTrinity` a choice window.
- Tier-1 talent scenarios (`TalentFamily`, `TalentTier1`, prefix `talent1.`, 24 scenarios) cover `talent:HEARTY_MEAL VETERANS_INTUITION PROVOKED_ANGER IRON_WILL EMPOWERING_MEAL SCHOLARS_INTUITION LINGERING_MAGIC BACKUP_BARRIER CACHED_RATIONS THIEFS_INTUITION SUCKER_PUNCH PROTECTIVE_SHADOWS NATURES_BOUNTY SURVIVALISTS_INTUITION FOLLOWUP_STRIKE NATURES_AID STRENGTHENING_MEAL ADVENTURERS_INTUITION PATIENT_STRIKE AGGRESSIVE_BARRIER SATIATED_SPELLS HOLY_INTUITION SEARING_LIGHT SHIELD_OF_LIGHT` and `actors.buffs.WandEmpower`, `actors.buffs.PhysicalEmpower` (coverage 454 of 968). `TalentFamily.of(Probe)` resolves the talent's owner inside setup (class, subclasses, armour abilities and Ratmogrify), sets the level from `Talent.tierLevelThresholds` plus the subclass and ability for tiers 3 and 4, chooses the talent through TALENT and MENU_SELECT, and requires one point and an effect compared with a capture taken before the choice. Empower buffs are measured by sampled damage under a pushed generator. Item-ID talents prime the item's ID progress so that one use identifies with the talent and cannot without it. Gaps closed: `WndClericSpells` spell buttons are MENU options, and headless window presses get stand-in quickslot buttons so targeted tome spells no longer throw in `QuickSlotButton.useTargeting`. Mutation: skipping the HEARTY_MEAL heal in `Talent.onFoodEaten` fails `talent1.HEARTY_MEAL` with `eating below a third of HP healed less than 4`.
- **Weapon enchantments and curses under scenario coverage (Task 13).** `scenario.EnchantScenarios` and `scenario.WeaponCurseScenarios` add 27 scenarios and cover 27 keys: `items.weapon.enchantments.Blazing Blocking Blooming Chilling Corrupting Crystal Elastic Eldritch Grim Kinetic Lucky Projecting Shocking Unstable Vampiric Venomous Vorpal` and `items.weapon.curses.Annoying Dazzling Displacing Explosive Friendly Polarized Pressurized Sacrificial Wayward Wondrous`. The warrior's worn sword carries the enchantment at level 30 (curses: level 0, cursed). The hero attacks passive 1000-HP rats for up to 20 steps, and each scenario checks its proc against a capture taken before the first attack. The rat gets Burning, Chill, Poison or Bleeding, or Charm from Friendly. Blocking raises the hero's shield. Blooming grows high grass and Pressurized makes water, both on drained ground. A killed rat rises as a corrupted ally or drops Lucky loot. Crystal repairs from 50 durability. Elastic knocks the rat out of reach and Displacing moves it. Eldritch terrifies a watching rat. Grim kills the rat on a step that began with more HP than an ordinary hit can remove. Kinetic stores the overkill and the next hit exceeds that maximum. Shocking arcs into a rat the hero cannot reach. Unstable leaves a debuff. Vampiric heals with regeneration detached. Annoying alerts a passive rat. Dazzling blinds the hero and Sacrificial makes it bleed. Explosive blows up beside the hero from 30 durability. Polarized lands a hit above the unpolarized maximum. Wayward lowers `attackSkill`. Wondrous changes a side-effect digest. `wcurse.Annoying` is pinned to `SCN-0` and `wcurse.Polarized` to `SCN-1`. Gap closed: the policy could not attack an enemy two cells away with reach (`Projecting`, reach weapons) (`GAP(?) step 0: INTERACT is masked in WORLD`). `INTERACT` now attacks the nearest visible, non-invisible enemy the weapon reaches when no neighbour is attackable, as tapping it does, and the INTERACT mask offers it. Reach is not evaluated while `Weapon.reachFactor` would detach a RunicSlash or DirectedPower tracker or clear an orphaned brawler's stance, so building the mask changes no game state; the ScenarioCheck self-test `selftest.mask` pins this. The checked-in corpus plays unchanged. Coverage 428 of 968. Mutations: with `Venomous.proc`'s poison skipped, `[ERROR] enchant.Venomous  FAIL  26 steps, 40 ms  the venomous weapon never poisoned the rat`; with `Grim.proc` skipped, `[ERROR] enchant.Grim  FAIL  26 steps, 45 ms  the grim weapon never slew the rat on a hit that could not kill it`.
- Melee family: `MeleeScenarios` (`weapon.*`, 29) equips every melee weapon as the Warrior and hits a 100-HP rat; `WeaponAbilityScenarios` (`wability.*`, 31) uses every Duelist weapon ability with full charge and requires the charge to fall and the ability's effect against a capture taken just before it: heavy blows daze, Mace's Daze measured as a higher sampled hit rate and expiring, lunges move the hero and hit, spikes push back, harvests bleed, sneaks teleport and hide, guards and stances raise evasion, sword dance quickens attacks, charged shot knocks back, three flail spins land a hit through 10000 evasion for at least the spun minimum damage, Lethal Haste on a killing cleave gives GreaterHaste whose step costs no time. Covers the 29 melee weapons, `heroclass:DUELIST`, `actors.buffs.Daze`, `actors.buffs.GreaterHaste`; covered 401 of 968. Mutation: Daze removed from `Mace.heavyBlowAbility` gives `[ERROR] wability.Mace  FAIL  10 steps, 36 ms  the heavy blow did not daze the rat into being hit more often`.
- Viewer: an ability that starts the hero's attack animation with a callback while the hero still reads as ready (every aimed Duelist strike, Whip's lash) now has that callback run at once, as the trainer's sprites do. 20 of 60 `wability.*`/`weapon.*` recordings diverged with `engine time is 0.0, recording says 1.0` before; all 60 play clean. Adds the getter `CharSprite.callbackPending()`.
- Ring scenarios (`RingScenarios`, prefix `ring.`, 11 scenarios) cover `items.rings.RingOfArcana`, `RingOfElements`, `RingOfEnergy`, `RingOfEvasion`, `RingOfForce`, `RingOfFuror`, `RingOfHaste`, `RingOfMight`, `RingOfSharpshooting`, `RingOfTenacity` and `RingOfWealth`. Each USE-equips the identified +3 ring and requires the class's static getter, captured just before, to move in the ring's direction (`RingOfElements.resist` against `Burning`; `RingOfTenacity.damageMultiplier` with the hero at half HP); `ring.Force` also requires the unarmed mean damage, sampled 400 times under a pushed generator, to rise by more than 1. No gaps closed. Mutation: `RingOfHaste.speedMultiplier` returning 1 fails `ring.Haste` with `equipping the +3 RingOfHaste left its getter unraised`.
- **Armour, glyph and armour-curse scenarios** (`ArmourScenarios`, `GlyphFights`; prefixes `armor.`, `glyph.`, `acurse.`): 24 keys - `MailArmor`, `ScaleArmor`, `PlateArmor`, the 13 glyphs and the 8 armour curses. Each equips its armour with USE as a Rogue and compares against a capture taken before: sampled damage reduction under a pushed generator (tiers, AntiMagic against a DM-100's bolts, Stone with evasion 0), stealth, step cost into water, open ground or a door (Flow 1.0 -> 0.059, Swiftness 1.0 -> 0.417, Bulk 1.0 -> 3.0), and for proc glyphs the buff, knockback, charge jump, Ooze, gas, copy or teleport appearing while a 1000-HP rat attacks for up to 20 turns. Corrosion, Displacement, Multiplicity and Overgrowth are pinned to SCN-1/SCN-0, found by search. `PotionScenarios.mean(IntSupplier)` generalises `meanDr`. No reach gaps. Mutation: `Thorns.proc` without the Bleeding fails `glyph.Thorns` with `thorns never made the rat bleed`; every other glyph and curse disabled at once turns all 20 of their scenarios red. Covered 358 of 968. Fix round 1: SCN-0's Overgrowth rolls Fadeleaf, so `acurse.Overgrowth` now requires the waiting hero to be teleported and nothing else; `acurse.Multiplicity` requires a `MirrorImage` or `Rat` absent before the fight standing beside the hero. With either curse proc disabled: `multiplicity never made a copy beside the hero`, `overgrowth never set off a fadeleaf that teleported the waiting hero`.
- **Food and floor pickups under scenario coverage (Task 10).** `scenario.FoodScenarios` adds 18 scenarios and covers 20 keys: `items.food.Berry Blandfruit Blandfruit$CookFruit ChargrilledMeat FrozenCarpaccio PhantomMeat SmallRation StewedMeat StewedMeat$oneMeat StewedMeat$twoMeat StewedMeat$threeMeat SupplyRation`, `actors.buffs.WellFed`, `items.Gold Dewdrop Waterskin EnergyCrystal`, `items.journal.AlchemyPage GuidePage Guidebook`. `food.*` eats each food hungry and checks that hunger fell against a capture taken just before the USE, plus the food's extra effect: Berry's seed on the second berry, PhantomMeat's invisibility, bark and quarter heal, SupplyRation's 5 HP, MeatPie's WellFed healing with regeneration detached, the sunfruit's Healing, and one of FrozenCarpaccio's four outcomes (pinned to `SCN-1`). The cooked foods are made through the policy's actions: brewed at a pot (`Blandfruit$CookFruit`, `StewedMeat$oneMeat|twoMeat|threeMeat`, `itemsCrafted` +1 and the exact product count), or MysteryMeat THROWn into Fire or Freezing and picked up from the floor. `pickup.*` MOVEs onto a dropped Gold, EnergyCrystal, Dewdrop (with and without a Waterskin, then drinks it) and the three journal pages, and checks gold, energy, HP, waterskin volume and `Document.isPageFound`. Gap closed: `AlchemyAction.ingredientSets` offered a stack only as a single ingredient, so `StewedMeat$twoMeat` and `threeMeat` (and `SeedToPotion` from three identical seeds) were unreachable (`no offered recipe makes twoMeat from [StewedMeat$oneMeat]`). It now appends 2 and 3 references to each stack that has that many units, as `AlchemyScene` places one unit per slot, skipping `LiquidMetal` and `MissileWeapon`, which the scene places whole. Earlier choices keep their indices. Coverage 334 of 968. Mutation: with `SupplyRation.satisfy`'s `+5 HP` removed, `[ERROR] food.SupplyRation  FAIL  11 steps, 37 ms  the supply ration healed the hero less than 5 HP`.
- **Missile and dart coverage (`MissileScenarios`, prefixes `missile.`, `dart.`, 24 scenarios).**
  - **Keys covered (27):** 13 missiles (Bolas, FishingSpear, ForceCube, HeavyBoomerang, Javelin, Kunai,
    Shuriken, ThrowingClub, ThrowingHammer, ThrowingSpear, ThrowingSpike, Tomahawk, Trident), 11 tipped
    darts (Adrenaline, Blinding, Chilling, Cleansing, Displacing, Healing, Holy, Incendiary, Poison, Rot,
    Shocking), and the buffs PinCushion, Adrenaline and Bless. Coverage goes from 287 to 314 of 968.
  - **Fixture:** each missile is thrown at a paralysed 100-HP rat at range 3. The healing, holy and
    adrenaline darts are thrown at an adjacent MirrorImage ally.
  - **Observables:** the effect is compared with a `RangedScenarios.Capture` (HP, position and buff set)
    taken just before the throw:
    - Bolas: Cripple. Tomahawk: Bleeding. Every sticky missile: PinCushion.
    - HeavyBoomerang: back in the pack within 4 WAITs. ForceCube: both rats hurt.
    - Cleansing: the rat's Haste is gone. Displacing: the rat moves more than 2 cells.
    - Shocking: HP loss above the dart's own maximum.
    - Healing: the ally gains HP. Holy: Bless, then it expires. Adrenaline: `speed()` rises, then the
      buff expires.
  - **`RangedScenarios.thrown`** now takes the hit predicate. A miss that only leaves a heap fails.
    `thrown.ParalyticDart` now requires Paralysis.
  - **Mutation:** with the Cripple removed from `Bolas.proc`:
    `[ERROR] missile.Bolas  FAIL  13 steps, 36 ms  the Bolas missed the rat or had no effect`.
  - **Bless and PinCushion measured against captures (fix round 1):**
    - Bless: a probe rat's hit count on the blessed image, sampled 400 times under a pushed
      generator, must fall.
    - PinCushion: it must hold exactly the thrown missile, with quantity 1.
    - Red lines:
      `[ERROR] dart.HolyDart  FAIL  38 steps, 60 ms  the holy dart never blessed the image`
      (Bless `defRoll` term removed);
      `[ERROR] missile.Javelin  FAIL  13 steps, 37 ms  the Javelin missed the rat or had no effect`
      (`PinCushion.stick` stores nothing).
- Scenario family `BombScenarios` (prefix `bomb.`, 13 scenarios) covers every bomb and the honeypot: `items.bombs.Bomb`, `ArcaneBomb`, `Firebomb`, `FlashBangBomb`, `FrostBomb`, `HolyBomb`, `Noisemaker`, `RegrowthBomb`, `ShrapnelBomb`, `SmokeBomb`, `WoollyBomb`, `Bomb$EnhanceBomb` (brewed ArcaneBomb from Bomb + GooBlob), `items.Honeypot`, `actors.mobs.Bee` (the honeypot's bee stings a paralysed rat) and `actors.blobs.Regrowth` (volume, new grass and Roots on the rat). Bombs are lit with USE and aim (`AC_LIGHTTHROW`); the env's THROW leaves the fuse unlit. FlashBang is checked for Paralysis (the engine's effect, not Blindness), the Noisemaker for waking a far sleeping rat (beckon sets WANDERING), and HolyBomb against a Skeleton armoured with Barkskin 1000 so only the armour-piercing holy damage can hurt it. Coverage 287 of 968. Mutations: FlashBang Paralysis skipped gives `[ERROR] bomb.FlashBangBomb  FAIL  12 steps, 31 ms  the flash-bang never stunned the rat`; HolyDamage, Noisemaker beckon, Arcane damage and the Regrowth seed skipped turn `bomb.HolyBomb`, `bomb.Noisemaker`, `bomb.ArcaneBomb` and `bomb.RegrowthBomb` red. The Bee cover also requires the hero to wound the bee after its sting; with bees taking no damage: [ERROR] bomb.Honeypot  FAIL  30 steps, 61 ms  the hero never hurt the bee from 12 HP in 20 steps.
- Scenario family `StoneScenarios` (`stone.*`, 13 scenarios) covers every runestone (Aggression, Augmentation, Blast, Blink,
  Clairvoyance, DeepSleep, DetectMagic, Enchantment, Fear, Flock, Intuition, Shock), `Scroll$ScrollToStone`, `MagicalSleep` and
  `Sheep`: coverage 272 of 968. Each effect is compared with a capture taken just before the stone is used: Aggression turns a
  Gnoll on the marked rat and then wears off, Shock charges an empty wand by 1 + hits, Blink moves the hero beside the rat, Flock's
  sheep appear and vanish, and Intuition identifies the guessed potion.
  Gaps closed: `WindowBridge.CHOICE_WINDOWS` gains `WndAugment` and `WndGuess`. `buttons()` collects visible, active `IconButton`s,
  but only in the windows in the new `ICON_WINDOWS` (`WndGuess`), so `WndChooseSubclass` and `WndChooseAbility` keep their option lists.
  Mutation: with the teleport in `StoneOfBlink.activate` skipped, the run gives
  `[ERROR] stone.Blink  FAIL  9 steps, 26 ms  the blink did not land the hero beside the rat`.
  With `ICON_WINDOWS` emptied: `[ERROR] stone.Intuition  FAIL  3 steps, 22 ms  expected WndGuess, saw WORLD none`.
- **Every potion and scroll is covered, exotics included.** New `scenario.PotionScenarios` (prefix `potion.`, 15 scenarios) and `scenario.ScrollScenarios` (prefix `scroll.`, 12) give a `sturdy()` warrior the item. Each scenario captures the effect's baseline and requires it false. It then USEs the item, THROWs it at the nearest foe, or USEs it and aims (Dragon's Breath, Siren's Song), and WAITs until the effect holds. Keys: `PotionOfFrost`, `PotionOfPurity`, the 12 exotic potions, `ScrollOfRetribution`, the 11 exotic scrolls, `PrismaticImage`, `BlobImmunity`, `MagicalSight`, `Stamina`, `Barrier`, `Barkskin`, `MagicImmune`, `Dread`, `Foresight`, `ArtifactRecharge`, `PrismaticGuard`, `SmokeScreen`, `StormCloud`. `PotionOfParalyticGas` moves from `drink.unknown-ParalyticGas`, which only checked that the gas existed, to `potion.ParalyticGas`: the gas must paralyse a rat. Effects, each measured against a capture taken just before the trigger:
  - Frost: a rooted rat is chilled into Frost.
  - Purity: the hero loses HP in toxic gas before drinking and none under `BlobImmunity`. A second Purity, thrown, clears the gas beside him. The immunity wears off.
  - Cleansing: removes Poison, Weakness and Cripple.
  - Corrosive Gas: corrodes a rat's HP.
  - Divine Inspiration: tier 1 offered in its `WndOptions`, adding tier-1 talent points.
  - Dragon's Breath: sets a rat burning, which costs it HP.
  - Earthen Armor: the hero's mean `drRoll()` over 400 samples rises by more than 0.5 from just before the drink. The samples are drawn from a pushed `Random` generator, so the game's RNG is untouched. Barkskin wears off within 120 steps of pacing.
  - Magical Sight: widens `heroFOV`, then wears off.
  - Mastery: a picked `Greatsword` needs less strength.
  - Shielding: raises a `Barrier` above the shield captured before, and it decays.
  - Shrouding Fog: puts `SmokeScreen` over a passive rat. The rat must see the hero just before the throw and lose sight of him after it.
  - Snap Freeze: freezes and roots a rat.
  - Stamina: a step costs under the 1.0 turns it cost just before drinking, and the buff wears off within 200 steps.
  - Storm Clouds: `StormCloud` hurts a paralysed fire elemental.
  - Retribution: hurts a rat.
  - Anti-Magic: `MagicImmune` strips Weakness and wears off.
  - Challenge: raises `ChallengeArena` and wakes a sleeping rat out of sight.
  - Divination: four unknown item types identified. `WndDivination` has no answer, so the env's `dismissUnanswerable` closes it and no CANCEL is needed.
  - Dread: a rat under `Dread` moves away.
  - Foresight: maps cells and wears off after 400 turns of pacing.
  - Metamorphosis: replaces the first tier-1 talent through `WndMetamorphChoose`, `WndInfoTalent`, `WndMetamorphReplace` and `WndInfoTalent`, and `metamorphedTalents` grows.
  - Mystical Energy: `ArtifactRecharge` charges worn Sandals of Nature, which gain no charge while the hero waits.
  - Passage: returns the hero from depth 3 to depth 1.
  - Prismatic Image: a `PrismaticGuard` becomes a `PrismaticImage` that hurts a hunting rat, then returns to the hero as a guard.
  - Psionic Blast: hurts the rat and the hero, and weakens and blinds him.
  - Siren's Song: enthrals a rat into an ally.

  Pacing between two cells stands in for waiting through long expiries, so the stall guard does not end the episode. Gaps closed:
  - `WindowBridge.CHOICE_WINDOWS` now holds `WndMetamorphChoose`, `WndMetamorphReplace` and `WndInfoTalent`.
  - `WindowBridge.buttons()` collects visible, active `TalentButton`s from the whole window tree. `Group.living` is not recursive, and both metamorphosis windows nest their buttons in panes.
  - A `TalentButton` press runs through the new `HeadlessGame.pressOffScene`. `TalentButton.onClick` adds its window with `ShatteredPixelDungeon.scene().addToFront`, which is null when headless. `pressOffScene` swaps in a stand-in scene for the press and parks whatever window it caught with `GameScene.show`.
  - `LevelPipeline.handleTransition` now handles `InterlevelScene.Mode.RETURN` (Passage, Lloyd's Beacon, Beacon of Returning, Warp Beacon, Warden Fadeleaf, the cursed wand's interfloor effect) as `InterlevelScene.returnTo` does. Before this, headless runs dropped the return silently while the viewer performed it.

  Red with Barkskin's DR term removed from `Char.drRoll`: `[ERROR] potion.EarthenArmor  FAIL  107 steps, 103 ms  the earthen armour raised the hero's mean damage reduction by less than 0.5`. Red with the SmokeScreen block disabled in `Level.updateFieldOfView`: `[ERROR] potion.ShroudingFog  FAIL  12 steps, 43 ms  the fog never hid the hero from the rat`. Red with `PotionOfPurity.apply` emptied: `[ERROR] potion.Purity  FAIL  3 steps, 23 ms  the purity gave the hero no blob immunity`. Also red with the Stamina speed bonus removed from `Char.speed`, the `beckon` loop removed from `ScrollOfChallenge.doRead`, and the RETURN handling taken out: `[ERROR] potion.Stamina  FAIL  109 steps, 112 ms  a step under stamina cost 1.0 turns against 1.0 before it`, `[ERROR] scroll.Challenge  FAIL  8 steps, 40 ms  the challenge raised no arena or left the far rat asleep`, `[ERROR] scroll.Passage  FAIL  8 steps, 64 ms  the passage did not return the hero to depth 1`.
- **Every plant is covered through its seed.** New `scenario.PlantScenarios` (prefix `seed.`, 13 scenarios) gives a `sturdy()` hero the seed, THROWs it at the free cell straight beside him (aimed by `Driver.direction`, not `aimNearest`), requires that plant to grow there, captures the effect's baseline and requires it false, MOVEs onto the plant, requires it gone and WAITs up to 10 turns until the effect holds. New `HeroKit.subclass( HeroSubClass )` sets `hero.subClass` and calls `Talent.initSubclassTalents`; Rotberry and Starflower play as HUNTRESS with `WARDEN`, since their hero buffs are Warden-only. Keys: `BlandfruitBush`, `Blindweed`, `Earthroot`, `Fadeleaf`, `Icecap`, `Mageroyal`, `Rotberry`, `Starflower`, `Stormvine`, `Swiftthistle`, the `$Seed` of each plus `Sungrass$Seed`, `Firebloom$Seed`, `Sorrowmoss$Seed`, and `AdrenalineSurge`. Effects, each against a capture taken after the throw and before the step: a Blandfruit heap appears; Blindness, `Earthroot$Armor`, Vertigo, `Swiftthistle$TimeBubble` or Poison on the hero; Fadeleaf moves the hero more than a cell from the plant; Icecap freezes a passive rat beside the plant (Frost and `paralysed` above 0), the hero carrying `FrostImbue`, since this `Icecap` applies Frost directly through the legacy `Freezing.affect` and seeds no Freezing blob; Mageroyal leaves no NEGATIVE buff after Poison given in setup; the Warden's Rotberry raises `STR()` with `AdrenalineSurge`; the Warden's Starflower gives Bless and Recharging; Sungrass gives the warrior `Sungrass$Health` (`Healing` is the Warden branch) and heals 20 HP from 100 of 1000; Firebloom leaves Fire volume above 0. Red with `Blindweed.activate()`, `Icecap.activate()` and `Rotberry.activate()` emptied: `[ERROR] seed.Blindweed  FAIL  20 steps, 31 ms  the blindweed never blinded the hero`, `[ERROR] seed.Icecap  FAIL  20 steps, 51 ms  the icecap never froze the rat beside it`, `[ERROR] seed.Rotberry  FAIL  20 steps, 20 ms  the rotberry gave the warden no strength`.
- **Every trap is covered.** New `scenario.TrapEffects` maps each of the 22 remaining traps to its effect; `TrapScenarios` places it visible straight beside a `sturdy()` warrior, WAITs once, captures the effect's baseline and requires it false, MOVEs onto the trap, requires the trap disarmed (or still armed, for the Flashing and Gateway traps that stay set) and WAITs until the effect holds. Keys: the 22 traps, `GuardianTrap$Guardian`, `Chill`, `Frost`, `Corrosion`, `Weakness`, `CorrosiveGas`. Each effect compares against a capture taken just before the trigger: Chill is a step off the trap costing more turns than the trigger step did (at most 2), then a Teleportation scroll takes the hero out of the frost and the chill must wear off within 15 WAITs; Frost freezes a rat beside the trap (its `paralysed` count rises from 0) and must thaw within 60 WAITs, the hero carrying `FrostImbue` because his own paralysis swallows every step boundary it lasts; Corrosion and `CorrosiveGas` lower the hero's HP with gas still out; Weakness brings 12 blows on a paralysed 1000-HP rat with a `Greatsword` under `round(max x 0.67)` after one before the trap beat it, and wears off within 60 WAITs; Shocking holds the hero over 3 turns through the trigger and settle and costs HP, since its electricity has decayed by the time the hero can act; Storm hurts a paralysed rat two steps from the trap, out of Shocking's reach; Gateway and Warping move the hero more than a cell (Warping also wiping a cell he had visited); the Guardian is summoned at depth 12, turns to HUNTING and fights a `Greatsword`-armed hero through `FoeFamily.brawl` until it is hurt and has hurt him. Red with `ChillingTrap.activate()` emptied: `[ERROR] trap.Chilling  FAIL  4 steps, 32 ms  the hero was never chilled, or froze outright`; with Weakness's `dmg *= 0.67f` removed from `Char.attack`: `[ERROR] trap.Weakening  FAIL  25 steps, 46 ms  weakened blows reached 22 over 12 hits, ceiling 20`; with `Chill.act` only spending a tick: `[ERROR] trap.Chilling  FAIL  26 steps, 60 ms  the chill never wore off the hero away from the frost`; with `Chill.speedFactor()` returning 1: `[ERROR] trap.Chilling  FAIL  15 steps, 54 ms  a chilled step cost 1.0 turns against 1.0 before the chill`; with `GuardianTrap.Guardian.damage` emptied: `[ERROR] trap.Guardian  FAIL  58 steps, 141 ms  the Guardian took no damage in 40 steps`. A depth-11 Guardian diverged on `world_end` heaps: `ShopRoom.ChooseBag` iterates a `HashMap` keyed by identity hash, so tied bags pick differently per run (`issues.md` 51).
- **Sewer foes, Goo's drops and the sewer floor are covered.** New `scenario.FoeFamily`: `fight` spawns a mob hunting beside a `sturdy()` warrior (HP raised to at least 40 so it lives long enough to act), MOVE-attacks it when adjacent and WAITs otherwise for at most `steps`, and passes when the mob lost HP against the pre-fight capture **and** its signature held (or, with no signature, the hero lost HP or gained a new NEGATIVE buff). `armedFight` and `armedPassive` take a signature armed immediately before the trigger, so it compares against a capture, and both require it false before the trigger. `dot` fights until the hero carries the buff, has him read a `ScrollOfTeleportation`, and requires his HP to fall on a step the mob could not reach him, so only the buff can have done it. `scenario.SewerScenarios` adds 18 `sewer.*` scenarios covering `Albino`, `Gnoll`, `Snake`, `Crab`, `Slime`, `CausticSlime`, `FetidRat`, `GreatCrab`, `HermitCrab`, `Piranha`, `PhantomPiranha`, `GoldenMimic`, `CrystalMimic`, `EbonyMimic`, `Ooze`, `Bleeding`, `LockedFloor`, `Regeneration`, `StenchGas`, `WornKey`, `GooBlob`, `SewerLevel` and `SewerBossLevel`: Bleeding and Ooze hurt the hero out of the attacker's reach, the stench beside the hero costs him turns to paralysis (a one-turn action that takes more than one), golden and ebony mimics hit the hero against the HP captured before the step, a great crab parries three seen attacks and takes the one made while the hero is invisible, a phantom piranha zapped from afar teleports into the water beside the wading hero and bites, a crystal mimic flees with a stolen item instead of hunting, `sewer.goo-kill` (bot-free, depth 5) waits for Goo's pump, kills it at 5 HP and finds the worn key and goo blobs with the floor unlocked, and `sewer.worn-key` picks up the key and opens the locked exit. `sewer.descend` runs from depth 3, not 2: floor 2 hides its entrance-room doors until the searching guide page is found, which a depth jump never does. `actors.blobs.GooWarn` is excluded: no game code seeds it since v3.3.4, Goo's pump warning is drawn by `GooSprite`, so the denominator is 968 with 19 exclusions: **166 of 968 covered**, 802 pending. Red with the `Buff.affect( enemy, Bleeding.class )` line removed from `Albino.attackProc`: `[ERROR] sewer.Albino  FAIL  18 steps, 49 ms  the Albino never made the hero bleed`. Red with the damage removed from `Bleeding.act`: `[ERROR] sewer.Albino  FAIL  15 steps, 50 ms  the bleeding never hurt the hero out of the Albino's reach`. Red with the damage removed from `Ooze.act`: `[ERROR] sewer.CausticSlime  FAIL  20 steps, 37 ms  the ooze never hurt the hero out of the Caustic Slime's reach`. Red with the `Paralysis` removed from `StenchGas.evolve`: `[ERROR] sewer.FetidRat  FAIL  18 steps, 44 ms  the Fetid Rat's stench beside the hero never cost him a turn`.
- **`scenariocheck` witnesses every declared cover.** `scenario.CoverageWitness` samples the world before the first step and after each one (mobs, buffs, blobs with volume, items carried, worn and heaped, the worn enchantment and glyph, traps, plants, rooms, the level, hero class and armour ability), and `Driver.step` adds the ALCHEMY recipe chosen, a talent whose points rose, a new subclass and a new armour ability; a scenario that ends `OK` with a declared key never seen fails with `declared covers never witnessed: <keys>`. A self-test requires `selftest.witness` (a Rat) to fail declaring `Bat` and pass declaring `Rat`. Two Task 1 declarations were wrong and are dropped: `necro-summon` raises `Necromancer$NecroSkeleton`, not `Skeleton` (back in `pending.txt`), and `drink.unknown-ParalyticGas` passed on a gas whose volume was spent inside the paralysed step (`ParalyticGas` stays covered by `blob.ParalyticGas`): **143 of 969 covered**, 826 pending. New `Driver.brew`, `Driver.brewRecipe`, `Driver.talent` and `Driver.witness`. `--only` and `scenarioview -PscenarioOnly` take comma-separated ids and `prefix*` tokens (`ScenarioCatalog.selected`), `--seeds N` searches `SCN-0`..`SCN-(N-1)` for re-pinning, and the watchdog default is 120 s. Red with both `sample()` calls deleted: 121 of 171 fail, `trap.Alarm  FAIL  declared covers never witnessed: levels.traps.AlarmTrap`, while `brew.seeds`, `brew.exotic-potion` and `brew.exotic-scroll` stay green.
- **`coveragecheck` names every game class no scenario covers.** `Scenario.covers(...)` declares the keys a scenario exercises; `scenario.Coverage` scans the core jar for the denominator (808 classes, 178 talent, subclass and hero-class keys, `items.wands.CursedWand`) less the 18 rows of `resources/coverage/excluded.txt`, 969 keys, and the gate fails on an uncovered key, a covered key still in `resources/coverage/pending.txt`, an unknown key, an excluded key that is declared or pending, or `covers` on a scenario not judged for reach. `pending.txt` is the ratchet each coverage task shrinks. `actors.mobs.DelayedRockFall` is excluded: a concrete base whose subclasses `GnollGeomancer$GnollRockFall` and `DM300$FallingRockBuff` are the only ones ever attached. The existing scenarios are backfilled: **144 of 969 covered** (140 classes and 4 hero classes), 825 pending. The plan expected 145 (141 classes); the gate's count is authoritative, and a recount of the backfill table gives 140 distinct classes, `Charm`, `Roots`, `Fire`, `ParalyticGas`, `Levitation`, `Invisibility` and `WandOfBlastWave` each being declared twice. `thrown.*` no longer pass on a miss that leaves a heap by the rat: a scenario that declares a missile must hit. Red with `.covers( AlarmTrap.class )` dropped: `uncovered: levels.traps.AlarmTrap`.
- **`evaluate teacher` plays the `DescentBot` teacher on the policy's seeds.** Passing `teacher` in place of a weights
  file plays the same EVAL-0..N seeds and hero rotation as a checkpoint evaluation, so the gap between policy and teacher
  is measured on one seed set; the 3.28 quoted in `issues.md` 20 came from other seeds. Measured on 500: policy 2.780
  after a 30-minute run, teacher 3.106.
- **Quest rewards and class choices can be answered.** `WindowBridge` now answers the button windows of the Ghost,
  Wandmaker, Imp and Blacksmith and the subclass and armour-ability choices (and the confirm windows they open), as it
  answers the shop's trade window: each active button, and each item button, is an option. They were dismissed before,
  so the agent could never take a quest reward or a subclass. Headless, showing a confirm used to drop its parent from
  the parked slot with no parent at all, so the subclass confirm's `parent != null` test failed and a cancelled confirm
  left nothing open, while the viewer kept the parent on its scene. The parent is now held and parked again when the
  confirm closes without it. New scenarios `reward.Ghost` (cancel the weapon's confirm, return to the choice, take the
  armour) and `reward.subclass`; removing the restore or the hold fails them.
- **`freeactioncheck` covers `THROW` and the chasm step.** The zero-time exit case now requires `THROW` masked too, and a
  new case turns a cell beside the hero into a chasm and requires the step into it masked after a free menu exit. Both
  masks were added without a deterministic gate; removing either now fails it.
- **Scenario `worn.not-dropped`.** `DROP` and `THROW` must not offer worn armour, which the game refuses without spending
  a turn, and must offer cancel. Nothing guarded the verb masks in `SPDEnv.refreshMasks` before; removing them fails it.
- **The replay list shows scenario and sweep recordings.** `ReplayCatalog` now also reads `superintelligence/out/scenarios`
  and `superintelligence/out/sweep`, so every recording the suite writes lists under its own group (`scenario`) and can be
  picked from the viewer's list. `replaycheck` requires both directories; removing one fails it.
- **The sweep's second driver samples what the policy can emit.** Odd sweep worlds are now played by `scenario.UniformPolicy`,
  which picks uniformly from the head `EpisodeCollector.headFor` chooses and maps it through `subModeAction`, as an
  untrained policy does. `coverage.csv` drops the macro actions, which resolve before they reach the env, and reaches
  every action and mode but `ALCHEMY`, which needs a pot beside the hero (the `brew.*` scenarios hold it). Its first
  viewer run found five divergences (`issues.md` 49).
- **Boss scenarios for Tengu, DM-300 and the Dwarf King.** Each lands on its floor (10, 15, 20) and lets the teacher play until
  the boss appears and is hit. Tengu waits behind a locked cell door, so its scenario adds the floor's key to the journal and
  walks to the door with the new `Driver.walkTo`. All four bosses, Goo included, play clean in the viewer.
- **Scenarios for the buffs and the Ankh.** `buff.Levitation` (the hero floats over a chasm and falls to depth 2 when it ends),
  `buff.Invisibility` (an adjacent hunting rat never hits), `buff.Slow` (a step takes two turns), `buff.Charm` (no move
  into the charmer is offered) and `ankh` (a blessed Ankh revives the hero and the episode runs on).
- **Scenarios for the remaining mob mechanics and allies.** `mob.Brute` (a felled brute rages), `mob.Ripper` (leaps from 4
  cells), `mob.Golem`, `mob.DM200` (vents gas or hits), `mob.Statue` (fights with its weapon, built by `Statue.random`),
  `mob.Ghoul` (a felled ghoul stays beside its partner), `ally.LivingEarth` (zaps form an Earth Guardian), `ally.Corruption`
  (a weakened rat turns ally) and `ally.Ward`. All play clean in the viewer.
- **`THROW`: the policy can throw anything throwable (gap G8). Old weights do not load.** `USE` runs an item's
  default action and never `AC_THROW`, so an unidentified potion was always drunk and a pack of throwing stones alone
  offered nothing. `THROW`, a new action at the end of the action head, opens a slot choice of the items whose actions
  include `AC_THROW` and aims through the game's own thrower. The action head grows from 27 to 28, so checkpoints from
  before this do not load. `throw-only` and `potion-unknown-throw` pass with no gap: no scenario now needs a step the
  policy cannot emit, and `issues.md` 45 is closed.
- **The shop's trade window can be answered (gap G7).** Buying or selling opens `WndTradeItem`, a plain `Window`
  `WindowBridge` could not answer, so the env stayed in the world with a window open. Its active buttons are now its
  options, pressed through the game's own `Button.press`, so `INTERACT` on a for-sale item reaches `MENU` and the
  first option buys. `shop-buy` passes with no gap and spends gold.
  The viewer skipped the drain before any recorded `MENU` step, assuming the step that opened it cost no turn; the
  hero walks onto the heap before the window opens, so it now skips only while a window is already open.
- **Worn items can be used (gaps G5, G6).** Outside a picker, worn items were in no slot except a held weapon that
  aims, so the policy could not take armour off, activate an equipped artifact (the Rogue's cloak and the Cleric's tome
  start equipped) or cast Ethereal Chains. Every worn item now follows the backpack in the slot list; `USE` on one runs
  its action when it has one other than equip or unequip (the cloak hides the hero, the chains ask for a target) and
  takes it off otherwise. A `DROP` choice masks worn items. Equipping an item that aims, such as the chains, no longer
  opens an aim the equip never asked for. `unequip`, `artifact.Cloak` and `artifact.EtherealChains` pass with no gap.
- **The policy can drop, cancel and pick what it interacts with (gaps G1, G2, G4).** In a slot choice the collector
  emitted `USE` whenever `USE` was offered, so a `DROP` from the world became a use; `SPDEnv` now remembers the verb
  that opened the choice and the collector emits it. The slot head gained a cancel: its last index
  (`ActionMapper.cancelSlot`, `env.max_slots` - 1) is never an item and is offered in every slot-head mode where
  `CANCEL` is legal, so an item choice, a picker, a talent, a recipe or a dialog can be backed out of. `INTERACT` took
  its direction from the slot head; it now takes it from the target head, whose mask was built for it. Head sizes are
  unchanged. Scenarios `drop-pickup`, `cancel.*`, `picker-cancel` and `interact-direction` pass with no gap;
  `drop-pickup` goes red with the verb forced back to `USE`.
- **`worldsweep`: generated worlds next to the hand-built scenarios.** Every hero class lands on depths 1, 3, 7, 12, 17
  and 22 on two seeds (72 worlds) at a hero level matching the depth, and the teacher plays up to 150 steps. Each
  recording must verify twice; `out/sweep/coverage.csv` counts which actions, modes, items used, mobs in view, hero buffs
  and `Statistics` deltas the sweep reached, with every action and mode listed even at zero. 4.2 s headless; not in
  `gates`. Sweep ids resolve through `ScenarioCatalog.find`, so `verify` and the viewer rebuild them like any scenario,
  and `viewcheck -PspdReplayDir=superintelligence/out/sweep` plays them.
- **Scenario recordings.** A recording may name a `scenario=<id>`, a world set up in Java after the hero is ready
  and before step 0, and a `world_end=` digest. Both keys are written only when set, travel on the worker wire
  (`ReplayCodec` version 7), and an id this build does not know is refused at step 0 by `verify` and by the viewer,
  as an unknown hero class is. `verifycheck` 17 cases, `playbackcheck` 28.
- **Scenario suite, gate `scenariocheck`.** `scenario.World` and `scenario.HeroKit` build a world with in-play engine
  calls (`GameScene.add`, `Level.drop`, `Level.set`) after the hero is ready, inside a pushed generator, through
  `SPDEnv.reset(seed, hero, hook)`; `verify` passes the same hook. `scenario.Driver` acts only through `SPDEnv.step` and
  `ReplayRecorder`. Each scenario is recorded, verified, written to `out/scenarios/<id>.replay` with `report.csv`, and
  verified again after the whole catalogue. First scenarios: `melee` and `guard-chain`, the second red with the
  `finish(Chains)` fix of issue 43 reverted. `Guard.chainsUsed()` is a new getter. 44 gates.
- **The viewer rebuilds a scenario's world.** `ReplayPlayer` runs the recording's `ScenarioSetup` hook just before its
  first step, before its RNG counters are armed, and again after a restart. `:desktop:scenarioplayback`
  (`PlaybackCheck --corpus-only` over `out/scenarios`) is in `verifyall`; `:desktop:scenarioview` plays the same
  recordings in the real viewer, hidden, outside it. Measured: `[OK] rendered playback: 2 recordings played clean in
  the real viewer (2 at a time, 6.2s)`. With the player's build skipped, both diverge at step 1 on position.
- **Policy reach.** `scenario.PolicyReach` asks `EpisodeCollector.headFor` (now public) and `subModeAction` whether the
  collector could have emitted each scripted step; `ActionMapper.interactCell` is the one place INTERACT resolves its
  cell. `scenario.ReachExpectations` lists the scenarios that must be `GAP` and the known failures, and a mismatch either
  way fails. 16 new scenarios: `cancel.SLOT/INVENTORY/TALENT/ALCHEMY/MENU`, `drop-pickup`, `aim-cancel`, `aim-empty`,
  `aim-no-enemy`, `interact-direction`, `unequip`, `artifact.Cloak`, `shop-buy`, `throw-only`, `potion-unknown-throw`.
  G1-G5, G7 and G8 of the design are confirmed (`issues.md` 45); an adjacent aim throws a wand (`issues.md` 44).
- **Shooting and throwing scenarios.** `bow` (Huntress), `staff` (Mage), `thrown.ThrowingKnife/Dart/ThrowingStone/
  ParalyticDart`, all 13 wands and `potion-throw`, each aimed at a rat through the real mask; every one is reachable by
  the policy and plays clean in the real viewer. Red with `InstantBolt` removed from the headless stage (9 wands) and
  with the held-weapon slot removed from `ActionMapper.refreshSlots` (`staff`).
- **Picker and brewing scenarios.** `picker.Upgrade/Identify/RemoveCurse/Transmutation/Enchantment` answer the item
  picker (and the upgrade or enchantment window after it), `picker-cancel` backs out of one (G2), and
  `brew.seeds/exotic-potion/exotic-scroll/meat-pie` brew at a pot through `ALCHEMY`. All play clean in the real
  viewer. Red with `GameScene`'s headless selector removed (6 pickers) and with `ReplayPlayer`'s `ALCHEMY` branch of
  d8f73f170 reverted (4 brews diverge at step 2 in `scenarioplayback`).
- **World scenarios.** `door`, `secret-door`, `locked-door`, `chest.CHEST/LOCKED_CHEST/CRYSTAL_CHEST/SKELETON`,
  `chest.Mimic`, `travel-item`, `grass`, `plant.Sungrass/Firebloom/Sorrowmoss`, `chasm`, and eleven `trap.*` stepped on
  plus `trap-search`; `trap.Pitfall` drops the hero to depth 2 through the pipeline. Stepping onto a known trap, a well
  or a chasm is gap G9 (`issues.md` 45). The chasm's jump answer is accepted on a different step in the viewer
  (`issues.md` 46), so `chasm` records the prompt only. 76 scenarios, all clean in the real viewer.
- **Mob effect and ally scenarios.** Eleven ranged casters (`zap.*`: three Shamans, Warlock, DM-100, Scorpio, Gnoll
  Trickster, three Elementals, Spinner), `eye-beam`, `mob.Bat`, `goo-pump`, `necro-summon`, `mob.Succubus` (charm),
  `mob.Thief` (steal), `mob.Swarm` (split) and `ally.MirrorImage`. 95 scenarios play clean in the real viewer (43.4s).
  Families name their game classes rather than build samples: the viewer loads the catalogue on its first step, after
  the floor is built, and three mob constructors draw from the generator, which put `aim-cancel` one value off in
  `scenarioplayback`. A self-test now requires loading the catalogue to draw nothing.
- **State and effect scenarios.** Seven known potions and an unknown one drunk, six scrolls read, `eat`, `starve`,
  `equip` (Mage), `equip-cursed`, `talent`, `levelup`, `death`, four buffs (`Paralysis`, `Blindness`, `Vertigo` run out,
  `Roots` masks every move), `Burning` and `Poison` hurting, and seven blobs. 129 scenarios play clean in the real
  viewer (54.5s). `scroll.Recharging` diverges there at step 2 with `HeadlessSprite$Inert.start` drawing from the
  gameplay stream again, the fault `issues.md` 26 was.
- **Leak scenarios.** `leak.aim`, `.picker`, `.menu`, `.sell` and `.death` end their episode mid-aim, in a picker, a
  window, the shop's sell picker, or dead, with no tail; every recording made before them must verify again right after.
  With `RunState`'s selector and window clears removed, `leak.picker` leaves `melee` replaying in `INVENTORY`.
- **`world_end`, compared on both sides.** `scenario.WorldDigest` hashes six sections at the end of a scenario (hero,
  mobs, heaps, terrain, traps, blobs: positions, health, alignment, buff classes, items, trap state, blob volume) and the
  runner writes it as `world_end=`. `verify` and `ReplayPlayer` compare it after the last step and name the section that
  differs, so an effect on a mob that never touches the hero is still checked. With the mobs hash altered, `verify`
  reports `world_end: section mobs differs` (a self-test) and so does headless playback. New scenario `knockback`.
  135 scenarios play clean in the real viewer with the digest checked (56.6s).
- **Scenarios on any floor.** A scenario with a depth asks for a synthetic `LevelTransition` to that floor after the hero
  is ready; the trainer lands through its own pipeline, the viewer through the game's `InterlevelScene`, and the setup is
  built only once the new floor is up (`ReplayPlayer` waits in a phase of its own). `depth-jump` (floor 3), `stairs`
  (down by `TRAVEL_STAIRS`, back up onto the entrance, floor 1 unchanged) and `boss.goo5` (the teacher fights Goo on floor
  5) play clean in the real viewer; 138 in all (52.8s). With the player's jump skipped, `depth-jump` and `boss.goo5` stop
  at step 0 in `scenarioplayback`.
- **The policy can see what it fights and what it left.** An enemy was one bit: no kind, no health, no sleeping or
  hunting unless adjacent. New planes `ENEMY_HP`, `ENEMY_KIND`, `ENEMY_ASLEEP`, `ENEMY_HUNTING`, `WATER`, `DOOR` and
  `ITEM_KIND`, the last a memory plane, so a seen item survives leaving the room, and it shows a category, never an
  identity, and nothing for what is inside a chest. 23 planes to 30. Old weights do not load.

- **Goo has a strategy.** In 106 recorded fights the hero answered 101 charge-ups with 206 attacks and never stepped
  clear, fought Goo on water for 83% of the fight, and arrived at 38% health. The teacher now steps out of a charge's
  2-cell reach when Goo shows `Goo.pumpedUp()`, which makes Goo move and so drops the charge, draws Goo off water for up
  to 12 steps, and rests to full before the stairs above a boss. `ENEMY_CHARGING` shows the charge to the policy, and
  `reward.boss_damage_reward` pays 30 per point a boss falls below its lowest yet, so a boss gives a signal before it
  dies and water healing cannot be farmed.
- **The teacher runs through doors for surprise attacks.** A closed door hides the hero from a chaser, so the mob
  enters the doorway without having seen it, and the next hit cannot miss. Facing one hunter that is no faster than the
  hero and not ranged or flying, it steps through a door within 4 steps, waits on the far side and hits what comes
  through, once per door. Anything surprised and adjacent is hit first, and it shoots instead if it can.
- **The teacher backs into a hall when it would be surrounded.** A swarm or two hunters in the open now send it to
  the nearest corridor or doorway within 8 steps, so flies reach it one or two at a time. New gate `tacticscheck`.

### Added
- **The policy can use the teacher's plans.** It agreed with its teacher 47% of the time, and breaking the labels down showed why: of 19,764
  directional labels in 100 episodes only 3,342 were attacks, taken 66% of the time, and the other 83% were door dances, hall retreats and hidden-door
  searches, taken 15%. `USE` was taken 31%. These are plans the network cannot see, so `TACTIC`, `HUNT` and `ITEM` are now macro actions, offered
  when the teacher has one. The policy chooses when; the teacher chooses how, and picks the item and target for the next 3 steps. Each resolves to
  primitive steps before it reaches the env, so a recording is ordinary moves. 30 minutes from fresh weights, 500 evaluation episodes:

  | | agreement | depth | floor 4+ | floor 6+ |
  | --- | --- | --- | --- | --- |
  | before | 0.47 | 2.07-2.11 | 27-34 | 0 |
  | `TACTIC`, `HUNT` | 0.73 | 2.24 | 44 | 2 |
  | and `ITEM` | 0.84 | 2.81 | 128 | 24 |

- **A hero-centred local view.** The grid is resampled and strided, so the network could not tell which neighbouring cell held an enemy. A 7x7 crop
  of walkable, door, hazard and enemy state joins the hero features. Old weights do not load.
- **`evaluate` plays a checkpoint on fixed seeds.** Every depth so far came from a training run. It reports depth, floors reached, turns and
  agreement with the teacher at each temperature; 500 episodes take 150 s. On `clear-long`'s policy it found that sampling costs nothing, with
  depth 2.11 at 1.0, 2.16 at 0.7 and 2.13 at 0.5, and that the policy agrees with its teacher 47-49% of the time.
- **A stall says what it was doing.** Each update now warns about the slowest GPU forward (over 500 ms) and the slowest
  episode (over 8 s) since the last one, and the watchdog prints every inference engine's stage, rows and elapsed time
  plus the stacks of the inference and busy worker threads. `issues.md` 41 could not be diagnosed without this.

### Changed
- **`INTERACT` no longer carries an untrained direction.** The collector sampled its direction from the target head, but
  the transition is trained on the action head only, so with a mob and a heap both beside the hero the choice stayed at
  its initial distribution. The collector now always sends 0 (the cell `Surroundings.pickInteractCell` picks), and a
  move into a neighbour, which runs the same `Hero.handle` and is trained, chooses a particular one; moves into locked
  doors are now legal for that (NPCs and heaps already were). Recordings with a direction still replay. `PolicyReach`
  counts only direction 0 as reachable; the door, NPC, shop and two-heap scenarios move instead, and new scenario
  `locked-door.move` reports a gap without the door move. The target mask in `WORLD` is no longer filled.
- **The zero-time exit mask lost two branches that never ran.** `WAIT`, `REST` and `SEARCH` are always offered in
  `WORLD`, so the "nothing offered" fallback in `ActionMapper.actionMask` and the `anyOffered`/`left` paths in
  `ZeroTimeExit` could not fire. Masks are unchanged.
- **The widened action space trains to the same depth.** 30 minutes on defaults from fresh weights after the gap fixes
  (`29f7da70a`..`53c5b547d`), 805 generations, then `evaluate` on 500 fixed seeds: depth 2.744 at temperature 1.0 and
  2.812 at 0.7, floor 4+ 117/131 and floor 6+ 20/27, against `macro3`'s 2.81 before them. Training depth by thirds 2.53,
  2.94, 3.00 against `macro3`'s 2.79, 3.05, 3.10; stalls 2.2 a generation against 1.3 in the last two thirds
  (`issues.md` 47). The PC was in use, at about 24K turns/s. `out/evidence/widened`.
- **48 x 2 stays the default, measured on a free GPU.** Ten minutes each from `clear-long` weights: 48 x 2 38,146 turns/s, 96 x 1 34,242 at
  equal depth, and 192 does not fit in 32 GB. Plan 2 D, the Vector API for CPU inference, is declined. `REJECTED.md` has both.
- **`viewcheck` refuses a broken build.** It now runs `corpusplayback`, the headless check of the
  committed corpus, before it starts a viewer, whatever `-PspdReplayDir` says. A build that fails it stops in seconds instead of
  replaying a recording set for an hour.

### Fixed
- **The viewer drains the scheduler on a new floor before the next step (issue 50).** A fall leaves `Hero.ready` set
  from the floor above, so the viewer applied the next recorded step before any actor had run. `Chasm.Falling` acts at
  `VFX_PRIO` ahead of the hero, so the landing then damaged the hero, the damage interrupted the queued move, and the
  hero stayed put; the trainer settles a pending switch at the start of the step (`SPDEnv.settle`) and the game runs its
  actor thread before input, so both land first. `sweep.duelist.d22.1` diverged at its last step (pos 447 against 446).
  The viewer now drives to hero-ready whenever the floor differs from the one it last settled on. It joins the corpus as
  `fall-landing.replay`, 37 recordings; removing the drain fails `viewcheck` on it.
- **The viewer says when it cannot wait for a window posted to the render thread.** `RenderQueue` read libGDX's
  private `runnables` queue by reflection and returned false on any failure, so a libGDX bump or another backend would
  silently bring back issue 48's late Blacksmith window. It now warns once, naming the application class. Headless
  playback runs posted work inline, so it is skipped there and never warns.
- **`worldtrace` refuses a recording whose scenario this build does not know.** It traced the bare floor instead,
  which is the wrong world with no message; `verify` and the viewer already refuse such a recording. Checked on a copy of
  `melee.replay` renamed to `no-such-scenario` (`out/evidence/worldtrace-unknown/`).
- **Cursed worn equipment is not offered to `USE`.** Using a worn cursed item toggles it off, and `doUnequip` refuses
  without spending a turn, so each pick was a free no-op. `SPDEnv` now masks such an item in the `USE` slot list and the
  inventory (not in a picker, where Remove Curse or Upgrade may want it); the curse is already known once worn. New
  scenario `unequip.cursed` fails without it.
- **A worn artifact with its own action stays usable when nothing else is.** `SlotAction.isBareEquipToggle` called
  every worn non-targeting item a bare equip toggle, while `use()` activates a worn item whose action is neither equip nor
  unequip. With `env.sub_mode_progress_only` on, the Rogue's cloak was therefore skipped as a progress item, and once the
  pack held nothing else `USE` and `OPEN_INVENTORY` were masked and the cloak could not be activated. Both now share one
  test. The Duelist's weapon ability (two charges at the start) was masked the same way. New scenario
  `artifact.Cloak-alone` (empty pack) reports a gap without it, and `slotcheck` now also requires the ability offered.
- **The teacher counts throws, not labels, toward a futile target.** `DescentBot` noted a shot inside `act()`, which
  `label()` calls on every learner step, so a learner that aimed and cancelled four times at a mob made the teacher mark
  it futile with nothing thrown, and its labels stopped offering that target. `label()` no longer notes shots;
  `EpisodeCollector` reports each executed aim through `DescentBot.executed`. New scenario `teacher.labels-not-shots`
  fails without it.
- **Throwing an item and picking it back up no longer pays.** The loot term charged a lost item only when a heap lay
  under the hero, which a drop leaves and `THROW` does not: a ration thrown one cell away and collected with `INTERACT`
  paid +200 each round trip (food 200, gear 100, scroll 75). A loss is now charged for as many items of a kind as the
  floor's heaps gained that step, so a drop or a throw is charged and eating, reading or a shattered potion is not, and
  reading a scroll while standing on a heap is no longer charged as a drop. New `rewardcheck` case, red at +200 without it.
- **A window whose back press does nothing closes the same way in the trainer and the viewer.** `WindowBridge.dismissUnanswerable`
  fell back to dropping the parked slot when `onBackPressed` left the window up (`WndBlacksmith`'s reward, `WndResurrect`).
  Headless that closed it; in the viewer the window stayed on the scene and was reported on every later settle. It now
  calls the window's own `hide()`, which removes it in both. New `dialogcheck` case, red without it.
- **A first action on a floor of the same size reads that floor's view.** `LevelPipeline.sizeHeroView` replaced the hero's
  field of view only when its length differed, so after a fall onto a floor with as many cells it still held the floor
  above, and a search found nothing. It now points it at `Dungeon.level.heroFOV`, as `Hero.act` does. New scenario
  `search-stale-view` fails without it.
- **A search as the first action below a chasm no longer crashes the trainer.** Settling a pending fall before the next
  action (`5d3df3703`) let that action reach the new floor before the hero had acted there, and `Hero.search` read a field
  of view sized for the floor above: `throughputbench`'s uniform policy hit `ArrayIndexOutOfBoundsException` in all four
  runs. `LevelPipeline.sizeHeroView` sizes it as `Char.act` would and runs after the early settle and
  before `ReplayPlayer` applies a step, whose headless playback hit the same crash.
  New scenario `search-after-fall` throws without it.
- **The teacher gives up on a target it cannot hurt (`issues.md` 47).** It always aimed at the nearest shootable enemy, so a
  piranha its cursed boomerangs never hit held it in place until the position guard ended the run (`LZS-FFF-SGC`). After
  three shots that leave a target's HP unchanged it skips that target until its HP moves. New scenario
  `teacher.futile-target`, a piranha behind a chasm ring that nothing hits: 9 aims in 30 steps without the change, 4 with it.
- **The viewer compares a chasm answer before the fall, as the trainer does (`issues.md` 49, closed).** The wait for queued
  render-thread callbacks let a pending fall finish before the answer step was compared, so `sweep.huntress.d3.1` and
  `sweep.warrior.d1.1` reported the landing cell where the recording holds the cell beside the chasm. The wait now stands
  aside while a scene switch is in progress. 72 of 72 sweep worlds and 161 scenarios play clean in the viewer.
- **An action after a chasm jump happens on the floor below, as in the viewer (`issues.md` 49).** The answer to the "jump?"
  prompt leaves the fall pending as a scene switch. The viewer finishes the switch before it applies the next recorded step;
  the trainer applied that step on the old floor first, so a move half-started there carried over and `sweep.rogue.d1.1`
  and `sweep.rogue.d3.1` diverged right after landing. `SPDEnv.step` now settles a pending switch before applying an action.
  New scenario `chasm-then-move` acts at once after a jump.
- **A search straight after a scenario's depth jump no longer crashes the viewer (`issues.md` 49).** The trainer's hero acts
  on landing and so sizes its field of view to the new floor; the viewer builds the scenario and applies step 0 without
  that, and `Hero.search`, unlike `Hero.handle`, reads the array without resizing it: `ArrayIndexOutOfBoundsException:
  Index 1768 out of bounds for length 950` on `sweep.mage.d22.1`. `ScenarioSetup.build` now sizes the hero's view as the
  game does, a no-op where it already fits. New scenario `search-after-jump` crashes the viewer without it.
- **A message window the agent cannot answer is closed, as the viewer closes it (`issues.md` 48).** The viewer dismisses any
  window `WindowBridge` cannot answer through `onBackPressed`; the trainer left it parked. The Blacksmith and the Imp give
  their quests, and the Blacksmith his pickaxe, only when their `WndQuest` hides, so in the trainer neither quest ever
  started and a recording diverged in the viewer on the pickaxe. `SPDEnv.settle` now dismisses such a window before and
  after the drain, and `ReplayPlayer.settle` does the same; the rendered viewer also waits, up to 600 frames, while a
  `Game.runOnRenderThread` callback is still queued, since the game shows these windows one frame late. New scenarios
  `npc.Ghost`, `npc.Wandmaker`, `npc.Blacksmith` and `npc.Imp` take each quest on its floor (4, 9, 14, 19); the last two
  fail without the fix. `Ghost.Quest.given()` and `Wandmaker.Quest.given()` are new getters.
- **The policy can step onto a known trap, a well or a chasm, and a chasm jump plays the same in the viewer (gap G9,
  `issues.md` 46).** `Surroundings.moveLegal` required `passable`, and `TRAP`, `WELL` and `CHASM` are `AVOID` terrain,
  which `Hero.handle` walks onto; a move is now legal onto `avoid` cells too. The chasm's "jump?" dialog accepts an
  answer only once its own clock, summed from `Game.elapsed`, passes 0.2 s: headlessly the window was aged by one
  frame a step and the viewer by every rendered frame, so the two accepted different presses. `WindowBridge.age`
  now advances the window by `env.dialog_age_seconds` (0.25, past every such gate) on both sides, so the first answer
  is the accepted one. And the viewer applied the answer on the frame after the move, before the game's
  `runOnRenderThread` had shown the window, so it was refused; `ReplayPlayer` now holds a recorded `MENU` step until a
  window is open, up to 600 frames. Scenarios `chasm` (now a real jump to depth 2), `well.*` and the 11 `trap.*` pass
  with no gap, and `trap.WornDart` diverges in the viewer with the drain's callback yield disabled (`hp is 1000,
  recording says 994`), so it holds what `duelist-dart-trap.replay` held.
  Stepping at a chasm and cancelling its prompt costs no time, so after a zero-time menu exit a move into a pit is
  masked for one step, like the inventory actions already were (`freeactioncheck` saw a 47-step free loop without it).
- **An aim at a cell beside the hero does what the game does (`issues.md` 44, gap G3).** Target indices 0-8 in
  `TARGETING` skipped the item's own cell listener and called `SlotAction.castAt`, which is `Item.throwAt`: a wand
  aimed at an adjacent cell was thrown away, a Spirit Bow too, and a thrown weapon spent one gameplay value fewer
  than the game's `Item.cast`. Every index now resolves through the pending listener, as a tap does, and `castAt`
  stays only for an item with no listener. The cells beside the hero are no longer masked while aiming, so the policy
  can aim at an empty cell, a door or an ally. Fifteen corpus recordings had recorded the old throw and were
  re-recorded with their own commands; `duelist-dart-trap.replay` came from a training run and cannot be, so it is
  gone; its dart trap moves to scenario `trap.WornDart` once the policy can step onto a known trap (gap G9). `deathfixture` now takes the first
  dying seed from `DUELIST-LONG-16` on (18); no dying seed refuses a step any more, since the refusals were this
  fault. `playbackcheck`'s nothing-bound case blanks only bindings that already sit in backpack order, the one
  case in which blanking them changes nothing.
- **The Imp's quest room no longer moves the viewer's gameplay stream.** `AmbitiousImpRoom.WallBanners.create`, a
  tilemap only the rendered game builds, chose each banner with `Random`, so on a floor with the Imp's room the viewer
  spent up to five gameplay values the trainer never spends. Found by `worldsweep`: `sweep.duelist.d17.0` diverged at
  step 1 on `rng baseFingerprint` with equal draw counts, and `reprocheck cross` named the five draws as the viewer's
  last before step 0. The banners roll on `PRandom`, and `renderdrawcheck` now treats every `CustomTilemap` as
  presentation, red on this site before the change. 72 of 72 sweep worlds, 138 scenarios and the 37-recording corpus
  play clean in the viewer.
- **A Well of Awareness no longer crashes a headless run.** `WaterOfAwareness.affectHero` adds its effect to
  `emitter.parent`, and a headless blob's emitter had none, so drinking from one threw a `NullPointerException` in the
  trainer and in `verify`. `LevelPipeline.attachBlobEmitters` now gives each emitter a parent group, and a scenario's
  setup attaches emitters to the blobs it seeds. Found by scenario `well.Awareness`, red without it.
- **An aim no longer walks the hero.** With no scene, `GameScene.ready()` parks the hero's default cell listener in
  `pendingCellListener`, and a `TARGETING` step after a step that spent a turn resolved through it: `USE` on unequipped
  Ethereal Chains equipped them, and the aim at a rat 4 cells away walked the hero 3 cells to it. The viewer stood
  still, so scenario `artifact.EtherealChains` diverged at step 3 in `scenarioview`. `ActionMapper.resolveTarget`
  now ignores the default listener (`GameScene.isDefaultCellListener`, a getter); the scenario is red without it.
- **A Guard's chain pulls headless too (`issues.md` 43).** `Guard.chain` resolves its pull through a `Chains` effect's
  callback, and the headless sprite stage held the effect without ever updating it, so the pull never ran and the Guard
  acted again and walked onto the cell it would have pulled the hero to. The viewer pulled, so `FTL-NQD-YXC` diverged at
  step 1302 with the hero on the Guard's headless cell. The stage now finishes a `Chains` effect when it is added, which
  also covers `EtherealChains`. `mobspritecheck` has a Guard pull case, red with the fix reverted. Recordings with a pull
  made before this no longer reproduce. `WorldSnapshot.writeTo` streams lines, since a viewer world trace of 1300 steps
  (27.5M records) overflowed a single string.
- **A sell window from one episode trapped the hero in the next.** `WndInfoItem.INSTANCE` is a static, and a new window hides the old one. A sell
  window left by an earlier episode was hidden by the next purchase, and its `hide` opens the sell picker, which reopens on every pick. 22 of 257
  `macro3` recordings hit it, all from runs that reached floors 6-8, 20 of them ending `STALLED` with a -5,993 penalty after 250 no-time steps,
  and none could reproduce, because a fresh replay has no old window. A reset now clears the static, and a picker that reopens itself closes after
  one pick. `resetcheck` and `dialogcheck` hold both.
- **A window could hold a generation for ever.** `SPDEnv.settle` leaves early with a dialog or picker open, before any step budget is counted, so a
  dialog that never closes ran until the watchdog ended the training run at generation 57. `env.free_step_budget` now also bounds consecutive steps
  that spend no time, on every path.
- **A recorded brew played down the wrong branch.** `ReplayPlayer` sent every mode but its listed sub-modes to the world handler, and `ALCHEMY`
  was not listed, so the first policy to brew anything left the recording. `alchemy-brew.replay` joins the corpus, 37 recordings clean in the viewer.
- **Issue 42 closed: all 257 fresh recordings play to their end in the real viewer.** 173 played before the three fixes below, and the 80 not yet reached played clean after them (820.8 s), with the RNG compared on every step.
- **Three frame-timed paths in the viewer.** Fresh recordings played clean 173 of 177 before these; of the four failures one was load
  alone, and three were real. A `read` or `operate` animation ending late ran `Hero.onOperateComplete` in the middle of the next walk
  and cleared it, where the trainer completes it at once; the drain now finishes the hero's animation as the trainer does.
  `GameScene.topWindow` returned the bottom window, so a left-over dialog hid a Stylus picker. And a ready hero waiting for a mob's
  animation took one more scheduler step on the next frame, so an armour swap ended half a turn late. `late-read-walk.replay`,
  `stylus-over-window.replay` and `armour-swap-landing.replay` join the corpus, 36 recordings.
- **A long ward bolt killed the run.** `WandOfWarding.fx` sets the bolt's speed past 10 cells, and the headless bolt has no destination,
  so a Wand of Warding zapped that far threw a null pointer out of the step. The headless bolt now ignores it, and `aimcheck` holds it.
- **A wand on a slot no longer spends gameplay RNG.** Under Wild Magic `Wand.buffedLvl` rolls its bonus, and `ItemSlot` reads it on the
  render thread every refresh, so the viewer spent gameplay values the trainer did not, at a frame-dependent point. The level read for
  display now rolls on `PRandom`, and the roll for a zap is unchanged. `observecheck` holds both.
- **A cursed zap leaked into the next run.** `CursedWand.ConeOfColors` is one shared object that keeps the cone of its last zap, and a
  `Wondrous` proc calls `effect` without aiming, so it read the previous run's cells and hit nothing. `MMC-VNK-XMH` played clean alone
  and diverged at step 914 after `GSZ-BTQ-YPJ` in one JVM, and a trainer env could record the same leak. A reset now clears it, with
  `RandomWand`'s held wand, through `CursedWand.forgetEffectAims`, which the game never calls. `clear-long` headless: 257 of 257.
- **Playback now compares the gameplay RNG on every step.** `ReplayPlayer` checked position, health, time and inventory, so a
  stream that had parted stayed invisible until something it moved showed up. It now holds `baseDraws` and `baseFingerprint` to the
  recording, armed where the recorder resets them, in `playbackcheck`, `viewcheck` and the viewer alike. The 33 committed recordings
  pass in the real viewer (269.6 s), 257 of 257 `clear-long` recordings pass headless, and a fingerprint altered by one fails it.
- **Recordings that left the trainer's rules at playback.** 22 of 257 `clear-long` recordings diverged headless, and 21 now
  reproduce. The trainer ages a dialog before answering it and `ReplayPlayer` did not, so the Upgrade button stayed disabled and
  the recorded choice was refused (12 runs). A pickup spends no time, so `Travel` kept a stale step cached by position and time
  where the trainer invalidates it every step, and the next `TRAVEL_ITEM` stood still (9 runs and 1 moved on from a menu). The
  player now does both, and `upgrade-menu.replay` and `pickup-travel.replay` join the corpus.
- **The viewer moved on before a shot landed.** A shot spends its turn in the missile's callback. The game's scheduler stops until
  then, but the viewer's kept stepping, so with the hero's clock ahead of game time, as after an armour swap, the hero read as ready
  with the shot in the air and the turn landed a step late. The drain now waits for it, through `Group.living`.
  `shot-after-armour.replay` joins the corpus.
- **Viewer gaps on real trained runs.** A thrown seed, a staff equipped from the pack, and magical sleep all played
  differently in the viewer. A seed aims without `usesTargeting`, so the viewer's live selector was missed; the
  viewer took a recorded `TARGETING` to mean no turn was owed even when nothing was aimed; and its rest guard ended
  a sleeping hero's run mid-recording. `GameScene.aimPending()` now answers both sides.
- **An empty staff could be thrown away.** Equipping a `MagesStaff` from the pack asked for a target because the item
  uses targeting, and the next step threw it. A staff from the pack now aims only if the game asked for an aim.
- **A policy answered menus with the wrong head.** In a dialog the option came from the slot head, sampled over item
  indices and untrained there, so 54 answers an episode were refused and the hero went back and forth over the upgrade
  dialog: 5,595 armour picks against 333 Upgrade scrolls read. In the item list the use, drop or cancel came from the
  action head, untrained there too. No-time steps went from 5% to 25% of every episode once the hero carried scrolls.
  A dialog's options are now the slot mask and the live head, and each sub-mode's action follows from the choice.
- **Brewing a Trinket Catalyst ended a training run.** Its recipe opens a window on a scene a worker does not have, so
  the first hero to carry one to a pot killed the run at generation 199. It is now brewable through the normal recipe:
  `aimcheck`'s `checkACatalystIsBrewable` brews one headless and requires the window to open, so a regression fails a
  gate rather than a run.
- **The viewer lost its clock on the Worn Key.** The support prompt saves the game, and a save rebases `Actor` time, so
  the first Goo kill played in the viewer diverged at the key: 1.0 against 266.0. `ReplayLauncher` marks the prompt
  seen. `goo-kill.replay`, a teacher run that kills Goo and reaches floor 6, joins the corpus, 30 recordings.
- **A swarm paid for fighting it in the open.** Every clone a Swarm splits off paid `reward.kill_reward`, though clones
  give no experience: 4.0 kills, about 600 points, per swarm-only fight, in the fight that killed the hero 74 times of
  147. `KILL` now pays only a kill that gave experience.
- **Floors were left a third unexplored.** After floor 1 the hero left 9-12 turns after seeing the stairs, at 63-76%
  explored, because a descent paid the same either way. Leaving a floor for the first time now pays
  `reward.floor_explored_reward` 600 times the share of its walkable cells seen. `F_FLOOR_EXPLORED` read
  `levelExplorePercent`, a score that drops to 0 at three missed rooms; it now carries that same share, so the
  policy can see how far along a floor it is.
- **Food ran out because it was wasted.** 86% of meals came before Hungry, wasting 116 of 300 points a ration, floor
  1 spent 123 of 165 rest turns above 75% health though health returns as fast on the move, and 89% of deaths were
  hungry or starving. `reward.eaten_early_penalty` now charges per point of food wasted, the teacher rests below 90%
  health with food in the pack, below 60% without, and a hungry teacher with no food explores rather than diving.
- **A hero that could not move was offered moves.** Roots and Charm refuse a move or an attack at no engine time, so
  the mask kept offering it until the episode stalled at -4500; 12 of 14 position stalls in 200 teacher episodes were
  Roots. A rooted hero is now offered no move, a charmed one no attack on its charmer. A Scroll of Lullaby read at low
  health also stalled: the sleep marks the hero as resting while paralysed, and `LevelPipeline` took that for a stuck
  rest. The hero sleeps to full, as in the game. The teacher no longer tries to eat a raw Blandfruit.
- **The hero walked past 80% of the loot it saw.** A pickup paid 0.5 and a turn costs 1, so a detour for an Upgrade
  scroll lost reward, `TRAVEL_EXPLORE` only heads for unknown cells, and `DescentBot` had no item logic. Food, Upgrade
  and Strength now pay `reward.pickup_food` 200 and `reward.pickup_power` 300, other potions and scrolls 75, gear 100,
  charged back if the hero drops the item so the pair nets nothing. New action `TRAVEL_ITEM` walks to the nearest seen
  item, picking up underfoot where enemies stopped the walk-on pickup, and the teacher takes it. Teacher over 200
  episodes: mean depth 2.57 to 3.08, level 2.47 to 3.46, armour upgrades 0.15 to 1.12, floor 5 or deeper 1 to 37.
  Headless boss kills crashed on the slain banner and the Worn Key support prompt; both are skipped without a scene,
  and a cursed wand's polymorph no longer needs the health indicator. `aimcheck` fires every wand, cursed and clean.
- **Nothing aimed ever fired.** Aiming offered only `CANCEL`: 2,006 aims, 2,006 cancels and no shot in 514 recordings.
  Three more faults sat behind that mask: `SPDEnv.step` cleared the aim listener before resolving it, so a bow fell
  through to `Item.throwAt` and a wand fizzled; a stand-in sprite never ran a missile or bolt callback; and a held
  `MagesStaff` was in no slot. The target head now names the 4 nearest visible enemies after the 8 adjacent cells, so
  a shot reaches past melee range, and target 0 holds fire. Adjacent aim targets stay in the head only so recordings
  made through `castAt` still play; a policy is never offered them. `DescentBot` shoots and labels the target head. The
  viewer resolves through its live `CellSelector`. Network shape changes, so old weights do not load.
  `huntress-bow.replay` and `mage-staff.replay` join the corpus, 28 recordings.
- **The viewer called `act()` again on an actor waiting for its own animation (`issues.md` 40).** `Actor.process`
  waits for the callback; `Actor.headlessStep` picks the next actor at once, so a mob mid-swing acted again every
  frame, 26,521 extra scheduler calls on one recording. Goo's second `act()` rolled a new `Random.Int` and pumped up
  instead of landing its hit, the viewer's HP read one hit high, and floor 5 recordings diverged 10 of 12. The drain
  now parks on every actor whose `act()` returned `false`, not only one that left `Actor.all()`, and when a parked
  callback lands it tests the hero before running the scheduler again, as `LevelPipeline` does: a hit that interrupts
  a hero still flagged ready from the last turn otherwise ran one scheduler step too far (`LLT-PTW-ZXR`, engine
  time 146.0 against 145.5). All 12 play clean in 147 s against 360 s, and 110 of the 111 floor-5 recordings on disk
  did. `goo-reselect.replay` and `seal-interrupt.replay` join the corpus, 26 recordings.
- **Headless knockback did nothing.** `Pushing` resolves through a sprite effect, and a stand-in sprite never updates
  one, so the callback of `WandOfBlastWave.throwChar`, `Guard` chains and `EtherealChains` never ran: an elastic
  hit left its target adjacent and a Guard never pulled the hero. Without a scene `Pushing.act` now runs the callback
  directly. Trained behaviour changes wherever these fire. `mobspritecheck` holds it, and `verify` now agrees with the
  viewer on `FQV-VQQ-RKR`, 2,815 draws at step 792 against the recording's 2,813. That recording took its floor-5
  steps in a world the real game never reaches, so it is cut to its 792 true steps and reads floor 4; the original
  is `out/evidence/FQV-VQQ-RKR.original-before-cut.dat`.

### Added
- **Recordings carry their last playback verdict.** A `playback=` header line holds `ok` or `diverged ...` with
  the step and reason; no line means never checked. `viewcheck` writes it as each recording finishes, the
  serial re-run deciding anything that failed under load, and `verify` writes a headless divergence but never
  `ok`, because reproducing headless is not the claim the viewer makes. `ReplayIO.stamp` changes that one line
  and keeps the file's recorded time. `replays` shows `[OK]`, `[DIV]` in red with the reason, or `[ ? ]`, counts
  them per group, and filters with `ok`, `diverged` and `unchecked`; the viewer's HUD names a recording that
  diverged. `replaycheck` holds it, 31 cases. The corpus is marked `ok`, 24 of 24.
- **Depth and playback filters list every copy of a seed.** The listing keeps one copy per seed and filtered
  those, so `depth 5 ok` showed 9 of 116. With `depth`, `ok`, `diverged` or `unchecked` set, every copy is its own
  numbered row, labelled with its run. The default view still shows one copy per seed.

### Changed
- **Training defaults to in-process workers, async collection, 48 x 2 here.** `worker.in_process` and
  `rl.async_collection` are true. Workers default to 2.4 per logical core with GPU inference, one per
  core with `rl.device=cpu`, capped at 125 MB each of the new `worker.in_process_heap` (6g); episodes
  default to 2; `--auto` uses the same rule. Idle machine, plain defaults: 43K turns/s steady, 39.7K
  over 30 minutes with warm-up, against 19K for 12 x 8 processes, depth 2.78 in the last sixth. Set
  both keys false for the old behaviour. An async run no longer reproduces from its seed, because
  weight pickup depends on timing; recordings still reproduce (`inprocesscheck`), and a crash in
  one worker now stops the whole trainer.
- **`train` and `throughputbench` alone carry the in-process JVM flags.** Gates keep tiered
  compilation and `worker.heap_max`, so the flip costs `verifyall` nothing.

### Fixed
- **Speed halved 25 minutes into a long in-process run, with pauses up to 30 s.** Once full collections
  passed `worker.gc_pause_ms`, HotSpot shrank the young generation to ~60 MB, so every episode was
  promoted and a full collection ran every 6 s: 42K -> 20K turns/s. `train` now fixes young at a third
  of the heap. Last 6 minutes of 30: 43,012 turns/s, longest generation after start-up 3.8 s.

### Fixed
- **Headless windows leaked until a long run choked.** A window is never hidden headless, so its
  blocker stayed in `PointerEvent`'s signal, its camera in `Camera.all`, and a superseded window in
  `GameScene.headlessPark`. 48 workers left 21,000 `WndQuest` every 8 minutes and the live heap rose
  ~30 MB a minute. `SPDEnv.step` now clears the pointer listeners and cameras with the key listeners,
  and `GameScene.show` drops the window it supersedes. Live heap between minutes 4 and 10: 1,308 ->
  1,313 MB, 21 -> 24 `WndQuest`. `resetcheck` holds all three: 51 windows stay parked without the fix,
  68 listeners and cameras survive without the clears.

### Fixed
- **The viewer waited 10 s for every actor that destroyed itself.** The dart-trap fix parked the drain
  on any `Actor.current` no longer in `Actor.all()`, but an actor that removes itself and returns `true`
  has nothing left to wait for; `Actor.process` moves on at once. Each such actor held the viewer for
  600 frames, so `NZB-DBC-ZYG`, a Huntress among a flock of sheep, crawled and `viewcheck` killed it
  as stalled at a different step per timeout (183, 184, 187), while `verify` reproduced all 569 steps.
  `Actor.waitingOnCallback()` records what `act()` returned and the drain parks only when it was
  `false`. The recording plays clean in 95 s and is in the corpus as `huntress-sheep.replay`.
  `viewcheck` also prints the last heartbeat when it reports a stall.

### Added
- **`throughputbench --engines N`, and kernel times on the inference leg.** `--kernels true` now reports
  the inference leg as well as the update leg. The env and collect legs print process cores and core time a
  turn, the number that decides whether a CPU change worked while the machine is in use.
- **`inprocesscheck`.** Trains one generation on two in-process workers and verifies every recording they
  wrote in a fresh game. Sharing `com.watabou` between workers fails it.
- **`throughputbench`.** Env-only, batched-inference and update throughput in one run, with an idle-CPU
  check before each leg and results appended to `out/evidence/throughputbench.csv`; round 0 warms the JIT
  and is left out of the median. `IsolatedLoader` is public so the bench can build isolated envs. The
  update leg packs its fixture grids at the 1.4% density real observations have; `--kernels true` prints
  GPU time by kernel (`spd.clprofile`, `KernelProfile`). `--env-inference batched` runs the env leg on
  batched GPU inference (`collect`), so collection can be measured without the trainer.
- **`rl.async_collection`.** `AsyncCollection` keeps a generation of jobs queued past the
  one being awaited and hands each worker the newest published weights between its own episodes, so no
  worker waits for a generation's slowest episode. `SyncCollection` keeps the old path; both behind
  `GenerationSource`. `asynccheck` holds ordering, staleness and queue-ahead with a fake
  `JobRunner`. Measured on the progress-bar clock (the per-generation wall under-counted async runs, see
  Fixed): in-process 96 x 1 async 15,035/13,964 against process 12 x 8 sync 12,060/11,993 turns/s, ABAB
  with a game in front. Depth at equal turns over 40 generations: 2.898 async vs 2.876 sync.
- **In-process workers (`worker.in_process`).** Each worker is a thread in the trainer with its own
  `IsolatedLoader`, so its game statics are its own; it speaks the same protocol over `java.nio` pipes.
  `com.badlogic.*`, `org.lwjgl.*` and `superintelligence.shared.*` stay shared, so gdx natives load once;
  `ThreadRouted` proxies every `Gdx` service per thread, which a seed-text race between envs needed (one
  env read another's preferences). 24 envs in one JVM replay transcripts identical to a lone env.
- **Batched GPU inference for in-process workers** (`BatchedInference`, `RemoteNetwork`,
  `InferenceBroker`): envs submit packed grids, pipelines on the GPU run the encoder, one LSTM step and the
  heads for whatever is pending, and per-env LSTM state stays with the server. Matches the CPU network to
  2e-7 (`gpucheck` case 5). New kernels: a 64-lane reduction for the trunk and the LSTM gates, and a first
  convolution that reads packed bits and computes 8 channels a thread. 48 envs: 43,500 forwards/s.
- **`sparsecheck`.** The observation encoder lists the cells it writes; clearing and packing touch only
  those. Over 1,126 steps every nonzero cell is listed and the sparse pack equals the full one.

- **The update runs on the GPU (`rl.device`, default `auto`).** OpenCL through LWJGL 3.3.3, the binding
  stack the viewer already ships; `rl.device=gpu` fails without a device, `cpu` is the old path. Each
  minibatch is laid out timestep-major (`row = t * chunks + chunk`, short chunks zero-padded): packed
  grids are unpacked on the device, the conv, reduce and trunk layers run batched over every row, the LSTM
  runs batched over the chunks one timestep at a time, and the four heads run as one matrix. Only the
  logits come back; `PPO.lossStep`, the same code the CPU path runs, turns them into logit gradients,
  and the backward pass runs on the device. Adam, clipping and checkpoints stay on the CPU, so a
  checkpoint is the same file either way. `gpucheck`: the GPU gradient matches the CPU one to 5e-8 of
  its norm at 10x10 and 48x48, and dropping one factor of the forget-gate derivative fails it at 4e-3.
  Measured on an RX 6900 XT (`out/evidence/gpu-ab-*`, 12 generations from `floor-teach03` generation
  150, 6 workers x 7 episodes): PPO update 10.56 -> 4.73 s a generation, depth 2.92 / 2.93, entropy
  0.456 on both.
- **Parameters, gradients and Adam state stay on the GPU for a whole update** (`ClParameters`): one
  upload before the first minibatch, one download after the last, and the norm, clip and Adam step run
  on the device. Per minibatch the CPU spent 2.4 ms in Adam, 0.9 ms in the norm and clip and ~4 ms moving
  4.4 MB each way. `gpucheck` now also compares the parameters after the step: 4e-5 of the step's length;
  dropping Adam's first-moment bias correction fails it at 0.9. 0.186 -> 0.126 ms/sample.

- **`rl.teacher_floor` (0.3): the imitation weight stops decaying there.** Decayed to zero over 300
  generations (`long-teach30`), depth followed the weight down: 2.78 at 0.3, 2.63 at 0.08, 2.43 at 0.02,
  2.17 at 0.001, with entropy 0.58 -> 1.35 and turns 636 -> 980. Held at 0.3 from the start
  (`const-teach03`), it stayed 2.74-2.83 over generations 60-149 with entropy falling to 0.46. Capped at
  `rl.teacher_weight`, so 0 still turns the teacher off. `teachercheck` holds the schedule; with the floor
  removed it reads 0.00098 at generation 300. On the defaults (`floor-teach03`, 150 generations): 2.82
  over generations 50-149, 2.90-2.92 over 120-149, entropy 0.79 -> 0.36.
- **`train --auto` and `autotune`.** Probe RAM (`/proc/meminfo` MemAvailable, else the OS bean) and CPU
  (timed PPO update at 1, 2, 4 .. cores threads), then set `--workers` and `--update-threads` unless given.
  This machine: 20 cores, 16.4 GB free -> 7 workers, 4 update threads (1.28 ms/sample at 4, 1.26 at 8).
  `configcheck` cases 18-21.
- **`train --hours <h>`.** Stops after the generation that crosses the budget and checkpoints it.
  Smoke: `--generations 50 --hours 0.01` stopped and saved at 47.
- **`train.sh`**, the Linux launcher: finds a JDK, always `--auto`, logs to `out/evidence/<name>.log`.

### Fixed
- **Every `ResourceStats` sample spent ~1.3 s in `getProcessCpuLoad()`** (Windows, 96 in-process
  workers), after taking its timestamp and on the trainer thread, several times a generation; nothing
  read the value. Removed. Per-generation wall now sums to elapsed time (37 s vs 36 s; it was 139 s vs
  181 s for async, which made earlier async and oversubscription comparisons wrong).
- **In-process workers leaked an inference slot on every policy push** (review): `Worker.readParams` rebuilt
  its `RemoteNetwork`, which opened a new slot each time, so after k generations the server counted
  (k+1) x the envs and batches never filled, ending every step on the gather timeout. The slot now
  survives the rebuild; `gpucheck` case 5 asserts a rebuild keeps the slot count. Every in-process
  throughput figure in this file before this entry was measured with the leak.
- **In-process failures hung instead of failing**: a worker thread that died left the trainer's write end
  blocking on a full pipe (its read end is now closed), and an `Error` in batched inference left envs
  parked (any `Throwable` now completes the batch with the failure).
- `gpucheck`'s GPU-faster-than-CPU case warns instead of failing, so a slow first GPU does not fail `gates`.
- Process workers no longer route `Gdx` services through reflective proxies; `ThreadRouted` is enabled only
  when in-process workers launch. Inference engines upload parameters only, not Adam's moments. In-process
  workers report their own thread's CPU, not the JVM's. `--classpath`/`--java-home` with
  `worker.in_process` are refused rather than ignored. `--auto` times the CPU update its thread sweep
  is about again.

### Changed
- **`worker.in_process=true` drops tiered compilation in the trainer JVM.** With each worker compiling its own
  copy of the game, tier-3 profiled code cost more than it earned; compilers used only 0.45 of 17 cores, and
  lowering compile thresholds made it worse (541 us), so the cost is the volume of code, not warm-up.
  `-XX:-TieredCompilation`, 48 envs, env-only, last round: 55-59K -> ~118K turns/s, 314 -> 139 us of
  core time a turn, against 125 us at 12 envs. 48 x 2 async training with the machine in use: ~30K ->
  ~34K turns/s, with depth at equal turns 2.62 against 2.59. Process workers and gates keep tiered
  compilation. Evidence: `out/evidence/env48nt.log`, `out/evidence/nt-train.log`.

### Fixed
- **Headless windows no longer pile up key listeners.** Every refused exit from floor 1 builds a `WndMessage`
  whose `Window` adds a key listener nobody removes, since a headless window is never hidden. The list grew
  for the life of a worker and each add scanned it: 7.1% of env CPU, plus the retained windows. `SPDEnv.step`
  clears the listeners; no game logic changes. `resetcheck` case 10 holds it.
- **48 in-process workers no longer switch the JIT off (`worker.code_cache`, default 2g).** Each worker compiles
  its own copy of the game, which filled the 240 MB default code cache and made HotSpot disable the
  compiler for the rest of the run, 92 s into the collect bench and 210 s into training. Every earlier
  48-env result ran that way. With 2 GB the warning is gone over 6.5 minutes and workers fall from ~280 to 207
  us of core time a turn at 30.4K turns/s, with the machine in use and training at below-normal priority.
  Evidence: `out/evidence/cc-train2.log`.

### Changed
- **Sample rate backs off to the update cap.** At 48 x 2, 33% of sampled steps were packed and shipped
  only for the reservoir to drop them at `rl.max_samples_per_generation` (4,123 of 12,480 a generation).
  The trainer now scales the rate by capacity over chunks offered and recovers when a generation runs under
  the cap, so drops fall to 179-680 a generation with the same 8,192-sample update. Defaults sized below
  the cap are unchanged. No game RNG is touched. `samplercheck` case 9 holds it.
- **Training opts out of Windows power throttling (`worker.high_qos`, default true).** Windows held a
  background JVM to ~7.4 of 20 logical CPUs however many threads it had, which read as a scaling collapse.
  `ProcessQos` calls `SetProcessInformation( ProcessPowerThrottling )` in the trainer, in worker
  processes and in `throughputbench`; it changes only these processes, no system setting. Env leg, 12
  envs, ABAB with a game running: 19,205/13,127 -> 82,234/77,729 turns/s. Training then competes with
  a foreground game for the fast cores; set the key false to yield them. `qoscheck` holds it.
- **`TransitionCodec` converts float arrays in bulk.** One `writeFloat` per value was ~9% of training
  samples; the bytes on the wire are unchanged. `gaecheck` round-trips it; little-endian fails it.
- **Unsaved headless saves live in memory (`MemorySaves`).** With saving disabled the game still wrote
  every level and run save to a scratch directory, gzip plus write plus rename, and threads blocked in
  Windows file I/O (machine 42% busy, 8-12% kernel time at 20 envs). Save paths now resolve to a
  per-env in-memory `FileHandle`. Observation hash identical over 3,490 steps; `resetcheck` case 9.
  Env leg, 20 envs: 11.4K -> 14.5K turns/s.
- **`throughputbench` env rounds are time-bounded (`--seconds`, replacing `--episodes`).** A fixed episode
  count per env made each round wait for the slowest env, which mimicked a scaling collapse.
- **The encoder no longer clears and copies whole buffers each step.** Edge strength is written into its
  plane through `put` (which skips zeros and records touched cells) instead of a 2,304-float buffer that
  was filled, scanned and copied; the inventory features are cleared only up to the larger of this and
  the last step's slot count, not all 96 x 14. `Arrays.fill` was 20% of env-leg samples. Observation hash
  identical over 3,490 steps; `sparsecheck` passes; warm single-thread ABAB 62.7/35.8/53.7 ->
  44.8/31.3/26.9 us a step (Windows thread CPU time is coarse).
- **The observation window skips cells the hero has never seen or mapped** before writing them (they write
  nothing and have no edge strength), and its sampling offsets are computed once. Random play on 6 seeds
  x 2 heroes, 3,490 steps: observation hash identical (`out/evidence/ObsHash.java`), env step CPU warm,
  single thread, ABAB 53.7/58.2 -> 44.8/44.8 us.
- **`Travel` caches each travel action's step per decision too.** The mask computed `TRAVEL_STAIRS` and
  `TRAVEL_EXPLORE` (a frontier scan and two path searches) and the executed action computed its own again
  on the same state. The explore target's commit side effect is replayed from the cached outcome, so
  `committed` evolves exactly as before. `travelcheck` case 5 also compares both cached steps with fresh
  ones; `viewcheck` 23 recordings clean. Env leg ABAB at 48 envs with a game running in front:
  13.5K/16.2K -> 24.7K/17.7K.
- **`RemoteNetwork` no longer carries a CPU network.** It implemented the collector's view by extending
  `Network`, so every in-process env held 1.4M parameters, their gradients and Adam moments it never used,
  and parsed a 5.6 MB weight blob on every push. `EpisodeCollector` now takes a `PolicyNetwork` interface
  (`Network` implements it); a worker skips the weight bytes for a remote network. Heap per env measured
  after GC: 30.1 MB -> 10 KB, about 1.4 GB at 48 envs.
- **Batched inference dispatches after 50 us, not 2 ms.** With 48 envs the gather loop always ran to its
  2 ms cap (some env is always stepping), so every forward waited 2 ms; it also yields instead of spinning.
  `throughputbench --env-inference batched`, 48 envs: 12,677 -> 17,698 turns/s.
- **A worker keeps its network across policy pushes** when the pushed configuration is byte-identical,
  instead of building and randomly initialising 1.4M parameters that `readWeights` then overwrites. Every
  episode reseeds the policy RNG, so episodes are unchanged.
- **`Travel` caches the walkable and pass-through maps per decision.** The action mask (twice per travel
  action), the teacher and the executed travel step all rebuilt them from the whole level; `walkable` was
  23% of in-process training samples. Invalidated by `SPDEnv.refreshMasks` and guarded by level, hero cell
  and game time; callers get copies. `travelcheck` case 5 compares against a fresh build at every
  decision; `viewcheck` 23 recordings clean.
- **The whole GPU update is enqueued at once.** `GpuMinibatch.begin` uploads the buffer once (packed
  grids, extras, chunk-start LSTM state, per-row loss inputs and masks, staged in parallel); each
  minibatch gathers its rows on the device through a row map, the PPO loss, imitation, entropy and value
  terms run as `ppo_loss`, the clip scale is computed on the device (`grad_scale`, `adam_scaled`), and
  `end` reads the per-minibatch stats once. No host round trip inside an update.
- **New kernels, measured per 128-row minibatch at real grid density** (RX 6900 XT, 2,048 samples x 4 epochs:
  GPU time 557 -> 94 ms; the old kernels were dense, so their 557 does not depend on density): a tiled split-K GEMM (`gemm`) for the trunk, the reduce layer (via
  `im2col`/`col2im` in a transposed layout), the LSTM input projection, weight grads and the heads; first
  convolution forward and weight grad read packed bits a row at a time and add float4 rows only for set
  bits; the LSTM time loop runs in one launch per direction (`lstm_forward_fused`, `lstm_backward_fused`).
  Launches per minibatch 121 -> 58. Update 84 -> 15.8 us per sample-pass (5.3x).
- `gpucheck` has 6 cases: a 48x48 case with teacher and demonstration rows, 11-step chunks (padded rows)
  and 2 epochs of 4 minibatches covers the device loss and the row map.
- **Env hot paths** (profiled on in-process collection): `Travel` builds the harmful-cell mask once per
  walkability pass instead of scanning every blob for every cell, and stops rebuilding the walkable grid to
  read one cell; `StairPotential` compares the map to a copy instead of hashing it twice a step;
  `Transition.packGrid` skips zero runs.
- **`Conv2D.forward` scatters only the nonzero inputs and no longer builds an im2col buffer.** A worker
  spent 60% of its time in `im2col` (JFR, `out/evidence/jfr3`): the trained policy's grids are 1.4%
  nonzero and the buffer is 352 x 529 floats a step. Each nonzero cell is scattered into the output
  windows it reaches, rows in order, so every output still sums its terms in patch-row order and the
  result is bit-identical; long zero runs are skipped with `Arrays.mismatch` when the previous call was
  under 10% dense. `gradcheck` compares it bit for bit with the dense im2col order on 3 shapes, and
  swapping the kernel loops fails it by one ulp. `Network.forward` keeps a reference to the grid instead
  of copying 200 KB per step (5.8% of a worker). Trained-policy forward pass: 0.46 -> 0.28 ms
  (conv 0.215 -> 0.048, reduce 0.142 -> 0.134).
- **Throughput on an RX 6900 XT + i5-14600KF**, 12 generations from `floor-teach03` generation 150,
  turns trained per second of wall clock: CPU update, 6 workers x 7 episodes **2,197**; GPU update
  4,223; GPU with 12 workers x 4 **7,114** (3.24x; collection 3.53 s, update 3.02 s a generation). 16
  workers x 3 was slower (5,473): the extra workers land on hyperthreads and E-cores and starve the
  update thread. `out/evidence/gpu-*`.
- **`rl.teacher_half_life` 10 -> 30.** Three fresh 100-generation runs, same settings otherwise: half-life 10
  peaked at depth 2.47 by generation 30 and averaged 2.26 over generations 50-99 with entropy climbing to
  1.34; `rl.entropy_coefficient` 0.003 did not stop the climb (2.34, entropy 1.27); half-life 30 averaged
  2.72 over 50-99, above `DescentBot`'s 2.56, with entropy 0.55-0.75 and 5 replays ending on floor 5.
  Generations 90-99 eased to 2.56 as the weight fell to 0.125. `out/evidence/fresh-1023-{explorefix,ent003,teach30}.csv`.
- **`DescentBot` survives longer.** Rests to full HP instead of 75%, waits up to two turns for a hunting mob
  two tiles away so it strikes first, drinks below a third of HP in a fight (known Healing, then a filled
  Waterskin, then any unknown potion - nothing the player could not know), and stops resting while hungry
  with no food, which only starved it. `BotStats`, 200 episodes over five classes: mean depth 2.18 -> 2.38,
  deaths 178 -> 167, starving deaths ~50 -> 14, floor 4 reached 1 -> 6. Rest-to-full alone measured 2.14;
  with the rest 2.38 against 2.27 without it. `out/evidence/botstats-200-*.txt`.
- **`DescentBot` uses what it finds.** Reads unknown scrolls and Upgrade scrolls (upgrading worn armour,
  else the weapon), drinks a known Strength potion, equips armour of a higher tier it has the strength for,
  and explores a floor before descending unless hungry. With the travel and picker fixes below, `BotStats`
  200 episodes: mean depth 2.38 -> 2.56, floor 4+ reached 6 -> 27, stalls 33 -> 3. Upgrades alone 2.44;
  stairs-first with the fixes 2.55 (floor 4+ 17). The committed bot on the fixed env: 2.38, unchanged.
  `out/evidence/botstats-200-*.txt`.
- **`teachercheck`'s demonstration case reads the mean p(recorded action) over the demonstration**, not
  the first step's alone. The fixture is 40 live `DescentBot` steps, so the first-step reading moved with
  the bot: resting to full made 24 of the 40 steps REST and the first-step gain fell under 5x the drift.
  Mean: 0.092 -> 0.103 against 0.092 -> 0.093 at weight 0; fails with the taught weight set to 0.

### Fixed
- **Every recording diverged during a holiday.** `Holiday` reads the wall clock, and `Pasty` becomes a
  pumpkin pie from Oct 24-31, so `mage-mid.replay` (recorded Oct 22) diverged at step 36 on Oct 29 in
  `verify`, `playbackcheck` and the trainer alike: `USE/0 in SLOT: hp is 12, recording says 9`.
  `RunState.clearRunStatics` now pins `Holiday.NONE` (new `Holiday.pin`), which the env and
  `ReplayPlayer` both call. `resetcheck` case 8: red without the pin, green with it.
- **Re-entering a floor paid EXPLORE for every cell already seen on it.** `ObservationEncoder` counted a
  floor change as a fresh floor and returned its whole visited count, so climbing back up paid +22.6 and
  re-descending +2.8 on a typical floor 1/2. `fresh-1023-to100` learned it: 99 of 227 replays ascend, 476
  ascents in all, 127 in one run (16 of 103 at generation 29). The encoder now remembers each floor's
  explored count for the episode and pays only cells new to it. `rewardcheck`'s ping-pong case bounds each
  floor's EXPLORE by its seen cells: red without the fix (11.85 on depth 2 against 3.95), green with it.
  Retrained fresh (`fresh-1023-explorefix`, same settings, 100 generations): depth by decade peaks 2.47 and
  ends 2.34 against 2.49 / 2.35, and ascents are unchanged, 98 of 257 replays and 386 in all. The leak was
  not what drove them: a round trip now costs about -5, and the trace (`out/evidence/clf-zqs-fhq-fulltrace.txt`)
  shows random steps beside the entrance on arrival walking back onto it, then `TRAVEL_STAIRS` from the
  exit next door. Entropy rose 0.92 -> 1.34 over the run.
- **The reported clip fraction counted chunks, not steps.** `PPO` marked a 16-step chunk clipped when any one
  of its steps was. Clipped steps are now counted and divided by steps, serial and sharded, like the
  per-chunk entropy before it. `gaecheck` feeds two chunks with every other step at ratio 2: 1.0 before,
  0.5 after. `fresh-1023-explorefix` reads 0.55 falling to 0.30 per step, where `fresh-1023` read 0.69
  rising to 0.84 per chunk; KL 0.50 -> 0.036 in both.
- **Item pickers did nothing headless.** `GameScene.selectItem` returns without a selector when there is
  no scene, so every Upgrade, Identify, Remove Curse, Enchantment or other "choose an item" read was a no-op,
  and an unknown one was spent for nothing. The selector is now parked headless (`GameScene.answerableSelector()`
  finds it in both environments: parked, inventory pane or `WndBag`); the env enters `INVENTORY` with the
  worn items listed ahead of the backpack and the slot mask set to what the selector accepts, `USE` answers
  it and `CANCEL` answers null. `WndUpgrade` is answerable through `WindowBridge` (upgrade, back), and the
  headless game sizes the icons texture it needs. Engine side: `GameScene`, `InventoryPane.clearSelector`,
  `WndUpgrade.selectOption`. `dialogcheck` case 4. `mage-alt`, `mage-mid` and `warrior-mid` read such a
  scroll and recorded the no-op; re-recorded from their own actions, originals in
  `out/evidence/picker-rerecord/`.
- **An open dialog was offered the world's actions.** `settle()` switched to `MENU` (or `TARGETING`)
  without recomputing the masks, so `MENU_SELECT` was masked whenever the game raised a dialog: the policy
  could never legally answer one, and `DescentBot` cancelled every one. `dialogcheck` case 3.
- **Actors stopped under any open dialog.** The game's actor thread keeps running while a window is up;
  `settle()` now only hands over to `MENU` once the hero is ready, so a second `WndUpgrade` - offered at
  once and enabled when the hero finishes reading - can be answered. `ReplayPlayer` drains the same way.
- **Travel stalled on locked chests and NPCs.** A `TRAVEL_*` step onto a locked or crystal chest is an
  "open chest" without a key, and onto a visible NPC (the Ghost on the exit stairs) a free conversation;
  neither moves the hero or the clock, and the run ended `STALLED` 120 steps later. Travel and the
  frontier route around both; a hostile mob on the route is still attacked. Explore-first stalls 53 -> 3.
- **The viewer dismissed answerable windows.** `ReplayController` closed anything that was not a
  `WndOptions`, which includes `WndUpgrade` and the item bag.
- **Viewer/trainer divergences still open after the `WornDartTrap`, `HighGrass` and chasm-items fixes.**
  Same four shapes, ported where they were missing. Scene-less crashes: `PoisonDartTrap` in view now hits
  directly like `WornDartTrap`, `DisintegrationTrap` skips its death ray without a scene (both threw
  `NullPointerException` headless, `observecheck` reproduced each). Delayers nothing updates headless:
  mining beside a crystal and Wild Magic's `afterZap` run synchronously under `headlessGameplay()`, the
  crystals after `Dungeon.observe()` as in the viewer. Scene-only gameplay: `GameScene.afterObserve` and
  headless `GameScene.add` set mob `sprite.visible` from the field of view, so gameplay branching on it
  agrees; `ImpShopRoom.spawnShop` schedules the shopkeeper headless. Render-only draws to `PRandom`: Great
  Crab parry pitch, `Flow` and `Swiftness` particle counts. Arrival: `LevelPipeline` makes the Dried Rose
  ghost greet a new deepest floor, the one gameplay draw `GameScene.create` spent that the trainer did not.
  `observecheck` 23 cases; the dart, disintegration and visibility cases fail with their fix reverted.
  Open: `Wand.buffedLvl` draws gameplay `Random.Int(2)` under Wild Magic and the toolbar calls it on the
  render thread, so the viewer spends values the trainer does not at a frame-dependent point.
- **`--auto` held a 20-core machine at 4 update threads.** The probe timed 64 samples, 4 chunks, and an
  update shards one minibatch's chunks across threads, so 4 and 16 threads timed alike. It now times 4
  minibatches at the run's `minibatch_size` and `chunk_length` and tries thread counts up to the minibatch
  size, past which no shard gets work. `updatecost --samples 1024`: 1.14 ms/sample at 4, 0.81 at 8, 0.84
  at 16. This machine now picks 8 (0.87 against 1.16 at 4); the 4-core server still picks 4.
  `configcheck` case 21.
- **`--auto` rebuilt the same probe batch for every round and thread count.** It is now built once per
  probe, and a probe stops at two minibatches once four would pass 4096 samples. `autotune` wall time
  21.7 s -> 14.1 s at the defaults, 91 s -> 46 s at minibatch 16, chunk 32; same picks.
  `out/evidence/autotune-{0,2}-*.txt`.
- **`--update-threads` past `rl.minibatch_size` built threads that never ran.** Only the `--auto` probe
  stopped at the minibatch size; `PPO.threadCount` now does, for every path. `updatecost --samples 1024`
  at minibatch 8: 0.79-0.82 ms/sample at 16 requested threads, 0.80-0.82 before. `parallelcheck` case 5.
- **`--auto` timed only full-length chunks.** Real chunks end at episode tails, so a shard waits on its
  longest chunk; one probe chunk in four is now 1 to `chunk_length` steps. 8 threads: 4.6x over 1, against
  5.5x with full chunks; picks unchanged (8 at the defaults, 16 at minibatch 16, chunk 32). Probe 14.5-15.3 s
  against 14.1 s. `configcheck` case 22.
- **`--minibatch` reached the `--auto` probe only through a separate argument.** It now writes
  `hyper.minibatchSize` too, and `AutoTune.measure` reads every setting from `hyper`. `configcheck` case 23.
- **`--auto` timed a default PPO, not the run's.** `PpoHyperparameters.applyTo` now sets the PPO for both
  the trainer and the probe, and probe steps carry a teacher label at `rl.teacher_weight`. Demonstrations
  are not added: their steps skip the policy and value terms, and ragged chunks already cover their
  boundaries. Same load, interleaved: 1 thread 8.26 against 7.48 ms/sample, 8 threads 1.50 against 1.71;
  pick 8 both. `out/evidence/autotune-7-*.txt`.
- **Free memory read as unlimited on JDK 17+ and as MemFree on Linux.** `getFreeMemorySize` was looked
  up on the bean's internal class, which reflection may not call, so the pool sizing saw `Long.MAX_VALUE`;
  on Linux MemFree omits page cache (0.2 of 14.2 GB on the training server).
- **Concurrent `verify` processes overwrote each other's level files.** With saving off, every process
  on one `--out` shared `<out>/.nosave/game0/depth*.dat`. The sink is now a private scratch directory
  per process (`Scratch.dir( "nosave" )`). 64 recordings that diverged only under 16 parallel verifies
  on the default `--out` now all reproduce that way. `out/evidence/outdated-scan/concurrent-after.csv`.
- **A cursed wand's disguise crashed the trainer.** `HeroDisguise.fx` rolled its class only for a
  `HeroSprite`, so headless it stayed null (`Hero.name()` threw) and the trainer spent one gameplay draw
  fewer than the viewer. The roll no longer depends on the sprite. `observecheck` case 20.
- **Heaps dropped in play counted as unexplored headlessly.** `GameScene.add( Heap )` set
  `autoExplored` only with a scene, so `levelExplorePercent` (observation `F_FLOOR_EXPLORED`) differed
  from the viewer. Set headlessly for a heap on the live floor. `observecheck` case 21.
- **`USE` was offered for items whose action does nothing.** `SlotAction.resolveAction` returned the
  default action even when `Item.actions` lacked it: an empty Waterskin, a bag. Rogue episodes looped
  `USE` 291 times. Unavailable defaults now fall through, and the mask follows. `slotcheck` case 8.
- **The viewer played an unknown hero class as a Warrior.** `ReplayLauncher.startRun` refuses it;
  unused `ReplayPlayback.heroClass()` removed. `playbackcheck` case.
- **`viewcheck` wrote a `\r` progress frame every 200 ms into redirected logs.** JDK 22+ returns a
  `Console` even when not a terminal; the gate now asks `Console.isTerminal()`, and a redirected log
  gets one line per finished recording.
- Six recent recordings that diverged headlessly predate fixes: four verify on `7fad7d5e4^` (chasm
  items), two predate the `HighGrass.trample` fix. `out/evidence/outdated-scan/prechasm-verdicts.txt`.
- `RewardTerminalCheck` (607 lines) split; free-step cases in `RewardFreeStepCheck`.
- **The viewer rolled a burning char's first fire hit early.** `Burning.totalIncomingDMG` drew
  `nextHit` from the gameplay `Random` when it was 0, and only the rendered game asks for it
  (`StatusPane`, `HealthBar`, `CharHealthIndicator`, `BossHealthBar` via `Char.incomingDOT()`), so the
  viewer drew at frame time and the trainer in `Burning.act`. `seeds100-60/HPY-QJL-DPP` (issue 22,
  step 836) and `fresh-1022/RXN-FXT-XRB` diverged on it. The estimate uses the average hit until
  `act` has drawn one; both play to the end. Fixture `cleric-burning.replay`, corpus viewcheck 23 of 23.
- **The viewer settled a step while a mob's attack was still animating.** A disguised Mimic's surprise
  attack (`Mimic.interact`) lands in its attack-animation callback, which also spends the hero's turn;
  the hero's shorter operate animation finishes first, so the drain saw a ready hero and moved on. The
  trainer's stand-ins fire both callbacks inside the step. `fresh-1022` `PTJ-VRT-KHR`, `JUZ-UAQ-GCH`,
  `FUE-XLT-OVJ` and `LFJ-HPG-RFV` diverged on it (hero hp 5 higher than recorded the step a Mimic was
  revealed). The drain now holds a ready hero while any mob has a non-looping animation in flight
  (`MovieClip.animationInFlight`), up to 600 frames; all four play to the end. Corpus viewcheck 21 of 21.
- **`viewcheck` failed slow recordings as stuck.** The child budget was a fixed 300 s, which
  `SZZ-PPW-YGF` (542 steps, 11,854 frames, 187 s alone), `MSR-XCX-JWZ` and `PBC-UFZ-RLA` passed at 20
  children. Children now print `spd.heartbeat`, and the gate kills one only after
  `-PviewcheckStallSeconds` (120) without a new step. Forced to 2 s it kills the child, as it should.
- **Items that fell down a chasm vanished in the trainer.** `Level.drop` on a chasm cell and
  `PitfallTrap` queue items in `Dungeon.droppedItems` for the depth below; `GameScene.create` places
  them on arrival (`randomRespawnCell`, then drop, shatter, plant or burst). The headless pipeline has
  no `GameScene`, so the trainer's floor lacked them and the viewer spent the placement draws the
  trainer never did: `fresh-1022` `SSW-ZVA-GRB` (+32 base draws at step 158) and `DSD-FKG-MLX` (+15 at
  181). `LevelPipeline.placeDroppedItems` runs the same block after every transition and fall; headless
  now draws 467 and 518 there, as the viewer does. `transitioncheck` case 15, red without the call.
  Recordings made before this with a chasm drop no longer verify.
- **A run that failed before its first generation overwrote the checkpoint with untrained weights.**
  `RunCheckpoints.lastSaved` started at -1, so `saveOnExit` wrote generation 0 over `--save` even when
  nothing trained; a bad `-Demos` path replaced `seeds100-60`'s generation-61 weights that way. It
  starts at 0 now. `checkpointcheck` case 11, red at -1.
- **`train.ps1 -Demos` resolved a relative path against the repository root**, not where it was
  typed, because the script changes directory first. It is resolved before, and a missing path
  stops the script before anything starts.
- **`viewcheck` saw no trainer recordings.** It listed only `*.replay`; the trainer writes `*.dat`. It
  reads both, and its continue-on-divergence diagnostic falls back to the committed
  `test-replays/*death-last*` fixture when `-PspdReplayDir` points elsewhere, instead of failing.
- **The teacher carried one episode's search map and HP into the next.** A worker reuses one
  `DescentBot` for every episode of a generation, and its `searched` cells (keyed by depth only) and
  `lastHp` were never cleared, so episode B's labels on depth 1 skipped walls searched on another
  seed's map. `EpisodeCollector.run` now calls `DescentBot.reset()` after `env.reset`.
  `teachercheck` case 4, mutation-tested.
- **The viewer played on while a dart was still in the air.** An actor that removes itself and returns
  `false` (`WornDartTrap`'s, `Pushing`) holds `Actor.current` until its animation callback calls
  `next()`; `Actor.process` waits for that, `Actor.headlessStep` re-selects the next actor at once.
  Headless the callback fires synchronously, so only the rendered viewer differed: `seeds100-60`
  recording `CIQ-FBS-DKV` diverged at step 151, hp 15 against 11, the dart's 4 damage landing a step
  late. `ReplayPlayer`'s drain now yields frames while such an actor holds the scheduler (capped at 600
  frames). New corpus fixture `duelist-dart-trap.replay` (its first 160 steps, ending `DEMONSTRATION`);
  viewcheck 21 of 21 in 47.8s, and with the yield disabled the fixture diverges at step 151.
- **A PPO update longer than the stall timeout killed the run as a worker stall.** The watchdog counted
  the trainer's own update as worker silence. Demonstrations add ~50s per update (79.5s against 30.2s
  on 1,113 samples); at 6-12 workers the update passed 180s and `teach-demo-51` exited 3 three times
  before generation 32, every worker idle on stdin and the trainer in `PPO.oneChunk` (jstack,
  `out/evidence/hang-repro3.jstack.*`). `TrainerWorkers.whileBusy` pauses the watchdog for the update.
  `pushcheck` case 7, mutation-tested.
- **A thrown item cost what the trainer charged, not what the game charges.** `Item.throwAt` (trainer
  and viewer, via `SlotAction.castAt`) read `castDelay` after `onThrow`; `Item.cast` reads it before. A
  first Shuriken cost 1.2 turns instead of 0, and a MissileWeapon that killed its target was charged
  the no-target delay. It also skipped Improvised Projectiles' blind, Lethal Momentum's free turn,
  `curUser`, and the empty-cell order (spend before `onThrow`). Now mirrors `cast` minus sprite and
  sound. `actioncheck` case 5, mutation-tested; corpus viewcheck 20 of 20.
- **A mob added with a delay acted a turn early in the trainer.** `GameScene.add( Mob, float )`'s
  scene-less branch called `Actor.add( mob )` and dropped `delay`; the rendered game calls
  `Actor.addDelayed`. A Swarm clone (`SPLIT_DELAY`) therefore moved and attacked in the turn it split.
  `teach-demo-31/WMB-PGL-MXP` (Duelist, depth 3) diverged in the viewer at step 127, hp 16 against 14:
  both sides placed the clone on 326, headless moved it to 288 at t=16, viewer acted it at t=17.
  RNG draw counts matched through step 125 and parted at 126 (747 vs 734). Now `Actor.addDelayed`;
  headless draws 734 there, as the viewer does. Recordings made before this with a delayed spawn
  (Swarm, DemonSpawner, Wraith, traps, WandOfLivingEarth, ...) no longer verify. `mobspritecheck`
  case 5, mutation-tested; corpus viewcheck 20 of 20.
- **A quickslot target from the floor left behind crashed the trainer.** `QuickSlotButton.lastTarget`
  is UI state the rendered game drops on its next toolbar refresh, once the target is no longer an
  actor. Headless has no toolbar, so after an ascent from depth 4 to 3 `Hero.checkVisibleMobs` read
  `fieldOfView[1527]` on a 1292-cell floor. `LevelPipeline` now drops it after every switch, by the
  same test. Found by goexplore on DEMO-3 at step 273; reproduces from a fresh start and is gone after
  the fix. `transitioncheck` 14, red without it. Evidence `out/evidence/goexplore-crash.txt`.
- **Twenty-six render-only draws spent the gameplay RNG, the same trap as the camera shake.**
  `InterlevelScene.update` drew `Random.Float(false)` - the base generator - twice per frame for
  the whole of a chasm fall, so any recording with a fall parted from the viewer at a frame-rate
  dependent step. The same shape in `CavesLevel.Vein` and `HallsLevel.Stream` (per frame, every
  caves and halls floor), `CityLevel.SmokeParticle`, `CavesBossLevel.PylonEnergy`'s sparks,
  `GooSprite`'s particles, `MagesStaff.StaffParticle.shuffleXY` and every `staffFx` override
  (`Wand.staffFx` was moved in 0.9 and its eight overrides were not), `MobSprite.fall`,
  `MonkSprite`/`SeniorSprite.attack`, `RipperSprite`, `SheepSprite`, `VaultBossElementalSprite`
  and `PowerOfMany.LightAllySprite`. All draw from `PRandom` now; the trainer never ran any of them,
  so no recording changes.
- **A death or a stall forfeits the turns it did not live.** `reward.turn_cost` charges every turn
  alive, so a run that could not descend scored best by dying at once - which is what `depth_only`
  learned. The episode's remaining floor budget is now charged at `turn_cost` on `DEATH` and
  `STALLED`, so an early death costs what a late one does (`-4635.26` after 8 turns against
  `-4598.12` after 103 on the gate's fixture; `-3143.26` against `-3201.12` without it).
- **A priced ending is terminal to the learner.** `EpisodeCollector` marked only `DEATH` and
  `VICTORY` terminal, so GAE added the critic's guess at a future on top of the -4500 stall and
  the -2000 turn limit - with a value baseline near -3000 that made both cost far more than a
  death, the same "dying is the cheap way out" from the other side. `endedNaturally` still
  reports the mix; the learner sees every ending as an end.
- **Trampling high grass in view re-observes in the trainer too** (`issues.md` 21).
  `HighGrass.trample` called `Dungeon.observe()` only inside `scene() instanceof GameScene`, so the
  trainer's next passive search used the field of view from before the step and skipped rolls for
  secret cells the viewer rolled for. `ZRD-CVK-QYT` parted there at step 627, one draw apart.
  `Levitation.detach` gated its `occupyCell` the same way. Both now also run under
  `GameScene.headlessGameplay()`, as `Level.drop` does. Recordings made before this can diverge
  headlessly wherever the hero trampled grass in view.
- `SPDEnv.settle`'s actor-step guard dropped `terminate()`'s price, the third sibling of the fault
  fixed twice already. The guard is unreachable today (every loop path breaks), so this is hygiene.

### Added
- **Catalogue views.** `replays` and the `replay-viewer.bat` prompt take sort, filter and collapse
  commands (`CatalogView`, `CatalogLayout`): `sort <score|depth|turns|steps|recorded|gen|name|hero>
  [asc|desc]`, `only <group>` (exact id, else prefix: `only floor` is floor-1, floor-2...),
  `hide`/`show`, `collapse`/`expand <group|all>`, `hero`, `depth n-m`, `score min..max`, `gen`,
  `since`, `find`, `watchable`/`broken`/`dupes`, `flat`, `top n`, `order <name|newest|best|size>`,
  `reset`. Every section header carries a summary (count, best, deepest, newest, id); a collapsed one
  is that line alone and takes no numbers. The prompt keeps its view in `out/catalog-view.txt`, so
  `--select` numbers what was printed and the next session opens on the same view. `--list` takes the
  same commands as flags. `replaycheck` 28 cases, two of them seen red against a substring group match
  and a flipped sort.
- `train.min_active_seeds` (`SPD_TRAIN_MIN_ACTIVE_SEEDS`, default 1): fewest locked seeds the schedule
  trains on. The schedule held 1 seed until a floor past 5, so `teach-demo-51` spent 90% of 800
  episodes in one dungeon. `seedcheck` case 6, mutation-tested.
- **Go-Explore demonstrations.** `goexplore <out-dir> <iterations> <seed...>` keeps an archive of
  (depth, cell/3) states with the shortest action prefix reaching each, returns to one by replaying
  its prefix from the seed, explores 60 steps with `DescentBot` plus 25% random moves, and writes each
  seed's deepest trajectory as a recording. 6 of 6 seeds reach depth 3-5 at 200 iterations in 48s;
  all six verify headlessly and play clean in the real viewer. `./train.ps1 -Demos <dir>` replays them
  every generation into flagged transitions that carry only the imitation term (`rl.demo_weight`, 1.0),
  no PPO or value loss. `teachercheck` 3: a 40-step demonstration comes back one labelled transition
  per step and moves p(recorded) 0.0600 -> 0.0662 against 0.0606 at weight 0 (red with the term
  removed). Short cycle with 6 demos runs; entropy falls to 0.17 and depth stays 1 in 3 generations.
- Travel paths no longer cross any transition but the downstairs: goexplore's DEMO-3 explored over the
  upstairs on depth 4 and climbed. `travelcheck` 4, red without it. Recordings that use TRAVEL actions
  replay under the current travel rules, so a change to them voids older ones; the corpus has none.
- **Scripted teacher and imitation loss (kickstarting).** `policy.DescentBot` attacks what is
  adjacent, leaves harmful gas, eats when hungry, rests below 75% HP, takes seen stairs, explores,
  and searches walls that border unseen cells. Workers label each step with its choice on the live
  head (`Transition.teacherIndex`, carried on the wire); `PPO` adds
  `rl.teacher_weight * (p - onehot(teacher))`, halved every `rl.teacher_half_life` (10) generations,
  so the student imitates on its own states and the imitation fades without vanishing (Wolczyk et al.
  2024: BC retention against forgetting). Measured: the bot alone descends 9 floors over 6 seeds,
  deepest 4. `teachercheck`, gate 36: bot descends, and one zero-advantage update moves p(teacher)
  0.049 -> 0.082 against 0.049 -> 0.043 at weight 0 (red with the gradient deleted). Six trainer
  recordings with 420 travel steps play clean in the real viewer.
- Travel avoids visible harmful gas plus one cell around it, remembers gas it saw for 30 turns, and
  keeps its explore target until reached. All three were found by the bot dying in a toxic gas room
  and pacing between two frontier cells; memory and commitment change only in `ActionMapper.apply`,
  so the mask and the viewer see the same state.
- **`TRAVEL_STAIRS` and `TRAVEL_EXPLORE` actions.** One step along a path over cells the hero has
  seen: to the downstairs once seen, or to the nearest seen cell that borders unseen ones. A click on
  a far tile, one turn at a time, so every step is still a recorded decision. Fight-else-travel
  descends 6 of 6 seeds in 38-144 steps; a random walk reached floor 2 in 0.1% of episodes.
  `travelcheck`, gate 35: stairs masked until seen (red when every cell counts as seen), every
  explore step accepted onto a seen cell, travel descends. Three trainer recordings with 127 travel
  steps play clean in the real viewer. Action head grows by 2, so older checkpoints do not load.
- `gradcheck` accepts a parameter when either step size (1e-3 or 1e-4) agrees: the action head's
  new size moved one conv weight onto a ReLU kink, 0.107 against 0.045 at 1e-3 and 0.049 at 1e-4.
  Still red on a gradient scaled by 1.5 (119 of 136).
- **`VISIT` reward: 1.5 per cell the hero first stands on, per floor** (`reward.visit_reward`). Episodic
  count bonus, after E3B and NovelD; seeing a tile paid 0.05, so walking somewhere new paid nothing
  next to the 1.0 a turn costs. `rewardcheck` 48: waiting pays once, pacing two cells pays twice
  (red when every step pays), and 600 cells (900) stay under a descent (1800).
- **`renderdrawcheck`**, gate 34: reads the compiled classes of `core` and `SPD-classes` and fails on
  any presentation method (`Gizmo`, `Emitter.Factory`, `staffFx`) that calls a gameplay `Random`
  draw outside a pushed generator. Found 23 sites by source scan and 3 more (anonymous classes) by
  bytecode; 13 remaining are allow-listed with a reason, and a stale entry fails the gate.
  Mutation-tested on `InterlevelScene` and `WandOfWarding`.
- `rewardcheck` 46 cases: an early death is not cheaper than a late one; a priced ending is terminal.
- `observecheck` 18 cases: trampling grass in view refreshes the field of view, and landing from
  levitation presses the cell. Both fail with the engine change reverted.

### Changed
- **`Conv2D` forward and weight gradient walk the kernel row outermost** and skip zero inputs, so the
  inner loop reads one contiguous weight row instead of strides of 529 and 24 floats. Same additions
  in the same order, so outputs are unchanged. `updatecost`: forward 5.02 -> 1.97 ms/sample,
  forward+backward 11.44 -> 9.55 (synthetic half-dense grid; real grids are sparser).
  Evidence `out/evidence/perf-1022.txt`.
- **The first convolution no longer computes a gradient for the observation grid**, which nothing
  read; `Network.gridGradient()` is gone. The `reduce` layer's input gradient now sums each kernel
  cell over output channels in one contiguous pass. `updatecost` forward+backward 9.55 -> 4.63
  ms/sample. `gradcheck` fails on the `conv` weights with that sum halved.
- **`rl.update_threads` defaults to 8** (was 1; `train.ps1` 6 long, 4 short, now 8 both). Workers are
  idle during the update, so it competes with nothing; shards cap at `rl.minibatch_size` chunks.
  `updatecost --threads 1,4,8` (new flag, times a whole `ppo.update`): 4.42, 1.22, 0.87 ms/sample.
- **Weights cross the pipe as one byte block per array**, not one `writeFloat` per value. Same
  big-endian wire format. Per worker, 5.6 MB: write 20.4 -> 2.2 ms (serial on the trainer, so ~0.4 s
  a generation at 20 workers), read 19.3 -> 1.5 ms. `pushcheck` case 8 round-trips every layer bit
  for bit.
- **The update runs the trunk once per chunk instead of once per step.** `PPO.oneChunk` encodes
  every step, runs the 4567x256 trunk for all of them with each weight row read once, then runs the
  LSTM and heads step by step; backward mirrors it. Every addition keeps its order, so gradients are
  bit-identical to the per-step path (`bpttcheck` case 6, red with the step order flipped).
  `updatecost --threads 1,8`: 4.42 -> 4.36 and 0.87 -> 0.81 ms/sample. Small because `Conv2D` is
  ~72% of the update (JFR, `out/evidence/update-profile-1022.jfr`).
- **Workers collect the next generation while the trainer updates** (`rl.overlap_collection`,
  default true; `false` restores the barrier). Each update therefore trains on data one update
  older. 8 workers x 8 episodes, 6 generations, 600-turn cap: 345 -> 415 samples/s; the update
  slows 1.95 -> 2.10 ms/sample sharing cores with workers; approximate KL to the behaviour policy
  rises from ~0.2 to ~0.7 in generations 3-5. Learning effect not yet measured on a long run.
  Evidence `out/evidence/overlap-{base6,over6}.{csv,log}`.
- **Workers draw episodes from one shared queue** instead of fixed per-worker lists, so a worker that
  drew short episodes takes more instead of idling behind one that drew a long one. Each job carries
  its own policy seed (`EpisodeCollector.run( ..., policySeed )` reseeds both sampling generators)
  and results come back in job order, so a run is still reproducible whichever worker takes which
  job. Protocol version 9. 8 workers x 8 episodes, 3 generations, 600-turn cap: collection 4354 ->
  4662 turns/s. `collectcheck` case 11: one job before and after another on one collector collects
  the same episode; red without the reseed. Evidence `out/evidence/job-queue-8x8.{csv,log}`.
- **`EpisodeRecord.isRetained` is a flag on the transition**, not a scan of up to 2048 retained
  steps on every tail eviction. `gaecheck`'s double-retain case fails without the flag.
- **About 9x more optimiser steps per generation.** `rl.sample_rate` 0.05 -> 0.25, `rl.epochs` 2 -> 4,
  `rl.minibatch_size` 32 -> 8 chunks. long-1021 made 608 Adam steps in 30 generations; measured 176 a
  generation now (16 workers x 2 episodes, 6 update threads, `ppoSeconds` 50 after warm-up).
  Evidence `out/evidence/cfg-b.{csv,log}`.
- **`./train.ps1` runs the short cycle by default** (3 generations, 4 workers, 1 episode); `-Long`
  is the 30-generation run. The summary prints the previous run of the same name beside this one,
  so a change is judged against its own baseline in one command. Measured at 16 workers: 32s a
  generation against 14s at 4 - the longest episode and the bigger update, not the pool, set the
  wall - so the default stays at 4.

### Measured
- `fresh-1022`, fresh 30 generations, 8 workers x 5 episodes, 6 demos, `train.min_active_seeds` 100,
  after the throughput work: **278 s wall** (~9 s a generation; collection 76 s, update 262 s in total).
  `seeds100-60` (10 x 4, same 40 episodes, before it) took 33:38 for 10 generations, ~200 s each.
  Mean depth 1.10 -> 1.75 (first third to last), depth>=2 17% -> 56% (first half to last), deepest 4,
  best score +2,671 at generation 28; 96% of late episodes end in death. `viewcheck`: 246 of 257
  recordings clean, 11 viewer-only failures (`issues.md` 23). Evidence `out/evidence/fresh-1022.*`.
- `ZRD-CVK-QYT` (`issues.md` 21) still diverges at step 638, and the cause is now one step earlier
  than recorded: the RNG streams part at step 627, where the viewer's passive `Hero.search` rolls
  for the secret door at cell 1088 and the trainer's does not. The viewer discovers the door, the
  dew roll at step 630 reads a different value, and the Dewdrop the trainer drops on 910 never
  exists in the viewer - which is the heap `INTERACT` walks to at 638. Evidence
  `out/evidence/issue-21/`.
- Short cycle with the forfeit, 16 workers x 3 generations: endings death 12 / stalled 4,
  then 15 / 1, then 7 / 9 (all `free_step`); depth 1 throughout. Evidence
  `out/evidence/forfeit-quick.{csv,log}`.
- `long-1021`, 30 generations, 16 workers x 4 episodes, after the grass fix: 85.2 min, 135s a
  generation. `meanScore` +191.89 +/- 54.6, objective +104.88 +/- 69.7, best -2251 at gen 18.
  Endings first third to last: death 85% -> 87%, stalled 15% -> 11%, turn_limit 1% -> 2%;
  depth>=2 0.2% -> 0.1%. Score gain is fewer stalls, not descent. Evidence
  `out/evidence/long-1021.{csv,log}`.
- Docs: completed entries removed from `TODO.md` and `issues.md`; `PLAN-data-flow.md`,
  `PLAN-reward-signals.md` and `WORKER-DATA-FLOW.md` deleted (done); declined items in `REJECTED.md`.
- `teach-demo-30` (teacher + 6 Go-Explore demos, 16 workers x 4) to gen 19, resumed as
  `teach-demo-22` (10 workers x 4) to gen 31; both killed, so no recordings. depth>=2 0/64 at gen 0,
  46/64 at gen 8, 56-62/64 from gen 11; meanScore -4314 -> about -700..-1000; mean depth plateaus
  at 2.5-2.9 from gen 11, best 4 every generation. Deaths 90-100% throughout. Every generation ran
  on 1 locked seed (`seeds=1/100` until best depth > 5). clip 0.57-0.83, kl 0.04-0.66. Evidence
  `out/evidence/teach-demo-{30,22}.{csv,log,console.txt}`, gen-20 weights
  `out/evidence/teach-demo-30-gen20.weights.bin`.
- `seeds100-60`, gen 51-60 resumed from `teach-demo-51` with `SPD_TRAIN_MIN_ACTIVE_SEEDS=100`, 10 x 4:
  mean depth 1.75 -> 1.87 (first to last third), best 4 at gens 55, 58, 60, score -2721 -> -2506.
  173 recordings over 172 seeds: depths 1 / 2 / 3 / 4 = 36 / 84 / 49 / 4; Mage 1.61, Rogue 1.72,
  Duelist 2.36, Warrior 2.35. Floor 4 on 4 unseen dungeons, against 0 of 79 random seeds in
  `teach-demo-51`. Top 12 and bottom 8 in the viewer: `CIQ-FBS-DKV` (fixed above) and `HPY-QJL-DPP`
  (open, `issues.md` 22) diverge; all 20 verify headlessly.
- `teach-demo-51`, gen 31-50 resumed, 10 workers x 4: mean depth 2.53 -> 2.35, best 4 in 18 of 20
  generations, entropy 0.65 -> 0.96, deaths 30-40 of 40. Teacher weight at gen 50 is 0.03; no break out
  of the plateau. 81 recordings (`out/evidence/teach-demo-51-replays.txt`), all clean in the viewer
  (363s): the locked seed `VKG-DWR-EIN` reaches depth 4 (+3623); the 79 random seeds 20 / 41 / 19 / 0 on
  depths 1 / 2 / 3 / 4, mean 2.0. Mage worst (1.54). The plateau is one memorised dungeon.
- `train.ps1` said `-Generations` after `-Resume` was the total; it is the number added. The
  resume meant as 2 generations ran 22. Comment fixed, example added.

- **The viewer gate plays the corpus flat out and re-plays only what diverged, on its own.** The
  gate ran eight children at a time and reported whatever diverged, and playback is timing
  sensitive, so a loaded machine produced failures that had nothing to do with the recording: the
  same tree, the same corpus, gave **20 of 20** on an idle machine and **19 of 20** under load,
  with the failures being position differences at steps 3 to 16 rather than stream differences.
  The gate's own note had said so for years - "at 8 children at once the failing STEPS are not
  reproducible" - and the answer was never to print the warning, it was to stop failing on it.

  Two phases now. The first plays every recording in a child JVM, **as many children as the
  machine has logical processors**, capped at the corpus. The second re-plays **only what
  diverged**, one recording at a time, with nothing else running. A recording that diverged under
  load and plays clean on its own is a load artefact: it is reported as one and it does not fail
  the gate. A recording that still divergs on its own is a real fault, it fails the gate, and the
  step it fails at is reproducible because the serial run produced it.

  Measured over the 20 committed recordings on this machine: **46.4s at 20 children**, against
  93.3s at 8 and 362.4s at one. The wall clock is the longest single recording rather than the sum
  of all of them, which is what makes the parallelism worth having. `VIEWCHECK_JOBS` and
  `-PviewcheckJobs` still override the child count, and 1 still runs the whole corpus serially.

### Fixed
- **The run reported a loss and an entropy that were chunk sums, and the entropy was
  arithmetically impossible.** `PPO.accumulate` divided the per-step losses by the number of
  **chunks** in the minibatch, and each chunk contributes up to `rl.chunk_length` = 16 steps, so
  every reported figure was **16 times the per-step mean** and grew with the chunk length. The
  entropy of the 19-action head cannot exceed ln(19) = 2.94, and the runs in this repository's
  evidence report **27.5 to 30.6**; the slot head's 96 slots cannot exceed 4.56. A reader cannot
  tell from 30.6 whether the policy is at 1.9 - nearly uniform over its choices - or at 0.19, and
  `CHANGELOG.md` quotes "entropy climbs" as evidence that the update is moving.

  The reported `policyLoss`, `valueLoss`, `entropy` and `klDivergence` are per-step means now, and
  the shard path counts its steps the same way. `graphcheck` carries the case, and the property it
  asserts is a bound rather than a constant: **no masked head can hold more entropy than the
  logarithm of its size**, so a reported entropy above 4.564 is impossible whatever the policy
  does. Measured on a 32-step batch: **40.44 before, 2.53 after**, against the ceiling of 4.564.
  9 cases.

  **The historical figures in this file are 16 times the current scale** and are left as they were
  measured: `valueLoss` "0.14 to 0.90" was 2.24 to 14.4 per step, and the "entropy climbs" was
  the per-step entropy climbing from 1.72 to 1.91.

  **The evidence for this and for the two fixes above is not tracked.** `out/evidence/` holds a
  session's measurements and the directory is gitignored apart from its `.gitkeep`; a handful of
  files under it were added to the repository by earlier cycles and the practice is not worth
  continuing. The numbers are in this changelog, and the gates that produced them are in
  `gates`.

- **The exit beacon stopped carrying the exit the moment the exit left the window.**
  `obs.GridChannel.EXIT_BEACON` is the memory of where the stairs are, and the encoder wrote it at the
  exit's own grid cell - so it was written **only while the stairs were inside the 48x48 window**,
  and a hero that walked past the stairs and away carried nothing at all. `REJECTED.md`'s
  ego-centring entry records that half of the problem as "already done", and `TODO.md` §1 names
  "a beacon that survives the window edge" as one of the two levers the measurement pointed at.
  **The code did not do it**, and the divergence between the two is the whole reason the project
  spent two 30-generation runs on the reward: `REJECTED.md` and `CHANGELOG.md` both explain the
  stair potential's failure to move the policy by saying the observation does not carry the
  objective, and the answer to that was a line of code rather than a curriculum.

  The beacon is now written on the window's edge, on the ray from the hero to the exit, when the
  exit is outside the window - so the direction survives and the agent always has a channel
  carrying the objective. `observecheck` carries the case: an 8x8 window with the exit 42 tiles
  away must still carry a lit beacon, and dropping the edge case fails it. 16 checks.

  **The floor-1 case is unchanged, and the claim is worth stating rather than hiding.** Floor 1 is
  smaller than the 52-tile window, so the exit was always inside it there and the beacon always
  lit. The change is for the floors that overflow the window - 419 of 1,040 measured floors exceed
  48 tiles on at least one axis - and it is the difference between the stairs being remembered and
  being forgotten on those floors. **What the fix does not do is make the stairs findable before
  the hero has seen them**: the beacon still lights only after the exit has been in view, which is
  a deliberate choice recorded in `CHANGELOG.md` 0.11.0, and the shaping term pays for progress
  towards a position the agent has not found yet. `TODO.md` §1 carries that as the open question.

- **The terminal price reached the score and not the policy.** `SPDEnv`'s three floor guards - the
  per-floor turn limit, the total turn limit, the position stall and the free-step stall - ended
  the episode through `terminate()` and **dropped its return value**. The ledger charged the run
  -4500 for a stall and -2000 for a turn limit, and the run's *score* said so, but the reward the
  policy was given carried neither: **a stall ended an episode for the price of a turn, and a turn
  limit cost nothing at all**, while dying cost 2500 and did reach the policy. The advantage is
  computed from the per-step reward, so the number the gradient is built from never contained the
  terminal prices the price table says they contain.

  This is the fault `issues.md` 20 names and the `CHANGELOG`'s stall-penalty entry could not see:
  the stall price was raised from 3000 to 4500 in the same commit that reported the 48-generation run
  learning to stop, and **raising it changed nothing the policy could perceive**. The same
  divergence was already found and fixed once in this codebase - `FallCheck` records that
  "`SPDEnv.settleLanding` discarded `terminate()`'s value" - and the sibling three lines away was
  left standing.

  `checkFloorLimits()` returns the price now and `settle()` accumulates it, so the step reward
  carries the terminal outcome. `rewardcheck` carries two cases: the last step the learner is given
  must carry the terminal price, and the score and the learner's total must agree to within the turn
  the episode's settling cost. Reinstating the drop fails them, naming the price that went missing.
  `rewardcheck` is 44 cases.

  **The corpus is unaffected.** The recorded reward is written and read but never compared, and the
  viewer does not read it; `duelist-mid.replay` and the other turn-limit recordings carry a
  last-step reward from before the change, which is a number nothing verifies.

- **The camera's screen shake no longer spends the gameplay RNG.** `Camera.update` drew the shake's two
  offsets from `Random`, the gameplay stream, and only a rendered game has a camera to shake - so the
  trainer never spent those values and the viewer did. How many it spent depended on how long the shake
  lasted, which depends on the frame rate, so the two streams parted at a different step on every run.
  Measured on `ZRD-CVK-QYT`: the divergence was at steps 213, 235, 477, 519 and 552 in five runs of the
  same recording, and the ordered draw log agreed for 144 draws. The shake draws from `PRandom` now, the
  log agrees for **537** draws, and the divergence is one step rather than a race. `observecheck` holds
  it; reinstating `Random.Float` fails it with "the camera's screen shake spent 2 value(s) from the
  gameplay RNG".
- **The replay speed is not capped at 16x.** The cap clamped the viewer gate's own speed of 40 without
  saying so, so the gate measured itself running at 16x while its 300s child timeout had been sized for
  40x. One step is applied per frame however fast the multiplier is, so a large speed changes nothing
  but how many frames a step takes. `playbackcheck` reads 40x and 1000x back as asked for.
- **A full backpack on a revisited floor crashed the worker.** A floor loaded from its save has heaps
  with no sprite; `GameScene.create` gives each one a sprite in the real game, and the headless
  pipeline did not. `Hero.actPickUp` calls `heap.sprite.drop()` when the pickup fails, so
  `retrain-0.11.0-60` died at generation 48 with a NullPointerException. `attachSprites` now gives
  every heap a sprite, the same way `Level.drop` does without a scene. `transitioncheck` requires it on
  the floor it climbs back to; that check failed on all 10 heaps before the fix.
- **`--checkpoint-every` and `--record-every` were ignored.** The parser stored the value but never
  the marker `TrainerMain` consulted, so the properties file's 25 and 1 applied whatever the flag said.
  Found when a 60-generation run asked to checkpoint every 10 was killed at 16 with no `weights.bin`.
  Options now start from the file's value like every other setting and the flag overwrites it;
  `checkpointcheck` parses a file saying 7/5 with and without the flags (9 -> 10 checks).

### Changed
- **`reward.stall_penalty` is 4500, from 3000** - the death's price and the turn limit's, added. A
  stall is a death the run did not die of, plus a floor spent without descending. 3000 was 500 above
  dying and less than the 800 of damage a dying run would have taken, so a run that stopped was cheaper
  than a run that died at the end of a floor, and the 48-generation run learned to stop: stalls went
  from 37 episodes of 960 to 376, deaths from 573 to 176, and the episodes reaching floor 2 went back
  to zero. `rewardcheck` carries the property - a stall costs more than a late death - and reinstating
  3000 fails it. The cost is stated rather than discovered later: an early death is unchanged and is
  still cheaper than a stall, which was already true and is `issues.md` 20's entry.
- **`rewardcheck` is 44 cases**, from 41.

### Measured
- **The terminal price, before and after, on the gate's own episodes.** With the fix reverted the
  last step the learner was given paid **-0.52** and the turn limit's price is -2000.00; with the
  fix in place the last step pays **-2000.52** and the stall's is **-4500.52**, and the score and
  the learner agree to **-1.00** - the turn the episode's settling cost, which is the whole of what
  the two sides are still allowed to disagree about. Evidence
  `out/evidence/terminal-price/{before,after}.txt`.
- **The best and the worst recording of `retrain-0.11.0-60`, read in full.** The best is
  `PFW-ZSB-FXL` (-1676.16, DUELIST, depth 2, 599 turns, DEATH) and the worst is `DQZ-XJW-KFG-r2`
  (-4869.24, CLERIC, depth 1, 1380 turns, DEATH). Both rest and wait for a third of their steps: 138
  rests and 44 waits in the best, 163 and 131 in the worst. The worst never left floor 1 and its health
  trace is a staircase down one point at a time - hunger, not a fight. The agent learned to keep an
  episode alive rather than to descend, which is the stall the run's ending counts record.
  Evidence `out/evidence/retrain-0.11.0-60/best-worst-replays.txt`.

### Added
- **`train.ps1 -Quick`: a short, aggressive cycle.** Three generations, four workers, one episode
  each, four update threads, and everything else the shipped configuration. Measured: **57.1s end to
  end** including the gradle startup, and **14s a generation**, against the 21s-64s a generation the
  30-generation runs in this repository's evidence carry. It answers one question - what is the
  policy doing right now: how it ends and how deep it gets - and it does not answer whether the
  policy is learning, because the noise floor is about 100 points over 15 generations. Anything
  named on the command line wins, so `-Quick -Generations 10` is ten quick generations.

  **The short cycle is a diagnostic, and the reason it is short is a measurement rather than a
  setting.** A generation's cost is the turns it collects, and an untrained episode runs hundreds of
  turns, so the cycle is short because the pool is small and the episode count is one - not because
  the episode was truncated. A truncated episode would end on the turn limit every time, and the
  turn limit's price would then be most of the score. Evidence
  `out/evidence/terminal-price/note.txt`.
- **`transitioncheck` walks onto the exit through `env.step`** (12 -> 13). The hero starts beside the
  exit on a floor with its mobs removed, the agent sends the move, and that one step must land on depth 2
  with `DEPTH_ADVANCE` in its reward. Every other case calls `activateTransition` directly. Fails when
  `ActionMapper` refuses the move. Review finding 54.

## [0.11.0] - 2026-10-20
The review batch (`out/evidence/ponytail-review-2026-10-19.md`, 111 commits). Gradients, observations,
rewards, the replay header, the checkpoint format (3), `Protocol.VERSION` (8) and the replay wire codec
(6) all changed. **Every checkpoint written before 0.11.0 learned under a policy gradient of the wrong
sign and under different observation meanings: retrain, do not resume.** Format 2 files still load, so
nothing refuses one. Everything from the first `### Measured` below down to 0.10.0 was unreleased
before this batch, and every learning measurement in it predates these fixes.

### Fixed - learning core
- **The policy gradient had the wrong sign.** `Policy.accumulatePolicyGradient` wrote `+A*r*(1-p)` into
  a buffer Adam descends, so a positive advantage lowered p(chosen). It now writes
  `-A*r*(onehot_i - p_i)`. One update at A=+1: 0.0534 -> 0.0312 before, -> 0.0890 after.
- **The three logit heads were tanh-squashed** to [-1,1], capping one action at about 0.28 of 20. Linear
  now, like the value head; shapes unchanged.
- **The PPO clip stopped both sides.** The gradient is now zeroed only when A>0 and r>1+eps or A<0 and
  r<1-eps.
- **BPTT dropped the hidden-state path.** `backwardStep` never added the gradient from step t+1 into
  step t's `dh`, and `LSTM.backward` accumulated `dHPrev` instead of overwriting it, so only the cell
  state crossed a step.
- **Every chunk step's conv gradient used the last step's input.** `Conv2D.backward` rebuilds im2col from
  its own input, and `restore` rebuilds `convOut`.
- **The recurrent state was stored one step late**, so every chunk replayed from the state after its
  first step. The snapshot is taken before the forward pass.
- **No transition was terminal.** `EpisodeCollector` read `endedNaturally()` before `env.step`, so GAE
  bootstrapped through death.
- **The value baseline was in normalised units beside raw rewards.** The trainer sends the normaliser's
  mean and std in the params frame; the collector stores `mean + std * v`.
- **The target head trained the slot head's index.** The record stores the index actually sent.
- Fractional grid planes (`VISIBLE_EDGE`) are stored at byte precision, so the update sees the
  rollout's grid; the grid is `width x height` everywhere and convolved as a rectangle.
- Single-thread metrics were divided twice; the policy-loss metric is the clipped surrogate, not
  `-advantage`. A shard that throws fails the update instead of hanging it.

### Fixed - environment faithfulness
- **A floor the hero returns to is loaded, not rebuilt.** `LevelPipeline` follows `InterlevelScene`:
  hold allies, `saveAll`, `loadLevel` when generated. `HeadlessGame` and the viewer use
  `v4_0_0` as version code. **Approved `:desktop` change:** `ReplayPlayer` no longer clears
  `generatedLevels` on a scene switch, so playback keeps floors as the game does. `duelist-mid` and
  `warrior-mid` regenerated.
- `WAIT` and `REST` go through `Hero.rest`, so `Slow`/`Chill`, `HOLD_FAST` and `PATIENT_STRIKE` apply.
- Alchemy brews from the matched stacks and consumes only what the recipe uses.
- Headless ranged zaps complete: `HeadlessSprite.zap(cell)` runs what the sprite's animation would
  (`onZapComplete`, Spinner's web, Eye's gaze, DM100), so Shaman, Warlock, DM200, Golem, Necromancer,
  Elementals and bosses no longer stall the episode.
- `USE` and `DROP` in `WORLD` are accepted actions, not refusals; the corpus is regenerated for it.
- Returning to a floor resumes its turn budget instead of refilling it.

### Fixed - observation leaks
- The inventory encodes only what an item slot shows: no icon for an unknown potion or scroll, base class
  while the kind is unknown, `visiblyUpgraded()` and `visiblyCursed()`.
- Hero features read no unknown equipment level: weapon tier is `MeleeWeapon.tier`, an unknown item
  contributes `DRMax(0)`/`STRReq(0)`, and Greatshield/RoundShield no longer leak through `defenseFactor`.
- `WALL` and `OPAQUE` cover only cells the player has uncovered.
- The window is centred on the hero (it sat at grid (2,2)); cells off the level stay zero.
- The item type feature is a fixed function of the class name, not a per-JVM registration order.

### Fixed - rewards
- **The stair potential and `EXIT_BEACON` targeted the upstairs** (`getTransition(null)` is the
  entrance). Both take `REGULAR_EXIT`, and -1 when there is none.
- Stair shaping is exactly `gamma*Phi(s') - Phi(s)` at `rl.gamma` (was a literal 0.99, and 0 on a
  standing step), pays nothing on the step that changes floor, and builds the distance field once per
  floor and terrain.
- A death or stall on landing is paid in the step that caused it.
- `BOSS_SLAIN` pays on leaving a boss floor, once; `VICTORY` fires on picking up the Amulet or
  climbing out with it (depth > 26 never happened).
- `EATEN_EARLY` counts meals taken before hunger, not time passing; a level-up's health is paid once, as
  maximum health; `IDENTIFIED` pays for identifying a carried item, not for carrying more.
- The ledger's curriculum scale resets with the episode; the first step of an episode is scored.

### Fixed - trainer
- Chunks reach the reservoir after the dispatch join, in worker order: a generation's sample is a
  function of its seed.
- Each worker gets its own policy seed; the trainer stamps monotonic episode ids.
- **Checkpoint format 3** carries the value normaliser and the trainer rng; format 2 still loads.
- A policy push fails on its first write error. **`trainer.push_retries` is removed.**
- The replay keeper holds at most 256 seeds and writes its replays from a `finally` and before a
  watchdog halt. The exit save stamps the last completed generation, and is reached after an
  `IOException`.
- Seed text is sanitised before it names a replay file. `Trainer` is split into `RunCheckpoints`,
  `ReplayKeeper`, `GenerationReport.tally`, `ProgressBar` and `TrainerWorkers` (710 -> 481 lines).

### Fixed - replay
- The header records `turn_limit_total`, `stall_limit`, `free_step_budget` and `actor_step_limit`
  (absent keys read as defaults); verify fails a run that ends before its recording and diverges on a
  mode mismatch.
- `WorldDiff` reports rows that differ outside its `key=value` fields; a malformed file is an
  `IOException`; verify refuses an unknown hero class; a step without a position records -1, not cell 0;
  verify never turns off a caller's RNG trace.
- Quickslot bindings are `Class:slot@index`; the old form still reads.
- A recording is written to a temp file and moved into place.
- The catalog's corpus section is the corpus directory; `replaycheck`'s index lives in its own scratch.

### Fixed - config, scripts, hooks
- `gradlew :superintelligence:train` passes `superintelligence.properties` unless `--config` is given.
- `.env`: unknown `SPD_` names warn, a refused value names its `.env` entry, a lone quote no longer
  crashes the load.
- Removed keys nothing read: `env.max_view_distance`, `env.honour_vision_buffs`, `env.allow_trading`,
  `reward.curriculum_progress`, `env.persist_saves`, `env.mimics_visible_out_of_fog` (80 keys).
- The trainer heap follows `.env` and the properties file (`worker.heap_*`, `worker.gc_pause_ms`).
- `regenerate-corpus.ps1` rebuilds `duelist-death-last` through `ReproCheck`, exits 1 on a missing
  recording, honours `-Parallel` and logs to `out/evidence/corpus-log`; both replay scripts build with
  `:desktop:replaycp`; `replay-batch.ps1` exits 1 on failure and kills only its own viewers;
  `train.ps1` survives stderr on PowerShell 5.1 and sanitises names; `replay-viewer.bat --record` writes
  to `trainer-replays/`.
- `hooks/pre-commit` gates the staged tree, not the working tree.
- CLI options with a missing or malformed value print `[ERROR]` and exit 1.

### Fixed - gates
- **Could not fail, now can:** `checkpointcheck` (untrained resume), `mobspritecheck` (factory
  installed too early), `bpttcheck` (two self-comparisons deleted, 7 -> 5), `gradcheck` (3-step chunk
  from a non-zero state), `gaecheck` (brute-force discounted sum, policy-update direction and clip
  sides, 18 -> 15), `parallelcheck` (real `PPO.update` at 1 against 2 and 4 threads), `samplercheck`
  (decile bias, real chunk lengths), `slotcheck`, `statecheck` (real collected episodes), `seedcheck`,
  `graphcheck`, `dialogcheck`, `stallcausecheck`, `configcheck` (reflection over every field, exact
  paths, no dependence on the user's `.env`), `collectcheck`/`EpisodeDiff` (early end is not a match),
  `rolloutcheck`, `restartcheck` (the viewer's restart sequence), reward tolerances tightened to 1e-3
  and 1e-4.
- `javaclint` fails on a Javadoc block; `stripinlines` handles Windows paths.
- Every gate takes its own `Scratch.dir` (`spd-<gate>-<random>`), deleted on exit; sixteen report
  through `GateReport`.
- Counts: `transitioncheck` 12, `fallcheck` 7, `rewardcheck` 41, `collectcheck` 10, `observecheck` 14,
  `verifycheck` 15, `replaycheck` 22, `configcheck` 17, `freeactioncheck` 8, `graphcheck` 8,
  `slotcheck` 7, `statecheck` 6, `mobspritecheck` 4, `parallelcheck` 4, `dialogcheck` 2.

### Not done
- Headless sprite casts on Eye, DM300, Goo and Ghoul; the viewer's Warrior fallback; the observation
  drawing invisible mobs; `restartcheck` copying the restart sequence; files over 500 lines. `TODO.md`
  section 4.

### Measured
- **`TODO.md` §2 closed: the item and combat shaping is reachable without training.** Two
  generations, 8 workers x 4 episodes, 4 update threads, seed 20261016, `--record-every 1`, and
  generation 0 scored by an **untrained** policy — the first update lands after it.

  | | `KILL` | `GOLD_GAIN` | `ITEM_PICKUP` | `TALENT_UPGRADE` | `CRAFTED` |
  | --- | --- | --- | --- | --- | --- |
  | generation 0 | 87 | 0 | 1441 | 0 | 0 |
  | generation 1 | 30 | 3 | 1743 | 0 | 0 |

  So the question the entry carried — "whether an untrained policy gets there on its own" — has its
  answer: yes for all three terms that carry the item and combat shaping, and 45 to 55 pickups an
  episode is not a rounding error. `TALENT_UPGRADE` and `CRAFTED` never fire, and both are
  **unreachable rather than dead**: `rewardcheck` and `freeactioncheck` drive each and measure what
  it pays, and both become live the moment the policy reaches level 2 or stands beside a pot. That
  is the same shape as `issues.md` 26 and 37 — what looked like a wiring fault was a reachability
  question, and a measurement was needed to say so. Evidence `out/evidence/untrained-coverage.txt`.
- **`TODO.md` §1, measured twice more: the size of the stair potential is not what stands
  between this policy and a descent.** Two 30-generation runs, 8 workers x 4 episodes, 4 update
  threads, seed 20261016, `train.random_seed_rate=0`, `reward.profile=default`, one variable
  between them.

  | | shipped (`reward.stair_potential_weight` 2.0) | A/B (10.0) |
  | --- | --- | --- |
  | `meanScore`, gen 0-14 → 15-29 | -4097.73 sem 30.6 → -4095.34 sem 32.5, **+2.39 +/- 44.6** | -3948.79 sem 29.1 → -4000.07 sem 25.4, **-51.28 +/- 38.6** |
  | `meanObjectiveScore` | **-115.34 +/- 48.4** | **-214.14 +/- 42.8** |
  | `depth>=2` | **0.0% → 0.0%** | **0.0% → 0.0%** |
  | last generation | -4065.68, 799.8 turns, `bestDepth` 1 | -4060.61, 838.9 turns, `bestDepth` 1 |

  **Five times the shaping and still 0 of 960 episodes reach floor 2.** The score trend is flat
  in the shipped run and flat-to-negative in the A/B, so the `-182.32 +/- 56.4` this changelog
  recorded did not reproduce either - two samples of one configuration, neither clearing its own
  error bar, with the objective window **2.4 and 5 sigma worse** in both. That last movement is
  the one that has now repeated, and it is worth saying plainly: the objective is getting worse,
  not better, at the same time as the shaped terms improve.

  A shaping term that goes five times more valuable and moves nothing says the policy is not
  responding to its **direction**. And it cannot: `StairPotential` is the negative breadth-first
  distance to the stairs across the whole floor, `obs.GridChannel.EXIT_BEACON` lights only once
  they have been in view - deliberately not from generation, since painting it from the start
  hands over the objective - so the term pays for progress towards something the observation does
  not carry. The episode's total cannot distinguish a hero who walked straight at the exit from one
  that drifted and finished nearer.

  That is an observation question, not a reward question, and it is the sharpened form of
  `TODO.md` §1. `reward.stair_potential_weight` stays at 2.0: the measurement is why, and
  `REJECTED.md` records the decline with the numbers. Evidence
  `out/evidence/descend-30-ab.txt`, CSVs beside it.
### Fixed
- **`stallcausecheck`'s sub-mode rows asserted an outcome rather than the property.** Both rows
  drove a uniform policy and read off *which guard ended the episode*: the loose mask must reach
  `FREE_STEP`, the shipped mask must never. That held only by luck, because a hero that could not
  pick up what it walks over rarely wandered into a free-action loop on its own - and now that
  `INTERACT` reaches the underfoot heap, it does not need luck, and the tight row went red
  (`FREE_STEP` in 1 of 6 episodes) on a change that did not touch the mask.

  The mask's actual promise is narrower and structural: **with nothing usable in the pack, neither
  `USE` nor `OPEN_INVENTORY` is offered.** Both rows now measure that directly - empty the
  backpack, ask for the mask, count the sub-mode entries - and read **6 offered with the flag off,
  0 with it on**. `env.sub_mode_progress_only` is untouched, and the mutation test is honest about
  what it holds: replacing `hasProgressItem()`'s answer with `true` fails the tight row with 12.
  The three guard rows are unchanged and still pass.
- **`INTERACT` can pick an item up off the cell the hero is standing on**, which is the deferred
  proposal `REJECTED.md` carried with its own revisit trigger. `ActionMapper.pickInteractCell()`
  scanned offsets 1..8 and `handleCell()` refused a non-adjacent cell, so the heap a hero walks
  over - the only way a dropped item ever becomes carried - was the one heap the agent could not
  collect. Two lines in `ActionMapper`: the underfoot heap is offered after the adjacent ones, and
  `handleCell` accepts the hero's own cell.

  The obstacle `REJECTED.md` recorded is gone. Its measurement - `paritycheck` red at step 256 with
  the change in - was `issues.md` 38, the guide-page leak, and `Document.resetPages()` closed that;
  with it closed the change is green: **32 of 32 recordings over 8 seeds replay exactly, twice
  each, in one process.** The other obstacle was the corpus, because 7 of 20 recordings diverged in
  the real viewer under the new semantics - every one an `INTERACT` recorded while the hero stood on
  a heap. That is a genuine change to what a recorded step means, so **the corpus is regenerated**
  rather than reinterpreted: `regenerate-corpus.ps1` rebuilt 17 rollouts in 15.1 s, all reproduce,
  and `:desktop:viewcheck` is **20 of 20** on the new corpus. `duelist-death-last.replay` is the
  fixture `issues.md` 26 was diagnosed against; that entry is closed, its evidence is written down,
  and nothing about the corpus was thrown away with it.

  `rewardcheck` is **35 cases** and the new one is mutation-tested: it drops a `PotionOfHealing` on
  the hero's own cell, drives `Action.INTERACT`, and requires `ITEM_PICKUP` to fire - measured
  **0.50**, 1 time. Reinstating the adjacency test fails it.
- **`regenerate-corpus.ps1` deleted three corpus members and did not rebuild them.** The directory
  is cleared wholesale before the sweep, and three of its twenty members are not rollouts:
  `duelist-drop.replay` carries the corpus's only `DROP` in `SLOT`, `duelist-throw.replay` its only
  recorded press, and `duelist-death-last.replay` a death landing on the final step. Each is produced
  by a command that searches for a seed and refuses to write anything else. So a regeneration
  quietly dropped a third of the corpus, and both viewer gates then reported **17 of 20** -
  which reads as a regression rather than as a file that was never written. The script now rebuilds
  all three after the sweep and names any it could not, before the verification phase.
- **`issues.md` 37 closed: a hero's death paperwork was being compared as if it were gameplay.**
  `Bones.pickItem` opens with `if (!Dungeon.customSeedText.isEmpty()) return null;` - a hero who
  dies under a custom seed leaves no remains and makes no draws, and one who dies under a random
  seed does. An episode the trainer hands a **random** seed runs with an empty
  `customSeedText` and records the *resolved* seed text in its header, so its replay runs under a
  **custom** seed. The two sides therefore spent a different number of values on the step the hero
  died, and `verify` compared them: `rng baseDraws diverged at step 1189: replayed 712, recorded 716
  (delta -4)`, which is this entry's exact signature - a negative delta on the last step, so the
  recording drew more.

  Named by the instrument the entry asked for and which no process boundary had ever crossed:
  **`--rng-trace-dir` on the trainer**, which turns `RandomTrace` attribution on inside the worker,
  splits its log on the same line the viewer splits on, and writes `<seed>.worker.gen.order.txt` and
  `.all.order.txt` beside the recording. Diffed against a verification of the same file, the two
  agree for 705 of 712 draws and then part at the death:

  ```
  705  verify  Hero.reallyDie:2278
  705  worker  Bones.pickItem:121
  706  worker  Bones.pickItem:122
  707  worker  QuickSlot.randomNonePlaceholder:118
  ```

  Both sides draw `Hero.reallyDie` the same number of times afterwards. The 4 extra draws are
  `Bones.leave`, on a step that is over either way.

  `ReplayRecorder` records the per-step draw count and fingerprint only while the hero is alive,
  and `ReplayIO.verify` compares them only while the hero is alive - the same predicate applied to
  the same step on both sides. No `:core` change: the asymmetry was never in the game, and
  `Bones` behaves correctly in a real playthrough.

  Measured: `ZZJ-FYQ-QJH.dat`, **written before the fix**, now `[OK] replay reproduced in 1190
  steps` with the score identical to the last decimal; a second run of the same shape wrote three
  recordings and all three verify. `verifycheck` is **11 cases** and mutation-tests the rule: it
  takes the corpus's death recording, alters the draw count on the step where the hero died and
  requires verification to pass, and alters one on a step where he was alive and requires it to
  fail. Pinning the guard back to `true` fails the first half.
- **`issues.md` 26 closed: the headless stand-in for a particle emitter was compensating on the
  wrong stream.** `Emitter.start` opens with `startDelayed(..., PRandom.Float(interval))` - a
  presentation draw - and `HeadlessSprite$Inert.start` stood in for it with `Random.Float(interval)`,
  a **gameplay** draw, on the reasoning `ENGINE-CHANGES.md` §4 recorded: that a stand-in should
  consume the same number of values as the thing it replaces. It consumed the same number of values
  on the wrong stream, so the first particle effect the headless game started put the trainer
  **one value ahead of the rendered game**, and every damage roll and defence roll after it read
  from a different position in the stream.

  The measurement is `RandomTrace.siteLog()`, which both sides now write. Over
  `duelist-death-last.replay`'s step window the two agree for 460 draws and then:

  ```
  460  both      Char.attack:503
  461  headless  HeadlessSprite$Inert.start:167
  461  viewer    Scroll.readAnimation:206
  ```

  One extra gameplay draw, headless only, at the scroll read. `Inert.start` now draws from
  `PRandom`, which is the stream `Emitter.start` draws from. After the fix the two logs are
  identical across the 485 entries they share.

  This is the shape the entry's own tripwire had already shown - both sides take the snake's hit at
  `turn=91.0` from `Snake` with the hero at 7 HP, and the number arriving at `Char.damage` is 0
  against 1 - and it is why every instrument that compared **step boundaries** came back clean: the
  offset is one value wide and appears in the middle of a step.

  Measured: `:desktop:viewcheck` **20 of 20 play clean in the real viewer** (109.3 s at 8 children),
  against 19 of 20 for as long as the entry was open; `playbackcheck` 25 cases; `paritycheck` 32
  recordings over 8 seeds, verified twice each in one process; the corpus verified 19 of 20, and
  the one failure is `duelist-death-last.replay` itself, which carries the old stream. It was
  re-recorded through `reprocheck --args="deathfixture"` - 101 steps, ends `DEATH`, accepted 94,
  refused 7, verified headlessly in 101 steps - and is the only recording of the twenty that read
  a scroll, so **no other file in the corpus changed**.

  `observecheck` is **9 cases** and mutation-tests the stand-in directly: the gameplay counter must
  not move across `start` or `burst`, and the presentation stream must advance by exactly the one
  value `Emitter.start` takes. Reinstating `Random.Float` fails 3 assertions in 1 of the 9.
- **`viewcheck`'s continue-on-divergence check had the fault it measures as its fixture, so it
  stopped measuring the day the fault closed.** It played `duelist-death-last.replay` twice, with
  and without `-Dspd.replayContinueOnDiverge`, and required the flagged run to apply more steps -
  which only held because that recording diverged. With the corpus green it reported
  `viewer diagnostics: 1 of 2 checks failed`. It now **builds its own diverging fixture**: a copy of
  the death recording with step 10's cell moved by one, written to the temp directory and deleted
  afterwards. Measured on it: the flagged run plays every step and the unflagged one halts at step
  11. A flag whose only fixture was a live defect stops being measured on the day the defect is
  fixed, which is the opposite of what a gate is for.

### Added
- **The ordered draw log, written by both environments, and a comparison that reads it across
  them.** `RandomTrace.siteLog()` and `generatorLog()` existed and only `reprocheck` wrote them; the
  viewer wrote the unordered per-site tally, which is a claim about how much each piece of code drew
  and not about where two runs of one seed stopped agreeing. `replay.RngOrderLog` is now the one
  format both sides write, `ReplayPlayer` writes both logs beside its tally under `-Dspd.rngTrace`,
  and `reprocheck --args="order <recording> <prefix>"` writes the headless half in the same two
  windows the viewer splits on (`.gen` before the first applied step, `.all` after).
  `reprocheck --args="cross <left-prefix> <right-prefix>"` diffs any two of them through
  `OrderedDiff` and names the first entry at which they part. This is the instrument
  `issues.md` 26, 37 and 38 were all blocked on, and the first entry it names is the cause of 26.
- **An ordered draw log and a generator-stack log, and the call site `issues.md` 37 and 18 have
  been asking for since they were filed.** `RandomTrace` counted draws and tallied them per call
  site, and neither can answer *where two runs of one seed stopped agreeing*: a count has no order,
  so two runs that part at the first draw of floor 2 still report identical totals for every site
  afterwards. It now also keeps the **order** - `siteLog()` names every draw site as it is made -
  and a **generator-stack log**: `Random.pushGenerator`, `popGenerator`, `reseedBase` and
  `resetGenerators` each record the base stream's draw count and fingerprint at that moment, which
  is the one piece of state outside a floor's own generator that its layout can depend on. Both are
  off unless counting is on and both name the frame outside the RNG that caused the event.
  `reprocheck --args="diff"` compares two verifications' dumps and reports the first entry at which
  they part. `observecheck` is **8 cases**: the ordered log must hold one entry per draw and no
  unnamed one, a run must produce generator events, the position must be the base count and not the
  total, and the log must be empty while counting is off. Mutation-tested twice - wiring the log to
  nothing fails three assertions, and dropping the `enabled` guard fails the inert-when-off case.
- **`issues.md` 38 named: a guidebook page is the whole difference.** The measurement `issues.md` 38
  ends by naming produces one line. Comparing a fresh JVM's first verification against a warm one,
  the base stream is **level** when floor 2's own generator is popped - identical draw count and
  fingerprint at generator event 43 - and the **ordered** draw log parts at entry 1563 of 40,919:

  ```
  1562  both    Dungeon.seedForDepth:429
  1563  fresh   EntranceRoom.placeEarlyGuidePages:125
  1563  warm    RegularPainter.placeDoors:178
  ```

  `EntranceRoom.placeEarlyGuidePages:121` asks `!Document.ADVENTURERS_GUIDE.isPageFound(
  Document.GUIDE_SEARCHING)`, and `Document` is an enum whose `pagesStates` map is **process state
  that `Dungeon.init()` never clears**. Collecting the page marks it found, so the *second* episode
  in a process builds floor 2 without it - a different floor, and `RegularLevel.createItems:559-584`
  drops a different guidebook page over it because `missingPages` is derived from the same map.
  `reprocheck` now reads that map after every verification:

  ```
  fresh, first verification  diverged=false, steps 357, Searching=1 at the end
  same process, second       diverged=true at step 256, Searching=1 at the end
  ```

  The end state is identical on both sides; only the instant floor 2 was built differs. Evidence:
  `out/evidence/issue-38-guidebook/named.txt`.
- **`Replay.Step` records whether the engine acted on it.** `accepted` is `1`, `0`, or `-1` for a
  recording written before this. `SPDEnv` exposes `lastStepActed()`, the worker's collector listener
  passes it to `ReplayRecorder.afterStep`, and `ReplayIO.verify` compares it **before** position -
  which is the question `issues.md` 26 asked and the recording could not answer: a step the engine
  refused and a step it applied looked identical, so a viewer refusal could not be told from a
  trainer refusal. `Replay.VERSION` and `ReplayCodec.VERSION` are **5**. `verifycheck` is **10
  cases** and mutation-tests it: reverting the comparison fails with *"verification reported no
  divergence after flipping step 0 from accepted to refused"*; `collectcheck`'s wire case carries it
  too. `ScriptedEpisode` was still calling the two-argument form, so every scripted recording
  carried the sentinel - found because a freshly recorded run verified clean while its own file said
  `accepted -1` on every step.
- **A freshly recorded DUELIST death run reproduces `issues.md` 26 exactly, with acceptance recorded,
  and refutes the acceptance hypothesis.** `reprocheck --args="deathfixture"` records
  `DUELIST-LONG-16` and refuses to write one that does not end in DEATH, reproduce, or refuse at
  least one step: **100 steps, ends DEATH, accepted 93, refused 7, verified headlessly in 100
  steps**. The same file through the real viewer halts `DIVERGED at step 95 - USE/0 in SLOT: hp is
  6, recording says 7` - **and the acceptance comparison never fires**. The viewer and the trainer
  accept and refuse the same steps, including all 7 refusals.
- **`issues.md` 26 narrowed to a single frame, and the reading inverts.** The viewer's per-frame
  trace shows the hero at 7/20 on frame 5640 and 6/20 on frame 5641, with nothing else on that
  frame's record differing, one frame after `gate current=Snake@5 animating=2`. At turn 92.0,
  settled, ready, the two sides carry identical position, gold, level, experience, strength,
  paralysis, invisibility, rooting, flight, resting, starving, all five buffs, the whole
  inventory, a byte-identical roster and 1,003 identical cell records. **One hit point is the
  entire difference** - and it may be that the headless path *skips* a hit the rendered path lands,
  not that the viewer spends one. `worldtrace` records per step and the viewer records per frame, so
  this window has never been compared frame-for-frame on both sides. That is the next measurement.
- **Game.fixedFrameDelta, and a pin that reaches the animation clock.** Game.elapsed and
  Game.timeTotal are both derived from the raw frame delta *before* any game code runs, so
  FrameDelta could only ever pin playback's own pacing - and its own javadoc records the
  measurement that proved it: a pin of 0.0166666 with Game.elapsed reading exactly that and
  	imeTotal advancing 0.0070 per frame. A new public static float fixedFrameDelta, `0f` by
  default, is read in place of Gdx.graphics.getDeltaTime() when positive; **`0f` leaves the
  original expression in place**, so a game with a renderer is untouched by construction rather
  than by argument. FrameDelta.apply() publishes the pin and FrameDelta.release() restores
  measured frame time. ReplayLauncher calls both, and playbackcheck holds it - reverting
  `apply() to write nothing fails with *"published Game.fixedFrameDelta=0.0"*.
- **An audit of `Random` itself, and 13 draw paths the gate had never covered.** `observecheck`
  enumerated the draw paths it knew, which is an invariant about the present rather than the future.
  It now also reflects over `Random.class.getDeclaredMethods()` and fails naming any public static
  method outside its audited set of 36. **The first run found 13 outside it**: `index(Collection)`,
  `element(Collection)`, `element(Object[])`, `element(Object[], int)`, `shuffle(Object[])` twice,
  `Long(long)`, `Float(float)`, `chances(HashMap)`, `Int(boolean)`, `oneOf(Object[])` and
  `shuffle(int[])`. Four are now in the draw-path table as well. Mutation-tested with a temporary
  `public static void dummy(){}`. `observecheck` is **7 cases**.
- **A recording the trainer ended on the soft stall guard no longer halts as a viewer stall.**
  `ReplayPlayer.settle()` completes playback on the frame the final step settles rather than waiting
  for the next frame to find a null step, and `playbackcheck` carries a fixture built from a real
  soft-stall episode - `WAIT` every step, `env.stall_limit` 6, hero alive at the final step - which
  plays every step and ends as the run. `playbackcheck` is **25 cases**. **Reverting the one line
  does not fail the new case**, because that fixture's hero is ready after its final `WAIT` and the
  ordinary completion path runs; it is a property and not a mutation test, and `issues.md` 31 says so.
- **The generation report says what a generation earned, not only what one episode did.** Every
  episode now crosses the worker pipe carrying its **stall cause**, its **objective score** - the
  part of the reward restricted to `depth_only`'s terms, computed regardless of which profile is
  active - and **every term total and event count**. `GenerationReport` prints the objective mean
  beside the score mean, a `stalls` line naming which of the four guards bound, a `types` line of
  colour-coded type subtotals per episode, and an `events` line carrying generation-wide `kills`,
  `gold`, `pickups`, `talents` and `crafted` totals rather than the two recordings that survive.
  `metrics.csv` gains `meanObjectiveScore` and `depth2PlusEpisodes`. **`Protocol.VERSION` is 6**, and
  `collectcheck` is **9 cases** with a new one that round-trips the whole episode frame.
- **`GOLD_GAIN` and `ITEM_PICKUP` are proven to fire.** `TODO.md` 2.2 recorded both as terms never
  observed paying in a run, and the question was whether an untrained policy ever gets there or
  whether the term can move. It can: `rewardcheck` drops a heap beside the hero and drives
  `Action.INTERACT` over it, measuring **`ITEM_PICKUP` paying 0.50 and `GOLD_GAIN` paying 1.25** -
  which a 2-generation smoke run then confirmed generation-wide at 6-9 kills and 100-188 pickups.
- **Every comparison a run makes now carries an error bar.** `train.WindowStatistics` answers the
  window mean, the sample standard deviation, the standard error and the quadrature error on the
  difference of two windows; `MetricsHistory` splits a run's generations in half and prints both
  windows' `meanScore` and `meanObjectiveScore` with `sd`, `sem` and `delta +/- error`, plus a
  `depth>=2` share of **episodes** rather than generations - which is what `bestDepth` got wrong.
  `graphcheck` is **7 cases**; the new two assert the arithmetic on a deterministic fixture, where
  six scores with mean -3450 give `sd 104.88` and `sem 42.82`, and six of sixteen episodes reaching
  floor 2 gives `0.375`.
- **The per-generation cap resamples whole chunks instead of dropping the oldest steps.** `rl.max_samples_per_generation`
  used to call `PPO.dropOldest`, which is not a sample: it keeps the tail of the generation and
  discards the head, so with 1,000 episodes the update trains on the last ~110 of them and the
  report calls it a sample. `rl.ChunkReservoir` applies Algorithm R at **chunk** granularity, so
  every episode has the same chance of contributing intact and no retained run is cut mid-chunk.
  Measured by `samplercheck`, now **8 cases**: **1,000 episodes of 20 steps into a 125-chunk
  reservoir retain 125 chunks, 125 episodes represented, 14 of the last 100, and every retained
  chunk contiguous.** The first real run to hit the cap reported it by name and count: *"33905
  transitions over the 8192 cap were dropped. Whole chunks were resampled rather than the oldest
  steps discarded."*
- **`gradle :superintelligence:poolingaudit`, and the number `research.md:60` asked for.**
  `TODO.md` 4.1 recorded garbage collection and memory pooling as *not started*. The pooling it
  describes is in fact done  -  the observation encoder's grid, inventory, hero scalars and edge
  buffer, the action mapper's three masks, `StepCache`'s every Conv2D/Dense/LSTM pre-activation and
  a static `Transition` pool of 8,192 are all instance or pooled fields  -  and what was missing was
  the measurement. It is now one: **27.9 KB allocated per environment step, one garbage
  collection in 4,000 steps, 2 ms of pause.** What remains is the engine's own per-action churn,
  which is a change to `:core`. Evidence in `out/evidence/gc-pooling-audit.txt`.
- **A 1,000-episode generation does not fit on this machine, and the reason is measured.**
  `out/evidence/scale-1000-sims.txt`. 10 workers x 100 episodes dies with `OutOfMemoryError` in
  both a worker and the trainer - **not** at the transition buffer, which the chunk reservoir caps
  correctly, but *before* it: a worker holds `max_sampled_per_episode` (2,048) per episode for all
  100 of its episodes, which at the measured 6,336-byte packed grid is **1.30 GB per worker**. The
  largest that runs is 10 x 20 = 200 episodes: **1,136 and 1,152 turns/s, 32-38% of the machine,
  the barrier at 55-68% of wall and it is the update rather than the collection.** **Superseded** -
  see the Added entry above; the same 10 x 100 run now completes at 968-1,015 turns/s.
- **`RewardTerm.Type`, and a colour-coded type table in the run report.** `docs.md` asks the summary
  interface for "floor-by-floor point gains and losses, type totals/subtotals, and the overall run
  score"; the report printed floors and then thirty individual terms with nothing grouping them.
  Every term now carries one of eight types - `OBJECTIVE`, `EXPLORATION`, `COMBAT`, `PROGRESSION`,
  `ITEMS`, `SURVIVAL`, `COSTS`, `TERMINAL` - `RewardLedger` answers `typeTotals()` and `typeCounts()`,
  and `RunReport` prints a `type totals` block between the floor table and the term table with the
  event count and the subtotal in green above zero and red below. `rewardcheck` is **31 cases** and
  both new ones are mutation-tested: one term's type set to null fails the first, and removing the
  block fails the second.

### Fixed
- **A documented `--out` wrote into a nested copy of the module directory.** The trainer's own
  option parser resolved `--out`, `--replay-dir`, `--metrics`, `--save` and `--resume` with
  `new File( value )`, which is relative to the process working directory - and under `gradle` that
  is the **module** directory. `CliOptions`, the rollout command's parser, already resolved the same
  five from the repository root, and `configcheck` held a case proving it. **That is why it was
  missed**: the gate covered the parser that had been fixed and not the one beside it.

Measured on a two-generation run given the invocation the module's own usage notes and this
changelog document:

  ```
  --out superintelligence/out/evidence/issue-37-recheck

  before  C:\...\shattered-pixel-dungeon\superintelligence\superintelligence\out\evidence\...
  after   C:\...\shattered-pixel-dungeon\superintelligence\out\evidence\...
  ```

  `TrainOptions` now calls `CliOptions.resolve`, so there is one rule with one implementation, and
  `configcheck` is **15 cases**: the new one asserts all five of the trainer's path flags resolve
  from the repository root and names the measured nesting in its failure message. Mutation-tested by
  putting `new File` back on `--out`, which fails it naming `--out -> superintelligence\out\evidence\
  probe`.
- **`issues.md` 18: `rolloutcheck` is green 8 times out of 8 after the guide-page fix.** Eight
  consecutive runs with `--rerun-tasks` each, against **1 failure in 8** measured three separate
  times before it. The failing case was `checkRandomSeedRecordingVerifies` every time, and the
  signature was always a **negative** delta at step 57 of 60 - the replay consumed fewer draws than
  the recording - which is the direction a per-process state leak produces and not the direction a
  flaky seed does. Eight runs bound the rate at about 1 in 3 rather than at zero; **what closes the
  entry is the named cause and the measurement agreeing, not the sample size.**
  `issues.md` 37 does **not** close, and says why below.
- **`issues.md` 38 closed: a guidebook page was the whole difference between a fresh JVM and a
  process that has played an episode.** `Document` is an enum and `pagesStates` is a **process
  static that `Dungeon.init()` never cleared**, and level generation asks it three times -
  `EntranceRoom.placeEarlyGuidePages:121` drops floor 2's page outright on
  `!isPageFound(Document.GUIDE_SEARCHING)`, and `RegularLevel.createItems:559-584` drops a page
  chosen from `missingPages.get(0)` onto a cell that may be high grass. Collecting a page marks it
  found for the rest of the process, so **every episode after the first built a different floor 2**,
  and a recording made in one of them would not replay in any other.

  `Document.resetPages()` restores every document to what a fresh process would have, the static
  initialiser now calls it, and `RunState.clearRunStatics()` calls it with everything else a new run
  must not inherit. Nothing in the game calls it - a playthrough wants the opposite - and the static
  block's body is unchanged, so a game with a renderer reads it exactly as before.

  Measured on the reproduction `issues.md` 38 carries, which is the tree with the declined
  `INTERACT` own-cell change, `paritycheck --seeds 1 --heroes 1 --turns 400`:

  | | before | after |
  | --- | --- | --- |
  | `paritycheck` | `DIVERGED at 256: position: replayed 500, recorded 1301` | `reproduced (357 steps, -315.340)`, clean again after the sweep |
  | `reprocheck`, first verification | `diverged=true at step 256`, base draws 544, ordered 12,781 | `diverged=false, steps 357`, base draws 976, ordered **40,919** |
  | `reprocheck`, second verification | `diverged=true at step 256` | `diverged=false`, base draws 976, ordered 40,919, generator events 168 |

  A warm process is now **bit-identical to a fresh one** on the same file, which is the first time
  this project has measured that rather than inferred it.

  Gated by a new `resetcheck` case, **7 checks**: floor 2 of a seed must be the same dungeon after
  three guide pages have been collected, fingerprinted by dimensions, terrain, custom walls, heaps,
  traps, mobs and plants. Mutation-tested by removing the `resetPages()` call, which fails it with
  *"First difference: `heaps=17` vs `heaps=16`"* - the missing page, named.
- **`TODO.md` 2.1 said `MENU_NOOP` had no emission site, and it has had one all along.**
  `SPDEnv.menuNoop()` - a step that entered a sub-mode, stayed in it and advanced no engine time -
  has been feeding `RewardModel.step( newlyExplored, tookAction, menuNoop )` since the sub-mode work,
  which is where `ledger.add( MENU_NOOP, config.menuNoopPenalty, false )` lives. What was missing was
  the **gate**, and the entry read as though the wiring were the thing in doubt. `rewardcheck` now
  drives the real `RewardModel` against a real world twice - once with the flag false, once with it
  true - and measures **MENU_NOOP firing once and paying -1.00**, while
  `checkAMenuNoOpIsUnreachable` separately measures that the state is not reachable through play.
  Reverting the emission fails it. `rewardcheck` is **34 cases**.
- **1,000 episodes in one generation now runs.** The cap was applied after the whole generation
  had arrived, so a worker held `max_sampled_per_episode` 2,048 for all 100 of its episodes  -  1.30 GB
  at the measured packed-grid size  -  and the run died with `OutOfMemoryError` in a worker and in the
  trainer. `TrainerWorkers` now admits each episode's transitions into the `ChunkReservoir` **as they
  arrive** and releases them, so the trainer's residency is the cap rather than the generation.
  Measured: **10 workers x 100 episodes = 1,000 episodes per generation, 968 and 1,015 turns/s,
  605,495 and 559,084 turns collected, no OOM.** The report's byte accounting reads the retained set
  before the update consumes it, since the buffer is empty afterwards.
- **`issues.md` 26: the animation hypothesis is refuted.** `Game.fixedFrameDelta`
  makes `Game.elapsed` and `Game.timeTotal` deterministic for a run, which is the engine hook that
  entry said was needed before the hypothesis could be tested. Tested with
  `-PspdFixedDelta=0.05`: **the divergence is bit-for-bit identical with the clock pinned** - still
  `DIVERGED at step 95 - USE/0 in SLOT: hp is 6, recording says 7` - so **animation timing is not the
  cause.** `spd.trace` now also prints what a refused step resolved to, which showed that slot 0 holds
  exactly the item the trainer consumed and the binding is right: the 11 refusals are **not** the
  viewer rejecting steps the trainer applied, because **`Replay.Step` does not record whether the
  action was accepted**, so a refusal cannot be told apart from a skipped step in either direction.
  Recording that bit is the next measurement and is not taken.
- **A relative path on the command line resolved against the process working directory, not the
  repository root**, in three places. `CHANGELOG.md` records this as fixed; it was fixed in `verify`
  and `rngtrace` and not in `worldtrace`, `ReplayLauncher --file`, or the trainer's `--out`. A run
  given `--out superintelligence/out/evidence/remeasure-30` wrote to
  `superintelligence/superintelligence/out/evidence/remeasure-30`. All three now resolve from the
  repository root, which is what every documented command already assumes.
- **`gradle :superintelligence:reprocheck`, and `issues.md` 38 localised to floor 2's generator.**
  The open divergence entries needed a reproduction with the per-site draw tally attached, and the
  recording that produced one was sitting in a gate. It records `PARITY-ALPHA/WARRIOR`, writes the
  recording and its tally to `out/evidence/`, and verifies it three times in one process. **The three
  verifications agree with each other exactly** - same step, same `baseDraws` 544, same 175 sites -
  so the recording is not the variable; the difference is between a process that has run an episode
  and one that has not. Diffing the poisoned tally against a fresh-JVM `rngtrace`: **`Maze.generate`
  appears only in the fresh run**, and `MazeConnectionRoom` is what `RegularBuilder` puts wherever a
  `SecretRoom` connects, so the two runs built a different number of secret rooms on floor 2. That is
  not the same floor at a different offset. The per-step count cannot see it because a draw counts as
  base only when its generator is the sole one on the stack, and floor 2 is built on a pushed
  per-floor generator. **Localised, not diagnosed** - which draw on the base stack before the push
  differs is still unknown.
- **`research.md` and `docs.md` named 26 classes at paths that do not exist.** `FogOfWar.java` and
  `ShadowCaster.java` moved to `tiles/` and `mechanics/` in an upstream merge, and the remaining
  references were bare file names that a reader cannot locate a package from. One of them,
  `SPDAction.java`, **was never a class in this repository**: the action the brief calls `SPDAction`
  is `env.ActionMapper`, which issues `HeroAction` itself. Every reference in `research.md` is now
  package-relative, and the two that name a class across a module boundary carry their fully-qualified
  name as well.
- **`doccheck` never checked that a documented class is a class.** It now resolves every Java path
  and fully-qualified class name in `research.md`, `docs.md`, `README.md`, `ENGINE-CHANGES.md` and
  `docs/documentation.md` against `core/src/main/java`, `SPD-classes/src/main/java`,
  `desktop/src/main/java` and `superintelligence/src/main/java`, and fails naming any that does not
  resolve. **48 references across 5 documents, 4,371 source files.** Mutation-tested: changing
  `tiles/FogOfWar.java` to `scenes/FogOfWar.java` fails it and names the path. `doccheck` is
  **4 cases**, from 3.
- **Sampling no longer defeats the recurrent chunk it is supposed to feed.**
  `EpisodeCollector` drew an independent 5% Bernoulli sample per step while `PPO.update` groups
  samples into contiguous runs of `rl.chunk_length` and resets the recurrent state at a gap. At
  p = 0.05 two adjacent steps survive with probability 0.0025 and a 16-step chunk with 0.05^16, so
  outside the 20-step tail every sampled step was backpropagated as a chunk of one and `LSTM.W_hh`
  learned nothing across a timestep. `rl.ContiguousChunkSampler` now draws a block start at
  `rate / chunkLength` and retains `chunkLength` consecutive steps per draw. Measured by
  `samplercheck`: **1,113 retained steps group into 70 contiguous runs, longest 16, no interior
  gaps**, over 20,000 steps. The retained fraction converges on `rate / (1 + rate)` and can never
  exceed the rate, which the gate asserts as a band rather than a tolerance. The collector's chunk
  length travels with the params frame  -  **`Protocol.VERSION` is 5**  -  so a trainer and its workers
- **`./gradlew :superintelligence:verify --args="<file>"` did not work**, and `README.md`
  documents that exact form. `withSubcommand` prepended the task name only when the first argument
  began with `--`, so a bare path reached `Main` as the *command* and printed the usage. It now
  prepends unless the first argument already **is** the command, which is what its own comment said
  it did - so `--args="<file>"`, `--args="verify <file>"` and `--args="--seed x"` all work.
- **The pickup trace moved out of `ActionMapper`.** It was 537 lines against a 500-line rule for
  production code, and the block that took it over was `spd.pickupTrace` instrumentation. It is now
  `env.PickupTrace` with one predicate, `ActionMapper` is 468, and no other production file in
  `:superintelligence` is over 500. `diag/GaeCheck` is 580 and is left alone: test code, where the
  same rule allows 600.
  cannot disagree about it.
- **`gradcheck` no longer fails a parameter whose gradient is below the noise floor.** The noise
  band is the measured disagreement between two step sizes, and a gradient whose magnitude is
  smaller than that band cannot be judged by relative error at all. The band now also carries an
  absolute floor, `8 x |loss| x 2^-23 / step`, which is the error a central difference inherits
  from a float32 loss. Measured: **128 parameters across 8 layers, 48 within 0.02, 80 in the noise
  band**. Removing the `tanh` derivative still fails 13 entries at relative errors of 0.24 to 1.50.
- **A resumed run replays generation 0's seed sequence.** `Checkpoint` restored the generation, the
  Adam moments and the optimiser step count; `SeedPool` was built fresh from the trainer seed, so
  the second half of a run replayed the first half's seeds. A draw is now a pure function of
  `(schedule seed, draw index)`  -  the pool is filled from one derived seed and each draw seeds a
  local generator from the other mixed with its own index  -  and a checkpoint carries four more
  fields: the pool seed, the schedule seed, the draws made and the pool size. **`Checkpoint.FORMAT`
  is 2**, so a checkpoint written before this is refused by name rather than half-read. Gated by
  `seedcheck`, 5 cases.
- **`.env.example` described a run the module does not run.** `SPD_RL_UPDATE_THREADS=4` against a
  compiled default of 1, and seven `env.*` keys missing entirely. `configcheck` now reads the
  example file: every documented key must appear as an `SPD_` variable **and** every value in it
  must match the compiled default.
- **`replayprobe` did not work.** It is registered through `cliTask`, which prepends the task name
  and relies on `Main` knowing it, and `Main` had no case for it  -  the task printed the usage and
  exited non-zero.
- **`README.md` could not be read as text.** Two control bytes (0x08 and 0x00) sat where backticked
  names should have been, so `grep` treated the file as binary, the pre-commit hook's badge check
  skipped it and reported *"Binary file ... matches"* without fixing anything, and the surrounding
  prose read `l.chunk_length`, `pttcheck`, `alueLoss` and `eward.stair_potential_weight` with
  their first characters gone.
- **`ENGINE-CHANGES.md` Section 7 and this changelog were wrong about `Mob.holdAllies`.**
  `Random.shuffle(candidatePositions)` is what the tree has, and it landed in commit `b4f717992`,
  whose message is about `rolloutcheck`. Both documents recorded the change as applied and
uncommitted. The external code review that asked for it to be committed found it already committed.

### Added
- **A second, strided convolution between the grid and the dense trunk.** The trunk's input was the
  12,696 features the first convolution produced, flattened, so **3.25M of a 3.58M-parameter
  network sat in one matrix** and every parallel update reduced 14.3 MB per thread per minibatch to
  add them up. `Network` now runs a 32-filter stride-2 convolution over the first one's output,
  taking the trunk's grid input to **3,200** features. Measured by `updatecost`: **1,403,316
  parameters**, forward 4.95 ms, forward+backward 11.07 ms per sample. `StepCache` carries both
  convolutions' pre-activations, so a chunked backward pass uses each step's own ReLU mask rather
  than the last one computed.
- **`env.sub_mode_progress_only`.** `USE` and `OPEN_INVENTORY` were offered whenever the hero
  carried anything whose default action was not drop or throw, and an equip toggle satisfies that
  test while spending no engine time at all. A hero whose backpack held one unequipped weapon could
  reach the sub-mode, toggle, leave and do it again, every step charged against
  `env.free_step_budget`. Measured on 40 uniform-policy episodes at fixed seeds, same code, only
  the flag differing: **ended `STALLED` 14 of 40 -> 2 of 40**, `deepestDepth` 1 -> 2. `DROP` is
  untouched and setting the key false restores the previous mask exactly. `stallcausecheck` proves
  both halves: `FREE_STEP` is reachable with the loose mask and unreachable with the shipped one.
- **The alchemy pot is reachable headlessly, and `CRAFTED` and `CRAFTED_MEAT_PIE` fire.** The
  blocker had been recorded as "brewing is `AlchemyScene.craftItem`, which needs a renderer"  -  true
  of the scene, false of the outcome. Everything `craftItem` does to the *world* is detach the
  ingredients, spend the pot's energy, brew, collect or drop the result, bump
  `Statistics.itemsCrafted` and restore the quantity; the rest is emitters, a sound, a save and a
  widget refresh. `env.AlchemyAction` does exactly that over the game's own `Recipe.findRecipes` and
  `Recipe.cost`. `Action.ALCHEMY` and `EnvMode.ALCHEMY` expose it: the world mask offers the pot
  only when the hero is adjacent to it and something is brewable, and the slot head enumerates the
  recipes in the game's own order. `CRAFTED` is diffed off `Statistics.itemsCrafted` like `KILL`
  and `SNEAK_ATTACK`; `CRAFTED_MEAT_PIE` is noted by the pot itself, because the game has no
  counter for a meat pie and there is no state to diff. Measured by `modecheck` on a fixture that
  turns a cell beside the hero into a pot and gives it a `Pasty`, a plain `Food` and a
  `MysteryMeat`: **energy 20 -> 14, CRAFTED paid 25.0, CRAFTED_MEAT_PIE paid 100.0**.
  `Action.size()` is 19, so a checkpoint trained before this does not load into it.
- **A recording says how much randomness each step consumed.** `Replay.Step` carries `baseDraws`
  and `baseFingerprint` from `RandomTrace`, under `env.record_rng_fingerprint` (default on: one
  increment and two multiply-xors inside a record call every draw path already makes).
  **`Replay.VERSION` is 4** and **`ReplayCodec.VERSION` is 4**. `ReplayIO.verify` compares them
  first, before position, and names the step and the delta; a second check catches a stream that
  re-converged on the count. A recording written before this carries -1 and is not compared, so the
  committed corpus still verifies.
- **The viewer records cells.** `ReplayPlayer` built its `WorldSnapshot` with `.cells(false)`, so a
  rendered trace carried no terrain, trap, plant, heap, transition, fog, visited-set or
  line-of-sight record. `replay.ViewerWorldSnapshotBuilder` owns the decision now. Measured on
  `duelist-death-last.replay`: **1,003 cell records per step on both sides, 0 differing at steps
  93, 94, 95 and 96**  -  so `issues.md` 26's extra 1 HP is neither the terrain nor a trap, a plant,
  a heap, a transition, the fog, the visited set nor a mob. Evidence in `out/evidence/issue-26/`.
- **Forty-seven reward weights and curriculum bounds are settings rather than Java literals.**
  `reward.curse_removed_reward` 1.5, `reward.equip_too_strong_penalty` -2.0,
  `reward.identified_reward` 0.5, `reward.curse_equipped_penalty`, `reward.cured_debuff_reward`,
  `reward.eaten_early_penalty`, `reward.menu_noop_penalty`, `reward.level_up_reward`,
  `reward.strength_gain_reward`, `reward.gold_lost_factor`, the four `reward.item_value_*`,
  `reward.boss_slain_factor`, `reward.max_hp_gain_cap`, `reward.curriculum_fade_start_depth` 3,
  `reward.curriculum_fade_end_depth` 10, `reward.craft_reward`, `reward.craft_meat_pie_reward`,
  `trainer.push_retries`, and the boolean `env.sub_mode_progress_only` and
  `env.record_rng_fingerprint`. Every value is unchanged; what changed is that a run can be told
  what they are and a config file can change them.
- **Three gates, all in `gates`:**
  - `samplercheck`, 7 cases. Contiguous block sampling that hits the rate, a tail retained whatever
    the rate, a cap honoured exactly, 0 and 1 as real settings, the trunk downsampled, and a
    collector that keeps whole blocks at 16 while one built at 1 keeps none.
  - `seedcheck`, 5 cases. A draw is a function of its index, the same seed draws the same sequence,
    two trainer seeds differ, a resumed pool continues the interrupted sequence, and a checkpoint's
    `Meta` carries the schedule.
  - `doccheck`, 4 cases. No markdown under the module carries a control byte, every gate is
    reachable either through `Main`'s dispatch or a `mainClass` of its own and every `cliTask` has a
    case in `Main`, `README.md`'s gate count matches the `gates` task, and **every Java path a
    document names resolves against the four source roots**.

### Changed
- **`gates` is 33 checks and `verifyall` is 34**, from 30 and 31. `configcheck` is 14 cases and 86
  keys. `verifycheck` is 9. `collectcheck`'s wire case carries the RNG fingerprint and requires it
  on every recorded step.
- **The module carries no comments at all.** The post-commit hook has stripped `//` since it was
  installed; 18 block and javadoc comments across 15 files, the GPL header copied into
  `replay/WorldSnapshot.java`, and every `//` in `build.gradle` are now gone as well  -  **1,086 lines
  removed, 10 added**. Game files under `:core` and `:SPD-classes` keep their licence headers:
  those are upstream's legal notice rather than this module's prose.
- **`README.md` says one thing about depth.** It carried "Nothing has reached depth 2" beside
  "`bestDepth 2` in 9 of 30 generations" beside "the first depth-2 run in this project's history".
  It now says depth 2 is reached, that three repeats of one identical config put `bestDepth` at 2, 1
  and 2, and that `bestDepth` on its own is a coin flip.
- **`README.md`'s "Known approximation" is about what it is actually truncated on.** It said the
  recurrent gradient is truncated at length one while the status table two screens above said it is
  not. It now states the window: `rl.chunk_length` steps against an advantage support of
  `1/(1-gamma*lambda) ~= 17`, plus the fixed-width observation window and the state-diffing reward.
- **`README.md`'s stale counts corrected against the code:** `configcheck` 14 cases and 87 keys (was
  11/64 in one place and 10/63 in another), `rewardcheck` 29 (was 13), the properties file 87 keys
  (was 35), `reward.kill_reward` 150.0 and `reward.sneak_attack_reward` 300.0 (were 12.0 and 22.0).

### Measured
- **The 30-generation re-measurement, repeated after the guide-page fix: the policy got *worse*, by
  about 3 sigma, and reached floor 2 in 0 of 960 episodes.** The same configuration as the run
  `issues.md` 27 measured and the one this file recorded as the first run to clear its own error bar:
  8 workers x 4 episodes, 4 update threads, seed 20261016, `train.random_seed_rate=0`, every other
  default unchanged. 30 generations in **29m13s**.

  | | generations 0-14 | generations 15-29 | difference |
  | --- | --- | --- | --- |
  | `meanScore` | **-3855.49** sd 185.8, sem 48.0 | **-4037.81** sd 114.6, sem 29.6 | **-182.32 +/- 56.4** |
  | `meanObjectiveScore` | -3128.40 sd 201.7, sem 52.1 | -3382.06 sd 131.4, sem 33.9 | **-253.66 +/- 62.1** |
  | `meanTurns` | 542.79 | 758.65 | **+215.86** |
  | `depth>=2` | 0.0% | 0.0% | **0 of 960 episodes** |

  **Against `+134.49 +/- 52.4` on the same configuration before the fix, this is the opposite sign at
  a similar magnitude.** The earlier result did not reproduce, and the honest reading is that a
  30-generation run on this configuration does not clear its own error bar in either direction - the
  run `issues.md` 27 measured and this one are two samples of a quantity whose spread is larger than
  its trend.

  **It is worth saying plainly that the fix itself changed the training distribution.** The
  `Document` reset makes every episode's floors a function of its seed alone, where before they were
  a function of the seed *and* whichever guide pages an earlier episode in the same worker had
  collected. That is the correct behaviour and it is also a different curriculum, so the regression
  and the fix are not separated by this run.

  **And the run answers `TODO.md` §1.** The policy is learning to **live longer** - `meanTurns` +40%,
  with `death` flat at 56% and `stalled` flat at 6%, so a third of every generation now ends on the
  turn limit - and it is getting worse on everything the objective names. The shaped exploration
  terms did improve, +11.98 to **+26.54** per episode on the `exploration` type and -737.54 to
  **-679.44** on `combat`, which is about +72 per episode of shaped gain; the extra 216 turns cost
  more than that at `turn_cost` 1.0. `STAIR_POTENTIAL` telescopes, so a rising net means the hero
  finishes closer to the exit than it started - **and 0 of 960 episodes ever reached it.** That is
  `TODO.md` §1's candidate, confirmed rather than assumed: the policy does not fail to want the
  stairs, it fails to *walk to them*.

  Evidence: `out/evidence/descend-30.csv`, `out/evidence/descend-30-full.log`.
- **`issues.md` 26: both sides take the hit, and one roll differs.** A tripwire in `Char.damage`
  records every hit the hero takes with the engine time, the health going in, the number, the
  source and the first frame outside `Char` and `Actor`. Run on `duelist-death-last.replay` through
  the headless verifier and through the real viewer, the traces are **identical for 24 lines and
  then**:

  ```
  headless  [HERODMG] turn=91.0 hp=7 dmg=0 src=Snake via=Hero.damage:1683
  viewer    [HERODMG] turn=91.0 hp=7 dmg=1 src=Snake via=Hero.damage:1683
  ```

  **So the entry's reading is refuted, and so is its own alternative.** Nothing is spent and
  nothing is skipped: one snake attack lands on both sides, at the same engine time, with the same
  health going in and the same source, through the same line - `Hero.damage:1683` is
  `super.damage( dmg, src )` - and the **number arriving there differs, 0 against 1**.

  **And that is why every instrument this entry reached for failed.** `baseDraws` and
  `baseFingerprint` are compared per step, and both were already measured equal on both sides at
  every step. A divergence *inside* a step is invisible to a comparison taken at step boundaries,
  which is the same class of miss as this project's other seven: a green is a claim about what was
  checked, and "equal at every step" is a claim about step boundaries.

  **What is left, and it is smaller than the entry was.** The fault is upstream of `Char.damage`, in
  a computation that consumes randomness, on one attack at engine time 91.0. The next measurement
  is to take `RandomTrace.siteLog()` - the ordered form this release adds - on **both** sides
  around that window and read the first draw at which they part, rather than a per-site tally,
  which cannot see order. Evidence: `out/evidence/issue-26/herodmg-diff.txt`.
- **`issues.md` 37 re-measured after the fix: it did not recur in its old form and reproduced in
  its own.** A two-generation run, 2 workers x 2 episodes, `--record-every 1`, wrote three recordings
  and **two of the three verify exactly**:

  ```
  ZVI-KMW-HKC-r2.dat  OK
  ZVI-KMW-HKC-r3.dat  OK
  LBS-VPS-LZG.dat     [ERROR] replay diverged at step 1124 of 1125
                      rng baseDraws diverged at step 1124: replayed 637, recorded 639 (delta -2)
  ```

  **That is `issues.md` 37's exact signature** - a negative delta at the last step of the recording,
  so the recording drew more - on a different seed and a different network. The historical
  `NRF-TFY-RXG.dat` fails identically, which says only that it was written before the fix under the
  leaky semantics.

  **What the fix did narrow, on measurement.** Two verifications of one file agree exactly, so the
  verification perturbs nothing. `paritycheck` runs 32 recordings across 32 episode boundaries in
  one process and is green, so an episode-to-episode leak the scripted policy reaches is excluded.
  What is left is reached by the **trained** policy and lives in the process that *made* the
  recording, and no instrument here reads across a process boundary yet.

  **The next measurement is wiring rather than instrumentation**: enable `RandomTrace` attribution
  inside the worker and dump the per-episode site and generator logs, then diff them against a
  verification of the same file. `RandomTrace.siteLog()` and `generatorLog()` already exist, so this
  is wiring rather than new instrumentation. Evidence: `out/evidence/issue-37-recheck.txt`.
- **`reprocheck --args="baseline"`, and the call site `issues.md` 37 and 18 have been asking for.**
  The control mode verifies the saved recording in a fresh process. Reading `SecretRoom`'s
  per-region secret-room budget - a process static consumed as floors are built - after each
  verification: **the fresh process's first verification spends one region-0 secret and the second
  spends none, and the second diverges at step 256.** The draw that decides it is
  `SecretRoom.java:79`, `Random.Float() < secrets % 1f`, which for floor 2 is `2 / 3 = 0.667` - so
  **one draw decides whether floor 2 has a secret room at all**, and a floor with one more is a
  different layout, a different `MazeConnectionRoom`, and different cells under the hero.
  **That is not the cause and neither entry closes:** the draw lands differently because floor 2's
  per-floor generator starts at a different position, which depends on draws made before the push.
  The three verifications inside one process agree exactly, so the verification perturbs nothing. The
  next measurement is one counter - the base-stack draw position immediately before
  `Dungeon.seedForDepth` pushes floor 2's generator.
- **`issues.md` 22 closed, and `issues.md` 20 re-measured.** 15 generations, 8 workers x 4 episodes,
  4 update threads, seed 20261016, `env.sub_mode_progress_only=true`, `reward.profile=depth_only`:

  | | |
  | --- | --- |
  | `meanScore`, first 7 generations | -2941.16 sd 109.8, sem 41.5 |
  | `meanScore`, last 8 | -2783.94 sd 84.0, sem 29.7 |
  | difference | **+157.22 +/- 51.0** |
  | `depth>=2` share of episodes | **0.4% -> 2.3%** |
  | episodes reaching floor 2 | **7 of 480**, against 0 of 960 in the `default` 30-generation run |
  | `bestDepth` 2 | 5 of 15 generations, against 5 of 31 |
  | endings | `DEATH` 479 (99.8%), `STALLED` 1, `TURN_LIMIT` 0 |

  **22 is closed**: +157 against an error of 51 is about 3 sigma, and the movement cannot be
  exploration because under `depth_only` `EXPLORE` pays zero. **20 stays open**  -  the same conclusion
  with a new number: 99.8% of episodes still end in death, and a mean score of -2,857 against a
  -2,500 death penalty is a policy that has learned to die cheaply rather than one that has learned
  to descend. Evidence: `out/evidence/depth-only-postmask-15.log`.
- **`issues.md` 27 closed.** `train.WindowStatistics` answers the window mean, the **sample** standard
  deviation, the standard error and the quadrature error on a two-window difference; `MetricsHistory`
  splits a run in half and prints both windows with `sd`, `sem` and `delta +/- error`, plus an
  objective-only score and a `depth>=2` share of **episodes** rather than generations. `graphcheck` is
  7 cases and asserts the arithmetic on a deterministic fixture: six scores with mean -3450 give
  `sd 104.88`, `sem 42.82`, difference error `59.16`. The first run the instrument produced is what
  closed 22.
- **The 30-generation re-measurement, and the first run in this project's history whose movement
  clears its own error bar.** 8 workers x 4 episodes, 4 update threads, seed 20261016,
  `train.random_seed_rate=0`, every other default unchanged - the same configuration as the run
  `issues.md` 27 measured, now with the contiguous chunk sampler, the smaller trunk, the sub-mode
  mask and the alchemy pot in it. Split into first and last fifteen generations:

  | | generations 0-14 | generations 15-29 | difference |
  | --- | --- | --- | --- |
  | `meanScore` | **-4110.58** sd 164.5, sem 42.5 | **-3976.09** sd 119.0, sem 30.7 | **+134.49 +/- 52.4** |
  | `meanObjectiveScore` | -3403.44 sd 173.0, sem 44.7 | -3337.75 sd 142.6, sem 36.8 | +65.69 +/- 57.9 |

  **+134 against an error of 52** is about 2.6 sigma, and the previous run's headline was +1.6
  against a per-generation sd of 98 to 138. The direction is real and the band is the one
  `issues.md` 27 said a change had to clear.

  **And it is not yet the objective.** `meanObjectiveScore` - the reward restricted to `depth_only`'s
  terms - moved +65.69 against an error of 57.9, which is **not** significant, and
  **`depth>=2` is 0.0% in both windows: 0 of 960 episodes reached a second floor.** So the score
  improved while descent did not move at all, and the two-window report says which of the two it is.
  Term fire counts in the last generation, generation-wide across all 32 episodes: **72 kills,
  1,320 pickups, 0 talents spent, 0 crafted.** `STALLED` fell to 208 of 960 and every stall that
  remained was `FREE_STEP` - the sub-mode mask working, the free-step budget binding.

  `endDEATH` 750, `endSTALLED` 208, `endVICTORY` 0, `endTURN_LIMIT` 0, `bestDepth` 1 in **30 of 30**
  generations. Both recordings the run kept verify exactly, so `issues.md` 37 did not recur on it.
  Evidence: `out/evidence/remeasure-30.csv`, `out/evidence/remeasure-30.log`.
- **Which stall guard binds, measured rather than assumed.** `TODO.md` 1 asked whether
  `env.free_step_budget` (250) or `env.stall_limit` (120) is the binding constraint now that the
  sub-mode mask has changed. Ten generations x two settings, everything else identical:
  `out/evidence/free-step-budget-confirm.txt`. At 120, **25% of episodes end on it and every stall is
  `FREE_STEP`**; at the shipped 250 it does not bind at all - the re-measurement reports 208 stalls of
  960, all `FREE_STEP`, against `DEATH` 750. **`stallLimit` is not the constraint**, the mask has
  already removed the equip/unequip loop that used to make the budget dominate, and what ends an
  episode is the hero dying or the budget. Turns per episode move **313 against 382**, which is the
  price of ending a quarter of them early. The generation report now prints the per-cause breakdown,
  so a run says which guard bound instead of reporting `stalled` as one word.
- **`issues.md` 37 reproduced on a fresh run, and localised.** A two-worker, two-episode,
  two-generation run with `train.record_every=1` wrote two recordings. One reproduces twice,
  identically. The other does not, identically on both runs:

  ```
  [ERROR] replay diverged at step 1421 of 1422
          rng baseDraws diverged at step 1421: replayed 745, recorded 747 (delta -2)
          action SEARCH slot 0 mode WORLD
  ```

  Before this cycle that recording would have reported a position, health or clock divergence and
  nothing about the stream. It now says the two sides had already parted in the generator, that
  **the recording drew more** - so the worker is the side making the extra draws - and that the
  step reaching it is a `SEARCH`, which `issues.md` 33 has already measured as the most
  engine-time-expensive action in the game. `baseDraws` is cumulative and does not say which call
  site, so nothing is diagnosed; `rngtrace` with `-Dspd.rngTrace` is the next measurement and is
  not taken. Evidence in `out/evidence/issue-37-smoke/`.

### Not done
- **`INTERACT` still cannot pick an item up off the cell the hero is standing on**, and the attempt
  to fix it produced a better reproduction than either open divergence entry has.
  `ActionMapper.pickInteractCell()` scans offsets 1..8 and `handleCell()` refuses a non-adjacent cell,
  so the external review's plan for it was only half implementable. Making both accept the hero's own cell turns
  `paritycheck` **red, deterministically**:

  ```
  ./gradlew :superintelligence:paritycheck -PparityArgs="--seeds 1 --heroes 1 --turns 400" --rerun-tasks
    PARITY-ALPHA  WARRIOR  357  303  -315.340  DIVERGED at 256: position: replayed 500, recorded 1301
  ```

  One seed, one hero, record then verify twice - and the same file reproduces in 357 steps in two
  fresh JVMs. **The pickup completing is the cause, not the cell the action resolves to**: admitting
  the own cell only when a heap is there still fails, and checking the own cell while `handleCell`
  still requires adjacency is green. `issues.md` 38, with the recorded trajectory and an A/B table.
  The `ActionMapper` change is **not committed**, because `paritycheck` is red without it and green
  with it reverted, and a committed tree has to be green.
- **`rolloutcheck` is still the one flaky gate, re-measured at 1 in 8 with the new comparison and unchanged.**"n"n  Seven of eight consecutive runs green, so recording `baseDraws` has not made it flakier. The one"n  failure now reports `rng baseDraws diverged at step 57: replayed 290, recorded 298 (delta -8)`"n  instead of a different cell at step 54, because `ReplayIO.verify` checks the stream first. That is"n  a direction and not a diagnosis: the count is cumulative and says nothing about which call site made"n  the extra draws. `issues.md` 18 records it.

- **`Dense.matvec` is not vectorised with `jdk.incubator.vector`.** The incubator module works on
  this JDK - `SPECIES_PREFERRED` reports 8 lanes here - so this is not a toolchain problem. The dense
  layer the review's sketch targets is **17.0% of the forward pass** by multiply-accumulates
  (`trunk`, 4,567 x 256, against 6,875,456 for the whole forward), and forward is 4.95 ms of an
  11.07 ms update, so the whole of it is **7.6% of an update**. The part worth vectorising is the
  convolution at **79.9%**, whose `Conv2D.forward` inner loop strides by `col.cols` over a row-major
  im2col buffer - the worst layout for a vector unit - and winning there means restructuring
  `Conv2D` rather than replacing a scalar loop in `Dense`. Four build sites would need the module
  flag, including `javaclint`, whose `-Xlint:all -Werror` meets the incubator module's mandatory
  warning. The arithmetic is in `REJECTED.md`.
- **The eleven sound-pitch draws stay on `Random`.** Ten of them, counted; the eleventh is a
- **The eleven sound-pitch draws stay on `Random`.** Ten of them, counted; the eleventh is a
  `Random.oneOf` over sound ids and not a pitch. One line each, and moving them changes how many
  values a footstep consumes, which invalidates all twenty committed recordings  -  including
  `duelist-death-last.replay`, the fixture `issues.md` 26 is diagnosed against. They are symmetric
  across both environments, so they cannot separate them and cannot cause a divergence. See
  `REJECTED.md`.
- **`MENU_NOOP` stays unwired**, for the reason already measured rather than a new one: every
  sub-mode action either advances the engine clock or leaves the sub-mode, and `modecheck` now
  covers all seven modes and the claim still holds.
- **The observation grid is still a fixed 48x48 window**, so 419 of 1,040 measured floors are
  clipped on at least one axis. Ego-centring it is an encoder change that invalidates every
  checkpoint and belongs with the next measurement.

### Not proposed for commit, and measured anyway
- Nothing. `Mob.holdAllies` was the only such entry and it is committed  -  see Fixed.
- **A dense signal for the objective: potential-based shaping towards this floor's stairs.**
  `gamma*Phi(s') - Phi(s)` with `Phi` the negative breadth-first distance to the exit,
  `reward.stair_potential_weight` 2.0. Floor 1 is several hundred walkable tiles and a random walk
  onto the exit succeeds about 0.1% of the time, so across 5,360 episodes `meanDepth` was 1.001 -
  a descent was not merely unrewarded but unreachable. The shaping term telescopes over an episode,
  so a round trip pays nothing however many times it is repeated, and the only way to earn is to
  arrive. Measured by `rewardcheck`, which is 26 cases: 4 steps closing the gap pay **+8.12** and 4
  steps opening it cost **-5.82**, and a round trip nets **2.30** where a farmable reward would net
  the gross. Zero turns it off.
- **`obs.GridChannel.EXIT_BEACON`**, a memory plane that lights the floor's stairs once the hero has
  stood where they can be seen. `TRANSITION` only lights while they are in view, so a hero that walked
  past and away had no channel carrying the fact - which is exactly what the agent needs and least
  often has in front of it, and exactly what the recurrent gradient now has to carry. Not lit from
  generation: painting it immediately would hand over the objective for free.
- **`Action.TALENT` and `EnvMode.TALENT`**, so a talent point can be spent headlessly. Spending was
  UI-only (`TalentButton` -> `TalentsPane` -> `WndHero`), so `RewardTerm.TALENT_UPGRADE` - 400.0, one
  of the largest payouts in the reward function - could never fire, and the first point arrives at
  level 2. `env.TalentPicker` enumerates what the game would offer, in the game's order.
- **`gradle :superintelligence:freeactioncheck`**, a gate, 7 cases, mutation-tested both ways.
- **`gradle :superintelligence:bpttcheck`**, a gate, 7 cases. Its first case is constructed so the
  answer is forced: the loss sits on the second step only, so the sum of the isolated steps is exactly
  the isolated gradient of the second. Comparing two gradient *norms* was tried first and was measured
  to let the mutation through.
- **`viewcheck` gates the two viewer diagnostics that were verified by running them and gated by
  nothing.** `-Dspd.replayContinueOnDiverge` and `spd.hidden` are both in `issues.md` 29 with a
  measured answer and no gate, so either could stop working without anything going red.
  `spd.replayContinueOnDiverge` is checked on the one recording that diverges - **100 steps applied
  against 95 without it**, and dropping the flag fails the check with both runs reporting 95.
  `spd.hidden` is checked **without ever opening a window**: a new `--probe-config` mode calls
  `ReplayLauncher.windowConfig()` and halts, so the property is read and printed with no
  `Lwjgl3Application` constructed. A gate that took over the desktop to prove a flag was wired is a
  gate nobody runs. Both run whether or not the corpus is green, so a corpus failure cannot hide one.
- **A gate for the policy push that issues.md 28 fixed and could not gate.** It asserts that no
  single write carries more than `ipc.push_chunk_bytes`, that the bytes arrive identical, that a
  payload of exactly one chunk is one write, that an empty payload writes nothing, that a stream
  failing twice is retried rather than abandoned, and that a stream failing for ever is refused
  naming what failed and how much. Reinstating the unchunked write fails the first case with the
  measured size; dropping the retry fails the fifth. `trainer.push_retries` is now a setting rather
  than a private constant, which is what lets the fifth case run in 250 ms.
- **`gradle :superintelligence:curriculumcheck`**, a gate, 5 cases, and the first measurement of
  whether the shaping fade does anything. `curriculumcheck` says **1.0 up to depth 3, 0.0 from depth
  10**, strictly between them in between, monotone across forty floors; that a generation's `shaping=`
  is the mean of its episodes' own scales (**0.6787** over depths 1, 2, 3, 7, 12); and - driving real
  descents through `Level.activateTransition` - that a run reaching **depth 6** carries a shaping
  scale of **0.6064** in both `SPDEnv.curriculum()` and `RewardLedger`. Removing
  `curriculum.observe(depth)` from `SPDEnv.onFloorTransition` fails two of the five.
- **A `.env` file is read by the module.** It sits between the properties file and the process
  environment, which is where the documentation has always said it sits; it used to sit nowhere, so a
  developer who skipped the shell one-liner ran with settings they did not believe they were using.
- **Twenty-six settings that were Java literals.** Worker JVM heap and GC pause, the pipe and weight
  push chunk sizes, the episode tail length, the gradient clip and Adam's three constants, the value
  loss weight and residual ceiling, the random-seed leak rate, the checkpoint and record intervals, and
  the dialog aging step. `configcheck` is now 13 cases and 64 keys.
- **`env.max_slots` is 96, the game's own ceiling.** It was 32, which silently truncated two thirds of
  what the hero can carry; the truncation was invisible rather than refused, because the head is a
  fixed-width window and everything past it simply was not in the observation. This widens the network's
  input, so it invalidates checkpoints trained at 32.
- **`--replay-group <id>`: a run's recordings are its own group, in the catalogue and on disk.**
- **A gate for `Main.rollout`,** the command's own option handling rather than the collector
  underneath it. `issues.md` 31 recorded that `rolloutcheck` guards the path training uses and that
  `Main.rollout` is a separate path with no gate over it - which is where a real regression landed
  before, an empty-seed guard that rejected both the flag *and its absence*, making random seeds
  unreachable. `rolloutcheck` drives `cli.RunCommand.execute` in process, so what is under test is
  the command's empty-`--seed` refusal, the resolved seed reaching the recording, the `--save` round
  trip and `--max-turns` reaching the environment. The command body moved out of `Main` into
  `cli.RunCommand`, which is what made it callable at all.
- **`javaclint` is in `gates`.** It was a task a developer had to remember to run, so the six warnings
  it had been reporting survived; a lint that is not a gate is a lint that does not happen.
- **`configcheck` reads `superintelligence/build.gradle`**, which is the one file in the module that
  decides a setting without being one. See the first entry under Fixed.

### Not proposed for commit, and measured anyway
- **`Mob.holdAllies` shuffles with `Collections.shuffle`**, which ignores the game's seeded generator.
  It is the one site Section 3 of `ENGINE-CHANGES.md` records as missed. The fix is one line -
  `Random.shuffle(candidatePositions)` - and it is **applied and uncommitted**, because
  `instructions.md` Section 12.3 keeps engine *logic* changes out of a commit until they are proposed.
  Measured on the change: `paritycheck` 32 recordings over 8 seeds replay exactly twice in one
  process, all 30 gates green, and `:desktop:viewcheck` unchanged at **19 of 20** with the same single
  failure as before - `duelist-death-last.replay`, which is `issues.md` 26. What it changes in a game
  is the gameplay RNG stream on any floor that holds an ally, which is the risk Section 12.3 names.

### Fixed
- **Three reward terms that were declared, plumbed and never emitted now fire.** `docs.md` asks
  for two of them and `RewardTerm` declared five.
  - **`CURSE_REMOVED`** pays **1.50** when a carried, known-cursed item stops being cursed *without*
    leaving the backpack. The "without leaving" half is what separates it from a drop: the diff
    compares the cursed-carried count against the carried count, and a drop moves both while an
    uncurse moves only the first.
  - **`EQUIP_TOO_STRONG`** pays **-2.00**. The game does **not** refuse an equip for insufficient
    strength - `Armor.STRReq` and `Weapon.STRReq` are an encumbrance and `Hero.drRoll` charges two
    points per point of shortfall - so the state to count is the shortfall itself, which is also
    exactly what `docs.md` lists under what the agent should be punished for.
  - **`MENU_NOOP` is left unwired, and the reason is measured rather than guessed.** A gate drives
    sub-mode actions and records that **every one either advanced the engine clock (0 of 60) or
    left the sub-mode (60 of 60)** - a refused slot action falls back to `WORLD` rather than sitting
    in the mode it was issued from. The state the term names does not exist in this environment, and
    an emission site that can never fire is `KILL`'s original sin. The case goes red the day a
    sub-mode action does nothing, which is the day the term can be written.
  - **`CRAFTED` and `CRAFTED_MEAT_PIE` are left unwired for the same reason.** Brewing is
    `AlchemyScene.craftItem`, which needs a renderer, and the headless environment has none -
    `ENGINE-CHANGES.md` records the same fact for `AlchemyScene`'s item drop. There is no state diff
    to take, so there is no emission site to take.
  `rewardcheck` is **29 cases** and both new sites are mutation-tested: zeroing `CURSE_REMOVED`
  fails with *"recorded 1 time(s) paying 0.0"*, zeroing `EQUIP_TOO_STRONG` fails with *"paid 0.0"*.
- **`shaping=` under the generation report was a constant with a label on it.** `Trainer.curriculumScale()`
  returned `1f`. The curriculum itself was wired - `SPDEnv.onFloorTransition` calls
  `curriculum.observe(depth)` and pushes the result into the ledger - so the dashboard reported a
  number the run had never used. It is now the mean over the generation's episodes of the scale each
  one actually priced its shaping terms at, and `curriculumcheck` measures it. **The fade was never
  inert, and it is still at 1.0 for any run that has not passed floor 3**, which is every run in this
  project's history. `TODO.md` 2 and 5 said the opposite of `README.md`; `README.md` was right.
- **A gate whose failures went to a list nobody read.** `CurriculumCheck` had its own `failures`
  list and statically imported `RewardFixtures.fail`, which appends to *that* class's list, so the
  two descent cases failed into a sink `main` never read and the gate printed `[OK] 5 checks passed`
  over them. Every gate this cycle touched now reports through one `GateReport`, so there is a single
  list in the module rather than one per file that has to be the right one.
- **Two places decided one run's heap and one of them was unreachable.** `worker.heap_min`,
  `worker.heap_max` and `worker.gc_pause_ms` are documented settings, they reach every worker JVM,
  and `superintelligence.properties` compares them against the compiled defaults - but the trainer
  process itself is launched by a Gradle task whose `-Xms256m`, `-Xmx1536m` and
  `-XX:MaxGCPauseMillis=200` were literals, so setting them changed the workers and not the process
  that pushes weights to them. The build script reads `SPD_WORKER_HEAP_MIN`, `SPD_WORKER_HEAP_MAX`
  and `SPD_WORKER_GC_PAUSE_MS` now, with the compiled default as the fallback, and `configcheck`
  holds the contract in both directions: each name must appear, and each literal must not.
- **21 of 64 documented settings were never proven reachable, and the check said all 64 were.**
  `configcheck` compares each key in `superintelligence.properties` against the compiled default, and
  `compiledValue` knew about 43 of them; the other 21 took `continue` on a null, which is a skip and
  not an agreement. The reachability case did the same, so `worker.heap_max`, `rl.chunk_length`,
  `reward.stair_potential_weight`, `ipc.push_chunk_bytes`, Adam's two betas, the four value-loss keys
  and the rest were counted inside a green that read "all 64 documented keys change the setting they
  name". All 21 are mapped and given a sentinel now, and **a key with no compiled value is a
  failure** in both cases rather than a line skipped. This is the seventh instance this project has
  recorded of a green that was a claim about less than it appeared.
- **Five files over the project's 500-line limit**, split by functional boundary, which is what the
  limit is for. `diag/RewardCheck` (1,354) is a runner plus `RewardTerminalCheck`,
  `RewardDescentCheck`, `RewardCombatCheck`, `RewardShapingCheck` and the shared `RewardFixtures`;
  `diag/ReplayCatalogCheck` (783) is a runner plus `ReplayCatalogListingCheck`,
  `ReplayCatalogGroupingCheck` and `ReplayCatalogFixture`; `diag/CollectCheck` (615) is a runner plus
  `CollectWireCheck` and `CollectTrace`; `diag/ConfigCheck` (542) is the cases plus `ConfigDefaults`;
  and `Main` (506) is a dispatcher plus a `cli` package - `CliOptions`, `Cli`, `RunCommand`,
  `VerifyCommand`, `RngTraceCommand`, `FixtureCommand`. Every file in `:superintelligence` is now
  under 600 logical lines.
- **`gradcheck` reported finite-difference noise as a wrong gradient.** The relative error was measured
  against a denominator that can be arbitrarily small, so a gradient of 1.2e-4 read to an absolute
  accuracy of 2.8e-5 was reported as 22% wrong. The noise is now **measured** - the same central
  difference at two step sizes, whose disagreement is the noise - and an entry passes when the analytic
  gradient agrees to within it. A genuine defect reproduces at every step size: removing a `tanh`
  derivative fails 5 entries with relative errors of 0.23 to 0.50 against noise of 0.001 to 0.02.
- **The recurrent gradient was truncated at length one.** Every sampled step was backpropagated in
  isolation with `dPrev` and `dCell` cleared, so no gradient crossed a timestep and `LSTM.W_hh`
  received nothing at all for holding information forward - the whole point of a recurrent layer in a
  partially observed grid game. The update now groups the batch into contiguous runs of up to
  `rl.chunk_length` (16) steps and backpropagates each run in reverse without clearing between steps.
  Measured on the gate's fixture: a two-step chunk's LSTM gradient differs from the sum of its steps'
  by **63.7%**, and reverting the accumulation drops that to **0.00000**.
- **The critic was asked to fit returns in the thousands.** Raw returns ran to -3000 for a stall and
  +1800 for a descent, `valueLoss` measured 12,432-31,323, and the gradient that produced flowed into
  the trunk the actor shares - where global clipping then squashed the policy's update. Value targets
  are now normalised by a running scale (`rl.normalise_values`), the residual is clipped, and the loss
  is Huber. A batch of -3000 and +1800 now normalises to at most 1.0.
- **A stale recurrent state in the replay.** Each transition carried the state the *rollout* decided
  under, and the update replayed it through weights that have moved since generation 0. A chunk now
  replays its own forward pass in order, so the chain is the network's own.
- **`REST` advanced no engine time, 323 times out of 326.** The rest turn is taken by the rest branch
  of `Hero.act`, and the drain can return before the hero is picked again, so a rest moved nothing. It
  now spends `Actor.TICK` through `spendAndNext`, which clears readiness, and hands control back rather
  than leaving the hero resting, because that branch never calls `ready()`.
- **A menu could be opened and cancelled for ever without the world moving.** `OPEN_INVENTORY`, `USE`
  and `DROP` are the only entries into a sub-mode and all three cost nothing, and `CANCEL` is the only
  way out of two of them, so the pair is a loop that advances no engine time at all - and every step of
  it is charged against `env.free_step_budget`, so 100% of episodes ended `STALLED` at turn ~120 of
  the 1500 granted. After a zero-time exit the next `WORLD` mask refuses all three for exactly one step.
- **An item that creates a mob left it with no sprite, and killed the worker - now committed and gated.**
- **A free-action loop was charged and not bounded, and the charge did not stop it.**
- **A descent pays for a new floor, not for going down a stair.**
- **Six compiler warnings, and nothing was holding the module to zero.** `javaclint` compiles the
  module with `-Xlint:all -Werror` and reported a `this` escape in `PPO`'s field initialiser, a
  possibly-lossy `double`-to-`int` compound assignment in `ReplayIO.verify`, two static members
  reached through an instance expression in `SPDEnv` and `Quickslots`, a redundant cast in
  `Trainer.writeParams`, and the deprecated `Graphics.getRawDeltaTime`. Two of them were worth more
  than a lint: the `PPO` one is a field holding a reference to its own constructor's argument, and the
  `ReplayIO` one was an accumulator of the per-step reward that **nothing ever read**, so `verify` had
  been summing a total and discarding it since the wire was introduced. `ShardedUpdate` now takes the
  `PPO` per call rather than storing one, which is the same fix without a lazy initialiser.
- **A run now shows a progress bar, and a script means nobody types a path.**
- **The viewer catalogue no longer goes through gradle.**

### Changed
- **`rewardcheck` is 29 cases**, from 23.
- **The spatial grid is bit-packed on the wire.** Every plane is 0 or 1, so a byte per cell held eight
  times the information it carried, and the grid was 90% of a transition: 50,688 bytes down to
  6,336 at 22 planes over 48x48. Lossless, and `gaecheck` holds both halves - that it round-trips
  exactly, and that it is still eight times smaller, so a packing that quietly stopped compressing
  would fail.
- **`Protocol.VERSION` is 4.** The transition frame carries the episode id and step index, and the
  params frame carries the tail length; a version-3 pair would read the episode id as an action index,
  which is a plausible action on every step and so trains on noise rather than throwing.
- **`gates` is now 30 checks and `verifyall` is 31**, with `pushcheck`, `curriculumcheck` and
  `javaclint` added. Every document that counted them has been corrected: `README.md` said
  "twenty-six", `testing-guide.md` said 24, and `docs/documentation.md` said twenty-four and named
  24 of them.
- **`configcheck` is 13 cases and 64 keys,** up from 10 and a count of 43 that was printed as 64.
- **`.env.example` was describing pre-rescaling values** - `depth_reward` 25 against the compiled
  1800, `turn_cost` 0.002 against 1.0, `death_penalty` 100 against 2500, `max_slots` 32 against 96 -
  so copying it configured a run the module does not run. Every value now matches the compiled default.

### Measured
- **`rolloutcheck` is flaky, and re-measuring it moved both the rate and the signature.**
  Eight consecutive runs: **1 failure in 8**, against the 1-in-30 this entry recorded before. The
  failing case is the original random-seed one, not one of the four added since, and the divergence
  is **on position** - the hero at a different cell from step 54 of 60 - where `issues.md` 26 and 37
  are both one-turn or one-point deficits. `checkAnAbsentSeedFlagIsAccepted` also runs a random-seed
  episode but only asserts steps came back, so it cannot fail this way; the exposure is nonetheless
  at least double what it was, because the gate now runs two random-seed episodes rather than one.
  **This makes `gates` itself flaky**, which is recorded rather than smoothed over: a red `verifyall`
  a ninth of the time trains people to re-run it, and a re-run that comes back green is what these
  gates exist to break. Until it is diagnosed a green `gates` is a claim about the run it just did.
  Eight runs cannot separate 1-in-8 from 1-in-30 anyway - the interval runs from 1 in 25 to 1 in 3.
- **The 30-generation run `TODO.md` 1 has asked for since the beginning.** 8 workers x 4 episodes,
  4 update threads, seed 20261016, `train.random_seed_rate=0`, every other default unchanged,
  12 min 41 s, **and it completes** - past the generation ~22 where `issues.md` 28's policy push
  used to kill a run.

  | | generations 0-14 | generations 15-29 |
  | --- | --- | --- |
  | `meanScore` mean | **-3,535.7** | **-3,534.1** |
  | `meanScore` sd | 137.5 | 98.5 |
  | `meanScore` range | **567.2** | **375.4** |

  **+1.6 points of movement against a per-generation standard deviation of 98 to 138.** That is not
  a trend. `bestDepth 2` in **9 of 30** generations, `meanDepth` peaks at 1.062, `valueLoss` runs
  0.14 to 0.90 and `clipFraction` falls 0.552 to ~0.05 while entropy climbs - so the update is
  moving and the objective is not. The band `issues.md` 27 quotes (+/-16 over 15 generations) was
  measured on a different configuration and does not transfer; **a change on this config has to
  clear ~100 points over 15 generations to mean anything.** Evidence:
  `out/evidence/train-noise-floor-30.log`, `out/evidence/noise-floor-30.csv`.
- **A recording this trainer wrote does not reproduce.** `issues.md` 37, new: of the two
  recordings a generation keeps, the 1186-step one reproduces to the last decimal and the 599-step
  one diverges at step 534 by one engine turn, deterministically, with position and health
  agreeing at every step. Recorded, not guessed at.
- **`shapingScale` is a column in `metrics.csv`.** It was on the generation report and nowhere
  else, so the one number a run's shaping was priced at could not be compared across runs.

### Fixed
- **A path given on the command line resolved against the wrong directory, and the log named
  the right one.** `--out`, `--save`, `--config` and the `--rng-trace-*` outputs were resolved
  against the process's working directory, which is the module directory under `gradle` and the
  shell's under a plain `java -cp`. Measured: a run logged
  `superintelligence\out\run\metrics.csv` and wrote
  `superintelligence\superintelligence\out\run\metrics.csv`; and `verify` on a path that existed
  reported `[ERROR] <path>`, which is `NoSuchFileException`'s message with nothing to say the file
  was missing. A relative path now resolves from the repository root whichever way the process was
  started, every path the trainer *reports* is canonical and absolute, and `configcheck` holds
  both in 2 of its 13 cases.
- **`shaping=` under the generation report was a constant with a label on it.** 20 generations, 8 workers, 4 update threads, seed 20261016, every
  default unchanged: `bestDepth` 2 in **8 of 20 generations** and `meanDepth` 1.05, against `meanDepth`
  1.001 across 5,360 episodes before. `trainer-replays/bptt-stairs/CLL-ZXD-MTZ.dat` (ROGUE,
  generation 19, 438 steps, depth 2) **reproduces exactly**, so the descent is a real trajectory rather
  than a reporting artefact. `valueLoss` runs 0.43 to 1.24 where it was 12,432 to 31,323, and the run
  completes where the policy push used to kill it at generation ~22.
  **This is one run and it does not clear the noise floor** - `TODO.md` 1 puts that at plus or minus 16
  points of `meanScore` over fifteen generations - so it is a move in the right direction and not yet
  a result. `issues.md` 36.
- **`stallbreakdown`, 40 episodes, uniform policy, fixed seed per episode, defaults unchanged, after
  the free-action fixes:**

  | | before | after |
  | --- | --- | --- |
  | `meanTurns` | 120.6 (`issues.md` 29) / 626.8 (free-step budget at 250) | **800.7** |
  | ended `STALLED` | 40 of 40 | **15 of 40** |
  | which guard | 100% `FREE_STEP` | 37.5% `FREE_STEP`, 0% `POSITION`, 0% `PIPELINE` |
  | `REST` steps advancing no engine time | 323 of 326 | **1** |
  | longest run of consecutive free steps in an `OPEN_INVENTORY`/`CANCEL` loop | 240 of 240 | **2** |

  Evidence: `superintelligence/out/evidence/stallbreakdown-after-fix1.txt`.
- **A run's artefacts go to `superintelligence/out/run/`**, not to the system temp directory.

### Not done

Tracked in TODO.md and issues.md, not here.
## [0.10.0] - 2026-10-13
### Added
- **`reward.profile`, with two values.**
- **`rewardcheck` grew from 17 cases to 20**
### Fixed
- **A recording written under a profile said it was written under the default one.**
### Changed
- **`Protocol.VERSION` is 3.**
- **A replay header records `reward_profile`.**
### Not done

Tracked in TODO.md and issues.md, not here.

## [0.9.0] - 2026-10-12
### Fixed
- **A thrown or dropped item never triggered what it landed on.**
- **The scene test is load-bearing and is still there.**
- **`test-replays/duelist-drop.replay` had been carried over from before the reward re-pricing, an
- **`ReplayCatalog` listed every trainer recording twice, and the duplication decided which files rea
- **A file name did not resolve, and the listing told you to type one.**
- **The trainer section's header claimed every recording was watchable, over nine rows that sai
- **`trainer-replays/` had 185 recordings in it and is now empty and untracked.**
### Added
- **`gradle :superintelligence:presscheck` is in `gates`.**
- **`test-replays/duelist-throw.replay`, and `gradle :superintelligence:pressfixture` to regenerate it.*
- **`replay.PressFixture`**
### Verified
- `verifyall`  -  `:superintelligence:gates` at **23** (with `presscheck`) and `:desktop:playbackcheck` a
- `:desktop:viewcheck`  -  **20 of 20**, 50.9 s at 8 children on an idle machine and 134.5 s on a loade
- The new fixture mutation-tested, and **the gate that refuses it is not the one you would guess**
- **The rest of the corpus is unaffected, and that is a measurement rather than an assumption.**
### Not done

Tracked in TODO.md and issues.md, not here.

## [0.8.0] - 2026-10-12
### Fixed
- **A chasm fall was never serviced.**
- **`InterlevelScene.mode` is a process static and nothing headless ever reset it.**
- **The landing ignored `InterlevelScene.fallIntoPit`.**
- **The landing cost nothing.**
- **Walking a hero *at* a chasm threw `NullPointerException` and took the worker with it.*
- **`Chasm.jumpConfirmed` and `InterlevelScene.fallIntoPit` joined `RunState`'s list**
- **`LevelPipeline.handleFall` no longer forces `Dungeon.branch = 0`.**
- **The agent could not answer the game's "jump?" prompt, and so could never walk into a chasm.**
- **A dialog the drain opened was reported to the agent a turn late.**
- **A hero left standing on a chasm falls, and the agent was the only party that could make tha
- **A thrown or dropped item never triggers what it landed on.**
### Added
- **`gradle :superintelligence:fallcheck`**, a gate, six cases.
- **`gradle :superintelligence:dialogcheck`**
### Not done

Tracked in TODO.md and issues.md, not here.

### Verified
- `verifyall`  -  `:superintelligence:gates` at 22 (with `fallcheck` and `dialogcheck`), `:desktop:playbackcheck`, both green
- `:desktop:viewcheck`  -  **19 of 19**, 134.3 s at 8 children.
- `fallcheck` mutation-tested five ways, each reverted after: reordering the `mode == FALL` tes
- `dialogcheck` mutation-tested four ways, each refused by 2, 3, 1 and 2 of its 3 cases: restoring th
- All seven committed trainer recordings still reproduce, and a fresh two-generation trainer run write
## [0.7.0] - 2026-10-11
- **The trainer recorded a step's quickslot bindings _after_ the step, so a `DROP` named a different ite
- **`verify` resolved a recorded slot index against whatever bindings the process happened to hol
- **`verify` reported a recording that cannot be watched as verified.**
- **`viewcheck` reported a recording that did not play as clean.**
- **`Quickslots.restore` wiped bindings a slot index can never name.**
### Added
- **`duelist-drop.replay` in `test-replays`, and `gradle :superintelligence:dropfixture` to regenerat
- **Four gate cases**
- **`replay` package: `DropFixture`, the recording the command writes.*
- **`Replay.wireDroppedStepFields()` and `Replay.recordsQuickslots()`**
### Fixed
- **The refusal rule added above was itself a false positive, and `rolloutcheck` found it by failin
- **`PlaybackCheck`'s "a recording with no resolvable slots" fixture stopped being unwatchable**
- **`ReplayCatalogCheck`'s `write()` helper wrote every step field at its sentinel**
- **`ReplayIO.readHeader`'s new body scan compared against a nine-field step and found none.**
### Verified
- `verifyall`  -  `:superintelligence:gates` at 20, `:desktop:playbackcheck` at 22, both green, an
- `:desktop:viewcheck`  -  **18 of 18**, 36.2 s at 8 children
- **End to end, on a fresh trainer run**
### Added
- **`APR-SLJ-DXM` in `trainer-replays`  -  a trainer recording that is watchable.**
### Changed
- **The catalog says per recording whether it can be watched, instead of one blanket warning for th
### Fixed
- **`TURN_COST` was charged per _step_, and a step is not a turn  -  so a search was half price.*
- **A recording whose death lands on its final step reported N-1 of N steps.** `ReplayPlayer.settle()`
### Added
- **Two `rewardcheck` cases and one `playbackcheck` case**
- **`duelist-death-last.replay` in `test-replays`**
### Measured, after the fix
### Changed
- **`trainer-replays/` now contains only recordings that can be watched.**
### Fixed
- **`viewcheck`'s child timeout was shorter than a full-length recording takes to play.**
### Fixed
- **`IDENTIFIED` was the one term that only ever paid for additions**
### Changed
- **`reward.turn_cost` is 1.0**, was 0.002.
### Measured
### Fixed
- **`IPW-QMA-AFY.dat` was destroyed by `d675e4815` and I reported it as an addition.**
### Changed
- **The reward scale is anchored on depth, because `talent_reward` had outbid it.**
- **Where a run's recordings go, and that they cannot overwrite each other.**
- **`recorded-at` column**
### Not done

Tracked in TODO.md and issues.md, not here.

### Verified
- `verifyall` - `:superintelligence:gates` at 20, `:desktop:playbackcheck` at 23, both green
- `:desktop:viewcheck` - **19 of 19** on the corpus, 42.8 s at 8 children, with `duelist-death-last.replay` added
- **All five recordings in `trainer-replays/` verify and play clean**
- Four fresh trainer recordings from the retrain, before the fix, all verify and play clean.
### Changed
- **The catalog separates the corpus from the training output.**
- **Recordings moved into the module and split by provenance.**
### Fixed
- **Replays crossing the worker pipe were carrying four of nine step fields.**
## [0.6.0] - 2026-10-10
### Added
- **`RewardTerm.TALENT_UPGRADE`, at `reward.talent_reward=20.0`  -  the largest single payout after 
- **`checkSpendingATalentIsWorthALot`**
### Known issue
- **Nothing can spend a talent point yet.**
## [0.5.0] - 2026-10-10
### Fixed
- **Exploration paid more than descending, which is why `bestDepth` had been 1 in every generation o
- **`KILL` was declared, plumbed and never emitted.**
- **`damage_penalty` was priced so low that dying carried no gradient at all.**
- **`STALLED` cost exactly what dying cost**
- **`TURN_LIMIT` was `-turnCost * 100`**, which is **-0.2** against a **+10** depth reward.
- **A free action was free.**
### Added
- **`RewardTerm.SNEAK_ATTACK`**
- **`RewardTerm.NO_PROGRESS`**  -  a step that advanced no engine time.
- **Four `rewardcheck` cases (9 -> 13), each a property rather than a constant:*
- **`checkKillingIsWorthDoing`**
### Mutation-tested, including one that a constant-only check could not have caught
- **`.env.example` at the repository root**, and `.env` git-ignored.
### Measured
### Verified
- `verifyall`  -  `:superintelligence:gates` at 20, `:desktop:playbackcheck` at 21, both green.
- `:desktop:viewcheck`  -  **17 of 17** in 37.4 s at 8 children.
### Not done

Tracked in TODO.md and issues.md, not here.

### Measured
### Not done

Tracked in TODO.md and issues.md, not here.

## [0.4.2] - 2026-10-10
### Changed
- **`viewcheck` now forks 8 children by default instead of 1.**
- **`ViewCheck.parallelism()` had two comments that disagreed about which mode was fast**
### Fixed
- **`-PviewcheckJobs` was silently ignored.**
- **The `pre-push` viewer gate is no longer installed.**
### Documentation
- `testing-guide.md`, `FINDINGS-viewer-fidelity.md` and `PLAN-viewer-fidelity.md` all stated tha
## [0.4.1] - 2026-10-10
### Documentation
- **`issues.md` "Training" 13 investigated: the stall is real, but the hero is looping rather tha
- **`cleric-mid` is a second and unrelated `STALLED`, and conflating the two is what makes this look lik
- **The recommendation to regenerate the recordings is recorded as the wrong remedy, with the reason.*
- **Two defects found alongside it, recorded in `TODO.md` Section 0.8.**
### Changed
- `TODO.md` gains **Section 0.10** for the equip loop, and its header names it alongside the two Section 0.8 defects
- `issues.md` 13 now cites `TODO.md` 0.10 in its status line rather than an unnumbered "see below"
## [0.4.0] - 2026-10-10
### Changed
- **The changelog moved here, and the module's version is now its own, on its own line.**
- **The module's series now starts at 0 rather than at 4.**
- **The pre-commit hook checks two badges instead of one, and they are checked against two differen
### Fixed
- **The repository had a changelog it had no right to have.**
- **The pre-push hook still described a red viewer.**
### Verified
- `verifyall` - `:superintelligence:gates` at 20, `:desktop:playbackcheck` at 21, both green
- `:desktop:viewcheck` - 17 of 17 played clean in the real viewer, re-run for this release rather tha
## [0.3.3] - 2026-10-10
### Documentation
- **`issues.md` "Env" 6 closed on measurement: the 32x32 figure is wrong, and 48 is not too small.*
- **`issues.md` "Env" 7 investigated; the quote is right and the shipped width is not.*
### Changed
- `TODO.md` gains Section 0.8 (the inventory window, recorded not fixed) and its header states which suit
- The `README.md` status table row for the observation encoder no longer reads a bare "Verified"; it name
## [0.3.2] - 2026-10-10
### Fixed
- **Watching a recording left a dead hero's belongings in the player's own game.**
### Added
- **One more check in `playbackcheck`**
## [0.3.1] - 2026-10-10
### Fixed
- **A run that descended and then climbed back up diverged from its own recording.**
- **The "Known issue" carried in 0.3.0 is closed.**
### Added
- **Two more `transitioncheck` cases** (7 -> 9).
### Changed
- **`duelist-mid` regenerated**, and only that one.
- **`transitioncheck` added to the gates table**
## [0.3.0] - 2026-10-10
### Fixed
- **Descending ended the episode, so nothing had ever left floor 1.**
- **A hero could pick an item up and put it down forever, and the score would climb.**
- **`STALLED` costs what dying costs.**
- **`rewardcheck` asserted the opposite of its own name.**
- **A recording's `depth` header was the depth the hero died at, not the depth it reached.*
- **The viewer stalled on a descent instead of yielding.**
- **The viewer read a floor back out of a save it never wrote.**
- **`ViewCheck --one` was not muted.**
### Added
- **`gradle :superintelligence:transitioncheck`**, a gate, 7 cases.
- **`RewardTerm.ITEM_DROPPED`**, and a `rewardcheck` case for the exploit it closes.
- **`LevelPipeline.game()`**
### Known issue
- ~~**Ascending after descending still diverges, and `verifyall` is red because of it.**~
### Changed
- **The corpus is regenerated and no longer entirely depth 1.**
- **`viewcheck` is 16 of 17**
## [0.2.0] - 2026-10-10
### Added
- **The viewer's HUD can be moved, and now defaults to the top left.**
### Fixed
- **The viewer, five faults from `superintelligence/issues.md` "Viewer / recordings".**
- **The viewer HUD ran off the right edge of the screen.**
- **The viewer and the trainer diverged on `cleric-mid`, and nothing had noticed.**
### Added
- **The committed corpus is now a playback gate.**
- **Seven new checks in `playbackcheck`**
- **One more check in `playbackcheck`** (18 -> 19), covering the HUD wrap.
- **One more check in `playbackcheck`**
- **`gradle :superintelligence:viewdiff`**
- **`# generationSites=` in every RNG trace:**
- **`RandomTrace` frame and gate records:**
- **`PRandom.element`**
- **`viewcheck` gate**
- **`WorldSnapshot` and `WorldDiff`**
- **`FrameDelta`**
- **`Actor.currentActor()`, `Mob.currentEnemy()`, `Mob.enemySeen()`, `Mob.alerted()` an
- **Parallel minibatch update** (`--update-threads N`, default 1).
- **`rewardcheck`**
- **Termination reasons reported per generation.**
- **`parallelcheck`**
- **The LSTM state now travels with each sampled transition**
- **`statecheck`**
- **`replayprobe`** and **`valuescale`**, probes rather than gates.
- **`PLAN-replay-verification.md`**
- **`rngtrace`**
- **`rollout` with no `--seed` works again, and a random-seed recording is now verifiable.**
- **The rendered game and the headless environment draw from different positions in the RNG stream.*
- **`playbackcheck` gained a check for non-default header settings, and both gates now count faile
- **`gradlew verifyall`**, every gate in both modules in one invocation, ~14 s.
- **`playbackcheck`**
- **Known limitation, found by `rngtrace`: a run that ended on the soft stall guard replays as 
- **`observecheck`**, a gate asserting that *reading* the world draws no randomness.
- **A recording now says how wide its slot head was.**
- **Policy checkpoints, so a training run can be stopped and continued.**
- **`checkpointcheck`**
- **`weightsdiff <file>`**, reporting how far a checkpoint is from a freshly initialised policy.
- **Per-generation metrics history**
- **`--sample-rate`, `--max-sampled-per-episode`, `--max-samples` and `--metrics`** on the trainer.
- **A TODO entry for the thing that will block the first real training run: the weights are neve
- **`gradle :superintelligence:gaecheck`**
- **The generation report prints what it is for.**
- **`gradle :superintelligence:updatecost`**
- **Reported gradient norms and clip fraction,** per minibatch and averaged.
- **`gradle :superintelligence:modecheck`**
- **`gradle :superintelligence:restartcheck`**
- **`replay-viewer.bat`**
- **Replay fixtures in `replays/`,**
- **Diagnostics on stderr.**
- **Desktop replay viewer.**
- `PPO.rolloutCap` bounds collection between updates.
- `gradle :superintelligence:gradcheck` (or `gradcheck --verbose`) finite-difference checks th
- **`paritycheck`, a replay-parity sweep across seeds in one process.**
- **`configcheck`, which asserts the configuration layer is capable of configuring anything.**
- **`RunState`, the one place that lists what a new run must not inherit.**
- **`docs/documentation.md`**
### Changed
- **`viewcheck`'s `GATE_SPEED` of 40 was silently clamped to 16**
- The documented cause of the viewer divergence was **wrong**, and is corrected i
- **`superintelligence/FINDINGS-viewer-fidelity.md`**
- **Each refuted hypothesis is kept with both what predicted it and what the run showed.**
- **`STALLED` is a truncation and only `DEATH`/`VICTORY` are natural endings**
- **`PLAN-data-flow.md` corrected against the code**
- **Ordering corrected: instrumentation now precedes the parallel update.**
- **The reward curriculum is recorded as deliberately inert.**
- **Every episode ended `STALLED` after 8-13 turns,**
- **`MENU` mode was unreachable in a real run,** not merely hard to record.
- **The `MENU` branch never returned to `WORLD`,**
- **`WindowBridge.open()` meant "a window is showing" rather than "a dialog the agent can answer."*
- **`SLOT` had no entry in the action mask**
- **`EnvMode.INVENTORY` was unreachable.**
- **Throwing stones were equipped rather than thrown.**
- **Every equipment change invented a targeting step.**
- **A refused equip stalled the episode.**
- **No aim could ever be resolved or cancelled.**
- **The replay viewer could leave the game completely unresponsive.**
- **`lockCellInput` did not lock the keyboard.**
- **Viewer keys could not override a game binding.**
- **`R` did not restart.**
- **Viewer controls died after `R`.**
- **The replay HUD vanished after `R`,**
- **Resuming a diverged replay re-reported the same divergence forever.**
- **On-screen replay divergence could never fire.**
- **`GameScene` gained `topWindow()`.**
- **The libGDX natives were never loaded in any headless JVM,**
- **`BitmapText` threw on every measuring call with no font.**
- **Both of the above were live crashes on item use, not latent ones.**
- **Global gradient clipping did not exist.**
- **A recording of a random-seed episode could never be replayed or verified.**
- **The reported losses were running sums, not means.**
- **Clipping now happens after the minibatch average.**
- **`gradle :superintelligence:train` rejected its own arguments.**
- **A worker that acknowledged a policy push with the wrong message went unnoticed.**
- **A worker that replied to an episode request with the wrong message went unnoticed**
- **`gradle :superintelligence:collectcheck`**
- **`gradle :superintelligence:replays`**
- **`gradle :superintelligence:replaycheck`**
- **`Replay.declaredSteps` and `Replay.truncatedAt`**
- **A recording is selected by number.**
- **`--epochs`, default 2 instead of 4.**
- **`gradle :superintelligence:gates` runs every correctness check in one invocation.**
- **Workers compute advantages and ship a sample of them; the trainer runs a pooled update on it.*
- **One forward pass per step, not two.**
- **gamma, lambda, sampleRate and maxSampledPerEpisode travel with the weights.**
- **`PPO` no longer collects.** `collect()` drove the env, the network and the masks, and `update()`
- **The worker keeps its transitions on a pool; the trainer allocates.**
- **A per-generation memory cap on the update buffer,**
- **The trainer is split into five classes.**
- **Worker pipe buffers are 1 MB, not the 8 KB default.**
- **The generation report prints the transition count.**
- **The learner and the trainer are split by responsibility, both of which were over the 500-lin
- **`resetcheck` grew a case per leaked static** (3 checks -> 5).
- **`testing-guide.md` names `gates` rather than `verifyall`**
- **A pre-commit hook**
### Changed
- **Documentation corrected against the source.**
### Fixed
- **The rendered viewer played the game with different randomness, so recordings that verified exactl
- **The RNG trace could not see the draws that caused it.**
- **`WorldDiff` never named the hero field that differed.**
- **`regenerate-corpus.ps1` appended the freshly compiled classes after the stal
- **`viewcheck` reported only a step index,**
- **`replay-viewer`'s answer to a recorded `MENU` step was against nothing.**
- **`ReplayRecorder.inventory()` ignored the contents of bags,**
- **`ReplayPlayer` discarded whether the engine accepted a recorded step,**
- **The rendered viewer took over the desktop on every gate run.**
- **`viewcheck` took six minutes and reported differently each run.**
- **`ReplayPlayer` frame counters reported zero whenever tracing was off**
- The `readyToAct()` step-gate hypothesis was measured and **refuted** before implementing it.
- ~~14 of 17 recordings still diverge in the rendered viewer, deterministically and at identical steps.~
- **Merged upstream v4.0.2** (10 commits from `00-Evan/shattered-pixel-dungeon`).
- **`--out` did not move the checkpoint, or the metrics history.**
- **A dead hero's remains were inherited by the next run, and 2 of 32 recordings stopped reproducing.*
- **The configuration that decides a run's settings was hardcoded in five classes, and two of th
- **Sound-effect pitch was drawn from the gameplay stream.**
- **The viewer spent a turn on steps that owe none.**
- **The viewer skipped the trainer's per-step preamble, so a throw never landed.**
- **Four headless crashes on paths a longer run now reaches.**
- **Presentation randomness was consuming the game's stream.**
- **Encoding an observation was consuming the game's randomness.**
- **Headless sprites had no particle emitter.**
- **The viewer's drain yields to the render loop.**
- **The trainer settled a turn before the game did.**
- **Headless crashed on a surprise attack.**
- **Every vertical direction was inverted.**
- **`OPEN_INVENTORY` also acted on the world.**
- **The replay viewer could not find most recordings.**
- **A divergence report said only what was expected, never what happened.**
- **The trend chart reported a range it never observed, and a depth-2 episode was reported that neve
- **A reset was not isolated from the previous episode, so a second recording in one process wa
- **Every death blew the stack, so `DEATH` was unreachable.**
- **Headless crashed on any texture that had no GL context.**
- **`REST` ended every episode that used it.**
- **`clip=` reported a constant, not PPO's clip fraction.**
- **The reward paid the agent to give up on an episode.**
- **`WAIT`, `REST` and `SEARCH` were reported as `INVALID_ACTION`.**
- **`INVALID_ACTION` was unobservable.**
- **`SPDEnv.terminate` was not idempotent, and one caller relied on that.**
- **Gradients leaked between samples.**
- **The update was optimising a different objective than PPO.**
- **`Network.state()` returned the hidden state only.**
- **The critic could not represent its own targets.**
- **Samples were coupled**, sample *i* depending on sample *i-1*.
- **`Protocol.VERSION` is still 1**
- **An uncapped PPO rollout was an out-of-memory crash waiting to happen.**
- Three headless crashes that the scripted policy never reached but a random one walks int
- **The policy network's gradients were wrong in five separate ways, so training optimised 
- **More identity-hash iteration in gameplay and level generation.**
- **A seed longer than 20 characters was silently discarded**
- `gradle :superintelligence:rollout` and `:verify` never passed their own subcommand to th
### Known limitations
- **The viewer fidelity fix is an engine change and is not in this commit.**
- **`viewcheck` is outside `gates` and stays there.**
- **A replay recorded before this change with an empty `seed=` cannot be verified.**
## [0.1.0] - 2026-10-06
### Fixed
- **The environment is now reproducible across processes.**
- `GameScene.add(Heap)` left `heap.sprite` null when there is no scene, so trampling high gras
- `Image.frame` derived its size from a null texture when there is no renderer
### Added
- **Headless training framework** (`superintelligence` module).
### Changed
- `ItemSpriteSheet.Icons` builds its `TextureFilm` on first use instead of in a static initialiser
- `CharSprite` gains `sprint`, `updateArmor`, `read` and `fall` as overridable no-ops, hoisted fro
- `AttackIndicator.target`/`updateState`, `QuickSlotButton.target`, `GameScene.selectCell`
- `TextureCache.getBitmap` returns null without a GL context, and `TextureCache.get` no longe
### Added (game)
- `Actor.headlessStep()` - one turn-scheduler iteration with no render-thread handshake, fo
- `GameScene.show` records a dialog when there is no scene; `GameScene.pendingCellListener` record
- `Item.throwAt()` - the bookkeeping half of `Item.cast`, without a projectile sprite
### Documentation
- `superintelligence/TODO.md` - status against the design documents: what still needs doing, ordere
### Renamed
- `ReplayIO.play` is now `ReplayIO.verify`, and `ReplayIO.Result` is `ReplayIO.Verification`.
### Measured: the noise floor, and what it retires
### Fixed: keep tracing past a divergence, and forward `-PspdHidden`
### Fixed: `ValueScale` described a fault that no longer exists
### Closed: twenty of thirty config fields never reached the worker processes
### Fixed: the free-step budget was ending every episode at 8% of its granted turns
### Fixed: the policy push no longer depends on a single 14MB pipe write succeeding

