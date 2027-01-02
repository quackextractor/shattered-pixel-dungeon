# Current AI vs researched human SPD strategy: gap analysis and ranked recommendations

Scope: Shattered Pixel Dungeon v4.0.3 repo (`core/`, `superintelligence/`), policy code in `superintelligence/src/main/java/com/shatteredpixel/shatteredpixeldungeon/superintelligence/policy/`, research notes in this directory (`general_tips.md`, `boss_strategies.md`, `classes_late_game.md`, `video_tips.md`), and failure evidence in `superintelligence/CHANGELOG.md`, `TODO.md`, `out/evidence/`, and the teacher diagnostics recorded there. No production code was changed.

Baseline context: the handcrafted teacher is the policy being graded; per `superintelligence/TODO.md` progress snapshot (2026-12-20) the handcrafted teacher is 0/180 full-game wins at ~5.5-6.5 average depth, and the trained policy (e.g. `out/evidence/descend-30.csv`) only reaches depth 1 in 32-episode evaluations. Recent `CHANGELOG.md` fixes already added warded travel, piranha avoidance, shop buying, water for burning, Goo shelter, locked-room unlocking, and scroll-of-identify use, so many obvious gaps were already measured and closed; this document focuses on what remains after those fixes.

| Rank | Gap | Main failure modes / floors | Research basis | Current AI status | Expected win-rate impact | Effort / risk |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Tengu arena hazard policy absent (fire cone, shocker pattern, bomb radius, 25/31 damage cap) | floor 10; every run that reaches mid-game | `boss_strategies.md` Tengu section; `/wiki/Shattered_Pixel_Dungeon/Bosses` | `TenguArena.java` only exits the pause room and closes dart traps; `DescentBot`/`Tactics` have no fire/shocker/bomb or bracket-cap logic | High: hard gate at depth 10 before any later boss/class ability (subclass unlocks only after Tengu) | Medium / medium (arena-cell checks are local, no pathing change) |
| 2 | Multi-enemy fights and retreat/choke discipline (2+ adjacent foes, ranged enemies, swarm/crowd) | floors 1-4, 6-14; 116/500 floor 1-3 deaths and 20/31 floor-4 deaths ended with 2+ adjacent foes (`TODO.md`) | `general_tips.md` Q3/Q4 (chokepoints, break LoS, stairs retreat, ranged-enemy closing); `video_tips.md` (choke points, run away, stairs) | `Tactics.act` returns null when `adjacentHunters >= 2` (`Tactics.java:457-459`); `Tactics.dance` only works for one dodgeable hunter and door cells within `DOOR_REACH=4`; no general corridor retreat, no stair-retreat, no ranged-enemy LoS break before attacking | High: earliest and most frequent death pattern in evidence | Medium-high / medium (affects movement masks and all gates) |
| 3 | Healing timing and emergency consumables (drink early, Ankh, Wells, cleanse) | floors 1-14; boss deaths; 38/40 burning deaths still burning; 166/486 dead heroes held unused Identify (`CHANGELOG.md`) | `general_tips.md` Q2 (drink at first HP drop; healing is 0.8*maxHP+14 over time; Ankh/Waterskin/Well of Health); `video_tips.md` (spend consumables before dying) | `DescentBot.needsHeal` (`1844-1862`) uses 1/3 HP (1/2 boss) or 2/5 with adjacent foe; no Ankh purchase/use/bless; no Well handling; `cleanseStep` only in Yog boss level (`346-349`); `healSlot` (`1875-1890`) prefers Waterskin then only allows unknown potion while dying and foe adjacent and not boss | High: potion timing is free HP on every encounter; boss and Chasm-bleed survivability | Low-medium / low (threshold tuning already partly measured, but earlier heal plus cleanse/Ankh are new) |
| 4 | Curse-safe identification and upgrade discipline | floors 1-7; equipment deaths; 81/486 died in leather armour after sinking upgrades into cloth (`CHANGELOG.md`), 12.2 STR / 3.2 upgrades at floor 6 before locked-room fix | `general_tips.md` Q1/Q2/Q3 (30% curse on random loot, enchanted = uncursed, Scroll of Remove Curse/Identify, Well of Awareness, bank SoU for T4/T5, concentrate +1/+3/+6 thresholds); `video_tips.md` (do not blind-equip, upgrade heuristics) | `DescentBot.improveSlot` (`2057-2083`) blind-equips unknown `Armor`/`MeleeWeapon`/`Ring`/`Artifact` whenever `better*` accepts; `betterWeapon`/`betterArmor` only reject `cursedKnown && cursed` (`2120-2149`); unknown gear is never identified pre-equip; `ScrollOfUpgrade` is read immediately when no enemy (`2075`) and `target` (`2192-2241`) upgrades whatever is worn unless `oneUpgradeShort` (`2180-2190`); no banking; no Well of Awareness/Remove Curse planning beyond reacting to known curse | High: cursed weapon/armor can end runs; spread upgrades weaken late-game scaling | Medium / medium (gate risk from reorder/reward changes) |
| 5 | Alchemy, seeds, food and cooking missing beyond a few scripted boss cases | floors 6-24; resource starvation; mystery meat and health/food pressure | `general_tips.md` Q1/Q2 (3 seeds guarantee identified potion; scroll to 2 runestones identifies scroll; exotic potions/scrolls; Meat Pie; freeze/burn Mystery Meat; Blandfruit; 450 satiety cap; Hungry is only a warning, Starving 450 stops regen); `classes_late_game.md` (Cleric/Duelist elixirs, Storm Clouds/Earthen Armor for Yog) | `DescentBot.alchemyChoice` (`720-729`) only ever selects `Potion.SeedToPotion`, and `socialStep` needs three identical seeds (`709-718`); `foodSlot` (`2374-2383`) eats any `Food` including raw Mystery Meat; eating occurs at `HUNGRY=300` on depths <20 (`506-511`), wasting up to 150/450 satiety per 300-ration (`Hunger.java:40-41`); seeds used only in `earthrootStep` (DM-300, `757-788`), `sungrassStep` (depth>=20, `790-821`), `swiftStep` (boss floors, `823-857`), and Yog-only `soilFireStep`/`yogTrapStep`/`blindSeedTrap`/`cleanseStep`; no Icecap, Starflower, Warden trample, Blandfruit, Meat Pie, exotic brews, or Arcane Resin/wand upgrade | High: food/alchemy are free resources, and food starvation is explicitly killing floor 6-8 runs | Medium / low-medium (item logic localized; needs item-selection discipline for not wasting identification) |
| 6 | Demon Halls / Yog policy gaps: Spawners, Torch/Mind Vision/Mapping prep, Deathgaze avoidance, Fist-specific counters | floors 21-25; final run-end | `classes_late_game.md` §7-8, §10; `boss_strategies.md` Yog section (kill all 4 Spawners for 0 Ripper final pool; 1-2 Torches; beams each turn; Soiled not on grass, Rotting off water, Rusted kite, Bright/Dark cover; Fists invulnerable within 4 of Yog; phase thresholds 700/400/100) | `spawnerStep` is called only when `Dungeon.depth == 24`, not boss, `!foeBeside`, HP>=50% (`DescentBot.java:451-454`); depths 21-23 never target Spawners and `hunt` beelines stairs (`902`) while `lateExplore` only runs depth>=24 (`582`); rockfall has `rockEscapeStep`/`avoidRockMove` (`1562-1585`) but no Deathgaze beam-tile check; `blindStep` is blind-only (`1215-1355`); `lureFist` (`1482-1540`) chases invulnerable fists away from Yog but does not handle Deathgaze; `finalYogStep` (`938-958`) is final-phase only; no Torch/Mind Vision/Mapping prep; no Rotting-off-water, Rusted-kite, or Bright/Dark LoS logic; `cleanseStep` only clears Blindness (`1182-1213`) | High for late-game win rate; also feeds the 4 guaranteed Spawner healing potions per run | Medium-high / medium (needs per-floor prep and beam geometry) |
| 7 | Class kit/ability/talent coverage is token-level | all floors; late game; subclasses at depth 10 and abilities at depth 20 | `classes_late_game.md` §1-6 (class loops, subclasses, talents, armor abilities, AI pitfalls) | `TalentChoice.pick` (`TalentChoice.java:14-28`) picks slot order `{3,2,0,1}` per tier with no class priority; `preferredSubclass` (`DescentBot.java:318-320`) returns Mage 1 (Warlock, correct) but 0 for everyone else = Warrior Berserker (not Gladiator), Rogue Assassin, Huntress Sniper (not Warden), Duelist Champion, Cleric Priest (not Paladin); `preferredAbility` (`322-328`) returns Warrior 2 (Endure, not Heroic Leap), Huntress 1 (Nature's Power, not Spirit Hawk), others 0 (Mage Elemental Blast, Rogue Smoke Bomb, Duelist Challenge, Cleric Ascended Form); `abilitySlot` (`2254-2286`) only handles non-targeting abilities and Endure plus ElementalBlast presence check; targetable abilities (Heroic Leap, Shockwave, Feint, Elemental Strike, Challenge, Smoke Bombs, Warp Beacon, Trinity, Lay on Hands, Smite, Wild Magic, Death Mark, Spectral Blades, Nature's Power, Spirit Hawk) are never selected; `ClassKit` (`28-105`) only has Cleric HolyWard/HolyWeapon/GuidingLight, Mage staff blow, Rogue cloak open, Duelist Rapier Lunge; no Paladin Lay on Hands/Smite/Cleanse/Wall, no Warlock mark-then-attack, no Battlemage charge loop, no Assassin 9-turn prep execute, no Freerunner momentum, no Warden trample/seed buffs, no Sniper throw-then-bow special, no Gladiator combo moves, no Berserker rage, no Champion swap, no Monk energy, no Shield Battery/Backup Barrier, no Wild Magic, no talent synergies | High multi-run impact: class kits are the main power scaling between depth 10 and 25 | High / medium (spread across classes; each can be gated independently) |
| 8 | Dwarf King phase handling: Warlock/Monk priority, Life Link, throne spacing, AOE, phase 3 persistence | floor 20; blocks access to Yog | `boss_strategies.md` Dwarf King section (phase 1 Life Link, kill Warlocks first/Degrade, Monks parry physical, phase 2 kill waves/shield 300/450, stay 2+ from throne, phase 3 deferred damage) | `bossTarget` (`1629-1659`) prioritizes any non-boss enemy while shielded (`shielded && summon`, `1656`), but `Tactics.weaker` (`Tactics.java:141-146`) chooses target by HP*accuracy cost, not Warlock/Monk threat; no Life Link focus check; no throne-distance safety check; no AOE cluster preference; no phase-3 sustained-damage vs burst planning; `Tactics.strike` skips shielded King and adjacent King is only fallback | Medium-high: a run that reaches depth 20 usually can win if King logic is right | Medium / medium |
| 9 | Shop/economy and preparation choices (Ankh, scrolls, bags, selling, torches/elixirs) | floors 6, 11, 16, 20; all mid/late game | `general_tips.md` Q1/Q3/Q4 (shop guarantees Identify/Mapping/Remove Curse/Healing/Ankh/Stylus/bags; sell excess; shop testing makes keeper flee; bag chosen by carried category; floor 20 shop prep for Demon Halls); `classes_late_game.md` §7 step 1 and §8 prep | `Shopping.rank` (`Shopping.java:31-41`) only buys rations (<2), healing potion, better armor, better weapon; no Ankh, Identify, Remove Curse, Mapping, Stylus, bombs, darts, bags, potions, seeds, or torches; `Shopping.step` (`43-61`) never sells and has no shop-testing guard (an identify/use while standing in a shop can make the shopkeeper flee); `improveSlot` readable ScrollOfMagicMapping immediately whenever no enemies (`CombatItems.java:385-398`, `DescentBot.java:434-441`) rather than saving for deep floors | Medium-high: shop gold is otherwise dead or spent on suboptimal items; Ankh/scroll prep directly affects boss survival | Low-medium / low (local decision list, no pathing change) |
| 10 | Exploration/traps/stealth/piranha vaults/trap rooms/levitation/teleport | floors 1-24; search and traps | `general_tips.md` Q2/Q3 (disarm traps by throwing item; trap rooms guarantee Levitation or 2 Teleportation stones; piranha floor guarantees Invisibility potion; Prismatic Light reveals traps; Levitation bypasses ground traps; suspicious first tile search; stairs skip on deep floors); `video_tips.md` (examine everything, avoid unknown traps, diagonal movement) | `secretStep` is dead code (`DescentBot.java:648-650` `if (true) return null;`); trap logic is avoidance only (`Tactics.evasiveWalk` `285-298`, `Travel.hazards`, `DescentBot.escape` `1703-1738`); no throw-to-disarm, no search-before-unknown-trap, no trap-room Levitation usage, no piranha-vault Invisibility loot, no Teleportation for floor skip (only emergency `CombatItems.defensiveSlot` `341-344`), no Prismatic Light scouting, no Scroll of Mind Vision for exploration, `Travel.peaceful` and `TravelHazards` already avoid seen hazards | Medium: free XP/loot hidden rooms and avoiding trap damage add up across 24 floors; late floors cut for time | Medium / low-medium |

