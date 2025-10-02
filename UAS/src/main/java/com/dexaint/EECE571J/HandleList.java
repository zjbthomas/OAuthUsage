package com.dexaint.EECE571J;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.regex.Pattern;

public class HandleList {
	private static final String PREFIX = "topselling_free_";
	private static final boolean SKIPGAME = true;
	
	public static void main(String[] args) throws IOException {
		// Open file to read
		BufferedReader br = new BufferedReader(new FileReader(args[0]));
		
		// Read file into different categories and SPs
		HashMap<String, HashMap<String, Integer>> statistics = new HashMap<String, HashMap<String, Integer>>();
	    HashMap<String, Integer> appCount = new HashMap<String, Integer>();
		for(String line; (line = br.readLine()) != null; ) {
	    	// Split by space
	        String[] records = line.split(" ");
	        // Find category
	        String category = records[0].replaceAll(PREFIX, "").
	        		substring(0, records[0].indexOf("/") - PREFIX.length()); // Path format UNIX
	        
	        if (SKIPGAME && category.contains("GAME")) {
	        	continue;
	        }
	        
	        if (!statistics.containsKey(category)) {
	        	HashMap<String, Integer> newHashMap = new HashMap<String, Integer>();
	        	for (int i = 1; i < records.length; i++) {
	        		newHashMap.put(records[i], 1);
	        	}
	        	statistics.put(category, newHashMap);
	        	appCount.put(category, 1);
	        } else {
	        	HashMap<String, Integer> storedHashMap = statistics.get(category);
	        	for (int i = 1; i < records.length; i++) {
	        		if (storedHashMap.containsKey(records[i])) {
	        			int count = storedHashMap.get(records[i]);
	        			storedHashMap.put(records[i], count + 1);
	        		} else {
	        			storedHashMap.put(records[i], 1);
	        		}
	        	}
	        	statistics.put(category, storedHashMap);
	        	
	        	int count = appCount.get(category);
	        	appCount.put(category, count + 1);
	        }
	    }
	    
		br.close();
		
	    // Print statistics of different categories
		// Print sorted category
		LinkedHashMap<String, Integer> sortedStatistics = sortHashMapByValues(appCount);
	    HashMap<String, Integer> SPStatistics = new HashMap<String, Integer>();
	    int appTotal = 0;
	    for (String category : sortedStatistics.keySet()) {
	    	System.out.println(category + " (" + appCount.get(category) + ")");
	    	for (String SP : statistics.get(category).keySet()) {
	    		System.out.println(SP + ": " + statistics.get(category).get(SP)
	    				+ " (" + ((double)statistics.get(category).get(SP) / appCount.get(category)) + ")");
	    		
	    		if (SPStatistics.containsKey(SP)) {
	    			int count = SPStatistics.get(SP);
	    			SPStatistics.put(SP, count + statistics.get(category).get(SP));
	    		} else {
	    			SPStatistics.put(SP, statistics.get(category).get(SP));
	    		}
	    	}
	    	System.out.println();
	    	
	    	appTotal += appCount.get(category);
	    }
	    
	    // Print total statistics
	    System.out.println("Total: (" + appTotal + ")");
	    for (String SP : SPStatistics.keySet()) {
	    	System.out.println(SP + ": " + SPStatistics.get(SP)
	    			+ " (" + ((double)SPStatistics.get(SP) / appTotal) + ")");
	    }
	    System.out.println();
	    
	    
	}
	
	public static LinkedHashMap<String, Integer> sortHashMapByValues(HashMap<String, Integer> input) {
		LinkedHashMap<String, Integer> output = new LinkedHashMap<String, Integer>();
		
		ArrayList<String> keys = new ArrayList<String>(input.keySet());
	    ArrayList<Integer> values = new ArrayList<Integer>(input.values());
	    Collections.sort(keys);
	    Collections.sort(values);
	    Collections.reverse(values);

	    Iterator<Integer> valueIt = values.iterator();
	    while (valueIt.hasNext()) {
	        Integer value = valueIt.next();
	        Iterator<String> keyIt = keys.iterator();

	        while (keyIt.hasNext()) {
	            String key = keyIt.next();

	            if (input.get(key) == value) {
	                keyIt.remove();
	                output.put(key, value);
	                break;
	            }
	        }
	    }
	    return output;
	}
}
