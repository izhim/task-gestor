package vistas;

import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;

import java.util.Random;

public class Forma {
    private static final float RADIO = 100;
    private static final int GROSOR = 20;
    private float x, y;
    private float velocidadX, velocidadY;
    protected Paint pincel;
    protected Path path;

    public Forma(float width, float height, float velocidad, int tipo) {
        this.path = new Path();
        Random random = new Random();
        // asignamos un centro aleatorio restando el tamaño del objeto
        this.x = random.nextFloat() * width;
        this.y = random.nextFloat() * height;
        this.velocidadX = (random.nextFloat() - 0.5f) * velocidad;
        this.velocidadY = (random.nextFloat() - 0.5f) * velocidad;
        Paint pincel = new Paint();
        pincel.setStyle(Paint.Style.FILL);
        // establecemos un color aleatorio
        int rojo = random.nextInt(256);
        int verde = random.nextInt(256);
        int azul = random.nextInt(256);
        pincel.setARGB(255, rojo, verde, azul);
        // establecemos el ancho del contorno
        pincel.setStrokeWidth(GROSOR);
        this.pincel = pincel;
        // creamos el path del círculo
        if(tipo == 0)
            this.path.addCircle(x, y, RADIO, Path.Direction.CW);
            // creamos el path del cuadrado
        else if(tipo == 1){
            this.path.addRect(
                    x - RADIO,
                    y - RADIO,
                    x + RADIO,
                    y + RADIO,
                    Path.Direction.CW);
            // creamos el path del triángulo
        }else if(tipo == 2){
            this.path = crearTriangulo(x, y, RADIO);
            // creamos el path de la estrella
        }else if(tipo == 3){
            this.path = crearEstrella(x, y, RADIO);
        }
    }

    public void mover(int width, int height) {
        x += velocidadX;
        y += velocidadY;
        // cambio de dirección en el eje X
        if (x - RADIO < 0) {
            velocidadX = Math.abs(velocidadX);
        } else if (x + RADIO > width) {
            velocidadX = -Math.abs(velocidadX);
        }
        // cambio de dirección en el eje Y
        if (y - RADIO < 0) {
            velocidadY = Math.abs(velocidadY);
        } else if (y + RADIO > height) {
            velocidadY = -Math.abs(velocidadY);
        }
        // aplicamos el offset
        this.path.offset(velocidadX, velocidadY);
    }

    public Path crearTriangulo(float x, float y, float radio){
        // le asignamos un centro
        Point centro = new Point((int)x,(int)y);
        // calculamos los vértices
        Point[] vertices = new Point[3];
        for(int i = 0, angulo = (int)(Math.random()*120);
            i < vertices.length;
            i ++, angulo +=120){
            vertices[i] = conversor(radio, angulo);
        }
        // creamos el path
        Path triangulo = new Path();
        triangulo.moveTo(centro.x + vertices[0].x, centro.y + vertices[0].y);
        triangulo.lineTo(centro.x + vertices[1].x, centro.y + vertices[1].y);
        triangulo.lineTo(centro.x + vertices[2].x, centro.y + vertices[2].y);
        triangulo.lineTo(centro.x + vertices[0].x, centro.y + vertices[0].y);
        // devolvemos el triángulo
        return triangulo;
    }

    public Path crearEstrella(float x, float y, float radio){
        Point centro = new Point((int)x, (int) y);
        Point[] vertices = new Point[10];
        for(int i = 0, angulo = (int)(Math.random()*180);
            i < vertices.length;
            i++, angulo += 360/vertices.length){
            if(i % 2 == 0)
                vertices[i] = conversor(radio, angulo);
            else vertices[i] = conversor(radio/2, angulo);
        }
        Path path = new Path();
        path.moveTo(vertices[0].x + centro.x, vertices[0].y + centro.y);
        for(int i = 1; i < vertices.length; i++)
            path.lineTo(vertices[i].x + centro.x, vertices[i].y + centro.y);
        path.close();
        return path;
    }

    public Point conversor(float radio, int grados){
        // pasamos los grados a radianes
        double rad = grados * Math.PI / 180;
        return new Point(
                (int)Math.round(radio * Math.cos(rad)),
                (int)Math.round(radio * Math.sin(rad))
        );
    }
}