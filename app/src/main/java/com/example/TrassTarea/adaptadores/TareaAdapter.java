package com.example.TrassTarea.adaptadores;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.RecyclerView;

import com.example.TrassTarea.R;
import com.example.TrassTarea.actividades.DetalleActivity;
import com.example.TrassTarea.entidades.TareaEntity;
import com.example.TrassTarea.repositorios.RepositorioSQLite;
import com.example.TrassTarea.actividades.EditarTareaActivity;

import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;


public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    // Atributos
    private Context contexto; // lo utilizamos para poder acceder a los recursos del proyecto
    private List<TareaEntity> tareas;
    private LiveData<List<TareaEntity>> tareasLive;

    // código de respuesta de la activity EditarTareaActivity
    private RepositorioSQLite repositorio;
    private static final int EDITAR_TAREA_REQUEST_CODE = 1001;

    // Constructor
    public TareaAdapter(LifecycleOwner lifecycleOwner,Context contexto) {
        this.contexto = contexto;
        this.repositorio = RepositorioSQLite.getInstance(contexto);
        this.tareas = tareas != null ? tareas : new ArrayList<TareaEntity>();
        this.tareasLive = repositorio.getListaTareasLiveData();
        this.tareasLive.observe(lifecycleOwner, new Observer<List<TareaEntity>>() {
            @Override
            public void onChanged(List<TareaEntity> tareas) {
                TareaAdapter.this.tareas = tareas != null ? tareas : new ArrayList<>();
                notifyDataSetChanged();
            }
        });
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // inflamos tantas vistas como quepan en nuestra pantalla
        View item = LayoutInflater.from(contexto).inflate(
                R.layout.vista_elemento,
                parent,
                false);
        // devolvemos el ViewHolder de la vista inflada
        return new TareaViewHolder(item);
    }

    @SuppressLint("RecyclerView")
    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        TareaEntity tarea = tareas.get(position);
        // por cada ViewHolder escribimos los datos del objeto correspondiente
        holder.bindTarea(tarea);

        // establecemos un listener para manejar las opciones del menú
        holder.itemView.setOnCreateContextMenuListener((menu, v, menuInfo) -> {
            //  OPCIÓN MOSTRAR DESCRIPCIÓN

            menu.add(Menu.NONE, R.id.descripcionTarea, Menu.NONE, contexto.getResources().getString(R.string.menuDescripcion)).setOnMenuItemClickListener(item -> {
                //mostrarDialog(tarea.getDescripcion());
                Intent intent = new Intent(contexto, DetalleActivity.class);
                intent.putExtra("detalle", tarea);
                ((Activity) contexto).startActivity(intent);
                return true;

            });

            // OPCIÓN EDITAR
            menu.add(Menu.NONE, R.id.editarTarea, Menu.NONE, contexto.getResources().getString(R.string.menuEditar)).setOnMenuItemClickListener(item -> {
                // abre una nueva Activity para mostrar el contenido completo de la tarea
                Intent intent = new Intent(contexto, EditarTareaActivity.class);
                // pasa la tarea seleccionada a la nueva Activity
                intent.putExtra("TareaSeleccionada", tarea);
                // inicia la activity EditarTareaActivity esperando el resultado (la tarea modificada)
                ((Activity) contexto).startActivityForResult(intent, EDITAR_TAREA_REQUEST_CODE);
                return true;
            });

            // OPCIÓN ELIMINAR
            menu.add(Menu.NONE, R.id.borrarTarea, Menu.NONE, contexto.getResources().getString(R.string.menuBorrar)).setOnMenuItemClickListener(item -> {
                // creamos un AlertDialog
                AlertDialog.Builder builder = new AlertDialog.Builder(contexto);
                builder.setTitle(R.string.stTituloBorrado); // título del diálogo
                builder.setMessage(R.string.msgConfirmar); // mensaje del diálogo
                // agregamos el botón de confirmación
                builder.setPositiveButton(R.string.stConfirmar, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String tituloEliminada = tarea.getTitulo();//tareasFiltradas.get(posicion).getTitulo();
                        // eliminamos los archivos asociados
                        File archivo;
                        if(tarea.getUriDoc()!= null) {
                            archivo = new File(URI.create(tarea.getUriDoc()));
                            if(archivo.exists())
                                archivo.delete();
                        }
                        if(tarea.getUriImg()!= null) {
                            archivo = new File(URI.create(tarea.getUriImg()));
                            if(archivo.exists())
                                archivo.delete();
                        }
                        if(tarea.getUriAud()!= null) {
                            archivo = new File(URI.create(tarea.getUriAud()));
                            if(archivo.exists())
                                archivo.delete();
                        }
                        if(tarea.getUriVid()!= null) {
                            archivo = new File(URI.create(tarea.getUriVid()));
                            if(archivo.exists())
                                archivo.delete();
                        }
                        // eliminamos la tarea de las dos listas de tareas
                        repositorio.eliminarTarea(tarea);
                        // notificamos la eliminación al adaptador
                        notifyItemRemoved(position);
                        Toast.makeText(contexto, R.string.stEliminada + tituloEliminada, Toast.LENGTH_SHORT).show();
                        // cerramos el diálogo
                        dialog.dismiss();
                    }
                });
                // agregamos el botón de cancelación
                builder.setNegativeButton(R.string.stCancelar, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                // mostramos el AlertDialog
                AlertDialog dialog = builder.create();
                dialog.show();
                return true;
            });
        });
    }


    @Override
    public int getItemCount() {
        // devolvemos el tamaño de la colección que es la cantidad de elementos que tenemos
        return tareas.size();
    }

    // clase interna para personalizar nuestro ViewHolder
    public class TareaViewHolder extends RecyclerView.ViewHolder{
        // creamos tantos elementos como elementos tiene nuestra vista
        private TextView tvTitulo, tvFecha, tvDias;
        private ProgressBar pbProgreso;
        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            // vinculamos nuestras variables con las vistas
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvDias = itemView.findViewById(R.id.tvDias);
            pbProgreso = itemView.findViewById(R.id.pbProgreso);
        }
        // método para trasladar a las vistas los valores
        public void bindTarea(TareaEntity tarea){
            long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(),tarea.getfObjetivo());
            tvTitulo.setText(tarea.getTitulo());
            tvFecha.setText(String.format("%02d/%02d/%04d",
                    tarea.getfCreacion().getDayOfMonth(),
                    tarea.getfCreacion().getMonthValue(),
                    tarea.getfCreacion().getYear()));
            // si la tarea está finalizada ponemos los días a 0 y tachamos el título
            if(tarea.getProgreso() == 100){
                tvDias.setText("0");
                tvTitulo.setPaintFlags(tvTitulo.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            }else{
                tvTitulo.setPaintFlags(tvTitulo.getPaintFlags() & (~ Paint.STRIKE_THRU_TEXT_FLAG));
                // si el día de finalización ya ha pasado ponemos la diferencia de días en rojo
                if(diasRestantes < 0)
                    tvDias.setTextColor(Color.RED);
                else{
                    // asignamos el color en función del tema claro/oscuro del sistema
                    int modoTema = contexto.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                    if (modoTema == Configuration.UI_MODE_NIGHT_YES) {
                        tvDias.setTextColor(Color.WHITE);
                    } else if (modoTema == Configuration.UI_MODE_NIGHT_NO) {
                        tvDias.setTextColor(Color.BLACK);
                    }
                }
                tvDias.setText(String.valueOf(diasRestantes));
            }
            pbProgreso.setProgress(tarea.getProgreso());
            // si es prioritaria ponemos el título en negrita y el icono de la estrella destacado
            if(tarea.isPrioritaria()){
                tvTitulo.setTypeface(null, Typeface.BOLD);
                tvTitulo.setCompoundDrawablesWithIntrinsicBounds(
                        android.R.drawable.btn_star_big_on,
                        0,
                        0,
                        0);
            } else {
                tvTitulo.setTypeface(null, Typeface.NORMAL);
                tvTitulo.setCompoundDrawablesWithIntrinsicBounds(
                        android.R.drawable.btn_star_big_off,
                        0,
                        0,
                        0);
            }
        }
    }

    public void setListaTareas(List<TareaEntity> listaTareas) {
        tareas = listaTareas;
        notifyDataSetChanged(); // Notificar cambios en el RecyclerView
    }


    // método para generar un nuevo array con los elementos filtrados y aplicar los cambios
    public void filtrarTareas(boolean prioritaria) {
        repositorio.setPrioritarias(prioritaria);
        notifyDataSetChanged();
    }

    // método para mostrar un cuadro de diálogo con la descripción de la tarea
    private void mostrarDialog(String contenido) {
        // creamos un nuevo diálogo
        Dialog dialog = new Dialog(
                contexto,
                android.R.style.Theme_DeviceDefault_Light_NoActionBar_Fullscreen);
        dialog.setContentView(R.layout.descripcion);
        // vinculamos con el TextView de nuestra vista
        TextView descripcion = dialog.findViewById(R.id.txtDescripcion);
        // añadimos a nuestro TextView el contenido que vamos a mostrar
        descripcion.setText(contenido);
        // vinculamos con el botón para cerrar el diálogo y le asignamos
        // un evento que lo cierra
        Button btnCerrarDialogo = dialog.findViewById(R.id.btnCerrar);
        btnCerrarDialogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss(); // Cerrar el diálogo
            }
        });
        dialog.show();
    }

    public void agregarTarea(TareaEntity tarea){
        repositorio.agregarTarea(tarea);
    }
    public void editarTarea(TareaEntity tarea) { repositorio.modificarTarea(tarea);}

    public void setPrioritarias(boolean prioritarias){
        repositorio.setPrioritarias(prioritarias);
    }

    public void setParamOrden(int criterio, boolean orden){
        repositorio.setCriterio(criterio);
        repositorio.setOrden(orden);
    }

    public void detenerHilos(){
        repositorio.detenerHilos();
    }

    public LiveData<List<TareaEntity>> getTareasLiveData(){
        return tareasLive;
    }

    // método para eliminar tareas antiguas
    public void eliminarAntiguas(int dias){
        if(dias > 0){
            File archivo;
            for(TareaEntity tarea : tareas){
                if(tarea.getUriDoc() != null
                        && noModificado(dias, tarea.getUriDoc())) {

                    archivo = new File(URI.create(tarea.getUriDoc()));
                    if(archivo.exists())
                        archivo.delete();
                    tarea.setUriDoc(null);
                }
                if(tarea.getUriImg() != null
                        && noModificado(dias, tarea.getUriImg())) {
                    archivo = new File(URI.create(tarea.getUriImg()));
                    if(archivo.exists())
                        archivo.delete();
                    tarea.setUriImg(null);
                }
                if(tarea.getUriAud() != null
                        && noModificado(dias, tarea.getUriAud())) {
                    archivo = new File(URI.create(tarea.getUriAud()));
                    if(archivo.exists())
                        archivo.delete();
                    tarea.setUriAud(null);
                }
                if(tarea.getUriVid() != null
                        && noModificado(dias, tarea.getUriVid())) {
                    archivo = new File(URI.create(tarea.getUriVid()));
                    if(archivo.exists())
                        archivo.delete();
                    tarea.setUriVid(null);
                }
                repositorio.modificarTarea(tarea);
            }
        }
    }

    // método que comprueba si un fichero ha excedido los días para ser eliminado
    public boolean isEliminable(int dias, String uri){
        Path path = new File(URI.create(uri)).toPath();
        try {
            // obtenemos los atributos del archivo
            BasicFileAttributes atributos = Files.readAttributes(path, BasicFileAttributes.class);
            // obtenemos la fecha de creación
            Instant instant = atributos.creationTime().toInstant();
            LocalDate fechaCreacion = instant.atZone(ZoneId.systemDefault()).toLocalDate();
            // comparamos la fecha con la actual
            int diferencia = (int)(LocalDate.now().toEpochDay() - fechaCreacion.toEpochDay());
            if(diferencia >= dias)
                return true;
            else return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean noModificado(int dias, String uri) {
        File file = new File(Uri.parse(uri).getPath());
        if (file.exists()) {
            long fileLastModified = file.lastModified();
            long currentTimeMillis = System.currentTimeMillis();
            long milisegundosDia = 1000 * 60 * 60 * 24;
            long diasEnMilisegundos = dias * milisegundosDia;
            long diferencia = currentTimeMillis - fileLastModified;
            return diferencia > diasEnMilisegundos;
        } else {
            return false;
        }
    }
}
