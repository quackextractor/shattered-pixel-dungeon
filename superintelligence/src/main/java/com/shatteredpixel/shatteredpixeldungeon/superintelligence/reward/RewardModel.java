package com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
public class RewardModel {
	private final EnvConfig config;
	private final RewardLedger ledger;
	private final Curriculum curriculum;
	private int prevExp;
	private int prevHp, prevMaxHp, prevLevel, prevGold, prevStrength, prevDepth, prevBranch;
	private float prevItemValue;
	private int prevIdentified;
	private int prevCursedEquipped;
	private int prevCarried;
	private int prevCursedCarried;
	private int prevEquippedOverStrength;
	private int prevDebuffCount;
	private int prevKills;
	private int prevCrafted;
	private int prevSneaks;
	private int prevTalentsSpent;
	private float prevHunger;
	private int prevMeals;
	private float prevEngineTime;
	private boolean snapshotValid = false;
	private final java.util.Map< com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob, Integer > bossLowest = new java.util.IdentityHashMap<>();
	private com.shatteredpixel.shatteredpixeldungeon.levels.Level prevLevelMap;
	private final int[] prevLoot = new int[ LOOT_KINDS ];
	private final int[] prevHeapLoot = new int[ LOOT_KINDS ];
	private int summaryCarried, summaryIdentified, summaryCursed;
	private int deepestPaid = 0;
	private boolean lastStepAdvancedClock = true;
	private final java.util.Map<Integer, java.util.BitSet> stoodOn = new java.util.HashMap<>();

	public static final class State {
		RewardLedger.State ledger;
		int prevExp, prevHp, prevMaxHp, prevLevel, prevGold, prevStrength, prevDepth, prevBranch;
		float prevItemValue, prevHunger, prevEngineTime;
		int prevIdentified, prevCursedEquipped, prevCarried, prevCursedCarried;
		int prevEquippedOverStrength, prevDebuffCount, prevKills, prevCrafted, prevSneaks;
		int prevTalentsSpent, prevMeals, summaryCarried, summaryIdentified, summaryCursed;
		int deepestPaid, prevHeroPos;
		boolean snapshotValid, lastStepAdvancedClock, prevLevelIsCurrent;
		int[] prevLoot, prevHeapLoot, lootNow, heapNow;
		String[] bossClasses;
		int[] bossPositions, bossValues;
		java.util.Map<Integer, java.util.BitSet> stoodOn;
		int curriculumDeepest;
		float curriculumScale;
	}

	public State snapshotState(){
		State s = new State();
		s.ledger = ledger.snapshot();
		s.prevExp = prevExp;
		s.prevHp = prevHp;
		s.prevMaxHp = prevMaxHp;
		s.prevLevel = prevLevel;
		s.prevGold = prevGold;
		s.prevStrength = prevStrength;
		s.prevDepth = prevDepth;
		s.prevBranch = prevBranch;
		s.prevItemValue = prevItemValue;
		s.prevIdentified = prevIdentified;
		s.prevCursedEquipped = prevCursedEquipped;
		s.prevCarried = prevCarried;
		s.prevCursedCarried = prevCursedCarried;
		s.prevEquippedOverStrength = prevEquippedOverStrength;
		s.prevDebuffCount = prevDebuffCount;
		s.prevKills = prevKills;
		s.prevCrafted = prevCrafted;
		s.prevSneaks = prevSneaks;
		s.prevTalentsSpent = prevTalentsSpent;
		s.prevHunger = prevHunger;
		s.prevMeals = prevMeals;
		s.prevEngineTime = prevEngineTime;
		s.snapshotValid = snapshotValid;
		s.prevLevelIsCurrent = prevLevelMap == Dungeon.level;
		s.prevLoot = prevLoot.clone();
		s.prevHeapLoot = prevHeapLoot.clone();
		s.lootNow = lootNow.clone();
		s.heapNow = heapNow.clone();
		s.summaryCarried = summaryCarried;
		s.summaryIdentified = summaryIdentified;
		s.summaryCursed = summaryCursed;
		s.deepestPaid = deepestPaid;
		s.lastStepAdvancedClock = lastStepAdvancedClock;
		s.prevHeroPos = prevHeroPos;
		s.bossClasses = new String[ bossLowest.size() ];
		s.bossPositions = new int[ bossLowest.size() ];
		s.bossValues = new int[ bossLowest.size() ];
		int i = 0;
		for (java.util.Map.Entry<com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob, Integer> entry : bossLowest.entrySet()){
			s.bossClasses[ i ] = entry.getKey().getClass().getName();
			s.bossPositions[ i ] = entry.getKey().pos;
			s.bossValues[ i ] = entry.getValue();
			i++;
		}
		s.stoodOn = new java.util.HashMap<>();
		for (java.util.Map.Entry<Integer, java.util.BitSet> entry : stoodOn.entrySet()){
			s.stoodOn.put( entry.getKey(), (java.util.BitSet) entry.getValue().clone() );
		}
		s.curriculumDeepest = curriculum.deepestSeen();
		s.curriculumScale = curriculum.shapingScale();
		return s;
	}

