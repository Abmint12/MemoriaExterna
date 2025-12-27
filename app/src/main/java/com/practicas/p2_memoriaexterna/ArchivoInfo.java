package com.practicas.p2_memoriaexterna;

import java.io.File;

public class ArchivoInfo {
    String nombre, tamaño, fecha;
    File archivo;

    public ArchivoInfo(String nombre, String tamaño, String fecha, File archivo) {
        this.nombre = nombre;
        this.tamaño = tamaño;
        this.fecha = fecha;
        this.archivo = archivo;
    }
}