
package com.practicas.p2_memoriaexterna;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etNombreArchivo, etContenido;
    private TextView tvRuta;
    private RecyclerView recyclerArchivos;
    private ArchivoAdapter adapter;

    private File directorioApp; // /Android/data/com.practicas.memoriaexterna/files/

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupDirectorio();
        setupButtons();
        refrescarListaArchivos();
    }

    private void initViews() {
        etNombreArchivo = findViewById(R.id.etNombreArchivo);
        etContenido = findViewById(R.id.etContenido);
        tvRuta = findViewById(R.id.tvRuta);
        recyclerArchivos = findViewById(R.id.recyclerArchivos);

        recyclerArchivos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ArchivoAdapter();
        recyclerArchivos.setAdapter(adapter);

        // Listener del adaptador
        adapter.setOnItemClickListener(new ArchivoAdapter.OnItemClickListener() {
            @Override
            public void onLeer(File archivo) {
                leerArchivo(archivo);
            }

            @Override
            public void onBorrar(File archivo) {
                borrarArchivo(archivo);
            }
        });
    }

    private void setupDirectorio() {
        directorioApp = getExternalFilesDir(null);
        if (directorioApp != null) {
            tvRuta.setText(getString(R.string.titulo_ruta_archivo) + directorioApp.getAbsolutePath());
        }
    }

    private void setupButtons() {
        findViewById(R.id.btnGuardar).setOnClickListener(v -> guardarArchivo());
        findViewById(R.id.btnLeer).setOnClickListener(v -> leerArchivoPorNombre());
        findViewById(R.id.btnBorrar).setOnClickListener(v -> borrarArchivoPorNombre());

        findViewById(R.id.btnCrearVarios).setOnClickListener(v -> crearVariosArchivos());
        findViewById(R.id.btnCrearCarpeta).setOnClickListener(v -> crearCarpetaPersonalizada());
    }

    // ==================== ACTIVIDAD 1 ====================
    private void guardarArchivo() {
        String nombre = etNombreArchivo.getText().toString().trim();
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Escribe un nombre de archivo", Toast.LENGTH_SHORT).show();
            return;
        }

        File archivo = new File(directorioApp, nombre);
        String contenido = etContenido.getText().toString();

        try (FileOutputStream fos = new FileOutputStream(archivo)) {
            fos.write(contenido.getBytes());
            Toast.makeText(this, "Guardado: " + nombre, Toast.LENGTH_SHORT).show();
            refrescarListaArchivos();
        } catch (Exception e) {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void leerArchivoPorNombre() {
        String nombre = etNombreArchivo.getText().toString().trim();
        if (nombre.isEmpty()) return;
        leerArchivo(new File(directorioApp, nombre));
    }

    private void borrarArchivoPorNombre() {
        String nombre = etNombreArchivo.getText().toString().trim();
        if (nombre.isEmpty()) return;
        borrarArchivo(new File(directorioApp, nombre));
    }

    // ==================== ACTIVIDAD 2 ====================
    private void crearVariosArchivos() {
        String[] nombres = {"notas.txt", "datos.txt", "config.json"};
        String[] contenidos = {
                "Esta es mi nota importante del día",
                "usuario=admin\nnivel=10\npuntos=999",
                "{\"tema\":\"oscuro\",\"idioma\":\"es\",\"notificaciones\":true}"
        };

        for (int i = 0; i < nombres.length; i++) {
            File archivo = new File(directorioApp, nombres[i]);
            try (FileOutputStream fos = new FileOutputStream(archivo)) {
                fos.write(contenidos[i].getBytes());
            } catch (Exception ignored) {}
        }
        Toast.makeText(this, getString(R.string.archivos_creados), Toast.LENGTH_SHORT).show();
        refrescarListaArchivos();
    }

    // ==================== ACTIVIDAD 3 ====================
    private void crearCarpetaPersonalizada() {
        File carpeta = new File(directorioApp, "MisReportes");
        if (!carpeta.exists()) carpeta.mkdirs();

        File archivo = new File(carpeta, "reporte.txt");
        String texto = "Reporte generado el: " + new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        try (FileOutputStream fos = new FileOutputStream(archivo)) {
            fos.write(texto.getBytes());
            Toast.makeText(this, getString(R.string.carpeta_creada), Toast.LENGTH_SHORT).show();
            refrescarListaArchivos();
        } catch (Exception e) {
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
        }
    }

    // ==================== ACTIVIDAD 4 ====================
    private void refrescarListaArchivos() {
        List<ArchivoInfo> lista = new ArrayList<>();
        if (directorioApp != null && directorioApp.exists()) {
            File[] archivos = directorioApp.listFiles();
            if (archivos != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                for (File f : archivos) {
                    if (f.isFile()) {
                        lista.add(new ArchivoInfo(
                                f.getName(),
                                f.length() / 1024 + " KB",
                                sdf.format(new Date(f.lastModified())),
                                f
                        ));
                    }
                }
            }
        }
        adapter.setArchivos(lista);
    }

    private void leerArchivo(File archivo) {
        if (!archivo.exists()) {
            Toast.makeText(this, getString(R.string.archivo_no_existe), Toast.LENGTH_SHORT).show();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            StringBuilder sb = new StringBuilder();
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea).append("\n");
            }
            etContenido.setText(sb.toString());
            etNombreArchivo.setText(archivo.getName());
            Toast.makeText(this, "Leído: " + archivo.getName(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error al leer", Toast.LENGTH_SHORT).show();
        }
    }

    private void borrarArchivo(File archivo) {
        if (archivo.exists() && archivo.delete()) {
            Toast.makeText(this, getString(R.string.archivo_borrado), Toast.LENGTH_SHORT).show();
            refrescarListaArchivos();
        } else {
            Toast.makeText(this, "No se pudo borrar", Toast.LENGTH_SHORT).show();
        }
    }
}