package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

public final class Tactics {

	private static final int HALL_REACH = 8;
	private static final int HALL_NEIGHBOURS = 2;
	private static final int DOOR_REACH = 4;
	private static final int DOOR_WAIT = 4;
	private static final int ENGAGE_RANGE = 6;
	static final int CHARGE_REACH = 2;
	static final int CHARGE_LINE = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID;
	private static final int LURE_STEPS = 12;
	private static final int UNCORNER_STEPS = 8;
	private static final int DOUSE_REACH = 32;

	private Level danceLevel;
	private final BitSet usedDoors = new BitSet();
	private int door = -1, past = -1, waited, lures, uncorners;

	public void reset(){
		danceLevel = null;
		lures = 0;
		uncorners = 0;
		usedDoors.clear();
		endDance();
	}

	private void endDance(){
		if (door >= 0) usedDoors.set( door );
		door = past = -1;
		waited = 0;
	}

	static boolean ranged( Mob mob ){
		return mob instanceof Shaman || mob instanceof GnollTrickster || mob instanceof DM100 || mob instanceof Eye
				|| mob instanceof Warlock || mob instanceof Scorpio || mob instanceof Necromancer
				|| mob instanceof Tengu;
	}

	static Action charge( float[] mask ){
		Hero hero = Dungeon.hero;
		Mob nearest = null;
		for (Mob mob : hunters()){
			if (!ranged( mob ) || Dungeon.level.adjacent( mob.pos, hero.pos )) continue;
			if (nearest == null || Dungeon.level.distance( hero.pos, mob.pos ) < Dungeon.level.distance( hero.pos, nearest.pos )) nearest = mob;
		}
		return nearest == null || hero.rooted ? null : stepTo( mask, nearest.pos );
	}

	static Action toWater( float[] mask ){
		Level level = Dungeon.level;
		int hero = Dungeon.hero.pos;
		boolean[] walk = new boolean[ level.length() ];
		for (int c = 0; c < walk.length; c++) walk[ c ] = level.passable[ c ] && Travel.known( level, c );
		for (Mob mob : level.mobs) walk[ mob.pos ] = false;
		PathFinder.buildDistanceMap( hero, walk, DOUSE_REACH );
		int best = -1;
		for (int c = 0; c < walk.length; c++){
			if (!level.water[ c ] || PathFinder.distance[ c ] > DOUSE_REACH) continue;
			if (best < 0 || PathFinder.distance[ c ] < PathFinder.distance[ best ]) best = c;
		}
		return best < 0 ? null : DescentBot.toward( mask, hero, PathFinder.getStep( hero, best, walk ) );
	}

	static Action unlock( float[] mask ){
		Level level = Dungeon.level;
		int hero = Dungeon.hero.pos;
		if (Notes.keyCount( new IronKey( Dungeon.depth )) <= 0) return null;
		boolean[] walk = Travel.passThroughView( level );
		PathFinder.buildDistanceMap( hero, walk );
		int[] steps = PathFinder.distance.clone();
		int beside = -1, door = -1;
		for (int c = 0; c < level.length(); c++){
			if (level.map[ c ] != Terrain.LOCKED_DOOR || !Travel.known( level, c )) continue;
			for (int d : PathFinder.NEIGHBOURS4){
				int n = c + d;
				if (n < 0 || n >= steps.length || steps[ n ] == Integer.MAX_VALUE) continue;
				if (beside < 0 || steps[ n ] < steps[ beside ]){
					beside = n;
					door = c;
				}
			}
		}
		if (beside < 0) return null;
		return DescentBot.toward( mask, hero, beside == hero ? door : PathFinder.getStep( hero, beside, walk ) );
	}

