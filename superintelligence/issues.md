# Open issues

Closed: `CHANGELOG.md`. Declined or deferred: `REJECTED.md`.

## 20. Agent dies on floors 2-4 - OPEN

Floor 1 is solved: `teach-demo-31` reaches depth>=2 in ~90% of episodes, mean depth 2.5-2.9, best 4;
`seeds100-60` reaches floor 4 on 4 unseen dungeons. Deaths 90-100%.

- Every death is melee to 0 HP, still attacking at 1-2 HP; never retreats, never drinks. Hero level 1-2
  on depth 3-4 (`out/analysis/DeathProbe.java`).
- The `DescentBot` teacher is no better; the policy already beats it. `out/analysis/BotStats.java`, 200
  episodes over five classes: 2.18 mean depth, 178 die, hero level 1.66, 41 of 92 final fights begun above
  75% HP against ordinary depth 2-3 mobs, 24-27% starving with no food. Teacher now 2.38, 167 die
  (`CHANGELOG.md` Unreleased). Drinking unknown potions when safe: no change.
- 2026-11-05, 514 recordings: 19% of seen food and 23% of seen Upgrade scrolls were picked up, nothing aimed ever
  fired, 89% of deaths were hungry or starving, and Goo was never killed in 106 fights. Fixed in `CHANGELOG.md`
  Unreleased; the teacher went from 2.56 to 3.28 mean depth and floor 6+ from 0 to 22 of 200. The policy has not caught
  up: at generations 150-220 it reads 2.17 against `flip-long`'s 2.60, with entropy 0.80 against 0.39. Dropping
  `reward.sneak_attack_reward` from 300 to 160 changed nothing (2.19 against 2.17), so that is not the cause, and no
  run has yet passed generation 302. `out/evidence/tactics-menu`, `tactics-long2`, `tactics-sneak160`.
- 2026-11-06: the policy's 2.29 was a gap in what it could learn, not in rewards. The teacher's plans were invisible to it, and macro actions took
  evaluated depth from 2.07-2.11 to 2.81 in 30 minutes, floor 6+ from 0 to 24 of 500. Next: the policy still sits below its teacher's 3.28, measured on
  other seeds, and training depth reads 3.1 against 2.81 evaluated. `macro3` predates the sell-window fix, so its deepest runs were cut short.
- 2026-11-15, one seed set (`evaluate`, EVAL-0..499, all six heroes): the policy after 785 generations (30 minutes, `post-review2`)
  reads 2.780, floor 4+ 122, floor 6+ 21; the teacher on the same seeds (`evaluate teacher`) reads 3.106, floor 4+ 161, floor 6+ 40.
  The gap is 0.33, not 0.47. Agreement with the teacher is 0.847. `out/evidence/post-review2.eval`, `teacher.eval`.
- 2026-11-18, same seeds: the action head grew from 26 to 28 (item verb menu, far-target seat), so `post-review2` no longer loads
  and training restarted fresh. After 542 generations (30 minutes, 100 then 442 resumed, apps open) the policy reads 2.812,
  floor 4+ 126, floor 6+ 21, teacher agreement 0.833: level with `post-review2` within noise, so the new actions cost
  nothing, and still 0.29 below the teacher. Training score rose +1629 +/- 190 first half to second; 95% of episodes end
  in death. `out/evidence/train-1118b.eval`, `train-1118`, `train-1118b`.
- 2026-11-18, same seeds, 2 more hours (generations 542-2465, `train-1118c`): evaluated depth 2.806, floor 4+ 132, floor 6+ 16,
  teacher agreement 0.890. Training depth rose 2.97 -> 3.07 and agreement 0.833 -> 0.890, but evaluated depth did not move:
  a plateau, so more generations of the same recipe will not close the 0.30 gap. `out/evidence/train-1118c.eval`.
