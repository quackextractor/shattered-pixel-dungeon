package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DelayedRockFall;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Blandfruit;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.AlchemyAction;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.ActionMapper;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.WindowBridge;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.LastLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy;

public final class DescentBot {

	private final Tactics tactics = new Tactics();

	private final Shopping shopping = new Shopping();

	private int lastHp = -1;

	private int waited = 0;

	private final java.util.Map< Integer, java.util.BitSet > searched = new java.util.HashMap<>();

	private final java.util.Set< Item > tried = java.util.Collections.newSetFromMap( new java.util.IdentityHashMap<>() );

	private static final int FUTILE_SHOTS = 3;

	private final java.util.Map< Integer, Integer > hpWhenShot = new java.util.HashMap<>();
	private final java.util.Map< Integer, Integer > shotsWithoutDamage = new java.util.HashMap<>();
	private Mob throwTarget;
	private boolean labelling;
	private final int[] labelSecondary = new int[ 1 ];
	private boolean dropping;
	private Level preyLevel;
	private Level lateLevel;
	private int lateTarget = -1;
	private final java.util.BitSet lateVisited = new java.util.BitSet();
	private Mob preyTarget;
	private Level searchLevel;
	private int searchTarget = -1;

	public void reset(){
		hpWhenShot.clear();
		shotsWithoutDamage.clear();
		tactics.reset();
		lastHp = -1;
		waited = 0;
		searched.clear();
		tried.clear();
		shopping.reset();
		dropping = false;
		pendingSlot = -1;
		pendingItem = null;
		throwCell = -1;
		preyLevel = null;
		preyTarget = null;
		searchLevel = null;
		searchTarget = -1;
		spellbookDepth = -1;
	}

	public boolean fresh(){
		return lastHp < 0 && searched.isEmpty();
	}

	private Action tacticStep, huntStep;

	private boolean itemStep;

	public void offerMacros( float[] mask ){
		mask[ Action.TACTIC.index ] = tacticStep != null ? 1f : 0f;
		mask[ Action.HUNT.index ] = huntStep != null ? 1f : 0f;
		mask[ Action.ITEM.index ] = itemStep ? 1f : 0f;
	}

	public Action primitive( Action macro ){
		if (macro == Action.ITEM) return Action.USE;
		return macro == Action.TACTIC ? tacticStep : huntStep;
	}

	private int pendingSlot = -1;
	private Item pendingItem;
	private Item activeItem;
	private int throwCell = -1;
	private boolean hourglassPending;
	private boolean spellbookPending;
	private int spellbookDepth = -1;
	private boolean crownPending;

	private Action useAt( int slot ){
		pendingSlot = slot;
		return Action.USE;
	}

	public Action act( SPDEnv env, int[] secondary ){
		tacticStep = null;
		huntStep = null;
		itemStep = false;
		secondary[ 0 ] = 0;
		float[] mask = env.actionMask();
		switch (env.mode()){
			case SLOT:
			case INVENTORY:
				if (env.mode() == EnvMode.SLOT && dropping){
					dropping = false;
					pendingSlot = -1;
					pendingItem = null;
					int drop = dropSlot( env );
					if (drop < 0) return Action.CANCEL;
					secondary[ 0 ] = drop;
					return Action.DROP;
				}
				if (env.mode() == EnvMode.SLOT && (pendingItem != null || pendingSlot >= 0)){
					int wanted = -1;
					if (pendingItem != null){
						java.util.ArrayList<Item> slots = env.mapper().slots();
						for (int i = 0; i < slots.size(); i++) if (slots.get( i ) == pendingItem){
							wanted = i;
							break;
						}
					} else {
						wanted = pendingSlot;
					}
					pendingSlot = -1;
					pendingItem = null;
					float[] sm = env.slotMask();
					if (wanted >= 0 && wanted < sm.length && sm[ wanted ] > 0.5f && wanted < env.mapper().slots().size()){
						Item item = env.mapper().slot( wanted );
						if (item != null){
							activeItem = item;
							if (GameScene.answerableSelector() == null && !equipment( item )) tried.add( item );
							secondary[ 0 ] = wanted;
							return Action.USE;
						}
					}
				}
				pendingSlot = -1;
				pendingItem = null;
				int pick = GameScene.answerableSelector() != null ? target( env ) : useSlot( env );
				if (pick < 0) return Action.CANCEL;
				Item used = env.mapper().slot( pick );
				activeItem = used;
				if (GameScene.answerableSelector() == null && !equipment( used )) tried.add( used );
				secondary[ 0 ] = pick;
				return Action.USE;
			case TALENT:
				secondary[ 0 ] = TalentChoice.pick( env );
				return Action.MENU_SELECT;
			case ALCHEMY:
				int recipe = alchemyChoice( env );
				if (recipe < 0) return Action.CANCEL;
				secondary[ 0 ] = recipe;
				return Action.MENU_SELECT;
			case MENU:
				if (crownPending){
					if (WindowBridge.choosingAbility()){
						secondary[ 0 ] = preferredAbility( Dungeon.hero );
						return legal( mask, Action.MENU_SELECT ) ? Action.MENU_SELECT : Action.CANCEL;
					}
					crownPending = false;
					secondary[ 0 ] = 0;
					return legal( mask, Action.MENU_SELECT ) ? Action.MENU_SELECT : Action.CANCEL;
				}
				if (hourglassPending){
					hourglassPending = false;
					secondary[ 0 ] = 1;
					return legal( mask, Action.MENU_SELECT ) ? Action.MENU_SELECT : Action.CANCEL;
				}
				if (spellbookPending){
					spellbookPending = false;
					secondary[ 0 ] = 0;
					return legal( mask, Action.MENU_SELECT ) ? Action.MENU_SELECT : Action.CANCEL;
				}
				if (ClassKit.spellMenu()){
					int option = ClassKit.spellOption( Dungeon.hero );
					if (option < 0) return Action.CANCEL;
					secondary[ 0 ] = option;
				} else if (WindowBridge.choosingSubclass()){
					secondary[ 0 ] = preferredSubclass( Dungeon.hero );
				}
				return legal( mask, Action.MENU_SELECT ) ? Action.MENU_SELECT : Action.CANCEL;
			case TARGETING:
				if (throwCell >= 0){
					int cell = throwCell;
					throwCell = -1;
					int seat = aimSeatCell( env, cell );
					if (seat < 0) return Action.CANCEL;
					if (!labelling) executed( env, Action.USE, seat );
					secondary[ 0 ] = seat;
					return Action.USE;
				}
				int seat = aimSeat( env, throwTarget != null ? throwTarget : aimed() );
				throwTarget = null;
				if (seat < 0) return Action.CANCEL;
				if (!labelling) executed( env, Action.USE, seat );
				secondary[ 0 ] = seat;
				return Action.USE;
			case WORLD:
				Action worldAction = world( env, mask );
				worldAction = avoidRockMove( worldAction, mask );
				if (worldAction == Action.USE){
					pendingItem = pendingSlot >= 0 && pendingSlot < env.mapper().slots().size()
							? env.mapper().slot( pendingSlot ) : null;
					secondary[ 0 ] = pendingSlot;
				}
				return worldAction;
			default:
				return Action.CANCEL;
		}
	}

	public int label( SPDEnv env, int liveHead ){
		int[] secondary = labelSecondary;
		labelling = true;
		Action action;
		try {
			action = act( env, secondary );
		} finally {
			labelling = false;
		}
		if (liveHead == Policy.HEAD_ACTION){
			if (action == tacticStep) return Action.TACTIC.index;
			if (action == huntStep) return Action.HUNT.index;
			if (action == Action.USE && env.mode() == com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode.WORLD){
				itemStep = true;
				return Action.ITEM.index;
			}
			return legal( env.actionMask(), action ) ? action.index : -1;
		}
		if (liveHead == Policy.HEAD_SLOT){
			int s = secondary[ 0 ];
			return s >= 0 && s < env.slotMask().length && env.slotMask()[ s ] > 0.5f && action != Action.CANCEL ? s : -1;
		}
		if (liveHead == Policy.HEAD_TARGET) return action == Action.CANCEL ? 0 : secondary[ 0 ];
		return -1;
	}

	private static int preferredSubclass( Hero hero ){
		return hero.heroClass == HeroClass.MAGE ? 1 : 0;
	}

	private static int preferredAbility( Hero hero ){
		switch (hero.heroClass){
			case WARRIOR: return 2;
			case HUNTRESS: return 1;
			default: return 0;
		}
	}

