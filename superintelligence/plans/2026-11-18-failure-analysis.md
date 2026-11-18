# Failure analysis: where the policy and the teacher fail

> Executed inline (superpowers:executing-plans). Ledger: `superintelligence/out/evidence/failure-1118/ledger.md`.

**Goal:** Name the direct causes of death and lost depth for the trained policy (`train-1118c`, 2.806) and for the
teacher (`DescentBot`, 3.106) on EVAL-0..499, with each cause tied to a measurement, and say where each controller is
better than the other.

**Spec (user, 2026-11-18):** "don't count on the teacher being always right, either. Use tools to determine trends of
the recordings and finding direct causes where teacher fails, where ai fails, etc. Be very thorough and make a plan
first."

**Architecture:** Out-of-tree instruments in `superintelligence/out/analysis/fa1118/` (gitignored, like `fp/FloorProbe`),
compiled against `build/classes` with `out/analysis/cp.txt`. One driver plays episodes and records them, one probe
replays recordings and emits TSV rows, one driver branches a recording and lets another controller continue, and Python
aggregates. Evidence in `superintelligence/out/evidence/failure-1118/`. No trainer, env or engine change in this plan.

**Tech stack:** JDK 24 (`C:\Program Files\Java\jdk-24\bin`), Python 3.13, the `evaluate` configuration
(`superintelligence.properties`).

## Global constraints

- The teacher is a subject, not a reference. No finding may rest on "the policy disagreed with the teacher" alone; it
  needs an outcome (depth, survival, HP lost) or a teacher-independent fact about game state.
- Unbiased samples only for rates: EVAL-0..499, hero `e % 6`, exactly as `EvalCommand`. Training recordings
  (`train-1118*/replays`, best per seed plus the worst) are biased and are used only for trends, labelled as such.
- Every instrument has a known answer it must reproduce before its output is used, and a run that shows it can differ.
- Every number in the findings names its file under `out/evidence/failure-1118/`.
- One job at a time, below-normal priority, at most 4 single-thread processes, each run capped. Estimate: about 40
  minutes of background compute in total. No apps closed.
- Noise: 500 paired seeds resolve about 0.12 depth (2 SE). Smaller differences are reported as no difference.

## Review focus

1. A mirrored evaluation loop that is not `evaluate`: caught by reproducing 2.806 / 132 / 16 / 0.890 exactly.
2. A probe that replays a different game than the one recorded: caught by zero divergences and END depth equal to the
   header's.
3. Attribution by adjacency (the adjacent mob is blamed for damage a ranged mob or a debuff dealt).
4. Seed difficulty mistaken for controller skill: paired comparison and the resample noise floor.
5. Luck mistaken for a mistake: a death that the same controller avoids on resample is not a decision fault.

## Tasks

### 1. `Play`: play, record, mix

`Play.java`. Args: data dir, out dir, `teacher` or a weights file, episodes, shard `k/K`, `--temp t`, `--pseed n`
(added to the policy seed), `--mix name`, `--save`. Mirrors `EpisodeCollector.run` (label, offer macros, forward, three
samples, item follow, macro to primitive, executed, step) through public API, records with `ReplayRecorder`, writes one
`EP` line per episode (seed, hero, depth, turns, steps, end reason, labelled, agreed) and prints the `evaluate` line.

Mixes decide whose choice is executed per step: `P`, `T`, `combatT` (teacher when a foe is visible), `calmT` (teacher
when none is), `restT` (teacher whenever either says REST), `meleeT` (teacher when it labels an attack on an adjacent
foe), `subT` (teacher on the slot and target heads).

- [ ] Known answers: `P` on `train-1118c` = depth 2.806, floor 4+ 132, floor 6+ 16, agreement 0.890; on `train-1118b`
  = 2.812, 126, 21, 0.833; `teacher` = 3.106, 161, 40.
- [ ] It can differ: `--pseed 1000` changes the policy numbers.
- [ ] Shards agree: 4 shards sum to the unsharded numbers.

### 2. `Probe`: what happened in a recording

`Probe.java`, a port of `fp/FloorProbe.java` to the current API. Replays each `.dat`, optionally shadowing it with the
network and the teacher (probabilities, value, teacher label at every step). Rows:

- `END` per episode: depth, end reason, death context (killer by damage dealt in the last steps, adjacent foes, hero
  level, STR, HT, gear, hunger, buffs), pack at death.
- `FLOOR` per floor: turns, steps, HP and level in and out, explored share, items left, rests, kills.
- `FIGHT` per fight: foes, start and minimum HP, damage taken, kills, turns, retreats, item use, outcome.
- `DMG` damage by source, `USE` item use, `MARK` teacher-independent markers (died holding a known healing potion or
  food while starving, unspent upgrades or talent points, descended below half HP with no foe, fought two or more
  adjacent foes with a door within 5).
