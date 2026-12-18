package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardBridgeRoom;
import com.watabou.utils.Rect;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessServices;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.MemorySaves;
import com.watabou.noosa.Scene;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;

public final class EngineSnapshot {

	private static final int SLOT = 0;

	private final MemorySaves.Snapshot saves;
	private final RandomState random;
	private final JournalState journal;
	private final int heroPos;
	private final float actorNow;
	private final boolean switchFlag;
	private final boolean resetFlag;
	private final Class<? extends Scene> requestedScene;
	private final InterlevelScene.Mode interlevelMode;
	private final LevelTransition curTransition;
	private final int returnDepth;
	private final int returnBranch;
	private final int returnPos;
	private final boolean fallIntoPit;
	private final int lastRegion;
	private final boolean autoContinue;
	private final int[] visiblePositions;
	private final int[] mindVisionPositions;
	private final int[] pathPositions;
	private final int[][] mobPaths;
	private final int[] heroPath;
	private final boolean[][] mobFov;
	private final boolean[] heroFov;
	private final Rect[] spaceRects;
	private final int[] actorIds;
	private final float[] actorTimes;
	private final int currentActorId;
	private final boolean heroReady;
	private final boolean heroResting;
	private final boolean heroCanSelfTrample;
	private final boolean heroDamageInterrupt;
	private final boolean heroWaitOrPickup;
	private final boolean heroWalkingToVisibleTrap;

	private EngineSnapshot( MemorySaves.Snapshot saves, RandomState random, JournalState journal,
			int heroPos, float actorNow, HeadlessGame game,
			int[] visiblePositions, int[] mindVisionPositions,
			int[] pathPositions, int[][] mobPaths, int[] heroPath,
			boolean[][] mobFov, boolean[] heroFov, Rect[] spaceRects,
			int[] actorIds, float[] actorTimes, int currentActorId,
			boolean heroReady, boolean heroResting, boolean heroCanSelfTrample,
			boolean heroDamageInterrupt, boolean heroWaitOrPickup, boolean heroWalkingToVisibleTrap ){
		this.saves = saves;
		this.random = random;
		this.journal = journal;
		this.heroPos = heroPos;
		this.actorNow = actorNow;
		this.visiblePositions = visiblePositions;
		this.mindVisionPositions = mindVisionPositions;
		this.pathPositions = pathPositions;
		this.mobPaths = mobPaths;
		this.heroPath = heroPath;
		this.mobFov = mobFov;
		this.heroFov = heroFov;
		this.spaceRects = spaceRects;
		this.actorIds = actorIds;
		this.actorTimes = actorTimes;
		this.currentActorId = currentActorId;
		this.heroReady = heroReady;
		this.heroResting = heroResting;
		this.heroCanSelfTrample = heroCanSelfTrample;
		this.heroDamageInterrupt = heroDamageInterrupt;
		this.heroWaitOrPickup = heroWaitOrPickup;
		this.heroWalkingToVisibleTrap = heroWalkingToVisibleTrap;
		switchFlag = game.switchFlag();
		resetFlag = game.resetFlag();
		requestedScene = game.requestedSceneClass();
		interlevelMode = InterlevelScene.mode;
		curTransition = InterlevelScene.curTransition;
		returnDepth = InterlevelScene.returnDepth;
		returnBranch = InterlevelScene.returnBranch;
		returnPos = InterlevelScene.returnPos;
		fallIntoPit = InterlevelScene.fallIntoPit;
		lastRegion = InterlevelScene.lastRegion;
		autoContinue = InterlevelScene.autoContinue;
	}

