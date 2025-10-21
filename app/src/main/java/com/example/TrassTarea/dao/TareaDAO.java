package com.example.TrassTarea.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.TrassTarea.entidades.TareaEntity;

import java.util.List;
@Dao
public interface TareaDAO {
    // consultar todas las tareas
    @Query("SELECT * FROM tareaentity")
    // método que realiza la consulta anterior, lo ejecutaremos
    // cada vez que se produzcan cambios con un LiveData
    LiveData<List<TareaEntity>> getTareas();

    // obtener una lista estática de las tareas
    @Query("SELECT * FROM tareaentity")
    List<TareaEntity> getStaticTareas();

    // ESTADISTICAS

    // obtener el tamaño de las tareas
    @Query("SELECT COUNT(*) FROM tareaentity")
    int contarTareas();

    // obtener el tamaño de las tareas finalizadas
    @Query("SELECT COUNT(*) FROM tareaentity WHERE progreso = 100")
    int contarFinalizadas();

    // obtener el tamaño de las tareas vencidas
    @Query("SELECT COUNT(*) FROM tareaentity WHERE DATE(fechaObjetivo) < DATE('now')")
    int contarVencidas();

    // obtener el promedio del progreso de todas las tareas
    @Query("SELECT AVG(progreso) FROM tareaentity")
    float promedioProgreso();






    // obtener la descripción por id
    @Query("SELECT descripcion FROM tareaentity WHERE id LIKE :id")
    String getDescripcion(int id);

    // obtener el título por id
    @Query("SELECT titulo FROM tareaentity WHERE id LIKE :id")
    String getTitulo(int id);

    // obtener las tareas prioritarias
    @Query("SELECT * FROM tareaentity WHERE prioritaria LIKE :prioritaria")
    List<TareaEntity> getPrioritarias(boolean prioritaria);

    // obtener la dimensión de las tareas filtradas
    @Query("SELECT COUNT(*) FROM tareaentity WHERE prioritaria LIKE :prioritaria")
    int getDimensionFiltradas(boolean prioritaria);

    // obtener una tarea por su id
    @Query("SELECT * FROM tareaentity WHERE id LIKE :id")
    TareaEntity getTarea(int id);

    // ordenar los campos filtrados según el criterio por orden ascendente
    @Query("SELECT * FROM tareaentity ORDER BY :criterio")
    List<TareaEntity> getTareasFiltradasAsc(String criterio);

    // ordenar los campos filtrados según el criterio por orden des
    @Query("SELECT * FROM tareaentity ORDER BY :criterio COLLATE NOCASE DESC")
    List<TareaEntity> getTareasFiltradasDesc(String criterio);

    // ordenar por días restantes por orden ascendente
    @Query("SELECT *, CASE WHEN progreso = 100 THEN 0 ELSE CAST(julianday('now') - julianday(fechaCreacion) AS INTEGER) END AS diferencia FROM tareaentity ORDER BY diferencia")
    List<TareaEntity> getTareasDiferencia();

    // ordenar por días restantes por orden descendente
    @Query("SELECT *, CASE WHEN progreso = 100 THEN 0 ELSE CAST(julianday('now') - julianday(fechaCreacion) AS INTEGER) END AS diferencia FROM tareaentity ORDER BY diferencia COLLATE NOCASE DESC")
    List<TareaEntity> getTareasDiferenciaDesc();

    @Insert
        // agregar una lista de tareas
    void insertarTareas(List<TareaEntity> tareas);



    @Transaction
    default void setTareas(List<TareaEntity> tareasIniciales) {
        int count = contarTareas();
        if (count == 0) {
            insertarTareas(tareasIniciales);
        }
    }

    // agregar una tarea
    @Insert
    void insertarTarea(TareaEntity tarea);

    // modificar una tarea
    @Update
    void modificarTarea(TareaEntity tarea);

    // eliminar una tarea
    @Delete
    void eliminarTarea(TareaEntity tarea);

    @Query("DELETE FROM tareaentity")
    void eliminarDatos();
}
