package com.example.TrassTarea.fragmentos;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.TrassTarea.R;
import com.example.TrassTarea.modelo.TareaViewModel;
import com.example.TrassTarea.actividades.EditarTareaActivity;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FragmentoUno extends Fragment {

    // definición de elementos
    private EditText etTitulo;
    private EditText etFechaCreacion, etFechaObjetivo;
    private Spinner spProgreso;
    private CheckBox chkPrioritaria;
    private Button btSiguiente, btCancelar;
    private TextView tvTitulo;
    private TareaViewModel tareaViewModel;
    ArrayAdapter<CharSequence> adapter;

    public FragmentoUno() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // obtenemos la instancia TareaViewModel para poder trabajar con los datos guardados
        tareaViewModel = new ViewModelProvider(requireActivity()).get(TareaViewModel.class);
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
             Bundle savedInstanceState) {

        // inflamos la vista
        View fragmento1 = inflater.inflate(R.layout.fragmento_uno, container, false);

        // Asociamos los elementos de nuestra vista con los objetos
        etTitulo = fragmento1.findViewById(R.id.etTitulo);
        etFechaCreacion = fragmento1.findViewById(R.id.etFechaCreacion);
        etFechaObjetivo = fragmento1.findViewById(R.id.etFechaObjetivo);
        spProgreso = fragmento1.findViewById(R.id.spProgreso);
        chkPrioritaria = fragmento1.findViewById(R.id.chkPrioritaria);
        btSiguiente = fragmento1.findViewById(R.id.btSiguiente);
        btCancelar = fragmento1.findViewById(R.id.btCancelar);

        // Definimos el Spinner utilizando un ArrayAdapter
        adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.progresoArray,
                android.R.layout.simple_spinner_item);
        // establecemos la vista que vamos a utilizar para el adapter
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // asignamos el adapter a nuestro spinner
        spProgreso.setAdapter(adapter);

        // Cargamos los datos que pudieran estar guardados en nuestro ViewModel
        etTitulo.setText(tareaViewModel.getTitulo().getValue());

        // establecemos por defecto la fecha actual
        if(tareaViewModel.getFechaCreacion().getValue() == null) {
            etFechaCreacion.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd / MM / yyyy")));
            tareaViewModel.setFechaCreacion(etFechaCreacion.getText().toString());
        }else
            etFechaCreacion.setText(tareaViewModel.getFechaCreacion().getValue());
        etFechaObjetivo.setText(tareaViewModel.getFechaObjetivo().getValue());
        spProgreso.setSelection(tareaViewModel.getProgreso());
        chkPrioritaria.setChecked(tareaViewModel.getPrioritaria());



        // Al pulsar el botón llamamos al método onClickSiguiente
        btSiguiente.setOnClickListener(this::onClickSiguiente);
        btCancelar.setOnClickListener(v -> {
            getActivity().finish();
        });

        // Asociamos el método onClickFecha al evento de click de nuestros EditText
        etFechaCreacion.setOnClickListener(this::onClickFecha);
        etFechaObjetivo.setOnClickListener(this::onClickFecha);

        /*
            añadimos listeners a los cambios de valores de los campos de manera que cuando hay que
            guardar al modificar la tarea desde el fragmento 2 solo tenemos que capturar los datos
            del viewModel que ya están actualizados, de otra manera cogería los datos iniciales
         */
        etTitulo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tareaViewModel.setTitulo(etTitulo.getText().toString());
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        // en los casos de fecha al utilizar un DatePicker el evento lo ponemos tras ser cambiado
        // el texto.
        etFechaCreacion.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            @Override
            public void afterTextChanged(Editable s) {
                tareaViewModel.setFechaCreacion(etFechaCreacion.getText().toString());
            }
        });
        etFechaObjetivo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            @Override
            public void afterTextChanged(Editable s) {
                tareaViewModel.setFechaObjetivo(etFechaObjetivo.getText().toString());
            }
        });
        spProgreso.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tareaViewModel.setProgreso(spProgreso.getSelectedItemPosition());
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        chkPrioritaria.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                tareaViewModel.setPrioritaria(chkPrioritaria.isChecked());
            }
        });
        // comprobamos si la activity es EditarTareaActivity para ocultar el botón Siguiente

            // TODO CAMBIAR TITULO, USAR MISMA VISTA btSiguiente.setVisibility(View.GONE);
        return fragmento1;
    }

    // método que guarda los datos en nuestro ViewModel y carga el segundo fragmento
    public void onClickSiguiente(View view){

        // ESTE CÓDIGO YA NO ES NECESARIO PORQUE SE HAN AÑADIDO EVENTOS A LA MODIFICACIÓN
        // PARA GUARDAR LOS DATOS EN EL VIEWMODEL
        /*
        // guardamos los campos en nuestro ViewModel
        tareaViewModel.setTitulo(etTitulo.getText().toString());
        tareaViewModel.setFechaCreacion(etFechaCreacion.getText().toString());
        tareaViewModel.setFechaObjetivo(etFechaObjetivo.getText().toString());
        tareaViewModel.setProgreso(spProgreso.getSelectedItemPosition());
        tareaViewModel.setPrioritaria(chkPrioritaria.isChecked());
        */

        // cargamos el fragmento 2 en el mismo contenedor
        FragmentoDos fragmentoDos = new FragmentoDos();
        FragmentTransaction ft = getParentFragmentManager().beginTransaction();
        if (getActivity() instanceof EditarTareaActivity)
            ft.replace(R.id.loEditFragmento, fragmentoDos);
        else
            ft.replace(R.id.loFragmento, fragmentoDos);
        ft.commit();
    }

    // método que define la acción de hacer click sobre el EditText de fecha
    public void onClickFecha(View view){
        // creamos un nuevo objeto DatePickerFragment para mostrar en un Dialog
        DatePickerFragment newFragment = DatePickerFragment.newInstance(new DatePickerDialog.OnDateSetListener() {

            // capturamos los datos y los almacenamos como text en nuestro EditText
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int day) {
                // +1 ya que el valor de enero es 0
                final String selectedDate = String.format("%02d",day) + " / " + String.format("%02d", (month + 1)) + " / " + year;
                // almacenamos en el EditText desde el que se ha disparado el evento
                if(etFechaCreacion != null && view.getId() == etFechaCreacion.getId()) {
                    etFechaCreacion.setText(selectedDate);
                } else if(etFechaObjetivo != null && view.getId() == etFechaObjetivo.getId()) {
                    etFechaObjetivo.setText(selectedDate);
                }
            }
        });
        // mostramos el Dialog con el DatePicker
        newFragment.show(getActivity().getSupportFragmentManager(), "datePicker");
    }

    // guardamos los datos en el ViewModel al girar el dispositivo
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if(etTitulo != null)
            tareaViewModel.setTitulo(etTitulo.getText().toString());
        if(etFechaCreacion != null)
            tareaViewModel.setFechaCreacion(etFechaCreacion.getText().toString());
        if(etFechaObjetivo != null)
            tareaViewModel.setFechaObjetivo(etFechaObjetivo.getText().toString());
        if(spProgreso != null)
            tareaViewModel.setProgreso(spProgreso.getSelectedItemPosition());
        if(chkPrioritaria != null)
            tareaViewModel.setPrioritaria(chkPrioritaria.isChecked());
    }



}
