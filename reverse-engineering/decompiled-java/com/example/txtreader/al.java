package com.example.txtreader;

import android.speech.tts.TextToSpeech;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
class al implements TextToSpeech.OnInitListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ ReadActivity f928a;

    al(ReadActivity readActivity) {
        this.f928a = readActivity;
    }

    @Override // android.speech.tts.TextToSpeech.OnInitListener
    public void onInit(int i) {
        if (i == 0) {
            int language = this.f928a.W.setLanguage(Locale.CHINA);
            if (language == -1 || language == -2) {
                com.example.txtreader.a.f.c("lanageTag", "not use");
                this.f928a.X = false;
                this.f928a.W.setLanguage(Locale.ENGLISH);
            }
        }
    }
}
