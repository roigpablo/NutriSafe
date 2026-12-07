package com.nutrisafe.ui;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class AjusteBarrasSistema implements Application.ActivityLifecycleCallbacks {

    private static final int TIPOS_RESERVADOS = WindowInsetsCompat.Type.systemBars()
            | WindowInsetsCompat.Type.displayCutout()
            | WindowInsetsCompat.Type.ime();

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        // En este punto la actividad ya ha llamado a setContentView.
        iconosDeBarras(activity);
        margenesDeBarras(activity);
    }

    private void iconosDeBarras(Activity activity) {
        int modo = activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        boolean claro = modo != Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat control = WindowCompat.getInsetsController(
                activity.getWindow(), activity.getWindow().getDecorView());
        control.setAppearanceLightStatusBars(claro);
        control.setAppearanceLightNavigationBars(claro);
    }

    private void margenesDeBarras(Activity activity) {
        View contenido = activity.findViewById(android.R.id.content);
        if (contenido == null) {
            return;
        }
        ViewCompat.setOnApplyWindowInsetsListener(contenido, (vista, insets) -> {
            Insets reservado = insets.getInsets(TIPOS_RESERVADOS);
            vista.setPadding(reservado.left, reservado.top, reservado.right, reservado.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(contenido);
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
    }
}