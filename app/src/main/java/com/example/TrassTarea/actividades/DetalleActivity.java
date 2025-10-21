package com.example.TrassTarea.actividades;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.preference.PreferenceManager;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import com.example.TrassTarea.R;
import com.example.TrassTarea.entidades.TareaEntity;

import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class DetalleActivity extends AppCompatActivity {

    private TareaEntity tarea;
    private EditText etDetDesc;
    private ImageView imgDoc, imgImg, imgAud, imgVid;
    private Button cerrar;
    int modoTema;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // establecemos la vista
        setContentView(R.layout.activity_detalle);
        // capturamos las preferencias
        SharedPreferences preferencias =
                PreferenceManager.getDefaultSharedPreferences(this);
        // capturamos las vistas de los elementos
        etDetDesc = findViewById(R.id.etDetDesc);
        imgDoc = findViewById(R.id.imgDoc);
        imgImg = findViewById(R.id.imgImg);
        imgAud = findViewById(R.id.imgAud);
        imgVid = findViewById(R.id.imgVid);
        cerrar = findViewById(R.id.btDetCerrar);
        // recogemos el objeto TareaEntity seleccionado
        tarea = getIntent().getParcelableExtra("detalle");
        // obtenemos el tema de la aplicación para trabajar con los iconos
        modoTema = this.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        // asignamos los valores correspondientes al tema manualmente
        setIconos();
        // asignamos listeners a las imágenes que contengan ficheros
        etDetDesc.setText(tarea.getDescripcion());
        if(tarea.getUriDoc() != null) imgDoc.setOnClickListener(this::onClickArchivo);
        if(tarea.getUriImg() != null) imgImg.setOnClickListener(this::onClickArchivo);
        if(tarea.getUriAud() != null) imgAud.setOnClickListener(this::onClickArchivo);
        if(tarea.getUriVid() != null) imgVid.setOnClickListener(this::onClickArchivo);

        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // método onClickArchivo que lanza el diálogo en función del tipo de archivo
    public void onClickArchivo(View view){

        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenuInflater().inflate(R.menu.menu_detalle, popupMenu.getMenu());

        // 5. Manejar las acciones del menú
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                String tipo;
                // documentos
                if(view.getId() == R.id.imgDoc) {
                    tipo = "doc";
                    if(item.getItemId() == R.id.action_abrir)
                        dialogoDocumento(Uri.parse(tarea.getUriDoc()));
                    else
                        mostrarDialogo(Uri.parse(tarea.getUriDoc()), tipo);
                // imágenes
                }else if(view.getId() == R.id.imgImg) {
                    tipo = "img";
                    if(item.getItemId() == R.id.action_abrir)
                        dialogoImagen(Uri.parse(tarea.getUriImg()));
                    else
                        mostrarDialogo(Uri.parse(tarea.getUriImg()), tipo);
                // audios
                }else if(view.getId() == R.id.imgAud) {
                    tipo = "aud";
                    if(item.getItemId() == R.id.action_abrir)
                        dialogoAudio(Uri.parse(tarea.getUriAud()));
                    else
                        mostrarDialogo(Uri.parse(tarea.getUriAud()), tipo);
                // vídeos
                }else if(view.getId() == R.id.imgVid) {
                    tipo = "vid";
                    if(item.getItemId() == R.id.action_abrir)
                        dialogoVideo(Uri.parse(tarea.getUriVid()));
                    else
                        mostrarDialogo(Uri.parse(tarea.getUriVid()), tipo);
                }
                return false;
            }
        });
        popupMenu.show();
    }

    private void dialogoDocumento(Uri uri) {
        //Creamos un intent implícito con la ACTION_VIEW
        Intent aDocumento = new Intent(Intent.ACTION_VIEW);

        // Obtenemos la URI del archivo utilizando FileProvider
        Uri contentUri = FileProvider.getUriForFile(
                this,
                getApplicationContext().getPackageName() + ".provider",
                new File(uri.getPath()));

        //Configuramos el intent
        aDocumento.setDataAndType(contentUri, "application/pdf");
        aDocumento.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);

        //Creamos otro intent Chooser (para seguir con la estética de los otros botones de "Detallar")
        Intent intent = Intent.createChooser(aDocumento, "Selector");
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.noEncontradoDoc, Toast.LENGTH_SHORT).show();
        }
    }

    private void dialogoVideo(Uri uri){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialogo_video, null);
        builder.setView(dialogView);

        VideoView contenedor = dialogView.findViewById(R.id.contenedor_video);
        Button cerrar = dialogView.findViewById(R.id.btnVideoCerrar);
        ProgressBar pbVideo = dialogView.findViewById(R.id.pbVideo);
        ImageButton reproducir = dialogView.findViewById(R.id.ibVidReproducir);
        ImageButton pausar = dialogView.findViewById(R.id.ibVidPausar);
        ImageButton parar = dialogView.findViewById(R.id.ibVidParar);
        Uri uriVid = uri;

        //Handler para comunicar con el hilo principal
        final Handler handler = new Handler(Looper.getMainLooper());
        //Executor para ejecutar en hilos secundarios
        Executor executor = Executors.newSingleThreadExecutor();
        //contenedor.setVideoURI(uriVid);
        contenedor.setVisibility(View.INVISIBLE);
        final AlertDialog dialog = builder.create();
        dialog.show();

        // funcionalidad del botón reproducir
        reproducir.setOnClickListener(v -> {
            contenedor.setVisibility(View.VISIBLE);
            contenedor.setVideoURI(uri);

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (contenedor.getDuration() > 0){
                        pbVideo.setMax(contenedor.getDuration());
                        contenedor.seekTo(0);
                        //En un hilo secundario reproducimos el video
                        executor.execute(()->{
                            if(!contenedor.isPlaying())
                                contenedor.start();
                        });
                    }
                }
            }, 300);
            // actualización del progressBar
            executor.execute(new Runnable() {
                @Override
                public void run() {

                    if (contenedor.isPlaying()) {
                        int currentPosition = contenedor.getCurrentPosition();
                        pbVideo.setProgress(currentPosition);
                    }
                    handler.postDelayed(this, 500);
                }
            });
        });

        pausar.setOnClickListener(v -> {
            if (contenedor.getDuration() > 0) {
                if (contenedor.isPlaying()) {
                    // pausamos la reproducción
                    contenedor.pause();
                } else {
                    // reanudamos la reproducción
                    contenedor.start();
                }
            }
        });

        parar.setOnClickListener(v -> {
            if (contenedor.getDuration() > 0) {
                // paramos la reproducción y reiniciamos los parámetros
                contenedor.stopPlayback();
                contenedor.setVideoURI(null);
                pbVideo.setProgress(0);
                contenedor.setVisibility(View.INVISIBLE);
            }
        });

        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
    }

    private void dialogoImagen(Uri uri){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialogo_imagen, null);
        builder.setView(dialogView);

        ImageView contenedor = dialogView.findViewById(R.id.contenedor_imagen);
        Button cerrar = dialogView.findViewById(R.id.btnImagenCerrar);

        int anchoContenedor = contenedor.getWidth();
        int altoContenedor = contenedor.getHeight();

        final Handler handler = new Handler(Looper.getMainLooper());
        Executor executor = Executors.newSingleThreadExecutor();
        final AlertDialog dialog = builder.create();
        dialog.show();

        executor.execute(()->{
            // obtenemos el tamaño de la imagen
            BitmapFactory.Options bmOptions = new BitmapFactory.Options();
            bmOptions.inJustDecodeBounds = true;
            // convertimos la Uri a una ruta de archivo
            String filePath = uri.getPath();
            BitmapFactory.decodeFile(filePath, bmOptions);

            int anchoFoto = bmOptions.outWidth;
            int altoFoto = bmOptions.outHeight;

            // Calculamos qué lado debe reducirse para que encaje en el contenedor
            int scaleFactor = 1;
            if ((anchoContenedor > 0) || (altoContenedor > 0)) {
                scaleFactor = Math.min(anchoFoto/anchoContenedor, altoFoto/altoContenedor);
            }
            // seteamos el bitmap para que encaje en el contenedor */
            bmOptions.inJustDecodeBounds = false;
            bmOptions.inSampleSize = scaleFactor;
            // secodificamos el archivo JPEG en Bitmap
            Bitmap bitmap = BitmapFactory.decodeFile(filePath, bmOptions);
            // asociamos el bitmap con el imageView en el hilo principal
            handler.post(()->{
                contenedor.setImageBitmap(bitmap);
                contenedor.setVisibility(View.VISIBLE);
            });
        });
        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
    }


    private void dialogoAudio(Uri uri){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialogo_audio, null);
        builder.setView(dialogView);

        final MediaPlayer[] mp = {MediaPlayer.create(this, uri)};
        ImageButton reproducir = dialogView.findViewById(R.id.ibReproducir);
        ImageButton pausar = dialogView.findViewById(R.id.ibPausar);
        ImageButton parar = dialogView.findViewById(R.id.ibParar);
        ProgressBar pbAudio = dialogView.findViewById(R.id.pbAudio);
        Button cerrar = dialogView.findViewById(R.id.btnAudioCerrar);

        pbAudio.setMax(mp[0].getDuration());
        final Handler handler = new Handler(Looper.getMainLooper());
        Executor executor = Executors.newSingleThreadExecutor();
        final AlertDialog dialog = builder.create();
        dialog.show();

        reproducir.setOnClickListener(v -> {
            if (mp[0] != null){
                // en un hilo secundario reproducimos el audio
                executor.execute(()->{
                    if(!mp[0].isPlaying()) {
                        mp[0].setLooping(false);
                        pbAudio.setProgress(0);
                        mp[0].start();
                    }
                });
                //en otro hilo secundario avanzamos el ProgressBar
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        if (mp[0] != null && mp[0].isPlaying()) {
                            int currentPosition = mp[0].getCurrentPosition();
                            pbAudio.setProgress(currentPosition);
                        }
                        handler.postDelayed(this, 500);
                    }
                });
            }else{
                Toast.makeText(
                        getApplicationContext(),
                        R.string.noGrabacion,
                        Toast.LENGTH_SHORT).show();
            }
        });

        pausar.setOnClickListener(v -> {
            if(mp[0] !=null && mp[0].getCurrentPosition() != 0){
                int posicion = mp[0].getCurrentPosition();;
                if(mp[0].isPlaying())
                    mp[0].pause();
                else {
                    mp[0].seekTo(posicion);
                    mp[0].start();
                }
            }
        });

        parar.setOnClickListener(v -> {
            if(mp[0] !=null){
                mp[0].stop();

                try {
                    mp[0].prepare();
                    mp[0].seekTo(0);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                pbAudio.setProgress(0);

            }
        });

        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mp[0].release();
                mp[0] = null;
                dialog.dismiss();
            }
        });
    }

    // método mostrarDialogo del FragmentoDos adaptado
    private void mostrarDialogo(Uri uri, String tipoArchivo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialogo_detalle, null);
        builder.setView(dialogView);

        // capturamos las vistas de los elementos
        ImageView imagen = dialogView.findViewById(R.id.imgFichero);
        TextView titulo = dialogView.findViewById(R.id.tvTituloFichero);
        EditText fecha = dialogView.findViewById(R.id.etFechaModificacion);
        EditText size = dialogView.findViewById(R.id.etSize);
        EditText almacenamiento = dialogView.findViewById(R.id.etAlmacenamiento);
        EditText uriFile = dialogView.findViewById(R.id.etUri);
        Button aceptar = dialogView.findViewById(R.id.btnDetalle);
        File archivo = new File(uri.getPath());

        // establecemos la imagen en función del tipo de archivo y del tema
        if (modoTema == Configuration.UI_MODE_NIGHT_NO) {
            if (tipoArchivo.equals("doc"))
                imagen.setImageDrawable(ContextCompat.getDrawable(
                        this, R.drawable.icono_doc_activo));
            else if (tipoArchivo.equals("img"))
                imagen.setImageDrawable(ContextCompat.getDrawable(
                        this, R.drawable.icono_img_activo));
            else if (tipoArchivo.equals("aud"))
                imagen.setImageDrawable(ContextCompat.getDrawable(
                        this, R.drawable.icono_aud_activo));
            else if (tipoArchivo.equals("vid"))
                imagen.setImageDrawable(ContextCompat.getDrawable(
                        this, R.drawable.icono_vid_activo));
        }else {
            if (tipoArchivo.equals("doc"))
                imagen.setImageDrawable(ContextCompat.getDrawable(
                        this, R.drawable.icono_doc_dark_activo));
            else if (tipoArchivo.equals("img"))
                imagen.setImageDrawable(ContextCompat.getDrawable(
                        this, R.drawable.icono_img_dark_activo));
            else if (tipoArchivo.equals("aud"))
                imagen.setImageDrawable(ContextCompat.getDrawable(
                        this, R.drawable.icono_aud_dark_activo));
            else if (tipoArchivo.equals("vid"))
                imagen.setImageDrawable(ContextCompat.getDrawable(
                        this, R.drawable.icono_vid_dark_activo));
        }
        // asignamos los valores a los EditText
        uriFile.setText(uri.getPath());
        titulo.setText(archivo.getName());
        fecha.setText(getModificacion(this, archivo));
        size.setText(getSize(this, archivo));
        almacenamiento.setText(isInterno(this, archivo) ?
                R.string.txtInterno : R.string.txtSD);

        // lanzamos el Dialog
        final AlertDialog dialog = builder.create();
        dialog.show();

        // asignamos un evento al botón Aceptar que cierra el Dialog
        aceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
    }

    // método que devuelve la fecha de modificación en formato String
    private String getModificacion(Context contexto, File archivo) {
        if (archivo.exists()) {
            long lastModified = archivo.lastModified();
            Date date = new Date(lastModified);
            SimpleDateFormat dateFormat = new SimpleDateFormat(
                    "dd/MM/yyyy", Locale.getDefault());
            return dateFormat.format(date);
        } else {
            return "Archivo no encontrado";
        }
    }

    // método que devuelve el tamaño del archivo en formato String
    public static String getSize(Context contexto, File archivo) {
        if (archivo.exists()) {
            long fileSizeInBytes = archivo.length();
            double fileSizeInMB = (double)fileSizeInBytes / (1024 * 1024);
            DecimalFormat decimalFormat = new DecimalFormat("0.00");
            return decimalFormat.format(fileSizeInMB) + " MB";
        } else {
            return "Archivo no encontrado";
        }
    }

    // método que devuelve true si el almacenamiento es interno y false si es SD
    public static boolean isInterno(Context contexto, File archivo) {
        if (archivo.exists()) {
            String path = archivo.getAbsolutePath();
            String interno = contexto.getFilesDir().getAbsolutePath();
            String externo = Environment.getExternalStorageDirectory().
                    getAbsolutePath();
            // verificamos si la ruta contiene la ruta del almacenamiento interno o externo
            return path.startsWith(interno) || path.startsWith(externo);
        }
        return false;
    }

    private void setIconos(){
        if (modoTema == Configuration.UI_MODE_NIGHT_YES) {
            if (tarea.getUriDoc() != null)
                imgDoc.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_doc_dark_activo));
            else imgDoc.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_doc_dark));
            if (tarea.getUriImg() != null)
                imgImg.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_img_dark_activo));
            else imgImg.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_img_dark));
            if (tarea.getUriAud() != null)
                imgAud.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_aud_dark_activo));
            else imgAud.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_aud_dark));
            if (tarea.getUriVid() != null)
                imgVid.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_vid_dark_activo));
            else imgVid.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_vid_dark));
        }else {
            if (tarea.getUriDoc() != null)
                imgDoc.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_doc_activo));
            if (tarea.getUriImg() != null)
                imgImg.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_img_activo));
            if (tarea.getUriAud() != null)
                imgAud.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_aud_activo));
            if (tarea.getUriVid() != null)
                imgVid.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.icono_vid_activo));
        }
    }
}