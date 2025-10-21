package com.example.TrassTarea.modelo;

import android.annotation.SuppressLint;
import android.net.Uri;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;

public class TareaViewModel extends ViewModel {
    // la información a guardar en el ViewModel
    private MutableLiveData<String> titulo = new MutableLiveData<>();
    private MutableLiveData<Boolean> prioritaria = new MutableLiveData<>();
    private MutableLiveData<Integer> progreso = new MutableLiveData<>();
    private MutableLiveData<String> fechaCreacion = new MutableLiveData<>();
    private MutableLiveData<String> fechaObjetivo = new MutableLiveData<>();
    private MutableLiveData<String> descripcion = new MutableLiveData<>();
    private MutableLiveData<Integer> id = new MutableLiveData<>();
    private MutableLiveData<String> tipoArchivo = new MutableLiveData<>();
    private MutableLiveData<HashMap<String, Uri>> hashArchivos = new MutableLiveData<>();
    private MutableLiveData<String> uriDoc = new MutableLiveData<>();
    private MutableLiveData<String> uriImg = new MutableLiveData<>();
    private MutableLiveData<String> uriAud = new MutableLiveData<>();
    private MutableLiveData<String> uriVid = new MutableLiveData<>();
    private MutableLiveData<ArrayList<File>> listEliminados = new MutableLiveData<>();

    public ArrayList<File> getListEliminados() {
        return listEliminados.getValue();
    }

    public void setListEliminados(ArrayList<File> listEliminados) {
        this.listEliminados.setValue(listEliminados);
    }

    public String getUriDoc() {
        return uriDoc.getValue();
    }

    public void setUriDoc(String uriDoc) {
        this.uriDoc.setValue(uriDoc);
    }

    public String getUriImg() {
        return uriImg.getValue();
    }

    public void setUriImg(String uriImg) {
        this.uriImg.setValue(uriImg);
    }

    public String getUriAud() {
        return uriAud.getValue();
    }

    public void setUriAud(String uriAud) {
        this.uriAud.setValue(uriAud);
    }

    public String getUriVid() {
        return uriVid.getValue();
    }

    public void setUriVid(String uriVid) {
        this.uriVid.setValue(uriVid);
    }

    public MutableLiveData<String> getTitulo() {
        return titulo;
    }


    public void setTitulo(String titulo) {
        this.titulo.setValue(titulo);
    }

    public boolean getPrioritaria() {
        if(prioritaria.getValue() == null)
            return false;
        else
            return prioritaria.getValue();
    }

    public void setPrioritaria(Boolean prioritaria) {
        this.prioritaria.setValue(prioritaria);
    }

    @SuppressLint("SuspiciousIndentation")
    public int getProgreso() {
        if(progreso.getValue() == null)
            return 0;
        else
        return progreso.getValue();
    }

    public void setProgreso(int progreso) {
        this.progreso.setValue(progreso);
    }

    public MutableLiveData<String> getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion.setValue(fechaCreacion);
    }

    public MutableLiveData<String> getFechaObjetivo() {
        return fechaObjetivo;
    }

    public void setFechaObjetivo(String fechaObjetivo) {
        this.fechaObjetivo.setValue(fechaObjetivo);
    }

    public MutableLiveData<String> getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion.setValue(descripcion);
    }

    public long getId() {
        if(id.getValue() == null)
            return 0;
        else
            return id.getValue();
    }

    public void setId(int id) {
        this.id.setValue(id);
    }

    public MutableLiveData<String> getTipoArchivo() {
        return tipoArchivo;
    }

    public void setTipoArchivo(String tipoArchivo) {
        this.tipoArchivo.setValue(tipoArchivo);
    }

    //hashArchivos
    public MutableLiveData<HashMap<String, Uri>> getHashArchivos() {
        return hashArchivos;
    }

    public void setHashArchivos(HashMap<String, Uri> hashArchivos) {
        this.hashArchivos.setValue(hashArchivos);
    }
}