- 2026-11-18, failure analysis (plan `plans/2026-11-18-failure-analysis.md`; ledger, tables and 4000 probed recordings in
  `out/evidence/failure-1118/`, tools in `out/analysis/fa1118/`). Teacher and policy on the same seeds, every recording replayed
  with 0 divergences, causes confirmed by removing them in prototype copies of `DescentBot`, `Tactics` and `Travel` (not in
  the tree) and re-measuring; EVAL-500..1499 were held out. Paired, 1500 seeds: teacher 3.037, policy 2.765 (+0.272 +/- 0.038).
  - The teacher is the larger problem. With the fixes below it reads 4.118 (+1.081 +/- 0.050), floor 6+ 321 against 102.
  - `Travel.item()` and the frontier walk into special rooms: piranha pool, sentry, toxic gas, magical fire, traps. Piranha alone
    is 88 of 500 teacher deaths. Travel avoiding those five rooms: teacher +0.56 +/- 0.061, and the turn-limit endings go
    from 21 to 2. Avoiding only water a piranha was seen in, with no room list: +0.17.
  - `rangedSlot` returns a Mage's staff with no charge, `SlotAction.resolveAction` then unequips it: 83 of 84 teacher mages,
    53 end bare-handed. Charge check: +0.09 over all heroes.
  - `GnollExile` is passive until provoked and the teacher provokes it in 75 of 79 sightings (ranged 46, sneak-attack tactic 28;
    with those blocked, a travel step into its cell and the auto-target). 35 deaths. Not yet isolated; ceiling +0.15.
  - Never equips a better melee weapon (+0.09), drinks unknown potions only when dying, so strength arrives late and Liquid
    Flame is drunk in 40 of 50 Burning deaths (identify when calm, full HP, in water: +0.05). Not drinking them at all is
    worse (2.908): the gamble finds healing. Talent points unspent at 88.5% of deaths, but spending them measured no gain.
  - The policy inherits all of it and with the travel, staff and exile fixes alone reads 3.508 with no retraining
    (+0.743 +/- 0.038), 0.47 above today's teacher. Teacher behaviour changes do not transfer without retraining (3.268).
  - The policy's own gap is outside combat: the teacher deciding when a foe is in view changes nothing (+0.022), when none is
    +0.225 +/- 0.035, on REST decisions alone +0.129 +/- 0.032. `GridChannel` has no gas or fire plane; on the teacher's
    escape steps the policy does not move 49.5% of the time (REST 40.9%), and it dies on floor 1 to sentries 21 times against 2.
    It also enters floors 4 and 5 at 0.77 HP against 0.89.
  - Not causes: sampling temperature (0.5, 0.25, 0.05 all read 2.76-2.82), melee against piranhas, the slot and target heads.
  - Training: `Trainer.advanceSchedule` holds 10 active seeds until a run passes floor 10, so 2260 of 2465 generations played
    the same 10 dungeons. There the policy reads 3.115 against the teacher's 2.850, on 90 unseen pool dungeons 2.789 against
    2.919. Suggestive of memorisation, not established: 10 seeds, and the first one carries most of it.
  - After the fixes the teacher's deaths are Goo 114 of 500 and Burning 80, then Gnoll, Exile, Crab, Swarm.
