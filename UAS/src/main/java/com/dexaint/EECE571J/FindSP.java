package com.dexaint.EECE571J;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import soot.Body;
import soot.BodyTransformer;
import soot.G;
import soot.PackManager;
import soot.PatchingChain;
import soot.Scene;
import soot.SootClass;
import soot.Transform;
import soot.Unit;
import soot.Value;
import soot.ValueBox;
import soot.jimple.AbstractStmtSwitch;
import soot.jimple.AssignStmt;
import soot.jimple.InvokeExpr;
import soot.jimple.InvokeStmt;
import soot.options.Options;

public class FindSP {
	
	private static boolean debug = false;
	
	public static ArrayList<String> info;
	public static String apkPath;
	public static boolean detected;
	
	public static void main(String[] args) {
		
		
		// Initialize variables
		for (int i = 0; i < args.length; i++) {
			if (args[i].equals("-process-dir")) {
				apkPath = args[i + 1];
				break;
			}
		}
		
		info = new ArrayList<String>();
		info.add(apkPath);
		
		detected = false;
		
		ArrayList<String> argsInput = new ArrayList<String>(Arrays.asList(args));
		if (argsInput.contains("-debug")) {
			debug = true;
			argsInput.remove("-debug");
		}
		
		args = argsInput.toArray(new String[argsInput.size()]);
		// Run soot
		G.reset();
		initSoot();
		soot.Main.main(args);
		
		// TODO: detect password-based authentication
		
		if (detected) {
			String combinedStr = "";
			for (String s : FindSP.info) {
				combinedStr += (s + " ");
			}
			System.out.println(combinedStr);
		}
	}
	
	public static void initSoot() {
		//Set options
		Options.v().set_src_prec(Options.src_prec_apk);
	
		Options.v().set_output_format(Options.output_format_none);
		//Options.v().set_output_format(Options.output_format_jimple);
		
		Options.v().set_allow_phantom_refs(true);
		Options.v().set_process_multiple_dex(true);
	
		// Set basic class
		Scene.v().addBasicClass("java.io.PrintStream",SootClass.SIGNATURES);
		Scene.v().addBasicClass("java.lang.System",SootClass.SIGNATURES);
		
		PackManager.v().getPack("jtp").add(new Transform("jtp.findSP", new BodyTransformer() {
	
			@Override
			protected void internalTransform(final SootClass c, final Body b, String phaseName, Map options) {
				final PatchingChain<Unit> units = b.getUnits();	
				for(Iterator<Unit> iter = units.snapshotIterator(); iter.hasNext();) {
					final Unit u = (Unit) iter.next();
					u.apply(new AbstractStmtSwitch() {
	
						public void caseInvokeStmt(InvokeStmt stmt) {
							InvokeExpr invokeExpr = stmt.getInvokeExpr();
							FindSP.handleInvokeExpr(b, u, c, invokeExpr);
						}
					
					
						public void caseAssignStmt(AssignStmt stmt) {
							Value rightOp = stmt.getRightOp();
							if (rightOp instanceof InvokeExpr) {
								FindSP.handleInvokeExpr(b, u, c, (InvokeExpr) rightOp);
							}
						}
					});
				}
			}
	
			@Override
			protected void internalTransform(Body b, String phaseName, Map<String, String> options) {
				return;
			}
		}));
	}
	
