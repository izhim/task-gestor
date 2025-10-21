package com.example.TrassTarea.actividades;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;

import com.example.TrassTarea.entidades.TareaEntity;
import com.example.TrassTarea.fragmentos.FragmentoDos;
import com.example.TrassTarea.fragmentos.FragmentoUno;
import com.example.TrassTarea.R;

public class CrearTareaActivity extends AppCompatActivity implements FragmentoDos.OnTareaGuardarListener {

    FragmentoUno fragmentoUno;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_tarea);

        /*  comprobamos si hay algún fragmento cargado, si no lo hacemos cuando se cambie de
            orientación de pantalla en el fragmento 2 se nos carga el fragmento 1
         */
        if(savedInstanceState == null) {
            fragmentoUno = new FragmentoUno();
            // cargamos nuestro fragmentoUno
            getSupportFragmentManager().beginTransaction().replace(R.id.loFragmento, fragmentoUno).addToBackStack(null).commit();
        }
    }

    // cierra esta actividad y envía la tarea de vuelta a ListadoTareasActivity
    @Override
    public void onTareaGuardada(TareaEntity tarea) {
        Intent intent = new Intent();
        intent.putExtra("NuevaTarea", tarea);
        setResult(RESULT_OK, intent);
        finish();
    }
}