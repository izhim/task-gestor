package vistas;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class Lienzo extends SurfaceView implements SurfaceHolder.Callback {
    private final List<Forma> formas;
    private final int VELOCIDAD = 50;
    private final int CANT_FORMAS = 12;
    private DrawThread drawThread;

    public Lienzo(Context context, AttributeSet attrs) {
        super(context, attrs);
        getHolder().addCallback(this);
        formas = new ArrayList<>();
        initFormas();
    }

    public Lienzo(Context context) {
        super(context);
        getHolder().addCallback(this);
        formas = new ArrayList<>();
        initFormas();

    }

    private void initFormas() {
        int tipo = 0;
        for (int i = 0; i < CANT_FORMAS; i++) {
            formas.add(new Forma(getWidth(),getHeight(), VELOCIDAD, tipo));
            if(tipo == 3)
                tipo = 0;
            else tipo ++;
        }
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        drawThread = new DrawThread(holder);
        drawThread.setRunning(true);
        drawThread.start();
    }

    @Override
    public void surfaceChanged(
            SurfaceHolder holder,
            int format, int width, int height) {
        this.setTranslationZ(-1f);
        formas.clear();
        initFormas();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        boolean retry = true;
        drawThread.setRunning(false);
        while (retry) {
            try {
                drawThread.join();
                retry = false;
            } catch (InterruptedException e) {  }
        }
    }

    private class DrawThread extends Thread {
        private final SurfaceHolder surfaceHolder;
        private boolean running = false;

        public DrawThread(SurfaceHolder surfaceHolder) {
            this.surfaceHolder = surfaceHolder;
        }

        public void setRunning(boolean running) {
            this.running = running;
        }

        @Override
        public void run() {
            Canvas canvas;
            while (running) {
                canvas = null;
                try {
                    canvas = surfaceHolder.lockCanvas(null);
                    synchronized (surfaceHolder) {
                        dibujar(canvas);
                    }
                } finally {
                    if (canvas != null) {
                        surfaceHolder.unlockCanvasAndPost(canvas);
                    }
                }
            }
        }
    }

    protected void dibujar(Canvas canvas) {
        if (canvas != null) {

            // establecemos el color de fondo
            int currentNightMode = getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            int bg = (currentNightMode == Configuration.UI_MODE_NIGHT_YES) ? 0 : 255;
            canvas.drawRGB(bg, bg, bg);

            // dibujamos las figuras en una nueva posición
            for (Forma forma : formas) {
                forma.mover(canvas.getWidth(), canvas.getHeight());
                canvas.drawPath(forma.path, forma.pincel);
            }
            try {
                // establecemos un retardo entre cada dibujo
                Thread.sleep(50);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}