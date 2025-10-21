package com.example.TrassTarea.actividades;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import com.example.TrassTarea.entidades.TareaEntity;
import com.example.TrassTarea.fragmentos.FragmentoDos;
import com.example.TrassTarea.fragmentos.FragmentoUno;
import com.example.TrassTarea.R;
import com.example.TrassTarea.modelo.TareaViewModel;

import java.time.format.DateTimeFormatter;

public class EditarTareaActivity extends AppCompatActivity implements FragmentoDos.OnTareaGuardarListener {
    TareaEntity tarea;
    FragmentoUno fragmentoUno;
    FragmentoDos fragmentoDos;
    TareaViewModel tareaViewModel;

    @SuppressLint("ResourceType")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_tarea);
        // recibimos el objeto
        tarea = getIntent().getParcelableExtra("TareaSeleccionada");
        // cargamos el ViewModel para introducir los datos antes de cargar los fragments
        tareaViewModel = crearTareaViewModel(tarea);
        // cargamos los fragmentos
        if(savedInstanceState == null) {
            fragmentoUno = new FragmentoUno();
            // cargamos nuestro fragmentoUno
            getSupportFragmentManager().beginTransaction().replace(R.id.loEditFragmento, fragmentoUno).addToBackStack(null).commit();
        }
    }

    // cierra esta actividad y envía la tarea de vuelta a ListadoTareasActivity
    @Override
    public void onTareaGuardada(TareaEntity tarea) {
        Intent intent = new Intent();
        intent.putExtra("TareaEditada", tarea);
        setResult(RESULT_OK, intent);
        finish();
    }

    // creamos un método que se vincula con nuestra ViewModel e introduce los datos de la tarea
    private TareaViewModel crearTareaViewModel(TareaEntity tarea){
        TareaViewModel tareaViewModel = new ViewModelProvider(this).get(TareaViewModel.class);
        tareaViewModel.setTitulo(tarea.getTitulo());
        tareaViewModel.setFechaCreacion(tarea.getfCreacion().format(DateTimeFormatter.ofPattern("dd / MM / yyyy")));
        tareaViewModel.setFechaObjetivo(tarea.getfObjetivo().format(DateTimeFormatter.ofPattern("dd / MM / yyyy")));
        tareaViewModel.setPrioritaria(tarea.isPrioritaria());
        tareaViewModel.setProgreso(Math.round(tarea.getProgreso()/25));
        tareaViewModel.setDescripcion(tarea.getDescripcion());
        tareaViewModel.setId((int) tarea.getId());
        tareaViewModel.setHashArchivos(tarea.getMapaArchivos());
        tareaViewModel.setUriDoc(tarea.getUriDoc());
        tareaViewModel.setUriImg(tarea.getUriImg());
        tareaViewModel.setUriAud(tarea.getUriAud());
        tareaViewModel.setUriVid(tarea.getUriVid());

        return tareaViewModel;
    }

    /*
    private void cargarFragmentos(){
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        FragmentoUno fragmentoUno = new FragmentoUno();
        FragmentoDos fragmentoDos = new FragmentoDos();
        // agregamos los fragmentos a nuestros contenedores
        ft.add(R.id.fcvFragmentoUno, fragmentoUno);
        ft.add(R.id.fcvFragmentoDos, fragmentoDos);
        ft.commit();
*/
        ///////////////////////////// CÓDIGO NO NECESARIO ///////////////////////////////////////
        /*
        // realizamos la ejecución inmediata de la transacción
        getSupportFragmentManager().executePendingTransactions();
        getSupportFragmentManager().addOnBackStackChangedListener(new FragmentManager.OnBackStackChangedListener() {
            // utilizamos el método onBackStackChanged para esperar un cambio en la pila de fragmentos
            @Override
            public void onBackStackChanged() {
                // ocultamos el botón del FragmentoUno después de que la vista se haya cargado completamente
                View view = fragmentoUno.getView();
                if (view != null) {
                    Button btnMiBoton = view.findViewById(R.id.btSiguiente);
                    if (btnMiBoton != null) {
                        btnMiBoton.setVisibility(View.GONE);
                        // eliminamos el listener una vez terminada la modificación
                        getSupportFragmentManager().removeOnBackStackChangedListener(this);
                    }
                }
            }
        });
        */
   // }
}