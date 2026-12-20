package com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli;

import com.shatteredpixel.shatteredpixeldungeon.superintelligence.replay.Replay;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.replay.ReplayCatalog;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.replay.ReplayIO;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class DamageCommand {

	private DamageCommand(){}

	public static void main( String[] args ){
		int top = 3;
		boolean all = false;
		List<String> names = new ArrayList<>();
		for (int i = 0; i < args.length; i++){
			String arg = args[ i ];
			if (arg.equals( "--all" )){
				all = true;
			} else if (arg.equals( "--top" ) && i + 1 < args.length){
				try {
					top = Math.max( 1, Integer.parseInt( args[ ++i ] ));
				} catch (NumberFormatException e){
					System.err.println( "[ERROR] --top needs a number" );
					System.exit( 1 );
					return;
				}
			} else {
				names.add( arg );
			}
		}
		if (names.isEmpty() && !all){
			System.err.println( "[ERROR] damage needs a replay file or seed, or --all" );
			System.exit( 1 );
			return;
		}

		ReplayCatalog catalog = new ReplayCatalog();
		catalog.scan( ReplayCatalog.defaultDirectories());
		List<File> files = new ArrayList<>();
		if (all){
			for (ReplayCatalog.Entry entry : catalog.entries()) files.add( entry.file );
		}
		for (String name : names){
			File direct = new File( name );
			if (direct.isFile()){
				files.add( direct );
				continue;
			}
			List<ReplayCatalog.Entry> matches = catalog.find( name );
			if (matches.isEmpty()){
				System.err.println( "[ERROR] no recording named " + name );
				System.exit( 1 );
				return;
			}
			for (ReplayCatalog.Entry entry : matches) files.add( entry.file );
		}

		for (File file : files){
			try {
				Replay replay = ReplayIO.readHeader( file );
				System.out.println( render( replay, top ));
			} catch (IOException e){
				System.err.println( "[ERROR] cannot read " + file.getPath() + ": " + e.getMessage() );
			}
		}
	}

	public static String render( Replay replay, int top ){
		StringBuilder sb = new StringBuilder();
		sb.append( "seed=" ).append( replay.seedText )
				.append( " hero=" ).append( replay.heroClass )
				.append( " depth=" ).append( replay.depth )
				.append( " turns=" ).append( replay.turns )
				.append( " termination=" ).append( replay.termination )
				.append( '\n' );
		if (replay.damage.isEmpty() && replay.damageTail.isEmpty()){
			sb.append( "  no damage recorded (older recording or no damage taken)" );
			return sb.toString();
		}
		if (!replay.damageTail.isEmpty()){
			sb.append( "  top causes (last 20 turns): " ).append( top( replay.damageTail, top )).append( '\n' );
		}
		if (!replay.damage.isEmpty()){
			sb.append( "  top causes (whole run):     " ).append( top( replay.damage, top ));
		}
		return sb.toString();
	}

	private static String top( Map<String, Integer> damage, int limit ){
		List<Map.Entry<String, Integer>> entries = new ArrayList<>( damage.entrySet());
		entries.sort( Comparator.<Map.Entry<String, Integer>>comparingInt( Map.Entry::getValue )
				.reversed().thenComparing( Map.Entry::getKey ));
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < entries.size() && i < limit; i++){
			if (i > 0) sb.append( ", " );
			sb.append( entries.get( i ).getKey() ).append( ' ' ).append( entries.get( i ).getValue());
		}
		return sb.toString();
	}
}
