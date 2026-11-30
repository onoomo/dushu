package com.example.txtreader.a;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import java.util.Random;

/* JADX INFO: loaded from: classes.dex */
public class k {
    public static String a(String str) {
        String strB = b(str);
        char cCharAt = strB.length() == 0 ? (char) 0 : strB.charAt(0);
        if (!a(cCharAt)) {
            return ((cCharAt < 'A' || cCharAt > 'Z') && (cCharAt < 'a' || cCharAt > 'z')) ? "#" : String.valueOf(cCharAt).toUpperCase();
        }
        String[] strArrA = a.a.a.a.a(cCharAt, new a.a.a.a.b());
        return strArrA != null ? "" + strArrA[0].charAt(0) : String.valueOf((char) (new Random().nextInt(25) + 65));
    }

    public static void a(String str, Context context) {
        ((ClipboardManager) context.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText(null, str.trim()));
    }

    private static boolean a(char c) {
        return c >= 19968 && c <= 40891;
    }

    public static String b(String str) {
        while (str.length() != 0) {
            if (str.charAt(0) != 160 && str.charAt(0) != ' ' && str.charAt(0) != 12288 && str.charAt(0) != 65279) {
                return str;
            }
            if (str.length() <= 1) {
                return "";
            }
            str = str.substring(1);
        }
        return str;
    }
}
