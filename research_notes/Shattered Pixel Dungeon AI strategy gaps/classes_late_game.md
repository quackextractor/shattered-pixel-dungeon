# Shattered Pixel Dungeon: Class, Subclass, Talent, Armor Ability, and Late-Game Guidance

Research scope: official Shattered Pixel Dungeon wiki (Fandom, accessed 2027-01-02) plus community Reddit strategy. The wiki reflects current Shattered mechanics where pages are up to date, but some pages lag behind releases (notably the Paladin section on the Cleric page). Community advice spans several versions; treat it as consensus/experience, not patch-specific fact. Reddit threads are linked at the end.

Key source URLs:
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Warrior
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Mage
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Rogue
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Huntress
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Duelist
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Cleric
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Bosses
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Dungeon
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Enemies
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Food
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Potions
- https://pixeldungeon.fandom.com/wiki/Shattered_Pixel_Dungeon/Classes/Abilities
- https://pixeldungeon.fandom.com/wiki/Ankh
- https://pixeldungeon.fandom.com/wiki/Dew_vial
- https://shatteredpixel.com/blog/shattered-pixel-dungeon-v320.html
- https://shatteredpixel.com/blog/coming-soon-to-shattered-the-cleric.html

## Quick Reference: What to Pick

| Class | Best general subclass | Situational / alternative | Strongest armor ability | Core identity |
|---|---|---|---|---|
| Warrior | Gladiator | Berserker (upgraded gear, high-risk) | Heroic Leap (Endure situational, Shockwave niche) | Armor, shield, melee combo, leap mobility |
| Mage | Warlock (sustain, AI-safe) | Battlemage (staff of Lightning/Regrowth/Frost/Living Earth) | Elemental Blast or Wild Magic; Warp Beacon for utility | Wand/staff charge management, ranged damage |
| Rogue | Assassin (burst/execute) | Freerunner (thrown weapons, movement, evasion) | Smoke Bomb (escape); Shadow Clone strong with investment | Stealth, positioning, burst, escape |
| Huntress | Warden (survivability/utility) | Sniper (ranged DPS with thrown weapons) | Spirit Hawk (scout/distract); Spectral Blades with good melee weapon | Kiting, grass/seeds, consistent ranged damage |
| Duelist | Champion (flexible weapon pair) | Monk (low-tier gear, energy abilities) | Feint (defense); Elemental Strike with good enchant | Melee weapon abilities, stance/positioning |
| Cleric | Paladin (melee/tank, easiest) | Priest (ranged magic burst/support) | Trinity (utility); Ascended Form (shields/nuke) | Holy Tome spells, shielding, holy damage vs demons/undead |

General rules:
- Subclass is chosen after defeating Tengu on depth 10 via Tengu's mask. Armor ability is chosen after Dwarf King on depth 20 with Dwarf King's Crown. Cleric has two implemented armor abilities (Ascended Form, Trinity); Power of Many is unimplemented. Paladin is implemented despite stale wiki text on the Cleric page.
- Class armor abilities consume armor ability charges. Heroic Energy talent reduces ability charge cost by 12/23/32/40% depending on points (Huntress/Duelist get 13/24/34/43%).
- Offensive Cleric/Priest spells and wand/staff zaps are magic attacks: they bypass accuracy and armor but can be resisted or blocked by magic immunity. This makes them strong against high-armor enemies like Scorpios and Rusted Fist, but useless against magic-immune targets.
- Class resources to track for an AI policy: Warrior combo/rage/seal shield, Mage staff/wand charges, Rogue cloak charges/preparation/momentum, Huntress bow/seed cooldowns, Duelist weapon charges and Monk energy, Cleric tome charges and armor ability charges.

---

## 1. Warrior

### Unique mechanics
- Starts with the Broken Seal (affixed to cloth armor), worn shortsword, throwing stones, and a potion bandolier/velvet pouch. No strength penalty for thrown weapons.
- Broken Seal: generates 1 shielding every 30 turns; shield does not decay and is capped at armor tier + armor level (e.g., +1 tier-2 armor caps at 3). It can transfer one upgrade applied to armor while attached, and with Runic Transference can transfer glyphs too. Standard play: apply first Scroll of Upgrade to cloth armor while seal attached, then transfer it to a better armor later.
- Automatically identifies Scroll of Rage and Potion of Healing.

### Subclasses
**Gladiator (best general pick)**
- Builds combo on successful melee or thrown hits. Combo resets after 5 turns without a successful hit (extended by kills via Cleave).
- Combo moves (all cannot miss; each usable once per combo; Clobber and Parry do not reset combo):
  - 2 combo, Clobber: knocks enemy back 2 tiles, no damage, increments combo by 1.
  - 4 combo, Slam: bonus damage = combo x 20% of armor blocking power; resets combo.
  - 6 combo, Parry: blocks the next attack within 1 turn and retaliates; resets combo if nothing is parried.
  - 8 combo, Crush: combo x 25% of melee damage to primary target and half to all others in 7x7; resets combo.
  - 10 combo, Fury: attacks once per combo point at 60% damage each, triggering enchantments; resets combo.
- Why pick Gladiator: deterministic, armor-scaling, no dependency on being hit. It gives a consistent answer to Rippers, Fists, and tanky enemies through Slam/Crush/Fury. Build combo on weak enemies and carry it into the boss.
- Gladiator talents: Cleave (combo timer on kill becomes 30/45/60 turns), Lethal Defense (killing with a combo move reduces Broken Seal shield cooldown by 50/100/150 turns, potentially making shield immediately available), Enhanced Combo (at 7+ combo Clobber knocks 3 tiles, inflicts vertigo, can knock into pits; at 9+ Parry works on multiple attacks; allows leaping with Slam/Crush/Fury).
- Enhanced Combo is especially valuable late: knocking an enemy into a pit or chasm kills it, including Rippers near holes.

**Berserker (strong with heavily upgraded armor/weapon)**
- Gains rage from physical damage taken, including damage absorbed by armor. Rage fades after 2 turns without taking damage, losing 6.7% x (HP/maxHP)^2 per turn, so it fades slowly at low HP.
- Bonus physical damage equals 50% at 100% rage, scaled linearly by rage percentage. With Enraged Catalyst, enchantment/curse proc rate also scales to +45% at 100%.
- At 100%+ rage, can go Berserk: gains shielding equal to 2x Broken Seal max shield, scaling up to 6x at very low HP, plus 1% per rage point above 100 if Endless Rage is invested. Shielding decays 2.5% per turn, and Berserker does not lose rage while shielding lasts. After berserking, must recover: 100 turns normally, or 4/3/2 hero levels if Deathless Fury triggered. Cannot gain rage while recovering.
- Berserker talents: Endless Rage (max rage 116/133/150%), Deathless Fury (auto-berserk on lethal damage at 100% rage, cooldown 3/2/1 hero levels; takes priority over a blessed Ankh), Enraged Catalyst (+15/30/45% enchant proc at full rage).
- Why pick Berserker: highest raw melee scaling with strong armor and sustain; Deathless Fury is a second life. Riskier because it wants to be hit and is weak while recovering.

### Generic talents worth taking
- T1: Hearty Meal (eating food at <=33% HP heals 4/6 HP), Veteran's Intuition (identify weapons/armor faster), Provoked Anger (next physical attack after shield breaks +3/+5 dmg), Iron Will (+1/+2 max seal shield).
- T2: Iron Stomach (eat in 1 turn, 75%/100% damage resistance while eating), Liquid Willpower (drinking/throwing a potion gives 6.5%/10% max HP shielding, doubled for Scrolls/Potions of Strength/Experience and related alchemy), Runic Transference (transfer glyphs), Lethal Momentum (killing blow 67%/100% instantaneous), Improvised Projectiles (throw non-thrown item to blind 2/3 turns, 50-turn cooldown).
- T3: Hold Fast (wait: +1-2/2-4/3-6 armor and slows decay of combo/shield buffs), Strongman (+8/13/18% strength rounded down).
- T4: Heroic Energy.

### Armor abilities
- **Heroic Leap (35 charge)** - jumps to a target tile over enemies and hazards but not walls. Best default: engage or disengage, cross chasms/traps, jump to Demon Spawners, set up surprise attacks. Talents:
  - Body Slam: landing AoE 1-4 to 4-16 damage plus 25-100% of armor blocking power.
  - Impact Wave: knocks adjacent enemies back 2-5 tiles and 25-100% chance to make them vulnerable for 5 turns.
  - Double Jump: second leap within 5 turns costs 16-50% less.
- **Shockwave (35 charge)** - 5-tile 60-degree cone, 5-10 damage + 1-2 per strength above 10, cripples 5 turns. Talents: Expanding Wave (range/width), Striking Wave (trigger on-hit/enchantments), Shock Force (+20-80% damage, converts cripple to stun up to 100%). Good for hitting multiple enemies or crippling an Evil Eye/Scorpio at range.
- **Endure (50 charge)** - skip 3 turns taking half damage from all sources before armor; next melee hit within 10 turns gains bonus damage equal to 1/4 of damage endured. Adds 3 turns to combo timer. Talents: Sustained Retribution (spreads bonus across 2-5 hits), Shrug It Off (up to 80% DR), Even the Odds (+5-20% per nearby enemy). Niche: use against telegraphed big hits (Yog beams, Rusted Fist) when no escape.

### Combat loop, gear, and late game
- Normal fights: use Heroic Leap to control engagement, build combo on weak enemies with melee/thrown attacks, spend combo at 4 (Slam) for single-target armor-scaled damage, 8 (Crush) for groups, or 10 (Fury) for bosses/elites. Use Parry at 6 against telegraphed Ripper leaps or heavy enemies. Do not let combo lapse between fights; hold Cleave and kill fodder to preserve it.
- Gear: upgrade armor and keep strength requirement met; armor blocking power directly scales Gladiator Slam, Body Slam, and Broken Seal cap. Enchantments that scale with number of hits/armor are strong: Grim, Blazing, Corrupting, Elastic, Vampiric; glyphs like Stone, Entanglement, Flow, Obfuscation on armor. Rings: Might (wear heavy armor), Tenacity, Evasion, Arcana. Keep a throwing weapon for combo building.
- Demon Halls: Heroic Leap is a direct answer to Rippers (leap away/over chasms), reaching spawner rooms, and crossing gaps. Use Shockwave to cripple a Scorpio or Eye across a room. Against Spawners, single hits are capped at 20, so fast attacks/Gladiator Fury or multiple party sources beat one big hit. Against Rippers, save Parry/Slam for the leap landing and never stand adjacent to chasms when a Ripper telegraphs a leap.
- Yog: build combo on larvae during vulnerable phases; Crush/Fury on fists once lured out of Yog's shrine; Heroic Leap over beams/out of darkness; Endure only when beams are unavoidable or to absorb a fist hit. Gladiator Lethal Defense keeps the seal shield cycling. Berserker should enter the fight damaged enough to have rage, but not so low that a beam kills them before berserk triggers; remember Deathless Fury cooldown in hero levels.
- AI pitfalls: losing combo to walking/waiting; using Clobber as damage instead of a pit push/escape tool; ignoring the 5-turn combo timer; Berserker at 0 rage trying to tank; wasting Heroic Leap on short hops instead of preserving it for escapes; not transferring the seal upgrade.

