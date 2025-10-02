package com.dexaint.EECE571J;

import com.google.gson.annotations.SerializedName;

public class StringoidParser {
	Config config;
	Double runtime;
	Result result;
}

class Config {
	String analysis;
	String libs;
	String reachability;
}

class Result {
	Url2Methods[] url2methods;
	@SerializedName("wala-time")
	Double wala_time;
}

class Url2Methods {
	Url url;
	String[] methods;
}

class Url {
	Concat[] concat;
}

class Concat {
	String kind;
	String value;
}