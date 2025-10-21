package com.example.TrassTarea.actividades;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.TrassTarea.R;
import vistas.Lienzo;
import com.example.TrassTarea.utilidades.Utilidades;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private Button btEmpezar;
    private ImageView logo;
    private TextView eslogan;
    private ScheduledExecutorService executor;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // iniciamos el executor
        executor = Executors.newScheduledThreadPool(2);

        // binding con la interfaz
        btEmpezar = findViewById(R.id.btEmpezar);
        logo = findViewById(R.id.logo);
        eslogan = findViewById(R.id.txTareas);
        //logo.setOnClickListener(this::animador);

        // asignamos la acción al botón llamando al método empezar
        btEmpezar.setOnClickListener(this::empezar);
        // método para aplicar las preferencias
        Utilidades.aplicarPreferencias(this);

        // método de las sesiones online para cargar el lienzo
        Handler handler = new Handler(Looper.getMainLooper());
        // creación de la vista personalizada
        handler.post(()->{
            addContentView(new Lienzo(MainActivity.this),
                    new ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT));
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        animador(logo);
        animador(eslogan);
    }

    // método para iniciar la actividad ListadoTareasActivity
    public void empezar(View view){
        Animation anim = AnimationUtils.loadAnimation(this, R.anim.boton);
        executor.execute(() -> view.startAnimation(anim));
        Intent intentListado = new Intent(this, ListadoTareasActivity.class);
        startActivity(intentListado);
    }

    public void animador(View view){
        int id = view.getId();
        Animation anim;
        View vista;
        if(id == R.id.logo){
            anim = AnimationUtils.loadAnimation(this, R.anim.logotipo);
            vista = logo;
        }else if(id == R.id.txTareas){
            anim = AnimationUtils.loadAnimation(this, R.anim.eslogan);
            vista = eslogan;
        }else{
            anim = null;
            vista = null;
        }
        if(vista != null)
            executor.schedule(new Runnable(){
                @Override
                public void run(){
                    executor.execute(() -> vista.startAnimation(anim));
                }
            }, 1, TimeUnit.SECONDS);
    }

}