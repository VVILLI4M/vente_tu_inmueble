package com.example.vente_tu_inmueble;

import java.io.Serializable;

/**
 * Modelo de datos que representa un inmueble publicado en la app.
 * Implementa Serializable para poder viajar entre Fragments dentro de un Bundle.
 */
public class Inmueble implements Serializable {

    private int id;
    private String titulo;
    private double precio;
    private String ubicacion;
    private String descripcion;

    public Inmueble(int id, String titulo, double precio, String ubicacion, String descripcion) {
        this.id = id;
        this.titulo = titulo;
        this.precio = precio;
        this.ubicacion = ubicacion;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return "Inmueble{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", precio=" + precio +
                ", ubicacion='" + ubicacion + '\'' +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
