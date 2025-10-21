package com.example.TrassTarea.fragmentos;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import com.example.TrassTarea.R;
import com.example.TrassTarea.entidades.TareaEntity;
import com.example.TrassTarea.modelo.TareaViewModel;
import com.example.TrassTarea.actividades.EditarTareaActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;



public class FragmentoDos extends Fragment {

    private TareaViewModel tareaViewModel;
    private EditText etDescripcion;
    private Button btVolver, btGuardar;
    private OnTareaGuardarListener tareaGuardarListener;
    private TextView txtDocumento, txtImagen, txtAudio, txtVideo,
    txtNombreDoc, txtNombreImg, txtNombreAud, txtNombreVid;
    private ActivityResultLauncher<String> lanzadorArchivo;
    private ActivityResultLauncher<Intent> lanzadorMedio;
    private SharedPreferences sharedPreferences;
    private String[] nombreArchivo;
    HashMap<String, Uri> mapaArchivos = new HashMap<>();
    private String tipo;
    private String uriDoc, uriImg, uriAud, uriVid;
    ArrayList<File> listEliminados;

    public FragmentoDos() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // obtenemos las instancias TareaViewModel para poder trabajar con los datos guardados
        tareaViewModel = new ViewModelProvider(requireActivity()).get(TareaViewModel.class);
        // código correspondiente a los archivos
        nombreArchivo = new String[]{""};

