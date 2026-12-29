# Superintelligence TODO

Open work only. Done: `CHANGELOG.md`. Findings: `issues.md`. Declined or deferred: `REJECTED.md`.

## 2026-12-18 instructions (verbatim)

> Write down these instructions exactly how I say them. Fully read the superintelligence/AGENTS.md. Use the limit-pusher skill and don't stop until you have achieved the goal. Also be efficient. Use other skills as needed, but ensure they're useful. Output of this task: An AI which can beat the game on random seed with >= 90% success rate. I also want to be able to input a specific seed into a program, that makes the AI run through it and I can watch the replay afterwards. It should also first told me if the AI beat the game on that seed. Also accept multiple seeds and a random seed button, random success seed, random fail seed. I also want an export to video button with advanced quality and format settings. For that program use the design iteration pipeline for good UI-UX. The program is the second part of the goal so don't load the UI-UX pipeline right away, only load skills when you're about to use them.

## Progress snapshot (2026-12-20)

- Part 1 goal (>=90% random-seed full-game win rate): not achieved. Handcrafted teacher baseline 0/180 wins at ~5.5-6.5 average depth. `RetryDiag` beam reaches depth 24 with EVAL-0 at epsilon 0.03 (3000 attempts, ~62s) but 0 full-game wins.
- Latest commits: `42b9e5bd5` depth-24 diagnostics and Sungrass half-health use; `68b442617` Sungrass healing and Demon Halls stair rush; `9600061df` Dwarf King crown and class armor abilities; `5fcd6d898` replay damage-source logging and query; `83750eb13` Dwarf King barrier targeting.
- Current blockers: depth-24 low-HP exploration deaths (14-17 HP, empty waterskin, sleeping mobs, no adjacent trap); Dwarf King phase-2 shield/summon handling; food/healing exhaustion in Demon Halls; no attempt has reached depth 25 / Yog-Dzewa.
- Gates green at HEAD: `tacticscheck` 12/12, `teachercheck` 44/44, pre-commit `verifyall` passed.
- Part 2 seed-runner UI/video-export program: not started; queued after Part 1 stabilizes.

## Realistic throughput goal (2026-12-14)

Revised from 220K turns/s (100x the old CPU baseline) after measuring the actual floor.

- **Target: 100,000 turns/s steady end-to-end** on an idle machine with the current recipe and 48 x 2 in-process
  async workers. Current: 54.7K median (61.5K last round) on the batched collection bench after warm-up, 139K
  env-only at 130 us of core time a turn, 113K pure inference. Stretch: 150K. Measure on an idle machine and
  also record core time a turn and effective cores, because a busy machine lowers absolute turns/s. 1000x
  (43M turns/s) is not a goal: it needs ~23 ns per turn per logical core and at least 17.8 KB of packed
  observation per turn, which is impossible for faithful game simulation.
- **Why 220K is not the target.** The profile's engine floor is ~39 us of core time a turn; observation,
  masks, reward, collector and GC leave a realistic shipping floor of ~85-95 us/turn (160-200K env-only) and an
  absolute floor around 60-65 us/turn (~225-265K env-only on 17.5 cores) only if every non-engine cost is
  minimized. End-to-end at 100K also requires inference latency hidden, not just batch capacity.
- **What has to happen for 100K end-to-end:**
  1. **Inference latency** (P1): device-resident LSTM state per slot, fuse 11 launches to ~3-4, remove per-batch
     `state0`/`next`/`logitsHost` allocations and copy churn, and overlap/pipeline batches per engine. Target
     >=130K forwards/s and <150 us per batch at 128 rows; at 48 workers and 100K turns/s each worker's wall
     budget is ~480 us/step against ~380 us of CPU work, so inference wait must stay under ~100 us/step.
  2. **Env CPU structural changes** (P3): from 139 to ~85-95 us core time a turn. Defer collector snapshot and
     `packGrid` to retained steps (~3-5%), incremental/deduplicated reward (~4-6%), lazy/versioned travel and
     action masks (~4-8%), packed/dirty observation encoding (~5-9%), teacher labels only on retained steps
     (~2.5-3%), reset/transition overhead (~2-4%). Point fixes under ~3% measure as noise.
  3. **Engine hot paths** (P5), bit-identical only: FOV, pathfinding and actor scheduling, first ~2-4 us/turn.
  4. **Update** is already hidden by `rl.overlap_collection` (0.35-0.5 s against collection); revisit only if it
     reaches the critical path at 100K. Learning-loop changes still require depth at equal turns.