	private Action world( SPDEnv env, float[] mask ){
		Hero hero = Dungeon.hero;
		pendingSlot = -1;
		pendingItem = null;
		throwCell = -1;
		hourglassPending = false;
		spellbookPending = false;
		crownPending = false;
		if (needsAmuletRoom() && legal( mask, Action.DROP )){
			dropping = true;
			return Action.DROP;
		}
		boolean hurt = lastHp >= 0 && hero.HP < lastHp;
		lastHp = hero.HP;
		Action rocks = rockEscapeStep( mask );
		if (rocks != null) return rocks;
		if (Dungeon.depth == 25 && Dungeon.bossLevel()){
			Action cleanse = cleanseStep( env, mask );
			if (cleanse != null) return cleanse;
		}
		Action blind = blindStep( env, mask );
		if (blind != null) return blind;
		if (legal( mask, Action.USE ) || legal( mask, Action.MOVE_E ) || legal( mask, Action.MOVE_W )
				|| legal( mask, Action.MOVE_N ) || legal( mask, Action.MOVE_S ) || legal( mask, Action.MOVE_NE )
				|| legal( mask, Action.MOVE_NW ) || legal( mask, Action.MOVE_SE ) || legal( mask, Action.MOVE_SW )){
			Action finalStep = finalYogStep( env, mask );
			if (finalStep != null) return finalStep;
		}
		int heal = needsHeal() ? healSlot( env ) : -1;
		if (heal >= 0 && legal( mask, Action.USE )) return useAt( heal );
		if ((hero.buff( Burning.class ) != null || hero.buff( Ooze.class ) != null) && !Dungeon.level.water[ hero.pos ]){
			tacticStep = Tactics.toWater( mask );
			if (tacticStep != null) return tacticStep;
		}
		Action cleanse = cleanseStep( env, mask );
		if (cleanse != null) return cleanse;
		Action trap = yogTrapStep( env, mask );
		if (trap != null) return trap;
		Action soilFire = soilFireStep( env, mask );
		if (soilFire != null) return soilFire;
		if (legal( mask, Action.USE ) && !foeBeside()){
			int stone = enchantStoneSlot( env );
			if (stone >= 0) return useAt( stone );
		}
		if (bossHunting()){
			int weapon = Tactics.bossWeaponSlot( env );
			if (weapon >= 0 && legal( mask, Action.USE )) return useAt( weapon );
		}
		if (legal( mask, Action.USE )){
			int hourglass = hourglassSlot( env );
			if (hourglass >= 0){
				hourglassPending = true;
				return useAt( hourglass );
			}
			if (Dungeon.depth >= 25 && hero.HP * 2 <= hero.HT){
				int urgent = abilitySlot( env );
				if (urgent >= 0) return useAt( urgent );
			}
			Endure.EndureTracker endure = hero.buff( Endure.EndureTracker.class );
			int spellbook = endure != null && !endure.enduring ? -1 : spellbookSlot( env );
			if (spellbook >= 0){
				spellbookPending = true;
				spellbookDepth = Dungeon.depth;
				return useAt( spellbook );
			}
			int ability = abilitySlot( env );
			if (ability >= 0) return useAt( ability );
		}
		if (Dungeon.depth >= 25 && Dungeon.bossLevel() && hero.HP * 4 <= hero.HT * 3){
			Action lure = lureFist( mask );
			if (lure != null) return lure;
		}
		Action swift = swiftStep( env, mask );
		if (swift != null) return swift;
		int ranged = rangedSlot( env );
		Action minion = yogMinionStep( mask );
		if (minion != null) return minion;
		if (legal( mask, Action.USE )){
			CombatItems.Throw early = CombatItems.earlySlot( env );
			if (early != null){
				throwTarget = early.target;
				return useAt( early.slot );
			}
		}
		Action yogStrike = yogStrike( mask );
		if (yogStrike != null) return yogStrike;
		if (superchargedBoss() && legal( mask, Action.USE )){
			if (hero.buff( Levitation.class ) == null){
				int lev = levitationSlot( env );
				if (lev >= 0) return useAt( lev );
			}
			Mob pylon = bossTarget();
			int blink = blinkSlot( env );
			if (pylon instanceof Pylon && blink >= 0
					&& !Dungeon.level.adjacent( hero.pos, pylon.pos )){
				int cell = blinkCell( pylon.pos );
				if (cell < 0) cell = env.mapper().farTarget();
				if (cell >= 0){
					throwCell = cell;
					return useAt( blink );
				}
			}
		}
		Action rush = bossRush( mask );
		if (rush != null) return rush;
		boolean noEnemies = noThreats( hero );
		if (noEnemies && legal( mask, Action.USE )){
			int improve = improveSlot( env );
			if (improve >= 0){
				Item item = env.mapper().slot( improve );
				if (item instanceof KingsCrown) crownPending = true;
				return useAt( improve );
			}
		}
		if (noEnemies && Dungeon.depth >= 24 && !Dungeon.bossLevel() && legal( mask, Action.USE )
				&& hero.buff( Levitation.class ) == null){
			int lev = levitationSlot( env );
			if (lev >= 0) return useAt( lev );
		}
		if (legal( mask, Action.USE )){
			int defense = CombatItems.defensiveSlot( env );
			if (defense >= 0) return useAt( defense );
		}
		if (Dungeon.depth == 24 && !Dungeon.bossLevel() && !foeBeside() && hero.HP * 2 >= hero.HT){
			Action spawner = spawnerStep( mask );
			if (spawner != null) return spawner;
		}
		if (legal( mask, Action.USE )){
			CombatItems.Throw gas = CombatItems.throwSlot( env, true );
			if (gas != null){
				throwTarget = gas.target;
				return useAt( gas.slot );
			}
		}
		if (Dungeon.depth >= 21 && !Dungeon.bossLevel() && hero.HP * 3 <= hero.HT
				&& legal( mask, Action.TRAVEL_STAIRS )) return Action.TRAVEL_STAIRS;
		if (ranged >= 0 && legal( mask, Action.USE ) && bossTarget() instanceof DM300) return useAt( ranged );
		Action tactic = tactics.act( mask, ranged >= 0 && legal( mask, Action.USE ) );
		tacticStep = tactic;
		if (tactic != null) return tactic;
		if (ClassKit.staffBlowTarget( hero ) != null && ranged >= 0 && legal( mask, Action.USE )) return useAt( ranged );
		if (ranged >= 0 && shootable() == null && adjacentWandTarget() != null && legal( mask, Action.USE )) return useAt( ranged );
		tacticStep = CombatLookahead.applicable() ? CombatLookahead.choose( env, mask ) : null;
		if (tacticStep == null) tacticStep = attack( mask );
		if (tacticStep == null && foeBeside() && legal( mask, Action.WAIT )) tacticStep = Action.WAIT;
		if (tacticStep != null) return tacticStep;
		Mob pylon = bossTarget();
		if (pylon instanceof Pylon
				&& (superchargedBoss()
				|| (hero.fieldOfView != null && hero.fieldOfView[ pylon.pos ]) || Travel.known( Dungeon.level, pylon.pos )
				|| hero.mindVisionEnemies.contains( pylon ))){
			Action pylonStep = Tactics.approach( mask, pylon );
			if (pylonStep != null) return pylonStep;
		}
		boolean immuneGas = Dungeon.depth == 15 && Dungeon.bossLevel()
				&& hero.buff( BlobImmunity.class ) != null && dm300Alive();
		Action escape = immuneGas ? null : escape( mask );
		tacticStep = escape;
		if (escape != null) return escape;
		if (legal( mask, Action.USE )){
			CombatItems.Throw thrown = CombatItems.throwSlot( env );
			if (thrown != null){
				throwTarget = thrown.target;
				return useAt( thrown.slot );
			}
		}
		if (ranged >= 0 && legal( mask, Action.USE )) return useAt( ranged );
		tacticStep = Tactics.charge( mask );
		if (tacticStep != null) return tacticStep;
		if (approaching() && ClassKit.cloakReady( hero ) && legal( mask, Action.USE )){
			int cloak = slotOf( env, CloakOfShadows.class );
			if (cloak >= 0) return useAt( cloak );
		}
		if (approaching() && waited < 2 && legal( mask, Action.WAIT )){
			waited++;
			return Action.WAIT;
		}
		waited = 0;
		Hunger hunger = hero.buff( Hunger.class );
		float foodAt = Dungeon.depth >= 20 ? Hunger.STARVING : Hunger.HUNGRY;
		if (hunger != null && hunger.hunger() >= foodAt && legal( mask, Action.USE )){
			int food = foodSlot( env );
			if (food >= 0) return useAt( food );
		}
		if (noEnemies && legal( mask, Action.TALENT ) && !env.mapper().talentChoices().isEmpty()){
			tacticStep = Action.TALENT;
			return tacticStep;
		}
		if (noEnemies){
			Action brew = alchemyStep( env, mask );
			if (brew != null) return brew;
			Action herb = sungrassStep( env, mask );
			if (herb != null) return herb;
		}
		Action lure = lureFist( mask );
		if (lure != null) return lure;
		Mob boss = bossTarget();
		if (boss != null && (boss instanceof DM300
				|| (hero.fieldOfView != null && hero.fieldOfView[ boss.pos ]) || Travel.known( Dungeon.level, boss.pos ))){
			Action approach = Tactics.approach( mask, boss );
			if (approach != null) return approach;
			if (boss instanceof DM300){
				Action direct = dm300Approach( mask, boss );
				if (direct != null) return direct;
			}
		}
		if (boss == null){
			Action start = dm300Start( mask );
			if (start != null) return start;
		}
		if (boss == null && false){
			Action seal = dm300SealStep( mask );
			if (seal != null) return seal;
		}
		Hunger heroHunger = hero.buff( Hunger.class );
		boolean hungry = heroHunger != null && heroHunger.hunger() >= Hunger.HUNGRY;
		boolean calm = !hurt && !hero.isStarving() && noEnemies && legal( mask, Action.REST );
		boolean fed = foodSlot( env ) >= 0;
		Action hidden = secretStep( mask, noEnemies );
		if (hidden != null) return hidden;
		tacticStep = shopping.step( mask );
		if (tacticStep == null) tacticStep = Tactics.unlock( mask );
		if (tacticStep != null) return tacticStep;
		if (noEnemies){
			Action sweep = lateExplore( mask );
			if (sweep != null) return sweep;
		}
		Action calmly = calmStep( mask, calm, fed, noEnemies );
		huntStep = calmly != null ? calmly : hunt( mask );
		return huntStep;
	}



	private static Action spawnerStep( float[] mask ){
		Level level = Dungeon.level;
		boolean[] walk = Travel.passThroughView( level );
		PathFinder.buildDistanceMap( Dungeon.hero.pos, walk );
		Mob spawner = null;
		int best = Integer.MAX_VALUE;
		for (Mob mob : level.mobs){
			if (!(mob instanceof DemonSpawner) || !mob.isAlive()) continue;
			int d = PathFinder.distance[ mob.pos ];
			if (d < best){
				best = d;
				spawner = mob;
			}
		}
		if (spawner == null) return null;
		int reach = Dungeon.hero.HP * 2 >= Dungeon.hero.HT ? 30 : 14;
		if (best > reach) return null;
		return Tactics.approach( mask, spawner );
	}
	private Action lateExplore( float[] mask ){
		if (Dungeon.depth < 24 || Dungeon.bossLevel()) return null;
		Level level = Dungeon.level;
		Hero hero = Dungeon.hero;
		if (lateLevel != level){
			lateLevel = level;
			lateVisited.clear();
			lateTarget = -1;
		}
		lateVisited.set( hero.pos );
		if (Travel.known( level, level.exit() ) && legal( mask, Action.TRAVEL_STAIRS )) return Action.TRAVEL_STAIRS;
		boolean[] walk = Travel.passThroughView( level );
		for (Mob mob : level.mobs){
			if (mob.isAlive() && mob.alignment == Char.Alignment.ENEMY) walk[ mob.pos ] = false;
		}
		for (int tries = 0; tries < 4; tries++){
			PathFinder.buildDistanceMap( hero.pos, walk );
			if (lateTarget >= 0 && (lateTarget == hero.pos || lateVisited.get( lateTarget )
					|| lateTarget >= level.length() || !Travel.known( level, lateTarget )
					|| PathFinder.distance[ lateTarget ] == Integer.MAX_VALUE)) lateTarget = -1;
			if (lateTarget < 0){
				boolean[] hazard = Travel.hazards( level );
				int w = level.width();
				int ex = level.entrance() % w, ey = level.entrance() / w;
				int bestEdge = -1, bestDist = Integer.MAX_VALUE;
				for (int pass = 0; pass < 2 && lateTarget < 0; pass++){
					for (int c = 0; c < level.length(); c++){
						if (c == hero.pos || hazard[ c ] || lateVisited.get( c ) || !Travel.known( level, c )
								|| !level.passable[ c ] || PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
						if (pass == 0 && !frontierCell( level, c )) continue;
						int edge = Math.abs( c % w - ex ) + Math.abs( c / w - ey );
						if (lateTarget < 0 || edge > bestEdge || (edge == bestEdge && PathFinder.distance[ c ] < bestDist)){
							lateTarget = c;
							bestEdge = edge;
							bestDist = PathFinder.distance[ c ];
						}
					}
				}
			}
			if (lateTarget < 0) return null;
			int step = PathFinder.getStep( hero.pos, lateTarget, walk );
			if (System.getenv( "SPD_TRACE_LATE" ) != null)
				System.out.println( "LE hero=" + hero.pos + " target=" + lateTarget + " step=" + step + " dist=" + PathFinder.distance[ lateTarget ] );
			if (step < 0 || !level.adjacent( hero.pos, step )){
				lateTarget = -1;
				continue;
			}
			Action move = toward( mask, hero.pos, step );
			if (move != null) return move;
			lateVisited.set( lateTarget );
			lateTarget = -1;
		}
		return null;
	}

	private static boolean frontierCell( Level level, int cell ){
		int w = level.width();
		for (int dy = -1; dy <= 1; dy++){
			for (int dx = -1; dx <= 1; dx++){
				if (dx == 0 && dy == 0) continue;
				int n = cell + dx + dy * w;
				if (n >= 0 && n < level.length() && !Travel.known( level, n )) return true;
			}
		}
		return false;
	}

	private Action secretStep( float[] mask, boolean noEnemies ){
		if (true) return null;
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		if (!noEnemies || hero.HP * 2 < hero.HT || Dungeon.gold <= 0) return null;
		if (Dungeon.depth != 6 && Dungeon.depth != 11 && Dungeon.depth != 16) return null;
		int shop = -1;
		for (Mob mob : level.mobs){
			if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper){
				shop = mob.pos;
				break;
			}
		}
		if (shop < 0) return null;
		boolean[] walk = Travel.passThrough( level );
		PathFinder.buildDistanceMap( hero.pos, walk );
		int door = -1;
		int stand = -1;
		int best = Integer.MAX_VALUE;
		for (int c = 0; c < level.length(); c++){
			if (level.map[ c ] != Terrain.SECRET_DOOR) continue;
			if (level.distance( c, shop ) > 8) continue;
			for (int d : PathFinder.NEIGHBOURS8){
				int n = c + d;
				if (n < 0 || n >= level.length() || !walk[ n ] || !level.passable[ n ]) continue;
				if (!Travel.known( level, n ) || PathFinder.distance[ n ] == Integer.MAX_VALUE) continue;
				if (PathFinder.distance[ n ] < best){
					best = PathFinder.distance[ n ];
					door = c;
					stand = n;
				}
			}
		}
		if (door < 0) return null;
		if (Dungeon.level.adjacent( hero.pos, door ) && legal( mask, Action.SEARCH )) return Action.SEARCH;
		int step = PathFinder.getStep( hero.pos, stand, walk );
		return step < 0 ? null : toward( mask, hero.pos, step );
	}

	private Action calmStep( float[] mask, boolean calm, boolean fed, boolean noEnemies ){
		Hero hero = Dungeon.hero;
		if (Dungeon.depth == 25 && nearbyAwakeEnemy( hero )) return null;
		if (calm && Dungeon.bossLevel() && hero.HP < hero.HT) return Action.REST;
		if (calm && Dungeon.bossLevel( Dungeon.depth + 1 ) && hero.HP < hero.HT) return Action.REST;
		if (calm && hero.HP * 10 < hero.HT * (fed ? 9 : 6)) return Action.REST;
		if (Dungeon.depth >= 24 && !Dungeon.bossLevel() && (hero.isStarving() || hero.HP * 2 <= hero.HT)){
			if (legal( mask, Action.TRAVEL_STAIRS )) return Action.TRAVEL_STAIRS;
			if (legal( mask, Action.TRAVEL_EXPLORE )) return Action.TRAVEL_EXPLORE;
		}
		if (noEnemies && Dungeon.depth == 14 && hero.HP * 10 >= hero.HT * 6 && legal( mask, Action.TRAVEL_STAIRS )) return Action.TRAVEL_STAIRS;
		if (noEnemies && legal( mask, Action.TRAVEL_ITEM )) return Action.TRAVEL_ITEM;
		if (noEnemies && legal( mask, Action.TRAVEL_EXPLORE )) return Action.TRAVEL_EXPLORE;
		return noEnemies && legal( mask, Action.TRAVEL_STAIRS ) ? Action.TRAVEL_STAIRS : null;
	}

