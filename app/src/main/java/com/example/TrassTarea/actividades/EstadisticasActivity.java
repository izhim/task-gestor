package com.example.TrassTarea.actividades;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.example.TrassTarea.R;
import com.example.TrassTarea.repositorios.RepositorioSQLite;

public class EstadisticasActivity extends AppCompatActivity {

    private EditText etCantTareas, etPromedio, etCantFinalizadas, etVencidas;
    private Button btnAceptar;
    private RepositorioSQLite repositorio;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estadisticas);

        repositorio = RepositorioSQLite.getInstance(this);
        etCantTareas = findViewById(R.id.etCantTareas);
        etPromedio = findViewById(R.id.etPromedio);
        etCantFinalizadas = findViewById(R.id.etCantFinalizadas);
        etVencidas = findViewById(R.id.etVencidas);
        btnAceptar = findViewById(R.id.btAceptar);

        etCantTareas.setText(String.valueOf(repositorio.estadisticas(1)));
        etCantFinalizadas.setText(String.valueOf(repositorio.estadisticas(2)));
        etVencidas.setText(String.valueOf(repositorio.estadisticas(3)));
        etPromedio.setText(String.valueOf(repositorio.estadisticas(4)));



        btnAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}