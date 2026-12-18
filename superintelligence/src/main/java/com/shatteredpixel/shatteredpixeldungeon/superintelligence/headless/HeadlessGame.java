package com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless;

import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.glscripts.Script;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;
import com.watabou.utils.PlatformSupport;


public class HeadlessGame extends Game {


	private boolean switchRequested = false;


	private Class<? extends Scene> requestedSceneClass = null;

	public HeadlessGame(){
		super( HeadlessScene.class, new HeadlessPlatform() );
	}


	public static HeadlessGame install(){

		GameScene.headlessGameplay( true );

		GameScene.headlessMobSprite(
				com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.LevelPipeline::spriteFor );
		if (HeadlessServices.installed && Game.instance instanceof HeadlessGame){
			return (HeadlessGame) Game.instance;
		}
		HeadlessGame game = new HeadlessGame();
		game.primeStatics();
		return game;
	}


	private void primeStatics(){
		width  = 480;
		height = 320;
		density = 1f;
		version = "";
		versionCode = com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.v4_0_0;
		timeScale = 1f;
		elapsed = 1f/60f;
		timeTotal = 0f;

		Camera.reset();

		HeadlessSprites.sizeTextures( com.shatteredpixel.shatteredpixeldungeon.Assets.Interfaces.ICONS );

		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.headlessEmitter(
				new com.watabou.noosa.particles.Emitter() );

		if (com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera == null) {
			com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera =
					Camera.createFullscreen( 1f );
			Camera.add( com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera );
		}
	}

	@Override
	public void create(){

	}

	@Override
	public void resize(int width, int height){

	}

	@Override
	public void render(){

	}

	@Override
	public void pause(){
		if (scene != null) scene.onPause();
		Script.reset();
	}

	@Override
	public void resume(){

	}

	@Override
	public void finish(){

	}

	@Override
	public void destroy(){

	}

	@Override
	protected void step(){

		if (requestedReset){
			requestedReset = false;
			requestedSceneClass = sceneClass;
			switchRequested = true;
		}
	}

	@Override
	protected void draw(){

	}

	@Override
	protected void update(){

		elapsed = 1f/60f;
		timeTotal += elapsed;
	}

	@Override
	protected void switchScene(){

		scene = null;
		elapsed = 0f;
		timeScale = 1f;
		timeTotal = 0f;
	}

	@Override
	protected void logException(Throwable tr){

		tr.printStackTrace();
	}


	public static boolean renderStateRequired(){
		return false;
	}


	public boolean switchRequested(){
		return switchRequested || requestedReset;
	}


	public boolean switchFlag(){
		return switchRequested;
	}


	public boolean resetFlag(){
		return requestedReset;
	}


	public Class<? extends Scene> requestedSceneClass(){
		return requestedSceneClass;
	}


	public void restoreSwitchState( boolean switchFlag, boolean resetFlag, Class<? extends Scene> sceneClass ){
		switchRequested = switchFlag;
		requestedReset = resetFlag;
		requestedSceneClass = sceneClass;
	}


	public void clearSwitchRequest(){
		switchRequested = false;
		requestedReset = false;
		requestedSceneClass = null;
	}


	public static boolean pressOffScene( com.shatteredpixel.shatteredpixeldungeon.ui.Button button ){
		return withParkedWindows( button::press );
	}


	public static < T > T withParkedWindows( java.util.function.Supplier< T > action ){
		if (!(Game.instance instanceof HeadlessGame)) return action.get();
		HeadlessGame game = (HeadlessGame) Game.instance;
		java.util.List< com.watabou.noosa.Gizmo > shown = new java.util.ArrayList<>();
		Scene was = game.scene;
		game.scene = new Scene(){
			@Override
			public synchronized com.watabou.noosa.Gizmo addToFront( com.watabou.noosa.Gizmo g ){
				shown.add( g );
				return g;
			}
		};
		try {
			return action.get();
		} finally {
			game.scene = was;
			for (com.watabou.noosa.Gizmo g : shown){
				if (g instanceof com.shatteredpixel.shatteredpixeldungeon.ui.Window) GameScene.show( (com.shatteredpixel.shatteredpixeldungeon.ui.Window) g );
			}
		}
	}


	public static boolean withQuickSlots( java.util.function.BooleanSupplier press ){
		if (!(Game.instance instanceof HeadlessGame)) return press.getAsBoolean();
		com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton[] standIns =
				new com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton[ com.shatteredpixel.shatteredpixeldungeon.QuickSlot.SIZE ];
		try {
			for (int i = 0; i < standIns.length; i++) standIns[ i ] = new com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton( i );
			return press.getAsBoolean();
		} finally {
			com.shatteredpixel.shatteredpixeldungeon.actors.Char target = com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton.lastTarget;
			for (com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton standIn : standIns) if (standIn != null) standIn.destroy();
			com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton.reset();
			com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton.lastTarget = target;
		}
	}


	public static class HeadlessScene extends Scene {
		@Override public void create() { }
	}


	public static class HeadlessPlatform extends PlatformSupport {

		@Override public void updateDisplaySize() { }
		@Override public void updateSystemUI() { }
		@Override public boolean connectedToUnmeteredNetwork() { return false; }
		@Override public boolean supportsVibration() { return false; }
		@Override public void vibrate(int ms) { }
		@Override public void setupFontGenerators(int pageSize, boolean systemFont) { }
		@Override protected FreeTypeFontGenerator getGeneratorForString(String string) { return null; }
		@Override public String[] splitforTextBlock(String string, boolean split) { return new String[]{ string }; }
	}
}
