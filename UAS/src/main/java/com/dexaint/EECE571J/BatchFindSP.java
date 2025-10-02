package com.dexaint.EECE571J;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class BatchFindSP {
	private final static int ARGSLENGTH = 3;
	private static String results = "";
	
	public static void main(String[] args) throws Exception {
		String startPoint = null;
		if (args.length < ARGSLENGTH) {
			System.out.println("Not enough arguments!");
			return;
		} else if (args.length == ARGSLENGTH + 1) {
			startPoint = args[ARGSLENGTH];
		}
		
		// Find APKs from input folder
		File rootDir = new File(args[2]);
		ArrayList<File> apkList = findApk(rootDir, 2);
		
		// Delete existing results
		String resultsPath = rootDir.getPath() + "\\results.txt";
		Files.deleteIfExists(Paths.get(resultsPath));
		
		for (File f : apkList) {
			// Skip until starting point detected
			if (startPoint != null && !startPoint.equals(f.toString())) {
				continue;
			} else {
				startPoint = null;
			}
			
			soot(args[0], args[1], f.toString());
			
			if (FindSP.detected) {
				for (String s : FindSP.info) {
					results += (s + " ");
				}
				results += "\n";
			}
		}
		
		String regex = rootDir.getPath().replaceAll("\\\\", "\\\\\\\\") + "\\\\";
		results = results.replaceAll(regex, "");
		writeToFile(resultsPath, results);
	}
	
	public static synchronized void writeToFile(String path, String str) throws IOException {
		PrintWriter pw = new PrintWriter(new FileWriter(path));
		pw.print(str);
		pw.close();
	}
	
	public static void soot(String rtPath, String sdkPath, String apkPath) throws Exception {
		// Generate input parameters for Soot
		ArrayList<String> sootInputs = new ArrayList<String>();
		sootInputs.add("-cp");
		sootInputs.add(rtPath);
		sootInputs.add("-android-jars");
		sootInputs.add(sdkPath);
		sootInputs.add("-process-dir");
		sootInputs.add(apkPath);
		
		FindSP.main(sootInputs.toArray(new String[sootInputs.size()]));
	}
	
	public static ArrayList<File> findApk(File dir, int depth) throws Exception{
		ArrayList<File> ret = new ArrayList<File>();
	    for(File f: dir.listFiles()){
	        if(f.isFile() && f.toString().contains(".apk")){
	        	ret.add(f);
	        }else if(f.isDirectory() && depth != 1){
	        	ret.addAll(findApk(f, depth - 1));
	        }
	    }
	    return ret;
	}
}
