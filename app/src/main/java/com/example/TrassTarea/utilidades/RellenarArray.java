package com.example.TrassTarea.utilidades;

import android.os.Build;

import androidx.annotation.RequiresApi;

import com.example.TrassTarea.entidades.TareaEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// clase para rellenar el ArrayList y mantener limpio el código
public class RellenarArray {
    public RellenarArray() {
    }

    // método para rellenar el arraylist
    @RequiresApi(api = Build.VERSION_CODES.O)
    public List<TareaEntity> rellenarTareas(){
        List<TareaEntity> resultado = new ArrayList<>();

        // rellenamos el arraylist manualmente
        resultado.add(new TareaEntity(
                "TAREA CON TEXTO LARGO",
                "En un lugar de la Mancha, de cuyo nombre no quiero acordarme, no ha mucho tiempo que vivía un hidalgo de los de lanza en astillero, adarga antigua, rocín flaco y galgo corredor. Una olla de algo más vaca que carnero, salpicón las más noches, duelos y quebrantos los sábados, lentejas los viernes, algún palomino de añadidura los domingos, consumían las tres partes de su hacienda. El resto della concluían sayo de velarte, calzas de velludo para las fiestas con sus pantuflos de lo mismo, los días de entre semana se honraba con su vellori de lo más fino. Tenía en su casa una ama que pasaba de los cuarenta, y una sobrina que no llegaba a los veinte, y un mozo de campo y plaza, que así ensillaba el rocín como tomaba la podadera. Frisaba la edad de nuestro hidalgo con los cincuenta años, era de complexión recia, seco de carnes, enjuto de rostro; gran madrugador y amigo de la caza. Quieren decir que tenía el sobrenombre de Quijada o Quesada (que en esto hay alguna diferencia en los autores que deste caso escriben), aunque por conjeturas verosímiles se deja entender que se llama Quijana; pero esto importa poco a nuestro cuento; basta que en la narración dél no se salga un punto de la verdad.",
                50,
                LocalDate.of(2023,11,1),
                LocalDate.of(2023,11,23),
                false));
        resultado.add(new TareaEntity(
                "Comida perro","Dar de comer al perro", 50,
                LocalDate.of(2023,11,1),
                LocalDate.of(2023,11,23),
                false));
        resultado.add(new TareaEntity(
                "Tarea de PMDM","Terminar la tarea 2 de PMDM", 30,
                LocalDate.of(2023,10,21),
                LocalDate.of(2023,12,11),
                true));
        resultado.add(new TareaEntity(
                "Entrenamiento","Entrenar para la Maratón de las amas de casa octogenarias", 60,
                LocalDate.of(2023,9,20),
                LocalDate.of(2024,1,13),
                true));
        resultado.add(new TareaEntity(
                "Lectura","Leer el libro 'cómo domesticar a tu tortuga y no morir en el intento' para el grupo de lectura", 10,
                LocalDate.of(2022,1,27),
                LocalDate.of(2027,12,31),
                true));
        resultado.add(new TareaEntity(
                "Malas hierbas","Ver crecer las malas hierbas del jardín y medirlas para cortarlas cuando sobrepasen los 10mm", 100,
                LocalDate.of(2023,11,11),
                LocalDate.of(2023,12,22),
                false));
        resultado.add(new TareaEntity(
                "Tarea 1 de PMDM","Realizar la tarea 1 de PMDM", 100,
                LocalDate.of(2023,9,15),
                LocalDate.of(2023,12,11),
                true));
        resultado.add(new TareaEntity(
                "Pintar","Pintar la casa de azul trueno", 0,
                LocalDate.of(2023,10,15),
                LocalDate.of(2023,11,11),
                false));
        resultado.add(new TareaEntity(
                "Aprender piano","Aprender a tocar con el piano la canción del Gorila de Melody para la boda de mi primo", 68,
                LocalDate.of(2019,6,27),
                LocalDate.of(2028,1,31),
                false));
        resultado.add(new TareaEntity(
                "Escribir libro","Escribir las memorias de un hombre que inventaba tareas a altas horas de la madrugada", 41,
                LocalDate.of(2023,6,12),
                LocalDate.of(2024,11,21),
                true));
        resultado.add(new TareaEntity(
                "Envolver regalo","Envolver el regalo de navidad de mi madre", 16,
                LocalDate.of(2007,10,21),
                LocalDate.of(2023,12,24),
                false));
        resultado.add(new TareaEntity(
                "Terminar ciclo","Terminar de estudiar el ciclo de DAM", 70,
                LocalDate.of(2021,9,15),
                LocalDate.of(2024,6,14),
                true));
        resultado.add(new TareaEntity(
                "Tarea 2 SGE","Hacer la tarea del tema 2 de SGE", 0,
                LocalDate.of(2023,10,01),
                LocalDate.of(2023,12,14),
                true));
        resultado.add(new TareaEntity(
                "Adelgazar","Perder 27 kilos para entrar en el traje para la comunión de mi sobrino", 10,
                LocalDate.of(2022,5,10),
                LocalDate.of(2024,2,23),
                false));
        resultado.add(new TareaEntity(
                "Estudiar chino","Estudiar chino mandarín para el examen", 98,
                LocalDate.of(2023,4,20),
                LocalDate.of(2023,12,1),
                true));
        resultado.add(new TareaEntity(
                "Grabar cinta","Grabar una cinta de cassettes con grandes éxitos de la radio", 18,
                LocalDate.of(2023,9,21),
                LocalDate.of(2023,11,11),
                true));
        resultado.add(new TareaEntity(
                "Leer libro","Leer el infumable libro de El Conde de Montecristo versión extendida", 24,
                LocalDate.of(2019,7,1),
                LocalDate.of(2025,1,14),
                false));
        resultado.add(new TareaEntity(
                "Encontrar llaves","Encontrar las llaves de casa de mi hermano antes de que vuelva de viaje", 12,
                LocalDate.of(2023,11,10),
                LocalDate.of(2023,11,20),
                false));
        resultado.add(new TareaEntity(
                "Regalo contable","Comprar un regalo para el día del contable", 26,
                LocalDate.of(2023,10,17),
                LocalDate.of(2023,12,27),
                true));
        return resultado;
    }
}
