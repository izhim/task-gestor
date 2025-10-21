package com.example.TrassTarea.repositorios;

import com.example.TrassTarea.entidades.TareaEntity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class RepositorioTareas {

    private ArrayList<TareaEntity> listaTareas, tareasFiltradas;
    private boolean prioritarias;
    private static RepositorioTareas INSTANCIA;
    // constructor
    private RepositorioTareas(){
        this.listaTareas = new ArrayList<>();
        this.tareasFiltradas = new ArrayList<>();
        this.prioritarias = false;
    }
    // pseudoconstructor
    public static RepositorioTareas getInstance(){
        if(INSTANCIA == null){
            INSTANCIA = new RepositorioTareas();
            INSTANCIA.setTareas();
        }
        return INSTANCIA;
    }
    public void setTareas(){
        //listaTareas =  new RellenarArray().rellenarTareas();
        prioritarias = false;
        actualizarPrioritarias(prioritarias);
    }

    public void setPrioritarias(boolean prioritarias){
        actualizarPrioritarias(prioritarias);
        this.prioritarias = prioritarias;
    }
    public boolean getPrioritarias(){
        return this.prioritarias;
    }

    public ArrayList<TareaEntity> getTareasFiltradas(){
        return this.tareasFiltradas;
    }

    public int agregarTarea(TareaEntity tarea){
        this.listaTareas.add(tarea);
        actualizarPrioritarias(prioritarias);
        return this.listaTareas.size() - 1;
    }
    public int eliminarTarea(TareaEntity tarea){
        int pos = this.listaTareas.indexOf(tarea);
        this.listaTareas.remove(tarea);
        actualizarPrioritarias(prioritarias);
        return pos;
    }
    public int getDimensionFiltradas(){
        return this.tareasFiltradas.size();
    }

    public int getDimension(){
        return this.listaTareas.size();
    }

    public TareaEntity getPosTareaFiltrada(int pos){
        return this.tareasFiltradas.get(pos);
    }

    public int modificarTarea(TareaEntity tarea, TareaEntity tareaEditada){
        int pos = this.listaTareas.indexOf(tarea);
        this.listaTareas.set(pos, tareaEditada);
        actualizarPrioritarias(prioritarias);
        return pos;
    }
    public TareaEntity getTareaFiltrada(int pos){
        return this.tareasFiltradas.get(pos);
    }
    public String getDescripcion(TareaEntity tarea){
        int pos = this.tareasFiltradas.indexOf(tarea);
        return this.tareasFiltradas.get(pos).getDescripcion();
    }

    public String getTitulo(TareaEntity tarea){
        int pos = this.tareasFiltradas.indexOf(tarea);
        return this.tareasFiltradas.get(pos).getTitulo();
    }

    public void actualizarPrioritarias(boolean prioritaria){
        tareasFiltradas.clear();
        for (TareaEntity tarea : this.listaTareas) {
            if ((tarea.isPrioritaria() && prioritaria) || !prioritaria)
                tareasFiltradas.add(tarea);
        }
    }

    public void ordenarTareasFiltradas(int criterio, boolean orden){
        Collections.sort(tareasFiltradas, new Comparator<TareaEntity>() {
            @Override
            public int compare(TareaEntity tarea1, TareaEntity tarea2) {
                // orden alfabético
                if(criterio == 1){
                    return tarea1.getTitulo().compareToIgnoreCase(tarea2.getTitulo());
                    // ordenado por fecha
                }else if(criterio == 2){
                    return tarea1.getfCreacion().compareTo(tarea2.getfCreacion());
                    // ordenado por días restantes
                }else if(criterio == 3){
                    long diferencia1 =
                            tarea1.getProgreso() == 100 ?
                                    0 :
                                    ChronoUnit.DAYS.between(LocalDate.now(),tarea1.getfObjetivo());
                    long diferencia2 =
                            tarea2.getProgreso() == 100 ?
                                    0 :
                                    ChronoUnit.DAYS.between(LocalDate.now(),tarea2.getfObjetivo());
                    return Long.compare(diferencia1, diferencia2);
                    // ordenado por progreso
                }else {
                    return Float.compare(tarea1.getProgreso(),tarea2.getProgreso());
                }
            }
        });
        if(!orden)
            Collections.reverse(tareasFiltradas);
    }

}