---

## G1. Tengu arena hazards and damage-cap planning (rank 1)

### What the research says
`research_notes/Shattered Pixel Dungeon AI strategy gaps/boss_strategies.md` §2 (sources: `actors/mobs/Tengu.java`, `levels/PrisonBossLevel.java`, `levels/traps/TenguDartTrap.java`, wiki Bosses page):
- Tengu HP 200/250, melee 6-12, ranged accuracy 20, evasion 15, damage cap HT/8 = 25 per hit (31 on Badder).
- Phase 1: teleports at brackets, places fading poison-dart traps (density 0.4 to 0.9).
- Phase 2 abilities: fire wave spreads in a 3-wide cone from Tengu toward the hero; shocker placed adjacent to hero alternates two patterns around itself; bomb lands adjacent to hero with 3-turn countdown and radius 2 (15-30 damage at depth 10 minus armor).
- Rules of thumb: prefer ranged damage; move perpendicular to fire line; step off shocker to a tile safe under both patterns; move >=3 tiles from bomb center; never plan around a single hit above 25/31.

### What the current AI does
- `superintelligence/src/main/java/com/shatteredpixel/shatteredpixeldungeon/superintelligence/policy/TenguArena.java` contains only `leavePause(float[])` (leaves the initial fight-pause room) and `closeDartTraps(Level, boolean[])` (marks active `TenguDartTrap` cells non-walkable for `Tactics.walkable`, lines 30-36).
- There is no code anywhere in `policy/` referencing `Shocker`, `Tengu` hazards, fire cone geometry, bomb countdown, or the 25-damage bracket cap. `DescentBot.world` treats Tengu as a normal boss via `bossTarget()` and generic `rangedSlot`/`attack`; `Tactics.act` only handles generic surprise/dance. `rangedSlot` (`DescentBot.java:1946-1978`) will use wands/bow, but no plan prevents overkill bracket waste or standing in a marked ability tile.
- `DescentBot.blindStep`/`rockEscapeStep` show the pattern for marked tiles (DM-300 rockfall), but nothing equivalent for Tengu.

### Evidence
- `TODO.md` progress snapshot says no run has reached depth 25/Yog-Dzewa; Tengu is the depth-10 gate whose defeat unlocks subclass selection (`classes_late_game.md` general rules). A single missing boss rule at depth 10 caps depth for all runs.
- `CHANGELOG.md` entry "Tengu's second phase no longer throws headless" shows at least some teacher runs reached Tengu phase 2, so this is reachable and worth fixing rather than theoretical.

### Concrete implementable changes
1. Add a `TenguFight` helper (sibling of `GooFight`) that marks danger cells each turn:
   - Fire: derive Tengu's line and mark cells in the 3-wide cone using the engine's fire ability data or a simpler Ballistica cone test; step perpendicular/behind solid wall.
   - Shocker: mark shocker tile plus both alternating neighbor patterns (treat both as unsafe and prefer cell safe under both).
   - Bomb: mark radius 2 around each bomb and forbid ending a turn inside; if countdown <=2 force a move out even if it forgoes an attack.
2. In `DescentBot.world`, before generic `tactics.act`, call the Tengu danger-escape step (like `rockEscapeStep` at lines 344-345) whenever a Tengu hazard marks the hero's cell or would be entered by the chosen move.
3. Add bracket-cap awareness: in `DescentBot.rangedSlot`/`attack`, if target is Tengu and predicted hit exceeds 25 (normal), prefer two weaker attacks/wands over one big hit; avoid consuming a large wand charge when a melee or small spell does the bracket.
4. Prefer ranged damage while keeping LoS; use Swiftthistle only for an extra action to leave a cone/bomb radius, not as a generic boss seed.

### Risk / regression tradeoffs
- Hazard geometry must match engine behavior or the AI may freeze or walk into fire; keep the helper conservative and always fall back to generic kiting when no safe cell is found.
- Ranged/bracket changes alter every boss fight if put in shared `rangedSlot`; scope the cap rule to `mob instanceof Tengu` first.
- Extra escape steps could waste damage uptime if over-triggered; gate on actual marked/countdown cells, not all turns.

### Test / gate idea
- New scenario family `tengu.*` (e.g. `tengu.fire-cone`, `tengu.shocker-tile`, `tengu.bomb-radius`, `tengu.bracket-order`) seeded at depth 10 boss from a bundle that spawns Tengu at a controlled HP bracket. Assertions: hero cell is outside cone after 2 steps with fire active; hero not on shocker or second-pattern tile when the shocker acts; hero >=3 from bomb before countdown hits 0; a capped hit never wastes more than 25/31 effective damage. Add a `tacticscheck` or new `bosscheck` case that fails if `TenguArena` returns no danger action when the hero starts on a marked cell.

---

## G2. Multi-enemy fights, retreat, choke points, ranged-enemy LoS (rank 2)

### What the research says
- `general_tips.md` Q3/Q4: attack from outside vision or through a doorway for surprise attacks; use doors/corridors to force 1v1; never end adjacent to 2+ melee enemies in the open; retreat to stairs/choke points; break line of sight against ranged enemies (Gnoll Trickster, Scorpio, Tengu, Evil Eye) by closing distance/cover; use high grass for repeated surprise attacks.
- `video_tips.md`: choke points so only one enemy can close in; run and circle obstacles when outmatched; use stairs to retreat and rest.
- `general_tips.md` Q2: Alarm trap/guardian trap wakes/summons; trading blows at higher depths is bad.

### What the current AI does
- `Tactics.act` (`Tactics.java:404-471`):
  - Immediate surprise attack only when an enemy is already adjacent and `mob.surprisedBy(hero)` (`421-432`). No deliberate movement to set up a door/grass surprise unless `dance` is already active.
  - `dance` (`354-370`) only plans a door within `DOOR_REACH=4` (`229-247`) when exactly one hunter is visible; it waits up to `DOOR_WAIT=4` at `past`.
  - When `adjacentHunters >= 2` it calls `endDance()` and returns null (`457-459`) — generic `DescentBot.attack` then just picks the cheapest adjacent target (`Tactics.strike`, `159-196` via `weaker`, `141-146`). There is no retreat step, no corridor search, no emergency potion/scroll ordering at that moment (defensive items are checked earlier in `world`, but only at `critical`/`hurt` thresholds).
  - Swarm special-case only moves to `nearestHall` when `swarm && !isHall && adjacentHunters < 2` (`452-456`), which cannot fire in the main 2+ adjacent death case.
  - Ranged enemies are listed in `Tactics.ranged` (`69-73`) and excluded from `dodgeable` (`222-227`); `Tactics.charge` (`75-83`) steps toward the nearest visible ranged hunter only after other actions, and `canShoot` ends `dance` immediately (`466-469`) with no cover-taking step.
- `Tactics.evasiveWalk` (`285-298`) excludes known traps/hazards; `Tactics.isHall` counts passable neighbors <=2 (`253-261`). No stair-retreat logic for mid-fight escape (`calmStep` uses `TRAVEL_STAIRS` only when `noEnemies`, `DescentBot.java:687-701`).
- `CombatLookahead`/`CombatSearch` are used only as a local combat choose (`DescentBot.java:470`), not as a multi-mob disengage planner.

### Evidence
- `superintelligence/TODO.md`:
  - Floors 1-3: 116/500 teacher runs end there; 91/105 deaths end with 2+ adjacent foes, entering at 0.82 HP and taking 23 damage.
  - Floor 4 open packs: 20/31 floor-4 deaths end with 2+ adjacent foes (0/18 on floor 5).
  - Earlier open-room retreat rule was measured (`5.777` vs `5.758`) and rejected; remaining problem is "being outnumbered" needing a different approach than another step away.
  - DM-100 was the largest single death cause at one commit (`CHANGELOG.md`: 78/500), and `Tactics.charge` was added afterwards; remaining DM-100 deaths enter fights at half health and starving.
- `CHANGELOG.md` also records piranha/sentry deaths (88/500 and 28/500 before travel-hazard fixes) and wraith deaths (34/500 before skeleton-remains fix), showing the pattern of multi-source early deaths.

### Concrete implementable changes
1. Replace the `adjacentHunters >= 2` no-op with an explicit outnumbered policy:
   - Score each neighbor cell by "number of hostile enemies that can attack it next turn" (melee reach and ranged LoS), prefer cells with threat count <=1, then cells inside `isHall`/corridor, then distance from the pack.
   - If no safe neighbor exists, use a defensive scroll/potion (`CombatItems.defensiveSlot` already has Mirror Image/Terror/Purity/Psionic Blast thresholds but only under `hurt`/`critical` in `world`; call it during outnumbered turns too) or retreat to a known stair/far cell.
2. Generalize `dance` from one hunter to a chosen primary threat while the others are beyond reach; use `planDance` when 1 adjacent + 1 distant rather than ending the dance.
3. Add a ranged-enemy cover step before attacking: if a ranged hunter has LoS and the hero is not adjacent, prefer a neighbor that breaks `Ballistica` LoS or closes distance without standing in the open; `Tactics.charge` should run before generic attack, not after `tactics.act` returns null (currently `DescentBot.java:465-495` order puts `tactics.act` and `attack` before `Tactics.charge` at `495`).
4. Teach `Tactics.strike`/`rangedSlot` to focus a ranged/caster target (Shaman, Warlock, DM-100, Eye) over a cheaper melee target when both are valid.

### Risk / regression tradeoffs
- Retreat can extend fights into more turns/food and may reduce damage uptime; the measured rejected rule warns against naive "step away". Use threat-cell scoring and only retreat when outnumbered or exposed, and preserve surprise attacks.
- Changing `Tactics.act` ordering affects `tacticscheck` and every old replay that encodes teacher labels; keep old behavior behind a rule/feature flag if replay parity requires it (similar to `Travel.RULES` in `CHANGELOG.md`).
- Potential stalls if retreat loops; cap retreat steps per fight/floor and require a follow-up action.

### Test / gate idea
- `tacticscheck` cases: (a) hero adjacent to 2 rats in open room with a 1-wide corridor 3 cells away must step toward corridor or use a defensive item, not attack; (b) hero within ranged LoS of a Shaman with a wall corner available must break LoS/close distance; (c) 1 adjacent melee + 1 ranged hunter: door dance maintained; (d) looping retreat terminates (no repeated position cycle within N steps).
- Scenario `caves.dm100-open`: DM-100 at range 4 in an open room, teacher steps to cover or closes by next action and takes 0 beam hits in first 3 turns.
- Gate fails on baseline (teacher currently attacks or travels through the open).

---

## G3. Healing timing, Ankh/Wells, and debuff cleansing (rank 3)

### What the research says
- `general_tips.md` Q2 and Potions: Healing potion restores `0.8*maxHP+14` over the next couple of turns, not instantly; "drink it as soon as Hero's health starts getting low and not wait for the last possible moment"; it also removes poison/bleeding/crippled/weakened/vulnerable/drowsy/slowed/blinded/vertigo.
- `general_tips.md` Q1: Ankhs only sold in shops (base 500g); full Waterskin can bless an Ankh at a Well of Health (keeps inventory, revives ~25% HP with 3 turns invincibility); Well of Health heals/feeds/removes curses from equipped items; Well of Awareness identifies equipment/marks cursed backpack items/reveals floor items.
- `classes_late_game.md` §7: use healing potions at ~35-40% or before a lethal fight, not at 80%; keep 3-4+ for Yog; Purity/Cleanse for gas/ooze/fire/charm; Starving deals MaxHP/1000 per turn and stops regeneration.
- `video_tips.md`: use consumables before dying; do not hoard.

### What the current AI does
- `DescentBot.needsHeal` (`DescentBot.java:1844-1862`):
  - `dying()` (`1840-1842`) is `HP*3 <= HT` normally, `HP*2 <= HT` while `bossHunting()`.
  - Afflicted (Bleeding or Poison) heal only at `HP*5 <= HT*3` (60%).
  - Otherwise heal at `HP*5 <= HT*2` (40%) only if `foeBeside()` or `threats >= 2`, or at `HP*2 <= HT` with `adjacent >= 2`.
  - So a single adjacent melee foe at 45% HP does not trigger healing; only at 33%. `CombatItems.defensiveSlot` (`316-383`) has Purity/Cleansing/Shielding/EarthenArmor logic but many conditions require `boss` or `threats >= 2`.
