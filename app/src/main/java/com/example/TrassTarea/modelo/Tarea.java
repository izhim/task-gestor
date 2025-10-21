package com.example.TrassTarea.modelo;

import android.os.Parcel;
import android.os.Parcelable;

import java.time.LocalDate;
import java.util.Objects;

public class Tarea implements Parcelable {

    // Constantes de clase para definir valores mínimo y máximo del progreso
    private static final int MIN_PROGRESO = 0;
    private static final int MAX_PROGRESO = 100;

    // variable de clase que registra el número de objetos creados
    private static long contador = 0;

    // Atributos
    private String titulo;
    private String descripcion;
    private int progreso;
    private LocalDate fCreacion;
    private LocalDate fObjetivo;
    private boolean prioritaria;
    private long id;
    private String uriDoc;
    private String uriImg;
    private String uriAud;
    private String uriVid;


    // CONSTRUCTOR
    public Tarea(
            String titulo,
            String descripcion,
            int progreso,
            LocalDate fCreacion,
            LocalDate fObjetivo,
            boolean prioritaria) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        if(progreso >= MIN_PROGRESO && progreso <= MAX_PROGRESO)
            this.progreso = progreso;
        else
            this.progreso = 0;
        this.fCreacion = fCreacion;
        this.fObjetivo = fObjetivo;
        this.prioritaria = prioritaria;
        this.id = ++contador;
    }
    public Tarea(){

    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getProgreso() {
        return progreso;
    }

    public void setProgreso(int progreso) {
        this.progreso = progreso;
    }

    public LocalDate getfCreacion() {
        return fCreacion;
    }

    public void setfCreacion(LocalDate fCreacion) {
        this.fCreacion = fCreacion;
    }

    public LocalDate getfObjetivo() {
        return fObjetivo;
    }

    public void setfObjetivo(LocalDate fObjetivo) {
        this.fObjetivo = fObjetivo;
    }

    public boolean isPrioritaria() {
        return prioritaria;
    }

    public void setPrioritaria(boolean prioritaria) {
        this.prioritaria = prioritaria;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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
        dest.writeSerializable(this.fCreacion);
        dest.writeSerializable(this.fObjetivo);
        dest.writeByte(this.prioritaria ? (byte) 1 : (byte) 0);
        dest.writeLong(this.id);
    }

    public void readFromParcel(Parcel source) {
        this.titulo = source.readString();
        this.descripcion = source.readString();
        this.progreso = source.readInt();
        this.fCreacion = (LocalDate) source.readSerializable();
        this.fObjetivo = (LocalDate) source.readSerializable();
        this.prioritaria = source.readByte() != 0;
        this.id = source.readLong();
    }

    protected Tarea(Parcel in) {
        this.titulo = in.readString();
        this.descripcion = in.readString();
        this.progreso = in.readInt();
        this.fCreacion = (LocalDate) in.readSerializable();
        this.fObjetivo = (LocalDate) in.readSerializable();
        this.prioritaria = in.readByte() != 0;
        this.id = in.readLong();
    }

    public static final Creator<Tarea> CREATOR = new Creator<Tarea>() {
        @Override
        public Tarea createFromParcel(Parcel source) {
            return new Tarea(source);
        }

        @Override
        public Tarea[] newArray(int size) {
            return new Tarea[size];
        }
    };

    // COMPARATIVAS

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tarea)) return false;
        Tarea tarea = (Tarea) o;
        return id == tarea.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
