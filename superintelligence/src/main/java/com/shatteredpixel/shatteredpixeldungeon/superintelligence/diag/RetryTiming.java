package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import java.util.Locale;

final class RetryTiming {

	private long restore;
	private long pick;
	private long policy;
	private long trace;
	private long step;
	private int attempts;
	private int steps;

	void addRestore( long nanos ){ restore += nanos; }
	void addPick( long nanos ){ pick += nanos; }
	void addPolicy( long nanos ){ policy += nanos; }
	void addTrace( long nanos ){ trace += nanos; }
	void addStep( long nanos ){ step += nanos; }

	void attempt(){ attempts++; }
	void step(){ steps++; }

	String summary( long totalNanos ){
		long other = Math.max( 0L, totalNanos - restore - pick - policy - trace - step );
		return String.format( Locale.ROOT,
				"total=%.3fs restore=%.3fs pick=%.3fs policy=%.3fs trace=%.3fs step=%.3fs other=%.3fs attempts=%d steps=%d",
				totalNanos / 1e9, restore / 1e9, pick / 1e9, policy / 1e9, trace / 1e9, step / 1e9, other / 1e9,
				attempts, steps );
	}
}