- **Milestones:** 60K steady (inference latency hidden plus low-risk collector/teacher/reward work); 100K (P1
  and P3 landed, env leg 160-200K); 150K stretch (P3 plus P5 and inference polish). Benchmark method unchanged:
  `throughputbench` separates env/inference/update, trainer end-to-end is read from the progress clock after
  3-4 minutes of JIT warm-up, ABAB on a quiet machine, gates `verifyall`, `viewcheck`, `paritycheck` and depth
  at equal turns.

## Worklist (2026-11-06)

Every open item from `issues.md` and the sections below, in working order: fidelity first, then speed, then depth,
because a long run is only worth reading if its recordings play. Each ships as its own commit with a `CHANGELOG.md`
entry and leaves this list, or moves to `REJECTED.md`.

- [ ] **Inference latency** (plan 2 C, P1 b): fuse launches, LSTM state resident per slot.
- [ ] **Update leftovers** (P2): im2col/col2im, packed kernels, fused LSTM, slice sum.
- [ ] **Env CPU** (P3): structural only now (packed observation, travel masks per state version, incremental reward); point fixes measured as noise.
- [ ] **Engine hot paths** (P5): `ShadowCaster`, `PathFinder`, scheduling; bit-identical only.
- [ ] **Goo** (`issues.md` 20): still the first killer, 66 of 500 teacher runs at 5.73 (`p12-teacher`), 46 of them on floor 5.
      Lost fights take 14.6 damage from charged hits against 4.4 in won ones; 30 of 508 charged turns have no cell out of
      reach. Measured and dropped on 2026-11-19: higher corner-escape cap, stepping to a neighbour with a dodge, Liquid Flame
      thrown at Goo (out of water he is rarely 3+ cells off), healing at 60% or 70% against a boss. Kept: rest to full on a
      boss floor. Landed 2026-11-20: a Mage swaps to a real weapon against a boss, and Goo fights with a tier-2 weapon win
      93.8% against 71.9%. Untried and unsupported by the 500-episode corpus: a known Haste (28 fights held it, 5 losses
      qualified, and all 5 losses that drank it died too); dodge-open cells cannot be read from the step tables. Measured
      and rejected 2026-11-21: healing at 20% boss health (5.620 against 5.678) and healing below half with Ooze (5.684
      against 5.678), both within noise (`REJECTED.md`).
- [ ] **Floors 1-3** (`issues.md` 20): 116 of 500 latest-teacher runs end there (23.2%), not 660 of 1500, which came from an
      older teacher. 91 of 105 deaths end with 2+ adjacent foes, entering at 0.82 HP and taking 23 damage. Focus fire landed
      2026-11-20; the rest is group fights and the runs that die with no potion found.
- [ ] **Floor 4 open packs** (`out/evidence/session-1120/floors45.md`): 20 of 31 floor-4 deaths end with 2+ adjacent foes,
      against 0 of 18 on floor 5. Focus fire landed; the open-room retreat rule read 5.777 against 5.758 at 1500 and is
      rejected (`REJECTED.md`). What is left needs a different approach to being outnumbered, not another step away.
- [ ] **Magical fire and trap rooms** (`issues.md` 20): travel still enters `MagicalFireRoom` and `TrapsRoom`; the prototype gained
      +0.01 and +0.02 over pool and sentry alone, so they were left out of `TravelHazards`.
