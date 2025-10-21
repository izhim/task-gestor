package com.example.TrassTarea.basedatos;


import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.TrassTarea.dao.TareaDAO;
import com.example.TrassTarea.entidades.TareaEntity;

@Database(entities = {TareaEntity.class}, version = 1, exportSchema = false)
public abstract class BaseDatos extends RoomDatabase {

    private static BaseDatos INSTANCIA;

    public static BaseDatos getInstance(Context contexto){
        if(INSTANCIA  == null){
            INSTANCIA = Room.databaseBuilder(
                    contexto.getApplicationContext(),
                    BaseDatos.class,
                    "dbTareas").build();
        }
        return INSTANCIA;
    }

    public static void destroyInstance(){
        INSTANCIA = null;
    }

    public abstract TareaDAO tareaDAO();

}
