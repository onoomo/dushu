package com.example.txtreader;

import android.speech.tts.TextToSpeech;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
class ap implements TextToSpeech.OnInitListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ String f932a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ ReadActivity f933b;

    ap(ReadActivity readActivity, String str) {
        this.f933b = readActivity;
        this.f932a = str;
    }

    @Override // android.speech.tts.TextToSpeech.OnInitListener
    public void onInit(int i) {
        if (i == 0) {
            this.f933b.W.setLanguage(Locale.CHINA);
            this.f933b.W.speak(this.f932a, 0, null);
        }
    }
}
