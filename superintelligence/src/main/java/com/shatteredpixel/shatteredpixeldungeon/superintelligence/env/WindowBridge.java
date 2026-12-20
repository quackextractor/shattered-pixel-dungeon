package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseAbility;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseSubclass;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTradeItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade;


public class WindowBridge {

	private WindowBridge() {}


	private static Window window(){
		return GameScene.answerableWindow();
	}


	public static boolean open(){
		if (GameScene.answerableSelector() != null) return false;
		Window w = window();
		return w instanceof WndOptions || w instanceof WndUpgrade || !collectButtons( w, scratch()).isEmpty();
	}

	private static final java.util.Set< String > CHOICE_WINDOWS = java.util.Set.of( "WndSadGhost", "WndWandmaker", "WndImpOld",
			"WndBlacksmith", "WndChooseSubclass", "WndChooseAbility", "WndMetamorphChoose", "WndMetamorphReplace", "WndInfoTalent", "WndAugment", "WndGuess",
			"WndClericSpells", "Trinity", "WndUseTrinity", "WndItemConfirm", "WndTrinket", "WndAlchemizeItem", "WndCombo", "WndUseItem", "WndResurrect", "WndMonkAbilities", "WndGhostHero" );

	private static final java.util.Set< String > ICON_WINDOWS = java.util.Set.of( "WndGuess", "WndClericSpells" );

	private static final java.util.Set< String > OFF_SCENE_WINDOWS = java.util.Set.of( "WndTrinket" );

	private static final java.util.ArrayDeque< Window > parents = new java.util.ArrayDeque<>();

	private static final com.watabou.noosa.Group holding = new com.watabou.noosa.Group();

	private static boolean choice( Window w ){
		return named( w, CHOICE_WINDOWS );
	}

	private static boolean named( Window w, java.util.Set< String > names ){
		for (Class< ? > c = w.getClass(); c != null && c != Window.class; c = c.getEnclosingClass() != null ? c.getEnclosingClass() : c.getSuperclass()){
			if (names.contains( c.getSimpleName() )) return true;
		}
		return false;
	}

	private static final ThreadLocal< java.util.ArrayList< com.shatteredpixel.shatteredpixeldungeon.ui.Button > > SCRATCH =
			ThreadLocal.withInitial( java.util.ArrayList::new );

	private static java.util.ArrayList< com.shatteredpixel.shatteredpixeldungeon.ui.Button > scratch(){
		java.util.ArrayList< com.shatteredpixel.shatteredpixeldungeon.ui.Button > out = SCRATCH.get();
		out.clear();
		return out;
	}

	private static java.util.ArrayList< com.shatteredpixel.shatteredpixeldungeon.ui.Button > collectButtons( Window w,
			java.util.ArrayList< com.shatteredpixel.shatteredpixeldungeon.ui.Button > buttons ){
		if (w == null || w instanceof WndOptions || !(w instanceof WndTradeItem || choice( w ))) return buttons;
		int n = w.memberCount();
		for (int i = 0; i < n; i++){
			com.watabou.noosa.Gizmo g = w.memberAt( i );
			if (g == null || !g.alive) continue;
			if (g instanceof RedButton && ((RedButton) g).active && g.visible) buttons.add( (RedButton) g );
			if (g instanceof com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton && g.visible && g.active
					&& ((com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton) g).item() != null){
				buttons.add( ((com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton) g).slot() );
			}
		}
		nestedButtons( w, buttons, named( w, ICON_WINDOWS ));
		return buttons;
	}

	private static void nestedButtons( com.watabou.noosa.Group group,
			java.util.ArrayList< com.shatteredpixel.shatteredpixeldungeon.ui.Button > buttons, boolean icons ){
		int n = group.memberCount();
		for (int i = 0; i < n; i++){
			com.watabou.noosa.Gizmo g = group.memberAt( i );
			if (g == null || !g.alive) continue;
			if (g instanceof TalentButton || (icons && g instanceof IconButton)){
				com.shatteredpixel.shatteredpixeldungeon.ui.Button button = (com.shatteredpixel.shatteredpixeldungeon.ui.Button) g;
				if (g.visible && button.active) buttons.add( button );
			} else if (g instanceof com.watabou.noosa.Group){
				nestedButtons( (com.watabou.noosa.Group) g, buttons, icons );
			}
		}
	}


