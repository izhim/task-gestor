package com.example.TrassTarea.repositorios;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.TrassTarea.basedatos.BaseDatos;
import com.example.TrassTarea.entidades.TareaEntity;
import com.example.TrassTarea.utilidades.RellenarArray;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;


public class RepositorioSQLite {

    private List<TareaEntity> lista;
    private boolean prioritarias;
    private int criterio;
    private boolean orden;
    private BaseDatos baseDatos;
    private static RepositorioSQLite INSTANCIA;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private MutableLiveData<List<TareaEntity>> listaTareasLiveData = new MutableLiveData<>();

    // constructor
    private RepositorioSQLite(Context contexto){
        this.lista = null;
        this.prioritarias = false;
        this.baseDatos = BaseDatos.getInstance(contexto);
    }
    // pseudoconstructor
    public static RepositorioSQLite getInstance(Context contexto){
        if(INSTANCIA == null){
            INSTANCIA = new RepositorioSQLite(contexto);
        }
        INSTANCIA.setTareas();
        return INSTANCIA;
    }



    public LiveData<List<TareaEntity>> getListaTareasLiveData() {
        return listaTareasLiveData;
    }

    public void setTareas(){
        Executors.newSingleThreadExecutor().execute(() -> {

            //baseDatos.tareaDAO().eliminarDatos();
            /*
            if(getDimension() == 0)
                baseDatos.tareaDAO().setTareas(new RellenarArray().rellenarTareas());
             */
            actualizarLista();
        });
    }

    public void setPrioritarias(boolean prioritarias){
        this.prioritarias = prioritarias;
        Executors.newSingleThreadExecutor().execute(() -> {
            actualizarLista();
        });
    }

    public void actualizarLista(){
        Executors.newSingleThreadExecutor().execute(() -> {
            lista = baseDatos.tareaDAO().getStaticTareas();
            Collections.sort(lista, new Comparator<TareaEntity>() {
                @Override
                public int compare(TareaEntity tarea1, TareaEntity tarea2) {
                    // orden alfabético
                    if (criterio == 1) {
                        return tarea1.getTitulo().compareToIgnoreCase(tarea2.getTitulo());
                        // ordenado por fecha
                    } else if (criterio == 2) {
                        return tarea1.getfCreacion().compareTo(tarea2.getfCreacion());
                        // ordenado por días restantes
                    } else if (criterio == 3) {
                        long diferencia1 =
                                tarea1.getProgreso() == 100 ?
                                        0 :
                                        ChronoUnit.DAYS.between(LocalDate.now(), tarea1.getfObjetivo());
                        long diferencia2 =
                                tarea2.getProgreso() == 100 ?
                                        0 :
                                        ChronoUnit.DAYS.between(LocalDate.now(), tarea2.getfObjetivo());
                        return Long.compare(diferencia1, diferencia2);
                        // ordenado por progreso
                    } else {
                        return Float.compare(tarea1.getProgreso(), tarea2.getProgreso());
                    }
                }
            });
            if (!orden)
                Collections.reverse(lista);
            listaTareasLiveData.postValue(isPrioritaria());
        });
    }

    private List<TareaEntity> isPrioritaria(){
        List<TareaEntity> resultado = new ArrayList<>();
        for(TareaEntity tarea : lista){
            if((tarea.isPrioritaria() && prioritarias)||!prioritarias)
                resultado.add(tarea);
        }
        return resultado;
    }

    public int getDimension() {
        if(lista == null || lista.isEmpty()) return 0;
        else return lista.size();
    }

    public void agregarTarea(TareaEntity tarea){
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                baseDatos.tareaDAO().insertarTarea(tarea);
                actualizarLista();
            }
        });
    }

    public void modificarTarea(TareaEntity tareaEditada){
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                baseDatos.tareaDAO().modificarTarea(tareaEditada);
                actualizarLista();
            }
        });
    }

    public void eliminarTarea(TareaEntity tarea){
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                baseDatos.tareaDAO().eliminarTarea(tarea);
            }
        });
    }

    public String getTitulo(TareaEntity tarea){
        return baseDatos.tareaDAO().getTitulo((int)tarea.getId());

    }

    public int getCriterio() {
        return criterio;
    }

    public void setCriterio(int criterio) {
        this.criterio = criterio;
    }

    public boolean isOrden() {
        return orden;
    }

    public void setOrden(boolean orden) {
        this.orden = orden;
    }

    public void detenerHilos(){
        if (executorService != null && !executorService.isShutdown()) {
            // detenemos el ExecutorService
            executorService.shutdown();
            try {
                // esperamos un tiempo para que las tareas pendientes finalicen
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    // si quedan tareas pendientes interrumpimos el ExecutorService
                    executorService.shutdownNow();
                    // Esperamos un tiempo adicional para que las tareas interrumpidas finalicen
                    if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                        System.err.println("El ExecutorService no se ha cerrado correctamente");
                    }
                }
            } catch (InterruptedException e) {
                // Manejar la interrupción si ocurre
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    // MÉTODOS PARA LAS ESTADÍSTICAS

    /*
        utilizo los criterios para reutilizar el código
        1.- todas las tareas
        2.- tareas finalizadas
        3.- tareas vencidas
        4.- promedio del progreso
     */
    public int estadisticas(int criterio){
        // utilizamos Future y Callable para obtener el resultado una vez
        // haya finalizado la ejecución en segundo plano
        Future<Integer> futureResultado = executorService.submit(new Callable<Integer>() {
            @Override
            public Integer call() {
                if(criterio == 1)
                    return baseDatos.tareaDAO().contarTareas();
                else if(criterio == 2)
                    return baseDatos.tareaDAO().contarFinalizadas();
                else if(criterio == 3)
                    return baseDatos.tareaDAO().contarVencidas();
                else if(criterio == 4)
                    return Math.round(baseDatos.tareaDAO().promedioProgreso());
                else return -1;
            }
        });
        try {
            return futureResultado.get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            return -1;
        }
    }

}