- [ ] **Policy cannot see gas or fire** (`issues.md` 20): the two-plane change is written and its gates are green, but
      `gpucheck` fails on the 4-shard CPU reference (3.0e-4 against 1e-4) while the GPU matches the 1-thread reference at
      3.6e-7. Unblock by accumulating sharded gradients in double; WIP is stashed (`REJECTED.md`).
- [ ] **Policy ceiling under the current recipe** (`issues.md` 20): 240 more generations read 5.756 against 5.758, floor 6+
      869 against 864; training is saturated. Raising it needs a different input or network, not more generations.
- [ ] **Survive floors 2-4, beat Goo** (`issues.md` 20): the goal; the sections below are its history.
- [x] **Full mechanic coverage** (plan superintelligence/plans/2026-11-15-mechanic-coverage.md): covered 966 of 966, 21 excluded; the ratchet is gone and `coveragecheck` fails on any uncovered key.

## Notes

- [ ] **Survive floors 2-4** (`issues.md` 20). Plateau depth 2.5-2.9, best 4; every death is melee to
      0 HP with no retreat or potion. `server-14h` stopped at generation 360 and regressed: depth 1.66 ->
      1.15, floor 2+ 57% -> 14%, clip fraction ~0.7, teacher weight already ~0 at resume (decay uses the
      absolute generation). `out/evidence/server-14h/analysis.txt`. Next run: new `DescentBot` (2.56), teacher
      decay restarted, smaller updates; resume from `weights-seeds100-60-gen61.bin` (gen 65 was overwritten), not 360. Ctrl-C loses the run's replays.
      `fresh-1023` (new bot, 6x7 episodes, demos): depth 1.09 -> 2.40 by thirds, floor 2+ 87% in the last
      ten, still rising; `fresh-1022` (old bot) reached 1.75 / 58%. Clip fraction 0.69 -> 0.77, so smaller
      updates are still owed. Resumed to 100 (`fresh-1023-to100`): depth flat 2.35-2.49 from gen 30, floor
      2+ ~93%, score -822 -> +261 and turns 588 -> 965 without depth, entropy 0.98 -> 1.32, clip 0.84.
      Replays (`out/evidence/fresh-1023-to100-depthprobe.txt`): EXPLORE re-entry leak farmed by stair
      dancing (fixed); deaths melee to Gnoll 57 / Snake 37 / Rat 33 at hero lvl 1.55, cloth armour +0.04;
      at HP < 1/3 beside a foe it attacks (MOVE 1323) and almost never leaves (TRAVEL_STAIRS 3); depth
      2.4 sits at the teacher's 2.56. Score gain is KILL (1158/run) on floors 2-3, not depth. Clip
      fraction counted chunks (fixed); per step it is 0.30 late in a run. A low-HP retreat to stairs made
      `DescentBot` worse in three forms (2.44 / 2.53 / 2.51 against 2.56, `out/evidence/botstats-200-retreat*.txt`);
      60 of 197 deaths start the fight at full HP, so the bot is outclassed, not cornered.
      `fresh-1023-explorefix` (EXPLORE fix, fresh, 100 gens): same plateau, peak 2.47 at gens 20-29 while the
      teacher still has weight, 2.17-2.34 after; ascents unchanged (98/257) and now unpaid, random steps
      onto the entrance on arrival; entropy 0.92 -> 1.34. `fresh-1023-ent003`
      (`rl.entropy_coefficient` 0.003): entropy still 0.84 -> 1.27, depth 2.41-2.53 over gens 20-79 then 2.19,
      so the bonus is not the drift. Every run peaks while the teacher has weight (half-life 10) and
      declines after. `fresh-1023-teach30`: 2.72 over gens 50-99 (sd 0.15),
      entropy 0.55-0.75, now the default; eases to 2.56 by gen 90-99 at weight 0.125. Ascents 80/257.
      `long-teach30` (300 gens): depth tracks the teacher weight - 2.78 at weight 0.3 (gens 40-59), 2.63
      at 0.08, 2.43 at 0.02, 2.17 at 0.001; entropy 0.58 -> 1.35, turns 636 -> 980. PPO alone drifts back
      to the half-life-10 plateau. `const-teach03` (weight held 0.3): 2.74-2.83 over gens 60-149,
      entropy 0.46. Now `rl.teacher_floor` 0.3. `floor-teach03` (defaults, 150 gens):
      2.82 over gens 50-149 (sd 0.15), 2.90-2.92 in gens 120-149 and still rising, entropy 0.36.
      Next: a longer run on the floor; the plateau is still well short of floor 4.