- `DescentBot.healSlot` (`1875-1890`): returns known `PotionOfHealing` first; otherwise records `Waterskin` and returns it whenever not empty (even before boss check); unknown potion only if `!bossHunting() && dying() && foeBeside()`. No logic to rest/drink before entering a fight, no Ankh awareness, no `HealthWell`/`Awareness`/`SecretWell`/`WellRoom` symbols anywhere in `policy/` (grep confirms only `Waterskin` in `healSlot`).
- `DescentBot.cleanseStep` (`1182-1213`) only runs at depth 25 boss (`346-349`), only when `Blindness` is present; uses healing potion/Cleansing/Mageroyal. `world` only treats `Burning` and `Ooze` at `360-363` (go to water). Burning + water is a `CHANGELOG` fix; other debuffs (Poison/Bleed/Crippled/Weakened/Vulnerable/Slowed) have no cleanse step except `needsHeal` affected branch.
- No debuff cure via Purity/Cleansing in ordinary floors unless `CombatItems.defensiveSlot` conditions happen to match (`hasDebuff` only used for `PotionOfCleansing` when `critical || boss&&hurt || threats>=2&&adjacent>0`, lines 375-376).

### Evidence
- `CHANGELOG.md`: 38/40 burning deaths were still burning while exploring before the water fix; 24/41 burning deaths drank unknown Liquid Flame as last heal and 166/486 dead heroes held an unused Scroll of Identify (both fixed by shop/identify entries); rest thresholds 80/70/60/100% were measured lower and left alone (so "earlier heal" needs target-specific conditions, not one global threshold).
- `TODO.md`: Goo losses took 14.6 damage from charged hits vs 4.4 in wins; 30/508 charged turns had no cell out of reach. Goo tests of higher healing thresholds were rejected (`REJECTED.md`) but boss dying already uses 50%.
- No record of Ankh being used or bought; `Shopping.rank` does not include Ankh.

### Concrete implementable changes
1. Add a per-enemy expected-damage check for healing: predict max next-turn incoming damage from adjacent/visible enemies (`mob.damageRoll` is deterministic already used by risk logic elsewhere, or use `Char` attack ranges) and drink when `HP <= predicted incoming + 1` or `HP <= 50%` and any enemy is hunting (not only after 2 adjacent); keep exception when enemy cannot reach (e.g. blocked by a door) to avoid wasting potions. Use the research rule "not at 80%": threshold ~45-50% with a real foe.
2. Make debuff cleansing a general pre-fight/in-fight step: `cleanseStep` for any negative debuff (`Bleeding`, `Poison`, `Crippling`, `Weakness`, `Vulnerable`, `Slowed`, `Drowsy`, `Ooze`, `Burning` without water) when HP <= 60% or a threat is adjacent, using known Cleansing/Purity/Healing potion or Mageroyal seed; include `Mageroyal` anywhere, not only Yog.
3. Implement Well scripts: if the hero knows/stands on a `HealthWell` cell and has a Waterskin, fill/bless or step into well with unidentified equipped items to remove curses; if `Awareness` well exists, use it before blind-equipping unknown gear (`Travel.known` / `level` checks, add scenario tests first).
4. Add Ankh policy: buy one at shops (rank above armor/weapon when gold allows and hero lacks one), keep one spare before depth 25, and if the game exposes an ankh revive/choice window in the action space make a headless path to use it. Note the `CHANGELOG.md` finding that the unblessed ankh revival is currently not offered headless; that gap must be closed in `RunState`/headless resurrection, not by repeating the policy.

### Risk / regression tradeoffs
- Healing earlier spends potions faster and could leave the hero dry at bosses; pair with shop/potion income and "only with real threat" gating. Earlier threshold tuning on Goo was already rejected, so measure on full-depth EVAL-0..N not single boss.
- Aggressive debuff cleansing can burn Purity/Cleansing needed for later gas rooms/Yog; reserve at least one for depth 25 or gate by depth.
- Well/Ankh logic touches state that may not be exposed in the action space; verify in scenarios before policy wiring.

### Test / gate idea
- `teachercheck` new cases: hero at 45% HP with one adjacent enemy and 2 known healing potions drinks now (red at baseline 33% rule); hero at 45% with no reachable enemy keeps potion; hero sick (Poison) at 55% with one enemy cleanses/drinks; Mageroyal exists on floor 3 with Poison and triggers cleanse.
- Scenario `well.health-bless`, `well.awareness-identify`: seed a level with a Well room, assert the teacher moves into it with full Waterskin / unidentified equipped gear and the resulting `cursed`/`cursedKnown`/blessed state changes.
- Scenario/gate for Ankh: hero with gold enters shop, buys Ankh before armor when missing; if engine supports revive headless, add `resurrectioncheck` case.

---

## G4. Curse-safe identification, equipment choice, and upgrade banking (rank 4)

### What the research says
- `general_tips.md` Q1/Q2/Q3:
  - Random loot gear is never identified, 30% cursed; enchanted/glyphed items are always uncursed; shop gear is always identified +0 uncursed; ghost reward identified never cursed; sacrifice altar/crypt generate upgraded but cursed items.
  - "The expected value of blindly equipping unidentified armor/weapons early is negative unless you can absorb the curse"; use Well of Awareness, Scroll of Identify, Remove Curse, or known-safe sources.
  - Upgrade scrolls: bank until T4/T5 or strong class-synergy T3 and concentrate; thresholds +1/+3/+6/+10/+15/+21 each reduce STR requirement; upgrade erases enchantment/glyph at +4 chance to guaranteed at +8 (so dumping into enchanted item late is risky); 33% chance to remove curse and guaranteed weaken.
  - `video_tips.md`: do not equip unidentified gear; upgrade priorities; player comments corroborate.
- `classes_late_game.md`: class gear priorities (e.g. Warrior seal transfer, Mage staff imbue rules, Cleric/Duelist gear).

### What the current AI does
- `DescentBot.improveSlot` (`2057-2083`):
  - Scans backpack slots and returns first match in fixed order; `if (item instanceof ScrollOfIdentify && ((Scroll) item).isKnown() && holdsUnknownPotion()) return i;` (`2068`) — a known Identify is only used when an unknown potion is in the pack, never to identify unknown equipment.
  - `if (item instanceof ScrollOfUpgrade || (item instanceof Scroll && !((Scroll) item).isKnown())) return i;` (`2075`) — reads any known Upgrade immediately (when no enemy) and reads unknown scrolls immediately; no banking, no tier check.
  - Then blind-equips `Armor`/`MeleeWeapon`/`Ring`/`Artifact` if `better*` accepts (`2076-2079`), and drinks unknown potion at full HP in water (`2080`).
- `betterWeapon` (`2120-2132`) rejects only `cursedKnown && cursed`; unknown curse items are accepted. `weaponScore` (`2089-2096`) uses `(min+max)/2 / delayFactor * accuracy penalty`, ignores enchantments/glyphs, armor scaling, and class synergy (Warrior seal, Mage staff exception at `2124`, Duelist abilities). `betterArmor`/`armorScore` (`2134-2149`) uses DR average with 2*missing-STR penalty; ignores glyph, seal, class bonuses.
- `DescentBot.target` (`2192-2241`) for Upgrade/Identify targets:
  - Identify targets first unknown potion (`2221`) with no equipment priority.
  - Upgrade targets `oneUpgradeShort` high-tier armor/weapon first (`2223-2228`, `2180-2190`) then worn armor/weapon (`2229-2240`), preferring the item of the higher tier between armor/weapon. So there is a small STR-threshold heuristic, but no banking and no concentration on one item; once no one-upgrade-short item exists it upgrades current gear even if low tier/early.
  - `ScrollOfRemoveCurse` target (`2202-2219`) only cleans known-cursed worn or backpack items.
- No `WellOfAwareness`/`well` handling; no `ScrollOfRemoveCurse` reserved for un-identifying; no Stone of Intuition use (floor 1-3 guaranteed) anywhere (grep `Intuition` in `policy/` returns nothing).
- `improveSlot` equips `Artifact`/`Ring` if room (`betterRing`/`betterArtifact`, `2151-2178`) but uses only level+identified bonus; no artifact/class synergy (e.g. keeps Cloak for Rogue at 2172).

### Evidence
- `CHANGELOG.md`:
  - Before upgrade/equip fixes, the starting weapon was held in nearly every evaluated episode and 81/486 dead heroes carried leather armor while 36-44 each carried the tier-2 weapon they were one STR short of, with scrolls sunk into cloth; a tier-2 weapon won 51/71 Goo fights vs 38/141. `oneUpgradeShort` fix landed for that.
  - 166/486 dead heroes held an unread Scroll of Identify; only unknown potions, not gear, were targeted.
  - `Policy cannot see gas or fire` and earlier observation limitations mean identification state features may be incomplete, but item slots are action-masked.
- Remaining risk: current code still blind-equips unidentified objects with no curse mitigation beyond later Remove Curse, and uses upgrades immediately on what is worn.

### Concrete implementable changes
1. Pre-equip identification order: use known `ScrollOfIdentify` on the best candidate unidentified equipment before equipping when no enemy is visible; use `StoneOfIntuition` for unidentified weapon/armor if held; use unknown scrolls only in safe places (on stairs/upstairs or with `ScrollOfRemoveCurse` in pack) rather than mid-floor; preserve a Remove Curse for the first unknown equip or wait for shop/Well.
2. Curse risk gate for blind equip: only equip unidentified gear when (a) currently naked/worse than tier-1 and floor <=2, or (b) holding Scroll of Remove Curse or well access, or (c) item has visible enchantment/glyph (known uncursed). Otherwise prefer identified options and leave unknown in pack until identified; or if risk taken, reserve Remove Curse action immediately after binding.
3. Upgrade banking: hold Scrolls of Upgrade while best weapon/armor tier < 3 unless the hero is one STR short of a higher-tier item (keep `oneUpgradeShort`) or current tier-2 item is the planned long-term item; once T3+ is chosen concentrate scrolls (track target item), avoid spreading; respect enchantment erasure risk at +4..+8 if item is enchanted (consider holding or accepting based on value).
4. Improve `weaponScore`/`armorScore`: include missing STR delay/accuracy exactly (`delayFactor` already does 1.2^diff; keep), tier, enchantment/glyph safety (never replace an enchanted/glyphed safe item with unknown cursed risk), class-specific (Mage staff, Warrior seal, Duelist weapon abilities), and door surprise constraint (`STRReq > STR` disables surprise attacks per `Hero.java:754-761` cited in `video_tips.md`).
5. Ensure shop/target never identifies/tests items inside shop room (shopkeeper flees; see G9).

### Risk / regression tradeoffs
- Withholding blind equips can leave hero weak early (research says early-game blind equip can be acceptable; `video_tips.md` comments say "most curses are minor" but wiki precise table says 30% cursed). Use floor/HP/current-gear gates and measure early depth alone.
- Banking upgrades may lower early clear speed and delay strength thresholds; keep `oneUpgradeShort` behavior and test on floors 1-7 separately.
- Identify-on-gear competes with identifying potions; prioritize based on slot state and current danger, not blind order.

### Test / gate idea
- `teachercheck` cases: unknown Scroll of Identify + unknown leather armor + no enemies -> reads Identify and targets armor (red today: targets potion/does nothing); unknown armor + known cursed? / visible enchantment -> allowed equip; unknown armor while holding Remove Curse -> equips then removes curse if becomes cursed; early floor cloth + unknown tier-1/2 weapon -> policy compares risk rather than only score.
- Upgrade discipline case: hero with tier-1 sword and Scroll of Upgrade on depth 3 (no one-short item) holds scroll instead of spending (red baseline); depth 12 with T4 weapon and 3 scrolls concentrates all on it (red if one per item).
- Scenario `item.curse-risk` / `item.identify-gear` under `ItemScenarios` (existing prefix pattern in `CHANGELOG.md`).

---

## G5. Alchemy, seeds, food/cooking and consumable generation are mostly missing (rank 5)

### What the research says
- `general_tips.md` Q1/Q2:
  - Alchemy: 3 seeds brew a potion; 1 matching seed gives 50% chance random potion, 2 gives 25%, 3 gives 0% (known matching potion); 3 identical seeds also identify that potion; scrolls can be broken into 2 runestones even unidentified, which identifies the scroll; seeds -> 2 energy, stones -> 3, scrolls/potions -> 6; potions -> exotic potions cost 4 energy, scrolls -> exotic scrolls 6; 4-6 energy crystals per laboratory; any wand becomes 2*(level+1) Arcane Resin and level+1 resin upgrades a wand (max +3); thrown weapons become liquid metal.
  - Seeds/plants: Earthroot herbal armor `(depth+5)/2`; Sungrass heals when standing still (dispelled on move); Mageroyal cleanses; Blindweed blinds/cripples 10 turns; Icecap freezes 10 (30 in water) and freezes raw meat; Sorrowmoss poisons; Firebloom burns (destroys scrolls except Upgrade); Fadeleaf teleports; Stormvine vertigo/chasm; Swiftthistle 5 turns Time Bubble; Starflower 30 turns Blessed (+25% accuracy/evasion); Rotberry +1 STR via Blandfruit.
  - Food: Mystery Meat raw 80% harmful; freeze = Frozen Carpaccio (safe, 80% beneficial buffs), burn = Chargrilled (safe); Meat Pie (Pasty+Ration+Meat) 450 + 900 well-fed; hunger starts after 300, starvation after 450; satiety cap 450; eating takes 3 turns.
  - `video_tips.md` comments: freeze meat beats stew; scroll->runestone identification; trap-room potion inference.
