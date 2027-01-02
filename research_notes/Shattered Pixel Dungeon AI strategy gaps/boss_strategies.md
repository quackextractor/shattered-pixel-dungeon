# Shattered Pixel Dungeon boss strategies

Compiled from the official wiki (pixeldungeon.fandom.com), community guides, and verified against the game source in this repo (v4.0.3). Where the wiki and source disagree, the source numbers are given and called out. Version notes: v4.0.0 (Sep 2026) stopped Stone of Aggression from targeting bosses; v4.0.3 is the current repo version; v4.0.4 only adds content outside the boss fights.

General rules that apply to all five fights:
- Entering a boss floor applies Locked Floor: regeneration and wand recharge are slowed, and damaging the boss adds time back to the lock. Steady damage uptime matters; kiting forever does not work.
- Blink, Haste, Invisibility, and Potion of Shielding are the universal survival tools. On Badder Bosses keep at least one mobility consumable and two healing potions for floors 20 and 25.
- Boss fights are where runs end. Aim to spend the fewest consumables per fight while never dropping below roughly 40% HP.

---

## 1. Slime King / Goo (floor 5)

Source: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/mobs/Goo.java`.

### Stats and mechanics
- HP 100 (120 on Badder Bosses). Melee 1-8 damage, 1-12 below half HP. Accuracy 10 (15 below half), evasion 5 (7.5 below half), armor 0-2.
- No debuff immunities and no elemental resistances beyond ACIDIC (immune to Corrosion). Paralysis, Blindness, Burning, Toxic Gas, Chill, Slow and roots all work on it.
- Pump attack: each attack has a chance (1 in 5 normally, 1 in 2 below half HP) to pump for one turn. While pumping it does not move or attack. On the following turn it makes a charged attack: 3x damage, 2x accuracy, reaches up to 2 tiles through open space. If the charged attack misses or is dodged, the charge resets.
- Below half HP it is enraged: damage becomes 1-12, accuracy 15, evasion x1.5, and it pumps twice as often. No new moves or extra HP.
- Water: while on water it regenerates 1 HP per turn (up to 3 per turn on Badder Bosses) until full. This is why fights on water stall.
- Caustic Ooze: melee hits have a 1 in 3 chance to apply 20 turns of Ooze, which deals damage over time. Water does not clear it; a healing potion does.
- Arena: small room with pillars and water. Entering seals the stairs. No traps.

### Phase trigger
Only HP <= 50%, which turns on the enraged stats permanently. There is no teleport, heal or invulnerability phase.

### Winning line and damage windows
- Never end a turn within 2 tiles of Goo while it is pumped: that is the charged-attack range. Move 3+ tiles away or break line of sight around a pillar and the charge is wasted.
- Do not trade hits while Goo stands on water. Pull it onto dry ground first, or accept the heal only if you can out-damage it.
- Below half HP its evasion is effectively 7.5 and accuracy 15; ranged attacks, surprise attacks, wands and thrown weapons are safer than melee swings.
- Pillars and doors break its line of sight, and its charged attack needs a clear two-tile path.

### Typical deaths and mistakes
- Fighting in water while Goo regenerates, then losing the damage race.
- Ignoring the pump animation and eating a 3x hit for 30+ damage, finished by Ooze ticks.
- Letting Ooze tick at low HP instead of spending one healing potion.

### Recommended preparation and items
- 2+ healing potions or a stack of healing darts (a healing potion also clears Ooze).
- Ranged damage: thrown weapons, Wand of Lightning or Magic Missile; Ring of Accuracy for the enraged phase.
- Seed of Earthroot on dry ground, Seed of Swiftthistle for a free escape turn, Seed of Flameweed or Icecap for chip damage/control.
- Warrior Shockwave, Rogue Cloak or Huntress bow all give a safe way to avoid a pumped hit.

### AI rules of thumb
- If Goo is pumped and you are within 2 tiles, retreat out of range or break line of sight.
- If Goo is on water and your HP is high, pull it to dry land before committing.
- Clear Ooze with a healing potion at or below 50% HP.

---

## 2. Tengu (floor 10)

Source: `actors/mobs/Tengu.java`, `levels/PrisonBossLevel.java`, `levels/traps/TenguDartTrap.java`.

### Stats and mechanics
- HP 200 (250 on Badder Bosses), melee 6-12, accuracy 10 adjacent and 20 at range, evasion 15, armor 0-5.
- Immune to Roots, Blindness, Dread and Terror. Cannot be damaged or debuffed while off the map during transitions.
- Damage cap: every hit can drop him at most one bracket of HT/8 = 25 HP (31 on Badder Bosses). A huge hit at full HP leaves him at 176, never lower. Burst cannot skip a bracket.
- Tengu never walks. He teleports on each bracket boundary and otherwise stands and attacks (melee if adjacent, thrown weapon at range).
- Phase 1 room: small sealed room. Each jump clears it, warps him to a cell at least 3.5 tiles from the hero, and places fading poison-dart traps (density 0.4 at full HP rising to 0.9 at half HP; 9 poison normally, 16 on Badder Bosses; cannot be searched).
- Phase 2 arena: larger room. Jumps place him 5-7 tiles from both the hero and his previous position.

### Phase transitions
- Fight starts when Tengu notices you in the first room.
- Phase 1 ends at HP <= 50% (100 normal, 125 Badder): HP is clamped to half, the room is cleared, he moves to the arena, the hero is moved to the arena entrance, all minions are removed, and the arena doors seal.
- Phase 2 ends at HP 0. The level cleans up and teleports you out.
- Each bracket boundary in phase 2 triggers an ability. The first ability in the fight is always a bomb; after that he cycles shockers and fire, with 9 in 10 chance to avoid repeating the previous ability. Target ability count is 1 + 2 per arena jump, plus extra on jumps 3 and 4. On Badder Bosses every non-fire ability also throws an additional fire wave.

### Damage windows and tactics
- Damage windows are after each jump, while closing 5-7 tiles of distance. Ranged damage is ideal because chasing him wastes turns and he hits at range with accuracy 20.
- Phase 1 traps are invisible until triggered; use pillars to block his ranged attacks, and move off trap tiles when spotted.
- Fire ability: starts at the hero, then spreads outward one tile per turn in a 3-wide cone along the line from Tengu. Move perpendicular to the flame line or step behind a solid wall. Fire burns scrolls/grass and applies Burning.
- Shocker ability: placed adjacent to the hero, not adjacent to Tengu or another shocker. It alternates every turn between an ordinal (plus shocker tile) and a diagonal/orthogonal pattern around the shocker tile, dealing 12 damage (2 + depth) to the shocker tile and its neighbours on the active pattern. Standing still is hit every other turn; move off the shocker to a tile safe under both patterns.
- Bomb: placed on a cell adjacent to the hero with a visible 3-turn countdown, radius 2, 15-30 damage at floor 10 minus armor. Walk out of radius 2 (at least 3 tiles from the bomb). Bombs cannot be picked up.

### Typical deaths and mistakes
- Standing in the fire cone's path while fighting or healing.
- Standing on the shocker or on a tile covered by both alternating patterns.
- Chasing Tengu into a bomb radius or eating ranged attacks at low HP.
- Dumping a big burst expecting a kill: the 25/31 damage cap wastes everything above it.
- Wasting roots, blindness, dread or terror on him; he is immune.

### Recommended preparation and items
- 1-2 healing potions, a way to clear Burning (Potion of Purity or an available water tile), and at least one ranged damage source: Huntress bow, Wand of Magic Missile/Lightning/Disintegration, thrown weapons, bombs.
- Seed of Swiftthistle for an extra action to step out of a fire line or bomb radius; Seed of Icecap to smother fire; Seed of Earthroot while tanking darts.
- Potion of Haste or Wand of Blink to close distance after jumps and to escape; Ring of Evasion/armor for dart defense.

### AI rules of thumb
- Prefer ranged attacks. Only close to melee if adjacent and healthy.
- With fire active, move perpendicular to the flame line, never away along it.
- When shocked, step off the shocker tile to a tile not hit by the next pattern.
- When a bomb lands, move to at least 3 tiles from its centre before the countdown ends.
- Never rely on root/blind/dread/terror, and never plan around a single hit above 25/31 damage.

---

## 3. DM-300 (floor 15)

Source: `actors/mobs/DM300.java`, `actors/mobs/Pylon.java`.

### Stats and mechanics
- HP 300 (400 on Badder Bosses), melee 15-25, accuracy 20, evasion 15, armor 0-10.
- Resistant to Terror, Charm, Vertigo, Cripple, Chill/Frost, Roots and Slow. Immune to Sleep. Inorganic: immune to bleeds and other biological effects; fire, lightning and physical damage work.
- Floor outlets: whenever DM-300 steps on an inactive floor outlet (not an energized one), he gains a Barrier shield of 30 + missing HP/10. The shield absorbs damage and does not make him invulnerable. Walking on energized water/outlets hurts the hero.
- Supercharge: at HP thresholds he activates a pylon, becomes invulnerable (spending 3 turns normally, 2 on Badder Bosses), then moves at double speed while that pylon lives. He cannot be damaged at all during this. Destroying the active pylon ends supercharge; he becomes vulnerable until the next threshold.
- Thresholds: 200 HP then 100 HP normally (2 pylons); 300, 200, then 100 HP on Badder Bosses (3 pylons). HP is clamped to the threshold, so each phase starts cleanly.
- Active pylon: 50 HP (80 on Badder Bosses). Each turn it shocks the tiles along two opposite directions (three directions in a Y on Badder Bosses) and rotates one step clockwise. Damage 10-20. Soft cap: incoming hits of 15+ are reduced (roughly 15 damage at 15 incoming, scaling up to 20 damage at 36 incoming). Many medium hits beat one huge hit. Pylons are immobile, inorganic and immune to everything while inactive.
- Rockfall: targets the hero's cell, knocks the hero back 1-2 tiles if within 2 tiles, telegraphs the danger tiles for about one action (longer for slow weapons), then drops boulders in a 7x7 pattern with one guaranteed safe cell. Damage 6-12 (10-20 Badder) and Paralysis 3 turns (5 Badder). He will not rock an already paralysed target.
- Toxic Gas: a cone aimed at the hero, volume doubled on Badder Bosses. He uses gas when you are out of reach and organic, or alternating with rocks in melee; rocks are forced against inorganic targets.

### Damage windows and winning line
- While supercharged, killing the pylon is the only progress. Then burst DM-300 before the next threshold.
- Attack the pylon from range (Wand of Lightning, Magic Missile, bow) or step between the rotating shock arms. The shock line moves one step each turn; stepping sideways or standing in the gap avoids every hit, including on Badder Bosses.
- Rockfall marks are placed before the rocks land: step to an unmarked tile. If you were adjacent when he slammed, account for the 1-2 tile knockback before choosing the destination.
- Stay off floor outlets so he cannot refresh his Barrier. Do not fight in water while pylons are energised.
- Gas is blocked by walls: break line of sight or move perpendicular out of the cone.

### Typical deaths and mistakes
- Hitting DM-300 while supercharged: zero damage while he closes at double speed.
- Ignoring the active pylon: endless 10-20 shocks and permanent invulnerability.
- Hitting a pylon with one huge attack and losing most of it to the soft cap.
- Standing on rockfall marks while paralysed, or in the gas cone at low HP.
- Fighting on floor outlets and feeding him Barrier shields, or trying poison/bleed/toxic gas (inorganic and immune).

### Recommended preparation and items
- 2+ healing potions, Potion of Haste or Seed of Swiftthistle to outrun supercharged DM-300 and cross marked tiles, Potion of Shielding or Seed of Earthroot for rockfall/paralysis windows.
- Ranged damage (Wand of Lightning, Magic Missile, Huntress bow) for both DM-300 and pylons; thrown weapons for pylons.
- Potion of Invisibility or Rogue Cloak: he cannot see you while invisible and drops to wandering; attacking breaks invisibility, but it buys turns to reach a pylon or reposition.
- Ring of Accuracy (pylons are small targets) and Ring of Evasion; avoid poison/toxic gas plans and stun-lock plans.

### AI rules of thumb
- If DM-300 is supercharged, target the active pylon and ignore him.
- Every turn, stand on a tile not marked by rockfall; if adjacent when he starts the slam, expect knockback and recheck marks.
- Never end a turn on a shock arm of an active pylon or on an electric floor tile.
- Leave energized water and inactive outlets whenever possible.

---

## 4. Dwarf King (floor 20)

Source: `actors/mobs/DwarfKing.java`, `actors/buffs/Barrier.java`, `actors/Char.java` (Life Link). Current source differs from older wiki text in summon counts and shield handling; numbers below are v4.0.3.

### Stats and mechanics
- HP 300 (450 on Badder Bosses), melee 15-25, accuracy 26, evasion 22, armor 0-10. Undead boss.
- Arena: throne room with a central throne and pillars. The danger comes from summons, not the room.
- Phase 1: he alternates teleporting a subject next to the hero and creating a Life Link with the furthest unlinked subject. Life Link is bidirectional and lasts 100 turns: any damage to either the King or the linked minion is split as ceil(dmg/2) to each. Attacks on the King still work but at half rate, and the link breaks when the linked minion dies. He summons a subject every 10-14 turns (8-10 Badder) with a 3-turn (2 Badder) wind-up.
- Summon roster: normal every 4th summon is a Monk or Warlock (otherwise Ghouls); Badder every 3rd is a Monk/Warlock and every 9th is a Golem. All are level-scaled minions that gain the KingDamager buff in phase 2.
- Phase 1 -> 2 trigger: HP <= 50 normal (100 Badder). HP is clamped, he teleports to the throne and becomes immovable (he can still melee if you stand adjacent), all existing summons die, all Life Links drop, and he gains a Barrier shield equal to max HP: 300 normal, 450 Badder.
- Phase 2: invulnerable to direct damage. Each summon that dies, or that fails to spawn because its tile is occupied, deals HT/12 to his shield: 25 normally, 37 on Badder. The shield also decays naturally each turn by about 5% of its current value (at least 1 per turn near zero). He stays on the throne and keeps summoning waves while you kill minions.
- Phase 2 waves (gated by shield value):
  - Normal: 4 Ghouls; at shield <= 200 three more Ghouls plus a Monk or Warlock (8 subjects); at shield <= 100 a Warlock, a Monk and 2 Ghouls, then no more.
  - Badder: 6 Ghouls; at shield <= 300 waves of 2 Ghouls + Monk/Warlock up to 12; at shield <= 150 Warlock + Monk + 2 Ghouls, then 2 Golems, up to 18.
- A summon that spawns on an occupied tile deals 20-40 damage to the occupier (the hero if you stand there), and on Badder still counts as a death for shield damage. Standing adjacent to the throne is therefore risky.
- Phase 2 -> 3 trigger: shield reaches 0. He becomes mobile and vulnerable, the health bar bleeds, and he continues to summon while fewer than 4 of his minions are alive (every 3 turns, 2 on Badder).
- Phase 3: all damage he takes is deferred (Viscosity-style) and only kills him when the banked total reaches his HP; he is effectively immune to burst. On death all remaining summons die, the Crown of Lord Dwarf drops, Degrade is cleansed from the hero, and Lloyd's Beacon upgrades.

### Minion handling
- Kill Warlocks first: their bolts apply Degrade, which cripples healing. Monks parry physical hits, so use magic or ranged damage on them. Ghouls revive while a partner Ghoul lives; finish pairs together. Badder adds Golems with the last wave.
- Phase 2 fastest route through the 300/450 shield is killing every spawn quickly with AOE and multi-target wands. A single-target build can still win by killing one summon per wave and letting natural decay finish the shield.
- Life Link is a wash: hitting the linked minion also damages the King at the same rate, so focus the linked minion to break the link, or treat it as chipping the King.

### Typical deaths and mistakes
- Ignoring Warlocks: Degrade stacks make healing potions nearly useless while chip damage accumulates.
- Bursting the King in phase 2: zero damage and wasted turns while summons pile up.
- Letting 6+ minions stack, especially Monks and Golems on Badder, before using AOE.
- Standing next to the throne during a spawn: 20-40 damage from a blocked spawn.
- Expecting a big finisher to kill him in phase 3: all damage is deferred; you need sustained pressure and to survive the remaining minions.
- Letting Ghouls revive repeatedly because their partner is still alive.

### Recommended preparation and items
- AOE: Wand of Lightning/Fireblast, bombs, thrown weapons, Huntress bow; Scroll of Terror and sleep/charm effects are wasted on the King.
- 2-3 healing potions, a Purity Potion to clear Degrade/poison, Potion of Shielding or Haste for phase 2 and the phase 3 cleanup.
- Ring of Haste for kiting waves, Ring of Accuracy against Monks, Seed of Earthroot/Icecap/Swiftthistle for the crowded throne room.
- Do not rely on Terror/Charm/Sleep on the King himself.

### AI rules of thumb
- Phase 1: keep linked minions dead, clear summons before pushing the King to 50% (100 Badder).
- Phase 2: ignore the King, kill spawn waves quickly, AOE clusters, stay at least 2 tiles from the throne near spawn timing.
- Phase 3: maintain sustained damage, clear minions when 4 are up, and do not count on a single burst to finish him.

---

## 5. Yog-Dzewa and the Yog Fists (floor 25)

Source: `actors/mobs/YogDzewa.java`, `actors/mobs/YogFist.java`. This fight is heavily reworked from older versions; numbers are v4.0.3.

### Yog-Dzewa stats and core mechanics
- HP 1000, immobile, never melees. Cannot be damaged in phase 0 (before waking) or while any fist is alive.
- He wakes when you come within view distance (about 4 tiles) or attack him. The exit stairs are behind him.
- Summons: a fixed cycle of four minions, refreshed forever. With all 4 Demon Spawners alive, every summon is a Yog-Ripper; with none alive, every summon is a Larva; otherwise a mix. On Badder Bosses the pool is 6 (Rippers plus Eyes and Scorpions until spawners die). Summons appear adjacent to Yog and are pushed toward you. Summon interval starts at 10-15 turns, shortens by 1 per phase, and is slower while a fist is alive.
- Deathgaze: 10-15 turn initial cooldown, then `1 + (1000 - HP)/400` beams (one above 600 HP, two from 600 to 201, three from 200 to 1). Beams are telegraphed on the floor for one hero action (up to 3 turns for slow actions; delayed while rooted), travel from Yog through everything (walls do not block them), destroy flammable terrain, and deal 20-30 damage (30-50 on Badder Bosses) to every non-ally in their path. The telegraph always gives at least one action to step off the marked tiles.
- Phase thresholds: at 700, 400 and 100 HP damage is clamped, he becomes invulnerable, view distance drops (4 -> 3 -> 2 -> 1, minimum 1), and a fist spawns at the exit side (Badder Bosses spawns the paired fist at the same time). Dealing damage also speeds his timers: ability and summon cooldowns drop by dmg/10 per hit, so bursty damage makes him act more often.
- Below 100 HP (phase 4) he is clamped at 100 and invulnerable until every fist is dead. When the last fist dies, phase 5 begins: view distance 1, a burst of summons, ability cooldown capped at 2 turns and summon cooldown at 3 turns. He is now killable and dies at 0 HP.
- Darkness comes from Yog, not the map. A Torch (Light buff) overrides the view distance limit, keeps your full sight, and is the single most valuable item in the final phase. Dark Fist can strip it.

### The five fist pairs
All fists have 300 HP, accuracy 36, 18-36 damage (Rusted Fist 22-44), armor 0-15, and a ranged magic attack (8-12 turn cooldown) that hits through open space. They are immune to Sleep and are invulnerable while within 4 tiles of Yog's position, so pull them away or wait for them to chase. Fists wake when they see the hero; breaking line of sight around a pillar loses them and lets you split paired fists. Only three fists spawn on a normal run (one random of each pair, shuffled); Badder Bosses spawns the paired counter-fist alongside each one, for six total.

- Burning Fist: leaves fire in a 3x3 around itself each turn, evaporates water, ranged attack applies Burning and seeds fire. Immune to Frost, resistant to Storm Cloud and Geyser. Kill it at range, not while standing on grass.
- Soiled Fist: spreads grass around itself and the hero; ranged attack roots for 3 turns and seeds grass. Takes damage multiplied by `(6 - grassTilesIn3x3)/6`: with 5-6 grass tiles in its 3x3 it takes 1/6 damage. Walking on grass turns it to furrowed grass, which still counts; burning it also leaves furrowed/high grass. Ignited but immune to Burning damage. Kill it on stone or water, or use a big hit before it grows grass. Potion of Levitation prevents its root.
- Rotting Fist: leaves Toxic Gas around itself and drops 100 Toxic Gas on the hero with its ranged attack; immune to Toxic Gas; heals 6 HP per turn on water. Non-bleed damage is banked as a Bleeding debuff of 60% of the hit, which then ticks over time; Bleeding damage itself is applied normally. Applies Ooze on melee hits 50% of the time. Pull it off water, avoid the gas clouds, and cleanse Ooze.
- Rusted Fist: 22-44 damage and a ranged Cripple (4 turns). Non-deferred damage is banked as deferred damage and only kills when the banked total reaches its HP; it cannot be burst down instantly. Stay out of melee at low HP, keep applying damage, and let the bank finish it.
- Bright Fist: never melees; zaps with Light Beam (10-20 damage + Blindness at half duration) at any range including adjacent, with no cooldown. At half HP it teleports away randomly and applies long Blindness (1.5x duration) to the hero; on death it blinds for 3x duration. Kill it quickly or from behind cover, and keep a healing potion for the blind window.
- Dark Fist: same as Bright, but its bolt removes 50% of the Torch (Light buff) duration, and at half HP and on death it removes the Torch entirely and teleports away. Losing the Torch before phase 5 is dangerous; carry a spare and re-light it.

### Winning line and damage windows
- Before waking Yog: clear the floor, then destroy all 4 Demon Spawners with ranged attacks. This downgrades every future summon from Ripper/Eye/Scorpion to a one-hit Larva and is the best preparation step.
- Fight loop: when a fist spawns, pull it more than 4 tiles from Yog, then kill it with the right counter. Yog is invulnerable and keeps firing beams and summoning while any fist lives.
- Deathgaze safety: each turn, check the marked tiles; end every action on an unmarked tile. Pillars do NOT block Deathgaze (it passes through walls); they DO block fist ranged attacks (magic bolt stops at solid tiles). So use pillars to split fists, and move perpendicular to beams.
- Watch for root plus Deathgaze: a Soiled Fist root delays beam firing until you are free, which can pin you in the marked area. Keep Levitation or a cleansing potion for roots, or kill Soiled first.
- After each fist dies, Yog becomes vulnerable at the current threshold. Burst him to 700/400/100 to spawn the next fist, but be positioned away from the spawn and not cornered, because the new fist is pushed toward you.
- Phase 5 (below 100 HP, all fists dead): beams every 2 turns and summons every 3 turns, view distance 1 without a Torch. Finish with ranged attacks and remaining offensive consumables; keep the Torch lit and clear larvae with AOE.

### Typical deaths and mistakes
- Standing on a marked beam line while rooted or blind.
- Hitting a phase threshold while cornered or next to the spawn point; the new fist (or pair on Badder) plus beams overwhelms.
- Fighting Soiled Fist in high grass (damage cut to 1/6) instead of moving to stone or water.
- Letting Rotting Fist stand in water and regenerating 6 HP/turn, or breathing its Toxic Gas.
- Thinking Rusted Fist is bugged because its HP is not dropping fast: damage is deferred, and its 22-44 melee kills you while you wait.
- Letting Bright Fist blind you at half HP and then eating beams or melee; letting Dark Fist strip the Torch before phase 5.
- Ignoring Demon Spawners, so Rippers, Scorpions and Eyes spawn forever.

### Recommended preparation and items
- Ranged damage for Spawners, fists and Yog: Huntress bow, wands, thrown weapons, bombs. This fight punishes pure melee harder than any other.
- 1-2 Torches (a spare in case Dark Fist strips one); this is effectively mandatory on Badder Bosses.
- 3-4+ healing potions, Purity Potion (gas, Ooze, Burning), Potion of Levitation (Soiled Fist root and ground hazards), Potion of Shielding or Seed of Earthroot for burst windows, Potion of Haste/Seed of Swiftthistle for phase 5 and disengaging from fists.
- Cold or ranged tools for Burning Fist; single-target burst for Soiled/Bright/Dark; open ground and distance for Rotting/Rusted.
- Allies help as distractions and chip damage: Honey Pots, Dried Rose ghost. Avoid relying on stuns or sleep (Yog is a boss, fists are immune to Sleep).

### AI rules of thumb
- If any fist is alive, target the fist; if it is within 4 tiles of Yog, pull it or wait. Never target Yog.
- Every turn, leave the hero off all marked Deathgaze tiles; prefer moving perpendicular to the beam line.
- Never fight Soiled Fist on grass; move to stone or water. Use Levitation if rooted.
- Rotting Fist: keep it off water and stay out of gas; Rusted Fist: keep distance below 40% HP while letting deferred damage tick.
- Kill Bright/Dark Fist fast or from line-of-sight cover; keep a spare Torch for phase 5.
- Destroy all Demon Spawners before or early in the fight, and save AOE for Larvae clumps.

---

## Cross-boss summary table

| Boss | HP (normal / Badder) | Phase trigger | Invulnerability / shield | Top mistake | Best tools |
| --- | --- | --- | --- | --- | --- |
| Goo | 100 / 120 | HP <= 50% (enrage stats only) | None | Fighting on water, eating pumped hit | Ranged/thrown, dry ground, cleanse Ooze |
| Tengu | 200 / 250 | HP <= 50% (moves to arena); HP 0 ends | 25/31 damage cap per hit, teleports | Fire line, shocker tile, bomb radius | Ranged damage, cover, Swiftthistle |
| DM-300 | 300 / 400 | 200/100 HP (300/200/100 Badder) -> pylon + supercharge | Invulnerable while supercharged; pylon 50/80 HP soft cap | Hitting boss while supercharged, rockfall marks | Kill pylon, avoid shock line, ranged |
| Dwarf King | 300 / 450 | 50%/100 HP -> throne, Barrier 300/450; shield 0 -> phase 3 | Invulnerable in phase 2 except minion-death shield damage; deferred damage in phase 3 | Ignoring Warlocks/Monks, dumping on boss in phase 2 | AOE on waves, kill links, sustained damage |
| Yog-Dzewa | 1000 | 700/400/100 HP -> invulnerable, darkness, fist(s) spawn; all fists dead -> final phase | Invulnerable while any fist alive or phase 0; fists invulnerable within 4 of Yog | Soiled Fist in grass, beams with roots, ignoring spawners, losing Torch | Kill spawners first, fist counters, Torch, ranged |

---

## Source notes
- Official wiki: https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon and the boss pages (Goo, Tengu, DM-300, Dwarf King, Yog-Dzewa). Use for overview and item lists; numbers above are verified against source where the wiki is outdated.
- Source verification (v4.0.3): `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/mobs/{Goo,Tengu,DM300,Pylon,DwarfKing,YogDzewa,YogFist}.java`, `actors/buffs/{Barrier,LifeLink}.java`, `actors/Char.java`, `levels/PrisonBossLevel.java`, `levels/traps/TenguDartTrap.java`.
- Community: Steam guides "Grandmaster Score Chaser" (id 3482244202) and the achievements guide (id 3556704645); NamuWiki Shattered Pixel Dungeon monsters page. Version caveat: Stone of Aggression cannot target bosses from v4.0.0 onward, so older wiki tips suggesting it on Yog or the King are outdated; use it on minions only.