- 2026-11-19, the fixes are in the tree (plan `plans/2026-11-18-teacher-travel-fixes.md`, commits deb9ce027..a30137a07, ledger
  `out/evidence/fixes-1118/ledger.md`), each behind a gate case seen red: the staff charge check, `env.TravelHazards` (a seen
  `PoolRoom`, `SentryRoom` or `ToxicGasRoom` and water a piranha was seen in are closed to travel), the passive Gnoll Exile left
  alone, a better melee weapon equipped, unknown potions drunk when calm, at full health and in water, and the escape step
  offered as `TACTIC`. On EVAL-0..1499 the teacher reads 4.108, floor 4+ 840, floor 6+ 307 (was 3.037 / 102 at floor 6+), and
  the policy of `train-1118c` with no retraining 3.768, floor 4+ 716, floor 6+ 216 (was 2.765). By step on EVAL-0..499, teacher:
  3.106 -> 3.790 (staff, rooms, piranha water) -> 3.830 (exile) -> 4.138 (weapon, potions); policy 2.806 -> 3.468 -> 3.540 ->
  3.734 (escape as `TACTIC`). Magical fire and trap rooms are not in the rule (prototype +0.01 and +0.02).
  - Recordings carry `travel_rules`; an absent key is 0, the rules before this change, so the corpus replays unchanged. Replaying
    the six recordings the hazard rule diverged under the new rules instead left `goo-kill` stalled on depth 1.
  - Paired on the 1500 seeds: teacher +1.071 +/- 0.050 (EVAL-500..1499, never used to choose a fix: +1.091 +/- 0.063), policy
    with no retraining +1.003 +/- 0.047. Every hero gained; the Mage stays lowest (teacher 3.44, policy 3.29).
  - 30 more minutes of training under the new teacher (`train-1119`, generations 2465-3041, resumed from `train-1118c`): 3.913,
    floor 4+ 761, floor 6+ 273, agreement 0.883. That is +0.145 +/- 0.048 over the same weights before the run and 0.195 +/- 0.048
    below the teacher. Since 2026-11-18 the policy went 2.765 -> 3.913 (+1.149 +/- 0.052). Training depth stayed 3.93-3.96 on the
    10 active dungeons for the whole run.
  - Floor 5 is now where runs end. Final depth, teacher: 1:88 2:217 3:355 4:182 5:351 6:137 7:100 8:61 9:8 10:1. It reaches Goo
    658 times in 1500 and passes 307 (47%); the trained policy reaches it 586 times and passes 273 (47%). 660 teacher runs
    still end on floors 1-3.
- 2026-11-19, Goo (`out/evidence/probe-1119/`, 500 teacher recordings probed). The death causes read through `Rankings` were
  stale for 101 of 486 deaths until a reset cleared `WndResurrect.instance` (commit 530bab7bd); read clean, the teacher's
  deaths are Goo 124, Gnoll 41, Swarm 38, Crab 37, Burning 36, Piranha 32, DM100 26, Wraith 24, Skeleton 23, Snake 20.
  - 219 Goo fights, 96 won. Goo's charged hit landed 333 times, 234 of them after three attacks in a row: with a wall behind
    it the teacher found no cell farther away (45% of the decisions made during a charge) and kept hitting.
  - A tier-2 weapon wins 51 of 71 fights, a tier-1 weapon 38 of 141; tier-2 armour 34 of 57 against 58 of 158. Of 122 heroes
    dead at Goo 80 have 11 strength and 9 have 10: one short of tier 2, with 2.4 upgrades sunk into cloth armour.
  - In the tree (commits cbe8d1063 and the one after): a dodge that looks for a cell out of the charge's reach within the
    moves left and uses cover, a step to open ground when cornered, no door-dance against Goo, an upgrade spent to unlock
    the next tier of armour then weapon, healing at half health against a boss. EVAL-0..1499: teacher 4.108 -> 4.255, floor
    6+ 307 -> 423 (Goo passed 64% of the time); policy `train-1119` with no retraining 3.913 -> 4.072, floor 6+ 273 -> 397.
  - Measured and left out: healing at half health everywhere (3.994 against 4.138), unknown potions on dry ground (4.124),
    an upgrade for any spare armour of a higher tier (4.148; the one-upgrade-short rule is 4.172).
- 2026-11-19, piranhas again. After the Goo rules the teacher's deaths on EVAL-0..499 read Goo 69, Skeleton 47, Piranha 41,
  Burning 41, Gnoll 40, Swarm 39, Crab 35, DM100 27, Wraith 22, Snake 20 (`out/evidence/probe-1119/risk-teacher-abb66bb2b.txt`).
  The piranha deaths were loot fetched from the shore, a hero inside a hazard pathing across it, and melee against the fish.
  Travel rules 2 close the shore and send a hero inside a hazard out by the shortest way; the teacher no longer strikes a
  piranha. EVAL-0..1499: teacher 4.255 -> 4.455, floor 4+ 899, floor 6+ 496.