- `DEC` decision contexts: (foe visible, HP band, teacher label class, chosen class) counts, and the same restricted to
  the last 30 steps before a death.
- `--trace file`: one line per step for hand reading.

- [ ] Known answers: zero divergences over every recording; mean END depth equals `Play`'s; kills equal `Statistics`.
- [ ] Hand check: three traces read against their END rows.

### 3. Baselines

- [ ] Record `teacher`, `P` on `train-1118c`, `train-1118b` and `train-1118` (generations 2465, 542, 100).
- [ ] Temperature: `P` on `train-1118c` at 0.5, 0.25 and 0.05. If depth rises as temperature falls, sampling noise is a
  cause on its own.
- [ ] Noise floor: `P` at `--pseed 1000` and `2000`. Within-seed depth SD against between-seed SD.

### 4. Anatomy of each controller's failures

`agg_end.py`, `agg_fight.py`. For teacher and policy: depth and end reason by hero; death depth, killer, hero level and
gear at death; markers; per mob class the HP lost per kill and the share of fights lost; per floor the turns, explored
share, HP and level at entry.

### 5. Paired by seed

`agg_pair.py`. Joint depth table, mean difference with SE, by hero. For each pair that ends at different depths: the
first floor only one of them survived, and both heroes' state on entering it (level, HP, gear, hunger, turn). Equal at
entry means the floor was lost tactically; unequal means it was lost earlier.

### 6. Decisions

`agg_dec.py` over `DEC`: where the policy departs from the teacher by context, how often in the last 30 steps before a
death against elsewhere, and on teacher recordings the probability the policy gives the teacher's action before teacher
deaths. Descriptive only; task 7 and 8 carry the causal weight.

### 7. Hybrids

- [ ] Known answers: `--mix P` = 2.806 and `--mix T` = 3.106 (any gap in `T` is itself a finding about labels).
- [ ] `combatT`, `calmT`, `restT`, `meleeT`, `subT`, each against both pure controllers on the same seeds. A hybrid
  above the teacher marks a place the policy is better than the teacher.

### 8. Takeovers

`Takeover.java`. For a sample of 250 deaths per controller: replay to the death floor's entry and to 60, 20 and 6 steps
before death, then continue with the teacher, and with the policy twice. Outcome: left the floor alive, final depth.

- [ ] Known answer: continuing with the recorded actions reproduces the recorded death.
- Classes: doomed at entry (no controller survives from entry), late (survivable at 20, not at 6), unlucky (the same
  controller survives on resample), and teacher-only or policy-only survivable.

### 9. Trends in training

`agg_train.py`: `metrics.csv` of the three runs in tenths (depth, endings, entropy, KL, value loss, turns), and END rows
of the training recordings by generation, marked biased.

### 10. Read the worst

For each of the top five causes from tasks 4 to 8, trace and read three recordings in full (lowest depth first) and
write what happened in the ledger. A cause that the traces do not show is dropped.

### 11. Findings

- [x] Ranked causes for the policy and for the teacher, each with its number, its file and the instrument that would
  show it fixed.
- [x] A fresh reviewer tries to refute the top findings from the TSVs alone.
- [x] `issues.md` 20 and `TODO.md` updated; memory updated; plan and docs committed.

## Outcome (2026-11-18)

Findings are in `issues.md` 20; every number and ruling is in the ledger.

Done as planned: tasks 1, 2, 3, 4, 7, 10, 11. Known answers held: `Play` equals `evaluate` for the teacher and two
checkpoints, the all-teacher hybrid equals the teacher, and the probe replayed 4000 recordings with 0 divergences.

Changed while executing:

- Added: prototype interventions (`variants/patch.py`, patched copies of `DescentBot`, `Tactics` and `Travel` outside the
  tree, switched by `-Dfa.*`, identical to the tree with every switch off) and a held-out confirmation on EVAL-500..1499.
- Added: a memorisation test on the trainer's own seed pool.
- Task 8 (takeovers) not built: the interventions answer the causal question directly.
- Task 5 stopped at the joint table, the per-hero split and the noise floor; the per-floor entry-state comparison of
  diverging pairs was not done, because 45% of depth variance is within a seed.
- Task 6 covers the policy's recordings only; the policy's opinion along teacher recordings was not aggregated.
- Task 9 covers `metrics.csv` and the seed schedule; the training recordings were not probed by generation.

Refuted along the way: sampling temperature, the unknown-potion gamble as a net loss, melee against piranhas.
Corrected by the reviewer: five claims, listed in the ledger under "Final review".