	public void restoreState( State s ){
		ledger.restore( s.ledger );
		prevExp = s.prevExp;
		prevHp = s.prevHp;
		prevMaxHp = s.prevMaxHp;
		prevLevel = s.prevLevel;
		prevGold = s.prevGold;
		prevStrength = s.prevStrength;
		prevDepth = s.prevDepth;
		prevBranch = s.prevBranch;
		prevItemValue = s.prevItemValue;
		prevIdentified = s.prevIdentified;
		prevCursedEquipped = s.prevCursedEquipped;
		prevCarried = s.prevCarried;
		prevCursedCarried = s.prevCursedCarried;
		prevEquippedOverStrength = s.prevEquippedOverStrength;
		prevDebuffCount = s.prevDebuffCount;
		prevKills = s.prevKills;
		prevCrafted = s.prevCrafted;
		prevSneaks = s.prevSneaks;
		prevTalentsSpent = s.prevTalentsSpent;
		prevHunger = s.prevHunger;
		prevMeals = s.prevMeals;
		prevEngineTime = s.prevEngineTime;
		snapshotValid = s.snapshotValid;
		prevLevelMap = s.prevLevelIsCurrent ? Dungeon.level : null;
		System.arraycopy( s.prevLoot, 0, prevLoot, 0, prevLoot.length );
		System.arraycopy( s.prevHeapLoot, 0, prevHeapLoot, 0, prevHeapLoot.length );
		System.arraycopy( s.lootNow, 0, lootNow, 0, lootNow.length );
		System.arraycopy( s.heapNow, 0, heapNow, 0, heapNow.length );
		summaryCarried = s.summaryCarried;
		summaryIdentified = s.summaryIdentified;
		summaryCursed = s.summaryCursed;
		deepestPaid = s.deepestPaid;
		lastStepAdvancedClock = s.lastStepAdvancedClock;
		prevHeroPos = s.prevHeroPos;
		bossLowest.clear();
		if (Dungeon.level != null){
			for (int i = 0; i < s.bossClasses.length; i++){
				for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob : Dungeon.level.mobs){
					if (mob.pos == s.bossPositions[ i ] && mob.getClass().getName().equals( s.bossClasses[ i ] )){
						bossLowest.put( mob, s.bossValues[ i ] );
						break;
					}
				}
			}
		}
		stoodOn.clear();
		for (java.util.Map.Entry<Integer, java.util.BitSet> entry : s.stoodOn.entrySet()){
			stoodOn.put( entry.getKey(), (java.util.BitSet) entry.getValue().clone() );
		}
		curriculum.restoreState( s.curriculumDeepest, s.curriculumScale );
		stairPotential.reset();
	}

	public RewardModel( EnvConfig config, RewardLedger ledger, Curriculum curriculum ){
		this.config = config;
		this.ledger = ledger;
		this.curriculum = curriculum;
	}
	public void resetSnapshot(){
		snapshotValid = false;
		bossLowest.clear();
		deepestPaid = 0;
		stoodOn.clear();
		stairPotential.reset();
	}
	public StairPotential stairPotential(){
		return stairPotential;
	}
	public RewardLedger ledger(){
		return ledger;
	}
	public Curriculum curriculum(){
		return curriculum;
	}
	public boolean lastStepAdvancedClock(){
		return lastStepAdvancedClock;
	}
	public double step( int newlyExplored, boolean tookAction ){
		return step( newlyExplored, tookAction, false );
	}
	public double step( int newlyExplored, boolean tookAction, boolean menuNoop ){
		Hero hero = Dungeon.hero;
		if (hero == null || !snapshotValid){
			snapshot();
			ledger.add( RewardTerm.TURN_COST, -config.turnCost, false );
			return ledger.flushTurn();
		}
		int depth = Dungeon.depth;
		int branch = Dungeon.branch;
		if (depth != prevDepth || branch != prevBranch){
			if (depth > prevDepth && depth > deepestPaid){
				deepestPaid = depth;
				ledger.add( RewardTerm.DEPTH_ADVANCE, config.depthReward, false );
				if (prevLevelMap != null){
					ledger.add( RewardTerm.FLOOR_EXPLORED, config.floorExploredReward * com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel.explored( prevLevelMap ), false );
				}
			} else {
				ledger.add( RewardTerm.DEPTH_ADVANCE, 0, false );
			}
		}
		int healed = hero.HP - prevHp - Math.max( 0, hero.HT - prevMaxHp );
		if (healed > 0){
			ledger.add( RewardTerm.MAX_HP_GAIN,
					config.maxHpReward * Math.min( healed, config.maxHpGainCap ), false );
		} else if (hero.HP < prevHp){
			ledger.add( RewardTerm.DAMAGE_TAKEN,
					-config.damagePenalty * (prevHp - hero.HP), false );
		}
		if (hero.HT > prevMaxHp){
			ledger.add( RewardTerm.MAX_HP_GAIN,
					config.maxHpReward * 5f * (hero.HT - prevMaxHp), false );
		}
		if (hero.lvl > prevLevel){
			ledger.add( RewardTerm.LEVEL_UP, config.levelUpReward * (hero.lvl - prevLevel), false );
		}
		int talents = talentsSpent();
		if (talents > prevTalentsSpent){
			ledger.add( RewardTerm.TALENT_UPGRADE,
					config.talentReward * (talents - prevTalentsSpent), false );
		}
		int strength = hero.STR();
		if (strength > prevStrength){
			ledger.add( RewardTerm.STRENGTH_GAIN, config.strengthGainReward * (strength - prevStrength), false );
		}
		int gold = Dungeon.gold;
		if (gold > prevGold){
			ledger.add( RewardTerm.GOLD_GAIN, config.goldReward * (gold - prevGold), false );
			ledger.countGold( gold - prevGold );
		} else if (gold < prevGold){
			ledger.add( RewardTerm.GOLD_LOST, -config.goldReward * config.goldLostFactor * (prevGold - gold), false );
		}
		float invValue = summarizeInventory( hero, lootNow );
		float carried = invValue + lootChange( hero );
		if (carried > prevItemValue){
			ledger.add( RewardTerm.ITEM_PICKUP, carried - prevItemValue, false );
		} else if (carried < prevItemValue){
			ledger.add( RewardTerm.ITEM_DROPPED, carried - prevItemValue, false );
		}
		int stillCarried = summaryCarried;
		int identified = summaryIdentified;
		if (identified > prevIdentified && stillCarried == prevCarried){
			ledger.add( RewardTerm.IDENTIFIED, config.identifiedReward * (identified - prevIdentified), false );
		}
		int debuffs = countDebuffs();
		if (debuffs < prevDebuffCount){
			ledger.add( RewardTerm.CURED_DEBUFF, config.curedDebuffReward * (prevDebuffCount - debuffs), false );
		}
		int kills = kills();
		if (kills > prevKills && (hero.exp != prevExp || hero.lvl != prevLevel)){
			int n = kills - prevKills;
			ledger.add( RewardTerm.KILL, config.killReward * n, false );
			ledger.countKill();
		}
		payBossDamage();
		int sneaks = sneaks();
		if (sneaks > prevSneaks){
			ledger.add( RewardTerm.SNEAK_ATTACK,
					config.sneakAttackReward * (sneaks - prevSneaks), false );
		}
		int cursedEquipped = countCursedEquipped();
		if (cursedEquipped > prevCursedEquipped){
			ledger.add( RewardTerm.CURSE_EQUIPPED, config.curseEquippedPenalty * (cursedEquipped - prevCursedEquipped), false );
		}
		int cursedCarried = summaryCursed;
		if (cursedCarried < prevCursedCarried && stillCarried == prevCarried){
			ledger.add( RewardTerm.CURSE_REMOVED,
					config.curseRemovedReward * (prevCursedCarried - cursedCarried), false );
		}
		int overStrong = countEquippedOverStrength( strength );
		if (overStrong > prevEquippedOverStrength){
			ledger.add( RewardTerm.EQUIP_TOO_STRONG,
					config.equipTooStrongPenalty * (overStrong - prevEquippedOverStrength), false );
		}
		int crafted = Statistics.itemsCrafted;
		if (crafted > prevCrafted ){
			ledger.add( RewardTerm.CRAFTED,
					config.craftReward * (crafted - prevCrafted), false );
		}
		if (menuNoop ){
			ledger.add( RewardTerm.MENU_NOOP, config.menuNoopPenalty, false );
		}
		int meals = Statistics.foodEaten;
		if (meals > prevMeals && prevHunger < Hunger.HUNGRY){
			ledger.add( RewardTerm.EATEN_EARLY, config.eatenEarlyPenalty * (Hunger.HUNGRY - prevHunger), false );
		}
		java.util.BitSet floor = stoodOn.computeIfAbsent( depth * 64 + branch, k -> new java.util.BitSet() );
		if (!floor.get( hero.pos )){
			floor.set( hero.pos );
			ledger.add( RewardTerm.VISIT, config.visitReward, false );
		}
		if (newlyExplored > 0){
			ledger.add( RewardTerm.EXPLORE, config.exploreReward * newlyExplored, false );
		}
		float spent = engineTurnsSpent( depth );
		lastStepAdvancedClock = depth != prevDepth || spent > 0f;
		if (lastStepAdvancedClock){
			ledger.add( RewardTerm.TURN_COST, -config.turnCost * Math.max( 1f, spent ), false );
		} else {
			ledger.add( RewardTerm.NO_PROGRESS, -config.turnCost * config.freeStepCostFactor, false );
		}
		if (tookAction) ledger.countTurn();
		ledger.add( RewardTerm.STAIR_POTENTIAL,
				config.stairPotentialWeight * stairShaping( hero ), false );
		float hunger = hungerLevel( hero );
		double reward = ledger.flushTurn();
		prevHp = hero.HP;
		prevMaxHp = hero.HT;
		prevLevel = hero.lvl;
		prevExp = hero.exp;
		prevGold = gold;
		prevStrength = strength;
		prevDepth = depth;
		prevLevelMap = Dungeon.level;
		prevBranch = branch;
		prevItemValue = invValue;
		System.arraycopy( lootNow, 0, prevLoot, 0, LOOT_KINDS );
		System.arraycopy( heapNow, 0, prevHeapLoot, 0, LOOT_KINDS );
		prevIdentified = identified;
		prevCursedEquipped = cursedEquipped;
		prevCarried = stillCarried;
		prevCursedCarried = cursedCarried;
		prevEquippedOverStrength = overStrong;
		prevDebuffCount = debuffs;
		prevHunger = hunger;
		prevMeals = meals;
		prevKills = kills;
		prevCrafted = crafted;
		prevHeroPos = hero.pos;
		prevSneaks = sneaks;
		prevTalentsSpent = talents;
		prevEngineTime = Actor.now();
		snapshotValid = true;
		return reward;
	}
	private void payBossDamage(){
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob : Dungeon.level.mobs){
			if (!mob.hasProperty( com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS )) continue;
			int low = bossLowest.computeIfAbsent( mob, m -> m.HT );
			if (mob.HP < low){
				ledger.add( RewardTerm.BOSS_DAMAGE, config.bossDamageReward * (low - mob.HP), false );
				bossLowest.put( mob, mob.HP );
			}
		}
	}

	private float stairShaping( Hero hero ){
		if (config.stairPotentialWeight == 0f) return 0f;
		if (Dungeon.depth != prevDepth || Dungeon.branch != prevBranch) return 0f;
		return stairPotential.shaping( config.shapingGamma, prevHeroPos, hero.pos );
	}
	private float engineTurnsSpent( int depthAtStepStart ){
		if (depthAtStepStart != prevDepth) return 0f;
		float spent = Actor.now() - prevEngineTime;
		return spent > 0f ? spent : 0f;
	}
	public void forfeit( int turns ){
		if (turns > 0) ledger.add( RewardTerm.TURN_COST, -config.turnCost * turns, false );
	}
	public double terminate( TerminateReason reason ){
		Hero hero = Dungeon.hero;
		switch (reason) {
			case VICTORY:
				ledger.add( RewardTerm.VICTORY, config.victoryReward, false );
				break;
			case DEATH:
				ledger.add( RewardTerm.DEATH, -config.deathPenalty, false );
				break;
			case STALLED:
				ledger.add( RewardTerm.STALLED, -config.stallPenalty, false );
				break;
			case TURN_LIMIT:
				ledger.add( RewardTerm.TURN_LIMIT, -config.turnLimitPenalty, false );
				break;
			default:
				break;
		}
		if (hero != null && hero.isAlive() && reason == TerminateReason.VICTORY){
			ledger.add( RewardTerm.BOSS_SLAIN, config.depthReward * config.bossSlainFactor, false );
		}
		return ledger.flushTurn();
	}
	public void note( RewardTerm term, double amount ){
		ledger.add( term, amount, false );
	}
	public void noteEvent( RewardTerm term ){
		ledger.noteEvent( term );
	}
	private int prevHeroPos = -1;
	private final StairPotential stairPotential = new StairPotential();
	public float gamma(){
		return config.shapingGamma;
	}
	private void snapshot(){
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		prevHp = hero.HP;
		prevMaxHp = hero.HT;
		prevLevel = hero.lvl;
		prevExp = hero.exp;
		prevGold = Dungeon.gold;
		prevStrength = hero.STR();
		prevDepth = Dungeon.depth;
		prevLevelMap = Dungeon.level;
		prevBranch = Dungeon.branch;
		prevItemValue = summarizeInventory( hero, prevLoot );
		countHeapLoot( prevHeapLoot );
		prevIdentified = summaryIdentified;
		prevCursedEquipped = countCursedEquipped();
		prevCarried = summaryCarried;
		prevCursedCarried = summaryCursed;
		prevEquippedOverStrength = countEquippedOverStrength( hero.STR() );
		prevDebuffCount = countDebuffs();
		prevHunger = hungerLevel( hero );
		prevMeals = Statistics.foodEaten;
		prevKills = kills();
		prevCrafted = Statistics.itemsCrafted;
		prevHeroPos = hero.pos;
		prevSneaks = sneaks();
		prevTalentsSpent = talentsSpent();
		prevEngineTime = Actor.now();
		snapshotValid = true;
	}
	public enum TerminateReason {
		DEATH,
		VICTORY,
		STALLED,
		TURN_LIMIT,
		OTHER
	}
	private static final int LOOT_FOOD = 0, LOOT_POWER = 1, LOOT_CONSUMABLE = 2, LOOT_GEAR = 3, LOOT_KINDS = 4;

	private static int lootKind( Item item ){
		if (item instanceof Food) return LOOT_FOOD;
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength) return LOOT_POWER;
		if (item instanceof Potion || item instanceof Scroll) return LOOT_CONSUMABLE;
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact) return LOOT_GEAR;
		return -1;
	}

	private float summarizeItem( Item item, int[] out ){
		if (item == null) return 0f;
		summaryCarried++;
		if (item.isIdentified()) summaryIdentified++;
		if (item.cursed && item.cursedKnown) summaryCursed++;
		int kind = lootKind( item );
		if (kind >= 0) out[ kind ] += item.quantity();
		return itemValue( config, item );
	}

	private float summarizeInventory( Hero hero, int[] out ){
		java.util.Arrays.fill( out, 0 );
		summaryCarried = 0;
		summaryIdentified = 0;
		summaryCursed = 0;
		Belongings b = hero.belongings;
		float value = summarizeItem( b.weapon, out );
		value += summarizeItem( b.armor, out );
		value += summarizeItem( b.artifact, out );
		value += summarizeItem( b.misc, out );
		value += summarizeItem( b.ring, out );
		value += summarizeItem( b.secondWep, out );
		java.util.ArrayList<Item> backpack = b.backpack.items;
		for (int i = 0; i < backpack.size(); i++) value += summarizeItem( backpack.get( i ), out );
		return value;
	}

	private float lootValue( int kind ){
		switch (kind) {
			case LOOT_FOOD: return config.pickupFood;
			case LOOT_POWER: return config.pickupPower;
			case LOOT_CONSUMABLE: return config.pickupConsumable;
			default: return config.pickupGear;
		}
	}

	private static void countHeapLoot( int[] out ){
		java.util.Arrays.fill( out, 0 );
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap heap : Dungeon.level.heaps.values()){
			java.util.List<Item> items = heap.items;
			for (int i = 0; i < items.size(); i++){
				Item item = items.get( i );
				int kind = lootKind( item );
				if (kind >= 0) out[ kind ] += item.quantity();
			}
		}
	}

	private final int[] lootNow = new int[ LOOT_KINDS ];
	private final int[] heapNow = new int[ LOOT_KINDS ];
	private float lootChange( Hero hero ){
		countHeapLoot( heapNow );
		boolean sameFloor = Dungeon.level == prevLevelMap;
		float change = 0f;
		for (int kind = 0; kind < LOOT_KINDS; kind++){
			int gained = lootNow[ kind ] - prevLoot[ kind ];
			if (gained > 0) change += lootValue( kind ) * gained;
			else if (gained < 0 && sameFloor) change -= lootValue( kind ) * Math.min( -gained, Math.max( 0, heapNow[ kind ] - prevHeapLoot[ kind ] ));
		}
		return change;
	}

	private static float itemValue( EnvConfig config, Item item ){
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag){
			return config.itemValueBag;
		}
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem){
			return config.itemValueEquipBase
					+ config.itemValueEquipLevel
							* ((com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem) item).level();
		}
		return config.itemValueOther;
	}
	private static int cursedCount( Item item ){
		return item != null && item.cursed && item.cursedKnown ? 1 : 0;
	}
	private int countCursedEquipped(){
		Belongings b = Dungeon.hero.belongings;
		return cursedCount( b.weapon() ) + cursedCount( b.armor() ) + cursedCount( b.artifact() )
				+ cursedCount( b.misc() ) + cursedCount( b.ring() ) + cursedCount( b.secondWep() );
	}
	private static int overStrength( Item item, int strength ){
		int required;
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor){
			required = ((com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor) item).STRReq();
		} else if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon){
			required = ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) item).STRReq();
		} else {
			return 0;
		}
		return required > strength ? 1 : 0;
	}
	private int countEquippedOverStrength( int strength ){
		Belongings b = Dungeon.hero.belongings;
		return overStrength( b.weapon(), strength ) + overStrength( b.armor(), strength )
				+ overStrength( b.artifact(), strength ) + overStrength( b.misc(), strength )
				+ overStrength( b.ring(), strength );
	}
	private int countDebuffs(){
		Hero hero = Dungeon.hero;
		int n = 0;
		for (Buff buff : hero.buffsView()){
			if (isDebuff( buff )) n++;
		}
		return n;
	}
	private boolean isDebuff( Buff buff ){
		return buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison
				|| buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding
				|| buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning
				|| buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion
				|| buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill
				|| buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness
				|| buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom
				|| buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
	}
	private int kills(){
		return Statistics.enemiesSlain;
	}
	private int sneaks(){
		return Statistics.sneakAttacks;
	}
	private int talentsSpent(){
		Hero hero = Dungeon.hero;
		if (hero == null) return 0;
		int total = 0;
		for (int tier = 1; tier <= hero.talents.size(); tier++){
			total += hero.talentPointsSpent( tier );
		}
		return total;
	}
	private float hungerLevel( Hero hero ){
		Hunger hunger = hero.buff( Hunger.class );
		return hunger == null ? 0f : hunger.hunger();
	}
	public static boolean isCraftable( Item item ){
		return item instanceof Potion
				|| item instanceof Scroll
				|| item instanceof Food;
	}
	public static boolean isUpgrade( Item item ){
		return item instanceof EquipableItem;
	}
}