---

## 2. Mage

### Unique mechanics
- Starts with the Mage's Staff (unique wand-and-melee item). The staff can be imbued with any identified wand. It charges almost twice as fast as an equal-level wand, has +1 extra charge (charges still cap at 10), and becomes that wand's effect.
- Imbue level rules: staff +0 takes the wand's level; if the staff has upgrades and its level is <= the wand's, the wand's level overwrites the staff and one staff upgrade carries over (+1); if the staff is higher level than the wand, the staff's level is kept and the wand's level is ignored.
- Replacing the imbued wand destroys the old wand and removes the staff enchantment unless Wand Preservation returns the old wand at +0 (once; at +2 once per hero level).
- Unimbued/any staff is treated as a tier-1 melee weapon (1-8 damage, +1/+2 scaling), so melee is weak without Battlemage bonuses.
- Automatically identifies Potion of Liquid Flame and Scroll of Upgrade.

### Generic talents
- T1: Empowering Meal (+2/+3 damage on next 3 wand zaps after eating), Scholar's Intuition (identify wands faster/on use), Lingering Magic (after a zap, next physical attack deals +1-2/+2), Backup Barrier (gain 3/5 shielding whenever spending the last charge in the staff).
- T2: Energizing Meal (eat in 1 turn; gain 5/8 turns of wand recharging), Inscribed Power (reading a scroll gives next 2/3 wand zaps +2 levels; doubled for Scrolls of Upgrade/Transmutation/Enchantment/Metamorphosis), Wand Preservation, Arcane Vision (zapping an enemy gives Mind Vision on them for 10/15 turns), Shield Battery (self-target a wand to convert remaining charges into shielding at 4%/6% max HP per charge).
- T3: Desperate Power (+1/+2/+3 levels to wands and staff when at their last charge), Ally Warp (swap places with an ally, 2-6 tile range).
- T4: Heroic Energy.

