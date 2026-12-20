package com.shatteredpixel.shatteredpixeldungeon.actors;

public final class DamageLog {

	public interface Listener {
		void onDamage( int amount, Object source );
	}

	private static Listener listener;

	private DamageLog(){}

	public static void listener( Listener value ){
		listener = value;
	}

	public static void record( int amount, Object source ){
		if (listener != null && amount > 0) listener.onDamage( amount, source );
	}
}
