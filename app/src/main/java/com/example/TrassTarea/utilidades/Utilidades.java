package com.example.TrassTarea.utilidades;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

import com.example.TrassTarea.modelo.Tarea;

import java.util.ArrayList;

// clase auxiliar para aplicar las preferencias de ordenación y visualización
public class Utilidades {
    public static void aplicarPreferencias(Context contexto){
        // objeto SharedPreferences para interactuar con el archivo de preferencias
        SharedPreferences sharedPreferences;
        // instanciamos un objeto de tipo SharedPreferences con el archivo de preferencias por defecto
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(contexto);

        // TEMAS
        if (sharedPreferences.getBoolean("contraste", false)) {
            // TODO FALTA POR IMPLEMENTAR ESTA PARTE (ESTILOS DE ALTO CONTRASTE)
        }else if(sharedPreferences.getBoolean("tema", true))
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        else
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);

        // TAMAÑO DE LA FUENTE
        Configuration configuracion = contexto.getResources().getConfiguration();
        int valor = Integer.parseInt(sharedPreferences.getString("fuente","2")) - 2;
        float escala = valor > 0 ? 1.1f : (valor == 0 ? 0.0f : 0.9f);
        configuracion.fontScale = escala;
        Context updatedContext = ((Activity)contexto).createConfigurationContext(configuracion);
        Resources updatedResources = updatedContext.getResources();
    }

    // criterio de ordenacion
    public static void aplicarOrdenacion (Context contexto, ArrayList<Tarea> listaTareas){
        // objeto SharedPreferences para interactuar con el archivo de preferencias
        SharedPreferences sharedPreferences;
        // instanciamos un objeto de tipo SharedPreferences con el archivo de preferencias por defecto
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(contexto);
    }

}