### Subclasses
**Warlock (safest and strongest for sustain/AI)**
- Instead of automatically consuming souls on kill, Warlock must Soul Mark targets by zapping them with a wand or staff. Any character zapped by an uncursed wand, friend or foe, can be marked. Wand of Corrosion can also mark characters adjacent to the target. Re-marking extends duration.
- Soul Mark chance by wand level: level 0-9 = 15%, 22%, 29%, 35%, 41%, 46%, 51%, 56%, 60%, 64%; level N = level + 10 turns duration. Spending multiple charges multiplies the level by charges spent for the chance calculation. Upgrades after +7 have diminishing returns.
- Attacking a marked enemy restores HP equal to 40% of physical damage dealt. Unless Soul Siphon is invested, only the Warlock's own attacks trigger this healing.
- Soul Mark is a major debuff, synergizing with Wand of Corruption.
- Warlock talents: Soul Siphon (other characters' melee triggers 13/27/40% of the healing), Soul Eater (soul mark gives 0.33/0.66/1 turn of satiety per damage and 10/20/30% chance to trigger on-eat effects when the marked enemy dies), Necromancer's Minions (13/27/40% chance to raise a corrupted wraith when a marked enemy dies).
- Why pick Warlock: turns damage into healing and satiety, reducing dependence on potions/rations. Best for long Demon Halls floors and AI policies that can reliably mark then attack. Soul Eater is a top talent for food pressure.

**Battlemage (strong with the right staff)**
- Imbuing a wand adds a melee proc to the staff; every 3 staff melee attacks restores 1 charge. The staff can also be enchanted independently, allowing two effects on hit.
- Imbue melee procs (chance in parentheses):
  - Magic Missile: restores 1/2 charge to other wands (guaranteed).
  - Prismatic Light: cripples target for level+1 turns (guaranteed).
  - Living Earth: gains rock armor equal to 25% of damage dealt, or heals the earthen guardian for 25% (guaranteed).
  - Corrosion: caustic ooze 20 turns (level+3 chance).
  - Corruption: amok 2 x (level+4) turns (level+4 chance).
  - Warding: heals all sentries on depth (higher sentries healed more; level+5 chance).
  - Transfusion: if target is charmed, gives 2+5 x level shielding and next ally-targeted zap costs no health (guaranteed).
  - Frost: removes chilled and freezes 10 turns (chance 9, scaling with chill duration).
  - Regrowth: standing on grass gives herbal healing = damage x ((level+2)/(2 x level+12)) (guaranteed).
  - Lightning: chance to charge self 10 turns (lightning immunity and arcs further).
  - Fireblast/Disintegration: work as Blazing/Projecting weapon enchants.
  - Blast Wave: consumes paralysis on target for bonus magic burst (short per-enemy cooldown).
- Battlemage talents: Empowered Strike (+16/33/50% damage on first staff melee after zapping, staff proc +50/100/150% power), Mystical Charge (staff hit gives 0.5/1/1.5 turns artifact recharge), Excess Charge (fully charged staff's next zap grants 0.67/1.33/2 shielding per staff level).
- Why pick Battlemage: high single-target hybrid damage and charge recycling, especially with staff of Lightning (stun/arc), Regrowth (grass healing), Frost (freeze), Living Earth (rock armor/guardian). Requires getting into melee and good staff level.

### Armor abilities
- **Elemental Blast (35 charge)** - circular blast radius 4, 10-20 base damage, effect depends on imbued wand. Talents: Blast Radius (5-8 tiles), Elemental Power (+25/50/75/100% damage), Reactive Barrier (2.5-10 shielding per affected character up to 5-8).
  - Effects: Magic Missile 50% dmg + 15 turns recharging; Prismatic Light 67% + reveals terrain + blinds 5 turns; Living Earth 50% + heals guardian per enemy; Corrosion 0% + 4 turns corrosion starting at 6 dmg; Corruption 0% + 5 turns amok; Warding heals sentries; Transfusion charms, heals allies, 100% damage to undead; Frost 100% freeze and extinguish fire; Regrowth roots + random grass; Lightning 100% stun 5 turns + electrifies water; Fireblast 100% opens doors + fire; Disintegration 100% pierces walls; Blast Wave 67% knocks enemies out of blast area.
- **Wild Magic (25 charge)** - randomly fires up to 4 equipped wands once each in one turn (staff excluded), each wand boosted +2 levels up to +3, costs half a charge per zap, max 2 zaps per wand. Talents: Wild Power (boost +2/+3 up to +4, +3/+3 up to +5, etc.), Fire Everything (fires 5-8 times, up to 3 zaps per wand), Conserved Magic (cost drops from 0.5 to 0.33/0.225/0.15/0.1 charge, chance to not spend a turn up to 100%).
- **Warp Beacon (35 charge)** - place a beacon in 1 turn; warp to it instantly. Cannot cross floors by default or enter locked/inaccessible rooms. Can teleport into enemies to push them aside. Talents: Telefrag (10-15 to 40-60 damage to occupied tile, self-damage 5-20), Remote Beacon (4-16 tile placement), Longrange Warp (cross floors at 150/117/83/50% cost).
- Rankings/usage: Elemental Blast is reliable damage/utility and uses the staff identity; Wild Magic is highest burst with 2+ good wands but random; Warp Beacon is a premium escape/reposition tool for Demon Halls and Yog.

### Combat loop, gear, and late game
- Warlock loop: zap a dangerous/high-HP enemy to mark it, then attack it in melee (or have allies attack with Soul Siphon) to heal. Refresh mark on new targets. Against single strong enemies, mark first, then burst. Save a wand charge for marking rather than dumping all charges. Use Warlock's major-debuff interaction with Corruption to turn enemies.
- Battlemage loop: zap with staff to proc, then staff melee bonus (Empowered Strike), attack 3 times to restore charge; back off when low. Use staff of Regrowth on grass, Frost to freeze and create distance, Lightning for stun chains. Avoid melee with Evil Eyes/Succubi unless killing them this turn.
- Gear: staff upgrades matter most; keep a second utility wand for marking/shield/recharge; Ring of Energy (artifact recharge), Ring of Arcana/Sharpshooting? Mage prefers Ring of Energy, Evasion, Tenacity, Might. Armor should support survival; Mage has low HP and no inherent defense. Artifacts: Horn of Plenty/Ethereal Chains/Chalice.
- Demon Halls: Warlock can sustain on marked Rippers/Succubi/Scorpios and even larvae, but mark must land before damage. Evil Eyes resist some wand damage, so use physical/other wands or avoid. Shield Battery and Backup Barrier convert spare wand charges to shielding before opening doors or descending. Warp Beacon can rescue from bad rooms. Save Scrolls of Upgrade to recharge staff and use Scrolls of Recharging per wiki Yog tips.
- Yog: Warlock marks Fists/Yog/larvae and attacks to heal; keep distance from beams, use Shield Battery. Battlemage can use staff-of-Lightning stun on Fists, but beware melee range of Bright/Dark/Rusted; Elemental Blast Lightning can stun all in radius, Fireblast clears vegetation around Soiled Fist, Frost freezes. Wild Magic is best saved for burst windows when Yog is vulnerable or a Fist is lured out, not when at low HP.
- AI pitfalls: re-imbuing a fully upgraded staff into a bad wand and losing the old wand; forgetting Wand Preservation; treating the staff as a melee weapon without Battlemage; Warlock attacking unmarked enemies and wondering why no heal; burning all charges and losing Backup Barrier/shield; using Wild Magic at low HP or into a room of enemies; Warp Beacon to unexplored/hazard tiles; not self-targeting Shield Battery.

---

## 3. Rogue

### Unique mechanics
- Starts with Cloak of Shadows (invisibility; initially 3 charges, capacity up to 10 and faster recharge as used/leveled). While active, spends 1 charge every 4 turns.
- Starts with Dagger (bonus damage vs unaware enemies) and Throwing Knives (also stronger vs unaware). Search radius is 5x5 instead of 3x3. Automatically identifies Potion of Invisibility and Scroll of Magic Mapping.
- Surprise attacks occur when attacking unaware/asleep enemies; invisibility enables repositioning and surprise strikes.

### Generic talents
- T1: Cached Rations (find 2/3 supply rations in chests over next floors; quick eat, +5 HP and +1 cloak charge), Thief's Intuition (ring identification/equip), Sucker Punch (+1-2/+2 bonus damage on first surprise attack), Protective Shadows (gain 1 shielding every other turn while cloak active up to 3, or every turn up to 5 at +2).
- T2: Mystical Meal (eat in 1 turn, supply rations instantly; 3/5 turns artifact recharge), Inscribed Stealth (reading any scroll gives 3/5 turns invisibility; doubled for Upgrade/Transmutation/Enchantment/Metamorphosis), Wide Search (7x7 circle/square), Silent Steps (do not wake sleeping enemies when >3 tiles away, or when not adjacent at +2).
- T3: Rogue's Foresight (75%/100% notice a floor has a secret room), Light Cloak (use unequipped cloak at 25/50/75% recharge speed), Enhanced Rings (+1 ring upgrade for 3/6/9 turns after using an artifact).
- T4: Heroic Energy.

### Subclasses
**Assassin**
- Builds preparation while invisible. At 1/3/5/9 turns invisible: bonus damage 10/20/35/50%, KO threshold 3/10/20/50%, rolls 1/1/2/3, blink distance 1/2/3/4. Max preparation at 9 turns (3 cloak charges).
- Prepared strike always blink-lands adjacent to target even with reach weapons. If damage reduces target below KO threshold, it dies instantly. Bosses/minibosses can be executed too, but threshold is 80% lower (e.g., 10% at max prep).
- Talents: Enhanced Lethality (KO threshold at each prep level increased to 4/13/27/67% at +1, 5/17/33/83% at +2, 6/20/40/100% at +3, from base 3/10/20/50%), Assassin's Reach (blink range up to 2/5/7/10 at +3), Bounty Hunter (bonus drop chance on prepared kills).
- Why pick Assassin: deletes high-value targets (Evil Eyes, Succubi, Scorpios, even Spawners/minibosses with prep), strong vs isolated enemies, and gives a controlled escape/strike pattern. Best with high single-hit weapons.

**Freerunner**
- Builds Momentum +1 per tile moved and loses it when not moving. At enough momentum can start Freerunning: 2x movement speed and bonus evasion based on level/armor. After Freerunning ends, Recover prevents momentum gain for a fixed duration; always start Freerunning at 10 momentum.
- Armor matters: evasion bonus scales with armor and excess strength; wearing no armor gives zero evasion bonus. Best evasion is high-level cloth armor (and excess STR).
- Talents: Evasive Armor (+1/2/3 evasion per excess armor STR while freerunning), Projectile Momentum (+50/100/150% accuracy and +15/30/45% thrown weapon damage while freerunning), Speedy Stealth (gain 2 momentum/turn while invisible; at +2 freerunning does not count down invisibly; at +3 2x speed while invisible regardless).
- Why pick Freerunner: kiting with thrown weapons, darts, and repeated hit-and-run; high skill ceiling. Less straightforward than Assassin for an AI unless the policy can manage movement and thrown inventory.

### Armor abilities
- **Smoke Bomb (35 charge)** - blink up to 8 tiles through hazards/enemies but not walls; enemies adjacent to old position are blinded 5 turns. Talents: Hasty Retreat (after blink gain 1-4 turns haste and invisibility), Body Replacement (leave decoy with 20-80 HP and 1-12 armor), Shadow Step (while invisible, use instantly, 16-50% cheaper, but no blind/other talent triggers). Best defensive/escape ability.
- **Shadow Clone (50 charge)** - summons a controllable clone: base 100 HP, no armor, 10-20 damage; directing it costs no charge. Talents: Shadow Blade (clone gains 8-30% of hero damage and 25-100% chance to use weapon enchant), Cloned Armor (12-48% hero armor and glyph chance), Perfect Copy (10-40% hero max HP and instant swap up to 1-4 tiles). Strong force multiplier/scout if talents invested.
- **Death Mark (25 charge)** - mark an enemy: takes +25% damage, mark lasts 5 turns, and marked enemy cannot die until mark expires (dies immediately at 0 HP then). Talents: Fear the Reaper (on reaching 0 HP, marked enemy becomes crippled/feared and nearby enemies too at high ranks), Deathly Durability (on death, Rogue gains shielding equal to 13-50% of the marked enemy's HP at marking time), Double Mark (second concurrent mark 30-75% cheaper). Good on bosses/elites for +25% damage; deadly synergy with high burst; watch the delay before the target actually dies.

### Combat loop, gear, and late game
- Normal: scout ahead with cloak/Magic Mapping; approach unaware enemies from behind, surprise attack, then cloak out. Assassin: cloak up to 9 turns, blink-execute priority target, use Smoke Bomb to escape. Freerunner: keep moving in circles/kite with thrown weapons, maintain momentum, use darts/shurikens at excess STR.
- Gear: Assassin wants high-tier/high-damage weapon (Grim/Assassin synergy, Vampiric for sustain), Ring of Assassination? (if present: Ring of Arcana/Sharpshooting) and evasion/tenacity; Freerunner wants thrown weapon stock, Ring of Sharpshooting/Furor/Haste, upgraded cloth/light armor with excess STR. Armor ability: Smoke Bomb default; Shadow Clone if lots of upgrades; Death Mark for boss burst.
- Demon Halls: Rogue's kit is escape-first. Cloak past Succubi/Eyes, Smoke Bomb out of beam lines and Ripper leaps, reach Spawners quickly. Assassin can execute Scorpios/Eyes after 9 turns of preparation; Shadow Clone and decoys can draw Eye beams and Ripper leaps. Death Mark on a Spawner/Fist gives +25% damage and delays its death 5 turns (careful: Rippers keep spawning during those 5 turns). Cloak can break Succubus charm? Charm prevents physical attacks; move away, use thrown items/wands/scrolls while charmed, or wait it out; killing Succubus ends charm. Evil Eyes have ranged beams; approaching under cloak still risks detection at close range.
- Yog: Assassin should use preparation on Fists (not while they are invulnerable near Yog) or on larvae only if needed; Death Mark on Yog/Fist adds 25% damage but keeps it alive for 5 turns; Smoke Bomb is a repeatable dodge for beams; Shadow Clone splits aggro and can attack Fists/larvae. Cloak to pick up safe positions and avoid beams; don't rely on invisibility during phase transitions with area attacks.
- AI pitfalls: walking around with cloak on and no plan, burning all cloak charges before the fight; Freerunner standing still (loses momentum) or wearing no/low armor; Assassin attacking without waiting to max prep; wasting execute on 100%-HP elites; Death Mark on a low-HP enemy that then stays alive to hit back for 5 turns; Smoke Bomb into chasm/hazard (blink path ignores hazards but destination must be safe); forgetting Charm blocks physical attacks.

---

## 4. Huntress

### Unique mechanics
- Starts with Spirit Bow, a limitless ranged attack from inventory (not equippable/holster). It scales automatically with hero level: +1 upgrade every 5 levels, max +6 at level 30; fractional levels add fractional damage. It cannot be upgraded with Scrolls of Upgrade but can be enchanted/cursed and benefits from Ring of Sharpshooting, Ring of Furor, and Ring of Arcana.
- Huntress does not trample tall grass; she furrows it and retains cover. Automatically identifies Potion of Mind Vision and Scroll of Lullaby.
- Has class passive access to thrown weapons and grass/seeds; good AI class for safe ranged damage.

### Generic talents
- T1: Nature's Bounty (4/6 berries hidden in tall grass in early dungeon), Survivalist's Intuition (identify equipment faster), Followup Strike (+2/+3 damage on next melee attack after bow/thrown hit on same enemy), Nature's Aid (2 armor barkskin for 4/6 turns when a plant is trampled in vision).
- T2: Invigorating Meal (eat in 1 turn; berries instant; 1/2 turns haste), Liquid Nature (drinking/throwing potion grows up to 4/6 grass tiles around and roots adjacent enemies 1/2 turns; doubled for Strength/Experience/Mastery/Divine Inspiration), Rejuvenating Steps (stepping on short grass/embers turns it into tall furrowed grass; 10/5 turn cooldown), Heightened Senses (Mind Vision on enemies within 2/3 tiles), Durable Projectiles (+33%/50% thrown weapon durability).
- T3: Point Blank (thrown weapon at melee range accuracy -30/-10/+10% instead of -50%), Seer Shot (shoot ground to reveal 3x3 area for 5/10/15 turns, 20-turn cooldown).
- T4: Heroic Energy (13/24/34/43% reduced cost).

### Subclasses
**Sniper**
- Spirit Bow and thrown weapons ignore armor when the target is not adjacent. After using a thrown weapon (other than the Spirit Bow), the next bow attack becomes a special based on bow augment:
  - Unaugmented: Snapshot, 0.6x damage, no time.
  - Speed augment: Volley, three hits at 0.5x each, takes 1 turn.
  - Damage augment: Sniper Shot, 1.2x x 1.125^distance (caps at 3), guaranteed hit, takes 2 turns.
- Talents: Farsight (+25/50/75% vision, works in darkness), Shared Enchantment (thrown weapons have 33/66/100% chance to use bow enchantment), Shared Upgrades (each level on thrown weapon adds +1 turn Sniper's Mark and +10/20/30% special attack damage).
- Why pick Sniper: best sustained single-target ranged damage and armor penetration if the policy keeps distance and uses thrown weapons to set up specials. Synergies: Shurikens, Boomerangs, Tomahawks, Tridents, Kunai, Tipped darts (Sleep/Blinding), Crossbow; rings Sharpshooting/Furor/Haste/Accuracy; enchants Elastic/Grim/Blazing/Unstable/Corrupting/Kinetic; wands Blast Wave/Prismatic Light/Lightning/Frost.

**Warden**
- Sees through grass. Planting a seed creates furrowed grass around the plant, allowing her to break line of sight. Trampled plants give stronger/beneficial effects:
  - Furrowed grass: barkskin level+5 decaying 1/turn.
  - Blindweed: 10 turns invisibility (stacks duration).
  - Mageroyal: +10 turns blob immunity (stacks).
  - Earthroot: 2 barkskin per 5 turns.
  - Fadeleaf: warps to exit of previous depth.
  - Firebloom: 15 turns fire imbue (fire immunity, 50% chance attacks apply burning).
  - Icecap: 15 turns frost imbue (chill/freeze immunity, attacks stack 2 turns chill).
  - Rotberry: 200 turns adrenaline surge (+1 STR) and drops itself, reusable.
  - Sorrowmoss: 15 turns toxic imbue (poison/toxic immunity, produces toxic gas that lingers after expiry: move away).
  - Starflower: +20 turns recharge (does not stack beyond 20), huge synergy with Wand of Regrowth.
  - Stormvine: 10 turns levitation instead of vertigo.
  - Sungrass: heals 1 HP/turn for as many turns as total HP (instead of herbal healing).
  - Swiftthistle: 5 turns time bubble + 5 turns haste.
- Talents: Durable Tips (tipped darts 2x/3x/4x durability), Barkskin (stepping grass gives 0-50/100/150% level barkskin fading per turn), Shielding Dew (dewdrops shield up to 20/40/60% max HP).
- Why pick Warden: grass/seeds give defense (barkskin), invisibility, healing, immunity, and utility; excellent sustain and safe clears. Wand of Regrowth + Warden is a well-known strong combo; Sandals of Nature synergy.

### Armor abilities
- **Spectral Blades (25 charge)** - ranged attack with equipped melee weapon; can miss, uses normal accuracy unless Projecting Blades; triggers melee weapon enchantments/effects. Talents: Fan of Blades (hits up to 1-4 extra targets in cone for 50%), Projecting Blades (+25-100% accuracy and pierces up to 2-8 solid tiles), Spirit Blades (30-100% chance to use Spirit Bow enchantment, triggers enchants 10% more at +4). Best if you have a strong enchanted melee weapon or need burst without approach.
- **Nature's Power (35 charge)** - 8 turns: 2x move speed, 33% faster bow attacks. Extra bow effects do not trigger when Sniper uses specials. Talents: Growing Power (attack/move speed up to 50%/200%), Nature's Wrath (8-33% chance shots trigger random harmful plant effect), Wild Momentum (kills with Spirit Bow extend duration by 1-4 turns up to 2-8 extra). Best burst/kiting tool around beams/fists.
- **Spirit Hawk (35 charge)** - summons hawk for 50 turns (10 HP, 0 armor, 50 accuracy/evasion, 5-10 damage, flying); direct it free; shares full vision; immune to area effects; only attacks when directed. Talents: Eagle Eye (vision 7-10 tiles, later mind vision), Go For the Eyes (attacks blind 2-5 turns and cripple at high ranks), Swift Spirit (speed up to 4 tiles and guaranteed dodges first 2-8 attacks). Best all-round: scouting Demon Spawner rooms, corridor vision, baiting Ripper leaps/Eye beams, finding stairs; very hard for enemies to kill.
- Community ranking: Spirit Hawk most valued for utility/scouting; Nature's Power for DPS kiting; Spectral Blades if melee weapon is strong.

### Combat loop, gear, and late game
- Normal: keep max distance; fire Spirit Bow, use thrown weapons to control (Sleep/Blinding darts, Bolas, Boomerangs), use grass/seeds for cover and Warden buffs. Sniper: throw a weapon first (not the bow), then follow with Snapshot/Volley/Sniper Shot; never let the target get adjacent (loses armor penetration). Warden: trample Starflower/blindweed/sungrass/swiftthistle as needed; plant seeds to create furrowed grass wall; use Wand of Regrowth for repeatable buffs.
- Gear: Sniper wants a stack of upgraded thrown weapons (Shurikens, Boomerangs, Tomahawks, Tridents, Kunai, darts), Ring of Sharpshooting/Furor/Haste; Warden wants Sandals of Nature, Wand of Regrowth, Ring of Arcana, seed stock, boots; both want strong grass/trap immunity and ranged damage. Keep a melee weapon as backup and for Spectral Blades.
- Demon Halls: Hawk scouts ahead and reveals Eyes/Scorpios/Spawner without triggering leaps; use Magic Mapping + Mind Vision + Hawk. Kill Spawner from range with bow/thrown; kite Rippers (they telegraph before leap) and Scorpios; Evil Eyes outrange with beams, so break LOS or use sentinel/Hawk bait. Huntress can farm safe healing from Warden Sungrass/berries and Shielding Dew. In halls with limited grass, seeds (blindweed, sungrass, swiftthistle, earthroot) are the resource; don't waste them early.
- Yog: Spirit Hawk is excellent for vision, baiting beams and scouting Fists; Sniper can do consistent ranged damage to Fists/Yog from outside melee range while avoiding beam lines; Nature's Power kites during final beam phase; Spectral Blades damages Fists from range if melee weapon is strong. Keep distance from Bright/Dark Fists and use pillars/LOS; watch for Ripper spawns if Spawners remain.
- AI pitfalls: standing adjacent to enemies (turns off Sniper armor pierce and Point Blank); not carrying/using thrown weapons for follow-up; hoarding seeds or forgetting Warden trample bonuses; standing in toxic gas from Sorrowmoss; using Fadeleaf without wanting to leave floor; ignoring Hawk scouting; wasting Nature's Power before reaching fight; low-HP panic without Swiftthistle/Fadeleaf.

---

## 5. Duelist

### Unique mechanics
- Melee specialist. Each equipped weapon provides a special ability determined by weapon type; all weapon abilities cost 1 charge, share a charge pool across equipped weapons, and recharge over time.
- Charge cap by hero level: levels 1-3 = 3; 4-6 = 4; 7-9 = 5; 10-12 = 6; 13-15 = 7; 16-18 = 8; 19-21 = 9; 22+ = 10. Full recharge times: 114/150/185/219/252/284/315/345 turns respectively (one charge at a time, 40 - (max-current) turns per charge).
- Starting Rapier ability Lunge: move 1 tile toward an enemy and attack for +50% damage, guaranteed hit.
- Weapon abilities are selected attack types (cannot miss) or buffs. Representative high-value abilities:
  - Rapier: Lunge, gap-closer +50% guaranteed hit.
  - Quarterstaff: Defensive Stance, triples evasion for a duration.
  - Scimitar: Sword Dance, +60% attack speed (2 attacks/turn) and +50% accuracy for a duration.
  - Shield-type: Guarding blocks/negates the next physical or magical attacks.
  - Flail: Spinning builds damage up to 3 spins and guarantees hit while spinning.
  - Crossbow: Charged Shot guarantees hit and applies knockback/bonus damage/7x7 dart effects.
  - Greatsword/other: Cleave (next Cleave costs no charge if enemy killed), Combo Strike (combo stacks boost damage), Heavy Blow, Sneak, Spike, Harvest, Lash, Pierce, Runic Slash, Retribution, Brawler's Stance with Ring of Force (unarmed-ring attacks, inherits weapon enchant, half recharge rate, bonus damage = hero level/2 rounded up).
- Unlock Duelist by equipping an identified tier-2 weapon with adequate strength.

### Generic talents
- T1: Strengthening Meal (+3 damage next 2/3 physical attacks after eating), Adventurer's Intuition, Patient Strike (+1-2/+2 damage after waiting before melee), Aggressive Barrier (3/5 shielding when using a weapon ability at <=50%/<60% HP).
- T2: Focused Meal (eat in 1 turn, regain 0.67/1 weapon charge), Liquid Agility (drinking/throwing potion gives 3x evasion and 3x accuracy on next melee for 5 turns; at +2 infinite evasion/accuracy), Weapon Recharging (1 primary weapon charge per 15/10 turns during wand/artifact recharge effects), Lethal Haste (weapon-ability kill gives 3/5 turns instant movement), Swift Equip (instant weapon swap once per 20 turns; twice per 30 at +2; quick-use unequipped weapon equips it when ready).
- T3: Precise Assault (after weapon ability, 2x/4x/infinite accuracy on next melee within 5 turns), Deadly Followup (thrown weapon hit gives +10/20/30% melee damage to that enemy for 5 turns).
- T4: Heroic Energy.

### Subclasses
**Champion (best general pick)**
- Can equip a secondary weapon and swap instantly; shares weapon charges; can use abilities of both weapons.
- Talents: Varied Charge (using 2 different weapon abilities regains 0.17/0.33/0.5 charge), Twin Upgrades (if weaker weapon is 2+/1+/same or lower tier than stronger, boosts weaker to stronger's upgrade level), Combined Lethality (attack with different weapon immediately after using an ability executes non-boss enemies below 13/27/40% HP).
- Why pick Champion: two ability sets for flexibility and burst; Twin Upgrades makes a low-tier utility weapon viable; Combined Lethality is strong execution. Example pairs: high-damage main + Rapier (gap close) or Quarterstaff (defense)/Shield (block); Ring of Force Brawler's Stance also works as backup damage.

**Monk**
- Builds energy by striking/killing (cap up to 15 at level 30; base +1 energy per kill, modified by talents). Abilities:
  - Flurry of Blows (1 energy): two instant strikes ignoring armor; no cooldown if Monk just attacked.
  - Focus (2 energy): spend a turn to parry the next physical attack within 30 turns.
  - Dash (3 energy): instant dash up to 3 tiles, over hazards but not enemies/walls.
  - Dragon Kick (4 energy): armor-ignoring damage, knocks target away, paralyzes per tile traveled.
  - Meditate (5 energy): focus 5 turns, clears most negative effects, then grants 8 turns wand/artifact recharge.
- Talents: Unencumbered Spirit (+50/75/100% energy per tier-3-or-lower / tier-2 / tier-1 equipment worn; at +3 free cloth armor and studded gloves), Monastic Vigor (empowered at 100/80/60% energy: Flurry applies weapon enchant; Focus instantaneous; Dash +3 range; Dragon Kick +50% damage and hits adjacent enemies; Meditate heals 20% missing HP and grants 80% damage resistance), Combined Energy (weapon ability + 4+/3+/2+ cost Monk ability within 5 turns regains 1 energy).
- Why pick Monk: powerful armor-ignoring, stun/knockback, mobility and self-cleanse/heal, especially with low-tier gear and the free cloth/gloves; very tanky once vigor is active. Higher skill ceiling and wants specific gear (don't wear heavy high-tier armor that reduces energy).

### Armor abilities
- **Feint (50 charge)** - dash to an adjacent tile leaving an afterimage; enemies that were attacking Duelist attack the afterimage instead; enemies that attack it become confused (cancel next action) and open to surprise attacks. Talents: Feigned Retreat (haste 2-8 turns), Expose Weakness (vulnerable 2-8 turns), Counter Ability (weapon ability within 3 turns costs 0.5/1/1.5 fewer charges). Best defensive/repositioning ability; strong combo starter with surprise attacks and ability cost refund.
- **Elemental Strike (25 charge)** - guaranteed-hit attack on an enemy or location; cone 3 tiles / 65 degrees; effect depends on primary weapon enchantment; base no-enchant = 6-12 magic damage. Enchanted examples: Blazing fire 8 turns; Blocking shielding per enemy; Blooming vegetation; Chilling slow; Kinetic 40% stored damage to other targets; Corrupting 5-25% corrupt; Elastic knockback 5; Grim 6-30% execute chance; Projecting 30% to others; Shocking electric ground 8 turns; Unstable random; Vampiric heal 2.5 HP per enemy; curses have chaotic effects. Talents: Elemental Reach (4-7 tiles, 75-105 degrees), Striking Force (+30-120% effect power), Direct Power (+30-120% enchant power on direct attack per enemy in range). Strong with Vampiric/Blocking/Grim/Corrupting/Elastic.
- **Challenge (35 charge)** - choose enemy within 5 tiles; target compelled to fight Duelist while all other enemies are frozen in time and invulnerable. Duel lasts 10 turns, until target dies, or until Duelist moves >5 tiles away. Bosses' minions are not frozen; allies are not frozen. Talents: Close the Gap (blink 2-5 tiles at start), Invigorating Victory (heal 5-20 + 30-75% of damage taken during duel if target dies before end), Elimination Match (next challenge within 3 turns costs 16-50% less). Excellent 1v1 isolation for Rippers/Succubi, but poor on bosses (minions active) and dangerous if the duel target is stronger than expected.

### Combat loop, gear, and late game
- Normal: open with a support/utility weapon ability (Defensive Stance/Sword Dance/Guard) or gap-closer, alternate ability + attacks, use Champion swap to chain abilities for Varied Charge/Combined Lethality. Use Feint to make a dangerous enemy waste its attack, then backstab/ability while vulnerable. Monk builds energy on weak enemies, then uses Dragon Kick to push enemies into pits/away from party and Meditate between fights for free recharge/cleanse.
- Gear: Champion wants two weapons with complementary abilities and at least one high upgrade; main damage weapon with enchant (Vampiric/Grim/Blazing/Corrupting/Shock?); utility slot shield/quarterstaff/rapier. Monk wants tier-1/2 gear, cloth/studded armor, and at least one good weapon with enchant; Ring of Force in Brawler's Stance is an option. Generic rings: Might (if heavy armor), Evasion, Tenacity, Furor, Sharpshooting? Duelist values accuracy, evasion, weapon recharge.
- Demon Halls: Feint is exceptional against Ripper leaps (afterimage eats leap and confuses) and Evil Eye beams (if timed so beam hits afterimage? verify: only works on enemy targeting Duelist when Feint used, so can redirect a telegraphed action if Duelist is the target). Challenge isolates Scorpio or Succubus/one Eye while rest of room freezes; don't challenge when other enemies (especially Succubi) are close and will be freed if target dies early? Frozen enemies unfreeze when duel ends. Elemental Strike with Elastic/Corrupting/Vampiric clears clumps and heals; Champion Combined Lethality executes weakened Rippers/Scorpios; Monk Dragon Kick knocks enemies into chasms and Dash crosses hazards.
- Yog: Feint dodges fists/beams and gives a free surprise attack window; Elemental Strike with Vampiric provides healing off multiple Fists/larvae, Elastic pushes Fists away from Duelist, Corrupting/Grim helps; don't Challenge Yog itself (minions not frozen and boss lasts >10 turns), but Challenge a dangerous Fist? Boss target exception unclear; minions of boss not frozen, so challenging a Fist while Yog beams continue could leave Duelist trapped in beams. Monk Dash/Dragon Kick to escape beam lines; Meditate clears Charmed/Blinded/Crippled/etc. and recharges wands/artifacts (but 5-turn channel dangerous under beams).
- AI pitfalls: never using weapon abilities (leaving charges capped); using Challenge at low HP or on bosses; Feint with no follow-up or before enemies commit attacks; equipping a second weapon without Twin Upgrades; Monk wearing heavy armor and starving energy; Lunge into groups; Dragon Kick knocking enemies away from allies' reach or into preferred positions; forgetting ability uses shared charges and leaving zero for defense.

---

## 6. Cleric

### Unique mechanics
- Starts with Holy Tome artifact; spells are cast from the tome (or a designated quick-cast spell). Tome starts with 3 charge cap and grows to 10 with use, and recharges faster as it levels (soft-capped by hero level).
- Most Cleric talents unlock or upgrade spells rather than passives. Offensive spells are magic attacks: bypass accuracy/armor, subject to magic resistance/immunity. Cleric cannot heal self with spells: healing spells cast on self convert to shielding (and excess ally healing also converts to barrier).
- Unlock by cleansing a cursed item. Automatically identifies Potion of Purity and Scroll of Remove Curse.
- Starting spells: Guiding Light (2-8 magic damage, illuminates target; next physical attack against illuminated enemy is guaranteed to hit) and Holy Weapon (+2 magic melee damage for 50 turns, overrides weapon enchantment), Holy Ward (+1 armor blocking for 50 turns, overrides armor glyph). Holy Weapon/Ward are great early but become useless once enchanted/glyphed gear is found (Paladin gets stronger versions).

### Generic talents
- T1: Satiated Spells (eating gives 3/5 shielding on next spell), Holy Intuition (identify curse on item, 3/2 charges), Searing Light (+3/+5 physical damage to illuminated enemies), Shield of Light (1 charge, instant, +2-4 armor against one target for 4/6 turns).
- T2: Enlightening Meal (eat in 1 turn, gain 0.67/1 tome charge), Recall Inscription (recast last runestone/scroll within 10/300 turns; costs 2 charge for runestone, 3 scroll, 4 exotic, 6 Transmutation, 8 Enchantment/Metamorphosis; cannot copy Scroll of Upgrade), Sunray (1 charge, 2-8/3-12 damage, blinds 4/6 turns; max damage to undead/demonic; a second cast on an already-Sunray-blinded target paralyzes instead; cannot blind the same target with Sunray twice), Divine Sense (2 charges, 8/12-tile Mind Vision for 50 turns), Bless (1 charge: self gets 4/6 turns Bless + 10/15 shield, ally gets 6/10 turns Bless + 10/15 healing; excess healing becomes barrier).
- T3: Cleanse (2 charges, instant, removes debuffs from self and nearby allies; +10/20/30 shield and 3/5 turns debuff immunity at +2/+3), Light Reading (use unequipped tome at 25/50/75% recharge speed).
- T4: Heroic Energy.

### Subclasses
**Paladin (best/easiest Cleric; wiki subclass prose is stale, mechanics verified from current community and patch notes)**
- Melee/tank subclass; Holy Weapon and Holy Ward are stronger and Smite scales with weapon enchantment. Patch v3.0.1 capped Paladin Holy Weapon/Ward at 100 turns; v3.2 made all Cleric spells extend Holy Weapon/Ward duration.
- Key spells/abilities (community-documented):
  - Lay on Hands: 1 charge, instant, grants 25-75 shielding to self (and heals/protects touched ally). Core defensive sustain; keep active before tough fights.
  - Smite: melee finisher with bonus magic damage scaling with weapon enchant/buffs; community reports one-shotting most ordinary enemies. Strong execute/priority-target killer.
  - Aura of Protection: 20-turn aura, damage reduction and strengthens Holy Ward; best when stacking DR (Ring of Tenacity, glyph of Stone) and for Chalice of Blood upgrade. Often skippable at 1 point unless using allies/Chalice.
  - Wall of Light: 1 tile thick, 7 tiles wide, lasts 20 turns; blocks ranged attacks and line of sight. Situational but useful vs Evil Eye beams.
- Typical point advice: max Lay on Hands, 1 point Wall of Light, 2 points Cleanse, Light Reading if using artifacts, skip/1 Aura of Protection, take Heroic Energy. Paladin is considered strongest/easiest Cleric build and excellent for Demon Halls/Yog because of shielding, Smite executes, and Holy Ward tanking.

**Priest (ranged magic/support)**
- Guiding Light is upgraded: first cast every 50 turns is free; illumination is consumed by wands/other characters/artifacts directly affecting the enemy for bonus magic damage equal to Priest's level. Radiance: 2 charges, stuns all visible enemies 3 turns and illuminates them; also makes Priest glow for 100 turns on dark floors.
- Subclass spells:
  - Holy Lance: 4 charges, 30-55 / 45-88 / 60-110 damage, max damage vs undead/demonic, 30-turn cooldown.
  - Hallowed Ground: 2 charges, 3x3 / 5x5 / 7x7 for 20 turns; initial heal 15 to allies (shield to Priest), roots enemies, spreads short grass; then heals 1/turn, cripples enemies, grows tall grass. Destroyed by fire.
  - Mnemonic Prayer: 1 charge, extends buffs/debuffs on one target by 3/4/5 turns (longer on allies for positive, enemies for negative); reapplies illumination; each instance once; cannot extend armor-ability buffs.
- Why pick Priest: highest ranged magic burst against demons/undead (Holy Lance max damage, Sunray) plus strong zone/heal/control (Hallowed Ground, Radiance). Great if you have offensive wands/artifacts to consume Guiding Light, or want safe backline damage. Lacks Paladin's front-line tankiness.

### Armor abilities
- **Trinity (utility; widely considered Cleric's best ability)**
  - Emulates identified equipment via three forms: Body (enchantment/glyph), Mind (wand/thrown), Spirit (ring/artifact). Using Trinity activates the chosen form at a charge cost (2 Body, 3 Mind, 4 Spirit). Most enchant/glyph/curse effects cost 25 charge to cast via Trinity once imbued; Grim, Vampiric, Corrupting, Antimagic, Thorns, Affection cost 50.
  - Body Form: gain chosen enchantment or glyph for 20/27/33/40 turns; works with any effect a real enchant/glyph would.
  - Mind Form: make one attack as if using chosen wand or thrown weapon at +3/4/5/6; triggers all effects. Only way to gain extra Rot Dart throws (25 charge).
  - Spirit Form: ring effect at +1/2/3/4 for 20 turns, or artifact effect at +4/6/8/10 turns. Artifact examples and charge costs: Dried Rose (50, wrapper/wraith 36-84 HP), Ethereal Chains (35), Alchemist's Toolkit (25, alchemy), Horn of Plenty (25, eat 90 satiety), Master Thieves' Armband (25), Sandals of Nature (25, trigger a plant), Talisman of Foresight (25), Timekeeper's Hourglass (25, 4/6/8/10 turns time bubble), Unstable Spellbook (25, 40/60/80/100% chance to choose exotic).
  - Community loves Trinity for extra Rot Darts, reusing wands/rings/artifacts, glyph of Stone/Entanglement, Ring of Energy synergy, and emergency tools. Requires setup: imbue forms before a fight, because switching forms costs actions/charges.
- **Ascended Form (50 charge)**
  - 10 turns: +2 attack range, 30 shielding, and spells cast while in form grant +10 shielding per tome charge spent. Form shielding does not decay but disappears when form ends; reuse ability to refresh duration.
  - Talents: Divine Intervention (while in form, shield self/allies up to 200/250/300/350 at 4 ranks), Judgement (3 tome charges, 10-20/25-50 magic damage to all visible enemies, +33% damage per spell cast since entering form or last Judgement), Flash (3-tile teleport for 2 tome charges, +1 charge per reuse in same form).
  - Usage: pop Ascended Form before a dangerous room/boss burst, stack shields with Lay on Hands/Bless, then cast Judgement after several spells for huge AoE; Flash repositions out of beams. Shielding is temporary, so don't enter form too early before a fight starts.
- **Power of Many**: unimplemented, not selectable.

### Combat loop, gear, and late game
- Generic/Paladin: buff Holy Weapon/Holy Ward before fights; cast Lay on Hands and Aura of Protection before taking damage; Smite to execute priority targets; Wall of Light to block Evil Eye beams/Scorpio darts/corridors; Cleanse charm/cripple/poison/blind and gain shield; Sunray demons/undead (max dmg) and blind/paralyze priority enemies; Guiding Light to guarantee hit on a dangerous evasive target.
- Priest: open with Guiding Light on a dangerous enemy, consume illumination with a wand/artifact/ally attack for bonus damage; Radiance to stun packs; Holy Lance on demons/undead/bosses; Hallowed Ground at chokepoints or under the party for healing/shielding/cripple; Mnemonic Prayer to lengthen debuffs (e.g., paralysis/blind on boss) or buffs.
- Gear: Cleric wants tome upgrades/charge (artifact recharge effects, Ring of Energy), good armor/weapon for Paladin (enchant + shield? weapon with Vampiric/Blazing/Lightning/Grim; armor blocking), offensive wands for Priest (to consume Guiding Light), rings of Energy/Tenacity/Evasion, artifacts (Chalice of Blood, Horn of Plenty, Ethereal Chains, Timekeeper's Hourglass) for Trinity targets. Heavy armor + shield-type weapon for Paladin; cloth/light armor + wands for Priest.
- Demon Halls: Paladin is top-tier here: Lay on Hands + Aura + Cleanse handles Succubus charm/crippling Scorpio darts/Ripper bleed; Wall of Light blocks Evil Eye/Scorpio shots; Smite kills Eyes/Scorpios/Rippers quickly; Holy Weapon/Ward extend with every spell. Cleanse removes charm (if applied) and grants immunity; use before/after entering rooms. Priest stays at range: Sunray/Holy Lance get max damage vs all Demon Halls enemies (all Demonic), Radiance stuns groups, Hallowed Ground creates a safe healing/shielding zone. Cleanse for blind from Bright Fist/Evil Eye.
- Yog: Paladin: pre-buff Holy Ward/Holy Weapon/Aura/Lay on Hands; Wall of Light blocks beams/lines? (beams may penetrate walls; use as LOS blocker for fists/ranged attacks), Smite Fists after luring out, Cleanse debuffs, Lay on Hands absorbs beams. Priest: Sunray/Holy Lance max damage vs demonic Yog/Fists, but Yog is immune to many magical effects (damage still applies if not immune; verify), Radiance stuns larvae/Fists, Hallowed Ground heals/shields/shields during phases; Mnemonic Prayer extends paralysis/other debuffs on Fists. Ascended Form: Divine Intervention + Judgement for huge shields/AoE; Trinity: prepare extra healing/rot darts/Timekeeper Hourglass/time stop, or wand burst for final phase.
- AI pitfalls: trying to self-heal with spells (only shields), wasting tome charges on Holy Weapon/Ward after gear already has enchant/glyph; Paladin not pre-buffing shielding before damage; using Smite when target not in execute range and then having no charges; Wall of Light trapping self or blocking own path; Cleanse after damage instead of before/instantly (it is instant, but must be cast before death); Trinity forms not prepared until mid-fight; Ascended Form ending right before a big hit; ignoring Guiding Light accuracy setup; Priest standing in melee with no armor.

---

## 7. Demon Halls (Depths 21-24) and Depth 25

### Region facts
- Demon Halls span depths 21-24, depth 25 is the Yog-Dzewa boss arena, depth 26 contains the Amulet of Yendor. Six floors total; no shop, no quest, no friendly NPCs. The final shop is on depth 20 (end of Dwarven Metropolis).
- Each of depths 21-24 has one special room with a Demon Spawner miniboss. Killing one always drops a Potion of Healing and reduces the final boss's summoned Rippers.
- Each floor: 8-9 standard rooms (14 on large floors), 2-3 special rooms (4 large), 3 hidden rooms across the region. Water frequency 15% (70% flooded floors), grass frequency 10% (65% grassy floors). Merged rooms can be split by chasms. Limited light/darkness: bring torches; Mind Vision/Clairvoyance/Magic Mapping are high value. Many traps; Magic Mapping helps reveal layout/traps and locate the Spawner room.
- Enemy cycle spawn table (excluding Spawners, per cycle): Floor 21 = 2 Succubi + 1 Evil Eye; Floor 22 = 1 Succubus + 1 Evil Eye; Floor 23 = 1 Succubus + 2 Evil Eyes + 1 Scorpio; Floor 24 = 1 Succubus + 2 Evil Eyes + 3 Scorpios. Every enemy has a ranged attack; Ripper Demons only come from Spawners.

### Demon Halls enemy table (current wiki stats)

| Enemy | HP | Armor | Dodge | Accuracy | Attack | Speed | Special / resistance | XP (cap) | Drops |
|---|---|---|---|---|---|---|---|---|---|
| Succubus | 80 | 10 | 25 | 40 | 15-25 melee | 1 | Charm on hit 1/3 (blocks physical attacks 3-7 turns; hero can still move, use wands/throwables/potions/scrolls; ends when Succubus dies). Resists Vampiric; immune Sleep. Teleports/blinks (can blink into chasms and die if positioned). | 12 (25) | Scroll of Lullaby 1/20 |
| Evil Eye | 100 | 10 | 20 | 30 | 14-20 ranged magic (triangular) | 1.6 turns/attack | Levitates (ignores chasms/traps, cannot be rooted). Beam penetrates/line, damages hero and enemies alike, ignores armor. Immune Terror; resists Wand of Disintegration, Grim, Vampiric. | 13 (27) | Dewdrop 50% |
| Scorpio | 95 | 16 | 24 | 36 | 20-32 ranged at range 10; Cripple 1/2 (2 turns) | 1 | Will not attack when hero is adjacent (1 tile); retreats instead; if it cannot retreat it does nothing. 1/30 chance Acidic Scorpio (corrosive retaliation when damaged). Resists Vampiric/Poisoned. | 14 (27) | Potion of Healing 1/8 or Mystery Meat 7/48 |
| Ripper Demon | Not listed in normal table; see below | - | - | - | Double-speed melee | 2 actions/turn | Only from Demon Spawner; leaps from >=3 tiles to adjacent tile, telegraphed (1 turn to dodge). Landing on target inflicts Bleeding = 75% of attack damage. Blocks/chasms: can leap onto chasm and die if no flying enemy there; cannot leap onto occupied tile (bounces adjacent). Separate enemy cap. | - | - |
| Demon Spawner | Miniboss; max 20 damage per hit | - | - | - | None | Immobile | Spawns one Ripper every 60/53.33/46.67/40 turns on depths 21/22/23/24; taking damage reduces cooldown; occupying all 8 adjacent tiles prevents spawning; pitfall trap kills instantly. | - | Always Potion of Healing |

Ripper Demon tactics:
- When a Rip-per telegraphs a leap (target tile marked), move off the landing tile; it has 1 turn of warning. Don't stand on the far side of a chasm or next to a pit edge when it leaps, and be aware it may target a chasm tile and die there.
- Rippers attack twice per turn, so trading blows in the open is bad, especially with Bleeding stacking/75% damage. Fight in doorways/corridors, blind/sleep/root them, knock them into chasms, or kill the Spawner so no more arrive.
- A sleeping enemy placed on the Spawner room exit can block Rippers from roaming the floor, but only until it wakes (damage/Scroll of Rage/Challenge, or a Ripper targets something outside). AI should not rely on this unless deliberately exploiting it.

Demon Spawner priority:
- Each Spawner killed removes one Ripper from Yog's summon pool: Yog's queue has 4 larvae; each surviving Spawner randomly replaces one larva with a Ripper. 0 Spawners killed = all Rippers, 4 killed = no Rippers. This is the single biggest reason to clear all four Spawner rooms (and each also gives a Healing Potion).
- Spawners cap damage per hit at 20 and have miniboss resistance, so many fast hits or heavy burst abilities are best; a pitfall trap kills them instantly. Surrounding all 8 adjacent tiles stops spawning; Stones of Flock/mirror image/decoy/sleeping mob can block. They are immobile and do not counterattack directly, but the room defenders and Rippers do.

Floor procedure that works for most classes:
1. Pre-halls (by end of depth 20 / start of 21): buy torches, Ankh(s), healing potions from final shop; craft elixirs; have at least 4 Scrolls of Magic Mapping and 4 Potions of Mind Vision if possible; keep 2-3 Ankhs? (at least one backup); carry invisibility/teleport/haste/levitation/purity, Scroll of Challenge, Earthen Armor, seeds (sungrass, earthroot, fadeleaf, blindweed, swiftthistle), and alchemy. Buy out torches from the Imp if available. Do not enter halls with most of your consumables hoarded for "later".
2. On arrival each floor: read Magic Mapping, drink Mind Vision, light a torch. Locate the Spawner room (red/orb room) and stairs. Mark dangerous clusters and traps. Use Clairvoyance/Divine Sense/Spirit Hawk/Seer Shot as class alternatives.
3. Route directly to the Spawner; fight only what blocks the path. Clear the Spawner room fast (block doors/adjacent tiles, burst it, use pitfall if near). Collect the guaranteed Healing Potion. Then decide: descend immediately if resources are low, or carefully loot high-value items/shops? (no shop; loot rooms) while avoiding unnecessary fights.
4. Do not chase Scorpios. Let them retreat; force them into doorways/chokepoints or walk adjacent where they refuse to attack; use roots/slows/Amok/Wand of Reach, or ignore them and move on. Their Cripple darts are dangerous when Rippers/Succubi are nearby.
5. Handle Evil Eyes with line-of-sight discipline: never fight in the open; step behind corners/doors before the beam fires; use sleep (Scroll of Lullaby + Mind Vision), Amok to turn them on other enemies, invisibility, or burn them down from range. Their beam hits other enemies too, so sometimes baited shots clear the room.
6. Handle Succubi at range or with Cleanse/immunity; if charmed, do not attempt melee; use wands/throwables/scrolls while repositioning until charm ends or the Succubus dies. Multiple Succubi in the open are a flee/control situation.
7. Rippers: stop the source (Spawner) first; otherwise kite/control them, dodge telegraphed leaps, use chokepoints and pit knockbacks.
8. Resource discipline: spend consumables to avoid HP loss; natural regeneration is negligible at this stage unless you have Chalice of Blood. Rest only behind a closed door or in cleared dead-end, and only if satiety allows. Aim to reach depth 25 with at least 2-4 healing potions, one Ankh backup, class defensive cooldowns available, and 1-2 offensive scrolls/elixirs.
9. Depth 25: once you move 1 tile away from the stairs, they seal. Prepare (eat to trigger talents, full shielding/buffs, summon allies if any, equip/imbue, plan consumables) before stepping off the stairs.

### Demon Halls healing and resource management (floors 21-25)
- Food: every non-boss floor has one guaranteed food prize (80% Ration of Food, 20% Pasty; 2 on large floors); no shop in halls. Hunger starts after 300 turns, starvation after 450 turns; starvation drains MaxHP/1000 per turn and stops natural regeneration. Satiety cap is 450, so eating above ~150 remaining wastes part of a 300-ration; Meat Pie gives 900 and avoids starvation for a long boss fight. Dark/limited vision and exploration can burn turns; move purposefully.
- Ration = 300 satiety; Pasty = 450; Meat Pie = 900; small ration = 150; cooked/frozen/stewed mystery meat = 150; cooked blandfruit = 450; dungeon berry = 100. Mystery meat is 80% harmful raw; freezing gives Frozen Carpaccio (safe, 80% beneficial buff: 20 turns invisibility, barkskin = 1/4 max HP decaying 1/turn, cleanse, or heal 1/4 max HP); cooking/burning gives Chargrilled Meat (safe); Phantom Meat gives full satiety plus all Carpaccio benefits.
- Potions of Healing are the main heal and are scarce in halls except from Spawners (guaranteed) and shops/drops (limited renewable sources). Use them at ~35-40% HP or before a lethal-looking fight, not at 80%.
- Ankh: available in every shop; price 500g at depth 6, +250g (+50% of base) each later shop. On death, resurrects in place, loses all gold and all unequipped items except Dew Vial, Lloyd's Beacon, Armor Kit, and Amulet; only one Ankh is consumed per death (drop a spare to preserve it); bosses reset, and if you die on depth 25 the boss is renamed Echo of Yog-Dzewa. Ankh can be intentionally used for starvation/poison death. Keep one Ankh for depth 25; remember it costs all gold.
- Dew Vial: stores up to 10 dewdrops; each stored dewdrop heals 10% of max HP when used? The current wiki states each dewdrop in the vial heals 10% of total health, and when full it automatically revives the hero to full HP upon a lethal hit. Collect dewdrops from grass and Evil Eyes (50% drop); Warden converts dewdrops into shielding (Shielding Dew).
- Chalice of Blood: natural regeneration is negligible at high levels without upgrading this artifact; upgrading costs HP (use shielding/DR/water/food to survive the bleed), but it is a top sustain pick. Sungrass seed heals 1 HP/turn for total HP turns, but breaks on damage; earthroot reduces physical damage. Warlock Soul Eater, Warrior Hearty Meal/Liquid Willpower, Rogue Cached Rations, Huntress berries/Shielding Dew, Duelist Focused Meal/Invigorated Victory, Cleric Lay on Hands/Bless/Cleanse are class-specific sustain engines.
- Elixirs for Yog: wiki-specific prep calls for 2x Elixir of Dragon's Blood and 2x Elixir of Toxic Essence (advanced alchemy), plus Potion of Earthen Armor + Scroll of Challenge (physical DR vs Rusted Fist/larvae), Elixir of Arcane Armor (magic DR vs Yog beams), Storm Clouds (soiled fist vegetation/anti-fire), Potion of Mind Vision (Bright/Dark Fist), Stone of Aggression final phase, Earthroot seed underfoot, Sungrass/Healing potions. Do not hoard these to the end; craft before descending.

---

## 8. Yog-Dzewa (Depth 25)

### Fight structure (current Bosses page)
- Yog-Dzewa is stationary with 3x300-HP phase segments plus a final 100-HP segment (1,000 total). Phase transitions occur at 700 HP, after Fist #1 dies, at 400 HP, after Fist #2 dies, at 100 HP, and after Fist #3 dies. At the start of even phases (2, 4, 6) Yog becomes invulnerable and summons a Fist; defeating the Fist ends the even phase and makes Yog vulnerable again.
- Deathgaze: after one turn of warning, fires a penetrating beam that deals 20-30 damage (30-50 with Badder Bosses) to all hero-aligned characters in the line. Beams do not harm Yog's allies. One beam initially; two once Yog is brought to 600 HP during phase 3; three once brought to 200 HP during phase 5. Beam cooldown decreases by phase: 10-15 turns (phase 1), 18-23 (2), 8-13 (3), 16-21 (4), 7-12 (5), 14-19 (6), 3 (7). Move out of the telegraphed line every time.
- Even-phase entry reduces player view distance by 1 ("the darkness pulls in closer"); a lit torch negates this.
- Each time Yog takes damage, a God's Larva spawns on a free tile around it (4-larva queue). Each Spawner left alive on depths 21-24 randomizes one larva into a Ripper Demon.
- Fists are invulnerable while near Yog (inside its "shrine") until lured away. Damage to Yog is divided by 4 while 2 Fists are alive and divided by 2 while 1 Fist is alive (slaying Fists halves the damage reduction sequentially).
- Fist order is randomized but always includes one tank (Rotting or Rusted), one environment (Burning or Soiled), and one ranged (Bright or Dark).

### Fists overview

| Fist | HP | Armor | Acc/Dodge | Damage | Key behavior / counters |
|---|---|---|---|---|---|
| Soiled Fist | 300 | 0-15 | 36/20 | 18-36 melee | Creates vegetation; gains damage resistance from nearby tall/furrowed vegetation; ranged earthen blast roots target. Immune Burning/Magical sleep. Burn/clear vegetation around it (Dragon's Blood or Storm Clouds) or lure onto bare/water terrain. |
| Rotting Fist | 300 | 0-15 | 36/20 | 18-36 melee | Living corruption: melee Caustic Ooze, ranged toxic gas, bleeds/deferred damage (further hits refresh bleed, don't stack), heals 4 HP/turn on water; immune Toxic gas/Magical sleep. Lure away from water, use Toxic Essence/Cleanse, wash ooze in water. |
| Burning Fist | 300 | 0-15 | 36/20 | 18-36 melee | Sets terrain ablaze and shoots fire blasts that spread flames; fire suppressed near water and evaporates water; immune Magical sleep/Frozen. Dragon's Blood gives fire immunity; Storm Clouds/Icy Touch help; fight near water or clear grass. |
| Rusted Fist | 300 | 0-15 | 36/20 | 22-44 melee | Living metal: huge melee, ranged Cripple, all damage deferred and increases as it is hit; Large, cannot enter tight passageways; immune Magical sleep. Kite through 1-tile corridors; apply Earthen Armor + Challenge physical DR; use magic/armor-ignoring damage since it has armor 0-15 (not much) but high melee. |
| Bright Fist | 300 | 0-15 | 36/20 | 18-36 melee; 10-20 light beam | Fires searing light beams every turn that blind; can flash to blind and escape; has no special abilities in melee. Close to melee immediately; use Mind Vision for blindness; don't fight at range. |
| Dark Fist | 300 | 0-15 | 36/20 | 18-36 melee; 10-20 dark bolt | Dark ranged bolts, weakens light, can darken the arena to escape; dangerous at range; close to melee, use Mind Vision/torch. |

### Recommended preparation and phase plan
Preparation (wiki + community):
- 2x Elixir of Dragon's Blood (Burning Fist fire immunity; burns vegetation around Soiled Fist), 2x Elixir of Toxic Essence (Rotting Fist poison immunity), 2x Potion of Earthen Armor + 2x Scroll of Challenge (combined physical DR vs Rusted Fist and larvae; Challenge also pulls attacks), Elixir of Arcane Armor inside Challenge radius (magic DR vs Yog beams if dodging is hard), Storm Clouds, Potion of Mind Vision (Bright/Dark Fist), Stone of Aggression (final phase; larvae attack Yog), Seeds of Earthroot/Sungrass, Healing potions, Purification/Cleanse, plus Badder Bosses extras: Scroll of Siren's Song/Dread vs larvae/Rippers, Scroll of Psionic Blast/Prismatic Image.
- Consumable priorities: eat to trigger class "on eat" talents (Mage/Warrior/Cleric/Duelist) and get satiety; apply class buffs/shields; keep an escape (teleport/invisibility/haste/Feint/Smoke Bomb/Heroic Leap) for emergencies.

Phase plan:
1. Odd phases (1, 3, 5, 7): Yog is vulnerable. Damage Yog when safe, while clearing larvae. Each damage instance spawns a larva, so avoid over-attacking with tiny hits if larvae will surround you; use AoE, knockback, or clear them before the next burst. If Yog is about to cross a phase threshold, be ready for invulnerability + Fist.
2. Even phases (2, 4, 6): Yog invulnerable. Lure the Fist out of the shrine; kill it while dodging beams and clearing larvae. Prioritize the Fist type by threat: Rusted/Rotting if low physical defense, Bright/Dark at range if Duelist/Huntress, Burning if no fire immunity, Soiled if in grass. Don't waste attacks on Yog while invulnerable or DR-reduced; don't let multiple Fists remain when phase changes.
3. Phase 7 (after third Fist): Yog has 100 HP and fires up to 3 beams on a short (3-turn) cooldown; larvae swarm. Stone of Aggression on Yog redirects larvae to attack it, usually killing it quickly while you dodge beams (community reports reducing potion use from 6+ to 0-2). Finish with burst/ranged attacks while prioritizing survival over greed.
4. Class-specific Yog notes:
   - Warrior: leap over beams, build combo on larvae, Crush/Fury Fists after luring; Endure emergency.
   - Mage: Warlock marks/heals on Fists/larvae, Shield Battery before bursts; Battlemage stuns with Lightning, Frost, Elemental Blast; Wild Magic burst windows.
   - Rogue: Death Mark for +25%, Smoke Bomb/Cloak dodge beams, Assassin prep on lured Fists, Shadow Clone split aggro.
   - Huntress: Spirit Hawk vision/distraction, Nature's Power kiting, Sniper specials on Fists from range; keep away from Fists.
   - Duelist: Feint dodge/confuse Fists, Elemental Strike (Vampiric/Elastic), Monk Dragon Kick/Dash/Meditate carefully, don't Challenge boss.
   - Cleric: Paladin pre-shields/Holy Ward/Aura/Lay on Hands/Smite Fists, Wall of Light; Priest Holy Lance/Sunray max vs demonic, Radiance stuns; Ascended Form shields + Judgement, Trinity prepared toys.
5. After Yog dies: collect loot, descend to depth 26, take Amulet of Yendor (ends the run/win). Ensure you are not standing in a beam/fire/larva at kill moment; clear remaining adds if needed.

---

## 9. AI Policy Pitfalls (Cross-Class Checklist)

### Class-specific failure modes to detect and penalize
- Warrior: letting combo expire between hits; not using combo moves at thresholds; Berserker tanking at low rage or during recovery; wasting Heroic Leap; not transferring the Broken Seal upgrade.
- Mage: losing old wand/staff levels on re-imbue; treating staff as a strong melee weapon without Battlemage; Warlock attacking unmarked targets; wasting last charge without Backup Barrier; Wild Magic with no follow-up/high risk; standing adjacent as a squishy caster.
- Rogue: no escape after surprise attack; Assassin striking without preparing; Death Mark on an enemy that then survives and hits for 5 turns; Freerunner standing still or wearing no/low armor; Smoke Bomb into hazards; cloak charge mismanagement.
- Huntress: letting enemies become adjacent (disables Sniper armor penetration); no thrown weapon for Sniper follow-up; ignoring Warden trample/seed buffs; wasting seeds/gas mechanics (Sorrowmoss lingering poison); Spirit Hawk unused; cornered without melee plan.
- Duelist: leaving weapon charges full/never using abilities; Challenge on a boss or at low HP; Feint without exploiting afterimage/confusion; Monk in heavy armor; Lunge into packs; Dragon Kick pushing enemies out of ally reach.
- Cleric: expecting self-heals from spells; wasting tome on obsolete Holy Weapon/Ward; Paladin without pre-shields; mis-timed Cleanse or Wall; Trinity not pre-imbued; Ascended Form ending before the big hit; no ranged answer as Paladin vs Eyes.

### Demon Halls / Yog policy rules
- Always map first, light up, and prioritize locating/killing Demon Spawners. Reward spawner kills heavily; reward reaching stairs after spawner kills.
- Do not reward full floor clears on 21-24 by default; reward resource efficiency (HP, potions, food, consumables conserved) except when clearing spawner.
- Reward dodging telegraphed attacks: step off Ripper leap target, step out of Evil Eye/Yog beam line, break LOS from Evil Eyes, don't stand adjacent to Succubus without a stun/kill plan.
- Model consumables explicitly: Magic Mapping, Mind Vision, Healing Potions, Ankh count, torches, Elixirs, Scroll of Challenge/Earthen Armor, Stone of Aggression, food/satiety, class resources (shield/rage/combo/staff charges/cloak/weapon/tome).
- Reserve anti-fire, anti-toxic, anti-magic/physical DR and Mind Vision for Yog; do not spend all Scrolls of Challenge/Earthen Armor on floors 21-24.
- Track Spawner count: with 4 alive, assume Ripper-heavy final; with 0, larvae only.
- Never step off depth 25 stairs at below safe HP without pre-buffing/eating/Ankh check.
- After phase transitions, remember Yog is invulnerable and Fists are invulnerable near the shrine: lure first, then damage.
- Avoid meleeing Bright/Dark/Rotted Fists without the right resistances; use class defenses, DR elixirs, and pillars/range.

---

## 10. Source Notes and Confidence

Official wiki (primary for numeric mechanics):
- Class pages: Warrior, Mage, Rogue, Huntress, Duelist, Cleric (all mechanics, talents, subclass rules, armor ability descriptions).
- Shattered Pixel Dungeon/Bosses: Yog-Dzewa abilities, phase thresholds/cooldowns, Fist stats and tips, God's Larva stats.
- Shattered Pixel Dungeon/Dungeon: Demon Halls room counts, floor spawn table, Spawner description.
- Shattered Pixel Dungeon/Enemies: Succubus, Evil Eye, Scorpio, Ripper Demon, Demon Spawner stats/mechanics.
- Shattered Pixel Dungeon/Food, Potions, Ankh, Dew vial: hunger/satiety/food values, healing sources, Ankh rules, Dew Vial.
- Shattered Pixel Dungeon/Classes/Abilities: Ascended Form, Trinity, armor ability details.
- Cleric page caveat: its Paladin section still says "hasn't been implemented yet," but Paladin exists in-game (v3.0 launch/v3.0.1 patch notes and community threads). Treat Paladin mechanics from community/patch notes as less official than wiki entries.
- Current enemy infobox values were checked against raw page revisions on 2027-01-02; older summaries may list slightly different numbers.

Community guidance (secondary, qualitative rankings):
- Warrior: Gladiator stronger/more consistent; Heroic Leap best; Berserker with upgraded gear; https://reddit.com/r/ShatteredPD/comments/1ufnks9/best_talents_for_warrior_berserker_and_gladiator ; https://reddit.com/r/ShatteredPD/comments/1jau490/should_i_take_berserker_or_gladiator ; https://reddit.com/r/ShatteredPD/comments/1icvkzf/is_berserker_or_gladiator_better
- Mage: Warlock vs Battlemage; Warlock sustain/Corruption; Battlemage high staff; armor abilities; https://reddit.com/r/ShatteredPD/comments/1p5kuo6/when_to_select_warlock ; https://reddit.com/r/ShatteredPD/comments/1w2kj1m/how_to_play_warlock ; https://reddit.com/r/ShatteredPD/comments/17gesah/should_i_go_warlock_or_battlemage ; https://reddit.com/r/PixelDungeon/comments/1mxdcnb/bm_or_warlock ; https://reddit.com/r/PixelDungeon/comments/eftzol/a_guide_to_shattered_pd_mage
- Rogue: Assassin/Freerunner advice; https://reddit.com/r/ShatteredPD/comments/1v0dr6g/best_talents_for_rouge_free_runner_assassin ; https://reddit.com/r/PixelDungeon/comments/1rzm569/freerunnerassasin_guide ; https://reddit.com/r/PixelDungeon/comments/v12wyr/guide_to_rogue_in_shattered_pixel_dungeon ; https://reddit.com/r/ShatteredPD/comments/1kj72ij/freerunner_or_assassin
- Huntress: Warden/Sniper and gear tips; https://reddit.com/r/PixelDungeon/comments/1she5ad/im_looking_for_some_huntress_tips_and_tricks_can ; https://reddit.com/r/ShatteredPD/comments/1j4ev8f/huntress_noob_here_got_6_sou_how_do_i_spend_them ; https://reddit.com/r/ShatteredPD/comments/1qpzd1f/running_a_huntress_and_gear_is_leaning_towards ; https://reddit.com/r/ShatteredPD/comments/1mmkqd3/how_do_yall_choose_huntress_subclasses
- Duelist: subclass/tips; https://reddit.com/r/ShatteredPD/comments/1jjywew/duelest_tips ; https://reddit.com/r/ShatteredPD/comments/1j3di5m/tips_for_duelist ; https://reddit.com/r/PixelDungeon/comments/1spvsr6/any_general_tips_for_duelist ; https://reddit.com/r/PixelDungeon/comments/144o117/duelist_rogue ; https://reddit.com/r/PixelDungeon/comments/13yf7w6/shattered_pixel_dungeon_v210
- Cleric/Paladin: https://reddit.com/r/PixelDungeon/comments/1ipuiux/tips_for_cleric ; https://lemmy.world/post/25463622 ; https://reddit.com/r/ShatteredPD/comments/1k24pl0/best_cleric_equipment ; https://reddit.com/r/PixelDungeon/comments/1spcoac/new_player_looking_for_cleric_advice ; https://reddit.com/r/ShatteredPD/comments/1oz6ogp/what_armor_ability_to_pick_with_paladin ; https://reddit.com/r/PixelDungeon/comments/1sxb8n4/what_talentssubclass_you_pick_with_cleric ; https://reddit.com/r/PixelDungeon/comments/1p1lkco/how_to_play_as_a_paladin
- Armor ability rankings: https://reddit.com/r/ShatteredPD/comments/14m5p8h/how_would_you_rank_the_hero_armor_abilities ; https://reddit.com/r/ShatteredPD/comments/1gfi135/armour_skilltalents ; https://reddit.com/r/ShatteredPD/comments/1sm03uy/what_crown_skill_should_i_choose_now_including
- Demon Halls/Yog strategy: https://reddit.com/r/PixelDungeon/comments/kuzk8z/shattered_pixel_dungeon_tips_mage_guide_091b ; https://reddit.com/r/PixelDungeon/comments/1eut9d0/anyone_want_to_give_me_pro_tips ; https://reddit.com/r/ShatteredPD/comments/13he90o/tips_for_floor_20 ; https://reddit.com/r/ShatteredPD/comments/15wunkr/should_i_just_run_straight_through_the_last_4 ; https://reddit.com/r/ShatteredPD/comments/1mq35rq/tips_on_how_to_survive_the_final_region ; https://reddit.com/r/PixelDungeon/comments/p1o6si/how_to_defeat_the_final_boss_in_shattered_pixel ; https://reddit.com/r/ShatteredPD/comments/1kf7wej/i_did_it ; https://reddit.com/r/ShatteredPD/comments/1hq1w8l/tips_for_demon_slayer ; https://reddit.com/r/ShatteredPD/comments/162pwf2/all_classes_yog_dzewa ; https://reddit.com/r/ShatteredPD/comments/1ji6jm3/class_relatedgeneral_tips

Confidence notes:
- Exact class/talent/ability mechanics: high confidence from wiki pages (some values are rounded/conditional and should be checked against game source for a specific version).
- Subclass rankings: medium confidence; community consensus, skill-dependent, and shifts with patches. Warlock over Battlemage, Gladiator over Berserker, Paladin over Priest, Champion over Monk, Warden/Sniper close, Assassin vs Freerunner skill-dependent.
- Paladin exact spell numbers: lower confidence (wiki stale), verified qualitatively via community and patch notes.
- Enemy stats and Yog structure: high confidence from current wiki revisions checked 2027-01-02; effects like Succubus blink-into-chasm and Demon Spawner blocking are wiki-noted tricks.