	static Mob guardian( Mob mob ){
		if (!(mob instanceof Necromancer.NecroSkeleton)) return null;
		Hero hero = Dungeon.hero;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob other = hero.visibleEnemy( i );
			if (other.isAlive() && other instanceof Necromancer) return other;
		}
		Mob nearest = null;
		int best = Integer.MAX_VALUE;
		for (Mob other : Dungeon.level.mobs){
			if (!other.isAlive() || !(other instanceof Necromancer)) continue;
			int d = Dungeon.level.distance( hero.pos, other.pos );
			if (d < best){ best = d; nearest = other; }
		}
		return nearest;
	}

	private static boolean weaker( Mob a, Mob b ){
		Hero hero = Dungeon.hero;
		float costA = (float)a.HP * (hero.attackSkill( a ) + a.defenseSkill( hero )) / Math.max( 1, hero.attackSkill( a ) );
		float costB = (float)b.HP * (hero.attackSkill( b ) + b.defenseSkill( hero )) / Math.max( 1, hero.attackSkill( b ) );
		return costA < costB || (costA == costB && a.pos < b.pos);
	}

	private static Action direction( float[] mask, Mob target ){
		if (target == null) return null;
		int width = Dungeon.level.width();
		int dx = target.pos % width - Dungeon.hero.pos % width;
		int dy = target.pos / width - Dungeon.hero.pos / width;
		for (Action a : Action.values()){
			if (a.directional() && a.dx == dx && a.dy == dy && mask[ a.index ] > 0.5f) return a;
		}
		return null;
	}

	static Action strike( float[] mask ){
		Hero hero = Dungeon.hero;
		Mob guardian = null, foe = null, skeleton = null, seek = null, pylon = null;
		Mob king = null;
		int visible = hero.visibleEnemies();
		for (int i = 0; i < visible; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!mob.isAlive() || leftAlone( mob ) || invulnerable( mob )) continue;
			if (Dungeon.depth >= 24 && mob.state.getClass().getSimpleName().equals( "Sleeping" )) continue;
			if (mob instanceof DM300 && ((DM300) mob).isSupercharged()) continue;
			if (mob instanceof Pylon && mob.state == mob.HUNTING && pylon == null) pylon = mob;
			if (mob instanceof DwarfKing && mob.buff( DwarfKing.DKBarrior.class ) != null) continue;
			if (mob instanceof DwarfKing && Dungeon.level.adjacent( mob.pos, hero.pos ) && king == null) king = mob;
			Mob ward = guardian( mob );
			if (ward != null){
				if (Dungeon.level.adjacent( ward.pos, hero.pos )){
					if (guardian == null || weaker( ward, guardian )) guardian = ward;
				} else if (seek == null) seek = ward;
				if (Dungeon.level.adjacent( mob.pos, hero.pos ) && (skeleton == null || weaker( mob, skeleton ))) skeleton = mob;
				continue;
			}
			if (Dungeon.level.adjacent( mob.pos, hero.pos ) && (foe == null || weaker( mob, foe ))) foe = mob;
		}
		if (pylon == null && superchargedBoss()){
			for (Mob mob : Dungeon.level.mobs){
				if (!(mob instanceof Pylon) || !mob.isAlive() || mob.state != mob.HUNTING) continue;
				if (pylon == null || Dungeon.level.distance( hero.pos, mob.pos ) < Dungeon.level.distance( hero.pos, pylon.pos )) pylon = mob;
			}
		}
		Action hit = direction( mask, king );
		if (hit == null) hit = direction( mask, guardian );
		if (hit == null) hit = direction( mask, foe );
		if (hit == null && guardian == null && foe == null && seek != null) hit = approach( mask, seek );
		if (hit == null) hit = direction( mask, skeleton );
		if (hit == null) hit = direction( mask, pylon );
		if (hit == null && guardian == null && foe == null && skeleton == null && seek == null && pylon != null) hit = approach( mask, pylon );
		return hit;
	}

	static int bossWeaponSlot( com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv env ){
		float[] mask = env.slotMask();
		for (int i = 0; i < mask.length; i++){
			com.shatteredpixel.shatteredpixeldungeon.items.Item item = env.mapper().slot( i );
			if (mask[ i ] > 0.5f && item instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon
					&& DescentBot.betterWeapon( (com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) item,
							Dungeon.hero )) return i;
		}
		return -1;
	}

	static boolean leftAlone( Mob mob ){
		if (mob instanceof NPC) return true;
		if (mob instanceof Piranha) return !Dungeon.level.water[ Dungeon.hero.pos ]
				&& !Dungeon.level.adjacent( mob.pos, Dungeon.hero.pos );
		return Travel.peaceful( mob );
	}

	static boolean invulnerable( Mob mob ){
		if (mob instanceof Pylon) return mob.alignment != com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY;
		if (mob instanceof DM300) return ((DM300) mob).isSupercharged();
		return (mob instanceof YogFist || mob instanceof YogDzewa) && mob.isInvulnerable( Dungeon.hero.getClass() );
	}

	private static boolean dodgeable( Mob mob, Hero hero ){
		if (mob.speed() > hero.speed() || mob.flying || mob instanceof Goo || mob instanceof YogFist) return false;
		return !(mob instanceof Shaman || mob instanceof GnollTrickster || mob instanceof DM100 || mob instanceof Eye
				|| mob instanceof Warlock || mob instanceof Scorpio || mob instanceof Spinner || mob instanceof Necromancer
				|| mob instanceof Piranha);
	}

	private void planDance( Level level, Hero hero, Mob mob ){
		boolean[] walk = evasiveWalk( level );
		PathFinder.buildDistanceMap( hero.pos, walk, DOOR_REACH );
		int width = level.width();
		int best = Integer.MAX_VALUE;
		for (int c = 0; c < level.length(); c++){
			if (PathFinder.distance[ c ] > DOOR_REACH || !isDoor( level, c ) || usedDoors.get( c )) continue;
			if (PathFinder.distance[ c ] >= best || level.distance( mob.pos, c ) < PathFinder.distance[ c ]) continue;
			for (int d : new int[]{ 1, -1, width, -width }){
				int near = c + d, far = c - d;
				if (near < 0 || far < 0 || near >= level.length() || far >= level.length()) continue;
				if (!walk[ far ] || PathFinder.distance[ near ] != PathFinder.distance[ c ] - 1
						&& near != hero.pos) continue;
				best = PathFinder.distance[ c ];
				door = c;
				past = far;
			}
		}
	}

	public static boolean isDoor( Level level, int cell ){
		return level.map[ cell ] == Terrain.DOOR || level.map[ cell ] == Terrain.OPEN_DOOR;
	}

	public static boolean isHall( Level level, int cell ){
		if (isDoor( level, cell )) return true;
		int open = 0;
		for (int d : PathFinder.NEIGHBOURS8){
			int n = cell + d;
			if (n >= 0 && n < level.length() && level.passable[ n ]) open++;
		}
		return open <= HALL_NEIGHBOURS;
	}

	private static List< Mob > hunters(){
		List< Mob > found = new ArrayList<>();
		Hero hero = Dungeon.hero;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!mob.isAlive() || mob.state != mob.HUNTING) continue;
			if (mob instanceof Pylon) continue;
			if (mob instanceof DM300 && ((DM300) mob).isSupercharged()) continue;
			if (invulnerable( mob )) continue;
			found.add( mob );
		}
		return found;
	}

	static boolean[] walkable( Level level ){
		boolean[] walk = Travel.passThrough( level );
		for (Mob mob : level.mobs) walk[ mob.pos ] = false;
		TenguArena.closeDartTraps( level, walk );
		return walk;
	}

	static boolean[] evasiveWalk( Level level ){
		boolean[] walk = walkable( level );
		boolean[] hazard = Travel.hazards( level );
		for (int c = 0; c < walk.length; c++){
			if (!walk[ c ]) continue;
			if (hazard[ c ] || Travel.harmfulAny( level, c )){
				walk[ c ] = false;
				continue;
			}
			com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap trap = level.traps.get( c );
			if (trap != null && trap.active) walk[ c ] = false;
		}
		return walk;
	}

	static Action approach( float[] mask, Mob target ){
		Level level = Dungeon.level;
		Action step = approach( mask, level, walkable( level ), target );
		if (step != null) return step;
		boolean[] open = new boolean[ level.length() ];
		for (int c = 0; c < open.length; c++) open[ c ] = level.passable[ c ] && !level.avoid[ c ];
		for (Mob mob : level.mobs) open[ mob.pos ] = false;
		step = approach( mask, level, open, target );
		if (step != null || !(target instanceof Pylon)) return step;
		boolean[] raw = new boolean[ level.length() ];
		for (int c = 0; c < raw.length; c++) raw[ c ] = level.passable[ c ];
		for (Mob mob : level.mobs) raw[ mob.pos ] = false;
		return approach( mask, level, raw, target );
	}

	private static Action approach( float[] mask, Level level, boolean[] walk, Mob target ){
		PathFinder.buildDistanceMap( Dungeon.hero.pos, walk, 1000 );
		int best = -1;
		for (int d : PathFinder.NEIGHBOURS8){
			int cell = target.pos + d;
			if (cell < 0 || cell >= walk.length || !walk[ cell ] || Actor.findChar( cell ) != null) continue;
			if (PathFinder.distance[ cell ] == Integer.MAX_VALUE) continue;
			if (best < 0 || cell < best) best = cell;
		}
		if (best < 0 || best == Dungeon.hero.pos) return null;
		int step = PathFinder.getStep( Dungeon.hero.pos, best, walk );
		return step < 0 ? null : DescentBot.toward( mask, Dungeon.hero.pos, step );
	}

	private static boolean superchargedBoss(){
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof DM300 && mob.isAlive() && ((DM300) mob).isSupercharged()) return true;
		}
		return false;
	}

	private static Action stepTo( float[] mask, int cell ){
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		int step = PathFinder.getStep( hero.pos, cell, evasiveWalk( level ) );
		if (step < 0 || Actor.findChar( step ) != null) return null;
		return DescentBot.toward( mask, hero.pos, step );
	}

	private static int nearestHall( Level level, int from ){
		PathFinder.buildDistanceMap( from, evasiveWalk( level ), HALL_REACH );
		int best = -1;
		for (int c = 0; c < level.length(); c++){
			if (c == from || PathFinder.distance[ c ] > HALL_REACH || !isHall( level, c )) continue;
			if (best < 0 || PathFinder.distance[ c ] < PathFinder.distance[ best ]) best = c;
		}
		return best;
	}

	private Action dance( float[] mask, Hero hero, Level level, Mob mob ){
		if (door < 0){
			if (level.distance( mob.pos, hero.pos ) > ENGAGE_RANGE) return null;
			planDance( level, hero, mob );
			if (door < 0) return null;
		}
		if (hero.pos == past){
			if ((mob != null && level.adjacent( mob.pos, hero.pos )) || ++waited > DOOR_WAIT){
				endDance();
				return null;
			}
			return mask[ Action.WAIT.index ] > 0.5f ? Action.WAIT : null;
		}
		Action step = stepTo( mask, past );
		if (step == null) endDance();
		return step;
	}

	private static Goo goo(){
		Hero hero = Dungeon.hero;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob instanceof Goo && mob.isAlive() && mob.state == mob.HUNTING) return (Goo) mob;
		}
		return null;
	}

	private Action fightGoo( float[] mask, Hero hero, Level level, Goo goo ){
		if (hero.rooted) return null;
		int range = level.distance( hero.pos, goo.pos );
		if (goo.pumpedUp() > 0 && range <= CHARGE_REACH){
			int safe = GooFight.shelter( hero, level, goo, goo.pumpedUp() >= 2 ? 1 : 2 );
			return safe < 0 ? null : stepTo( mask, safe );
		}
		if (range == 1 && uncorners < UNCORNER_STEPS && GooFight.shelter( hero, level, goo, 2 ) < 0){
			Action open = GooFight.toOpenGround( mask, hero, level );
			if (open != null){
				uncorners++;
				return open;
			}
		}
		if (level.water[ goo.pos ] && goo.HP < goo.HT && range <= 2 && lures < LURE_STEPS){
			Action lure = GooFight.dryStepAway( mask, hero, level, goo.pos );
			if (lure != null) lures++;
			return lure;
		}
		return null;
	}

	public Action act( float[] mask, boolean canShoot ){
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		if (danceLevel != level){
			reset();
			danceLevel = level;
		}
		Action leave = Positioning.leavePiranha( mask, hero, level );
		if (leave != null) return leave;
		Action pause = TenguArena.leavePause( mask );
		if (pause != null) return pause;
		Goo boss = goo();
		if (boss != null){
			Action dodge = fightGoo( mask, hero, level, boss );
			if (dodge != null) return dodge;
		}
		if (superchargedBoss()) return null;
		int visible = hero.visibleEnemies();
		for (int i = 0; i < visible; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.isAlive() && level.adjacent( mob.pos, hero.pos ) && mob.surprisedBy( hero )
					&& !leftAlone( mob ) && !invulnerable( mob ) && guardian( mob ) == null){
				Action hit = DescentBot.toward( mask, hero.pos, mob.pos );
				if (hit != null){
					endDance();
					return hit;
				}
			}
		}
		if (Dungeon.depth >= 25 && Dungeon.bossLevel()){
			endDance();
			return null;
		}
		List< Mob > hunters = hunters();
		if (hero.rooted){
			endDance();
			return null;
		}
		if (hunters.isEmpty()){
			if (door < 0) return null;
			return dance( mask, hero, level, null );
		}
		int adjacentHunters = 0;
		boolean swarm = false;
		for (Mob hunter : hunters){
			if (level.adjacent( hunter.pos, hero.pos )) adjacentHunters++;
			if (hunter instanceof Swarm) swarm = true;
		}
		if (swarm && !isHall( level, hero.pos ) && adjacentHunters < 2){
			int hall = nearestHall( level, hero.pos );
			Action step = hall < 0 ? null : stepTo( mask, hall );
			if (step != null) return step;
		}
		if (adjacentHunters >= 2){
			endDance();
			return null;
		}
		if (adjacentHunters == 1){
			endDance();
			return null;
		}
		Mob mob = hunters.get( 0 );
		if (canShoot || !dodgeable( mob, hero )){
			endDance();
			return null;
		}
		return dance( mask, hero, level, mob );
	}
}