- `classes_late_game.md` §7-8: Elixirs (Dragon's Blood, Toxic Essence, Arcane Armor), Earthen Armor, Storm Clouds, Purity, Mind Vision, Earthen/Purity for Yog; Warlock Soul Eater reduces food pressure; Alchemist Toolkit.

### What the current AI does
- `DescentBot.seedRecipe` (`709-718`) returns true only if >=3 identical seeds; `alchemyChoice` (`720-729`) returns the first `Potion.SeedToPotion` option (or fallback) and nothing else; `alchemyStep` (`731-755`) only walks to an `ALCHEMY` tile and uses `ALCHEMY` when `seedRecipe` is true. No scroll-to-runestone, no rune stone identification, no exotic potions/scrolls, no energy management, no Alchemize/Recycle/Storm Clouds/Earthen Armor, no Meat Pie, no potion from 1-2 seeds, no Catalyst.
- `foodSlot` (`2374-2383`) returns the first `Food` slot, including raw `MysteryMeat`, falling back? It skips `Blandfruit` with null attrib but not raw Mystery Meat. `world` eats only when `hunger.hunger() >= (depth >= 20 ? STARVING : HUNGRY)` (`506-511`); with `Hunger.HUNGRY=300`, `STARVING=450`, `SATIETY` cap 450 (`Hunger.java:40-41`), eating a 300 ration at 300 wastes up to 150 satiety. No cooking/freezing step (no `MysteryMeat` import in `DescentBot`; grep `Mystery` in `policy/` only in logs? code no).
- Seed usage is narrow and hard-coded:
  - `earthrootStep` (`757-788`) only depth 15 DM-300, only HP>=50%, only if no Earthroot buff.
  - `sungrassStep` (`790-821`) only depth>=20, only HP<=50%, not boss with alive boss, places/stands on Sungrass.
  - `swiftStep` (`823-857`) only `Dungeon.bossLevel()`, uses Swiftthistle if not `foeBeside` nearest cell to boss.
  - `soilFireStep` (`1003-1053`), `yogTrapStep` (`1110-1180`), `blindSeedTrap` (`960-1001`), `cleanseStep` (`1182-1213`) all restricted to depth 25/Yog (check callers: `yogTrapStep` inside `world` unconditionally? `yogTrapStep` checks depth<25 at `1111`; `soilFireStep` checks depth!=25; `blindSeedTrap` called? grep needed; `cleanseStep` called only depth==25 at `346`). No Icecap/Stormvine/Blindweed outside Yog, no Starflower, no Sorrowmoss poison for ordinary fights, no Warden trample.
- No Meat Pie/Blandfruit or cooking, no `Alchemize` spell, no `AlchemistToolkit`, no water fill/Well (see G3).

### Evidence
- `TODO.md` and `CHANGELOG.md` show floor 6-8 deaths were 42%/37%/61% starving before the shop fix; food pressure remains with `HUNGRY` eating waste, raw meat risk, and no cooking. The `CHANGELOG.md` entry adding shop rations (2) moved EVAL-0..1499 teacher 4.455 -> 4.621, floor 6+ 496 -> 546; food and alchemy are secondary multipliers on those deaths.
- `CHANGELOG.md` has `grep noalchemy` / `retry-noalchemy.log` evidence and `diag-alchemy-*` logs in `out/`; `issues.md`/`TODO` entries show alchemy was implemented narrowly for seed brewing in response to a scenario need rather than full strategy.
- No log evidence of crafted Meat Pie, cooked meat, exotic potions, or runestone conversions in policy code; therefore expected value from these is unclaimed.

### Concrete implementable changes
1. Food logic:
   - Delay eating until `STARVING` (or `HUNGRY` only when about to enter a boss/hazard with < half satiety? actually when hunger >= 300 and about to descend or fight tough enemy), to avoid wasting satiety; correct comment in `video_tips.md` says Hungry is warning only.
   - Never eat raw `MysteryMeat`: add a "cook" step: if standing on water? To freeze, need Icecap seed or Frost trap/wand; simpler: burn via `Firebloom` seed or fire tile, or brew Stewed Meat (alchemy) / use FrostBomb/PotionOfFrost. At minimum, treat raw MysteryMeat as non-food and only eat after cooked/frozen; add a helper `cookStep` adjacent to existing fire/ice/wand charges or convert at alchemy pot.
   - Craft Meat Pie before long boss-free stretches when Pasty+Ration+Meat held and alchemy/pot access; craft Blandfruit with Rotberry for +1 STR.
2. Alchemy:
   - Extend `alchemyChoice` beyond `SeedToPotion` to a scored recipe list: identify unknown scroll via runestones when alchemy pot reachable and scroll unknown and no Identify; 3 same seeds -> known potion; exotic upgrade (e.g. Earthen Armor, Shielding, Cleansing, Purity when 4 energy; Dragon's Blood/Toxic Essence pre-Yog 21); Meat Pie; Arcane Resin from unwanted wands; Recycle/Alchemize depending energy.
   - Allow 1-2 matching seeds only when the resulting random potion is beneficial/needed and no better recipe; use `3` seeds for identification when unknown potion types exist (3 same seeds identify the potion).
   - Track energy from `AlchemyAction`/`AlchemistToolkit`; use lab floors (4-6 crystals) to brew exotics before descending.
3. General seed use: move Earthroot/Swiftthistle/Mageroyal/Blindweed/Icecap out of boss-only gates into ordinary tough fights (e.g. Earthroot before any boss/outnumbered fight when HP>=50%, Icecap on dangerous single target/water, Starflower before likely fight, Swiftthistle for escape at 2+ adjacent). Plant seeds only on safe passable cells with escape routes (reuse `soilEscapeCell` style check).
4. Warden/Huntress subclass should trample seeds; `ClassKit` should expose seed effects when Warden (see G7).

### Risk / regression tradeoffs
- Alchemy consumes seeds that could be planted; identify energy/recipe choices against current inventory to not burn Strength potions or rare seeds. Keep seed brewing only when 3 same seeds and not needed for combat.
- Cooking/freezing adds pathing and item interactions; restrict to safe/no-enemy steps and reuse `alchemyStep` proximity logic.
- Eating later risks starvation damage; trigger on `STARVING` and keep one food safety buffer for boss floors.

### Test / gate idea
- `teachercheck` cases: at hunger 300 with 300 ration on depth 5, policy does not eat (red baseline); at `STARVING` policy eats (existing); raw MysteryMeat with no cooking option is not selected as food (red baseline); on a floor with Icecap/Firebloom or alchemy pot, policy cooks/freezes before eating; 3 identical seeds + alchemy pot brews and identifies the matching potion; unknown scroll + alchemy pot + energy converts to 2 runestones (red baseline).
- Scenarios `alchemy.*` / existing `brew.*` under `AlchemyScenarios` (see `CHANGELOG.md` `brew.seeds-beside-potion`, `brew.no-energy`), plus `food.cook-meat`, `food.meat-pie`.

---

## G6. Demon Halls and Yog-Dzewa strategy gaps (rank 6)

### What the research says
- `classes_late_game.md` §7:
  - 21-24 each have one Demon Spawner miniboss; killing one always drops Potion of Healing and reduces final boss Rippers (4 Spawners killed = no Rippers; 0 = all Rippers).
  - Pre-halls: buy torches, Ankhs, healing potions from depth-20 shop; craft elixirs; bring 4 Mapping + 4 Mind Vision if possible, invisibility/teleport/haste/levitation/purity, Earthen Armor, seeds; floor procedure: read Mapping, drink Mind Vision, light Torch, locate Spawner and stairs, route to Spawner, fight only blockers, then descend when low.
  - Enemies: Succubus charm on hit (do not melee while charmed); Evil Eye beams through armor but LoS blocked by solid; Scorpio refuses to attack adjacent and retreats; Ripper leaps telegraphed; Spawner damage capped at 20 and pitfall kills instantly.
  - `boss_strategies.md` Yog: destroy all 4 Spawners before waking; wake at 4 tiles; phases at 700/400/100 with invulnerable + fist; fists invulnerable within 4 of Yog; Deathgaze beams telegraphed one hero action, pass walls; Torch overrides darkness (mandatory); Soiled Fist 1/6 damage in grass -> fight on stone/water; Rotting heals 6 on water and toxic gas; Rusted deferred damage + 22-44 melee; Bright/Dark beams and teleport/Blindness/Torch strip; phase 5 beams every 2 turns, summons every 3.
- `general_tips.md` Q4: deep floors community recommends skipping fights straight to stairs using Mapping unless Spawners/Yog.

### What the current AI does
- Spawner policy:
  - `DescentBot.world` calls `spawnerStep(mask)` only when `Dungeon.depth == 24 && !Dungeon.bossLevel() && !foeBeside() && hero.HP * 2 >= hero.HT` (`DescentBot.java:451-454`). `spawnerStep` itself (`562-580`) walks to nearest `DemonSpawner` using `Travel.passThroughView`, with reach 30 subtle. So depths 21, 22, 23 never purposefully hunt Spawners; each Spawner's guaranteed Healing Potion is lost if skipped.
  - `hunt` (`892-934`) returns `TRAVEL_STAIRS` immediately when `Dungeon.depth >= 21 && !Dungeon.bossLevel() && legal(TRAVEL_STAIRS)` (`902`), before `prey()`/hidden search. `lateExplore` (`581-634`) returns null below depth 24 (`582`). `calmStep` (`693-696`) descends at depth >=24 if starving/low HP. So on 21-23 the teacher beelines/only fights what blocks stairs and ignores Spawners.
- Deathgaze/beam avoidance: no code references `Deathgaze`, yog beam marked tiles, or `Ballistica.MAGIC_BOLT` from Yog across `policy/`. `rockEscapeStep`/`avoidRockMove` (`1562-1585`) handle only `DelayedRockFall` (DM-300). `blindStep` handles Blindness (`1215-1355`), not beams.
- Fists: `lureFist` (`1482-1540`) pulls invulnerable fist to distance >= `FIST_LURE_DISTANCE=6` from estimated Yog cell `level.exit()+3*width` and requires no `adjacentEnemy`; it only engages when a fist is invulnerable and near; `yogStrike` (`1400-1425`) returns early if any enemy adjacent (`adjacent >=1`) unless `endgameRush`; `yogMinionStep` (`1371-1398`) targets fists (closest) or non-fist within dist 2; `finalYogStep` (`938-958`) only at Yog HP<=100.
  - No Soiled-on-grass check (only Firebloom clearing via `soilFireStep` `1003-1053`; which plants Firebloom next to soil and escapes, but doesn't score terrain or avoid grass standing); no Rotting-off-water check; no Rusted melee-range kiting; no Bright/Dark LoS cover logic (only Blindseed).
  - `CombatItems.earlySlot` (`105-132`) uses Shock/Flock at depth>=24 and Frost at depth 25 only; no Torch/Light handling anywhere (`grep Torch` in policy: none), no Mind Vision exploration prep (only `CombatItems.defensiveSlot` line 377-379 for boss chasing/charging at depth 25), no Mapping pre-halls except `CombatItems.improveSlot` reads Mapping when no enemies (`395`), which may happen on 21-24 only if reached.
- Debuffs: `cleanseStep` at depth 25 only clears Blindness (`346-349`, `1182-1213`); no Ooze/Poison/Root cure in halls beyond generic `needsHeal` and water; `blindStep` only keyed on `Blindness`.
- Resource descent: `calmStep` lines 693-696 sends hero to stairs at depth>=24 when starving or HP<=50%; `DescentBot.world` line 462-463 sends `TRAVEL_STAIRS` at depth>=21 when HP<=1/3. No pre-fight prep door check before depth 25 stairs (e.g., eat/buff/bless before stepping off stairs; `finalYogStep`/`swiftStep` handle some urgency once in fight).
- Phase invulnerability: `Tactics.invulnerable` (`216-220`) covers `YogFist`/`YogDzewa` `isInvulnerable`; `bossTarget` skips shielded DwarfKing and returns fists/invulnerable Yog fallback. So invulnerable targeting is partly safe; thresholds/phase transitions (e.g., luring before damaging Yog to 700 threshold) not modeled.

### Evidence
- `TODO.md`: no depth 25 reached in teacher snapshot; `CHANGELOG.md` and `out/` logs (`gates-yog*.log`, `retry-endgame-*`, `retry-spawners*`, `retry-yog*.log`) show extensive attempts at Yog/endgame fixes, with recent entries for spawner rooms, fists, blind, soil fire, final rush. The remaining missing pieces above match exactly the entries still open or narrowly gated.
- `CHANGELOG.md`: "Travel leaves skeleton remains and tombs alone" fixed wraith deaths, but no Spawner-change entry exists for depths 21-23; `spawnerStep` depth==24 gate is visible in code. `lateExplore` depth<24 gate is visible in code (`582`).
- `out/evidence/descend-30.csv` only shows depth 1 training, so the teacher remains the benchmark for endgame.

### Concrete implementable changes
1. Spawner-first policy: run `spawnerStep` on depths 21-24 (not just 24) when the Spawner is known/reachable and hero HP >= ~40%, regardless of `foeBeside` (let `Tactics.approach` handle blockers first) and without requiring `HP*2>=HT` (use a lower threshold depending on nearby enemies). When Spawner room is known, override `hunt`'s straight-to-stairs shortcut (`902`) until the Spawner is dead or hero is below safety threshold; count Spawners killed in features/reward.
2. Pre-floor prep step: when arriving on 21-24 and no visible threat, use known `ScrollOfMagicMapping` once per floor (not every floor if scarce), `PotionOfMindVision`, and Torch/Light item if available; pre-depth-25 check before leaving stairs: drink Haste/Earthen Armor/Toxic Essence/Dragon's Blood if carried, use class buffs/shields, eat if below half satiety.
3. Deathgaze reactive step: add a `beamEscapeStep` analogous to `rockEscapeStep`: find `YogDzewa` cast/telegraph state (or marked cells via engine method/field; add getter if needed, additive only per engine rules), move off marked cells, prefer perpendicular movement; do not let `blindStep` override it.
4. Fist-specific counters:
   - Soiled: if standing on grass/flamable near it, prefer stone/water cell; keep `soilFireStep` but also check `soil.terrain`/`level.flamable` when choosing attack cell, and consider not fighting in grass before planting fire.
   - Rotting: avoid water cell and toxic blob cells; if on water, step off.
   - Rusted: after attacking, prefer keeping distance 2+ via corridor neighbor/kiting when HP<40%; don't stand adjacent when below 40%.
   - Bright/Dark: break LoS or close to melee; prioritize them over other fists when in LoS and ranged attack available; keep spare Torch/Light duration check.
5. Cleanse extension for halls: clear Burning/Ooze/Poison/Root/Blind with Purity/Cleansing/Mageroyal anywhere, not only Yog Blindness; ensure `PotionOfPurity` used when `BlobImmunity` needed for Rotting gas / Burning Fist fire.
6. Phase-threshold discipline: before hitting Yog across 700/400/100, be positioned away from exit/Fist spawn and not cornered; use ranged/distance as primary.

### Risk / regression tradeoffs
- Hunting all four Spawners costs turns and food/hunger; measured earlier `descend-30` showed no depth progress in training, so teacher EVAL must confirm +depth not just Spawner kills. Use reach/HP gating and preserve stairs exit when low.
- Adding new engine observation for Deathgaze telegraph must stay observation-only (engine boundary: getters allowed; logic changes uncommitted). If no readable field exists, first add a read-only getter and test.
- Prep consumption of Mapping/Mind Vision may waste scrolls on floors already known; gate on `Travel.explored(level)` or unknown count.

### Test / gate idea
- Scenario/gate `halls.spawner-first`: seed depth 22 with a Spawner room and stairs; teacher moves to Spawner before stairs and kills it when HP healthy; when HP low, still allowed to descend (red if depth==24 gate remains).
- `halls.beam`: Yog at phase with beam telegraph on hero cell; assert hero leaves marked cells before resolution (red baseline).
- `halls.fist.soil-grass`, `halls.fist.rotting-water`, `halls.fist.rusted-range`, `halls.fist.bright-los` scenarios using existing `HallsScenarios` patterns (`CHANGELOG.md`).
- Existing gate names from `CHANGELOG.md`: `halls.*` family, `scenariocheck`, `viewcheck`, `verifyall`; run `scenarios` on new cases.

---

## G7. Class subclasses, talents, and armor abilities are not modeled (rank 7)

### What the research says
- `classes_late_game.md` §1-6 (all classes):
  - Warrior: Gladiator best general pick (combo moves Clobber/Slam/Parry/Crush/Fury); Berserker high-risk wants upgraded gear/rage; Heroic Leap (best default, mobility/escape), Shockwave (crippling range), Endure niche; talents Hearty Meal, Liquid Willpower, Runic Transference, Lethal Momentum, Improvised Projectiles, Hold Fast, Strongman, Heroic Energy; Broken Seal transfer first upgrade.
  - Mage: Warlock safest (Soul Mark then attack to heal, Soul Siphon/Soul Eater), Battlemage staff procs/charge; Elemental Blast/Wild Magic/Warp Beacon; talents Backup Barrier, Shield Battery, Arcane Vision, Desperate Power, Wand Preservation; never re-imbue bad wand and waste staff.
  - Rogue: Assassin burst/execute (preparation 9 turns invisible, blink execute, boss threshold reduced), Freerunner momentum/kiting; Smoke Bomb escape, Shadow Clone, Death Mark; talents Cached Rations, Silent Steps, Wide Search, Rogue's Foresight, Enhanced Lethality; cloak management.
  - Huntress: Warden survivability/trample seed buffs/grass sight, Sniper ranged armor pierce + thrown setup; Spirit Hawk scout, Nature's Power kiting, Spectral Blades with strong melee; Spirit Bow free ranged; talents Survivalist's Intuition, Nature's Bounty, Point Blank, Seer Shot.
  - Duelist: Champion flexible pair/swaps/Combined Lethality execute, Monk energy/low-tier gear; Feint defense, Elemental Strike enchant, Challenge isolation; weapon abilities (Lunge etc.) share charges; talents Aggressive Barrier, Swift Equip, Precise Assault.
  - Cleric: Paladin easiest (Lay on Hands shielding, Smite execute, Aura, Wall of Light; Cleanse; Holy Weapon/Ward); Priest ranged (Holy Lance, Hallowed Ground, Radiance, Mnemonic Prayer); Trinity/Ascended Form; talents Satiated Spells, Shield of Light, Sunray, Divine Sense, Bless, Cleanse.
  - AI pitfalls per class listed in §1-6.

### What the current AI does
- Subclass/ability selection:
  - `preferredSubclass` (`DescentBot.java:318-320`) returns `heroClass == MAGE ? 1 : 0`. `HeroSubClass` enum order (`core/.../HeroSubClass.java:35-51`): 0=BERSERKER, 1=GLADIATOR, 2=BATTLEMAGE, 3=WARLOCK, 4=ASSASSIN, 5=FREERUNNER, 6=SNIPER, 7=WARDEN, 8=CHAMPION, 9=MONK, 10=PRIEST, 11=PALADIN. Wait — the code returns index 1 for Mage, but `preferredSubclass` returns value 1; in menu selection the option index is per-class list, not global enum ordinal. Need treat as menu option: in `WndChooseSubclass` options are the class's two subclasses in class order; Mage index 1 = WARLOCK (good), others index 0 = first defined for that class. Class order in `HeroSubClass` per class: Warrior [BERSERKER, GLADIATOR] -> index 0 = Berserker (research recommends Gladiator); Rogue [ASSASSIN, FREERUNNER] -> 0 = Assassin (recommended); Huntress [SNIPER, WARDEN] -> 0 = Sniper (research recommends Warden for AI-safe); Duelist [CHAMPION, MONK] -> 0 = Champion (recommended); Cleric [PRIEST, PALADIN] -> 0 = Priest (research recommends Paladin/easiest). So current choice is wrong or suboptimal for Warrior, Huntress, Cleric by research consensus.
  - `preferredAbility` (`322-328`): Warrior 2, Huntress 1, others 0. `HeroClass.abilities` (`HeroClass.java:282-292`) order: Warrior [HeroicLeap(0), Shockwave(1), Endure(2)] -> index 2 = Endure (research says Heroic Leap best default); Huntress [SpectralBlades(0), NaturesPower(1), SpiritHawk(2)] -> index 1 = Nature's Power (research values Spirit Hawk most for utility/scout, Nature's Power for kiting); Mage index 0 = Elemental Blast (strong); Rogue index 0 = Smoke Bomb (best defensive); Duelist index 0 = Challenge (research warns never Challenge at low HP/boss; Feint default defense); Cleric index 0 = Ascended Form (good late).
- Talent choice `TalentChoice.pick` (`TalentChoice.java:14-28`): ranks by fixed position order `POSITION_ORDER = {3,2,0,1}` (`line 8`) across tiers; no per-class/talent ranking. So it picks last/fourth slot in tier then third etc., not recommended talents (e.g., Warrior Hearty Meal/Liquid Willpower, Mage Shield Battery, Rogue Silent Steps, Huntress Point Blank, Cleric Cleanse).
- Cleric spells `ClassKit.usefulSpell` (`28-34`) only Holy Ward/Holy Weapon/Guiding Light; `spellOption` (`40-60`) only casts Ward/Weapon when threatened then Guiding Light; no Lay on Hands (tier 1/3?), Smite, Cleanse, Sunray, Radiance, Holy Lance, Hallowed Ground, Bless, etc. `improveSlot` never equips/uses Holy Tome spells outside combat except `usefulSpell` in `rangedSlot` (`1969`), so no pre-buff or emergency shield.
- Mage: `rangedSlot` handles MagesStaff only if `wand().curCharges > 0` (`1957-1961`, `CHANGELOG` fix preventing unequip); `ClassKit.staffBlowTarget` (`73-83`) only picks adjacent target if staff has charges; no Warlock Soul Mark tracking/behavior (generic attack after zap may kill before mark, no refresh, no heal maximization), no wand imbue selection (even though `ITEM_MENU`/`ITEM_ALT` exists per `CHANGELOG`), no Shield Battery self-zap, no Wild Magic/Elemental Blast targeting, no Backup Barrier timing.
- Rogue: `ClassKit.cloakReady` (`85-91`) and the `world`/`useSlot` checks (`497-500`, `1897`) activate Cloak only when `approaching()` (enemy at distance 2, non-boss, non-ranged, lines `1748-1760`); no Assassin wait for preparation/9 turns invisible, no Smoke Bomb/Death Mark/Shadow Clone use (only generic non-target ability in `abilitySlot`), `lunges` only Rapier at distance 2 (`93-105`).
- Warrior: no combo tracking (`WndCombo` indicator action exists per `CHANGELOG` but no policy code chooses it), no Broken Seal attachment/transfer, `abilitySlot` handles Endure only among targeting/non-targeting cases (`2264-2281`); Heroic Leap/Shockwave never used; no Parry/Slam/Crush/Fury.
- Huntress: Spirit Bow used via `rangedSlot` (`1969`) automatically; no `SpiritHawk`, no Sniper thrown-then-bow special, no Warden trample/seeds (seed steps only hard-coded above), no `Nature's Power` kiting.
- Duelist: `ClassKit.lunges` (`93-105`) only Rapier Lunge at distance 2 with charges; no weapon ability selection, Champion swap, Monk energy/abilities, Elemental Strike/Feint/Challenge; `preferredAbility` picks Challenge (0).
- Armor abilities: `abilitySlot` (`2254-2286`) immediately requires `!ability.useTargeting()` (`2257`), so every targeting armor ability is never used; for non-targeting, only checks `ability instanceof Endure` special or generic `if (foeBeside() && (bossHunting() || HP*3<=HT*2)) return slot` (`2284`), except `ElementalBlast` requires MagesStaff (`2282-2283`). `world` only calls `abilitySlot` inside `Dungeon.depth>=25 && HP*2<=HT` urgent (`382-385`) and later every turn (`393-394`), and `finalYogStep`; no planned use for Heroic Leap to escape/cross, Spectral Blades, Nature's Power, Wild Magic, Shadow Clone, Smoke Bomb escape, etc.
- No talent-specific behavior hooks: e.g., Liquid Willpower shield on potion, Back Barrier, Soul Eater, Silent Steps, Cached Rations, Wide Search (search radius) etc. Talent choices may be picked by `TalentChoice` but policy doesn't exploit them.

### Evidence
- `CHANGELOG.md` lists scenario coverage for every subclass/talent/ability (`subclass.*`, `talent3.*`, `talent4.*`, `armor-ability.*`, `AbilityScenarios`) showing the engine supports and gates these mechanics, but the policy does not invoke most of them. `grep` for Cleric spells / ability classes in `policy/` confirms only Endure, ElementalBlast check, Cleric starting three spells.
- `classes_late_game.md` explicitly lists AI pitfalls matching these: Mage Warlock unmarked attacks, Rogue Assassin without prep, Huntress seeds/hawk unused, Duelist abilities capped, Cleric no shielding/cleanse, Warrior combo expiration.
- `TODO.md` says no run reaches depth 25; incomplete class kit removes the power curve needed after depth 10 and depth 20.

### Concrete implementable changes
1. Fix selection defaults first (low risk, big impact): subclass menu option Warrior=GLADIATOR (1), Huntress=WARDEN (1), Cleric=PALADIN (1), keep Mage=WARLOCK (1), Rogue=ASSASSIN (0), Duelist=CHAMPION (0); ability defaults Warrior=Heroic Leap (0), Huntress=Spirit Hawk (2) or Nature's Power depending on class test, Duelist=Feint (2) (index map: [Challenge0, ElementalStrike1, Feint2] per `HeroClass.java:290`), Cleric Trinity? or Ascended Form (0), Mage Elemental Blast (0), Rogue Smoke Bomb (0).
2. Implement per-class loops with small modules under `policy/`:
   - Cleric: pre-buff Holy Ward/Weapon when safe, Lay on Hands before big incoming hit / at HP<=70% with boss, Smite when enemy below execute threshold, Cleanse on debuffs/Charm/Bleed, Wall of Light between scorpio/eye LoS, Sunray/Holy Lance on demons/undead, Hallowed Ground on chokepoint.
   - Mage Warlock: mark target before committing melee/ranged if no mark, attack marked targets to heal, refresh mark, avoid dumping all charges (save one for mark/Backup Barrier), Shield Battery self-zap before descending/door.
   - Rogue Assassin: if Cloak charges and isolated humanoid target, cloak up to 9 turns then blink execute; Smoke Bomb exit at low HP/2+ adjacent; use Death Mark on bosses/elites only when can exploit.
   - Warrior: track Combo buff count; use Clobber at 2 for pit/escape, Slam at 4 single target, Crush at 8 group, Fury at 10 boss; Parry at 6 vs telegraphed high damage; attach Broken Seal with first upgrade and transfer; Heroic Leap for escape/chasm crossing/spawners.
   - Huntress: use Spirit Hawk scouting when available, Warden seed tramples and plant cover, Sniper throw first then special bow shot; keep distance for armor pierce.
   - Duelist: track `Charger` charges; use Rapier Lunge at range 2, Feint to bait attacks, Elemental Strike with enchant AoE/vampiric; Champion weapon swap/Twin Upgrades; Monk build energy on weak enemies and use Dragon Kick into pits/Monk Meditate outside fights.
3. Talent re-ranking: replace `POSITION_ORDER` with per-class/talent priority table (e.g. Warrior Hearty Meal > Liquid Willpower; Mage Backup Barrier/Shield Battery; Rogue Silent Steps/Cached Rations; Huntress Point Blank/Seer Shot; Duelist Aggressive Barrier/Swift Equip; Cleric Cleanse/Lay on Hands; tier 4 Heroic Energy always). Gate with talent choice tests.
4. Generalize `abilitySlot` to allow targeting abilities by extending `DescentBot.world` to pick a target cell/seat (existing `aimSeatCell`/`TARGETING` infrastructure) and call `USE` on the class armor; add per-class ability use conditions (escape, AoE clump, boss burst, buffs).

### Risk / regression tradeoffs
- Changing subclass/ability defaults is low code risk but only testable from depth 10/20; use scenario forcing to validate menus and then EVAL depth at 10/20.
- Class modules add many conditional paths; keep each behind class checks and test per class with scenario runs to avoid cross-class label changes.
- Aggressive ability usage can waste charges before bosses; reserve one charge for defense where research says so (e.g., Mage magic, Duelist Feint, Warrior Leap).

### Test / gate idea
- Extend `teachercheck`/scenario suite:
  - `subclass` menu selection: given Tengu defeated, each class selects expected subclass index (`WARRIOR` Gladiator, `HUNTRESS` Warden, `CLERIC` Paladin, `MAGE` Warlock, `DUELIST` Champion, `ROGUE` Assassin).
  - `armor-ability` choice: expected ability per class (Warrior Leap, Huntress Hawk, Duelist Feint).
  - Per-class mechanic cases: Cleric Lay on Hands shield pops when threatened; Mage marks then hits marked enemy (heal positive), Shield Battery before descend; Rogue Assassin waits/cloaks then executes or Smoke Bomb blinds adjacent and moves; Warrior builds 4 combo then uses Slam (damage > plain attack); Huntress Hawk/seed; Duelist Lunge/Feint; targeting ability (Heroic Leap) used to leave an adjacent pack.
  - Mutation checks: removing class rule flips the corresponding case (consistent with `CHANGELOG` mutation style).

---

## G8. Dwarf King phase mechanics (rank 8)

### What the research says
- `boss_strategies.md` §4 (source `DwarfKing.java`, `Barrier.java`, `Char.java` Life Link):
  - HP 300/450, melee 15-25, armor 0-10, undead.
  - Phase 1: alternates teleporting a subject next to hero and creating Life Link with furthest unlinked subject; damage to either King or linked minion split ceil(dmg/2) to each; link breaks on minion death; summons every 10-14 turns (8-10 Badder) with 3-turn (2 Badder) windup; every 4th summon (normal) Monk/Warlock; Badder adds Golem; all level-scaled.
  - Phase 2 trigger HP<=50/100: teleports to throne, immovable, all summons die and links drop, gains Barrier shield = maxHP (300/450). Phase 2 invulnerable to direct damage; each minion death/successful spawn failure deals HT/12 (25/37) to shield, shield also decays ~5% per turn; waves gated by shield: normal 4 Ghouls, at <=200 three Ghouls + Monk/Warlock, at <=100 Warlock+Monk+2 Ghouls; Badder 6 Ghouls etc up to 18 + Golems. Blocked spawn on hero deals 20-40 damage.
  - Phase 3 shield 0: mobile/vulnerable, keeps summoning while <4 minions; all damage deferred (Viscosity-style) until banked reaches HP; on death remaining summons die, Crown drops, Degrade cleansed.
  - Minion handling: kill Warlocks first (Degrade cripples healing), Monks parry physical (use magic/ranged), Ghouls revive while partner lives (finish pairs together); phase 2 fastest route kill every spawn quickly with AOE/multi-target; stay 2+ from throne during spawn; Life Link is a wash (focus linked minion to break link or chip King).

### What the current AI does
- `DescentBot.bossTarget` (`1629-1659`):
  - Detects `DwarfKing` with `DKBarrior` buff as `shielded` (`1633-1635`).
  - When `shielded && summon == null` picks nearest non-boss enemy as `summon` (`1638-1640`); returns `summon` before everything except... `if (shielded && summon != null) return summon` (`1656`), else `if (pylon != null) return pylon`, else `boss`/`invulnerable`. So phase 2 targets nearest arbitrary minion, not Warlocks/Monks first; no clustering/AOE.
  - `Tactics.strike` (`159-196`) skips shielded King (`170`), also skips Dwarf King adjacent target only unless `king == null`? Lines `171`: `if (mob instanceof DwarfKing && adjacent && king == null) king = mob;` but earlier line `170` skips if `DKBarrior`; in phase 3 (no Barrier) adjacent king becomes primary `hit` (`188`) before `guardian`/`foe`, good for phase 3 melee.
  - `Tactics.weaker` (`141-146`) sorts minions by `HP * (hero.attackSkill+def.defense)/hero.attackSkill`, so a high-HP Golem/Monk can be costlier than a Warlock and Warlocks are not prioritized for Degrade.
- No Life Link check (`LifeLink` absent from policy imports/grep), so linked minion not preferred.
- No throne-distance check: no code in policy references `DwarfKing` position or throne except `bossTarget` shielded state; hero may stand adjacent/next to throne during phase 2 spawns and take 20-40 blocked-spawn damage.
- No phase 3 deferred-damage awareness: `attack`/`rangedSlot` just attack; no sustained-pressure planning, but `bossWeaponSlot`/`spellbook`/abilities may use burst; `CombatItems.spellbookSlot` specifically checks `shielded` for `danger` (`2325-2331`) so Unstable Spellbook only fires in DK phase 2 shield, not phase 3; `rockEscapeStep` irrelevant.
- Phase 1 threshold discipline: no check before crossing 50% to pre-clear links/summons; `bossTarget` attacks King when no shielded? King has no `DKBarrior` in phase 1, so `bossTarget` may return King (boss with HUNTING) and `attack` melee it while adds/life links active. No cooldown tracking for summon windup (3 turns).

### Evidence
- `superintelligence/TODO.md` progress snapshot lists `"Dwarf King phase-2 shield/summon handling"` as a current blocker; `CHANGELOG.md` has entries `"Dwarf King crown and class armor abilities"`, `"Dwarf King barrier targeting"`, `out/` logs `diag-dkfix*.log`, `retry-dkfix*.log`, `gates-dk*.log`, `retry-linkeddk.log`; `retry-link-*`, `gates-linkeddk.log` indicate Life Link was investigated; still listed as blocker in snapshot.
- `research_notes/.../boss_strategies.md` flags "ignoring Warlocks, bursting in phase 2, standing next to throne, expecting burst finisher in phase 3" as typical deaths.

### Concrete implementable changes
1. Priority target function for Dwarf King minions:
   - Phase 2: score minions by `Warlock` (highest, apply Degrade) > `Monk` (if magic/ranged available; physical hits parried) > low-HP Ghoul pairs finish > Golem; prefer minions adjacent or within 2 for melee, use wands/AOE on clusters.
   - Phase 1: if `LifeLink` exists on a minion, focus that minion when it is cheaper than King; otherwise finish linked minion before pushing King through 50% threshold.
2. Throne spacing: when `DwarfKing` is on throne/phase 2 and summon windup imminent or any phase 2, forbid ending within distance 1-2 of throne (prefer distance >=2, and avoid spawn cells around throne). Add a movement filter in `Tactics`/`DescentBot` during DK fight.
3. Phase transition discipline: in phase 1, if King HP is near 50% (or Badder 100) and adds/links alive, clear adds first; avoid large burst wand hits that skip phase trigger with adds up; after phase 2 starts, keep minion kill rate high and don't waste turns on King (already skipped by `invulnerable`/Barrier checks).
4. Phase 3: ensure sustained attacks and Ranged/Wand usage; since damage is deferred, don't rely on Unstable Spellbook burst alone; keep clearing minions when 4 are alive; use moves that don't dump charges unnecessarily.
5. Add `LifeLink` observation/getter if not exposed; if read-only getter needed, add under engine boundary as observation (uncommitted test first, then propose).

### Risk / regression tradeoffs
- Warlock priority may pull hero into packs/other minions; use range/wand first if not adjacent and keep escape.
- Throne spacing adds movement restriction that can trap hero if surrounded; allow distance 2 only when path exists, fallback to attacking.
- Phase 1 threshold gating could slow King damage when player is strong; gate on adds count >0 and HP thresholds only in normal/Badder, test at depth 20.

### Test / gate idea
- Scenarios `city.king-warlock-priority`, `city.king-link`, `city.king-throne-spacing`, `city.king-phase3`: seed DK room with a Warlock+Ghoul, assert Warlock targeted first; link on Ghoul prioritized; hero never ends adjacent to throne during a spawn if a safe cell exists; phase 3 continues attack after shield breaks.
- `teachercheck` cases around `bossTarget` with shielded DK and Warlock present (red baseline nearest-minion order).

---

## G9. Shop economy, selling, bag choice, and shop safety (rank 9)

### What the research says
- `general_tips.md` Q1/Q3/Q4:
  - Shops on 6, 11, 16, 20 (last requires Imp quest; after failure still opens before descending 21).
  - Guaranteed stock: Remove Curse, Identify, Magic Mapping, Potion of Healing, 2 extra random potions, 2 random scrolls/potions, 2 Small rations, stack of 2 tipped darts, Stone of Augmentation, Alchemize spell, Ankh, chapter weapon+armor (identified +0 uncursed), bomb stack or honeypot, Arcane Stylus (70%) or random ring/wand/artifact, bag chosen by category most carried (drop other categories before descending to choose bag).
  - Prices: items cost `5*chapter*base price`, sell `1/2*chapter*base price`; Ankh base 500g, Bombs 150g, Honeypot 50g, Stylus 300g.
  - Shopkeeper flees if you fail to steal, damage/debuff him, or identify/test items inside shop.
  - Buy gear only when needed; buy essential healing/utility; sell excess; items not needed sell for gold; keep one curse-removal and escape option.
- `classes_late_game.md` §7-8: buy torches, Ankh(s), healing potions from final shop; craft elixirs; bring 4 Mapping + 4 Mind Vision if possible; stack seeds/consumables; final shop on 20.

### What the current AI does
- `Shopping.rank` (`Shopping.java:31-41`) only:
  - `Food`: rank 0 if total held Food < `RATIONS_WANTED=2` (`line 23`);
  - `PotionOfHealing`: rank 1;
  - `Armor`: rank 2 if `DescentBot.betterArmor`;
  - `MeleeWeapon`: rank 3 if `DescentBot.betterWeapon`;
  - everything else `-1` (ignored).
- `Shopping.step` (`43-61`): walks to best affordable heap; marks `tried` when reaching heap (`59`); does not avoid a path that passes other for-sale heaps (sets them false as non-target, but `Travel.passThrough` may still cross them? It only excludes `heap.pos` for other for-sale heaps in `walk`, good) and does not sell items or choose bag; no condition for `ShopRoom`/shopkeeper position or "don't use/identify in shop".
- `DescentBot.world` does not guard against `Shopkeeper` in room when `improveSlot`/`target` reads unknown scrolls/identifies/drinks potions; only generic priority. Shopkeeper fleeing check exists in engine `ShopRoom`/`Shopkeeper`; if an item is used inside shop, keeper can flee (`general_tips.md` Q2). No policy check for shop room bounds or `Shopkeeper` NPC. `Shopkeeper` is referenced only in disabled `secretStep` (`655-657`) and import in `Shopping.java:5` not used for guard.
- No Ankh purchase, no bag/sell logic, no potion/scroll stock purchase, no Torches in shop list; `dropSlot` (`2418-2430`) exists only for `needsAmuletRoom` amulet pickup (`338-341`), not for bag choice/selling.

### Evidence
- `CHANGELOG.md`: shop buying raised EVAL-0..1499 4.455 -> 4.621 and floor 6+ 496 -> 546, indicating shop value is real; previous entry noted floors 6-8 starvation 42/37/61% before shop fix. `out/evidence/descend-30` shows training progress limited, but teacher gains from shop were large.
- `grep` in `Shopping.java` shows only four item classes; no `Ankh`, `ScrollOfIdentify`, `ScrollOfRemoveCurse`, `ScrollOfMagicMapping`, `ArcaneStylus`, `Bomb`, `Bag`, `Torch`, `PotionOfPurity`, `PotionOfInvisibility`, `PotionOfHaste`, `PotionOfLevitation`. The guaranteed shop stock list from `video_tips.md` and `general_tips.md` is therefore unused.
- `secretStep` disabled (`if (true) return null;`) also means shop hidden-door access (shop room door can be hidden per `video_tips.md` comment and `general_tips.md` Q3? In SPD shop door isn't hidden normally but secret room near shop detection was in `secretStep`) is not searched.

### Concrete implementable changes
1. Expand `Shopping.rank` to a safe purchase priority per run state:
   - Keep 2 rations + 1 healing potion baseline; then buy `Ankh` if none/for depth 20-25 backup; `ScrollOfIdentify` if unknown gear/potions and none; `ScrollOfRemoveCurse` if none and unidentified gear risk; `ScrollOfMagicMapping` if depth>=16/held<1; `ArcaneStylus`/bombs/honeypot/darts if gold surplus; `PotionOfPurity`, `PotionOfInvisibility`, `PotionOfHaste`, `PotionOfLevitation`, `PotionOfMindVision` for halls/Yog prep; armour/weapon only if `better*` and tier-appropriate; bag only if inventory pressure.
2. Add selling policy in shop: sell excess gear/duplicate items/weapons not planned to upgrade (check `betterWeapon`/class needs, keep spare weapon for blacksmith? research saves like weapon but low priority), using existing shop trade window/action support; guard against selling unique/quest/Amulet/Ankh gear.
3. Bag choice: drop other categories only when inventory full/at stairs before shop? Implement only if action space and scenarios support, otherwise leave; at least avoid picking up all categories and sell extras.
4. Shop safety guard: in `DescentBot.world`/`improveSlot`/`target`, if hero is inside shop room (or `Shopkeeper` within shop bounds) do not read unknown scrolls/drink unknown potions/identify items; move outside or wait. Add scenario to verify keeper stays.
5. Raise `RATIONS_WANTED` dynamically by depth/hunger (e.g. 2 early, 3 on depths 20 before halls; food stock is 2 Small rations at shop); preserve gold for Ankh (500g at depth 6, 750 at 11, etc. per price formula) when still affordable at next shop? Research says Ankh valuable; set reserve.

### Risk / regression tradeoffs
- Gold is finite and early armour/weapon purchases can help survive floors 1-8; fixed priority Ankh may delay critical gear. Score by expected HP saved and current gear deficit, test on EVAL-0..N.
- Selling may discard useful situational gear (e.g., spare weapon for Blacksmith, tools, rings for class); keep whitelist of safe sells (duplicate rations? no; excess low-tier weapons/armor, duplicate potions above reserve) and never sell unidentified without need.
- Shop guard may block beneficial actions while in shop; restrict to `ShopRoom` level or `Shopkeeper.isAlive` adjacent area.

### Test / gate idea
- `scenario` / `teachercheck` cases:
  - Shop with no Ankh and 500g: buys Ankh (or rations if starving then Ankh when affordable) — red baseline ignores Ankh.
  - Shop with unknown potion + known Identify inside shop: policy steps out before reading/identifying and keeper does not flee (`teachercheck` red baseline).
  - Sell: pack has 2 tier-1 weapons, shop -> sells lower-score one without selling equipped/planned weapon; gold increases.
  - Mapping/Haste/Invisibility purchase priority in Demon Halls prep (depth 20 shop) scenario.
- Gate via existing `shop.*` family (`CHANGELOG.md` `shop.room` etc.) and `teachercheck`.

---

## G10. Exploration, traps, piranha vaults, hidden rooms, stealth (rank 10)

### What the research says
- `general_tips.md` Q2/Q3/Q4:
  - Traps: known traps visible/avoided; throw an item from distance to disarm most traps (except teleport/explosive may destroy/teleport item); Levitation 20 turns avoids ground traps/chasms; auto-aiming traps target nearest creature; Prismatic Light reveals traps/hidden doors radius 2; permanent/auto-aim/rockfall traps never in hallways; uncover suspicion by search/examine; unknown room first tile suspicious.
  - Trap rooms guarantee Potion of Levitation on floor (or 2 Stones of Teleportation) and chest with floor prize/weapon/armor never cursed; piranha vault guarantees Potion of Invisibility on depth, use it before opening and step one tile at a time, or teleport/Fadeleaf piranha, ranged/fishing spear; never melee adjacent piranha.
  - Hidden rooms: cannot floor 1, 2-3 per region (3 Halls), types include library/armoury/laboratory/larder/maze/secret garden/well, maze chest uncursed with 33% extra upgrade; hidden room has one hidden entrance; scroll of Teleportation prioritizes unexplored; every floor 5 has Rat King hidden room.
  - Search community: examine twice reveals adjacent secrets/traps; wide search Rogue.
  - Stairs: retreat via stairs; depth 16+ skip fights straight to stairs using Mapping; floor 1 no hidden rooms/traps other than Worn Dart.
  - Special rooms: Sacrificial Altar spawns upgraded weapon (cursed if not generated), Crypt upgraded armor (cursed), needs kiting enemies (Scroll of Rage helps); Well of Health/Awareness effects; Scroll of Rage amok for altar/rooms.
- `video_tips.md`: examine everything with magnifying glass/E before fighting; diagonal movement; search/avoid unknown traps; carry unknown scrolls upstairs to identify safely; stairs retreat; grass dew.

### What the current AI does
- Search/hidden rooms:
  - `DescentBot.hunt` (`892-934`) does `prey()` first, then if no prey sets `searchLevel`/`searchTarget`, computes `searchSpot` using `spot(level, c, done, nearUnknown)` (`1661-1679`) over `Travel.passThroughView`; `spot` detects a non-passable cell `w` adjacent to stand cell `c` that is known, not done, and (if nearUnknown) borders unknown. When at the spot returns `Action.SEARCH` (`929`, `933`). So basic wall search for hidden doors exists, but:
    - `searched` is keyed by `depth*64+branch` (`913`) and `done` bitset is only set for neighbors when `target==hero` (`927`) or when `target<0`? It persists across floor revisits (doesn't reset per level except `reset()` clears `searched` only on bot reset, not per depth change? `searched.clear()` in `reset()` at `128`; entering a new depth doesn't clear but key different; revisiting same depth retains done bits, good to prevent re-search but also never revisits if search disturbed? likely okay).
    - Hidden rooms behind a wall with known empty area? If hidden room tile unknown, wall borders unknown -> works; but `Travel.passThroughView` may not include unknown-area frontier cells? `Travel.passThroughView` likely only known passable area, `spot` loops all `level.length()` cells via `searchSpot` not limited to view? `searchSpot` builds distance map using `passThroughView`, loops all cells c, so could pick cells far? PathFinder distance map only reachable known; okay.
    - `secretStep` (`648-685`) is disabled by `if (true) return null;` (`649`), so specifically no search around shop for hidden doors/altar secrets beyond generic hunt; no Altar/Crypt/Well special-room targeting.
  - No `SEARCH` before stepping on unknown trap tiles unless frontier search coincidentally; no throwing junk/item at visible trap to disarm; no `PrismaticLight` use; `CombatItems` handles only bombs/potions/stones/frost/etc. thrown in combat. Mara? no.
- Traps/hazards:
  - `Travel.hazards`/`TravelHazards`, `Tactics.evasiveWalk` (`285-298`) and `DescentBot.escape` (`1703-1738`) avoid known harmful cells/traps; `Travel.trapBlocks` exists (`Travel.java:365`) for travel; `Tactics.walkable`/`evasiveWalk` exclude active trap cells and hazards.
  - `DescentBot.world` only uses `PotionOfLevitation` in supercharged DM300 (`415-418`) and at depth>=24 when no enemies (`442-446`); `CombatItems.defensiveSlot` has no Levitation/Teleport for trap rooms/chasms; no trap-room detection or use of guaranteed Levitation; `escape` doesn't consider unknown trap risk except `Travel.harmful` known; no `Fadeleaf`/`Teleportation` for chasm/trap, no `Stormvine` chasm push except Yog `yogTrapStep` (depth 25); `Positioning.leavePiranha` (`Positioning.java`) leaves adjacent piranha water and avoids pool.
  - Piranha vaults: `TravelHazards` closes piranha water and shore; `DescentBot` never uses guaranteed `PotionOfInvisibility` to loot piranha vault chest; `Travel.item()`/frontier skip hazards so loot behind pool likely ignored (`Travel` rules from CHANGELOG fixed piranha deaths by avoidance, not looting).
  - No trap disarming by throwing an item (`CombatItems.throwSlot` only throws explosives/gases/utility at mobs, not at traps); no `StoneOfShock`/`Flock` for trap? no.
- Exploration scheduling:
  - `calmStep` (`687-701`): uses `TRAVEL_ITEM`, `TRAVEL_EXPLORE`, demands rest thresholds; `hunt` searches frontier after prey. `lateExplore` only depth>=24. `Travel` unchanged. No floor 1-4 full-clear/XP pacing target; no search hidden rooms systematically after visible clear; no special room hunting (altar/crypt/well/trap room), no piranha vault, no library/armoury target.
- Stealth/grass:
  - No high-grass surprise loop: `Tactics.act` only bits at `421-432` ("surprisedBy" currently), `planDance` only door; no `level.grass`/tall grass checks, no Stealth/Warden/Light Cloak/Silent Steps, no `Invisibility` potion usage except `CombatItems.defensiveSlot` at critical/boss supercharged (`369-370`), no using invisibility to approach/ambush or avoid sentries/piranha.
  - `Tactics.ranged` list includes `Eye`, `Scorpio`, `Warlock`, `Necromancer`, `Shaman`, `Trickster`, `DM100`, `Tengu`, but no stealth/cloak counters (Warlock/succubus charm etc.).
- Class stealth/identification: Rogue starts with Cloak (handled as generic cloak open only when approaching), no `Sneak`/`Silent Steps`, no `Wand of Prismatic Light` scouting.

### Evidence
- `CHANGELOG.md`:
  - `TravelHazards` fix: piranhas killed teacher in 88/500, sentries 28/500; those were from `TRAVEL_ITEM` walking into room hazards; current rules close them, but no loot retrieval behind piranha water and no trap-room Levitation inference.
  - `Travel` rules 2/3/4 fixed piranha shore, locked exit stalls, skeleton remain wraiths (34/500 wraith deaths) and NPEs; locked rooms added unlocking (strength at floor 6 rose 11.8 -> 12.2, armor tier 1.56 -> 1.78), showing room-special features matter.
  - No `CHANGELOG` entries for hidden-room detection (except `secretHint` scenario for Rogue's Foresight), trap disarm, trap-room Levitation, or piranha vault Invisibility; `out/evidence/` logs `diag-traps-w.log`, `gates-trap*.log`, `retry-trap*.log` exist for trap avoidance tests, not looting/disarming.
- `TODO.md`: "Magical fire and trap rooms: travel still enters `MagicalFireRoom` and `TrapsRoom`; prototype gained +0.01 and +0.02 ... left out of `TravelHazards`." So trap rooms are still a known gap.

### Concrete implementable changes
1. Hidden/special room sweep: after a floor's visible area is cleared, run a bounded search sweep around all known walls bordering unknown tiles / all room corners, with search budget (turns) and skip on floor 1; integrate `secretStep` for shop door or delete dead code (currently `if (true)` is a clear trap). Use `Travel.known` to avoid searching already-searched cells; add special-room recognition by level class/room type where exposed (or by terrain/features: altar, crypt, well, laboratory, garden, maze, hoard) and target/explore them.
2. Trap handling:
   - Add `trapDisarmStep`: when a known active trap blocks a needed path/item, and hero holds a disposable item (non-unique, preferably gold/stone/ration/dart?), throw at trap from safe distance if action mapper supports throwing at target tile; if trap is teleport/explosive avoid. Gate to traps with `Trap` type known safe to disarm.
   - Add trap-room solver: detect room with trapped floor pattern/known `TrapsRoom` (or a floor with guaranteed Levitation per room type metadata), find/use `PotionOfLevitation` or two `StoneOfTeleportation`; use Mapping/Prismatic Light before walking unknown-trap rooms.
   - Search/examine suspicious unknown cells before stepping when no timer pressure and safe cell available; use `Action.SEARCH` at `spot()` only currently; extend to cells adjacent to unknown tiles where hazards suspected (trap trap).
   - Add `escape`/`CombatItems` usages: Levitation for ground traps/chasms, Teleportation for trap rooms/chasms when no other way; keep for emergencies.
3. Piranha vault: if a level has a piranha pool and a guaranteed Invisibility potion on the floor, once found drink invisibility, open door, walk one cell at a time to chest and back (no auto-step; use path step-by-step checks), or use ranged/fishing spear from land; fallback avoid. Add state tracking to not waste potion elsewhere.
   - Add trap room/piranha vault scenario tests using existing room forcing helpers (`scenario.RoomForcing.special` mentioned in CHANGELOG).
4. Altar/Crypt/Well special rooms: `Travel` can already collect chest items; add safe handling (Well of Health before unidentified gear; Crypt/Altar cursed item requires Remove Curse or skip unless curse plan exists; Scroll of Rage for altar kiting if enemies nearby). At minimum don't blind-equip altar/crypt output without curse plan (ties G4).
5. Stealth: use tall grass for surprise attacks when it costs no exposure; hold `Invisibility`/Cloak for approach/retreat in dangerous rooms; use `ScrollOfLullaby`/`Dream`/`Terror` better (CombatItems defensive has Lullaby when `threats>=2 && adjacent==0`, Terror at `threats>=2 && adjacent>0`).

### Risk / regression tradeoffs
- Search sweeps cost turns/food; cap by floor and skip when starving/low HP; hidden rooms are valuable only if worth the time (general_tips says not to skip early chapter hidden rooms; late floors skip).
- Trap disarm consumes items (thrown item may be destroyed/teleported); restrict to junk items/known safe types; disarming requires an action mapping target tile (may already support `TARGETING` seat); validate with scenario.
- Piranha vault looting is risky; only attempt with guaranteed invisibility and step-by-step verification, never adjacent melee; old behavior intentionally avoided piranhas after 88 deaths, so gate strictly.
- Levitation/Teleport consumption for trap rooms can spend needed boss consumables; keep thresholds and late-game reserve.

### Test / gate idea
- `travelcheck`/`tacticscheck`:
  - Trap room with known traps and Levitation in pack: hero uses Levitation before crossing and reaches chest without triggering trap (`red` baseline: avoids room entirely).
  - Piranha vault with Invisibility on floor: hero grabs chest with no piranha adjacent while invisible (`red` baseline: ignores chest).
  - Hidden door room (force a secret room) -> `SEARCH` finds secret door after bounded search (`red` baseline if only hunt frontier misses this configuration).
  - Known trap blocking corridor with throwable item: disarms/avoids safely (`red` baseline).
- Existing `travelcheck` / `scenarios` gates; `viewcheck` if recordings/format change.

---

## Additional cross-cutting gaps and quick wins

### G11. Stealth/surprise attack engine is reactive, not proactive
- Research (`general_tips.md` Q3, `video_tips.md`): surprise attack when enemy unaware/sleeping/invisible/through door/grass; ranged/thrown on sleeping enemy; sleeping enemies cannot dodge; break LoS after kill because corpse holds door open; re-close door.
- Current: `Tactics.act` only checks `mob.surprisedBy(hero)` after already adjacent (`Tactics.java:421-432`); `shootable()` and `adjacentWandTarget()` skip `SLEEPING`/`WANDERING` mobs (`DescentBot.java:1989`, `2044`) — the AI never uses ranged weapons on sleeping enemies from range, a free guaranteed hit; `Tactics.dance` only one door and only one hunter; no high-grass movement or post-kill door closing; `desired`: let `shootable` include sleeping/wandering mobs (with careful wake rules), walk to door/grass ambush cells when safe, and close doors if action exists (door close not in `Action`? verify; maybe movement onto door opens only; engine may auto-close when moving? test).
- Test: `teachercheck` sleeping rat at distance 3 with Spirit Bow/wand: teacher shoots or approaches for surprise from stealth/door, not simply skips to another target (red baseline because `shootable` skips SLEEPING); door surprise case after kill closes/uses second door.

### G12. DM-300 residual gaps (mostly handled; polish)
- Already strong: `Tactics.strike` skips supercharged DM300 (`168`), `bossTarget` picks pylon (`1641-1642`), `Tactics.approach` prioritizes pylon, `world` uses Blink/Levitation (`414-429`), `rockEscapeStep`/`avoidRockMove` handle rockfall (`1562-1585`), `earthrootStep` (`757-788`), `CombatItems` gas combo (`dm300GasReady` `295-314`, defensive purity/paralytic), `dm300Start`/`dm300Approach` (`1587-1627`); `CHANGELOG`/`gates-dm*`/`retry-pylonfix*` evidence.
- Residual gaps vs `boss_strategies.md` §3:
  - No explicit shock-arm/energized-tile avoidance (pylon rotates shocks; hero may step onto active shock arms/energized water). Engine may mark `level.avoid`? Not guaranteed; code has no pylon shock pattern check.
  - No outlet/Barrier avoidance: DM300 stepping on inactive floor outlet grants 30+missingHP/10 Barrier; AI doesn't keep boss off outlets or avoid energized water.
  - Pylon soft cap (15+ hits reduced to ~15-20): AI doesn't prefer multiple medium hits or avoid wasting a huge single hit; `Tactics.strike`/ranged picks any weapon.
  - Rockfall: handles marked danger cells, but does not account for being adjacent to DM300 slam knockback 1-2 tiles when choosing destination; also `avoidRockMove` only changes move to WAIT if destination dangerous, may leave hero in place on a marked current cell? `rockEscapeStep` runs first (`DescentBot.java:344-345`) so it leaves current danger, but planned move into danger becomes WAIT (stays on safe cell, good) — still check `DelayedRockFall` timing.
- Test: scenario `caves.dm300-pylon-shock` assert hero not on active shock arm/energized tile each turn; `caves.dm300-outlet` prefer not standing on inactive outlet; pylon damage test with two attacks vs one big wand.

### G13. Hunger/model differences and ending
- `video_tips.md`/`general_tips.md`: Hungry is warning only (natural regeneration 1 HP/10 turns continues while Hungry; stops only at Starving 450; Starving also damages MaxHP/1000/turn). Current `DescentBot` eats at `HUNGRY` below depth 20 (`506-511`) and `needsHeal`/rest logic uses `hero.isStarving()` only at depth>=25; `calm` requires `!hero.isStarving()` (`544`). So it wastes satiety (see G5) and misses the optimization "Hungry is safe to keep exploring", while at depth>=20 it waits for STARVING (good), but depth>=20 `calm`/rest rules still stop resting when starving; needs review whether eating earlier in boss floors is better (`bossLevel`).
- Test: `teachercheck` hunger 300/450 no carry budget -> continues exploring/hunting rather than eating (with exception at safe checkpoint before boss); eating only at >=STARVING; satiety waste metric test for ration.

### G14. Logging/evidence instrumentation useful before ranking changes
- Nearly all existing evidence is teacher aggregate depth + death causes in `CHANGELOG.md` and `out/` logs; new changes should add per-mechanic counters readable by `diag`/scenario gates where possible (e.g., Tengu hazard turns, Spawners killed before stairs, curse-binding events, potion wasted satiety, healing trigger HP%, Warden seed buffs, Ankh held on death) so EVAL-0..N can attribute win-rate shifts. Existing `RunState`/`Replay` damage-source logging (`CHANGELOG.md` `replay damage-source logging and query`) is a natural place to extend.

---

## Recommended implementation sequence (impact x risk)

1. **Free / low-risk selection and item decisions** (no new geometry):
   - Fix subclass/ability defaults in `DescentBot.preferredSubclass`/`preferredAbility` (G7).
   - Expand `Shopping.rank`/shop guard/sell (G9) and `TalentChoice` priority table (G7).
   - Fix eating threshold to `STARVING`, stop raw Mystery Meat selection, add simple cooking/brewing (G5).
   - Add Tengu hazard helper (G1) and threshold/cleanse/Ankh logic (G3), with scenarios; these are localized and directly hit depth-10 gate.
2. **Mid-risk tactical loops** (need new state or step scoring):
   - Outnumbered/corridor retreat and ranged-LoS cover (G2).
   - Curse-safe gear identification/banking refined scores (G4).
   - Spawner-first on 21-24, halls prep, beam/fist counters (G6).
   - Trap disarm/trap-room/piranha vault stealth (G10, G11).
3. **Class modules and boss phase rules** (larger surface, multiple classes):
   - Cleric/Mage/Rogue/Warrior/Huntress/Duelist kit loops (G7) and Dwarf King target/space/phase rules (G8), DM-300 polish (G12).
   - These should be separate commits per class/boss with individual gates to isolate regressions.

## Gate/test conventions to follow in this repo
- Per `superintelligence/AGENTS.md` and `CHANGELOG.md`:
  - New logic needs a scenario/gate case that fails when the logic is removed; use existing scenario families/gate names where possible: `tacticscheck`, `travelcheck`, `teachercheck`, `scenarios` (`scenario/*`), `coveragecheck`, `verifycheck`, `verifyall`, `viewcheck` only when viewer/replay format touched.
  - `verifyall` runs ~40s; `viewcheck` ~40s and is not in `verifyall`; do not run `./gradlew test` (no unit-test source sets, fails without Android SDK).
  - Fast experiment loop via `superintelligence/tools/fast-retrydiag "<PretryArgs>"`; bounded `RetryDiag` 500 attempts / `timeout 120` first, then 5000 only if improved; record UTC start/end, wall seconds, exact command, exit code, timing summary, top checkpoint, and use `SPD_RETRY_TRACE_COMPACT=1`; respect `perturbed=1` and picker miss warnings.
  - Every observation read used by policy must not mutate game state (see `Observation encoding no longer ends a brawler's stance` in `CHANGELOG.md`); new engine getters may be committed, logic changes uncommitted unless approved.
  - Replay/format changes need replay-rule stamping (see `Travel.RULES` pattern) and corpus parity (`paritycheck`, `corpusplayback`) when affecting old recordings.
  - Save new evidence under `superintelligence/out/evidence/` in the same session, not temp.

## Sources checked for this analysis
- `/home/soul/Documents/GitHub/shattered-pixel-dungeon/research_notes/Shattered Pixel Dungeon AI strategy gaps/general_tips.md` (139 lines; Q1-Q4, Gaps)
- `.../boss_strategies.md` (256 lines; Goo, Tengu, DM-300, Dwarf King, Yog, cross-boss table)
- `.../classes_late_game.md` (493 lines; all six classes, Demon Halls/Yog, AI policy pitfalls, source notes)
- `.../video_tips.md` (192 lines; video transcript findings, top comments, actionable rules)
- Policy: `superintelligence/src/main/java/com/shatteredpixel/shatteredpixeldungeon/superintelligence/policy/{DescentBot,Tactics,CombatItems,Shopping,ClassKit,GooFight,TenguArena,Positioning,TalentChoice}.java`
- Environment/helpers: `.../env/{Travel,Action,ActionMapper}.java`, `core/.../actors/buffs/Hunger.java`, `core/.../actors/hero/{HeroClass,HeroSubClass}.java`, `core/.../actors/hero/abilities/*` (indices via `HeroClass.abilities`), `core/.../actors/mobs/{Tengu,DM300,DwarfKing,YogDzewa,YogFist}.java` names referenced by notes
- `superintelligence/STATUS.md`, `TODO.md`, `CHANGELOG.md` entries; `out/evidence/descend-30.csv` and `descend-30-full.log`; directory listings of `out/` logs and `trainer-replays/`/`test-replays/`.

No production code was modified. Only this notes file was written.
