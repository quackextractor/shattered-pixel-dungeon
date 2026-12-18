package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.StateSnapshot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessServices;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class SnapshotCheck {

	private static final String SEED = "SNAP-ALPHA";
	private static final int WARMUP_TURNS = 25;
	private static final int REPLAY_STEPS = 140;

	private SnapshotCheck(){}

	public static void main( String[] args ){
		HeadlessServices.install( Scratch.dir( "snapshotcheck" ));
		HeadlessServices.disableSaving( true );
		EnvConfig config = new EnvConfig();
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		env.reset( SEED, HeroClass.WARRIOR );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		while (env.running() && (env.turnsTotal() < WARMUP_TURNS || env.mode() != EnvMode.WORLD)){
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
		}
		if (!env.running()){
			fail( "episode ended during warmup" );
		}
		StateSnapshot snapshot = StateSnapshot.capture( env );
		String base = signature( env );
		System.out.println( "base turn " + env.turnsTotal() + " depth " + env.depth() + " sig " + base );

		List<Action> actions = new ArrayList<>();
		List<Integer> slots = new ArrayList<>();
		List<String> signatures = new ArrayList<>();
		List<Long> rewards = new ArrayList<>();
		List<String> deeps = new ArrayList<>();
		while (env.running() && actions.size() < REPLAY_STEPS){
			Action action = bot.act( env, secondary );
			int slot = secondary[ 0 ];
			int stepIndex = actions.size();
			if (stepIndex >= 58 && stepIndex <= 63){
				System.out.println( "rec before " + stepIndex + " action " + action + " slot " + slot
						+ " mode " + env.mode() + " turn " + env.turnsTotal() + " now " + Actor.now()
						+ " ready " + Dungeon.hero.ready + " cur " + Dungeon.hero.curAction
						+ " window " + com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.WindowBridge.describe()
						+ " pos " + Dungeon.hero.pos );
			}
			double reward = env.step( action, slot );
			if (stepIndex >= 58 && stepIndex <= 63){
				System.out.println( "rec after  " + stepIndex + " reward " + reward + " mode " + env.mode()
						+ " turn " + env.turnsTotal() + " now " + Actor.now()
						+ " ready " + Dungeon.hero.ready + " cur " + Dungeon.hero.curAction
						+ " window " + com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.WindowBridge.describe()
						+ " pos " + Dungeon.hero.pos );
			}
			actions.add( action );
			slots.add( slot );
			rewards.add( Double.doubleToRawLongBits( reward ));
			signatures.add( signature( env ));
			deeps.add( deep( env ));
		}
		boolean recordedRunning = env.running();
		var recordedReason = env.endReason();
		System.out.println( "recorded " + actions.size() + " steps, running " + recordedRunning
				+ (recordedRunning ? "" : " reason " + recordedReason));

		snapshot.restore( env );
		if (!base.equals( signature( env ))){
			fail( "restored signature differs: " + signature( env ));
		}
		String expectedBaseDeep = deeps.get( 0 );
		System.out.println( "base deep restored rng=" + rngHash());
		for (int i = 0; i < actions.size(); i++){
			if (!env.running()){
				fail( "replay ended early at step " + i + " reason " + env.endReason());
			}
			if (i >= 58 && i <= 63){
				System.out.println( "rpl before " + i + " action " + actions.get( i ) + " slot " + slots.get( i )
						+ " mode " + env.mode() + " turn " + env.turnsTotal() + " now " + Actor.now()
						+ " ready " + Dungeon.hero.ready + " cur " + Dungeon.hero.curAction
						+ " window " + com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.WindowBridge.describe()
						+ " pos " + Dungeon.hero.pos );
			}
			double reward = env.step( actions.get( i ), slots.get( i ));
			if (i >= 58 && i <= 63){
				System.out.println( "rpl after  " + i + " reward " + reward + " mode " + env.mode()
						+ " turn " + env.turnsTotal() + " now " + Actor.now()
						+ " ready " + Dungeon.hero.ready + " cur " + Dungeon.hero.curAction
						+ " window " + com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.WindowBridge.describe()
						+ " pos " + Dungeon.hero.pos );
			}
			String actual = signature( env );
			if (Double.doubleToRawLongBits( reward ) != rewards.get( i )){
				System.out.println( "step " + i + " action " + actions.get( i ) + " slot " + slots.get( i )
						+ " depth " + env.depth() + " turn " + env.turnsTotal() + " now " + Actor.now());
				System.out.println( "  expected sig " + signatures.get( i ));
				System.out.println( "  actual   sig " + actual );
				fail( "reward differs at step " + i + ": " + reward + " vs "
						+ Double.longBitsToDouble( rewards.get( i )));
			}
			if (!actual.equals( signatures.get( i ))){
				fail( "state differs at step " + i + " (" + actions.get( i ) + ")\n  expected "
						+ signatures.get( i ) + "\n  actual   " + actual);
			}
			String deepNow = deep( env );
			if (!deepNow.equals( deeps.get( i ))){
				String a = deeps.get( i ), b = deepNow;
				int p = 0;
				while (p < a.length() && p < b.length() && a.charAt(p) == b.charAt(p)) p++;
				System.out.println( "DEEP diff at step " + i + " (" + actions.get( i ) + ")\n  exp ..."
						+ a.substring( Math.max( 0, p - 120 ), Math.min( a.length(), p + 160 ))
						+ "\n  act ..." + b.substring( Math.max( 0, p - 120 ), Math.min( b.length(), p + 160 )));
				fail( "deep state differs at step " + i );
			}
		}
		if (env.running() != recordedRunning || env.endReason() != recordedReason){
			fail( "episode end differs after replay" );
		}
		System.out.println( "[OK] exact replay of " + actions.size() + " steps" );

		snapshot.restore( env );
		Action branchAction = null;
		int branchSlot = 0;
		for (Action candidate : Action.values()){
			int index = candidate.index;
			if (index < env.actionMask().length && env.actionMask()[ index ] > 0f){
				branchAction = candidate;
				branchSlot = firstAllowed( env );
				break;
			}
		}
		if (branchAction == null) fail( "no allowed branch action" );
		double rewardA = env.step( branchAction, branchSlot );
		String sigA = signature( env );

		snapshot.restore( env );
		if (!base.equals( signature( env ))) fail( "restore before second A differs" );
		double rewardA2 = env.step( branchAction, branchSlot );
		if (rewardA != rewardA2 || !sigA.equals( signature( env ))){
			fail( "branch A not repeatable" );
		}
		System.out.println( "[OK] branch A repeatable: " + branchAction + " reward " + rewardA );

		snapshot.restore( env );
		Action other = null;
		for (Action candidate : Action.values()){
			if (candidate == branchAction) continue;
			int index = candidate.index;
			if (index < env.actionMask().length && env.actionMask()[ index ] > 0f){
				other = candidate;
				break;
			}
		}
		if (other != null && env.mode() == EnvMode.WORLD){
			env.step( other, firstAllowed( env ));
			System.out.println( "branch B " + other + " -> " + (sigA.equals( signature( env )) ? "same state" : "different state" ));
		}
		snapshot.restore( env );
		env.step( branchAction, branchSlot );
		if (!sigA.equals( signature( env ))) fail( "branch A differs after B" );
		System.out.println( "[OK] branch A matches after B" );

		int captures = 10;
		long start = System.nanoTime();
		for (int i = 0; i < captures; i++) StateSnapshot.capture( env );
		long captureNs = System.nanoTime() - start;
		StateSnapshot timing = StateSnapshot.capture( env );
		start = System.nanoTime();
		for (int i = 0; i < captures; i++) timing.restore( env );
		long restoreNs = System.nanoTime() - start;
		System.out.printf( "capture %.2f ms, restore %.2f ms%n",
				captureNs / 1e6 / captures, restoreNs / 1e6 / captures );
		System.out.println( "[OK] snapshot exact" );
	}

	private static int firstAllowed( SPDEnv env ){
		for (int slot = 0; slot < env.slotMask().length; slot++){
			if (env.slotMask()[ slot ] > 0f) return slot;
		}
		return 0;
	}

	private static String signature( SPDEnv env ){
		StringBuilder out = new StringBuilder();
		out.append( "d=" ).append( Dungeon.depth ).append( '/' ).append( Dungeon.branch )
				.append( " g=" ).append( Statistics.deepestFloor )
				.append( " p=" ).append( Dungeon.hero.pos )
				.append( " hp=" ).append( Dungeon.hero.HP ).append( '/' ).append( Dungeon.hero.HT )
				.append( " lvl=" ).append( Dungeon.hero.lvl ).append( " xp=" ).append( Dungeon.hero.exp )
				.append( " now=" ).append( Float.floatToRawIntBits( Actor.now() ))
				.append( " turn=" ).append( env.turnsTotal() )
				.append( " mode=" ).append( env.mode() ).append( " run=" ).append( env.running())
				.append( " grid=" ).append( Arrays.hashCode( env.gridPacked() ))
				.append( " inv=" ).append( Arrays.hashCode( env.inventory() ))
				.append( " feat=" ).append( Arrays.hashCode( env.heroFeatures() ))
				.append( " gold=" ).append( Dungeon.gold );
		for (Mob mob : Dungeon.level.mobs){
			out.append( " m:" ).append( mob.getClass().getSimpleName() )
					.append( '@' ).append( mob.pos ).append( ':' ).append( mob.HP );
		}
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap heap : Dungeon.level.heaps.valueList()){
			out.append( " h:" ).append( heap.pos ).append( ':' ).append( heap.peek() == null ? "empty" : heap.peek().getClass().getSimpleName() )
					.append( 'x' ).append( heap.size());
		}
		return out.toString();
	}

	private static String deep( SPDEnv env ){
		StringBuilder out = new StringBuilder();
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h = Dungeon.hero;
		out.append( "hero{rest=" ).append( h.resting ).append( ",fov=" )
				.append( Arrays.hashCode( h.fieldOfView )).append( ",vis=" ).append( h.visibleEnemies())
				.append( ",cool=" ).append( h.cooldown()).append( ",atk=" )
				.append( h.attackTarget() == null ? -1 : h.attackTarget().id()).append( "} " );
		List<Mob> mobs = new ArrayList<>( Dungeon.level.mobs );
		mobs.sort( java.util.Comparator.comparingInt( Mob::id ));
		for (Mob mob : mobs){
			out.append( mob.getClass().getSimpleName() ).append( '#' ).append( mob.id())
					.append( "@" ).append( mob.pos ).append( ":t=" ).append( field( mob, "target" ))
					.append( ",e=" ).append( mob.currentEnemy() == null ? -1 : mob.currentEnemy().id())
					.append( ",seen=" ).append( mob.enemySeen()).append( ",al=" ).append( mob.alerted())
					.append( ",st=" ).append( mob.state == null ? "null" : mob.state.getClass().getSimpleName())
					.append( ",cool=" ).append( mob.cooldown())
					.append( ",path=" ).append( Arrays.toString( mob.snapshotPath()))
					.append( ",fov=" ).append( Arrays.hashCode( mob.fieldOfView ))
					.append( ",vd=" ).append( mob.viewDistance ).append( ",fly=" ).append( mob.flying )
					.append( ",align=" ).append( mob.alignment ).append( ",inv=" ).append( mob.invisible )
					.append( ",root=" ).append( mob.rooted ).append( ",par=" ).append( mob.paralysed )
					.append( "; " );
		}
		out.append( "dist=" ).append( Arrays.hashCode( com.watabou.utils.PathFinder.distance ));
		out.append( " pass=" ).append( Arrays.hashCode( Dungeon.level.passable ))
				.append( " open=" ).append( Arrays.hashCode( Dungeon.level.openSpace ))
				.append( " map=" ).append( Arrays.hashCode( Dungeon.level.map ));
		out.append( " rng=" ).append( rngHash());
		return out.toString();
	}

	private static String rngHash(){
		return StateSnapshot.randomFingerprint();
	}

	private static Object field( Object target, String name ){
		try {
			java.lang.reflect.Field f = target.getClass().getField( name );
			return f.get( target );
		} catch (ReflectiveOperationException e){
			try {
				java.lang.reflect.Field f = target.getClass().getSuperclass().getDeclaredField( name );
				f.setAccessible( true );
				return f.get( target );
			} catch (ReflectiveOperationException e2){
				return "?";
			}
		}
	}

	private static void fail( String message ){
		System.err.println( "[ERROR] " + message );
		System.exit( 1 );
	}
}
