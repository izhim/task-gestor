package com.example.TrassTarea.actividades;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.CheckBoxPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.preference.SwitchPreference;

import com.example.TrassTarea.R;


public class Preferencias extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings_activity);
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.settings, new SettingsFragment())
                    .commit();
        }
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle(R.string.menu_preferencias_titulo);
        }
    }

    // se añade funcionalidad al botón HOME
    @SuppressLint("SuspiciousIndentation")
    @Override public boolean onOptionsItemSelected(@NonNull MenuItem item){
        if(item.getItemId() == android.R.id.home) {
            // devolvemos un resultado OK a la actividad anterior para notificar que ha terminado
            Intent intent = new Intent();
            setResult(Preferencias.RESULT_OK, intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // damos funcionalidad al botón "Volver" para devolver una confirmación a la activity
    @Override
    public void onBackPressed() {
        Intent intent = new Intent();
        setResult(Preferencias.RESULT_OK, intent);
        super.onBackPressed();
    }

    public static class SettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.preferencias, rootKey);

            // capturamos los elementos de nuestras preferencias para trabajar con ellos
            SwitchPreference tema = findPreference("tema");
            CheckBoxPreference contraste = findPreference("contraste");
            ListPreference fuente = findPreference("fuente");

            // se incluye para que al cambiar de vista coja los cambios de fuente
            cambiarEscala(getContext(),fuente.getValue());

            // establecemos un listener al cambio de valor del contraste
            contraste.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
                    tema.setEnabled(!(boolean) newValue);
                    return true;
                }
            });
            // estado inicial
            tema.setEnabled(!contraste.isChecked());


            // si el tema está activado se le asigna un listener
            if(tema.isEnabled()){
                tema.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                    @Override
                    public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
                        if (!tema.isChecked())
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                        else
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);

                        return true;
                    }
                });
            }

            // listener para el tamaño de la fuente
            fuente.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
                    cambiarEscala(getContext(),newValue.toString());
                    getActivity().recreate();
                    return true;
                }
            });
        }
    }
    // método para cambiar la escala de la fuente
    private static void cambiarEscala(Context contexto, String valorEscala) {
        Configuration configuracion = contexto.getResources().getConfiguration();
        int valor = Integer.parseInt(valorEscala) - 2;
        float escala = valor > 0 ? 1.1f : (valor == 0 ? 0.0f : 0.9f);
        configuracion.fontScale = escala;
        // updateConfiguration está obsoleto, pero es el método que mejor me funciona
        contexto.getResources().updateConfiguration(
                configuracion,
                contexto.getResources().getDisplayMetrics());
    }

    // método que es llamado al pulsar sobre el botón Restablecer
    public void btnRestablecer(View view){
        SharedPreferences sharedPreferences;
        // instanciamos un objeto con el archivo de preferencias por defecto
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        // creamos un editor para poder eliminar y aplicar los cambios
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // comprobamos si se ha eliminado el archivo de preferencias
        if (deleteSharedPreferences("preferencias")) {
            Toast.makeText(
                    this,
                    "Las preferencias han sido restablecidas",
                    Toast.LENGTH_SHORT).show();
            // hay que hacerlo manualmente por la manera de implementarlo
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            // recargamos la vista para que se visualicen todos los cambios
            recreate();
        } else {
            Toast.makeText(
                    this,
                    "Ocurrió un error",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
