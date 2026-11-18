# Teacher and travel fixes from the 2026-11-18 failure analysis

> Executed inline (superpowers:executing-plans). Ledger: `superintelligence/out/evidence/fixes-1118/ledger.md`.

**Goal:** Put the causes measured in `plans/2026-11-18-failure-analysis.md` into the tree, each behind a gate case that
fails without it, then re-measure and retrain.

**Spec:** `issues.md` 20, entry of 2026-11-18, and `out/evidence/failure-1118/ledger.md`. Prototype numbers on EVAL-0..1499:
teacher 3.037 -> 4.118 with everything, policy 2.765 -> 3.508 with travel, staff and exile alone and no retraining.

**Architecture:** Travel's hazard knowledge lives in a new `env/TravelHazards.java`; `Travel` asks it in `item()`,
`frontier()`, `walkable()` and `passThrough()`. Teacher conduct stays in `DescentBot` and `Tactics`. New gate cases sit in
`diag/TravelHazardCases.java` (run by `travelcheck`) and `diag/TeacherConductCases.java` (run by `teachercheck`).

## Global constraints

- No engine edit (`core`, `SPD-classes`, `desktop`). No comments in source. 500 lines a file.
- A hazard is used only once the hero has seen it: a room once a cell inside it is known, a pool once a piranha is in view.
  Travel must not hand over what the hero has not seen (`travelcheck` already holds this for items).
- A recording in `test-replays/` that no longer replays is re-recorded with `rerecord`, named in the commit, and
  `viewcheck` is run once after the last such commit. Recordings that still replay are not touched.
- One commit per task, Conventional Commits, no attribution; the hook runs `verifyall`.
- Measure with `out/analysis/fa1118/run.ps1` on the rebuilt tree (no `-Variant`), 4 shards, below-normal priority.

## Review focus

1. A hazard rule that strands the hero: inside a hazard it must still be able to travel out.
2. A hazard rule that cuts a level in two: only dead-end special rooms and water are excluded.
3. Checked-in recordings that silently change meaning after a re-record (`goo-kill`, `pickup-travel`).
4. A teacher change the policy has not learned: without retraining it costs depth (3.268 against 3.508 in the prototype).
5. Cursed gear: equipping an unknown weapon can stick.

## Tasks

### 1. A staff with no charge is not a ranged weapon

`DescentBot.rangedSlot`: a `MagesStaff` counts only when `wand().curCharges > 0`.
Case `TeacherConductCases.checkAChargelessStaffStaysInHand`: a Mage, staff drained, a hunting rat three cells off in
view; six teacher steps; the staff must still be the equipped weapon. Expected without the fix: unequipped on the second step.

### 2. Travel keeps out of hazards it has seen

`TravelHazards.cells( Level )`: every cell of a `PoolRoom`, `SentryRoom` or `ToxicGasRoom` rectangle once a cell inside
it is known, and every water cell joined to one where a `Piranha` has been in view. `Travel`: `item()` skips heaps
there, `frontier()` skips cells there, `walkable()` blocks them unless the hero stands in one.
Cases in `TravelHazardCases`: no item target inside each of the three rooms once seen; no frontier inside one; an
unseen room is still explored; a hero inside can travel out; piranha water is not walkable after the piranha is seen
and is before. Then `verifyall`; re-record what diverges.

### 3. The teacher leaves a passive Gnoll Exile alone

`DescentBot.attack`, `shootable`, `Tactics.act`'s sneak attack skip a `GnollExile` in its `PASSIVE` state;
`Travel.passThrough` blocks its cell; the targeting step aims at the mob `shootable()` chose, not the default target.
Cases: with a passive exile adjacent, in line, and on the path, the teacher never makes it hunt in 40 steps.

### 4. Gear and potions

`improveSlot`: a melee weapon of a higher tier the hero has the strength for and is not known cursed; an unknown
potion when calm, at full health, standing in water. Cases: the weapon is equipped; the potion is drunk in water and
not on dry ground.

### 5. Escape as a macro

Prototype first (`variants`): `tacticStep` carries the `escape()` step so the policy's `TACTIC` covers it. Keep only if
the policy gains on 500 seeds without retraining.

### 6. Measure, retrain, record

Teacher and policy on EVAL-0..1499 from the tree. Then a 30-minute run and `evaluate`. `CHANGELOG.md`, `issues.md`,
`TODO.md`, `README.md` where it describes the teacher or travel.
