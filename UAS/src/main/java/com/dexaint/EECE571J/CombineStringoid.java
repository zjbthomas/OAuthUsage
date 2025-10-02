package com.dexaint.EECE571J;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.Gson;

public class CombineStringoid {
	
	private final static String MODE = "constants";
	
	private final static Gson gson = new Gson();
	
	public static void main(String[] args) throws Exception {
		// Find Stringoid output files
		File rootDir = new File(args[0]);
		ArrayList<File> outputList = findStringoidOutput(rootDir);
		
		// Find SPs from Stringoid output files
		HashMap<String, ArrayList<String>> results = new HashMap<String, ArrayList<String>>();
		for (File f : outputList) {
			String content = new String(Files.readAllBytes(Paths.get(f.getPath())));
			
			ArrayList<String> SPs = new ArrayList<String>();
			
			if (detectTwitterURL(content)) SPs.add("TwitterURL");
			if (detectInstagram(content)) SPs.add("Instagram");
			if (detectFlickr(content)) SPs.add("Flickr");
			if (detectStrava(content)) SPs.add("Strava");
			if (detectPlurk(content)) SPs.add("Plurk");
			if (detectGithub(content)) SPs.add("Github");
			if (detectFacebookURL(content)) SPs.add("FacebookURL");
			if (detectGoogleURL(content)) SPs.add("GoogleURL");
			
			Pattern p = Pattern.compile("topselling_free_\\w+");
			Matcher m = p.matcher(f.getPath());
			m.find();
			String category = m.group(0).substring(0, m.group(0).length() - MODE.length() - 1); // The last -1 for "_" character
			
			p = Pattern.compile(".+\\.apk");
			m = p.matcher(f.getName());
			m.find();
			String apkName = m.group(0);

			if (!SPs.isEmpty()) {
				results.put(category + "/" + apkName, SPs); // Path format UNIX
			}
		}
		
		// Update list
		BufferedReader br = new BufferedReader(new FileReader(args[1]));
		PrintWriter pw = new PrintWriter(new FileWriter(args[1].substring(0, args[1].length() - 4) + "_combined.txt"));
		for(String line; (line = br.readLine()) != null; ) {
			Pattern p = Pattern.compile("topselling_free_\\w+\\/.+\\.apk"); // Path format UNIX
			Matcher m = p.matcher(line);
			m.find();
			String apkPath = m.group(0);
			if (results.containsKey(apkPath)) {
				pw.print(line);
				for (String s : results.get(apkPath)) {
					pw.print(s + " ");
				}
				pw.println();
				// Remove handled apk
				results.remove(apkPath);
			} else {
				pw.println(line);
			}
		}
		br.close();
		
		// Handle remaining apk
		for (Entry<String, ArrayList<String>> entry : results.entrySet()) {
			pw.print(entry.getKey() + " ");
			for (String s : entry.getValue()) {
				pw.print(s + " ");
			}
			pw.println();
		}
		pw.close();
		
		System.out.println("Done.");
	}
	
	public static ArrayList<File> findStringoidOutput(File dir) throws Exception{
		ArrayList<File> ret = new ArrayList<File>();
	    for(File f: dir.listFiles()){
	        if(f.isFile() && f.toString().contains(".json")){
	        	ret.add(f);
	        }else if(f.isDirectory()){
	        	ret.addAll(findStringoidOutput(f));
	        }
	    }
	    return ret;
	}
	
	public static boolean detectTwitterURL(String content) {
		Url2Methods[] urls = gson.fromJson(content, StringoidParser.class).result.url2methods;
		for (Url2Methods url : urls) {
			for (Concat concat : url.url.concat) {
				if (concat.value.toLowerCase().contains("api.twitter.com/oauth")) {
					for (String s : url.methods) {
						if (!s.contains("Ltwitter4j")) {
							return true;
						}
					}
				}
			}
		}
		return false;
	}
	
	public static boolean detectInstagram(String content) {
		return content.toLowerCase().contains("instagram.com/oauth");
	}
	
	public static boolean detectFlickr(String content) {
		return content.toLowerCase().contains("flicker.com/services/oauth");
	}
	
	public static boolean detectStrava(String content) {
		return content.toLowerCase().contains("strava.com/oauth");
	}
	
	public static boolean detectPlurk(String content) {
		return content.toLowerCase().contains("plurk.com/oauth");
	}
	
	public static boolean detectGithub(String content) {
		return content.toLowerCase().contains("github.com/login/oauth");
	}
	
	public static boolean detectFacebookURL(String content) {
		Pattern p = Pattern.compile("facebook.com\\/v[0-9]*[\\.]{0,1}[0-8]*\\/dialog\\/oauth");
		Matcher m = p.matcher(content.toLowerCase());
		return content.toLowerCase().contains("facebook.com/dialog/oauth") || m.find();
	}
	
	public static boolean detectGoogleURL(String content) {
		Url2Methods[] urls = gson.fromJson(content, StringoidParser.class).result.url2methods;
		for (Url2Methods url : urls) {
			for (Concat concat : url.url.concat) {
				if (concat.value.toLowerCase().contains("accounts.google.com/o/oauth2")) {
					for (String s : url.methods) {
						if (!s.contains("Lcom/google")) {
							return true;
						}
					}
				}
			}
		}
		return false;
	}
}
