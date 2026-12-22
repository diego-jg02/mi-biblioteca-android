package com.example.bibliotecproyecto;

import android.app.Activity;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Evita que el contenido interactivo quede debajo de la barra de estado o de
 * navegación. Los espacios se calculan con los valores reales de cada equipo.
 */
public final class SystemBarsHelper {
    private SystemBarsHelper() { }

    public static void aplicar(Activity activity, View root) {
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);

        int izquierdaInicial = root.getPaddingLeft();
        int arribaInicial = root.getPaddingTop();
        int derechaInicial = root.getPaddingRight();
        int abajoInicial = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (vista, windowInsets) -> {
            Insets barras = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            vista.setPadding(
                    izquierdaInicial + barras.left,
                    arribaInicial + barras.top,
                    derechaInicial + barras.right,
                    abajoInicial + barras.bottom
            );
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
