package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Blandfruit;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.ActionMapper;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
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
	private boolean labelling;

	public void reset(){
		hpWhenShot.clear();
		shotsWithoutDamage.clear();
		tactics.reset();
		lastHp = -1;
		waited = 0;
		searched.clear();
		tried.clear();
		shopping.reset();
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

	public Action act( SPDEnv env, int[] secondary ){
		tacticStep = null;
		huntStep = null;
		itemStep = false;
		secondary[ 0 ] = 0;
		float[] mask = env.actionMask();
		switch (env.mode()){
			case SLOT:
			case INVENTORY:
				int pick = GameScene.answerableSelector() != null ? target( env ) : useSlot( env );
				if (pick < 0) return Action.CANCEL;
				if (GameScene.answerableSelector() == null) tried.add( env.mapper().slot( pick ) );
				secondary[ 0 ] = pick;
				return Action.USE;
			case TALENT:
				secondary[ 0 ] = TalentChoice.pick( env );
				return Action.MENU_SELECT;
			case MENU:
				if (ClassKit.spellMenu()) secondary[ 0 ] = ClassKit.GUIDING_LIGHT_OPTION;
				return legal( mask, Action.MENU_SELECT ) ? Action.MENU_SELECT : Action.CANCEL;
			case TARGETING:
				int seat = aimSeat( env, aimed() );
				if (seat < 0) return Action.CANCEL;
				if (!labelling) executed( env, Action.USE, seat );
				secondary[ 0 ] = seat;
				return Action.USE;
			case WORLD:
				return world( env, mask );
			default:
				return Action.CANCEL;
		}
	}

	public int label( SPDEnv env, int liveHead ){
		int[] secondary = new int[ 1 ];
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

	private Action world( SPDEnv env, float[] mask ){
		Hero hero = Dungeon.hero;
		boolean hurt = lastHp >= 0 && hero.HP < lastHp;
		lastHp = hero.HP;
		if (dying() && !hero.getVisibleEnemies().isEmpty() && healSlot( env ) >= 0 && legal( mask, Action.USE )) return Action.USE;
		if (hero.buff( Burning.class ) != null && !Dungeon.level.water[ hero.pos ]){
			tacticStep = Tactics.toWater( mask );
			if (tacticStep != null) return tacticStep;
		}
		if (bossHunting() && Tactics.bossWeaponSlot( env ) >= 0 && legal( mask, Action.USE )) return Action.USE;
		Action tactic = tactics.act( mask, rangedSlot( env ) >= 0 && legal( mask, Action.USE ) );
		tacticStep = tactic;
		if (tactic != null) return tactic;
		if (ClassKit.staffBlowTarget( hero ) != null && rangedSlot( env ) >= 0 && legal( mask, Action.USE )) return Action.USE;
		tacticStep = attack( mask );
		if (tacticStep == null && foeBeside() && legal( mask, Action.WAIT )) tacticStep = Action.WAIT;
		if (tacticStep != null) return tacticStep;
		Action escape = escape( mask );
		tacticStep = escape;
		if (escape != null) return escape;
		if (rangedSlot( env ) >= 0 && legal( mask, Action.USE )) return Action.USE;
		tacticStep = Tactics.charge( mask );
		if (tacticStep != null) return tacticStep;
		if (approaching() && ClassKit.cloakReady( hero ) && legal( mask, Action.USE )) return Action.USE;
		if (approaching() && waited < 2 && legal( mask, Action.WAIT )){
			waited++;
			return Action.WAIT;
		}
		waited = 0;
		Hunger hunger = hero.buff( Hunger.class );
		if (hunger != null && hunger.hunger() >= Hunger.HUNGRY && foodSlot( env ) >= 0 && legal( mask, Action.USE )){
			return Action.USE;
		}
		if (hero.getVisibleEnemies().isEmpty() && improveSlot( env ) >= 0 && legal( mask, Action.USE )) return Action.USE;
		if (hero.getVisibleEnemies().isEmpty() && legal( mask, Action.TALENT ) && !env.mapper().talentChoices().isEmpty()){
			tacticStep = Action.TALENT;
			return tacticStep;
		}
		boolean famished = hunger != null && hunger.hunger() >= Hunger.HUNGRY;
		boolean calm = !hurt && !famished && hero.getVisibleEnemies().isEmpty() && legal( mask, Action.REST );
		boolean fed = foodSlot( env ) >= 0;
		tacticStep = shopping.step( mask );
		if (tacticStep == null) tacticStep = Tactics.unlock( mask );
		if (tacticStep != null) return tacticStep;
		Action calmly = calmStep( mask, calm, fed );
		huntStep = calmly != null ? calmly : hunt( mask );
		return huntStep;
	}

	private static Action calmStep( float[] mask, boolean calm, boolean fed ){
		Hero hero = Dungeon.hero;
		if (calm && Dungeon.bossLevel() && hero.HP < hero.HT) return Action.REST;
		if (calm && hero.HP * 10 < hero.HT * (fed ? 9 : 6)) return Action.REST;
		if (legal( mask, Action.TRAVEL_ITEM )) return Action.TRAVEL_ITEM;
		if (legal( mask, Action.TRAVEL_EXPLORE )) return Action.TRAVEL_EXPLORE;
		if (calm && hero.HP * 4 < hero.HT * (Dungeon.bossLevel( Dungeon.depth + 1 ) ? 4 : 3)) return Action.REST;
		return legal( mask, Action.TRAVEL_STAIRS ) ? Action.TRAVEL_STAIRS : null;
	}

	private Action hunt( float[] mask ){
		Level level = Dungeon.level;
		int hero = Dungeon.hero.pos;
		java.util.BitSet done = searched.computeIfAbsent( Dungeon.depth * 64 + Dungeon.branch, k -> new java.util.BitSet() );
		int target = searchSpot( level, hero, done, true );
		if (target < 0) target = searchSpot( level, hero, done, false );
		if (target == hero || target < 0){
			for (int d : PathFinder.NEIGHBOURS8) if (hero + d >= 0 && hero + d < level.length()) done.set( hero + d );
			return legal( mask, Action.SEARCH ) ? Action.SEARCH : Action.WAIT;
		}
		Action move = toward( mask, hero, PathFinder.getStep( hero, target, Travel.passThrough( level ) ) );
		if (move != null) return move;
		return legal( mask, Action.SEARCH ) ? Action.SEARCH : Action.WAIT;
	}

	private static int searchSpot( Level level, int hero, java.util.BitSet done, boolean nearUnknown ){
		PathFinder.buildDistanceMap( hero, Travel.passThrough( level ) );
		int best = -1;
		for (int c = 0; c < level.length(); c++){
			if (PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
			if (best >= 0 && PathFinder.distance[ c ] >= PathFinder.distance[ best ]) continue;
			for (int d : PathFinder.NEIGHBOURS8){
				int w = c + d;
				if (w < 0 || w >= level.length() || done.get( w ) || level.passable[ w ] || !Travel.known( level, w )) continue;
				if (!nearUnknown || bordersUnknown( level, w )){
					best = c;
					break;
				}
			}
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

	private static Action escape( float[] mask ){
		Level level = Dungeon.level;
		int hero = Dungeon.hero.pos;
		boolean[] safe = Travel.passThrough( level );
		boolean near = Travel.harmful( level, hero );
		for (int d : PathFinder.NEIGHBOURS8) near |= hero + d >= 0 && hero + d < level.length() && Travel.harmful( level, hero + d );
		if (!near) return null;
		boolean[] open = new boolean[ level.length() ];
		for (int c = 0; c < open.length; c++) open[ c ] = level.passable[ c ] && Travel.known( level, c );
		PathFinder.buildDistanceMap( hero, open );
		int best = -1;
		for (int c = 0; c < open.length; c++){
			if (c == hero || !safe[ c ] || PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
			if (best < 0 || PathFinder.distance[ c ] < PathFinder.distance[ best ]) best = c;
		}
		return best < 0 ? null : toward( mask, hero, PathFinder.getStep( hero, best, open ) );
	}

	static Action toward( float[] mask, int hero, int step ){
		int width = Dungeon.level.width();
		for (Action a : Action.values()){
			if (a.directional() && step >= 0 && hero + a.dx + a.dy * width == step && legal( mask, a )) return a;
		}
		return null;
	}

	private static boolean approaching(){
		int hero = Dungeon.hero.pos;
		for (Mob mob : Dungeon.hero.getVisibleEnemies()){
			if (mob.isAlive() && mob.state == mob.HUNTING && Dungeon.level.distance( mob.pos, hero ) == 2) return true;
		}
		return false;
	}

	private static boolean weaker( Mob a, Mob b ){
		return a.HP < b.HP || (a.HP == b.HP && a.pos < b.pos);
	}

	private static Action attack( float[] mask ){
		int width = Dungeon.level.width();
		int hero = Dungeon.hero.pos;
		Mob best = null;
		Mob guarded = null;
		for (Mob mob : Dungeon.hero.getVisibleEnemies()){
			if (!mob.isAlive() || Tactics.leftAlone( mob )) continue;
			Mob guardian = Tactics.guardian( mob );
			if (guardian != null){
				if (Dungeon.level.adjacent( guardian.pos, hero ) && (best == null || weaker( guardian, best ))) best = guardian;
				else if (guarded == null) guarded = guardian;
				continue;
			}
			if (Dungeon.level.adjacent( mob.pos, hero ) && (best == null || weaker( mob, best ))) best = mob;
		}
		if (best == null) return guarded == null ? null : Tactics.approach( mask, guarded );
		int dx = best.pos % width - hero % width;
		int dy = best.pos / width - hero / width;
		for (Action a : Action.values()){
			if (a.directional() && a.dx == dx && a.dy == dy && legal( mask, a )) return a;
		}
		return null;
	}

	private static boolean unknownPotion( Item item ){
		return item instanceof Potion && !((Potion) item).isKnown();
	}

	private static boolean holdsUnknownPotion(){
		for (Item item : Dungeon.hero.belongings.backpack.items) if (unknownPotion( item )) return true;
		return false;
	}

	private static boolean foeBeside(){
		for (Mob mob : Dungeon.hero.getVisibleEnemies()){
			if (mob.isAlive() && Dungeon.level.adjacent( mob.pos, Dungeon.hero.pos ) && !Tactics.leftAlone( mob )) return true;
		}
		return false;
	}

	private static boolean bossHunting(){
		for (Mob mob : Dungeon.hero.getVisibleEnemies()){
			if (mob.isAlive() && mob.state == mob.HUNTING && mob.properties().contains( Char.Property.BOSS )) return true;
		}
		return false;
	}

	private static boolean dying(){
		return Dungeon.hero.HP * (bossHunting() ? 2 : 3) < Dungeon.hero.HT;
	}

	private static int healSlot( SPDEnv env ){
		float[] mask = env.slotMask();
		int fallback = -1;
		for (int i = 0; i < mask.length; i++){
			Item item = env.mapper().slot( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof PotionOfHealing && ((Potion) item).isKnown()) return i;
			if (item instanceof Waterskin && !((Waterskin) item).isEmpty()) fallback = i;
			else if (fallback < 0 && unknownPotion( item ) && foeBeside()) fallback = i;
		}
		return fallback;
	}

	private int useSlot( SPDEnv env ){
		int pick = dying() ? healSlot( env ) : -1;
		if (pick < 0 && bossHunting()) pick = Tactics.bossWeaponSlot( env );
		if (pick < 0) pick = rangedSlot( env );
		if (pick < 0 && approaching() && ClassKit.cloakReady( Dungeon.hero )) pick = slotOf( env, CloakOfShadows.class );
		if (pick < 0) pick = improveSlot( env );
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

	private Mob aimed(){
		Mob far = shootable();
		return far != null ? far : ClassKit.staffBlowTarget( Dungeon.hero );
	}

	private int rangedSlot( SPDEnv env ){
		Mob far = shootable();
		if (aimSeat( env, far != null ? far : ClassKit.staffBlowTarget( Dungeon.hero ) ) < 0) return -1;
		float[] mask = env.slotMask();
		for (int i = 0; i < mask.length; i++){
			Item item = env.mapper().slot( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof MagesStaff){
				Wand imbued = ((MagesStaff) item).wand();
				if (imbued != null && imbued.curCharges > 0) return i;
				continue;
			}
			if (far == null) continue;
			if (item instanceof SpiritBow || item instanceof MissileWeapon || ClassKit.castsGuidingLight( item, Dungeon.hero )
					|| ClassKit.lunges( item, Dungeon.hero, shootable() )) return i;
			if (item instanceof Wand && ((Wand) item).curCharges > 0) return i;
		}
		return -1;
	}

	private Mob shootable(){
		Hero hero = Dungeon.hero;
		Mob best = null;
		for (Mob mob : hero.getVisibleEnemies()){
			int range = Dungeon.level.distance( hero.pos, mob.pos );
			if (!mob.isAlive() || range < 2 || futile( mob ) || Travel.peaceful( mob )) continue;
			if (Tactics.guardian( mob ) != null) continue;
			if (new Ballistica( hero.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos != mob.pos) continue;
			if (best == null || range < Dungeon.level.distance( hero.pos, best.pos )) best = mob;
		}
		return best;
	}

	private int improveSlot( SPDEnv env ){
		float[] mask = env.slotMask();
		Hero hero = Dungeon.hero;
		for (int i = 0; i < mask.length; i++){
			Item item = env.mapper().slot( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof ScrollOfIdentify && ((Scroll) item).isKnown() && holdsUnknownPotion()) return i;
			if (tried.contains( item )) continue;
			if (item instanceof PotionOfStrength && item.isIdentified()) return i;
			if (item instanceof ScrollOfUpgrade || (item instanceof Scroll && !((Scroll) item).isKnown())) return i;
			if (item instanceof Armor && betterArmor( (Armor) item, hero )) return i;
			if (item instanceof MeleeWeapon && betterWeapon( (MeleeWeapon) item, hero )) return i;
			if (unknownPotion( item ) && hero.HP >= hero.HT && Dungeon.level.water[ hero.pos ]) return i;
		}
		return -1;
	}

	static boolean betterWeapon( MeleeWeapon weapon, Hero hero ){
		Object held = hero.belongings.weapon();
		if (weapon.cursedKnown && weapon.cursed) return false;
		if (weapon.STRReq() > hero.STR() || weapon instanceof MagesStaff) return false;
		if (held instanceof MagesStaff) return bossHunting() && weapon.tier > ((MeleeWeapon) held).tier;
		return held == null || (held instanceof MeleeWeapon && weapon.tier > ((MeleeWeapon) held).tier);
	}

	static boolean betterArmor( Armor armor, Hero hero ){
		Armor worn = hero.belongings.armor();
		if (armor.cursedKnown && armor.cursed) return false;
		if (armor.STRReq() > hero.STR()) return false;
		return worn == null || armor.tier > worn.tier;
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

	private static int target( SPDEnv env ){
		float[] mask = env.slotMask();
		Hero hero = Dungeon.hero;
		int first = -1;
		for (int i = 0; i < mask.length; i++) if (mask[ i ] > 0.5f && unknownPotion( env.mapper().slot( i ))) return i;
		for (boolean armour : new boolean[]{ true, false }){
			for (int i = 0; i < mask.length; i++){
				if (mask[ i ] > 0.5f && oneUpgradeShort( env.mapper().slot( i ), hero, armour )) return i;
			}
		}
		for (Item want : new Item[]{ hero.belongings.armor(), hero.belongings.weapon() }){
			for (int i = 0; i < mask.length; i++){
				if (mask[ i ] < 0.5f) continue;
				if (first < 0) first = i;
				if (want != null && env.mapper().slot( i ) == want) return i;
			}
		}
		return first;
	}

	private static int slotOf( SPDEnv env, Class< ? extends Item > type ){
		float[] mask = env.slotMask();
		for (int i = 0; i < mask.length; i++) if (mask[ i ] > 0.5f && type.isInstance( env.mapper().slot( i ))) return i;
		return -1;
	}

	private static int foodSlot( SPDEnv env ){
		float[] mask = env.slotMask();
		for (int i = 0; i < mask.length; i++){
			Item item = env.mapper().slot( i );
			if (mask[ i ] > 0.5f && item instanceof Food && !(item instanceof Blandfruit && ((Blandfruit) item).potionAttrib == null)) return i;
		}
		return -1;
	}

	private static boolean legal( float[] mask, Action action ){
		return action.index < mask.length && mask[ action.index ] > 0.5f;
	}
}
