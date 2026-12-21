/*
 * Decompiled with CFR 0.152.
 */
package mods.battlegear2.api.core;

public class BattlegearTranslator {
    public static boolean debug = false;
    public static boolean obfuscatedEnv;

    public static String getMapedFieldName(String fieldName, String devName) {
        return obfuscatedEnv ? fieldName : devName;
    }

    public static String getMapedClassName(String className) {
        return "net/minecraft/" + className.replace(".", "/");
    }

    public static String getMapedMethodName(String methodName, String devName) {
        return obfuscatedEnv ? methodName : devName;
    }
}