- [ ] **Training throughput past 7,114 turns/s.** GPU update + 12 workers x 4 is 3.24x the CPU update
      (2,197; `CHANGELOG.md` Unreleased). Collection 3.53 s and update 3.02 s a generation, so both bind.
      Worker step: env 0.24 ms, forward 0.28 ms (reduce layer 0.134 of it). Update: naive OpenCL kernels,
      ~16 ms a minibatch of 128 rows. Ceiling with free inference and a free update is ~0.24 ms a step on
      ~9 effective cores, ~25-35K turns/s; past that is the engine, which is not ours to change.
      Measured on `perf/throughput` with inference stubbed to zero cost (uniform policy, `out/bench/spike`):
      one env 9,690 turns/s, 16 envs in one JVM 22,706, 4 JVMs x 4 envs ~27,900 - 2.9x one env on 20
      logical cores. That is the ceiling for env + game on this i5-14600KF whatever the network costs,
      12.7x the 2,197 CPU baseline. In-process workers with batched GPU inference (`worker.in_process`)
      match but do not yet beat process workers end to end (3,605 against 3,754 turns/s, same load).
- [ ] **Inference round trip binds now (2026-11-04).** 48 x 2 async is the default: idle machine 43K turns/s
      steady over 30 minutes, ~34K with the machine in use. Env-only 118K at 139 us of core time a turn,
      inference 130K forwards/s at 256 callers, so 48 envs wait ~1.1 ms a step and neither CPU nor GPU
      compute is full. Plan 3's seven items are in `CHANGELOG.md` and `REJECTED.md`. Next: plan 2 C. The
      hours-long run is done: 2 hours in-process on 2026-11-18, no stall (`out/evidence/train-1118c.log`).
- [ ] **Throughput plan 2 (2026-11-04, replaces the estimates below, all made on a throttled machine).**
      Target unchanged: 220,000 turns/s. Now: env leg 76-114K, best end-to-end ~18-20K (24 in-process envs,
      async). Inference capacity scales with callers: 36.8K/58.7K/71.0K forwards/s at 48/96/192 with a game
      holding the GPU at 98%, so collect is not capped by batch throughput. At 48 envs one minute in: env
      threads 5.6 cores, JIT 4.4, inference threads 0.22; envs mostly wait on the GPU.
  - [ ] **C. Inference latency.** 11 launches, 4 writes and 3 reads a batch; fuse them, keep LSTM state
        resident per slot.
