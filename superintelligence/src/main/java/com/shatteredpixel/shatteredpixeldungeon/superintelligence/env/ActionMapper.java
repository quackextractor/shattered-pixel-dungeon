package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;

import java.util.ArrayList;
import java.util.List;


public class ActionMapper {


	public static final int[][] TARGET_OFFSETS = {
			{  0,  0 },
			{  0, -1 },
			{  1, -1 },
			{  1,  0 },
			{  1,  1 },
			{  0,  1 },
			{ -1,  1 },
			{ -1,  0 },
			{ -1, -1 },
	};

	public static final int ADJACENT_COUNT = TARGET_OFFSETS.length;

	public static final int ENEMY_TARGETS = 4;

	public static final int TARGET_COUNT = ADJACENT_COUNT + ENEMY_TARGETS + 2;

	public static final int SELF_TARGET_ALIAS = ADJACENT_COUNT + ENEMY_TARGETS - 1;

	public static final int SELF_TARGET = ADJACENT_COUNT + ENEMY_TARGETS;

	public static final int FAR_TARGET = SELF_TARGET + 1;

	public static Action aimAction( int target ){
		return target == 0 ? Action.CANCEL : Action.USE;
	}

	private final EnvConfig config;


	private final ArrayList<Item> slots = new ArrayList<>();

	private final Item[] wornItems = new Item[5];


	private boolean zeroTimeModeExit;

	private boolean craftedMeatPie;

	public boolean craftedMeatPie(){
		return craftedMeatPie;
	}

	public void clearCraftedMeatPie(){
		craftedMeatPie = false;
	}

	public ActionMapper( EnvConfig config ){
		this.config = config;
		for (int i = 0; i < config.maxSlots - 1; i++) slots.add( null );
	}

	public static int cancelSlot( int maxSlots ){
		return maxSlots - 1;
	}

	private Hero hero(){
		return Dungeon.hero;
	}


	public void refreshSlots(){
		for (int i = 0; i < slots.size(); i++) slots.set( i, null );

		collectWorn();
		int nextEmpty = 0;
		boolean picking = GameScene.answerableSelector() != null;
		if (picking){
			for (Item worn : wornItems){
				if (worn == null) continue;
				int empty = firstEmpty( nextEmpty );
				if (empty < 0) break;
				slots.set( empty, worn );
				nextEmpty = firstEmpty( empty + 1 );
			}
		}

		nextEmpty = addBackpackItems( hero().belongings.backpack.items, nextEmpty );

		if (picking) return;
		for (Item worn : wornItems){
			if (worn == null) continue;
			int empty = firstEmpty( nextEmpty );
			if (empty < 0) break;
			if (!slots.contains( worn )){
				slots.set( empty, worn );
				nextEmpty = firstEmpty( empty + 1 );
			}
		}
	}

