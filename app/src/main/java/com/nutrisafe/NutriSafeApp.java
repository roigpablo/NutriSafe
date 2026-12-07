package com.nutrisafe;

import android.app.Application;

import com.nutrisafe.ui.AjusteBarrasSistema;

public class NutriSafeApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(new AjusteBarrasSistema());
    }
}