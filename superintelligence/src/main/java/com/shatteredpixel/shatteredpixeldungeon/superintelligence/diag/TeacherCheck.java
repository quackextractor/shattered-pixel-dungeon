package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.ActionMapper;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessServices;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs.HeroEncoder;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs.InventoryEncoder;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.replay.Replay;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.replay.ReplayRecorder;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.EpisodeCollector;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.PPO;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Transition;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.train.PpoHyperparameters;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TeacherCheck {

	private static final int CHECKS = 8 + TeacherConductCases.CHECKS + TeacherTargetCases.CHECKS
			+ ClassKitCases.CHECKS + TenguCases.CHECKS;

	private static final String[] SEEDS = { "TEACHER-A", "TEACHER-B", "TEACHER-C", "TEACHER-D", "TEACHER-E", "TEACHER-F" };

	private static final List< String > failures = new ArrayList<>();

	public static void main( String[] args ){
		HeadlessServices.install( Scratch.dir( "teachercheck" ));
		HeadlessServices.disableSaving( true );

		checkTheTeacherDescends();
		checkAnUpdateMovesThePolicyTowardTheTeacher();
		checkADemonstrationIsImitated();
		checkEachEpisodeGetsAFreshTeacher();
		checkTheWeightDecaysToItsFloor();
		checkTheTeacherHealsOnTheMove();
		checkTheTeacherRestsWhenHurt();
		checkAHungryTeacherLooksForFood();
		TeacherConductCases.run( TeacherCheck::fail );
		TeacherTargetCases.run( TeacherCheck::fail );
		ClassKitCases.run( TeacherCheck::fail );
		TenguCases.run( TeacherCheck::fail );

		if (failures.isEmpty()){
			System.out.println( "[OK]     teacher: " + CHECKS + " checks passed" );
		} else {
			System.out.println( "[ERROR]  teacher: " + failures.size() + " of " + CHECKS + " checks failed" );
			for (String f : failures) System.out.println( "        " + f );
			System.exit( 1 );
		}
	}

	private static Action teacherAtHealth( int percent ){
		SPDEnv env = new SPDEnv( new EnvConfig(), HeadlessGame.install() );
		env.reset( SEEDS[ 0 ], HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Food );
		Dungeon.hero.HP = Dungeon.hero.HT * percent / 100;
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		bot.act( env, new int[ 1 ] );
		return bot.act( env, new int[ 1 ] );
	}

	private static void checkTheTeacherHealsOnTheMove(){
		Action action = teacherAtHealth( 80 );
		if (action == Action.REST) fail( "at 80% health the teacher rests; health returns as fast on the move, and 123 of 165 rest turns on floor 1 went this way" );
	}

	private static void checkTheTeacherRestsWhenHurt(){
		Action action = teacherAtHealth( 40 );
		if (action != Action.REST) fail( "at 40% health with nothing in view the teacher chose " + action );
	}

	private static void checkAHungryTeacherLooksForFood(){
		SPDEnv env = new SPDEnv( new EnvConfig(), HeadlessGame.install() );
		env.reset( SEEDS[ 0 ], HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Food );
		Dungeon.hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.class ).affectHunger( -350f );
		env.step( Action.WAIT, 0 );
		Action action = new DescentBot().act( env, new int[ 1 ] );
		if (action != Action.TRAVEL_EXPLORE && action != Action.TRAVEL_ITEM){
			fail( "a hungry teacher with no food chose " + action + "; every regular floor holds food, so it has to look" );
		}
	}

	private static void checkTheTeacherDescends(){
		int floors = 0;
		StringBuilder detail = new StringBuilder();
		for (String seed : SEEDS){
			SPDEnv env = new SPDEnv( new EnvConfig(), HeadlessGame.install() );
			env.reset( seed, HeroClass.WARRIOR );
			DescentBot bot = new DescentBot();
			int[] secondary = new int[ 1 ];
			int steps = 0;
			while (env.running() && steps < 6000){
				env.step( bot.act( env, secondary ), secondary[ 0 ] );
				steps++;
			}
			floors += env.deepestDepth() - 1;
			detail.append( ' ' ).append( seed ).append( "=d" ).append( env.deepestDepth() ).append( '/' )
					.append( env.running() ? "steps" : env.endReason().name() );
		}
		if (floors < SEEDS.length){
			fail( "DescentBot descended " + floors + " floors over " + SEEDS.length + " seeds:" + detail
					+ ". A teacher that does not leave floor 1 teaches nothing about descending." );
			return;
		}
		System.out.println( "  DescentBot descends " + floors + " floors over " + SEEDS.length + " seeds:" + detail );
	}

	private static void checkAnUpdateMovesThePolicyTowardTheTeacher(){
		float[] taught = teacherProbabilityAcrossAnUpdate( 1f );
		float[] untaught = teacherProbabilityAcrossAnUpdate( 0f );
		float gain = taught[ 1 ] - taught[ 0 ];
		float drift = untaught[ 1 ] - untaught[ 0 ];
		if (!(gain > 0.01f) || !(gain > 5f * Math.abs( drift ))){
			fail( "an update at zero advantage moved p(teacher) " + taught[ 0 ] + " -> " + taught[ 1 ]
					+ " with rl.teacher_weight 1 and " + untaught[ 0 ] + " -> " + untaught[ 1 ] + " with 0;"
					+ " the imitation term is not reaching the action head" );
			return;
		}
		System.out.println( "  one update moves p(teacher) " + taught[ 0 ] + " -> " + taught[ 1 ]
				+ " with weight 1, " + untaught[ 0 ] + " -> " + untaught[ 1 ] + " with 0" );
	}

	private static void checkADemonstrationIsImitated(){
		EnvConfig config = new EnvConfig();
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		env.reset( "TEACHER-DEMO", HeroClass.WARRIOR );
		ReplayRecorder recorder = new ReplayRecorder();
		recorder.begin( env.seedText(), HeroClass.WARRIOR.name(), 0, config.turnLimitPerFloor, config );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 40 && env.running(); i++){
			Action action = bot.act( env, secondary );
			recorder.record( action, secondary[ 0 ], env.mode() );
			float reward = (float) env.step( action, secondary[ 0 ] );
			recorder.afterStep( env.heroPosition(), reward, env.lastStepActed() ? 1 : 0 );
		}
		recorder.end( 0, 1, env.turnsTotal(), 0, "DEMONSTRATION" );
		Replay replay = recorder.replay();
		float[] taught = demoProbabilityAcrossAnUpdate( config, replay, 1f );
		float[] untaught = demoProbabilityAcrossAnUpdate( config, replay, 0f );
		if (taught == null){
			fail( "a " + replay.steps.size() + "-step demonstration did not come back as one flagged transition per"
					+ " step, each labelled with the recorded action" );
			return;
		}
		float gain = taught[ 1 ] - taught[ 0 ];
		if (!(gain > 0.002f) || !(gain > 5f * Math.abs( untaught[ 1 ] - untaught[ 0 ] ))){
			fail( "an update over a demonstration moved mean p(recorded action) " + taught[ 0 ] + " -> " + taught[ 1 ]
					+ " with rl.demo_weight 1 and " + untaught[ 0 ] + " -> " + untaught[ 1 ] + " with 0" );
			return;
		}
		System.out.println( "  a " + replay.steps.size() + "-step demonstration moves mean p(recorded) " + taught[ 0 ] + " -> "
				+ taught[ 1 ] + " with weight 1, " + untaught[ 0 ] + " -> " + untaught[ 1 ] + " with 0" );
	}

	private static void checkEachEpisodeGetsAFreshTeacher(){
		EnvConfig config = new EnvConfig();
		config.turnLimitTotal = 30;
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		env.reset( "TEACHER-A", HeroClass.WARRIOR );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 20 && env.running(); i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		boolean dirty = !bot.fresh();

		EpisodeCollector collector = new EpisodeCollector( config, new PPO( config, new Random( 44L )).network,
				new Random( 1 ), new Random( 2 ), 0.99f, 0.95f, 1f );
		collector.teacher( bot );
		boolean[] freshAtStart = new boolean[ 1 ];
		collector.listener( new EpisodeCollector.Listener() {
			@Override public void onEpisodeStart( String seedText, String hero ){ freshAtStart[ 0 ] = bot.fresh(); }
			@Override public void onDecision( com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode mode,
					Action action, int secondary ){}
		} );
		collector.run( env, "TEACHER-B", HeroClass.WARRIOR ).release();

		if (!dirty || !freshAtStart[ 0 ]){
			fail( "a teacher that labelled one episode started the next with " + (dirty ? "its old search map and hp"
					: "no state to clear, so the check proved nothing") + "; labels leak across seeds" );
			return;
		}
		System.out.println( "  a teacher reused by the collector starts each episode fresh" );
	}

	private static void checkTheWeightDecaysToItsFloor(){
		float start = PpoHyperparameters.teacherWeightAt( 1f, 30f, 0.3f, 0 );
		float halved = PpoHyperparameters.teacherWeightAt( 1f, 30f, 0.3f, 30 );
		float late = PpoHyperparameters.teacherWeightAt( 1f, 30f, 0.3f, 300 );
		float off = PpoHyperparameters.teacherWeightAt( 0f, 30f, 0.3f, 300 );
		if (start != 1f || Math.abs( halved - 0.5f ) > 1e-6f || late != 0.3f || off != 0f){
			fail( "teacher weight 1, half-life 30, floor 0.3 read " + start + " at generation 0, " + halved + " at 30, "
					+ late + " at 300, and " + off + " at 300 with weight 0; it has to start at the weight, halve per"
					+ " half-life, stop at the floor, and stay off at weight 0" );
			return;
		}
		System.out.println( "  teacher weight 1 -> " + halved + " at one half-life, held at " + late + ", off stays " + off );
	}

	private static float[] demoProbabilityAcrossAnUpdate( EnvConfig config, Replay replay, float weight ){
		PPO ppo = new PPO( config, new Random( 43L ));
		ppo.demoWeight = weight;
		ppo.entropyCoeff = 0f;
		ppo.epochs = 1;
		ppo.normaliseValues = false;
		EpisodeCollector collector = new EpisodeCollector( config, ppo.network, new Random( 1 ), new Random( 2 ), 0.99f, 0.95f, 1f );
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		List< Transition > demo = collector.demonstrate( env, replay, HeroClass.WARRIOR, 1_000_000_000 );
		if (demo.size() != replay.steps.size()) return null;
		for (int i = 0; i < demo.size(); i++){
			Transition t = demo.get( i );
			boolean labelled = t.liveHead != Policy.HEAD_ACTION || t.teacherIndex == Action.valueOf( replay.steps.get( i ).action ).index;
			if (!t.demonstration || !labelled) return null;
		}
		Transition first = demo.get( 0 );
		List< float[] > grids = new ArrayList<>();
		for (Transition t : demo){
			float[] g = new float[ ppo.network.gridLength() ];
			t.unpackGrid( g );
			grids.add( g );
		}
		float before = probability( ppo, grids.get( 0 ), first, first.teacherIndex );
		float meanBefore = meanDemoProbability( ppo, demo, grids );
		Transition anchor = copy( first, config, ppo );
		anchor.episodeId = 0;
		anchor.stepIndex = 0;
		anchor.oldLogProbability = (float) Math.log( Math.max( before, 1e-8f ));
		ppo.addAll( java.util.Collections.singletonList( anchor ));
		ppo.demonstrations.addAll( demo );
		ppo.update();
		return new float[]{ meanBefore, meanDemoProbability( ppo, demo, grids ) };
	}

	private static float meanDemoProbability( PPO ppo, List< Transition > demo, List< float[] > grids ){
		float sum = 0f;
		int n = 0;
		for (int i = 0; i < demo.size(); i++){
			Transition t = demo.get( i );
			if (t.liveHead != Policy.HEAD_ACTION) continue;
			sum += probability( ppo, grids.get( i ), t, t.teacherIndex );
			n++;
		}
		return n == 0 ? 0f : sum / n;
	}

	private static float[] teacherProbabilityAcrossAnUpdate( float weight ){
		EnvConfig config = new EnvConfig();
		PPO ppo = new PPO( config, new Random( 41L ));
		ppo.teacherWeight = weight;
		ppo.entropyCoeff = 0f;
		ppo.epochs = 1;
		ppo.normaliseValues = false;
		int teacher = Action.TRAVEL_EXPLORE.index;
		Random rng = new Random( 42L );
		float[] grid = new float[ ppo.network.gridLength() ];
		for (int i = 0; i < grid.length; i++) grid[ i ] = rng.nextInt( 5 ) == 0 ? 1f : 0f;
		Transition sample = Transition.take( grid.length, config.maxSlots * InventoryEncoder.FEATURES_PER_SLOT,
				HeroEncoder.FEATURES, Action.size(), config.maxSlots, ActionMapper.TARGET_COUNT, ppo.network.stateSize() );
		sample.packGrid( grid );
		java.util.Arrays.fill( sample.actionMask, 1f );
		ppo.network.resetState();
		ppo.network.saveState( sample.recurrentState );
		float before = probability( ppo, grid, sample, teacher );
		List< Transition > batch = new ArrayList<>();
		for (int i = 0; i < 8; i++){
			Transition t = i == 0 ? sample : copy( sample, config, ppo );
			t.liveHead = Policy.HEAD_ACTION;
			t.actionIndex = Action.WAIT.index;
			t.oldLogProbability = (float) Math.log( 1.0 / Action.size() );
			t.teacherIndex = teacher;
			t.episodeId = i;
			t.stepIndex = 0;
			batch.add( t );
		}
		ppo.addAll( batch );
		ppo.update();
		return new float[]{ before, probability( ppo, grid, sample, teacher ) };
	}

	private static Transition copy( Transition from, EnvConfig config, PPO ppo ){
		Transition t = Transition.take( from.gridCells, from.inventory.length, from.hero.length, from.actionMask.length,
				from.slotMask.length, from.targetMask.length, ppo.network.stateSize() );
		System.arraycopy( from.grid, 0, t.grid, 0, from.grid.length );
		System.arraycopy( from.actionMask, 0, t.actionMask, 0, from.actionMask.length );
		System.arraycopy( from.recurrentState, 0, t.recurrentState, 0, from.recurrentState.length );
		return t;
	}

	private static float probability( PPO ppo, float[] grid, Transition t, int index ){
		ppo.network.resetState();
		ppo.network.forward( grid, t.inventory, t.hero );
		float[] p = new float[ Action.size() ];
		Policy.probabilities( ppo.network.actionLogits(), t.actionMask, p );
		return p[ index ];
	}

	private static void fail( String message ){
		failures.add( message );
	}
}