	public static EngineSnapshot capture( HeadlessGame game ){
		if (Dungeon.hero == null || Dungeon.level == null || !Dungeon.hero.isAlive()){
			throw new IllegalStateException( "cannot snapshot without a live hero on a level" );
		}
		try {
			Dungeon.saveGame( SLOT );
			Dungeon.saveLevel( SLOT );
		} catch (IOException e){
			throw new IllegalStateException( e );
		}
		ArrayList<Mob> mobs = new ArrayList<>( Dungeon.level.mobs );
		int[] pathPositions = new int[ mobs.size() ];
		int[][] mobPaths = new int[ mobs.size() ][];
		boolean[][] mobFov = new boolean[ mobs.size() ][];
		for (int i = 0; i < mobs.size(); i++){
			pathPositions[ i ] = mobs.get( i ).pos;
			mobPaths[ i ] = mobs.get( i ).snapshotPath();
			mobFov[ i ] = mobs.get( i ).snapshotFov();
		}
		ArrayList<Actor> actors = new ArrayList<>( Actor.all() );
		int[] actorIds = new int[ actors.size() ];
		float[] actorTimes = new float[ actors.size() ];
		for (int i = 0; i < actors.size(); i++){
			actorIds[ i ] = actors.get( i ).id();
			actorTimes[ i ] = actorTime( actors.get( i ) );
		}
		Actor currentActor = Actor.currentActor();
		int currentActorId = currentActor == null ? 0 : currentActor.id();
		return new EngineSnapshot(
				HeadlessServices.memory().snapshot(),
				RandomState.capture(),
				JournalState.capture(),
				Dungeon.hero.pos,
				actorNow(),
				game,
				positions( Dungeon.hero.getVisibleEnemies() ),
				positions( Dungeon.hero.mindVisionEnemies ),
				pathPositions,
				mobPaths,
				Dungeon.hero.snapshotPath(),
				mobFov,
				Dungeon.hero.snapshotFov(),
				snapshotSpaceRects(),
				actorIds,
				actorTimes,
				currentActorId,
				boolField( Dungeon.hero, "ready" ),
				boolField( Dungeon.hero, "resting" ),
				boolField( Dungeon.hero, "canSelfTrample" ),
				boolField( Dungeon.hero, "damageInterrupt" ),
				boolField( Dungeon.hero, "waitOrPickup" ),
				boolField( Dungeon.hero, "walkingToVisibleTrapInFog" ));
	}

	private static Rect[] snapshotSpaceRects(){
		if (!(Dungeon.level instanceof RegularLevel)) return null;
		ArrayList<Room> rooms = ((RegularLevel)Dungeon.level).rooms();
		Rect[] out = new Rect[ rooms.size() ];
		for (int i = 0; i < out.length; i++){
			Room room = rooms.get( i );
			if (room instanceof StandardBridgeRoom){
				out[ i ] = ((StandardBridgeRoom)room).snapshotSpaceRect();
			}
		}
		return out;
	}

	private static void restoreSpaceRects( Rect[] spaceRects ){
		if (spaceRects == null || !(Dungeon.level instanceof RegularLevel)) return;
		ArrayList<Room> rooms = ((RegularLevel)Dungeon.level).rooms();
		for (int i = 0; i < spaceRects.length && i < rooms.size(); i++){
			Room room = rooms.get( i );
			if (room instanceof StandardBridgeRoom){
				((StandardBridgeRoom)room).restoreSpaceRect( spaceRects[ i ] );
			}
		}
	}