	public static void handleInvokeExpr(Body b, Unit u, SootClass c, InvokeExpr invokeExpr) {
		String className = c.getName();
		String methodName = invokeExpr.getMethod().getName();
		String methodClassName = invokeExpr.getMethod().getDeclaringClass().getName();
		
		// Google
		if (detectGoogle(className, methodName, methodClassName)) {
			if (!info.contains("Google")) {
				info.add("Google");
			}
			detected = true;
		}
		
		// GoogleMigrate
		if (detectGoogleMigrate(b, u, className, invokeExpr)) {
			if (!info.contains("GoogleMigrate")) {
				info.add("GoogleMigrate");
			}
			detected = true;
		}
		
		// GoogleV1
		if (detectGoogleV1(b, u, className, invokeExpr)) {
			if (!info.contains("GoogleV1")) {
				info.add("GoogleV1");
			}
			detected = true;
		}
		
		// Facebook
		if (detectFacebook(className, methodName, methodClassName)) {
			if (!info.contains("Facebook")) {
				info.add("Facebook");
			}
			detected = true;
		}
		
		// Facebook V3
		if (detectFacebookV3(className, methodName, methodClassName)) {
			if (!info.contains("FacebookV3")) {
				info.add("FacebookV3");
			}
			detected = true;
		}
		
		// Twitter Authentication
		if (detectTwitterAuthentication(className, methodName, methodClassName)) {
			if (!info.contains("TwitterAuthentication")) {
				info.add("TwitterAuthentication");
			}
			detected = true;
		}
		
		// Twitter Authorization
		if (detectTwitterAuthorization(className, methodName, methodClassName)) {
			if (!info.contains("TwitterAuthorization")) {
				info.add("TwitterAuthorization");
			}
			detected = true;
		}
		
		// Twitter4J
		if (detectTwitter4J(className, methodName, methodClassName)) {
			if (!info.contains("Twitter4J")) {
				info.add("Twitter4J");
			}
			detected = true;
		}
		
		// VK
		if (detectVK(className, methodName, methodClassName)) {
			if (!info.contains("VK")) {
				info.add("VK");
			}
			detected = true;
		}
		
		// LinkedIn
		if (detectLinkedIn(className, methodName, methodClassName)) {
			if (!info.contains("LinkedIn")) {
				info.add("LinkedIn");
			}
			detected = true;
		}
		
		// Amazon
		if (detectAmazon(className, methodName, methodClassName)) {
			if (!info.contains("Amazon")) {
				info.add("Amazon");
			}
			detected = true;
		}
		
		// Foursquare
		if (detectFoursquare(className, methodName, methodClassName)) {
			if (!info.contains("Foursquare")) {
				info.add("Foursquare");
			}
			detected = true;
		}
	}
	
