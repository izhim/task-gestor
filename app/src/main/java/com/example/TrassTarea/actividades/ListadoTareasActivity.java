package com.example.TrassTarea.actividades;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.TrassTarea.R;
import com.example.TrassTarea.entidades.TareaEntity;
import com.example.TrassTarea.adaptadores.TareaAdapter;

import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ListadoTareasActivity extends AppCompatActivity{
    // declaramos los objetos para tomar el control de los elementos
    private RecyclerView rvTareas;
    TareaAdapter adaptador;
    // objeto de tipo Toolbar
    private Toolbar toolbar;
    private MenuItem miPrioritario, miAdd;
    private ActivityResultLauncher<Intent> lanzadorCrearTarea;
    private boolean chkPrioritarias;
    // código de respuesta de la activity EditarTareaActivity
    private static final int EDITAR_TAREA_REQUEST_CODE = 1001;

    @SuppressLint("SuspiciousIndentation")
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado_tareas);
        adaptador = new TareaAdapter(this,this);
        ordenarTareas();
        Observer<List<TareaEntity>> tareasObserver = new Observer<List<TareaEntity>>() {
            @Override
            public void onChanged(List<TareaEntity> tareas) {
                ordenarTareas();
                // Aquí se ejecutará cuando la lista de tareas haya cambiado
                // Puedes realizar las operaciones que deseas después de cargar los datos
                // Por ejemplo, configurar la RecyclerView o cualquier otra lógica necesaria.
                adaptador.setListaTareas(tareas);
                if (adaptador.getItemCount() == 0)
                    Toast.makeText(getApplicationContext(), getResources().getText(R.string.msgSinTareasDisponibles), Toast.LENGTH_SHORT).show();
                else {
                    // vinculamos nuestra variable rvTareas con la vista
                    rvTareas = findViewById(R.id.rvTareas);
                    LinearLayoutManager layoutManager = new LinearLayoutManager(getApplicationContext());
                    rvTareas.setLayoutManager(layoutManager);
                    rvTareas.setAdapter(adaptador);

                    // Animación de los elementos del RecyclerView
                    rvTareas.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override
                        public void onGlobalLayout() {
                            rvTareas.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                            System.out.println(rvTareas.getChildCount());
                            for (int i = 0; i < rvTareas.getChildCount(); i++) {
                                View itemView = rvTareas.getChildAt(i);
                                long retraso = (i+1) * 200;
                                Animation animation = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.desp_lateral);
                                animation.setStartOffset(retraso);
                                itemView.startAnimation(animation);
                            }
                        }
                    });
                }
            }
        };

        adaptador.getTareasLiveData().observe(this, tareasObserver);

        // lanzador que inicia la Activity y gestiona el Intent de retorno
        lanzadorCrearTarea = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.hasExtra("NuevaTarea")) {
                            TareaEntity tarea = data.getParcelableExtra("NuevaTarea");
                            // añadimos el objeto a la lista
                            adaptador.agregarTarea(tarea);
                        }
                    }
                });

        // si hay un estado de la instancia guardado se lo asignamos
        if (savedInstanceState != null) 
            chkPrioritarias = savedInstanceState.getBoolean("prioritarias");
        else
            chkPrioritarias = false;

        // asignamos a nuestro objeto Toolbar el Toolbar
        toolbar = findViewById(R.id.toolbar);

        // establecemos nuestro Toolbar como la barra de acción
        setSupportActionBar(toolbar);



    }

    // inflamos el menú
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        miPrioritario = menu.findItem(R.id.itPrioritario);
        miAdd = menu.findItem(R.id.itTarea);
        miPrioritario.setChecked(chkPrioritarias);
        if(miPrioritario.isChecked()){
            miPrioritario.setIcon(android.R.drawable.star_big_on);
        }else {
            miPrioritario.setIcon(android.R.drawable.star_big_off);
        }

        /*
            código para modificar el aspecto del icono mostrado en el menú para añadir una tarea
            en función de la configuración del tema
         */
        // guardamos una referencia al icono
       // contexto = getApplicationContext();
        Drawable icono = ContextCompat.getDrawable(this, R.drawable.icon_add);
        // comprobamos si el tema actual es el oscuro
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        //en función del modo le asignamos un color u otro
        if (currentNightMode == Configuration.UI_MODE_NIGHT_YES)
            icono.setColorFilter(
                    ContextCompat.getColor(this, R.color.icono_oscuro),
                    PorterDuff.Mode.SRC_IN);
        else
            icono.setColorFilter(
                    ContextCompat.getColor(this, R.color.icono_claro),
                    PorterDuff.Mode.SRC_IN);
        // asignamos al item el icono modificado
        miAdd.setIcon(icono);

        return true;
    }

    // funcionalidad de cada opción del menú
    @Override
    public boolean onOptionsItemSelected(MenuItem item){
        int id = item.getItemId();

        // item Tarea
        if(id == R.id.itTarea){
            // creamos el intent para lanzar CrearTareaActivity
            Intent intentCrear = new Intent(this, CrearTareaActivity.class);
            lanzadorCrearTarea.launch(intentCrear);// lanzamos la actividad
            return true;

        // item Prioritario
        } else if (id == R.id.itPrioritario) {
            // si está seleccionado el icono en off pasamos al estado on, mostrando los favoritos
            miPrioritario.setChecked(!miPrioritario.isChecked());// cambiamos el estado del check
            miPrioritario.setIcon(miPrioritario.isChecked() ?
                    android.R.drawable.star_big_on :
                    android.R.drawable.star_big_off);

            adaptador.setPrioritarias(miPrioritario.isChecked());
            //adaptador.filtrarTareas(miPrioritario.isChecked());
            return true;

        // item Preferencias
        }else if(id == R.id.itPreferencias){
            // lanzamos la actividad esperando un resultado para poder refrescar
            actividadLauncher.launch(new Intent(this, Preferencias.class));

        // item Acerca De
        }else if(id == R.id.itAcercaDe) {
            ventanaInformacion();
            return true;

        // item de estadísticas
        }else if(id == R.id.itEstadisticas){
            startActivity(new Intent(this, EstadisticasActivity.class));

        // item Salir
        }else if(id == R.id.itSalir){
            Toast.makeText(this, getResources().getText(R.string.msgDespedida), Toast.LENGTH_SHORT).show();
            finishAffinity();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // método que muestra la ventana de información
    public void ventanaInformacion(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("TrassTarea");
        builder.setView(R.layout.informacion);
        builder.setPositiveButton(getResources().getText(R.string.stAceptar), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogo, int which) {
                dialogo.dismiss();
            }
        });
        AlertDialog dialogo = builder.create();
        dialogo.show();
    }



    // método para inflar nuestro menú contextual al ser creado
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        // inflamos nuestro menú contextual
        if (v.getId() == R.id.rvTareas) {
            getMenuInflater().inflate(R.menu.menu_contextual, menu);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // si miPrioritario no ha sido creado asignamos false al valor guardado
        outState.putBoolean("prioritarias",miPrioritario != null ? miPrioritario.isChecked() : false);
    }


    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {

        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            // guardamos en la variable el valor de prioritarias
            boolean prioritario = savedInstanceState.getBoolean("prioritarias");
            if (miPrioritario != null && adaptador != null)
                miPrioritario.setChecked(prioritario);
            // notificamos los cambios al adaptador llamando al método de filtrar
            adaptador.filtrarTareas(prioritario);
        }
    }




    // método para manejar la respuesta de EditarTarea
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDITAR_TAREA_REQUEST_CODE && resultCode == RESULT_OK) {
            if (data != null && data.hasExtra("TareaEditada")) {
                TareaEntity tareaEditada = data.getParcelableExtra("TareaEditada");
                // Encuentra la tarea en la lista original y actualiza sus datos
                adaptador.editarTarea(tareaEditada);
                adaptador.setPrioritarias(miPrioritario.isChecked());

            }
        }
    }

    // código para poder lanzar un ActivityForResult para las preferencias
    private ActivityResultLauncher<Intent> actividadLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Preferencias.RESULT_OK) {

                    recreate();

                } else {
                }
            }
    );

    // método para capturar las preferencias y comprobar los criterios de ordenación
    public void ordenarTareas(){
        // objeto SharedPreferences para interactuar con el archivo de preferencias
        SharedPreferences sharedPreferences;
        // instanciamos un objeto de tipo SharedPreferences con el archivo de preferencias por defecto
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        // capturamos el criterio
        int criterio = Integer.parseInt(sharedPreferences.getString("criterio", "2"));
        // capturamos el orden
        boolean orden = sharedPreferences.getBoolean("orden", true);
        // ordenamos las tareas
        adaptador.setParamOrden(criterio, orden);
        //adaptador.ordenarTareas(criterio, orden);
    }

    @Override
    protected void onResume() {
        // aplicamos los criterios de ordenación
        ordenarTareas();
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        SharedPreferences sharedPreferences;
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        adaptador.eliminarAntiguas(Integer.parseInt(
                sharedPreferences.getString("limpieza", "0")));

        // Detener o cerrar los hilos en el repositorio
        adaptador.detenerHilos();
        super.onDestroy();
    }



}