	public void restore( HeadlessGame game ){
		clearUi();
		MemorySaves memory = HeadlessServices.memory();
		memory.restore( saves );
		try {
			Dungeon.loadGame( SLOT );
			Level level = Dungeon.loadLevel( SLOT );
			if (level == null) throw new IllegalStateException( "snapshot level missing" );
			com.watabou.utils.PathFinder.setMapSize( level.width(), level.height() );
			Dungeon.level = level;
			restoreSpaceRects( spaceRects );
			Dungeon.hero.pos = heroPos;
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob.restoreAllies( level, heroPos );
			com.shatteredpixel.shatteredpixeldungeon.actors.Actor.init();
			level.addRespawner();
			restoreActorTimes();
			restoreCurrentActor();
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light light =
					Dungeon.hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light.class );
			Dungeon.hero.viewDistance = light == null ? level.viewDistance
					: Math.max( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light.DISTANCE, level.viewDistance );
			Dungeon.hero.curAction = Dungeon.hero.lastAction = null;
			Dungeon.observe();
			Dungeon.hero.restoreEnemyTracking(
					mobsAt( visiblePositions ),
					mobsAt( mindVisionPositions ));
			for (int i = 0; i < pathPositions.length; i++){
				com.shatteredpixel.shatteredpixeldungeon.actors.Char ch = Actor.findChar( pathPositions[ i ] );
				if (ch != null){
					ch.restorePath( mobPaths[ i ] );
					ch.restoreFov( mobFov[ i ] );
				}
			}
			Dungeon.hero.restorePath( heroPath );
			Dungeon.hero.restoreFov( heroFov );
			restoreHeroTransients();
		} catch (IOException e){
			throw new IllegalStateException( e );
		}
		game.restoreSwitchState( switchFlag, resetFlag, requestedScene );
		InterlevelScene.mode = interlevelMode;
		InterlevelScene.curTransition = curTransition;
		InterlevelScene.returnDepth = returnDepth;
		InterlevelScene.returnBranch = returnBranch;
		InterlevelScene.returnPos = returnPos;
		InterlevelScene.fallIntoPit = fallIntoPit;
		InterlevelScene.lastRegion = lastRegion;
		InterlevelScene.autoContinue = autoContinue;
		memory.restore( saves );
		journal.restore();
		random.restore();
		setActorNow( actorNow );
	}

	private static void clearUi(){
		WindowBridge.forgetParents();
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.clearSelector();
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.clearHeadlessWindow();
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.clearPendingCellListener();
		SlotAction.clearPendingUseItem();
	}

	private static int[] positions( ArrayList<Mob> mobs ){
		int[] out = new int[ mobs.size() ];
		for (int i = 0; i < out.length; i++) out[ i ] = mobs.get( i ).pos;
		return out;
	}

	private static ArrayList<Mob> mobsAt( int[] positions ){
		ArrayList<Mob> out = new ArrayList<>( positions.length );
		for (int pos : positions){
			com.shatteredpixel.shatteredpixeldungeon.actors.Char ch = Actor.findChar( pos );
			if (ch instanceof Mob) out.add( (Mob)ch );
		}
		return out;
	}

	private static float actorTime( Object actor ){
		try {
			Field field = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.class.getDeclaredField( "time" );
			field.setAccessible( true );
			return field.getFloat( actor );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private static void setActorTime( Object actor, float value ){
		try {
			Field field = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.class.getDeclaredField( "time" );
			field.setAccessible( true );
			field.setFloat( actor, value );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private void restoreHeroTransients(){
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero = Dungeon.hero;
		setField( hero, "ready", heroReady );
		setField( hero, "resting", heroResting );
		setField( hero, "canSelfTrample", heroCanSelfTrample );
		setField( hero, "damageInterrupt", heroDamageInterrupt );
		setField( hero, "waitOrPickup", heroWaitOrPickup );
		setField( hero, "walkingToVisibleTrapInFog", heroWalkingToVisibleTrap );
	}

	private void restoreActorTimes(){
		for (int i = 0; i < actorIds.length; i++){
			Actor actor = Actor.findById( actorIds[ i ] );
			if (actor != null){
				setActorTime( actor, actorTimes[ i ] );
			}
		}
	}

	private void restoreCurrentActor(){
		try {
			Field field = Actor.class.getDeclaredField( "current" );
			field.setAccessible( true );
			field.set( null, currentActorId == 0 ? null : Actor.findById( currentActorId ) );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private static Field findField( Class<?> type, String name ){
		for (Class<?> c = type; c != null; c = c.getSuperclass()){
			try {
				Field field = c.getDeclaredField( name );
				field.setAccessible( true );
				return field;
			} catch (NoSuchFieldException ignored){
			}
		}
		throw new IllegalStateException( "missing field " + type.getName() + "." + name );
	}

	private static boolean boolField( Object target, String name ){
		try {
			return findField( target.getClass(), name ).getBoolean( target );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private static void setField( Object target, String name, boolean value ){
		try {
			findField( target.getClass(), name ).setBoolean( target, value );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private static void setFloatField( Object target, String name, float value ){
		try {
			findField( target.getClass(), name ).setFloat( target, value );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private static float actorNow(){
		try {
			Field field = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.class.getDeclaredField( "now" );
			field.setAccessible( true );
			return field.getFloat( null );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private static void setActorNow( float value ){
		try {
			Field field = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.class.getDeclaredField( "now" );
			field.setAccessible( true );
			field.setFloat( null, value );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}
}