- 2026-11-19, food, potions and the shop. Resting is 24-36% of the teacher's decisions on floors 1-4, a ration buys 300 turns
  and a floor takes about 400: starving at death 42% on floor 6, 37% on 7, 61% on 8. Lowering or raising the rest thresholds
  loses depth either way (4.348-4.448 against 4.552 on EVAL-0..499), so the thresholds stand and the teacher now buys rations
  and healing on floor 6, reads known scrolls of identify on unknown potions, and gambles on an unknown potion only with a
  foe beside it. EVAL-0..1499: teacher 4.455 -> 4.621, floor 6+ 546.
  - Policy: `train-1119b` (30 more minutes at 91846e739) reads 4.217 against 4.192 for the same weights before the run; the
    teacher then read 4.455. Training adds little now; the policy follows the teacher through `TACTIC`, `HUNT`, `ITEM` and travel.
  - Burning: 38 of 40 burning deaths died with the fire on; the teacher now walks to water within 8 cells (`TACTIC`).
    EVAL-0..1499: teacher 4.621 -> 4.802, floor 6+ 594; policy `train-1119b` with no retraining 4.426, floor 6+ 500.
  - The policy: `HUNT` now carries the teacher's calm-time choice and `TACTIC` its blows, shop steps and door opening. After 30
    minutes on the new `HUNT` label (`train-1119c`) the policy agrees with the teacher on 99.8% of calm steps; with blows as
    `TACTIC` it reads 4.879 on EVAL-0..1499 against the teacher's 4.974 (agreement 0.998). It was 2.765 against 3.037 on 2026-11-18.
  - Locked rooms: opened with the floor's key since 2026-11-19; strength at floor 6+ 11.8 -> 12.2. Tengu's cell opens too, and
    the first heroes to bring him to half health crashed the headless game (fixed, `prison.tengu-phase`).
  - Stalls: sealed boss exit, ghost on the stairs, charmed hero; travel rules 3 and a wait. Stalled endings 43 -> 10 in 1500.
  - Wraiths: 34 of 500 deaths came from skeleton remains opened by a travel step; travel rules 4 leave remains and tombs
    alone. EVAL-0..1499: teacher 5.123, floor 6+ 688; policy `train-1119c` 4.995, floor 6+ 643.
  - Teacher deaths at ab23d0817 (EVAL-0..499, 5.024): Goo 72, DM100 61, Skeleton 41, Swarm 36, Gnoll 34, Wraith 34, Crab 30,
    Guard 25, Hunger 24, NecroSkeleton 22, Snake 18, Mimic 12.
  - By class at ab23d0817 (500 runs): Mage 3.95 mean depth with 64% dead on floors 1-4, Cleric 4.66 (49%), Rogue 4.69,
    Duelist 4.95, Huntress 5.95, Warrior 5.94 (23%). No class used its talents; they are spent since 2026-11-19, defensive
    talent first: teacher 5.161 -> 5.325 on EVAL-0..1499, floor 6+ 750. Still unused: the Rogue's cloak, the Cleric's tome,
    the Duelist's weapon ability.
  - `train-1119d` (30 minutes at 51ce3d3cd, a soak of every new rule): no exception, 41K turns/s as before, 6 of 6 of its
    longest recordings (`travel_rules=4`) verify; the policy reads 5.041 on EVAL-0..1499, 5.065 with talents.
  - Where the policy still trails the teacher (EVAL-0..499, `train-1119d` at 92be7de38, teacher 5.368): sampled at temperature
    1.0 it reads 5.110, at 0.5 5.204, at 0.1 5.166; at 0.1 with the teacher choosing slots and targets 5.324. So the gap is
    sampling noise in the action head and the policy's own slot picks (which talent, which item), not a missing rule. Another
    30 minutes (`train-1119e`) did not close it: 4.966 against 5.065 on EVAL-0..1499. Offering the wait for an approaching foe
    as `TACTIC` changed nothing (5.108).
  - `viewcheck` at 92be7de38: 37 recordings clean in two full runs; its continue-on-divergence diagnostic stalled in both
    (the child applied no step for 120 s) and passes when run alone with `--only duelist-death-last`, on the same tree.
    Closed the same day: two more full runs and 13 isolated runs did not stall. The child froze mid-run (frames 480-600 of
    646), not at exit. The diagnostic now counts the step a stalled child reached (42 against 10 proves the flag), and any
    stalled child leaves a thread dump in `out/evidence/viewcheck-stalls/`; what froze it is open until one lands there.
  - Later on 2026-11-19 (2dc6a477e..9db91380b), EVAL-0..1499 teacher 5.325 -> 5.713, floor 6+ 750 -> 838: class kits (Cleric
    Guiding Light, Duelist lunge, Mage close zap, Rogue cloak before a foe arrives), rest to full on a boss floor, close on
    Tengu, walk out of Tengu's pause and around his dart traps. By class, dead on floors 1-4: Cleric 50% -> 28%, Mage 51% ->
    33%, Rogue 42% -> 40%, Duelist 35% -> 31%. Temperature: `train-1119d` reads 5.188 at 1.0, 5.193 at 0.7, 5.273 at 0.5, 5.250
    at 0.3; at 0.5 and not retrained it reads 5.627 under the final teacher. The Tengu fight is now measured on a bench
    (`out/analysis/fa1118/TenguBench.java`): 25 of 120 wins with a level-13 kit, where 51 of 120 runs used to stall in
    `FIGHT_PAUSE`. Goo is still the first killer (66 of 500); five attempts on it measured worse and are listed in `TODO.md`.
  - Seen and open: on floor 9 a hero hit a necromancer's skeleton for 400 steps while the necromancer healed it; 15-20 runs in
    1500 end STALLED on floor 5 alternating `TRAVEL_STAIRS` and `TRAVEL_EXPLORE`; runs that rest out a floor's 1500 turns end
    as TURN_LIMIT (8 -> 15 in 1500 once food is bought).