	public static boolean detectGoogle(String className, String methodName, String methodClassName) {
		if (methodName.equals("getClient")) {
			if (methodClassName.contains("com.google.android.gms.auth.api.signin.GoogleSignIn")) {
				if (!className.contains("com.google")) {
					if (debug) {
						System.out.println("Google in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean detectGoogleMigrate(Body b, Unit u, String className, InvokeExpr invokeExpr) {
		String methodName = invokeExpr.getMethod().getName();
		String methodClassName = invokeExpr.getMethod().getDeclaringClass().getName();
		
		if (methodName.equals("addApi") || methodName.equals("addApiIfAvailable")) {
			if (methodClassName.contains("com.google.android.gms.common.api.GoogleApiClient$Builder")) {
				if (!className.contains("com.google")) {
					String arg = invokeExpr.getArg(0).toString();
					Unit curUnit = u;
					do {
						curUnit = b.getUnits().getPredOf(curUnit);
						if (curUnit.getDefBoxes().size() != 0 && curUnit.getDefBoxes().get(0).getValue().toString().equals(arg)) {
							if (curUnit.getUseBoxes().size() != 0 && curUnit.getUseBoxes().get(0).getValue().toString().contains("<com.google.android.gms.auth.api.Auth: com.google.android.gms.common.api.Api GOOGLE_SIGN_IN_API>")) {
								if (debug) {
									System.out.println("Google (Migrate) in " + className + ": " + methodClassName + "." + methodName);
								}
								return true;
							} else {
								return false;
							}
						}
					} while (b.getUnits().getPredOf(curUnit) != null);
				}
			}
		}
		return false;
	}
	
	public static boolean detectGoogleV1(Body b, Unit u, String className, InvokeExpr invokeExpr) {
		String methodName = invokeExpr.getMethod().getName();
		String methodClassName = invokeExpr.getMethod().getDeclaringClass().getName();
		
		if (methodName.equals("addApi") || methodName.equals("addApiIfAvailable")) {
			if (methodClassName.contains("com.google.android.gms.common.api.GoogleApiClient$Builder")) {
				if (!className.contains("com.google")) {
					String arg = invokeExpr.getArg(0).toString();
					Unit curUnit = u;
					do {
						curUnit = b.getUnits().getPredOf(curUnit);
						if (curUnit.getDefBoxes().size() != 0 && curUnit.getDefBoxes().get(0).getValue().toString().equals(arg)) {
							if (curUnit.getUseBoxes().size() != 0 && curUnit.getUseBoxes().get(0).getValue().toString().contains("<com.google.android.gms.plus.Plus: com.google.android.gms.common.api.Api API>")) {
								if (debug) {
									System.out.println("Google (V1) in " + className + ": " + methodClassName + "." + methodName);
								}
								return true;
							} else {
								return false;
							}
						}
					} while (b.getUnits().getPredOf(curUnit) != null);
				}
			}
		}
		return false;
	}
	
	public static boolean detectFacebook(String className, String methodName, String methodClassName) {
		if (methodName.equals("registerCallback")) {
			if (methodClassName.contains("com.facebook.login.LoginManager") || methodClassName.contains("com.facebook.login.LoginButton")) {
				if (!className.contains("com.facebook")) {
					if (debug) {
						System.out.println("Facebook in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean detectFacebookV3(String className, String methodName, String methodClassName) {
		if (methodName.equals("addCallback")) {
			if (methodClassName.contains("com.facebook.Session")) {
				if (!className.contains("com.facebook")) {
					if (debug) {
						System.out.println("Facebook (V3) in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean detectTwitterAuthentication(String className, String methodName, String methodClassName) {
		if (methodName.equals("setCallback")) {
			if (methodClassName.contains("com.twitter.sdk.android.core.identity.TwitterLoginButton")) {
				if (!className.contains("com.twitter")) {
					if (debug) {
						System.out.println("Twitter (Authentication) in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean detectTwitterAuthorization(String className, String methodName, String methodClassName) {
		if (methodName.equals("authorize")) {
			if (methodClassName.contains("com.twitter.sdk.android.core.identity.TwitterAuthClient")) {
				if (!className.contains("com.twitter")) {
					if (debug) {
						System.out.println("Twitter (Authorization) in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean detectTwitter4J(String className, String methodName, String methodClassName) {
		if (methodName.equals("getOAuthRequestToken")) {
			if (methodClassName.contains("twitter4j.auth.OAuthSupport")) {
				if (!className.contains("twitter4j")) {
					if (debug) {
						System.out.println("Twitter4J in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean detectVK(String className, String methodName, String methodClassName) {
		if (methodName.equals("initialize")) {
			if (methodClassName.contains("com.vk.sdk.VKSdk")) {
				if (!className.contains("com.vk")) {
					if (debug) {
						System.out.println("VK in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean detectLinkedIn(String className, String methodName, String methodClassName) {
		if (methodName.equals("init")) {
			if (methodClassName.contains("com.linkedin.platform.LISessionManager")) {
				if (!className.contains("com.linkedin")) {
					if (debug) {
						System.out.println("LinkedIn in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
	
	
	public static boolean detectAmazon(String className, String methodName, String methodClassName) {
		if (methodName.equals("registerListener")) {
			if (methodClassName.contains("com.amazon.identity.auth.device.api.workflow.RequestContext")) {
				if (!className.contains("com.amazon")) {
					if (debug) {
						System.out.println("Amazon in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean detectFoursquare(String className, String methodName, String methodClassName) {
		if (methodName.equals("getConnectIntent")) {
			if (methodClassName.contains("com.foursquare.android.nativeoauth.FoursquareOAuth")) {
				if (!className.contains("com.foursquare")) {
					if (debug) {
						System.out.println("Foursquare in " + className + ": " + methodClassName + "." + methodName);
					}
					return true;
				}
			}
		}
		return false;
	}
}