- [ ] **Throughput plan: revised target 100,000 turns/s steady end-to-end (stretch 150,000).** The original
      220,000 (100x the 2,197 CPU baseline) assumed ~20 us/turn of env CPU; the profile floor is ~60-65 us/turn
      and the realistic shipping range is ~85-95 us/turn (160-200K env-only), so 220K end-to-end is replaced by
      the goal above. Today: 48 x 2 in-process async, GPU update, 43K turns/s idle / ~34K in use. Every phase
      keeps the replay contract (`verifyall`, `viewcheck`, `paritycheck` byte-identical) and is merged only when
      it beats the previous default in an ABAB run on a quiet machine with depth at equal turns intact.
  - [x] **P0 Bench as a gate.** Done: `throughputbench` (env-only, inference-only, update-only; round 0
        warms the JIT, median of the rest; 1 s idle-CPU sample before each leg, `[WARN]` above 10%; CSV
        appended to `out/evidence/throughputbench.csv`, `--label` names the tree). End-to-end stays the
        trainer's own turns/s. ABAB: run it in two worktrees alternately with different labels.
        Original note: Commit `out/bench` as `throughputbench`: env-only (inference stubbed),
        inference-only, update-only and end-to-end, each reporting turns/s, plus a JFR profile flag. Fixes
        the noise that cost a day: ABAB order, idle-CPU check before each leg, results to `out/evidence`.
  - [ ] **P1 Inference off the CPU, latency hidden (target >=130K forwards/s and <150 us per batch at 128 rows,
         so 48 workers do not stall at 100K end-to-end).** Measured with
        `throughputbench --env-inference batched` at 48 envs: env-only 26.5K, batched collect 12.7K, of which
        the 2 ms gather cap was the largest cost (now 50 us: 17.7K). In training both in-process (48 x 2)
        and process mode (12 x 4) sit at ~13.5-14K steady state with the update off the critical path;
        `RemoteNetwork` no longer carries a CPU network (30.1 MB -> 10 KB an env), so 96-128 envs fit.
        Idle-machine A/B: travel cache 23.7K -> 33.8K env-only; collect at 48 envs 18.0K. Correction: an
        earlier note here claimed 48 -> 96 in-process envs gains ~30%; that used per-generation wall,
        which under-counted async runs because every `ResourceStats` sample spent ~1.3 s in
        `getProcessCpuLoad()` after taking its timestamp. Re-read from the progress-bar clock, 48 and 96
        envs were equal (7,337/6,616 vs 7,350/6,790). After removing that call (game in front, ABAB,
        14 generations, bar clock): in-process 96 x 1 async 15,035/13,964 vs process 12 x 8 sync
        12,060/11,993 turns/s. Depth at equal turns, 40 generations each: 2.898 async in-process vs
        2.876 sync process (last 10 generations), so async does not cost depth. Per-step
        inference is 70% of worker CPU. (a) Each env thread owns 4-8 envs and steps whichever has its
        action back, so no thread waits on the GPU. (b) One fused inference kernel per batch (packed-bit
        conv, reduce, trunk, one LSTM step, heads), LSTM state resident per slot, inputs and outputs in
        one pinned buffer each: target <150 us a batch at 128 rows. (c) 64-128 in-process envs; in-process
        becomes the default only when it wins. Gate: `gpucheck` batched case at 128 rows.
  - [ ] **P2 Update 20x (target 4.5 us/sample-pass).** Done so far (a, b and most of c): 84 -> 15.8 us
        a sample-pass in `throughputbench` (GPU time 557 -> 94 ms an update of 2,048 x 4), 58 launches a
        minibatch, no host round trip. In training the update fell 2.3 -> 0.35-0.5 s a generation, but
        `rl.overlap_collection` already hid it behind collection (barrier ~100% before, ~25% now), so end
        to end is unchanged at ~11.5-12K turns/s steady state (`out/evidence/p2-proc.log` against
        `fix-proc.log`). The update has 4-5x headroom; collection is the whole critical path until P1/P3/P4
        land. Left: im2col/col2im (115/132 us a minibatch), first-layer packed kernels (~100 us each), fused
        LSTM (100/92 us), the 85 us slice sum; bigger minibatches (P6) amortise the 58 launches.
        Original note: (a) PPO loss, imitation, value and entropy as a
        kernel, so a minibatch needs no host round trip; clip scale computed on the device. (b) The whole
        update enqueued at once, one sync per update; the buffer's packed grids (~47 MB) uploaded once and
        indexed per minibatch. (c) Tiled local-memory GEMM for trunk and LSTM, packed-bit conv in the
        backward pass, fewer and fused launches (~100 a minibatch today). Gate: `gpucheck` against the CPU
        update to 1e-4, parameters to 1e-2 of the step.
  - [ ] **P3 Env CPU 1.4-1.7x (target ~85-95 us/turn, 160-200K env-only; floor ~60-65 us/turn).** The old
        ~20 us/turn target is below the ~39 us engine floor and is dropped. Done: travel maps cached per decision (was 23% of
        in-process training samples). Re-profiled 2026-11-14 (env leg, 48 envs, JFR, last 52 s, 1,796
        samples; `out/evidence/env-cpu/`): engine `runToHeroReady` 28%, `ObservationEncoder.encode` 18.7%
        (`buildSpatial` 11.5%, of it `writeCell` 5.4%; `countNewlyExplored` 0.8%), `actionMask` 12.8%
        (`Travel.step` 10.1%: walkable map 4.5%, targets 4.0%, `getStep` 1.2%), `RewardModel.step` 7.7%,
        `Transition.packGrid` 5.6%, reset 4.8%, `DescentBot.label` 3.9%. `levelExplorePercent` and `applyEdges`
        are gone from the profile. Env threads use ~12 of ~17 process cores, C2 ~4, and the leg still climbs at
        round 5 (35K -> 94K), so a cut under ~3% does not show: two identical-output ones at ~1-2% each measured
        as noise (`REJECTED.md`). What is left needs whole-structure changes. GPU legs need the GPU free: Control at 98% of the 3D engine halved
        inference (61.8K -> 30.0K forwards/s) and the update (16 -> 38.5 us).
        Candidates: observation built as packed bits directly and windowed on the GPU from level-space
        deltas; travel masks only when TRAVEL could be chosen, cached per game-state version; teacher
        labels only on retained steps, with `lastHp` and `waited` (the only state it carries) updated
        cheaply every step; reward terms incremental. Gate: `sparsecheck`, `teachercheck`, `rewardcheck`
        byte-identical on the corpus.
  - [ ] **P4 Parallel scaling (16 threads are 2.9x one).** Root cause found: Windows power throttling. A
        background JVM was held to ~7.4 cores however many threads it had, with other processes using ~4 of
        20. Earlier explanations here (cache thrash, per-env compiled code, optimum 4-8 envs) were wrong;
        tiered vs non-tiered, which looked like a code-footprint effect, was the same noise (113,974/114,208
        vs 119,437/101,171 at 12 envs when the cap happened not to apply). `worker.high_qos` opts out with
        `SetProcessInformation`. Env leg, 12 envs, ABAB with a game running: 19,205/13,127 -> 82,234/77,729
        turns/s. Curve with it on, game using ~4 cores: 21.9K/64.6K/76.9K/76.1K at 1/4/8/12 envs; 20+ envs
        need more than 36 s to warm. Every measurement before this fix ran on the capped machine, so
        conclusions drawn from them need re-measuring.
        Original note: Find why: memory bandwidth, allocation rate,
        per-loader JIT copies (code cache full GCs), E-core placement. Fixes in reach: allocation-free step
        loop, a larger code cache, pinning envs to P-cores. Target 6x on 16 threads.
  - [ ] **P5 Game engine hot paths (signed off 2026-10-30, bit-identical only).** FOV (`ShadowCaster`), `PathFinder` and actor
        scheduling are what is left after P3. Changes only if every recording and RNG trace stays
        bit-identical; the engine boundary otherwise forbids committing them.
  - [ ] **P6 Learning-loop changes (signed off 2026-10-30, depth at equal turns must hold).** Async
        collection exists (`rl.async_collection`, off): no gain at 12 x 4 processes (13.1K vs 13.2K), it
        only matters with few episodes a worker. Left: a long run comparing depth at equal turns before
        it becomes the default; bigger minibatches with a scaled learning rate. Asynchronous
        IMPALA-style learner with no generation barrier, larger minibatches with a scaled learning rate.
        Speed only counts if depth at equal turns does not drop.
      Projection, compounding (revised 2026-12-14): P1 latency hidden + low-risk P3 ~60K steady; full P3 with
      P1 ~100K (env leg 160-200K); P5 and inference polish stretch to 150K. P1 and P2 are engineering with known
      shapes; P3 structural work is where the realistic 2-3.5x is won or lost, and the engine floor caps this
      machine near ~225-265K env-only.
