package com.example.TrassTarea.entidades;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.example.TrassTarea.modelo.Tarea;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Objects;

@Entity
public class TareaEntity implements Parcelable {
    // clave primaria
    @PrimaryKey(autoGenerate = true)
    private long id;
    @NonNull
    private String titulo;
    @NonNull
    private String fechaCreacion;
    @NonNull
    private String fechaObjetivo;
    @NonNull
    private int progreso;
    private boolean prioritaria;
    private String descripcion;
    private String uriDoc;
    private String uriImg;
    private String uriAud;
    private String uriVid;


    public TareaEntity(
            String titulo,
            String descripcion,
            int progreso,
            LocalDate fCreacion,
            LocalDate fObjetivo,
            boolean prioritaria) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        if(progreso >= 0 && progreso <= 100)
            this.progreso = progreso;
        else
            this.progreso = 0;
        this.fechaCreacion = fCreacion.toString();
        this.fechaObjetivo = fObjetivo.toString();
        this.prioritaria = prioritaria;
    }

    public TareaEntity(String titulo){
        this.titulo = titulo;
        this.fechaCreacion = LocalDate.now().toString();
        this.progreso = 0;
        this.prioritaria = false;
        this.fechaObjetivo = LocalDate.now().plusWeeks(1).toString();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(@NonNull String titulo) {
        this.titulo = titulo;
    }

    @NonNull
    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDate getfCreacion(){
        return LocalDate.parse(getFechaCreacion());
    }

    public void setFechaCreacion(@NonNull String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @NonNull
    public String getFechaObjetivo() {
        return fechaObjetivo;
    }

    public LocalDate getfObjetivo(){
        return LocalDate.parse(getFechaObjetivo());
    }

    public void setFechaObjetivo(@NonNull String fechaObjetivo) {
        this.fechaObjetivo = fechaObjetivo;
    }

    public int getProgreso() {
        return progreso;
    }

    public void setProgreso(int progreso) {
        this.progreso = progreso;
    }

    public boolean isPrioritaria() {
        return prioritaria;
    }

    public void setPrioritaria(boolean prioritaria) {
        this.prioritaria = prioritaria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getUriDoc() {
        return uriDoc;
    }

    public void setUriDoc(String uriDoc) {
        this.uriDoc = uriDoc;
    }

    public String getUriImg() {
        return uriImg;
    }

    public void setUriImg(String uriImg) {
        this.uriImg = uriImg;
    }

    public String getUriAud() {
        return uriAud;
    }

    public void setUriAud(String uriAud) {
        this.uriAud = uriAud;
    }

    public String getUriVid() {
        return uriVid;
    }

    public void setUriVid(String uriVid) {
        this.uriVid = uriVid;
    }

    public HashMap<String, Uri> getMapaArchivos(){
        HashMap<String, Uri> resultado = new HashMap<>();
        if(this.uriDoc != null)
            resultado.put("application/*", Uri.parse(this.uriDoc));
        if(this.uriImg != null)
            resultado.put("image/*", Uri.parse(this.uriImg));
        if(this.uriAud != null)
            resultado.put("audio/*", Uri.parse(this.uriAud));
        if(this.uriVid != null)
            resultado.put("video/*", Uri.parse(this.uriVid));
        return resultado;
    }

// PARCELABLE

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.titulo);
        dest.writeString(this.descripcion);
        dest.writeInt(this.progreso);
        dest.writeString(this.fechaCreacion);
        dest.writeString(this.fechaObjetivo);
        dest.writeByte(this.prioritaria ? (byte) 1 : (byte) 0);
        dest.writeLong(this.id);
        dest.writeString(this.uriDoc);
        dest.writeString(this.uriImg);
        dest.writeString(this.uriAud);
        dest.writeString(this.uriVid);
    }

    public void readFromParcel(Parcel source) {
        this.titulo = source.readString();
        this.descripcion = source.readString();
        this.progreso = source.readInt();
        this.fechaCreacion = source.readString();
        this.fechaObjetivo = source.readString();
        this.prioritaria = source.readByte() != 0;
        this.id = source.readLong();
        this.uriDoc = source.readString();
        this.uriImg = source.readString();
        this.uriAud = source.readString();
        this.uriVid = source.readString();
    }

    protected TareaEntity(Parcel in) {
        this.titulo = in.readString();
        this.descripcion = in.readString();
        this.progreso = in.readInt();
        this.fechaCreacion = in.readString();
        this.fechaObjetivo = in.readString();
        this.prioritaria = in.readByte() != 0;
        this.id = in.readLong();
        this.uriDoc = in.readString();
        this.uriImg = in.readString();
        this.uriAud = in.readString();
        this.uriVid = in.readString();
    }

    public static final Creator<TareaEntity> CREATOR = new Creator<TareaEntity>() {
        @Override
        public TareaEntity createFromParcel(Parcel source) {
            return new TareaEntity(source);
        }

        @Override
        public TareaEntity[] newArray(int size) {
            return new TareaEntity[size];
        }
    };

    // COMPARATIVAS

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tarea)) return false;
        TareaEntity tarea = (TareaEntity) o;
        return id == tarea.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}


