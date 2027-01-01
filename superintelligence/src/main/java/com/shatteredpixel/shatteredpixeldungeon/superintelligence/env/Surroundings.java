package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.PathFinder;

final class Surroundings {

	private Surroundings(){}

	private static final int[] LOCKED_DOOR_TERRAINS = {
			Terrain.LOCKED_DOOR,
			Terrain.LOCKED_EXIT,
			Terrain.CRYSTAL_DOOR,
			Terrain.HERO_LKD_DR,
	};

	private static final int TARGET_COUNT = ActionMapper.ADJACENT_COUNT;

	static int offsetCell( int dx, int dy ){
		return Dungeon.hero.pos + dx + dy * Dungeon.level.width();
	}

	static int targetCell( int index ){
		if (index < 0) index = 0;
		if (index >= TARGET_COUNT){
			if (index == ActionMapper.FAR_TARGET){
				int far = farTargetCell();
				return far >= 0 ? far : Dungeon.hero.pos;
			}
			int enemy = enemyTarget( index );
			return enemy >= 0 ? enemy : Dungeon.hero.pos;
		}
		int[] o = ActionMapper.TARGET_OFFSETS[ index ];
		return offsetCell( o[0], o[1] );
	}

	static int farTargetCell(){
		Hero hero = Dungeon.hero;
		if (hero != null && Dungeon.level != null){
			boolean flying = hero.buff( Levitation.class ) != null;
			Mob pylon = null;
			for (Mob mob : Dungeon.level.mobs){
				if (mob instanceof Pylon && mob.state == mob.HUNTING
						&& (pylon == null || Dungeon.level.distance( hero.pos, mob.pos ) < Dungeon.level.distance( hero.pos, pylon.pos ))) pylon = mob;
				if (!(mob instanceof Pylon) || mob.state != mob.HUNTING) continue;
				int best = -1;
				for (int d : PathFinder.NEIGHBOURS8){
					int cell = mob.pos + d;
					if (!insideMap( cell ) || !Dungeon.level.passable[ cell ] || Actor.findChar( cell ) != null) continue;
					if (!flying && Travel.hazards( Dungeon.level )[ cell ]) continue;
					if (new Ballistica( hero.pos, cell, Ballistica.PROJECTILE ).collisionPos != cell) continue;
					if (best < 0 || Dungeon.level.distance( hero.pos, cell ) < Dungeon.level.distance( hero.pos, best )) best = cell;
				}
				if (best >= 0) return best;
			}
			if (pylon != null){
				int best = -1;
				int bestScore = Integer.MAX_VALUE;
				boolean[] open = new boolean[ Dungeon.level.length() ];
				boolean[] hazards = Travel.hazards( Dungeon.level );
				for (int c = 0; c < open.length; c++) open[ c ] = Dungeon.level.passable[ c ] && (flying || !hazards[ c ]);
				open[ pylon.pos ] = true;
				PathFinder.buildDistanceMap( pylon.pos, open );
				for (int cell = 0; cell < Dungeon.level.length(); cell++){
					if (!insideMap( cell ) || !Dungeon.level.passable[ cell ] || Actor.findChar( cell ) != null) continue;
					if (!flying && hazards[ cell ]) continue;
					if (PathFinder.distance[ cell ] == Integer.MAX_VALUE) continue;
					int fromHero = Dungeon.level.distance( hero.pos, cell );
					if (fromHero < 2) continue;
					if (new Ballistica( hero.pos, cell, Ballistica.PROJECTILE ).collisionPos != cell) continue;
					int score = PathFinder.distance[ cell ] * 100 + fromHero;
					if (score < bestScore){
						bestScore = score;
						best = cell;
					}
				}
				if (best >= 0) return best;
			}
		}
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (!insideMap( cell ) || !Dungeon.level.passable[ cell ]
					|| Actor.findChar( cell ) != null) continue;
			int distance = Dungeon.level.distance( hero.pos, cell );
			if (distance < 3 || distance > 5) continue;
			if (new Ballistica( hero.pos, cell, Ballistica.PROJECTILE ).collisionPos != cell) continue;
			return cell;
		}
		return -1;
	}

	static int visibleEnemyCount(){
		return targetableEnemyCells().size();
	}

	private static java.util.List< Integer > targetableEnemyCells(){
		Hero hero = Dungeon.hero;
		int heroPos = hero.pos;
		java.util.List< Integer > cells = new java.util.ArrayList<>();
		boolean mind = hero.buff( MindVision.class ) != null;
		for (Mob mob : Dungeon.level.mobs){
			if (mob.alignment != Char.Alignment.ENEMY || !mob.isAlive() || mob.invisible != 0) continue;
			boolean targetable = Dungeon.level.heroFOV[ mob.pos ]
					|| (mind && hero.mindVisionEnemies.contains( mob )
					&& new Ballistica( heroPos, mob.pos, Ballistica.PROJECTILE ).collisionPos == mob.pos);
			if (targetable) cells.add( mob.pos );
		}
		cells.sort( java.util.Comparator.< Integer >comparingInt( c -> Dungeon.level.distance( heroPos, c ) ).thenComparingInt( c -> c ) );
		return cells;
	}

	static int enemyTarget( int index ){
		int hero = Dungeon.hero.pos;
		java.util.List< Integer > cells = targetableEnemyCells();
		int k = index - TARGET_COUNT;
		if (index == ActionMapper.SELF_TARGET_ALIAS && k >= cells.size()) return hero;
		if (index == ActionMapper.SELF_TARGET) return hero;
		return k < cells.size() ? cells.get( k ) : -1;
	}

	static boolean insideMap( int cell ){
		return cell >= 0
				&& cell < Dungeon.level.length()
				&& Dungeon.level.insideMap( cell );
	}



	static boolean interactive( int cell ){
		if (!insideMap( cell )) return false;
		if (cell == Dungeon.hero.pos) return false;

		Char ch = Actor.findChar( cell );
		if (ch instanceof Mob) return Dungeon.hero.canAttack( (Mob)ch );
		if (ch instanceof NPC) return true;
		if (Dungeon.level.heaps.get( cell ) != null) return true;
		if (Dungeon.level.getTransition( cell ) != null) return true;

		int terrain = Dungeon.level.map[ cell ];
		for (int t : LOCKED_DOOR_TERRAINS) if (terrain == t) return true;
		return terrain == Terrain.ALCHEMY;
	}


	static int pickInteractCell(){
		StringBuilder dbg = PickupTrace.enabled() ? new StringBuilder() : null;

		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (!insideMap( cell )) continue;
			Char ch = Actor.findChar( cell );
			if (dbg != null){
				dbg.append( " [o=" ).append( o ).append( " cell=" ).append( cell )
						.append( " ch=" ).append( ch == null ? "none" : ch.getClass().getSimpleName() )
						.append( " mob=" ).append( (ch instanceof Mob) )
						.append( " canAtk=" ).append( (ch instanceof Mob) && Dungeon.hero.canAttack( (Mob)ch ) )
						.append( " heap=" ).append( (Dungeon.level.heaps.get( cell ) != null)
								? (Dungeon.level.heaps.get( cell ).size() + "x" + Dungeon.level.heaps.get( cell ).type) : "no" )
						.append( " trans=" ).append( Dungeon.level.getTransition( cell ) != null )
						.append( " ]" );
			}
			if (ch instanceof Mob && Dungeon.hero.canAttack( (Mob)ch )) {
				if (dbg != null) System.err.println( "[interact] picked mob at " + cell + dbg );
				return cell;
			}
		}
		int reach = reachableEnemy();
		if (reach >= 0) return reach;
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			Heap h = insideMap( cell ) ? Dungeon.level.heaps.get( cell ) : null;
			if (h != null) {
				if (PickupTrace.enabled()) PickupTrace.pickup( cell, h );
				if (dbg != null){
					System.err.println( "[interact] picked heap at " + cell + " size=" + h.size()
							+ " type=" + h.type + " peek=" + (h.peek() == null ? "null" : h.peek().getClass().getSimpleName())
							+ " seen=" + h.seen + dbg );
				}
				return cell;
			}
		}
		Heap underfoot = Dungeon.level.heaps.get( Dungeon.hero.pos );
		if (underfoot != null ){
			if (PickupTrace.enabled()) PickupTrace.pickup( Dungeon.hero.pos, underfoot );
			if (dbg != null){
				System.err.println( "[interact] picked heap under the hero at " + Dungeon.hero.pos
						+ " size=" + underfoot.size() + " type=" + underfoot.type
						+ " peek=" + (underfoot.peek() == null ? "null" : underfoot.peek().getClass().getSimpleName())
						+ " seen=" + underfoot.seen + dbg );
			}
			return Dungeon.hero.pos;
		}
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (!insideMap( cell )) continue;
			int terrain = Dungeon.level.map[ cell ];
			for (int t : LOCKED_DOOR_TERRAINS) if (terrain == t) {
				if (dbg != null) System.err.println( "[interact] picked door at " + cell + dbg );
				return cell;
			}
		}
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (insideMap( cell ) && Dungeon.level.getTransition( cell ) != null ) {
				if (dbg != null) System.err.println( "[interact] picked transition at " + cell + dbg );
				return cell;
			}
		}
		if (dbg != null) System.err.println( "[interact] found nothing" + dbg );
		return Dungeon.hero.pos;
	}

	static int reachableEnemy(){
		Hero hero = Dungeon.hero;
		if (reachMutatesState( hero )) return -1;
		int best = -1;
		for (Mob mob : Dungeon.level.mobs){
			if (Dungeon.level.adjacent( hero.pos, mob.pos ) || !Dungeon.level.heroFOV[ mob.pos ] || mob.invisible > 0 || mob.heroShouldInteract()
					|| hero.isCharmedBy( mob ) || !hero.canAttack( mob )) continue;
			int distance = Dungeon.level.distance( hero.pos, mob.pos );
			int bestDistance = best < 0 ? Integer.MAX_VALUE : Dungeon.level.distance( hero.pos, best );
			if (distance < bestDistance || (distance == bestDistance && mob.pos < best)) best = mob.pos;
		}
		return best;
	}

	private static boolean reachMutatesState( Hero hero ){
		RingOfForce.BrawlersStance stance = hero.buff( RingOfForce.BrawlersStance.class );
		return hero.buff( RunicBlade.RunicSlashTracker.class ) != null || hero.buff( ElementalStrike.DirectedPowerTracker.class ) != null
				|| (stance != null && stance.active && hero.buff( RingOfForce.Force.class ) == null);
	}

	static boolean moveLegal( Action action ){

		int cell = offsetCell( action.dx, action.dy );
		if (!insideMap( cell )) return false;

		Char ch = Actor.findChar( cell );
		if (ch instanceof Mob) return Dungeon.hero.canAttack( (Mob)ch ) && !Dungeon.hero.isCharmedBy( ch );
		if (Travel.trapBlocks( Dungeon.level, cell )) return false;
		int terrain = Dungeon.level.map[ cell ];
		for (int t : LOCKED_DOOR_TERRAINS) if (terrain == t) return true;
		if (Dungeon.hero.rooted) return false;
		if (Dungeon.level.heaps.get( cell ) != null) return true;
		if (mineable( terrain )) return true;
		return Dungeon.level.passable[ cell ] || Dungeon.level.avoid[ cell ];
	}

	private static boolean mineable( int terrain ){
		if (!(Dungeon.level instanceof MiningLevel)) return false;
		if (Dungeon.hero.belongings.getItem( Pickaxe.class ) == null) return false;
		return terrain == Terrain.WALL
				|| terrain == Terrain.WALL_DECO
				|| terrain == Terrain.MINE_CRYSTAL
				|| terrain == Terrain.MINE_BOULDER;
	}

	static boolean adjacentMob(){
		Hero hero = Dungeon.hero;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.isAlive() && Dungeon.level.adjacent( hero.pos, mob.pos )) return true;
		}
		return false;
	}

	static boolean adjacentInteractable(){
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (!insideMap( cell )) continue;
			if (Actor.findChar( cell ) instanceof NPC) return true;
			if (Dungeon.level.heaps.get( cell ) != null) return true;
			if (Dungeon.level.getTransition( cell ) != null) return true;
			int terrain = Dungeon.level.map[ cell ];
			for (int t : LOCKED_DOOR_TERRAINS) if (terrain == t) return true;
			if (terrain == Terrain.ALCHEMY) return true;
		}
		return false;
	}

	static boolean adjacentHeap(){
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (insideMap( cell ) && Dungeon.level.heaps.get( cell ) != null ) return true;
		}
		return false;
	}

	static boolean adjacentDoor(){
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (!insideMap( cell )) continue;
			int terrain = Dungeon.level.map[ cell ];
			for (int t : LOCKED_DOOR_TERRAINS) if (terrain == t) return true;
		}
		return false;
	}

	static boolean adjacentTransition(){
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (insideMap( cell ) && Dungeon.level.getTransition( cell ) != null ) return true;
		}
		return false;
	}

	static boolean adjacentNpc(){
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (!insideMap( cell )) continue;
			if (Actor.findChar( cell ) instanceof NPC ) return true;
		}
		return false;
	}

	static boolean adjacentAlchemy(){
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (insideMap( cell ) && Dungeon.level.map[ cell ] == Terrain.ALCHEMY ) return true;
		}
		return false;
	}

	static boolean adjacentForSale(){
		for (int o = 1; o < TARGET_COUNT; o++){
			int cell = targetCell( o );
			if (!insideMap( cell )) continue;
			Heap heap = Dungeon.level.heaps.get( cell );
			if (heap != null && heap.type == Heap.Type.FOR_SALE ) return true;
		}
		return false;
	}
}