- Stats: Upgrade scrolls could not be used at all headless (item picker, `CHANGELOG.md` Unreleased). Fixed;
  the teacher now reads, upgrades and equips, and explores before descending: 2.56 mean depth, floor 4+ 27
  of 200, 3 stalls. Upgrades stay scarce before death (mean armour +0.16, no tier-2 armour worn: it needs
  11 strength). Remaining gap is combat: 197 of 200 still die to ordinary depth 2-3 mobs, swarms of flies
  the largest single group, hero level ~2.3.

## 41. GPU reads stall a long run - OPEN

Two of two full runs on the 30-plane network died about 20 minutes in: generation time climbs from about 2 s to 14-23 s
from minute 5 to 9, with workers parked in `clEnqueueReadBuffer`, the machine about 20% busy and 27 s of GC in 20
minutes, then the watchdog fires with no worker progress for 180 s and for 900 s. No driver reset is logged. A 7-minute
run did not reach it, and `flip-long`, on 23 planes, ran 30 minutes without it.

`out/analysis/gpu/GpuSoak.java` drives `BatchedInference` alone with Discord and video open: 48 threads hold 71,700
forwards/s for 90 s, worst 2.9 ms after warm-up; the weights from the stalled run hold 66,000-70,000; 5 threads hold 10,000
and adding a live PPO update holds 49,000, worst 28 ms. So GPU capacity, those weights and Discord are not the cause, and
the stall needs something only real collection does. On a stall the log does not say what the inference threads were
reading, so the watchdog should record that.

`clear-long`, 1250 generations in 32 minutes at 39K turns/s on the same network, ran with no stall, no forward over 500 ms and no
episode over 8 s after the PC was cleared. Two runs with apps open had died. This does not rule the apps out and contradicts the
Discord line above, which only covers inference alone. The cause is still unknown; `TrainerWorkers.reportSlowest` and the watchdog
diagnostics now log the next stall. A stall under normal use remains a trainer bug.

2026-11-15: 30 minutes with apps open (100 generations, then 685 resumed, 48 x 2 in-process) ran with no stall at 21-25K turns/s;
`out/evidence/post-review.log`, `post-review2.log`. One run past the 20-minute mark is not proof; an hours-long run is still owed.

2026-11-18: the hours-long run, with apps open: 2 hours, 1923 generations, 48 x 2 in-process, 23-26K turns/s throughout, no
watchdog, slowest generation 25 s (the first, warm-up), slowest episode 21 s. Three runs past 20 minutes without a stall since
the diagnostics landed; the cause of the two original stalls is still unknown. `out/evidence/train-1118c.log`.