	public static void age( EnvConfig config ){
		Window w = window();
		if (w == null) return;
		ageSeconds = (config == null) ? 0.25f : config.dialogAgeSeconds;
		float elapsed = com.watabou.noosa.Game.elapsed;
		com.watabou.noosa.Game.elapsed = ageSeconds;
		try {
			w.update();
		} finally {
			com.watabou.noosa.Game.elapsed = elapsed;
		}
	}


	public static float ageSeconds = 0.25f;


	public static void fillOptionMask( float[] mask ){
		Window w = window();
		java.util.Arrays.fill( mask, 0f );
		if (w instanceof WndUpgrade){
			WndUpgrade upgrade = (WndUpgrade) w;
			for (int i = 0; i < mask.length && i < 2; i++) mask[ i ] = upgrade.optionSelectable( i ) ? 1f : 0f;
			return;
		}
		if (w instanceof WndOptions){
			WndOptions options = (WndOptions) w;
			int count = options.optionCount();
			for (int i = 0; i < mask.length && i < count; i++) mask[ i ] = options.optionSelectable( i ) ? 1f : 0f;
			return;
		}
		int count = collectButtons( w, scratch()).size();
		for (int i = 0; i < mask.length && i < count; i++) mask[ i ] = 1f;
	}

	public static int optionCount(){
		Window w = window();
		if (w instanceof WndUpgrade) return 2;
		return (w instanceof WndOptions) ? ((WndOptions) w).optionCount() : collectButtons( w, scratch()).size();
	}

	public static boolean optionSelectable( int index ){
		Window w = window();
		if (w instanceof WndUpgrade) return ((WndUpgrade) w).optionSelectable( index );
		if (w instanceof WndOptions) return ((WndOptions) w).optionSelectable( index );
		return index >= 0 && index < collectButtons( w, scratch()).size();
	}

public static boolean selectOption( int index ){
		Window w = window();
		if (w instanceof WndUpgrade) return ((WndUpgrade) w).selectOption( index );
		if (w instanceof WndOptions) return ((WndOptions) w).selectOption( index );
		java.util.ArrayList< com.shatteredpixel.shatteredpixeldungeon.ui.Button > buttons = collectButtons( w, scratch());
		boolean parked = w != null && w == GameScene.headlessWindow();
		if (index < 0 || index >= buttons.size() || !press( w, buttons.get( index ))) return false;
		Window shown = GameScene.headlessWindow();
		if (parked && shown != null && shown != w && !destroyed( w )){
			holding.add( w );
			parents.push( w );
		}
		return true;
	}

	private static boolean press( Window w, com.shatteredpixel.shatteredpixeldungeon.ui.Button button ){
		boolean offScene = button instanceof TalentButton || named( w, OFF_SCENE_WINDOWS );
		return HeadlessGame.withQuickSlots( () -> offScene ? HeadlessGame.pressOffScene( button ) : button.press());
	}

	private static boolean destroyed( Window w ){
		return w.living( com.watabou.noosa.Gizmo.class ).isEmpty();
	}

	private static void restoreParent(){
		if (GameScene.headlessWindow() != null) return;
		while (!parents.isEmpty()){
			Window parent = parents.pop();
			if (!destroyed( parent )){
				holding.remove( parent );
				GameScene.show( parent );
				return;
			}
		}
	}

	public static void forgetParents(){
		for (Window parent : parents) holding.remove( parent );
		parents.clear();
	}


	public static void dismissUnanswerable(){
		restoreParent();
		Window w = window();
		if (w == null || open() || GameScene.answerableSelector() != null) return;
		w.onBackPressed();
		if (window() == w) w.hide();
	}

	public static boolean choosingSubclass(){
		return window() instanceof WndChooseSubclass;
	}

	public static boolean choosingAbility(){
		return window() instanceof WndChooseAbility;
	}

	public static boolean close(){
		if (!open()) return false;
		GameScene.clearHeadlessWindow();
		return true;
	}


	public static String describe(){
		Window w = GameScene.headlessWindow();
		if (w == null) return "none";
		return w.getClass().getSimpleName() + "(" + optionCount() + " options)";
	}
}