        // lanzamos el selector de archivos
        lanzadorMedio = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        Uri uri = o.getData() != null ? o.getData().getData() : null;
                            // en caso de que la actividad de la cámara devuelva
                            // la imagen como un extra en el intent la guardamos como un
                            // archivo temporal
                        if(tipo.contains("image")&& uri == null) {
                            Bitmap imagenCapturada = (Bitmap) o.getData().getExtras().get("data");
                            uri = guardarTemporal(imagenCapturada);
                        }
                        if (uri != null) {
                            mapaArchivos.put(tipo, uri);
                            tareaViewModel.setTipoArchivo(tipo);
                            tareaViewModel.setHashArchivos(mapaArchivos);
                            getActivity().recreate();
                        }else
                            Toast.makeText(getContext(), "No se seleccionó ningún archivo", Toast.LENGTH_SHORT).show();

                    }
                }
        );

        // cargamos los parámetros de los archivos. Lo hacemos aquí para poder asignar el color
        // del texto al cargar la vista
        tipo = tareaViewModel.getTipoArchivo().getValue();

        if(tareaViewModel.getHashArchivos().getValue() != null)
            mapaArchivos = tareaViewModel.getHashArchivos().getValue();
        else
            mapaArchivos = new HashMap<>();

        // obtenemos las uri de la viewmodel
        uriDoc = tareaViewModel.getUriDoc();
        uriImg = tareaViewModel.getUriImg();
        uriAud = tareaViewModel.getUriAud();
        uriVid = tareaViewModel.getUriVid();
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        // inflamos la vista
        View fragmento2 = inflater.inflate(R.layout.fragmento_dos, container, false);

        // guardamos la referencia a los elementos de la vista en nuestros objetos
        etDescripcion = fragmento2.findViewById(R.id.etDescripcion);
        btVolver = fragmento2.findViewById(R.id.btVolver);
        btGuardar = fragmento2.findViewById(R.id.btGuardar);
        // elementos para el archivo
        txtDocumento = fragmento2.findViewById(R.id.txtDocumento);
        txtAudio = fragmento2.findViewById(R.id.txtAudio);
        txtVideo = fragmento2.findViewById(R.id.txtVideo);
        txtImagen = fragmento2.findViewById(R.id.txtImagen);

        // cargamos el dato si está guardado en nuestro ViewModel
        etDescripcion.setText(tareaViewModel.getDescripcion().getValue());

        // cargamos la lista de archivos a eliminar
        if(tareaViewModel.getListEliminados() == null)
            listEliminados = new ArrayList<>();
        else
            listEliminados = tareaViewModel.getListEliminados();

        // ejecutamos los métodos correspondientes al evento clic de cada botón
        btVolver.setOnClickListener(this::onClickVolver);
        btGuardar.setOnClickListener(this::onClickGuardar);

        // se añaden los listener para cargar los archivos
        txtDocumento.setOnClickListener(this::onClickArchivo);
        txtImagen.setOnClickListener(this::onClickArchivo);
        txtAudio.setOnClickListener(this::onClickArchivo);
        txtVideo.setOnClickListener(this::onClickArchivo);

        // comprobamos si hay archivos para establecer el color del icono

        int modoTema = getContext().getResources().
                getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        if (modoTema == Configuration.UI_MODE_NIGHT_YES) {
            if (mapaArchivos.containsKey("application/*") || uriDoc != null)
                cambiarColores(txtDocumento, R.drawable.icono_documento, R.color.texto_contraste);
            else cambiarColores(txtDocumento, R.drawable.icono_documento, R.color.white);
            if (mapaArchivos.containsKey("image/*") || uriImg != null)
                cambiarColores(txtImagen, R.drawable.icono_imagen, R.color.texto_contraste);
            else cambiarColores(txtImagen, R.drawable.icono_documento, R.color.white);
            if (mapaArchivos.containsKey("audio/*") || uriAud != null)
                cambiarColores(txtAudio, R.drawable.icono_audio, R.color.texto_contraste);
            else cambiarColores(txtAudio, R.drawable.icono_documento, R.color.white);
            if (mapaArchivos.containsKey("video/*") | uriVid != null)
                cambiarColores(txtVideo, R.drawable.icono_video, R.color.texto_contraste);
            else cambiarColores(txtVideo, R.drawable.icono_documento, R.color.white);
        }else {
            if (mapaArchivos.containsKey("application/*") || uriDoc != null)
                cambiarColores(txtDocumento, R.drawable.icono_documento, R.color.btColor);
            if (mapaArchivos.containsKey("image/*") || uriImg != null)
                cambiarColores(txtImagen, R.drawable.icono_imagen, R.color.btColor);
            if (mapaArchivos.containsKey("audio/*") || uriAud != null)
                cambiarColores(txtAudio, R.drawable.icono_audio, R.color.btColor);
            if (mapaArchivos.containsKey("video/*") | uriVid != null)
                cambiarColores(txtVideo, R.drawable.icono_video, R.color.btColor);
        }
        // devolvemos nuestra vista
        return fragmento2;
    }

    // método que controla la acción del botón Volver
    public void onClickVolver(View view){
        // guardamos el contenido de la descripción en el ViewModel
        tareaViewModel.setDescripcion(etDescripcion.getText().toString());
        // guardamos los parámetros de los archivos
        tareaViewModel.setTipoArchivo(tipo);
        tareaViewModel.setHashArchivos(mapaArchivos);

        // guardamos las uri en la viewmodel
        tareaViewModel.setUriDoc(uriDoc);
        tareaViewModel.setUriImg(uriImg);
        tareaViewModel.setUriAud(uriAud);
        tareaViewModel.setUriVid(uriVid);

        // cargamos el fragmento 1 en el mismo contenedor
        FragmentoUno fragmentoUno = new FragmentoUno();
        FragmentTransaction ft = getParentFragmentManager().beginTransaction();
        if (getActivity() instanceof EditarTareaActivity)
            ft.replace(R.id.loEditFragmento, fragmentoUno);
        else ft.replace(R.id.loFragmento, fragmentoUno);
        ft.commit();
    }

    // método para referenciar a la interfaz implementada en CrearTareaActivity
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            tareaGuardarListener = (OnTareaGuardarListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString() + " "+getResources().getString(R.string.excNoImplementado));
        }
    }

    // método que controla la acción del botón Guardar
    public void onClickGuardar(View view){
        // guardamos la descripción y nuestra ID en el ViewModel porque es de donde cogemos los datos
        tareaViewModel.setDescripcion(etDescripcion.getText().toString());
        tareaViewModel.setHashArchivos(mapaArchivos);
        String mensaje = comprobarDatos();

        // si todos los valores están completos creamos el objeto y llamamos al listener
        if(mensaje.isEmpty()) {
            // guardamos los datos del ViewModel en un nuevo objeto Tarea
            TareaEntity tarea = new TareaEntity(
                    tareaViewModel.getTitulo().getValue(),
                    tareaViewModel.getDescripcion().getValue(),
                    tareaViewModel.getProgreso() * 25,
                    LocalDate.parse(
                            tareaViewModel.getFechaCreacion().getValue().replaceAll("\\s", ""),
                            DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    LocalDate.parse(
                            tareaViewModel.getFechaObjetivo().getValue().replaceAll("\\s", ""),
                            DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    tareaViewModel.getPrioritaria());

            // guardamos todos los ficheros que haya en nuestro mapa
            for (HashMap.Entry<String, Uri> mapa : tareaViewModel.getHashArchivos().getValue().entrySet()) {

                // guardamos los URI como texto en nuestro objeto TareaEntity
                // y aprovechamos el método procesarArchivo para ir creando los archivos
                if(mapa.getKey().contains("application")) {
                    uriDoc = procesarArchivo(mapa.getKey(), mapa.getValue());
                    tarea.setUriDoc(uriDoc);
                }
                if(mapa.getKey().contains("image")) {
                    uriImg = procesarArchivo(mapa.getKey(), mapa.getValue());
                    tarea.setUriImg(uriImg);
                }
                if(mapa.getKey().contains("audio")) {
                    uriAud = procesarArchivo(mapa.getKey(), mapa.getValue());
                    tarea.setUriAud(uriAud);
                }
                if(mapa.getKey().contains("video")){
                    uriVid = procesarArchivo(mapa.getKey(), mapa.getValue());
                    tarea.setUriVid(uriVid);
                }
                // establecemos los valores de las uris en nuestra ViewModel
                tareaViewModel.setUriDoc(uriDoc);
                tareaViewModel.setUriImg(uriImg);
                tareaViewModel.setUriAud(uriAud);
                tareaViewModel.setUriVid(uriVid);
            }

            //  eliminamos todos los archivos de nuestra lista de archivos a eliminar
            if(listEliminados.size() > 0) {
                for (File archivo : listEliminados) {
                    if (archivo.exists())
                        archivo.delete();
                }
                tareaViewModel.setListEliminados(new ArrayList<>());
            }

            // si la actividad es EditarTareaActivity recuperamos el ID guardado en el ViewModel
            if (getActivity() instanceof EditarTareaActivity)
                tarea.setId((int) tareaViewModel.getId());
            tareaGuardarListener.onTareaGuardada(tarea);
            mensaje = getResources().getString(R.string.msgGuardadoCorrecto);
            getActivity().finish();
        }

        // mostramos un mensaje indicando el resultado
        Context contexto = getContext();
        if(contexto != null)
            Toast.makeText(contexto, mensaje, Toast.LENGTH_SHORT).show();
    }

    // guardamos los datos en el ViewModel al girar el dispositivo
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (etDescripcion != null)
            tareaViewModel.setDescripcion(etDescripcion.getText().toString());
        tareaViewModel.setTipoArchivo(tipo);
        tareaViewModel.setHashArchivos(mapaArchivos);
        tareaViewModel.setUriDoc(uriDoc);
        tareaViewModel.setUriImg(uriImg);
        tareaViewModel.setUriAud(uriAud);
        tareaViewModel.setUriVid(uriVid);
        tareaViewModel.setListEliminados(listEliminados);
    }

    // método para comprobar los datos antes de crear el objeto Tarea
    public String comprobarDatos(){
        String mensaje = "";
        if(tareaViewModel.getFechaObjetivo() != null){

        }
        // comprobamos si el título es null o es una cadena vacía
        if(tareaViewModel.getTitulo().getValue() == null
                || tareaViewModel.getTitulo().getValue().equals("")) {
            mensaje = getResources().getString(R.string.msgFaltaTitulo);

        /* no se comprueba la fecha de creación porque se ha modificado
           el código para poner por defecto la fecha actual, por lo que no puede estar vacío,
           comprobamos entonces la fecha objetivo   */
        }else if(tareaViewModel.getFechaObjetivo().getValue() == null
                || tareaViewModel.getFechaObjetivo().getValue().equals("dd/mm/aaaa"))
            mensaje = getResources().getString(R.string.msgFaltaFechaObjetivo);
            // comprobamos si la descripción es null o es una cadena vacía
        else if(tareaViewModel.getDescripcion().getValue() == null
                || tareaViewModel.getDescripcion().getValue().equals(""))
            mensaje = getResources().getString(R.string.msgFaltaDescripcion);
        // lo incluimos al final para asegurarnos de que la fecha objetivo tiene un valor

        else if(LocalDate.parse(tareaViewModel.getFechaCreacion().getValue().replaceAll("\\s", ""),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")).isAfter(LocalDate.parse(
                        tareaViewModel.getFechaObjetivo().getValue().replaceAll("\\s", ""),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy"))))

                    mensaje = getResources().getString(R.string.msgFechaInvalida);
        return mensaje;
    }

    // método para subir archivos al pulsar sobre un TextView
    public void onClickArchivo(View view){
        // en función del elemento que lance el evento
        // establecemos el tipo de archivo
        tipo = "*/*";
        boolean vacio = false;
        if(view.getId() == R.id.txtDocumento) {
            tipo = "application/*";
            // comprobamos si el mapa de archivos cargados contiene la key
            // si no la contiene comprobamos si la uri correspondiente tiene valor
            // para cargar el diálogo del archivo
            if(mapaArchivos.containsKey(tipo))
                mostrarDialogo(mapaArchivos.get(tipo), tipo);
            else if(uriDoc != null)
                mostrarDialogo(Uri.parse(uriDoc), tipo);
            else vacio = true;

        }else if(view.getId() == R.id.txtImagen){
            tipo = "image/*";
            if(mapaArchivos.containsKey(tipo))
                mostrarDialogo(mapaArchivos.get(tipo), tipo);
            else if(uriImg != null)
                mostrarDialogo(Uri.parse(uriImg), tipo);
            else vacio = true;

        }else if(view.getId() == R.id.txtAudio){
            tipo = "audio/*";
            if(mapaArchivos.containsKey(tipo))
                mostrarDialogo(mapaArchivos.get(tipo), tipo);
            else if(uriAud != null)
                mostrarDialogo(Uri.parse(uriAud), tipo);
            else vacio = true;

        }else if(view.getId() == R.id.txtVideo){
            tipo = "video/*";
            if(mapaArchivos.containsKey(tipo))
                mostrarDialogo(mapaArchivos.get(tipo), tipo);
            else if(uriVid != null)
                mostrarDialogo(Uri.parse(uriVid), tipo);
            else vacio = true;
        }
        // si no hay valores lanzamos el selector de archivos
        if(vacio){
            seleccionarMedia();
        }
    }

    // método que procesa un archivo pasado por parámetro
    private String procesarArchivo(String tipoArchivo, Uri fileUri) {
        Context contexto = getContext();
        ContentResolver contentResolver = contexto.getContentResolver();
        // obtenemos el valor de las SharedPreferences
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(contexto);
        boolean usarSD = sharedPreferences.getBoolean("sd", false);
        InputStream inputStream = null;
        OutputStream outputStream = null;
        String nombreArchivo = "";
        try {
            inputStream = contentResolver.openInputStream(fileUri);
            nombreArchivo = getNombreArchivo(fileUri);
            File archivo = null;

            if (!usarSD) {
                // Guardar en la memoria interna
                Uri uri = Uri.parse(contexto.getFilesDir() + "/" + nombreArchivo);
                archivo = new File(uri.getPath());
                // comprobamos su existencia para guardar una copia
                archivo = comprobarExistencia(archivo);
                outputStream = new FileOutputStream(archivo);
                nombreArchivo = Uri.fromFile(archivo).toString();

            } else {
                // Guardar en la tarjeta SD
                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                        && Environment.MEDIA_MOUNTED.
                            equals(Environment.getExternalStorageState())) {
                    String directorio = Environment.DIRECTORY_DOWNLOADS;
                    if(tipoArchivo.contains("application"))
                        directorio = Environment.DIRECTORY_DOCUMENTS;
                    else if(tipoArchivo.contains("image"))
                        directorio = Environment.DIRECTORY_PICTURES;
                    else if(tipoArchivo.contains("audio"))
                        directorio = Environment.DIRECTORY_MUSIC;
                    else if(tipoArchivo.contains("video"))
                        directorio = Environment.DIRECTORY_MOVIES;
                    // comprobamos si el directorio existe, si no es así lo creamos
                    File sdCard = Environment.getExternalStoragePublicDirectory(directorio);
                    comprobarDirectorio(sdCard);
                    Uri uri = Uri.parse(sdCard + "/" + nombreArchivo);
                    archivo = new File(uri.getPath());
                    // comprobamos si existe el archivo y guardamos una versión
                    archivo = comprobarExistencia(archivo);
                    outputStream = new FileOutputStream(archivo);
                }else
                    Toast.makeText(contexto, "No se ha podido acceder a la tarjeta SD", Toast.LENGTH_SHORT).show();
                nombreArchivo = Uri.fromFile(archivo).toString();
            }
            // utilizamos un buffer para ir leyendo del inputStream
            // y grabando en el outputStream
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (inputStream != null)
                    inputStream.close();
                if (outputStream != null)
                    outputStream.close();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return nombreArchivo;
    }

    // método para obtener el nombre del archivo de una uri
    @SuppressLint("Range")
    private String getNombreArchivo(Uri uri) {
        if(uri.toString().startsWith("file:"))
            return new File(uri.getPath()).getName();
        else {
            String nombre = null;
            try (Cursor cursor = getContext().getContentResolver().query(
                    uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    nombre = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return nombre;
        }
    }

    // método que crea un directorio si no existe
    private void comprobarDirectorio(File directorio) {
        if (!directorio.exists()) {
            directorio.mkdirs();
        }
    }

    // método que comprueba y renombra un archivo en caso de que exista
    private File comprobarExistencia(File archivo) {
        String nombreArchivo = archivo.getName();
        String directorio = archivo.getParent();
        if (archivo.exists()) {
            // si el archivo ya existe se crea una copia añadiendo un número
            int copia = 1;
            String nombre = nombreArchivo.substring(0, nombreArchivo.lastIndexOf('.'));
            String extension = nombreArchivo.substring(nombreArchivo.lastIndexOf('.'));
            String nuevoNombre;
            // buscamos un nombre de archivo único
            do {
                nuevoNombre = nombre + "_" + copia + extension;
                archivo = new File(directorio, nuevoNombre);
                copia++;
            } while (archivo.exists());
        }
        return archivo;
    }

    private void mostrarDialogo(Uri uri, String tipoArchivo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialogo_archivos, null);
        builder.setView(dialogView);
        TextView txtNombreArchivo = dialogView.findViewById(R.id.txtNombreArchivo);
        txtNombreArchivo.setText(getNombreArchivo(uri));
        TextView txtArchivo;
        int icono;

        Button cancelar = dialogView.findViewById(R.id.btnArchivoCancelar);
        Button cambiar = dialogView.findViewById(R.id.btnArchivoCambiar);
        Button eliminar = dialogView.findViewById(R.id.btnArchivoEliminar);

        if(tipoArchivo.contains("application")) {
            txtArchivo = getView().findViewById(R.id.txtDocumento);
            icono = R.drawable.icono_documento;
        }else if(tipoArchivo.contains("image")){
            txtArchivo = getView().findViewById(R.id.txtImagen);
            icono = R.drawable.icono_imagen;
        }else if(tipoArchivo.contains("audio")){
            txtArchivo = getView().findViewById(R.id.txtAudio);
            icono = R.drawable.icono_audio;
        }else{
            txtArchivo = getView().findViewById(R.id.txtVideo);
            icono = R.drawable.icono_video;

        }
        final AlertDialog dialog = builder.create();
        dialog.show();
        // listener del botón Cancelar
        cancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        // listener del botón Modificar
        cambiar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listEliminados.add(new File(uri.getPath()));
                tareaViewModel.setListEliminados(listEliminados);
                seleccionarMedia();
                dialog.dismiss();
            }
        });
        // listener del botón Eliminar
        eliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                File archivo = new File(uri.getPath());
                if(archivo.exists()) {
                    if(tipoArchivo.contains("application"))
                        uriDoc = null;
                    else if(tipoArchivo.contains("image"))
                        uriImg = null;
                    else if(tipoArchivo.contains("audio"))
                        uriAud = null;
                    else if(tipoArchivo.contains("video"))
                        uriVid = null;
                    listEliminados.add(archivo);
                }
                tareaViewModel.setListEliminados(listEliminados);
                tipo = "*/*";
                if(mapaArchivos.containsKey(tipoArchivo))
                    mapaArchivos.remove(tipoArchivo);
                int modoTema = getContext().getResources().
                        getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK;
                if (modoTema == Configuration.UI_MODE_NIGHT_YES) {
                    cambiarColores(txtArchivo,icono, R.color.white);
                } else if (modoTema == Configuration.UI_MODE_NIGHT_NO) {
                    cambiarColores(txtArchivo,icono, R.color.black);
                }
                dialog.dismiss();
            }
        });
    }

    // método genérico para abrir el selector de medios
    private void seleccionarMedia() {
        Intent aMedio = new Intent(Intent.ACTION_GET_CONTENT);
        aMedio.setType(tipo);
        Intent aMedioAux = null;
        if(tipo.contains("audio"))
            aMedioAux = new Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION);
        else if(tipo.contains("video"))
            aMedioAux = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        else if(tipo.contains("image"))
            aMedioAux = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        Intent chooser = new Intent(Intent.ACTION_CHOOSER);
        chooser.putExtra(Intent.EXTRA_TITLE, R.string.selectMedia);
        chooser.putExtra(Intent.EXTRA_INTENT, aMedio);
        if(aMedioAux != null) {
            Intent[] intentarray = {aMedioAux};
            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, intentarray);
        }
        lanzadorMedio.launch(chooser);
    }

    // Guardar imagen en un archivo temporal
    private Uri guardarTemporal(Bitmap imagen) {
        // se un archivo temporal en el directorio
        // de archivos temporales del sistema
        File archivoImagen = null;
        try {
            archivoImagen = File.createTempFile(
                    "tmp",
                    ".jpg",
                    getContext().getCacheDir());
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (archivoImagen != null) {
            try {
                FileOutputStream fos = new FileOutputStream(archivoImagen);
                imagen.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                fos.flush();
                fos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            // devolvemos la URI del archivo de imagen
            return Uri.fromFile(archivoImagen);
        } else {
            return null;
        }
    }

    private void cambiarColores(TextView texto, int recursoIcono, int color){
        texto.setTextColor(getResources().getColor(color));
        Drawable icono = ContextCompat.getDrawable(getContext(), recursoIcono);
        icono.setColorFilter(ContextCompat.getColor(getContext(), color),
                PorterDuff.Mode.SRC_IN);
        texto.setCompoundDrawablesWithIntrinsicBounds(null, icono, null, null);
    }

// interfaz para comunicar el FragmentoDos con CrearTareaActivity
    public interface OnTareaGuardarListener {
        void onTareaGuardada(TareaEntity tarea);
    }
}
