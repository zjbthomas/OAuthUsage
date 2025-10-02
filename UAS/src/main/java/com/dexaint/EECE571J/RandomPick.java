package com.dexaint.EECE571J;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RandomPick {
	private final static int N = 50;
	private static final boolean SKIPGAME = true;
	
	public static void main(String[] args) throws Exception {
		// Load all APKs
		File rootDir = new File(args[0]);
		ArrayList<String> apkList = findApk(rootDir, 2);
		
		// Read APKs with OAuth
		ArrayList<String> oauthList = new ArrayList<String>();
		ArrayList<String> SPList = new ArrayList<String>();
		
		BufferedReader br = new BufferedReader(new FileReader(args[1]));
		for(String line; (line = br.readLine()) != null; ) {
			Pattern p = Pattern.compile("topselling_free_\\w+\\/.+\\.apk"); // Path format UNIX
			Matcher m = p.matcher(line);
			m.find();
			String apkPath = m.group(0);
			String SPs = line.replaceAll(apkPath, "");
			oauthList.add(apkPath);
			SPList.add(SPs);
		}
		br.close();
		
		// Generate N APKs without OAuth
		Random rand = new Random();
		ArrayList<Integer> outputApk = new ArrayList<Integer>();
		
		System.out.println("APKs without OAuth:");
		for (int n = 0; n < N; n++) {
			int index;
			do {
				index = rand.nextInt(apkList.size());
			} while ((SKIPGAME && apkList.get(index).contains("GAME"))
					|| oauthList.contains(apkList.get(index)) || outputApk.contains(index));
			
			outputApk.add(index);
			System.out.println(apkList.get(index));
		}
		System.out.println();
		
		// Generate N APKs with OAuth
		outputApk = new ArrayList<Integer>();
		System.out.println("APKs with OAuth:");
		for (int n = 0; n < N; n++) {
			int index;
			do {
				index = rand.nextInt(oauthList.size());
			} while ((SKIPGAME && oauthList.get(index).contains("GAME"))
					|| outputApk.contains(index));
			
			outputApk.add(index);
			System.out.println(oauthList.get(index) + SPList.get(index));
		}
	}
	
	public static ArrayList<String> findApk(File dir, int depth) throws Exception{
		ArrayList<String> ret = new ArrayList<String>();
	    for(File f: dir.listFiles()){
	        if(f.isFile() && f.toString().contains(".apk")){
	        	Pattern p = Pattern.compile("topselling_free.+\\.apk"); // Path format WINDOWS
				Matcher m = p.matcher(f.toString());
				m.find();
	        	ret.add(m.group(0).replaceAll("\\\\", "/")); // Change WINDOWS format to UNIX format
	        }else if(f.isDirectory() && depth != 1){
	        	ret.addAll(findApk(f, depth - 1));
	        }
	    }
	    return ret;
	}
}
