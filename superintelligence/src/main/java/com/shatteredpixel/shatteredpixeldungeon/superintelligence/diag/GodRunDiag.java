package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.Cli;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.CliOptions;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;

public final class GodRunDiag {

	private GodRunDiag(){}

	public static void main( String[] args ){
		int episodes = Integer.parseInt( args[ 0 ] );
		String heroArg = args.length > 1 ? args[ 1 ].toUpperCase() : "CLERIC";
		String prefix = args.length > 2 ? args[ 2 ] : "EVAL-";
		CliOptions options = CliOptions.parse( java.util.Arrays.copyOfRange( args, 3, args.length ));
		Cli.boot( options );
		EnvConfig config = Cli.configFor( options );
		config.turnLimitPerFloor = 8000;
		config.turnLimitTotal = 40000;
		config.stallLimit = 10000;
		config.freeStepBudget = 1000;
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		HeroClass heroClass = heroArg.equals( "ALL" ) ? HeroClass.CLERIC : HeroClass.valueOf( heroArg );
		for (int e = 0; e < episodes; e++){
			String seed = prefix + e;
			env.reset( seed, heroClass );
			DescentBot bot = new DescentBot();
			int[] secondary = new int[ 1 ];
			int lastDepth = -1;
			long floorTurn = 0;
			int[] hist = new int[ Action.values().length ];
			while (env.running()){
				Hero h = Dungeon.hero;
				if (h != null){
					h.HT = Math.max( h.HT, 100000 );
					h.HP = h.HT;
				}
				int beforeDepth = Dungeon.depth;
				int beforeBranch = Dungeon.branch;
				com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action action = bot.act( env, secondary );
				hist[ action.ordinal() ]++;
				env.step( action, secondary[ 0 ] );
				floorTurn++;
				if (env.running() && Dungeon.depth == 26 && (floorTurn == 1 || floorTurn % 1000 == 0)){
					int amulet = com.shatteredpixel.shatteredpixeldungeon.levels.LastLevel.AMULET_POS;
					com.shatteredpixel.shatteredpixeldungeon.items.Heap heap = Dungeon.level.heaps.get( amulet );
					int itemTarget = com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel.target( Action.TRAVEL_ITEM, false );
					int itemStep = com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel.step( Action.TRAVEL_ITEM, false );
					int exploreTarget = com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel.target( Action.TRAVEL_EXPLORE, false );
					int exploreStep = com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel.step( Action.TRAVEL_EXPLORE, false );
					System.out.printf( "    LAST ft=%d pos=%d map=%d locked=%s amulet=%d heap=%s itemTarget=%d itemStep=%d exploreTarget=%d exploreStep=%d visited=%s mapped=%s pass=%s mapAmulet=%d maskN=%.1f maskW=%.1f maskItem=%.1f maskExplore=%.1f got=%s amuletObtained=%s bag=%d/%d items=%s%n",
							floorTurn, Dungeon.hero.pos, Dungeon.level.map[ Dungeon.hero.pos ], Dungeon.level.locked, amulet,
							heap == null ? "none" : (heap.peek() == null ? "empty" : heap.peek().getClass().getSimpleName()),
							itemTarget, itemStep, exploreTarget, exploreStep,
							Dungeon.level.visited[ amulet ], Dungeon.level.mapped[ amulet ],
							com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel.known( Dungeon.level, amulet ),
							Dungeon.level.map[ amulet ],
							env.actionMask()[ Action.MOVE_N.index ], env.actionMask()[ Action.MOVE_W.index ],
							env.actionMask()[ Action.TRAVEL_ITEM.index ], env.actionMask()[ Action.TRAVEL_EXPLORE.index ],
							Dungeon.hero.belongings.getItem( com.shatteredpixel.shatteredpixeldungeon.items.Amulet.class ) != null,
							Statistics.amuletObtained,
							Dungeon.hero.belongings.backpack.items.size(), Dungeon.hero.belongings.backpack.capacity(),
							Dungeon.hero.belongings.backpack.items );
					System.out.flush();
				}
				if (env.running() && (Dungeon.depth != beforeDepth || Dungeon.branch != beforeBranch)){
					System.out.printf( "  floor %d.%d turn=%d%n", Dungeon.depth, Dungeon.branch, env.turnsTotal() );
					floorTurn = 0;
					hist = new int[ Action.values().length ];
				}
				if (env.running() && floorTurn % 1000 == 0){
					Hero hero = Dungeon.hero;
					StringBuilder actions = new StringBuilder();
					for (int i = 0; i < hist.length; i++) if (hist[ i ] > 0) actions.append( com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action.values()[ i ] ).append( '=' ).append( hist[ i ] ).append( ' ' );
					StringBuilder mobs = new StringBuilder();
					for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob : Dungeon.level.mobs){
						if (Dungeon.level.heroFOV[ mob.pos ] || mob.pos == hero.pos || Dungeon.level.distance( mob.pos, hero.pos ) <= 3)
							mobs.append( mob.getClass().getSimpleName() ).append( '@' ).append( mob.pos ).append( "(hp=" ).append( mob.HP ).append( '/' ).append( mob.HT ).append( ",fov=" ).append( Dungeon.level.heroFOV[ mob.pos ] ).append( ')' ).append( ' ' );
					}
					System.out.printf( "    stuck depth=%d turn=%d pos=%d hp=%d/%d str=%d dmg=%s wep=%s exit=%d length=%d mobs=%d view=%d/%d visible=%d buffs=%s [%s] actions=%s%n",
							Dungeon.depth, env.turnsTotal(), hero.pos, hero.HP, hero.HT, hero.STR, hero.damageRoll(), hero.belongings.attackingWeapon(),
							Dungeon.level.exit, Dungeon.level.length(), Dungeon.level.mobs.size(),
							Dungeon.level.viewDistance, hero.viewDistance, hero.visibleEnemies(), hero.buffs(), mobs, actions );
					System.out.flush();
					hist = new int[ Action.values().length ];
				}
			}
			System.out.printf( "  %s seed=%s deepest=%d depth=%d turns=%d reason=%s%n", heroClass, seed,
					Statistics.deepestFloor, Dungeon.depth, env.turnsTotal(), env.endReason() );
			System.out.flush();
		}
	}
}
