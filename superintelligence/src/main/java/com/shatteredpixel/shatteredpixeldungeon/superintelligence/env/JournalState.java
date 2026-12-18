package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import com.shatteredpixel.shatteredpixeldungeon.journal.Document;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class JournalState {

	private final List<Map<String, Integer>> pages;

	private JournalState( List<Map<String, Integer>> pages ){
		this.pages = pages;
	}

	static JournalState capture(){
		List<Map<String, Integer>> pages = new ArrayList<>();
		for (Document document : Document.values()){
			Map<String, Integer> states = new LinkedHashMap<>();
			for (String page : document.pageNames()){
				states.put( page, state( document, page ));
			}
			pages.add( states );
		}
		return new JournalState( pages );
	}

	void restore(){
		Document.resetPages();
		Document[] documents = Document.values();
		for (int i = 0; i < documents.length; i++){
			Document document = documents[ i ];
			Map<String, Integer> states = pages.get( i );
			for (Map.Entry<String, Integer> entry : states.entrySet()){
				document.deletePage( entry.getKey() );
				if (entry.getValue() == Document.FOUND){
					document.findPage( entry.getKey() );
				} else if (entry.getValue() == Document.READ){
					document.readPage( entry.getKey() );
				}
			}
		}
	}

	private static int state( Document document, String page ){
		if (document.isPageRead( page )) return Document.READ;
		if (document.isPageFound( page )) return Document.FOUND;
		return Document.NOT_FOUND;
	}
}
