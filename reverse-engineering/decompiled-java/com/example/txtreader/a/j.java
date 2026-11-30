package com.example.txtreader.a;

import android.content.Context;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.text.TextUtils;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class j {
    public static boolean a() {
        return TextUtils.equals(Environment.getExternalStorageState(), "mounted");
    }

    public static String[] a(Context context) {
        StorageManager storageManager = (StorageManager) context.getSystemService("storage");
        try {
            return (String[]) storageManager.getClass().getMethod("getVolumePaths", null).invoke(storageManager, null);
        } catch (Exception e) {
            e.printStackTrace();
            List listC = c();
            String[] strArr = new String[listC.size()];
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 >= listC.size()) {
                    return strArr;
                }
                strArr[i2] = (String) listC.get(i2);
                i = i2 + 1;
            }
        }
    }

    private static String b() {
        return Environment.getExternalStorageDirectory().getPath();
    }

    private static List c() {
        String str;
        ArrayList arrayList = new ArrayList();
        String strB = b();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(Runtime.getRuntime().exec("mount").getInputStream()));
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                }
                if (!line.contains("secure") && !line.contains("asec") && !line.contains("media") && !line.contains("system") && !line.contains("cache") && !line.contains("sys") && !line.contains("data") && !line.contains("tmpfs") && !line.contains("shell") && !line.contains("root") && !line.contains("acct") && !line.contains("proc") && !line.contains("misc") && !line.contains("obb") && (line.contains("fat") || line.contains("fuse") || line.contains("ntfs"))) {
                    String[] strArrSplit = line.split(" ");
                    if (strArrSplit.length > 1 && (str = strArrSplit[1]) != null && !arrayList.contains(str) && str.contains("sd")) {
                        arrayList.add(strArrSplit[1]);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!arrayList.contains(strB)) {
            arrayList.add(strB);
        }
        return arrayList;
    }
}
