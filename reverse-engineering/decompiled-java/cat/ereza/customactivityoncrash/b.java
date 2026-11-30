package cat.ereza.customactivityoncrash;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;

/* JADX INFO: loaded from: classes.dex */
final class b implements Thread.UncaughtExceptionHandler {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ Thread.UncaughtExceptionHandler f882a;

    b(Thread.UncaughtExceptionHandler uncaughtExceptionHandler) {
        this.f882a = uncaughtExceptionHandler;
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public void uncaughtException(Thread thread, Throwable th) {
        Log.e("CustomActivityOnCrash", "App has crashed, executing CustomActivityOnCrash's UncaughtExceptionHandler", th);
        if (a.l(a.f874a)) {
            Log.e("CustomActivityOnCrash", "App already crashed in the last 2 seconds, not starting custom error activity because we could enter a restart loop. Are you sure that your app does not crash directly on init?", th);
            if (this.f882a != null) {
                this.f882a.uncaughtException(thread, th);
                return;
            }
        } else {
            a.b(a.f874a, new Date().getTime());
            if (a.h == null) {
                Class unused = a.h = a.i(a.f874a);
            }
            if (a.b(th, a.h)) {
                Log.e("CustomActivityOnCrash", "Your application class or your error activity have crashed, the custom activity will not be launched!");
                if (this.f882a != null) {
                    this.f882a.uncaughtException(thread, th);
                    return;
                }
            } else if (a.d || !a.c) {
                Intent intent = new Intent(a.f874a, (Class<?>) a.h);
                StringWriter stringWriter = new StringWriter();
                th.printStackTrace(new PrintWriter(stringWriter));
                String string = stringWriter.toString();
                if (string.length() > 131071) {
                    string = string.substring(0, 131071 - " [stack trace too large]".length()) + " [stack trace too large]";
                }
                if (a.f && a.i == null) {
                    Class unused2 = a.i = a.f(a.f874a);
                } else if (!a.f) {
                    Class unused3 = a.i = null;
                }
                intent.putExtra("cat.ereza.customactivityoncrash.EXTRA_STACK_TRACE", string);
                intent.putExtra("cat.ereza.customactivityoncrash.EXTRA_RESTART_ACTIVITY_CLASS", a.i);
                intent.putExtra("cat.ereza.customactivityoncrash.EXTRA_SHOW_ERROR_DETAILS", a.e);
                intent.putExtra("cat.ereza.customactivityoncrash.EXTRA_EVENT_LISTENER", a.j);
                intent.putExtra("cat.ereza.customactivityoncrash.EXTRA_IMAGE_DRAWABLE_ID", a.g);
                intent.setFlags(268468224);
                if (a.j != null) {
                    a.j.a();
                }
                a.f874a.startActivity(intent);
            }
        }
        Activity activity = (Activity) a.f875b.get();
        if (activity != null) {
            activity.finish();
            a.f875b.clear();
        }
        a.m();
    }
}