	private int addBackpackItems( java.util.ArrayList<Item> items, int nextEmpty ){
		for (int i = 0; i < items.size(); i++){
			Item item = items.get( i );
			int bound = Dungeon.quickslot.getSlot( item );
			if (bound >= 0 && bound < slots.size() && slots.get( bound ) == null){
				slots.set( bound, item );
				if (bound == nextEmpty) nextEmpty = firstEmpty( nextEmpty );
			} else {
				int empty = firstEmpty( nextEmpty );
				if (empty >= 0){
					slots.set( empty, item );
					nextEmpty = firstEmpty( empty + 1 );
				}
			}
			if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag){
				nextEmpty = addBackpackItems( ((com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) item).items, nextEmpty );
			}
		}
		return nextEmpty;
	}

	private int firstEmpty( int from ){
		int size = slots.size();
		while (from < size && slots.get( from ) != null) from++;
		return from < size ? from : -1;
	}

	private void collectWorn(){
		Hero hero = hero();
		wornItems[0] = hero.belongings.weapon;
		wornItems[1] = hero.belongings.armor;
		wornItems[2] = hero.belongings.artifact;
		wornItems[3] = hero.belongings.misc;
		wornItems[4] = hero.belongings.ring;
	}

	public ArrayList<Item> slots(){
		return slots;
	}


	public void noteZeroTimeModeExit(){
		zeroTimeModeExit = true;
	}


	public void clearZeroTimeModeExit(){
		zeroTimeModeExit = false;
	}

	public Item slot( int index ){
		return (index >= 0 && index < slots.size()) ? slots.get( index ) : null;
	}

	public String describeSlot( int index ){
		StringBuilder sb = new StringBuilder();
		Item item = slot( index );
		sb.append( "slot " ).append( index ).append( " = " )
				.append( item == null ? "nothing" : item.getClass().getSimpleName() );
		int bound = item == null ? -1 : Dungeon.quickslot.getSlot( item );
		sb.append( ", quickslot " ).append( bound );
		sb.append( ", backpack " );
		for (int i = 0; i < Math.min( slots.size(), 8 ); i++){
			Item carried = slots.get( i );
			sb.append( i ).append( '=' )
					.append( carried == null ? "-" : carried.getClass().getSimpleName() ).append( ' ' );
		}
		return sb.toString();
	}

	public void actionMask( EnvMode mode, float[] mask ){
		Travel.rules = config.travelRules;
		java.util.Arrays.fill( mask, 0f );

		if (mode == EnvMode.MENU){
			mask[Action.CANCEL.index] = 1f;
			if (WindowBridge.open()) mask[Action.MENU_SELECT.index] = 1f;
			return;
		}

		if (mode == EnvMode.INVENTORY && GameScene.answerableSelector() != null){
			mask[Action.CANCEL.index] = 1f;
			float[] pickable = new float[ slots.size() ];
			slotMask( pickable );
			for (float p : pickable) if (p > 0.5f) mask[Action.USE.index] = 1f;
			return;
		}

		if (mode == EnvMode.SLOT || mode == EnvMode.INVENTORY){

			int flags = slotCapabilities();
			mask[Action.CANCEL.index] = 1f;
			if ((flags & CAP_USABLE) != 0) mask[Action.USE.index] = 1f;
			if ((flags & CAP_DROP) != 0) mask[Action.DROP.index] = 1f;
			if ((flags & CAP_THROW) != 0) mask[Action.THROW.index] = 1f;
			if ((flags & CAP_MENU) != 0) mask[Action.ITEM_MENU.index] = 1f;
			return;
		}

		if (mode == EnvMode.TALENT){
			mask[Action.CANCEL.index] = 1f;
			if (!talentChoices().isEmpty()) mask[Action.MENU_SELECT.index] = 1f;
			return;
		}

		if (mode == EnvMode.ALCHEMY){
			mask[Action.CANCEL.index] = 1f;
			if (!alchemyChoices().isEmpty()) mask[Action.MENU_SELECT.index] = 1f;
			return;
		}

		if (mode == EnvMode.TARGETING){
			mask[Action.CANCEL.index] = 1f;
			mask[Action.USE.index] = 1f;
			return;
		}

		int flags = slotCapabilities();
		boolean progressUse = config.subModeProgressOnly ? (flags & CAP_PROGRESS) != 0 : (flags & CAP_USABLE) != 0;
		boolean interactable = Surroundings.adjacentMob()
				|| Surroundings.adjacentInteractable()
				|| Surroundings.reachableEnemy() >= 0;
		Hero hero = hero();
		mask[Action.WAIT.index] = 1f;
		mask[Action.REST.index] = 1f;
		mask[Action.SEARCH.index] = 1f;
		if (progressUse) mask[Action.USE.index] = 1f;
		if ((flags & CAP_DROP) != 0) mask[Action.DROP.index] = 1f;
		if ((flags & CAP_THROW) != 0) mask[Action.THROW.index] = 1f;
		if ((flags & CAP_MENU) != 0) mask[Action.ITEM_MENU.index] = 1f;
		if (interactable) mask[Action.INTERACT.index] = 1f;
		if (!config.subModeProgressOnly || progressUse) mask[Action.OPEN_INVENTORY.index] = 1f;
		if (TalentPicker.spendableCount( hero ) > 0) mask[Action.TALENT.index] = 1f;
		if (com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator.action != null) mask[Action.INDICATOR.index] = 1f;
		if (config.allowAlchemy && !alchemyChoices().isEmpty()) mask[Action.ALCHEMY.index] = 1f;
		if (Surroundings.moveLegal( Action.MOVE_N )) mask[Action.MOVE_N.index] = 1f;
		if (Surroundings.moveLegal( Action.MOVE_NE )) mask[Action.MOVE_NE.index] = 1f;
		if (Surroundings.moveLegal( Action.MOVE_E )) mask[Action.MOVE_E.index] = 1f;
		if (Surroundings.moveLegal( Action.MOVE_SE )) mask[Action.MOVE_SE.index] = 1f;
		if (Surroundings.moveLegal( Action.MOVE_S )) mask[Action.MOVE_S.index] = 1f;
		if (Surroundings.moveLegal( Action.MOVE_SW )) mask[Action.MOVE_SW.index] = 1f;
		if (Surroundings.moveLegal( Action.MOVE_W )) mask[Action.MOVE_W.index] = 1f;
		if (Surroundings.moveLegal( Action.MOVE_NW )) mask[Action.MOVE_NW.index] = 1f;
		int step = Travel.step( Action.TRAVEL_STAIRS, false );
		if (step >= 0 && (step == hero.pos || !hero.rooted)) mask[Action.TRAVEL_STAIRS.index] = 1f;
		step = Travel.step( Action.TRAVEL_EXPLORE, false );
		if (step >= 0 && (step == hero.pos || !hero.rooted)) mask[Action.TRAVEL_EXPLORE.index] = 1f;
		step = Travel.step( Action.TRAVEL_ITEM, false );
		if (step >= 0 && (step == hero.pos || !hero.rooted)) mask[Action.TRAVEL_ITEM.index] = 1f;

		if (zeroTimeModeExit){
			zeroTimeModeExit = false;
			ZeroTimeExit.mask( mask );
		}
	}


	public boolean targetMask( EnvMode mode, int index ){
		if (index < 0 || index >= TARGET_COUNT) return false;
		if (index == 0) return true;
		if (index == SELF_TARGET) return true;
		if (index == FAR_TARGET) return mode == EnvMode.TARGETING && Surroundings.farTargetCell() >= 0;
		if (index >= ADJACENT_COUNT) return Surroundings.enemyTarget( index ) >= 0;
		return Surroundings.insideMap( Surroundings.targetCell( index ) );
	}

	public void fillTargetMask( EnvMode mode, float[] mask ){
		java.util.Arrays.fill( mask, 0f );
		mask[0] = 1f;
		for (int i = 1; i < ADJACENT_COUNT; i++){
			mask[i] = Surroundings.insideMap( Surroundings.targetCell( i ) ) ? 1f : 0f;
		}
		int enemies = Surroundings.visibleEnemyCount();
		for (int k = 0; k < ENEMY_TARGETS; k++){
			int index = ADJACENT_COUNT + k;
			if (index == SELF_TARGET_ALIAS){
				mask[index] = 1f;
			} else {
				mask[index] = k < enemies ? 1f : 0f;
			}
		}
		mask[SELF_TARGET] = 1f;
		if (mode == EnvMode.TARGETING && Surroundings.farTargetCell() >= 0) mask[FAR_TARGET] = 1f;
	}


	public void slotMask( float[] mask ){
		WndBag.ItemSelector picking = GameScene.answerableSelector();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			mask[ i ] = item != null && (picking == null || picking.itemSelectable( item )) ? 1f : 0f;
		}
		for (int i = n; i < mask.length; i++) mask[ i ] = 0f;
	}


	public void slotMask( EnvMode mode, float[] mask ){
		if (mode == EnvMode.MENU){
			WindowBridge.fillOptionMask( mask );
			return;
		}

		if (mode == EnvMode.ALCHEMY ){
			for (int i = 0; i < mask.length; i++) mask[ i ] = 0f;
			int options = alchemyChoices().size();
			for (int i = 0; i < options && i < mask.length; i++) mask[ i ] = 1f;
			return;
		}

		if (mode != EnvMode.TALENT){
			slotMask( mask );
			return;
		}

		for (int i = 0; i < mask.length; i++) mask[ i ] = 0f;
		List<Talent> options = talentChoices();
		for (int i = 0; i < options.size() && i < mask.length; i++) mask[ i ] = 1f;
	}


	public List<Talent> talentChoices(){
		return TalentPicker.available( hero() );
	}


	public List<com.shatteredpixel.shatteredpixeldungeon.items.Recipe> alchemyChoices(){
		if (!config.allowAlchemy) return java.util.List.of();
		if (!AlchemyAction.brewing( hero() )) return java.util.List.of();
		return AlchemyAction.recipes( hero() );
	}

	public boolean apply( Action action, int slotOrTarget ){
		if (action == null) return false;
		Hero hero = hero();
		Travel.rules = config.travelRules;
		Travel.remember();

		if (hero.resting && action != Action.REST){
			hero.resting = false;
		}

		switch (action) {
			case WAIT:
				hero.rest( false );
				return true;

			case REST:
				hero.rest( true );
				hero.resting = false;
				return true;

			case SEARCH:
				hero.search( true );
				hero.next();
				return true;

			case USE:
			case DROP:
			case THROW:
			case ITEM_MENU:

				SlotAction.clearPendingUseItem();
				return false;

			case OPEN_INVENTORY:
			case TALENT:
			case ALCHEMY:

				return true;

			case INDICATOR:

				if (com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator.action == null) return false;
				com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator.action.doAction();
				return true;

			case CANCEL:

				return true;

			case INTERACT:
				return interact( slotOrTarget );

			case TRAVEL_STAIRS:
			case TRAVEL_EXPLORE:
			case TRAVEL_ITEM:
				int step = Travel.step( action, true );
				return step >= 0 && handleCell( step );

			default:
				break;
		}

		return handleCell( Surroundings.offsetCell( action.dx, action.dy ));
	}


	public boolean applySecondary( EnvMode mode, Action action, int index ){
		switch (mode) {
			case TARGETING:

				if (action == Action.CANCEL){
					return SlotAction.cancelPendingUse( hero() );
				}
				return resolveTarget( index );

			case MENU:
				if (action == Action.CANCEL) return WindowBridge.close();
				return WindowBridge.selectOption( index );

			case TALENT:
				return action == Action.MENU_SELECT && TalentPicker.spend( hero(), index );

			case ALCHEMY:
				if (action != Action.MENU_SELECT) return false;
				if (!AlchemyAction.brewing( hero() )) {
					return false;
				}
				boolean meatPie = AlchemyAction.isMeatPie(
						alchemyChoices().get( Math.min( index, alchemyChoices().size() - 1 )));
				boolean brewed = AlchemyAction.craft( hero(), index );
				if (brewed && meatPie) craftedMeatPie = true;
				return brewed;

			case SLOT:
			case INVENTORY:
				if (mode == EnvMode.INVENTORY && GameScene.answerableSelector() != null){
					return SlotAction.pick( action == Action.USE ? slot( index ) : null );
				}
				if (PickupTrace.enabled() && action == Action.DROP) PickupTrace.drop( hero(), this, index );
				return SlotAction.execute( hero(), slot( index ), action, config.allowEquipping );

			default:
				return false;
		}
	}


	private boolean resolveTarget( int index ){
		CellSelector.Listener aim = GameScene.pendingCellListener();
		GameScene.clearPendingCellListener();
		if (GameScene.isDefaultCellListener( aim )) aim = null;
		if (aim == null) aim = GameScene.takeCellListener();

		if (aim != null ){
			aim.onSelect( Surroundings.targetCell( index ) );
			return true;
		}

		Item pending = SlotAction.pendingUseItem();
		if (pending != null && pending.usesTargeting){
			SlotAction.castAt( hero(), pending, Surroundings.targetCell( index ) );
			return true;
		}
		return false;
	}


	private boolean handleCell( int cell ){
		if (!Surroundings.insideMap( cell )) return false;

		Hero hero = hero();

		if (cell != hero.pos && !Dungeon.level.adjacent( hero.pos, cell ) && cell != Surroundings.reachableEnemy()) return false;

		if (hero.handle( cell )) {
			hero.next();
			return true;
		}
		return false;
	}

	private boolean interact( int direction ){
		return handleCell( interactCell( direction ));
	}

	public static int interactCell( int direction ){
		int cell = direction > 0 && direction < ADJACENT_COUNT ? Surroundings.targetCell( direction ) : -1;
		return cell >= 0 && Surroundings.interactive( cell ) ? cell : Surroundings.pickInteractCell();
	}


	private static final int CAP_USABLE = 1, CAP_PROGRESS = 2, CAP_DROP = 4, CAP_THROW = 8, CAP_MENU = 16;
	private static final Action[] ACTIONS = Action.values();

	private int slotCapabilities(){
		Hero hero = hero();
		int flags = 0;
		boolean allowEquipping = config.allowEquipping;
		for (int i = 0; i < slots.size(); i++){
			if (flags == (CAP_USABLE | CAP_PROGRESS | CAP_DROP | CAP_THROW | CAP_MENU)) break;
			Item item = slots.get( i );
			if (item == null) continue;
			boolean equipped = item.isEquipped( hero );
			if (!equipped) flags |= CAP_DROP;
			List<String> actions = item.actions( hero );
			if (!equipped && actions.contains( Item.AC_THROW )) flags |= CAP_THROW;
			for (String candidate : actions){
				if (!candidate.equals( Item.AC_DROP ) && !candidate.equals( Item.AC_THROW )
						&& !candidate.equals( EquipableItem.AC_EQUIP ) && !candidate.equals( EquipableItem.AC_UNEQUIP )){
					flags |= CAP_MENU;
					break;
				}
			}
			String action = SlotAction.resolveAction( item, actions );
			if (action == null || action.equals( Item.AC_THROW )) continue;
			flags |= CAP_USABLE;
			if (allowEquipping && item instanceof EquipableItem && !item.usesTargeting
					&& !(equipped && !action.equals( EquipableItem.AC_UNEQUIP ) && !action.equals( EquipableItem.AC_EQUIP ))){
				continue;
			}
			flags |= CAP_PROGRESS;
		}
		return flags;
	}

	public int offsetCell( int dx, int dy ){
		return Surroundings.offsetCell( dx, dy );
	}

	public int targetCell( int index ){
		return Surroundings.targetCell( index );
	}

	public int farTarget(){
		return Surroundings.farTargetCell();
	}

	public boolean adjacentForSale(){
		return Surroundings.adjacentForSale();
	}
}