	private static boolean bossAlive( Level level ){
		for (Mob mob : level.mobs) if (mob.isAlive() && mob.hasProperty( Char.Property.BOSS )) return true;
		return false;
	}


	private static boolean seedRecipe( Hero hero ){
		java.util.Map< Class< ? >, Integer > counts = new java.util.HashMap<>();
		for (Item item : hero.belongings.backpack.items){
			if (!(item instanceof Plant.Seed)) continue;
			int n = counts.getOrDefault( item.getClass(), 0 ) + item.quantity();
			if (n >= 3) return true;
			counts.put( item.getClass(), n );
		}
		return false;
	}

	private static int alchemyChoice( SPDEnv env ){
		java.util.List< Recipe > choices = env.mapper().alchemyChoices();
		int fallback = -1;
		for (int i = 0; i < choices.size(); i++){
			Recipe recipe = choices.get( i );
			if (recipe instanceof Potion.SeedToPotion && seedRecipe( Dungeon.hero )) return i;
			if (fallback < 0 && recipe instanceof Potion.SeedToPotion) fallback = i;
		}
		return fallback;
	}

	private Action alchemyStep( SPDEnv env, float[] mask ){
		Hero hero = Dungeon.hero;
		if (!seedRecipe( hero )) return null;
		if (legal( mask, Action.ALCHEMY )) return Action.ALCHEMY;
		Level level = Dungeon.level;
		int target = -1;
		int best = Integer.MAX_VALUE;
		boolean[] walk = Tactics.walkable( level );
		PathFinder.buildDistanceMap( hero.pos, walk );
		for (int c = 0; c < level.length(); c++){
			if (level.map[ c ] != Terrain.ALCHEMY || !Travel.known( level, c )) continue;
			for (int d : PathFinder.NEIGHBOURS8){
				int n = c + d;
				if (n < 0 || n >= level.length() || !walk[ n ]) continue;
				int dist = PathFinder.distance[ n ];
				if (dist < best){
					best = dist;
					target = n;
				}
			}
		}
		if (target < 0) return null;
		int step = PathFinder.getStep( hero.pos, target, walk );
		return step < 0 ? null : toward( mask, hero.pos, step );
	}

	private Action earthrootStep( SPDEnv env, float[] mask ){
		if (Dungeon.depth != 15 || !Dungeon.bossLevel()) return null;
		Hero hero = Dungeon.hero;
		boolean boss = false;
		for (Mob mob : Dungeon.level.mobs){
			if (mob.isAlive() && mob instanceof DM300) boss = true;
		}
		if (!boss || hero.buff( Earthroot.Armor.class ) != null) return null;
		if (hero.HP * 2 < hero.HT) return null;
		Level level = Dungeon.level;
		boolean[] walk = Tactics.walkable( level );
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero.pos + d;
			if (c < 0 || c >= level.length() || !walk[ c ]) continue;
			if (level.plants.get( c ) instanceof Earthroot){
				Action step = toward( mask, hero.pos, c );
				if (step != null) return step;
			}
		}
		if (!legal( mask, Action.USE )) return null;
		int seed = slotOf( env, Earthroot.Seed.class );
		if (seed < 0) return null;
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero.pos + d;
			if (c < 0 || c >= level.length() || !walk[ c ]) continue;
			if (level.water[ c ] || level.avoid[ c ] || Actor.findChar( c ) != null) continue;
			if (level.plants.get( c ) != null) continue;
			throwCell = c;
			return useAt( seed );
		}
		return null;
	}

	private Action sungrassStep( SPDEnv env, float[] mask ){
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		if (Dungeon.depth < 15) return null;
		if (Dungeon.bossLevel() && bossAlive( level )) return null;
		if (hero.HP >= hero.HT) return null;
		if (!hero.isStarving() && hero.HP * 2 > hero.HT) return null;
		if (level.plants.get( hero.pos ) instanceof Sungrass){
			return legal( mask, Action.REST ) ? Action.REST : null;
		}
		boolean[] walk = Tactics.walkable( level );
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero.pos + d;
			if (c < 0 || c >= level.length() || !walk[ c ]) continue;
			if (level.plants.get( c ) instanceof Sungrass){
				Action step = toward( mask, hero.pos, c );
				if (step != null) return step;
			}
		}
		if (!legal( mask, Action.USE )) return null;
		int seed = slotOf( env, Sungrass.Seed.class );
		if (seed < 0) return null;
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero.pos + d;
			if (c < 0 || c >= level.length() || !walk[ c ]) continue;
			if (level.water[ c ] || level.avoid[ c ] || Actor.findChar( c ) != null) continue;
			if (level.plants.get( c ) != null || level.traps.get( c ) != null) continue;
			throwCell = c;
			return useAt( seed );
		}
		return null;
	}

	private Action swiftStep( SPDEnv env, float[] mask ){
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		boolean boss = Dungeon.bossLevel();
		Mob threat = boss ? bossTarget() : nearestHunter( hero );
		if (!boss && (hero.HP * 2 > hero.HT || threat == null)) return null;
		if (hero.buff( Swiftthistle.TimeBubble.class ) != null) return null;
		boolean[] walk = Tactics.walkable( level );
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero.pos + d;
			if (c < 0 || c >= level.length() || !walk[ c ]) continue;
			if (level.plants.get( c ) instanceof Swiftthistle){
				Action step = toward( mask, hero.pos, c );
				if (step != null) return step;
			}
		}
		if (foeBeside() || !legal( mask, Action.USE )) return null;
		int seed = slotOf( env, Swiftthistle.Seed.class );
		if (seed < 0) return null;
		int best = -1;
		int bestDist = boss ? Integer.MAX_VALUE : -1;
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero.pos + d;
			if (c < 0 || c >= level.length() || !walk[ c ]) continue;
			if (level.water[ c ] || level.avoid[ c ] || Actor.findChar( c ) != null) continue;
			if (level.plants.get( c ) != null || level.traps.get( c ) != null) continue;
			int dist = threat == null ? 0 : level.distance( c, threat.pos );
			if (boss ? dist < bestDist : dist > bestDist){
				best = c;
				bestDist = dist;
			}
		}
		if (best < 0) return null;
		throwCell = best;
		return useAt( seed );
	}

	private static Mob nearestHunter( Hero hero ){
		Mob best = null;
		int bestDist = Integer.MAX_VALUE;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!mob.isAlive() || mob.state != mob.HUNTING || Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
			int dist = Dungeon.level.distance( hero.pos, mob.pos );
			if (dist < bestDist){
				best = mob;
				bestDist = dist;
			}
		}
		return best;
	}

	private Mob prey( Level level, int hero ){
		boolean[] walk = Travel.passThroughView( level );
		PathFinder.buildDistanceMap( hero, walk );
		Mob best = null;
		int bestDist = Integer.MAX_VALUE;
		for (Mob mob : level.mobs){
			if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY || mob instanceof NPC
					|| Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
			if (mob instanceof Pylon) continue;
			if (mob instanceof DM300 && ((DM300) mob).isSupercharged()) continue;
			if (mob.hasProperty( Char.Property.BOSS )) continue;
			int dist = PathFinder.distance[ mob.pos ];
			if (dist == Integer.MAX_VALUE) continue;
			if (best == null || dist < bestDist || (dist == bestDist && mob.pos < best.pos)){
				best = mob;
				bestDist = dist;
			}
		}
		if (preyLevel != level){
			preyLevel = level;
			preyTarget = null;
		}
		if (preyTarget != null && preyTarget.isAlive() && preyTarget.alignment == Char.Alignment.ENEMY
				&& !(preyTarget instanceof NPC) && !Tactics.leftAlone( preyTarget ) && !Tactics.invulnerable( preyTarget )
				&& !(preyTarget instanceof Pylon) && !(preyTarget instanceof DM300 && ((DM300) preyTarget).isSupercharged())
				&& !preyTarget.hasProperty( Char.Property.BOSS )){
			int dist = PathFinder.distance[ preyTarget.pos ];
			if (dist != Integer.MAX_VALUE && dist <= bestDist + 2) best = preyTarget;
		}
		preyTarget = best;
		return best;
	}

	private Action hunt( float[] mask ){
		Level level = Dungeon.level;
		int hero = Dungeon.hero.pos;
		Action lure = lureFist( mask );
		if (lure != null) return lure;
		Mob boss = bossTarget();
		if (boss != null){
			Action approach = Tactics.approach( mask, boss );
			if (approach != null) return approach;
		}
		if (Dungeon.depth >= 21 && !Dungeon.bossLevel() && legal( mask, Action.TRAVEL_STAIRS )) return Action.TRAVEL_STAIRS;
		if (Dungeon.depth >= 24 && !Dungeon.bossLevel()){
			if (legal( mask, Action.TRAVEL_ITEM )) return Action.TRAVEL_ITEM;
			if (legal( mask, Action.TRAVEL_EXPLORE )) return Action.TRAVEL_EXPLORE;
		}
		Mob prey = prey( level, hero );
		if (prey != null){
			int step = PathFinder.getStep( hero, prey.pos, Travel.passThroughView( level ) );
			Action move = step < 0 ? null : toward( mask, hero, step );
			if (move != null) return move;
		}
		java.util.BitSet done = searched.computeIfAbsent( Dungeon.depth * 64 + Dungeon.branch, k -> new java.util.BitSet() );
		if (searchLevel != level){
			searchLevel = level;
			searchTarget = -1;
		}
		PathFinder.buildDistanceMap( hero, Travel.passThroughView( level ) );
		int target = -1;
		if (searchTarget >= 0 && searchTarget != hero && searchTarget < level.length()
				&& PathFinder.distance[ searchTarget ] != Integer.MAX_VALUE
				&& spot( level, searchTarget, done, true )) target = searchTarget;
		if (target < 0) target = searchSpot( level, hero, done, true );
		if (target < 0) target = searchSpot( level, hero, done, false );
		searchTarget = target;
		if (target == hero || target < 0){
			for (int d : PathFinder.NEIGHBOURS8) if (hero + d >= 0 && hero + d < level.length()) done.set( hero + d );
			searchTarget = -1;
			return legal( mask, Action.SEARCH ) ? Action.SEARCH : Action.WAIT;
		}
		Action move = toward( mask, hero, PathFinder.getStep( hero, target, Travel.passThroughView( level ) ) );
		if (move != null) return move;
		return legal( mask, Action.SEARCH ) ? Action.SEARCH : Action.WAIT;
	}

	private static final int FIST_LURE_DISTANCE = 6;

	private Action finalYogStep( SPDEnv env, float[] mask ){
		Mob yog = null;
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof YogDzewa && mob.isAlive() && mob.HP <= 100 && !Tactics.invulnerable( mob )){
				yog = mob;
				break;
			}
		}
		if (yog == null) return null;
		Hero hero = Dungeon.hero;
		if (hero.HP * 4 <= hero.HT){
			int heal = healSlot( env );
			if (heal >= 0) return useAt( heal );
		}
		int ability = abilitySlot( env );
		if (ability >= 0 && hero.buff( Endure.EndureTracker.class ) == null) return useAt( ability );
		Action hit = toward( mask, hero.pos, yog.pos );
		if (hit != null) return hit;
		int step = PathFinder.getStep( hero.pos, yog.pos, Dungeon.level.passable );
		return step < 0 ? null : toward( mask, hero.pos, step );
	}

	private Action blindSeedTrap( SPDEnv env, float[] mask, Level level, Hero hero,
			java.util.ArrayList<Mob> enemies, boolean[] walk ){
		if (!legal( mask, Action.USE )) return null;
		Mob bright = null;
		for (Mob mob : enemies){
			if (mob instanceof YogFist.BrightFist){
				bright = mob;
				break;
			}
		}
		if (bright == null) return null;
		int dist = level.distance( bright.pos, hero.pos );
		if (dist != 1) return null;
		for (Mob mob : enemies){
			if (mob != bright && mob.state == mob.HUNTING && level.adjacent( mob.pos, hero.pos )) return null;
		}
		int slot = slotOf( env, Blindweed.Seed.class );
		if (slot < 0) slot = slotOf( env, Stormvine.Seed.class );
		if (slot < 0) return null;
		if (level.plants.get( hero.pos ) instanceof Blindweed || level.plants.get( hero.pos ) instanceof Stormvine) return null;
		int cell = -1;
		if (level.passable[ hero.pos ] && !level.water[ hero.pos ] && !level.avoid[ hero.pos ]) cell = hero.pos;
		if (cell < 0){
			cell = PathFinder.getStep( bright.pos, hero.pos, walk );
			if (cell < 0 || !level.adjacent( cell, hero.pos ) || !level.adjacent( cell, bright.pos )
					|| !level.passable[ cell ] || level.solid[ cell ] || level.water[ cell ] || level.avoid[ cell ]
					|| Actor.findChar( cell ) != null || level.plants.get( cell ) != null){
				cell = -1;
				for (int d : PathFinder.NEIGHBOURS8){
					int c = hero.pos + d;
					if (c < 0 || c >= level.length() || !level.adjacent( c, bright.pos )) continue;
					if (!level.passable[ c ] || level.solid[ c ] || level.water[ c ] || level.avoid[ c ]
							|| Actor.findChar( c ) != null || level.plants.get( c ) != null) continue;
					cell = c;
					break;
				}
			}
		}
		if (cell < 0) return null;
		throwCell = cell;
		return useAt( slot );
	}

	private Action soilFireStep( SPDEnv env, float[] mask ){
		if (Dungeon.depth != 25 || !Dungeon.bossLevel()) return null;
		Hero hero = Dungeon.hero;
		if (hero == null) return null;
		Level level = Dungeon.level;
		Mob soil = null;
		for (Mob mob : level.mobs){
			if (mob instanceof YogFist.SoiledFist && mob.isAlive() && !Tactics.invulnerable( mob )){
				soil = mob;
				break;
			}
		}
		if (soil == null) return null;
		if (level.plants.get( hero.pos ) instanceof Firebloom){
			int escape = soilEscapeCell( level, hero.pos, soil.pos );
			if (escape >= 0){
				Action move = toward( mask, hero.pos, escape );
				if (move != null) return move;
			}
			return null;
		}
		Fire fire = (Fire) level.blobs.get( Fire.class );
		boolean fireActive = fire != null && fire.volume > 0;
		if (fireActive){
			if (hero.buff( Burning.class ) != null || level.flamable[ hero.pos ]){
				int escape = soilEscapeCell( level, hero.pos, soil.pos );
				if (escape >= 0){
					Action move = toward( mask, hero.pos, escape );
					if (move != null) return move;
				}
			}
			return null;
		}
		if (hero.HP * 2 < hero.HT) return null;
		int trigger = firebloomTriggerCell( level, hero.pos, soil.pos, 2 );
		if (trigger >= 0){
			Action move = toward( mask, hero.pos, trigger );
			if (move != null) return move;
		}
		if (nearbyFirebloom( level, soil.pos, 2 )) return null;
		if (level.plants.get( hero.pos ) != null) return null;
		if (!level.passable[ hero.pos ] || level.solid[ hero.pos ] || level.water[ hero.pos ]
				|| level.avoid[ hero.pos ] || level.traps.get( hero.pos ) != null) return null;
		if (level.distance( soil.pos, hero.pos ) > 1) return null;
		if (soilEscapeCell( level, hero.pos, soil.pos ) < 0) return null;
		if (!legal( mask, Action.USE )) return null;
		int slot = slotOf( env, Firebloom.Seed.class );
		if (slot < 0) return null;
		throwCell = hero.pos;
		return useAt( slot );
	}

	private static int firebloomTriggerCell( Level level, int hero, int soil, int radius ){
		int width = level.width();
		int hx = hero % width, hy = hero / width;
		int best = -1, bestDist = Integer.MAX_VALUE;
		for (int y = Math.max( 0, hy - radius ); y <= Math.min( level.height() - 1, hy + radius ); y++){
			for (int x = Math.max( 0, hx - radius ); x <= Math.min( width - 1, hx + radius ); x++){
				int c = x + y * width;
				if (!(level.plants.get( c ) instanceof Firebloom)) continue;
				if (soilEscapeCell( level, c, soil ) < 0) continue;
				int d = level.distance( hero, c );
				if (d < bestDist){
					bestDist = d;
					best = c;
				}
			}
		}
		return best;
	}

	private static boolean nearbyFirebloom( Level level, int cell, int radius ){
		int width = level.width();
		int cx = cell % width, cy = cell / width;
		for (int y = Math.max( 0, cy - radius ); y <= Math.min( level.height() - 1, cy + radius ); y++){
			for (int x = Math.max( 0, cx - radius ); x <= Math.min( width - 1, cx + radius ); x++){
				if (level.plants.get( x + y * width ) instanceof Firebloom) return true;
			}
		}
		return false;
	}

	private static int soilEscapeCell( Level level, int hero, int soil ){
		int width = level.width();
		int hx = hero % width, hy = hero / width;
		int sx = soil % width, sy = soil / width;
		int ax = hx - sx, ay = hy - sy;
		int best = -1;
		int bestScore = -1;
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero + d;
			if (c < 0 || c >= level.length()) continue;
			if (!level.passable[ c ] || level.solid[ c ] || level.avoid[ c ]) continue;
			if (level.traps.get( c ) != null || Actor.findChar( c ) != null) continue;
			if (level.flamable[ c ]) continue;
			int cx = c % width, cy = c / width;
			if (level.distance( soil, c ) < 2) continue;
			if (ax * ( cx - hx ) + ay * ( cy - hy ) < 0) continue;
			int score = level.distance( soil, c );
			if (score > bestScore){
				bestScore = score;
				best = c;
			}
		}
		return best;
	}

	private Action yogTrapStep( SPDEnv env, float[] mask ){
		if (Dungeon.depth < 25 || !Dungeon.bossLevel()) return null;
		Hero hero = Dungeon.hero;
		if (hero == null || hero.HP * 2 < hero.HT) return null;
		if (hero.rooted) return null;
		Level level = Dungeon.level;
		Mob near = null;
		for (Mob mob : level.mobs){
			if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY || mob.state != mob.HUNTING) continue;
			if (Tactics.invulnerable( mob ) || level.distance( mob.pos, hero.pos ) > 1) continue;
			if (mob.HP <= 10) continue;
			near = mob;
			break;
		}
		if (near == null) return null;
		Plant here = level.plants.get( hero.pos );
		if (here instanceof Blindweed || here instanceof Sorrowmoss || here instanceof Stormvine){
			int width = level.width();
			int hx = hero.pos % width, hy = hero.pos / width;
			int mx = near.pos % width, my = near.pos / width;
			int tx = hx + Integer.signum( hx - mx );
			int ty = hy + Integer.signum( hy - my );
			if (tx != hx || ty != hy){
				int c = tx + ty * width;
				if (c >= 0 && c < level.length() && level.passable[ c ] && !level.solid[ c ]
						&& !level.water[ c ] && !level.avoid[ c ] && Actor.findChar( c ) == null
						&& level.plants.get( c ) == null && !adjacentEnemy( level, c )){
					Action move = toward( mask, hero.pos, c );
					if (move != null) return move;
				}
			}
			return null;
		}
		if (!legal( mask, Action.USE )) return null;
		if (level.plants.get( hero.pos ) != null) return null;
		if (!level.passable[ hero.pos ] || level.solid[ hero.pos ] || level.water[ hero.pos ] || level.avoid[ hero.pos ]) return null;
		if (trapEscapeCell( level, hero.pos, near.pos ) < 0) return null;
		int slot = slotOf( env, Blindweed.Seed.class );
		if (slot < 0) slot = slotOf( env, Sorrowmoss.Seed.class );
		if (slot < 0) slot = slotOf( env, Stormvine.Seed.class );
		if (slot < 0) return null;
		throwCell = hero.pos;
		return useAt( slot );
	}

	private static boolean adjacentEnemy( Level level, int cell ){
		for (Mob mob : level.mobs){
			if (mob.isAlive() && mob.alignment == Char.Alignment.ENEMY && mob.state == mob.HUNTING
					&& !Tactics.leftAlone( mob ) && level.distance( mob.pos, cell ) <= 1) return true;
		}
		return false;
	}

	private static int trapEscapeCell( Level level, int hero, int enemy ){
		int width = level.width();
		int hx = hero % width, hy = hero / width;
		int ex = enemy % width, ey = enemy / width;
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero + d;
			if (c < 0 || c >= level.length()) continue;
			if (!level.passable[ c ] || level.solid[ c ] || level.water[ c ] || level.avoid[ c ]) continue;
			if (level.traps.get( c ) != null || Actor.findChar( c ) != null) continue;
			if (level.plants.get( c ) != null) continue;
			if (level.distance( enemy, c ) < 2) continue;
			int cx = c % width, cy = c / width;
			if ((hx - ex) * (cx - hx) + (hy - ey) * (cy - hy) < 0) continue;
			if (adjacentEnemy( level, c )) continue;
			return c;
		}
		return -1;
	}

	private Action cleanseStep( SPDEnv env, float[] mask ){
		Hero hero = Dungeon.hero;
		boolean blind = hero.buff( Blindness.class ) != null;
		boolean severe = hero.HP * 2 <= hero.HT && (hero.buff( Burning.class ) != null || hero.buff( Poison.class ) != null
				|| hero.buff( Bleeding.class ) != null || hero.buff( Ooze.class ) != null);
		if (!blind && !severe) return null;
		if (!legal( mask, Action.USE )) return null;
		Level level = Dungeon.level;
		for (int i = 0; i < env.mapper().slots().size(); i++){
			Item item = env.mapper().slot( i );
			if (item == null || !(env.slotMask().length > i && env.slotMask()[ i ] > 0.5f)) continue;
			if (item instanceof PotionOfHealing && item.isIdentified()) return useAt( i );
			if (item instanceof PotionOfCleansing && ((Potion) item).isKnown()) return useAt( i );
		}
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero.pos + d;
			if (c < 0 || c >= level.length()) continue;
			if (level.plants.get( c ) instanceof Mageroyal){
				Action step = toward( mask, hero.pos, c );
				if (step != null) return step;
			}
		}
		int seed = slotOf( env, Mageroyal.Seed.class );
		if (seed < 0) return null;
		boolean[] walk = Tactics.walkable( level );
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero.pos + d;
			if (c < 0 || c >= level.length() || !walk[ c ]) continue;
			if (level.water[ c ] || level.avoid[ c ] || Actor.findChar( c ) != null) continue;
			if (level.plants.get( c ) != null) continue;
			throwCell = c;
			return useAt( seed );
		}
		return null;
	}

	private Action blindStep( SPDEnv env, float[] mask ){
		if (Dungeon.depth < 25 || !Dungeon.bossLevel()) return null;
		Hero hero = Dungeon.hero;
		if (hero == null || hero.buff( Blindness.class ) == null) return null;
		Level level = Dungeon.level;
		java.util.ArrayList<Mob> enemies = new java.util.ArrayList<>();
		for (Mob mob : level.mobs){
			if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY || Tactics.leftAlone( mob )) continue;
			enemies.add( mob );
		}
		if (enemies.isEmpty()) return null;
		for (Mob mob : enemies){
			if (mob instanceof YogFist.BrightFist && !Tactics.invulnerable( mob )
					&& level.distance( hero.pos, mob.pos ) <= 1){
				Action hit = toward( mask, hero.pos, mob.pos );
				if (hit != null) return hit;
			}
		}
		boolean fistAlive = false;
		boolean invulnerableFist = false;
		Mob yog = null;
		for (Mob mob : enemies){
			if (mob instanceof YogDzewa) yog = mob;
			if (mob instanceof YogFist){
				fistAlive = true;
				if (Tactics.invulnerable( mob )) invulnerableFist = true;
			}
		}
		if (!fistAlive){
			Mob adj = null;
			for (Mob mob : enemies){
				if (mob.state != mob.HUNTING || Tactics.invulnerable( mob )) continue;
				if (level.adjacent( mob.pos, hero.pos ) && (adj == null || mob.HP < adj.HP)) adj = mob;
			}
			if (adj != null){
				Action hit = toward( mask, hero.pos, adj.pos );
				if (hit != null) return hit;
			}
		}
		if (legal( mask, Action.USE )){
			int heal = needsHeal() ? healSlot( env ) : -1;
			if (heal >= 0) return useAt( heal );
			int ability = abilitySlot( env );
			if (ability >= 0) return useAt( ability );
			CombatItems.Throw blindThrow = CombatItems.throwSlot( env );
			if (blindThrow != null){
				throwTarget = blindThrow.target;
				return useAt( blindThrow.slot );
			}
		}
		boolean[] walk = Tactics.walkable( level );
		java.util.ArrayList<Mob> ranged = new java.util.ArrayList<>();
		for (Mob mob : enemies){
			if (mob instanceof YogDzewa || mob instanceof YogFist) ranged.add( mob );
		}
		boolean[] safe = new boolean[ level.length() ];
		for (int c = 0; c < safe.length; c++){
			if (!level.passable[ c ] || level.solid[ c ] || level.water[ c ] || level.avoid[ c ]) continue;
			if (level.plants.get( c ) instanceof Blindweed || level.plants.get( c ) instanceof Stormvine) continue;
			if (invulnerableFist && yog != null && level.distance( c, yog.pos ) < FIST_LURE_DISTANCE) continue;
			boolean clear = true;
			for (Mob mob : enemies){
				if (mob.state != mob.SLEEPING && level.distance( c, mob.pos ) <= 1){
					clear = false;
					break;
				}
			}
			if (clear && !ranged.isEmpty()){
				for (Mob mob : ranged){
					if (new Ballistica( mob.pos, c, Ballistica.MAGIC_BOLT ).collisionPos == c){
						clear = false;
						break;
					}
				}
			}
			safe[ c ] = clear;
		}
		if (safe[ hero.pos ]){
			if (legal( mask, Action.WAIT )) return Action.WAIT;
			return legal( mask, Action.SEARCH ) ? Action.SEARCH : null;
		}
		PathFinder.buildDistanceMap( hero.pos, walk );
		int target = -1;
		int bestDist = Integer.MAX_VALUE;
		for (int c = 0; c < safe.length; c++){
			if (!safe[ c ] || PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
			if (PathFinder.distance[ c ] >= bestDist) continue;
			boolean robust = true;
			for (int d : PathFinder.NEIGHBOURS8){
				int n = c + d;
				if (n < 0 || n >= level.length()) continue;
				if (!level.passable[ n ] || level.solid[ n ] || level.water[ n ] || level.avoid[ n ]) continue;
				if (!safe[ n ]){
					robust = false;
					break;
				}
			}
			if (!robust) continue;
			bestDist = PathFinder.distance[ c ];
			target = c;
		}
		if (target < 0){
			for (int c = 0; c < safe.length; c++){
				if (!safe[ c ] || PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
				if (PathFinder.distance[ c ] < bestDist){
					bestDist = PathFinder.distance[ c ];
					target = c;
				}
			}
		}
		if ("true".equals( System.getenv( "SPD_BLIND_DEBUG" ))){
			System.out.println( "BLIND hero=" + hero.pos + " target=" + target + " dist=" + bestDist );
		}
		if (target >= 0){
			int step = PathFinder.getStep( hero.pos, target, walk );
			Action move = step < 0 ? null : toward( mask, hero.pos, step );
			if (move != null) return move;
		}
		int best = hero.pos;
		int bestMin = minDistance( level, hero.pos, enemies );
		int bestSum = sumDistance( level, hero.pos, enemies );
		for (int d : PathFinder.NEIGHBOURS8){
			int c = hero.pos + d;
			if (c < 0 || c >= level.length() || !walk[ c ]) continue;
			if (level.water[ c ] || level.avoid[ c ]) continue;
			if (level.plants.get( c ) instanceof Blindweed || level.plants.get( c ) instanceof Stormvine) continue;
			int min = minDistance( level, c, enemies );
			int sum = sumDistance( level, c, enemies );
			if (min > bestMin || (min == bestMin && sum > bestSum)){
				best = c;
				bestMin = min;
				bestSum = sum;
			}
		}
		if (best != hero.pos){
			Action move = toward( mask, hero.pos, best );
			if (move != null) return move;
		}
		if (legal( mask, Action.WAIT )) return Action.WAIT;
		return legal( mask, Action.SEARCH ) ? Action.SEARCH : null;
	}

	private static int minDistance( Level level, int cell, java.util.ArrayList<Mob> enemies ){
		int min = Integer.MAX_VALUE;
		for (Mob mob : enemies) min = Math.min( min, level.distance( cell, mob.pos ));
		return min;
	}

	private static int sumDistance( Level level, int cell, java.util.ArrayList<Mob> enemies ){
		int sum = 0;
		for (Mob mob : enemies) sum += level.distance( cell, mob.pos );
		return sum;
	}

	public static boolean endgameRush;

	private static Action yogMinionStep( float[] mask ){
		if (Dungeon.depth < 25 || !Dungeon.bossLevel()) return null;
		if (endgameRush){
			for (Mob mob : Dungeon.level.mobs){
				if (mob instanceof YogDzewa && mob.isAlive() && !Tactics.invulnerable( mob ) && ((YogDzewa) mob).phase() > 0) return null;
			}
		}
		Hero hero = Dungeon.hero;
		Mob target = null;
		int best = Integer.MAX_VALUE;
		for (Mob mob : Dungeon.level.mobs){
			if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY || mob instanceof YogDzewa
					|| Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
			if (mob.state != null && mob.state.getClass().getSimpleName().equals( "Sleeping" )) continue;
			if (mob.pos == hero.pos) continue;
			boolean fist = mob instanceof YogFist;
			int d = Dungeon.level.distance( hero.pos, mob.pos );
			if (!fist && d > 2) continue;
			int key = fist ? d : 100 + d;
			if (target == null || key < best || (key == best && mob.state == mob.HUNTING && target.state != target.HUNTING)){
				target = mob;
				best = key;
			}
		}
		if (target == null) return null;
		if (Dungeon.level.adjacent( target.pos, hero.pos )) return toward( mask, hero.pos, target.pos );
		return Tactics.approach( mask, target );
	}

	private static Action yogStrike( float[] mask ){
		Mob yog = null;
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof YogDzewa && mob.isAlive()
					&& (!Tactics.invulnerable( mob ) || ((YogDzewa) mob).phase() == 0)){
				yog = mob;
				break;
			}
		}
		if (yog == null) return null;
		if (((YogDzewa) yog).phase() == 0) return Tactics.approach( mask, yog );
		Hero hero = Dungeon.hero;
		if (!endgameRush){
			int adjacent = 0;
			int count = hero.visibleEnemies();
			for (int i = 0; i < count; i++){
				Mob mob = hero.visibleEnemy( i );
				if (!mob.isAlive() || mob instanceof YogDzewa || Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
				if (Dungeon.level.adjacent( mob.pos, hero.pos )) adjacent++;
			}
			if (adjacent >= 1) return null;
		}
		Action hit = toward( mask, hero.pos, yog.pos );
		if (hit != null) return hit;
		return Tactics.approach( mask, yog );
	}

	private static Action dm300SealStep( float[] mask ){
		if (Dungeon.depth != 15) return null;
		Level level = Dungeon.level;
		if (!(level instanceof CavesBossLevel) || level.locked) return null;
		int gatePos = CavesBossLevel.gate.left + CavesBossLevel.gate.top * level.width();
		if (level.map[ gatePos ] != Terrain.CUSTOM_DECO) return null;
		Mob nearest = null;
		int best = Integer.MAX_VALUE;
		for (Mob mob : level.mobs){
			if (mob instanceof Pylon && mob.isAlive() && mob.alignment == Char.Alignment.NEUTRAL){
				int d = level.distance( Dungeon.hero.pos, mob.pos );
				if (d < best){
					best = d;
					nearest = mob;
				}
			}
		}
		return nearest == null ? null : Tactics.approach( mask, nearest );
	}

	private static Action bossRush( float[] mask ){
		Hero hero = Dungeon.hero;
		if (hero.rooted || foeBeside()) return null;
		Mob boss = null;
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof YogDzewa && mob.isAlive() && !Tactics.invulnerable( mob )){
				boss = mob;
				break;
			}
		}
		if (boss == null) return null;
		Level level = Dungeon.level;
		Action hit = toward( mask, hero.pos, boss.pos );
		if (hit != null) return hit;
		int step = PathFinder.getStep( hero.pos, boss.pos, Travel.passThrough( level ) );
		if (step >= 0){
			Action move = toward( mask, hero.pos, step );
			if (move != null) return move;
		}
		int width = level.width();
		int bestDist = level.distance( hero.pos, boss.pos );
		Action best = null;
		for (Action a : Action.values()){
			if (!a.directional() || !legal( mask, a )) continue;
			int n = hero.pos + a.dx + a.dy * width;
			if (n < 0 || n >= level.length()) continue;
			int dist = level.distance( n, boss.pos );
			if (dist < bestDist){
				bestDist = dist;
				best = a;
			}
		}
		return best;
	}

	private static Action lureFist( float[] mask ){
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		Mob fist = null, yog = null;
		for (Mob mob : level.mobs){
			if (!mob.isAlive()) continue;
			if (mob instanceof YogDzewa) yog = mob;
			else if (mob instanceof YogFist && Tactics.invulnerable( mob )
					&& (fist == null || level.distance( hero.pos, mob.pos ) < level.distance( hero.pos, fist.pos ))) fist = mob;
		}
		if (fist == null || yog == null) return null;
		int heroPos = hero.pos;
		if (hero.rooted) return legal( mask, Action.SEARCH ) ? Action.SEARCH : (legal( mask, Action.WAIT ) ? Action.WAIT : null);
		if (level.distance( heroPos, fist.pos ) > 5 && level.distance( heroPos, yog.pos ) > 5) return null;
		int yogPos = level.exit() + 3 * level.width();
		int heroDist = level.distance( heroPos, yogPos );
		boolean fistSeesHero = new Ballistica( fist.pos, heroPos, Ballistica.MAGIC_BOLT ).collisionPos == heroPos;
		if (heroDist >= FIST_LURE_DISTANCE && (endgameRush ? fistSeesHero : !fistSeesHero)){
			return legal( mask, Action.SEARCH ) ? Action.SEARCH : (legal( mask, Action.WAIT ) ? Action.WAIT : null);
		}
		boolean[] walk = Travel.passThrough( level );
		for (Mob mob : level.mobs) walk[ mob.pos ] = false;
		PathFinder.buildDistanceMap( heroPos, walk );
		int best = heroPos;
		int bestScore = Integer.MAX_VALUE;
		for (int c = 0; c < level.length(); c++){
			if (PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
			if (level.distance( c, yogPos ) < FIST_LURE_DISTANCE) continue;
			boolean seesFist = new Ballistica( fist.pos, c, Ballistica.MAGIC_BOLT ).collisionPos == c;
			if (endgameRush ? !seesFist : seesFist) continue;
			int score = PathFinder.distance[ c ] * 8 + (adjacentEnemy( level, c ) ? 1000 : 0);
			if (score < bestScore){
				bestScore = score;
				best = c;
			}
		}
		if (best != heroPos){
			int step = PathFinder.getStep( heroPos, best, walk );
			Action move = step < 0 ? null : toward( mask, heroPos, step );
			if (move != null) return move;
		}
		if (heroDist < FIST_LURE_DISTANCE){
			int bestDist = heroDist;
			for (int d : PathFinder.NEIGHBOURS8){
				int n = heroPos + d;
				if (n < 0 || n >= level.length() || !walk[ n ]) continue;
				int dist = level.distance( n, yogPos );
				if (dist > bestDist && dist <= FIST_LURE_DISTANCE){
					bestDist = dist;
					best = n;
				}
			}
			if (best != heroPos){
				Action move = toward( mask, heroPos, best );
				if (move != null) return move;
			}
		}
		return legal( mask, Action.SEARCH ) ? Action.SEARCH : (legal( mask, Action.WAIT ) ? Action.WAIT : null);
	}

	private static boolean[] rockDanger(){
		Level level = Dungeon.level;
		if (level == null) return null;
		boolean[] danger = new boolean[ level.length() ];
		boolean any = false;
		for (Char ch : Actor.chars()){
			for (DelayedRockFall rock : ch.buffs( DelayedRockFall.class )){
				int[] cells = rock.rockPositions();
				if (cells == null) continue;
				for (int c : cells){
					if (c >= 0 && c < danger.length){
						danger[ c ] = true;
						any = true;
					}
				}
			}
			for (Tengu.BombAbility bomb : ch.buffs( Tengu.BombAbility.class )){
				if (bomb.bombPos < 0 || bomb.bombPos >= danger.length) continue;
				PathFinder.buildDistanceMap( bomb.bombPos, BArray.not( level.solid, null ), 2 );
				for (int c = 0; c < danger.length; c++){
					if (PathFinder.distance[ c ] < Integer.MAX_VALUE){
						danger[ c ] = true;
						any = true;
					}
				}
			}
			for (Tengu.ShockerAbility shocker : ch.buffs( Tengu.ShockerAbility.class )){
				if (shocker.shockerPos < 0 || shocker.shockerPos >= danger.length) continue;
				for (int i : PathFinder.NEIGHBOURS9){
					int c = shocker.shockerPos + i;
					if (c >= 0 && c < danger.length && level.insideMap( c )){
						danger[ c ] = true;
						any = true;
					}
				}
			}
		}
		if (level.blobs != null && (level.blobs.containsKey( Tengu.FireAbility.FireBlob.class )
				|| level.blobs.containsKey( Tengu.ShockerAbility.ShockerBlob.class ))){
			for (int c = 0; c < danger.length; c++){
				if (Blob.volumeAt( c, Tengu.FireAbility.FireBlob.class ) > 0
						|| Blob.volumeAt( c, Tengu.ShockerAbility.ShockerBlob.class ) > 0){
					danger[ c ] = true;
					any = true;
				}
			}
		}
		return any ? danger : null;
	}

	private static Action rockEscapeStep( float[] mask ){
		boolean[] danger = rockDanger();
		if (danger == null || !danger[ Dungeon.hero.pos ]) return null;
		Level level = Dungeon.level;
		boolean[] walk = Tactics.walkable( level );
		for (int d : PathFinder.NEIGHBOURS8){
			int c = Dungeon.hero.pos + d;
			if (c < 0 || c >= level.length() || !walk[ c ] || danger[ c ] || Actor.findChar( c ) != null) continue;
			Action step = toward( mask, Dungeon.hero.pos, c );
			if (step != null) return step;
		}
		return null;
	}

	private static Action avoidRockMove( Action action, float[] mask ){
		if (action == null || !action.directional()) return action;
		boolean[] danger = rockDanger();
		if (danger == null) return action;
		Level level = Dungeon.level;
		int dest = Dungeon.hero.pos + action.dx + action.dy * level.width();
		if (dest < 0 || dest >= danger.length || !danger[ dest ]) return action;
		if (Actor.findChar( dest ) != null) return action;
		return legal( mask, Action.WAIT ) ? Action.WAIT : action;
	}

	private static Action dm300Start( float[] mask ){
		if (Dungeon.depth != 15 || !Dungeon.bossLevel()) return null;
		if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel){
			int gate = com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel.gate.left
					+ com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel.gate.top * Dungeon.level.width();
			if (!Dungeon.level.solid[ gate ]) return null;
		}
		Hero hero = Dungeon.hero;
		Mob pylon = null;
		for (Mob mob : Dungeon.level.mobs){
			if (!mob.isAlive()) continue;
			if (mob instanceof DM300) return null;
			if (mob instanceof Pylon && (pylon == null
					|| Dungeon.level.distance( hero.pos, mob.pos ) < Dungeon.level.distance( hero.pos, pylon.pos ))) pylon = mob;
		}
		if (pylon == null) return null;
		Action step = Tactics.approach( mask, pylon );
		if (step != null) return step;
		return toward( mask, hero.pos, pylon.pos );
	}

	private static Action dm300Approach( float[] mask, Mob boss ){
		Level level = Dungeon.level;
		Hero hero = Dungeon.hero;
		Action hit = toward( mask, hero.pos, boss.pos );
		if (hit != null) return hit;
		boolean[] raw = new boolean[ level.length() ];
		for (int c = 0; c < raw.length; c++) raw[ c ] = level.passable[ c ];
		for (Mob mob : level.mobs) if (mob.pos >= 0 && mob.pos < raw.length) raw[ mob.pos ] = false;
		PathFinder.buildDistanceMap( hero.pos, raw, 1000 );
		int best = -1;
		for (int d : PathFinder.NEIGHBOURS8){
			int cell = boss.pos + d;
			if (cell < 0 || cell >= raw.length || !raw[ cell ] || Actor.findChar( cell ) != null) continue;
			if (PathFinder.distance[ cell ] == Integer.MAX_VALUE) continue;
			if (best < 0 || PathFinder.distance[ cell ] < PathFinder.distance[ best ]) best = cell;
		}
		if (best < 0) return null;
		int step = PathFinder.getStep( hero.pos, best, raw );
		return step < 0 ? null : toward( mask, hero.pos, step );
	}

	private static Mob bossTarget(){
		Mob boss = null, invulnerable = null, pylon = null, summon = null;
		Hero hero = Dungeon.hero;
		boolean shielded = false;
		for (Mob mob : Dungeon.level.mobs){
			if (mob.isAlive() && mob instanceof DwarfKing && mob.buff( DwarfKing.DKBarrior.class ) != null) shielded = true;
		}
		for (Mob mob : Dungeon.level.mobs){
			if (!mob.isAlive() || Tactics.leftAlone( mob )) continue;
			if (shielded && mob.alignment == Char.Alignment.ENEMY && !mob.hasProperty( Char.Property.BOSS )
					&& !(mob instanceof Pylon)
					&& (summon == null || Dungeon.level.distance( hero.pos, mob.pos ) < Dungeon.level.distance( hero.pos, summon.pos ))) summon = mob;
			if (mob instanceof Pylon && dm300Alive() && mob.state == mob.HUNTING
					&& (pylon == null || Dungeon.level.distance( hero.pos, mob.pos ) < Dungeon.level.distance( hero.pos, pylon.pos ))) pylon = mob;
			if (Tactics.invulnerable( mob )){
				if (mob instanceof YogFist){
					if (invulnerable == null || Dungeon.level.distance( hero.pos, mob.pos ) < Dungeon.level.distance( hero.pos, invulnerable.pos )) invulnerable = mob;
				} else if (mob instanceof YogDzewa && invulnerable == null) invulnerable = mob;
				continue;
			}
			if (mob instanceof YogFist) return mob;
			if (mob instanceof DM300 && ((DM300) mob).isSupercharged()) continue;
			if ((mob.hasProperty( Char.Property.BOSS ) && mob.state == mob.HUNTING)
					|| (mob instanceof DM300 && mob.state != mob.SLEEPING)){
				if (boss == null || Dungeon.level.distance( hero.pos, mob.pos ) < Dungeon.level.distance( hero.pos, boss.pos )) boss = mob;
			}
		}
		if (shielded && summon != null) return summon;
		if (pylon != null) return pylon;
		return boss != null ? boss : invulnerable;
	}

	public static boolean spot( Level level, int c, java.util.BitSet done, boolean nearUnknown ){
		for (int d : PathFinder.NEIGHBOURS4){
			int w = c + d;
			if (w < 0 || w >= level.length() || done.get( w ) || level.passable[ w ] || !Travel.known( level, w )) continue;
			if (!nearUnknown || bordersUnknown( level, w )) return true;
		}
		return false;
	}

	private static int searchSpot( Level level, int hero, java.util.BitSet done, boolean nearUnknown ){
		PathFinder.buildDistanceMap( hero, Travel.passThroughView( level ) );
		int best = -1;
		for (int c = 0; c < level.length(); c++){
			if (PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
			if (best >= 0 && PathFinder.distance[ c ] >= PathFinder.distance[ best ]) continue;
			if (spot( level, c, done, nearUnknown )) best = c;
		}
		return best;
	}

	private static boolean bordersUnknown( Level level, int cell ){
		for (int d : PathFinder.NEIGHBOURS8){
			int n = cell + d;
			if (n >= 0 && n < level.length() && !Travel.known( level, n )) return true;
		}
		return false;
	}

	private static int danger( Level level, int cell, boolean[] hazards ){
		int danger = 0;
		if (hazards[ cell ]) danger += 10;
		boolean immune = Dungeon.hero != null && Dungeon.hero.buff( BlobImmunity.class ) != null;
		if (!immune){
			if (Travel.harmful( level, cell )) danger += 100;
			for (int d : PathFinder.NEIGHBOURS8){
				int n = cell + d;
				if (n >= 0 && n < level.length() && Travel.harmful( level, n )) danger += 1;
			}
		}
		return danger;
	}

	private static Action escape( float[] mask ){
		Level level = Dungeon.level;
		Hero hero = Dungeon.hero;
		int pos = hero.pos;
		boolean[] hazards = Travel.hazards( level );
		int here = danger( level, pos, hazards );
		if (here == 0) return null;
		boolean[] open = Tactics.evasiveWalk( level );
		for (Mob mob : level.mobs) if (mob.pos >= 0 && mob.pos < open.length && mob.pos != pos) open[ mob.pos ] = false;
		PathFinder.buildDistanceMap( pos, open );
		int best = -1, bestDanger = here;
		for (int c = 0; c < open.length; c++){
			if (c == pos || PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
			int d = danger( level, c, hazards );
			if (d >= bestDanger) continue;
			if (best < 0 || d < bestDanger || PathFinder.distance[ c ] < PathFinder.distance[ best ]){
				best = c;
				bestDanger = d;
			}
		}
		if (best >= 0){
			Action step = toward( mask, pos, PathFinder.getStep( pos, best, open ) );
			if (step != null) return step;
		}
		int fallback = -1, fallbackDanger = Integer.MAX_VALUE;
		for (int d : PathFinder.NEIGHBOURS8){
			int c = pos + d;
			if (c < 0 || c >= level.length() || !level.passable[ c ] || !Travel.known( level, c )) continue;
			if (Actor.findChar( c ) != null) continue;
			com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap trap = level.traps.get( c );
			if (trap != null && trap.active) continue;
			int dgr = danger( level, c, hazards );
			if (fallback < 0 || dgr < fallbackDanger){ fallback = c; fallbackDanger = dgr; }
		}
		return fallback < 0 ? null : toward( mask, pos, fallback );
	}

	static Action toward( float[] mask, int hero, int step ){
		int width = Dungeon.level.width();
		for (Action a : Action.values()){
			if (a.directional() && step >= 0 && hero + a.dx + a.dy * width == step && legal( mask, a )) return a;
		}
		return null;
	}

	private static boolean approaching(){
		Hero hero = Dungeon.hero;
		int pos = hero.pos;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!mob.isAlive() || mob.state != mob.HUNTING) continue;
			if (Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
			if (mob.hasProperty( Char.Property.BOSS ) || Tactics.ranged( mob )) continue;
			if (Dungeon.level.distance( mob.pos, pos ) == 2) return true;
		}
		return false;
	}

	private static Action attack( float[] mask ){
		return Tactics.strike( mask );
	}

	private static boolean unknownPotion( Item item ){
		return item instanceof Potion && !((Potion) item).isKnown();
	}

	private static boolean holdsUnknownPotion(){
		for (Item item : Dungeon.hero.belongings.backpack.items) if (unknownPotion( item )) return true;
		return false;
	}

	private static int identifyScore( Item item, Hero hero ){
		if (item == null || item.isIdentified()) return 0;
		if (item instanceof Armor){
			Armor worn = hero.belongings.armor();
			if (worn != null && worn != item && ((Armor) item).tier < worn.tier) return 0;
			return 400 + ((Armor) item).tier * 10;
		}
		if (item instanceof MeleeWeapon && !(item instanceof MagesStaff)){
			MeleeWeapon weapon = (MeleeWeapon) item;
			double score = weaponScore( weapon, hero );
			if (score <= 0) return 0;
			Object held = hero.belongings.weapon();
			if (held instanceof MeleeWeapon && held != weapon && !(held instanceof MagesStaff)
					&& score < weaponScore( (MeleeWeapon) held, hero )) return 0;
			return 300 + weapon.tier * 10;
		}
		if (item instanceof Ring) return 200;
		if (item instanceof Artifact) return 150;
		if (item instanceof Wand) return 100;
		return 0;
	}

	private static boolean holdsIdentifyTarget( Hero hero ){
		for (Item item : hero.belongings.backpack.items) if (identifyScore( item, hero ) > 0) return true;
		return holdsUnknownPotion();
	}

	private static boolean foeBeside(){
		Hero hero = Dungeon.hero;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.isAlive() && Dungeon.level.adjacent( mob.pos, hero.pos ) && !Tactics.leftAlone( mob )
					&& !Tactics.invulnerable( mob ) && !(mob instanceof DM300 && ((DM300) mob).isSupercharged())) return true;
		}
		return false;
	}

	private static boolean superchargedBoss(){
		for (Mob mob : Dungeon.level.mobs){
			if (mob.isAlive() && mob instanceof DM300 && ((DM300) mob).isSupercharged()) return true;
		}
		return false;
	}

	private static int blinkSlot( SPDEnv env ){
		float[] mask = env.slotMask();
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++){
			if (mask[ i ] > 0.5f && slots.get( i ) instanceof StoneOfBlink) return i;
		}
		return -1;
	}

	private static int blinkCell( int pylon ){
		Level level = Dungeon.level;
		Hero hero = Dungeon.hero;
		if (level == null || hero == null) return -1;
		int best = -1;
		int bestDist = Integer.MAX_VALUE;
		for (int c = 0; c < level.length(); c++){
			if (c == hero.pos || !level.passable[ c ] || level.solid[ c ] || level.avoid[ c ]) continue;
			if (Actor.findChar( c ) != null) continue;
			int dist = level.distance( c, pylon );
			if (dist >= bestDist) continue;
			if (new Ballistica( hero.pos, c, Ballistica.PROJECTILE ).collisionPos != c) continue;
			best = c;
			bestDist = dist;
			if (dist <= 1) break;
		}
		return best;
	}

	private static boolean dm300Alive(){
		for (Mob mob : Dungeon.level.mobs) if (mob.isAlive() && mob instanceof DM300) return true;
		return false;
	}

	private static boolean bossHunting(){
		Hero hero = Dungeon.hero;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.isAlive() && mob.state == mob.HUNTING && mob.hasProperty( Char.Property.BOSS )) return true;
		}
		for (Mob mob : Dungeon.level.mobs){
			if (mob.isAlive() && mob instanceof DM300) return true;
		}
		return false;
	}

	private static boolean dying(){
		return Dungeon.hero.HP * (bossHunting() ? 2 : 3) <= Dungeon.hero.HT;
	}

	private static boolean needsHeal(){
		Hero hero = Dungeon.hero;
		boolean afflicted = hero.buff( Bleeding.class ) != null || hero.buff( Poison.class ) != null;
		if (afflicted && hero.HP * 5 <= hero.HT * 3) return true;
		int count = hero.visibleEnemies();
		boolean threatened = false;
		int threats = 0, adjacent = 0;
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.isAlive() && mob.state == mob.HUNTING && !Tactics.leftAlone( mob ) && !Tactics.invulnerable( mob)){
				threatened = true;
				threats++;
				if (Dungeon.level.adjacent( mob.pos, hero.pos )) adjacent++;
			}
		}
		if (!threatened) return Dungeon.depth >= 25 && Dungeon.bossLevel() && hero.isStarving() && hero.HP * 5 <= hero.HT * 2;
		return dying() || (hero.HP * 5 <= hero.HT * 2 && (foeBeside() || threats >= 2))
				|| (hero.HP * 2 <= hero.HT && adjacent >= 2);
	}

	private static int levitationSlot( SPDEnv env ){
		float[] mask = env.slotMask();
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] > 0.5f && item instanceof PotionOfLevitation) return i;
		}
		return -1;
	}

	private static int healSlot( SPDEnv env ){
		float[] mask = env.slotMask();
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		int fallback = -1, unknown = -1;
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof PotionOfHealing && ((Potion) item).isKnown()) return i;
			if (item instanceof Waterskin && !((Waterskin) item).isEmpty()) fallback = i;
			if (unknownPotion( item ) && unknown < 0) unknown = i;
		}
		if (fallback >= 0) return fallback;
		if (bossHunting() || !dying()) return -1;
		return foeBeside() ? unknown : -1;
	}

	private int useSlot( SPDEnv env ){
		int pick = needsHeal() ? healSlot( env ) : -1;
		if (pick < 0 && bossHunting()) pick = Tactics.bossWeaponSlot( env );
		if (pick < 0 && noThreats( Dungeon.hero )) pick = improveSlot( env );
		if (pick < 0) pick = rangedSlot( env );
		if (pick < 0 && approaching() && ClassKit.cloakReady( Dungeon.hero )) pick = slotOf( env, CloakOfShadows.class );
		if (pick < 0) pick = improveSlot( env );
		if (pick < 0) pick = CombatItems.defensiveSlot( env );
		if (pick < 0){
			CombatItems.Throw thrown = CombatItems.throwSlot( env );
			if (thrown != null){
				throwTarget = thrown.target;
				pick = thrown.slot;
			}
		}
		if (pick < 0) pick = foodSlot( env );
		return pick;
	}

	public void executed( SPDEnv env, Action action, int secondary ){
		if (env.mode() != com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode.TARGETING
				|| action != Action.USE || secondary < ActionMapper.ADJACENT_COUNT) return;
		com.shatteredpixel.shatteredpixeldungeon.actors.Char aimed = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(
				env.mapper().targetCell( secondary ));
		if (aimed == null) return;
		Integer before = hpWhenShot.put( aimed.id(), aimed.HP );
		shotsWithoutDamage.merge( aimed.id(), before != null && before == aimed.HP ? 1 : -shotsWithoutDamage.getOrDefault( aimed.id(), 0 ), Integer::sum );
	}

	public boolean futile( Mob mob ){
		return shotsWithoutDamage.getOrDefault( mob.id(), 0 ) >= FUTILE_SHOTS && hpWhenShot.getOrDefault( mob.id(), -1 ) == mob.HP;
	}

	private static int aimSeat( SPDEnv env, Mob target ){
		for (int i = ActionMapper.ADJACENT_COUNT; target != null && i < ActionMapper.SELF_TARGET; i++){
			if (env.mapper().targetCell( i ) == target.pos) return i;
		}
		return -1;
	}

	private static int aimSeatCell( SPDEnv env, int cell ){
		for (int i = 0; i < ActionMapper.TARGET_COUNT; i++){
			if (env.mapper().targetCell( i ) == cell) return i;
		}
		return -1;
	}

	private Mob aimed(){
		Mob far = shootable();
		if (far != null) return far;
		Mob blow = ClassKit.staffBlowTarget( Dungeon.hero );
		return blow != null ? blow : adjacentWandTarget();
	}

	private int rangedSlot( SPDEnv env ){
		Mob far = shootable();
		Mob near = far == null ? adjacentWandTarget() : null;
		Mob target = far != null ? far : (near != null ? near : ClassKit.staffBlowTarget( Dungeon.hero ));
		if (aimSeat( env, target ) < 0) return -1;
		float[] mask = env.slotMask();
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof MagesStaff){
				Wand imbued = ((MagesStaff) item).wand();
				if (imbued != null && imbued.curCharges > 0) return i;
				continue;
			}
			if (far == null && near == null) continue;
			boolean pushBoss = target instanceof DM300 && ((DM300) target).isSupercharged();
			if (pushBoss){
				if (item instanceof WandOfBlastWave && ((Wand) item).curCharges > 0) return i;
				continue;
			}
			if (target instanceof DM300 && item instanceof WandOfBlastWave) continue;
			if (far != null && (item instanceof SpiritBow || item instanceof MissileWeapon || ClassKit.usefulSpell( item, Dungeon.hero )
					|| ClassKit.lunges( item, Dungeon.hero, shootable() ))) return i;
			if (item instanceof Wand && ((Wand) item).curCharges > 0){
				if (Dungeon.bossLevel( Dungeon.depth + 1 ) && !Dungeon.bossLevel() && Dungeon.hero.HP * 2 > Dungeon.hero.HT) continue;
				if (item instanceof WandOfBlastWave && target instanceof Pylon) continue;
				return i;
			}
		}
		return -1;
	}

	private Mob adjacentWandTarget(){
		Hero hero = Dungeon.hero;
		Mob best = null;
		java.util.ArrayList< Mob > enemies = enemyTargets();
		for (int i = 0; i < enemies.size(); i++){
			Mob mob = enemies.get( i );
			if (!mob.isAlive() || !Dungeon.level.adjacent( hero.pos, mob.pos ) || futile( mob )) continue;
			if (Travel.peaceful( mob ) || Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
			if (mob instanceof Pylon) continue;
			if ((mob.state == mob.SLEEPING || mob.state == mob.WANDERING) && !(mob instanceof DM300)) continue;
			if (mob instanceof DM300 && ((DM300) mob).isSupercharged() && !hasBlastWave( hero )) continue;
			if (Tactics.guardian( mob ) != null) continue;
			if (new Ballistica( hero.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos != mob.pos) continue;
			if (!preferWand( hero, mob )) continue;
			if (best == null || mob.HP < best.HP) best = mob;
		}
		return best;
	}

	private static java.util.ArrayList< Mob > enemyTargets(){
		Hero hero = Dungeon.hero;
		java.util.ArrayList< Mob > enemies = new java.util.ArrayList<>();
		java.util.HashSet< Integer > seen = new java.util.HashSet<>();
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.alignment != Char.Alignment.ENEMY) continue;
			if (seen.add( mob.pos )) enemies.add( mob );
		}
		if (hero.buff( MindVision.class ) != null){
			for (Mob mob : hero.mindVisionEnemies){
				if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY || mob.invisible != 0) continue;
				if (!seen.add( mob.pos )) continue;
				if (new Ballistica( hero.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos != mob.pos) continue;
				enemies.add( mob );
			}
		}
		return enemies;
	}

	private static boolean preferWand( Hero hero, Mob mob ){
		if (mob instanceof DM300) return true;
		if (mob.hasProperty( Char.Property.BOSS )) return false;
		if (hero.attackSkill( mob ) < mob.defenseSkill( hero )) return true;
		return hero.HP * 2 <= hero.HT;
	}

	private static boolean hasBlastWave( Hero hero ){
		for (Item item : hero.belongings.backpack.items){
			if (item instanceof WandOfBlastWave && ((Wand) item).curCharges > 0) return true;
		}
		return false;
	}

	private Mob shootable(){
		Hero hero = Dungeon.hero;
		Mob best = null;
		java.util.ArrayList< Mob > enemies = enemyTargets();
		int bestScore = Integer.MAX_VALUE;
		for (int i = 0; i < enemies.size(); i++){
			Mob mob = enemies.get( i );
			int range = Dungeon.level.distance( hero.pos, mob.pos );
			if (!mob.isAlive() || range < 2 || futile( mob ) || Travel.peaceful( mob )) continue;
			if (Tactics.invulnerable( mob )) continue;
			if ((mob.state == mob.SLEEPING || mob.state == mob.WANDERING) && !(mob instanceof DM300)) continue;
			if (mob instanceof DM300 && ((DM300) mob).isSupercharged()) continue;
			if (Tactics.guardian( mob ) != null) continue;
			if (new Ballistica( hero.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos != mob.pos) continue;
			int score = range + (mob instanceof YogFist && Dungeon.depth == 25 ? -1000 : 0);
			if (best == null || score < bestScore){
				best = mob;
				bestScore = score;
			}
		}
		return best;
	}

	private int improveSlot( SPDEnv env ){
		float[] mask = env.slotMask();
		Hero hero = Dungeon.hero;
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int utility = CombatItems.improveSlot( env );
		if (utility >= 0) return utility;
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof Scroll && !(item instanceof ScrollOfRemoveCurse) && scrollBlocked( hero )) continue;
			if (item instanceof ScrollOfIdentify && ((Scroll) item).isKnown() && holdsIdentifyTarget( hero )) return i;
			if (tried.contains( item )) continue;
			if (item instanceof TengusMask && hero.subClass == HeroSubClass.NONE) return i;
			if (item instanceof KingsCrown && hero.armorAbility == null && hero.belongings.armor() != null) return i;
			if (item instanceof StoneOfEnchantment && enchantTarget( hero ) != null) return i;
			if (item instanceof PotionOfStrength && item.isIdentified()) return i;
			if (item instanceof ScrollOfRemoveCurse && hasCursedEquipped( hero )) return i;
			if (item instanceof ScrollOfUpgrade || (item instanceof Scroll && !((Scroll) item).isKnown())) return i;
			if (item instanceof Armor && betterArmor( (Armor) item, hero )) return i;
			if (item instanceof MeleeWeapon && betterWeapon( (MeleeWeapon) item, hero )) return i;
			if (item instanceof Ring && betterRing( (Ring) item, hero )) return i;
			if (item instanceof Artifact && betterArtifact( (Artifact) item, hero )) return i;
			if (unknownPotion( item ) && hero.HP >= hero.HT && Dungeon.level.water[ hero.pos ]) return i;
		}
		return -1;
	}

	static boolean equipment( Item item ){
		return item instanceof Armor || item instanceof MeleeWeapon || item instanceof Ring || item instanceof Artifact;
	}

	static double weaponScore( MeleeWeapon weapon, Hero hero ){
		if (weapon instanceof MagesStaff) return -1;
		double average = (weapon.min() + weapon.max()) / 2.0;
		double delay = Math.max( 0.1, weapon.delayFactor( hero ) );
		int diff = weapon.STRReq() - hero.STR();
		double accuracy = diff > 0 ? 1.0 / Math.pow( 1.5, diff ) : 1.0;
		return average / delay * accuracy;
	}

	private static Item enchantTarget( Hero hero ){
		Item weapon = hero.belongings.weapon();
		if (weapon instanceof Weapon && ((Weapon) weapon).enchantment == null
				&& !(weapon.cursedKnown && weapon.cursed)) return weapon;
		Armor armor = hero.belongings.armor();
		if (armor != null && armor.glyph == null && !(armor.cursedKnown && armor.cursed)) return armor;
		return null;
	}

	private static boolean scrollBlocked( Hero hero ){
		UnstableSpellbook.bookRecharge charge = hero.buff( UnstableSpellbook.bookRecharge.class );
		return charge != null && charge.isCursed();
	}

	static boolean hasCursedEquipped( Hero hero ){
		if (scrollBlocked( hero )) return true;
		Item[] worn = { hero.belongings.armor(), hero.belongings.weapon(), hero.belongings.ring(),
				hero.belongings.artifact(), hero.belongings.misc() };
		for (Item item : worn) if (item != null && item.cursedKnown && item.cursed) return true;
		return false;
	}

	static boolean betterWeapon( MeleeWeapon weapon, Hero hero ){
		if (weapon.cursedKnown && weapon.cursed) return false;
		Object held = hero.belongings.weapon();
		if (held instanceof Item && ((Item) held).cursedKnown && ((Item) held).cursed) return false;
		if (hero.heroClass == HeroClass.MAGE && held instanceof MagesStaff && !bossHunting()) return false;
		if (weapon instanceof MagesStaff) return false;
		double candidate = weaponScore( weapon, hero );
		if (candidate <= 0) return false;
		if (held instanceof MeleeWeapon && !(held instanceof MagesStaff)){
			return candidate > weaponScore( (MeleeWeapon) held, hero ) * 1.02;
		}
		return true;
	}

	static double armorScore( Armor armor, Hero hero ){
		double dr = (armor.DRMin() + armor.DRMax()) / 2.0;
		int diff = armor.STRReq() - hero.STR();
		if (diff > 0) dr = Math.max( 0, dr - 2.0 * diff );
		double speed = diff > 0 ? 1.0 / Math.pow( 1.2, diff ) : 1.0;
		return dr * speed + armor.tier * 0.01;
	}

	static boolean betterArmor( Armor armor, Hero hero ){
		Armor worn = hero.belongings.armor();
		if (armor.cursedKnown && armor.cursed) return false;
		if (worn != null && worn.cursedKnown && worn.cursed) return false;
		double candidate = armorScore( armor, hero );
		if (candidate <= 0) return false;
		return worn == null || candidate > armorScore( worn, hero ) * 1.02;
	}

	static boolean betterRing( Ring ring, Hero hero ){
		if (ring.cursedKnown && ring.cursed) return false;
		if (ring.isEquipped( hero )) return false;
		Ring worn = hero.belongings.ring();
		Item misc = hero.belongings.misc();
		if (worn != null && worn.cursedKnown && worn.cursed) return false;
		boolean room = worn == null || misc == null || (misc instanceof Artifact && hero.belongings.artifact() == null);
		if (!room) return false;
		if (worn == null) return true;
		if (misc instanceof Ring) return false;
		double candidate = ring.level() + (ring.isIdentified() ? 1.5 : 0.5);
		double existing = worn.level() + (worn.isIdentified() ? 1.5 : 0.5);
		return candidate > existing || misc == null;
	}

	static boolean betterArtifact( Artifact artifact, Hero hero ){
		if (artifact.cursedKnown && artifact.cursed) return false;
		if (artifact.isEquipped( hero )) return false;
		Artifact worn = hero.belongings.artifact();
		Item misc = hero.belongings.misc();
		if (worn != null && worn.cursedKnown && worn.cursed) return false;
		if (hero.heroClass == HeroClass.ROGUE && worn instanceof CloakOfShadows) return false;
		boolean room = worn == null || misc == null || (misc instanceof Ring && hero.belongings.ring() == null);
		if (!room) return false;
		if (worn == null) return true;
		if (misc instanceof Artifact) return false;
		return true;
	}

	private static boolean oneUpgradeShort( Item item, Hero hero, boolean armour ){
		if (item == null || (item.cursedKnown && item.cursed)) return false;
		if (armour){
			Armor worn = hero.belongings.armor();
			return item instanceof Armor && worn != null && ((Armor) item).tier > worn.tier
					&& ((Armor) item).STRReq( item.level() + 1 ) <= hero.STR();
		}
		Object held = hero.belongings.weapon();
		return item instanceof MeleeWeapon && !(item instanceof MagesStaff) && held instanceof MeleeWeapon && !(held instanceof MagesStaff)
				&& ((MeleeWeapon) item).tier > ((MeleeWeapon) held).tier && ((MeleeWeapon) item).STRReq( item.level() + 1 ) <= hero.STR();
	}

	private int target( SPDEnv env ){
		float[] mask = env.slotMask();
		Hero hero = Dungeon.hero;
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		if (activeItem instanceof StoneOfEnchantment){
			Item want = enchantTarget( hero );
			int slot = slotOfItem( env, want );
			if (slot >= 0) return slot;
		}
		if (activeItem instanceof ScrollOfRemoveCurse){
			Item worn = hero.belongings.armor();
			int cursed = slotOfItem( env, worn );
			if (cursed >= 0 && ScrollOfRemoveCurse.uncursable( worn )) return cursed;
			worn = hero.belongings.weapon();
			cursed = slotOfItem( env, worn );
			if (cursed >= 0 && ScrollOfRemoveCurse.uncursable( worn )) return cursed;
			worn = hero.belongings.artifact();
			cursed = slotOfItem( env, worn );
			if (cursed >= 0 && ScrollOfRemoveCurse.uncursable( worn )) return cursed;
			worn = hero.belongings.misc();
			cursed = slotOfItem( env, worn );
			if (cursed >= 0 && ScrollOfRemoveCurse.uncursable( worn )) return cursed;
			for (int i = 0; i < n; i++){
				Item item = slots.get( i );
				if (mask[ i ] > 0.5f && item != null && ScrollOfRemoveCurse.uncursable( item )) return i;
			}
		}
		if (activeItem instanceof ScrollOfIdentify){
			int bestSlot = -1;
			int bestScore = 0;
			for (int i = 0; i < n; i++){
				if (mask[ i ] < 0.5f) continue;
				int score = identifyScore( slots.get( i ), hero );
				if (score > bestScore){
					bestScore = score;
					bestSlot = i;
				}
			}
			if (bestSlot >= 0) return bestSlot;
		}
		int first = -1;
		for (int i = 0; i < n; i++) if (mask[ i ] > 0.5f && unknownPotion( slots.get( i ))) return i;
		if (!(activeItem instanceof UnstableSpellbook)){
			for (boolean armour : new boolean[]{ true, false }){
				for (int i = 0; i < n; i++){
					if (mask[ i ] > 0.5f && oneUpgradeShort( slots.get( i ), hero, armour )) return i;
				}
			}
		}
		Item weapon = hero.belongings.weapon();
		Item armor = hero.belongings.armor();
		boolean armorFirst = armor instanceof Armor && weapon instanceof MeleeWeapon
				&& ((Armor) armor).tier > ((MeleeWeapon) weapon).tier;
		for (Item want : new Item[]{ armorFirst ? armor : weapon, armorFirst ? weapon : armor }){
			for (int i = 0; i < n; i++){
				if (mask[ i ] < 0.5f) continue;
				if (first < 0) first = i;
				if (want != null && slots.get( i ) == want) return i;
			}
		}
		return first;
	}

	private static int enchantStoneSlot( SPDEnv env ){
		if (enchantTarget( Dungeon.hero ) == null) return -1;
		float[] mask = env.slotMask();
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++){
			if (mask[ i ] > 0.5f && slots.get( i ) instanceof StoneOfEnchantment) return i;
		}
		return -1;
	}

	private int abilitySlot( SPDEnv env ){
		Hero hero = Dungeon.hero;
		ArmorAbility ability = hero.armorAbility;
		if (ability == null || ability.useTargeting()) return -1;
		Armor armor = hero.belongings.armor();
		if (!(armor instanceof ClassArmor)) return -1;
		ClassArmor classArmor = (ClassArmor) armor;
		if (classArmor.charge < ability.chargeUse( hero )) return -1;
		int slot = slotOfItem( env, classArmor );
		if (slot < 0) return -1;
		if (ability instanceof Endure){
			if (hero.buff( Endure.EndureTracker.class ) != null) return -1;
			if (Dungeon.depth == 25 && classArmor.charge < 100 && !adjacentYog() && yogBelow( 701 )) return -1;
			boolean low = Dungeon.depth >= 25 ? hero.HP * 2 <= hero.HT : hero.HP * 3 <= hero.HT * 2;
			boolean beside = foeBeside();
			if (!beside && hero.buff( Blindness.class ) != null){
				for (Mob mob : Dungeon.level.mobs){
					if (mob.isAlive() && mob.alignment == Char.Alignment.ENEMY && mob.state == mob.HUNTING
							&& !Tactics.leftAlone( mob ) && !Tactics.invulnerable( mob )
							&& Dungeon.level.adjacent( mob.pos, hero.pos )){
						beside = true;
						break;
					}
				}
			}
			if (beside && ((bossHunting() && Dungeon.depth < 25) || low)) return slot;
			return -1;
		}
		if (ability instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.ElementalBlast
				&& hero.belongings.getItem( MagesStaff.class ) == null) return -1;
		if (foeBeside() && (bossHunting() || hero.HP * 3 <= hero.HT * 2)) return slot;
		return -1;
	}

	private static boolean adjacentYog(){
		Hero hero = Dungeon.hero;
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof YogDzewa && mob.isAlive() && Dungeon.level.adjacent( mob.pos, hero.pos )) return true;
		}
		return false;
	}

	private static boolean yogBelow( int hp ){
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof YogDzewa && mob.isAlive() && mob.HP < hp) return true;
		}
		return false;
	}

	private int spellbookSlot( SPDEnv env ){
		int slot = slotOf( env, UnstableSpellbook.class );
		if (slot < 0 || (Dungeon.depth == 24 && spellbookDepth == Dungeon.depth)) return -1;
		if (endgameRush){
			for (Mob mob : Dungeon.level.mobs){
				if (mob.isAlive() && mob instanceof YogDzewa && ((YogDzewa) mob).phase() == 3) return -1;
			}
		}
		Item item = env.mapper().slot( slot );
		Hero hero = Dungeon.hero;
		if (!(item instanceof UnstableSpellbook) || !item.isEquipped( hero )) return -1;
		if (!item.actions( hero ).contains( UnstableSpellbook.AC_READ )) return -1;
		if (hero.buff( Blindness.class ) != null || hero.buff( MagicImmune.class ) != null) return -1;
		String status = item.status();
		if (status == null) return -1;
		int charge = 0;
		for (int i = 0; i < status.length(); i++){
			char c = status.charAt( i );
			if (c < '0' || c > '9') break;
			charge = charge * 10 + (c - '0');
		}
		if (charge <= 0) return -1;
		boolean shielded = false;
		for (Mob mob : Dungeon.level.mobs){
			if (mob.isAlive() && mob instanceof DwarfKing && mob.shielding() > 0) shielded = true;
		}
		if (Dungeon.depth == 25 && adjacentYog() && hero.visibleEnemies() <= 1 && hero.HP * 2 <= hero.HT) return -1;
		boolean danger = (bossHunting() && shielded) || (Dungeon.depth >= 24 && hero.HP * 2 <= hero.HT);
		return danger ? slot : -1;
	}

	private static int hourglassSlot( SPDEnv env ){
		int slot = slotOf( env, TimekeepersHourglass.class );
		if (slot < 0) return -1;
		Item item = env.mapper().slot( slot );
		Hero hero = Dungeon.hero;
		if (!(item instanceof TimekeepersHourglass) || !item.isEquipped( hero )) return -1;
		if (!item.actions( hero ).contains( TimekeepersHourglass.AC_ACTIVATE )) return -1;
		if (hero.buff( TimekeepersHourglass.timeFreeze.class ) != null
				|| hero.buff( TimekeepersHourglass.timeStasis.class ) != null) return -1;
		int count = hero.visibleEnemies();
		int threats = 0, adjacent = 0;
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.isAlive() && mob.state == mob.HUNTING && !Tactics.leftAlone( mob ) && !Tactics.invulnerable( mob )){
				threats++;
				if (Dungeon.level.adjacent( mob.pos, hero.pos )) adjacent++;
			}
		}
		boolean danger = (bossHunting() && adjacent > 0)
				|| (threats >= 2 && adjacent > 0 && hero.HP * 3 <= hero.HT * 2);
		return danger ? slot : -1;
	}

	private static int slotOfItem( SPDEnv env, Item wanted ){
		if (wanted == null) return -1;
		float[] mask = env.slotMask();
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++) if (mask[ i ] > 0.5f && slots.get( i ) == wanted) return i;
		return -1;
	}

	private static int slotOf( SPDEnv env, Class< ? extends Item > type ){
		float[] mask = env.slotMask();
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++) if (mask[ i ] > 0.5f && type.isInstance( slots.get( i ))) return i;
		return -1;
	}

	private static int foodSlot( SPDEnv env ){
		float[] mask = env.slotMask();
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] > 0.5f && item instanceof Food && !(item instanceof Blandfruit && ((Blandfruit) item).potionAttrib == null)) return i;
		}
		return -1;
	}

	private static boolean nearbyAwakeEnemy( Hero hero ){
		if (Dungeon.level == null) return false;
		for (Mob mob : Dungeon.level.mobs){
			if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY || mob instanceof NPC) continue;
			if (mob.state == mob.SLEEPING || Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
			if (Dungeon.level.distance( hero.pos, mob.pos ) <= 8) return true;
		}
		return false;
	}

	private static boolean noThreats( Hero hero ){
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!mob.isAlive()) continue;
			if (mob instanceof DM300) return false;
			if (mob.state == mob.HUNTING && !Tactics.leftAlone( mob ) && !Tactics.invulnerable( mob )) return false;
		}
		return true;
	}

	private static boolean needsAmuletRoom(){
		Hero hero = Dungeon.hero;
		if (Statistics.amuletObtained || hero.belongings.getItem( Amulet.class ) != null) return false;
		Level level = Dungeon.level;
		if (!(level instanceof LastLevel)) return false;
		if (hero.belongings.backpack.items.size() < hero.belongings.backpack.capacity()) return false;
		for (Heap heap : level.heaps.valueList()){
			if (heap.peek() instanceof Amulet) return true;
		}
		return false;
	}

	private static int dropSlot( SPDEnv env ){
		float[] mask = env.slotMask();
		java.util.ArrayList<Item> slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		int fallback = -1;
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof MeleeWeapon || item instanceof Armor) return i;
			if (fallback < 0 && !(item instanceof Bag) && !(item instanceof Waterskin) && !(item instanceof Amulet)) fallback = i;
		}
		return fallback;
	}

	private static boolean legal( float[] mask, Action action ){
		return action.index < mask.length && mask[ action.index ] > 0.5f;
	}
}
