package com.example.vente_tu_inmueble;

import android.content.Context;

import java.util.List;

/**
 * Repositorio de Inmuebles (patrón Singleton). Los datos ahora se guardan en SQLite
 * (BaseDatosApp), la misma base de datos que usa el módulo de financiamiento, así un
 * préstamo puede quedar vinculado a un inmueble real y los datos no se pierden al cerrar la app.
 */
public class InmuebleRepositorio {

    private static InmuebleRepositorio instancia;

    private final BaseDatosApp baseDatos;

    private InmuebleRepositorio(Context context) {
        baseDatos = new BaseDatosApp(context.getApplicationContext());
    }

    public static synchronized InmuebleRepositorio getInstancia(Context context) {
        if (instancia == null) {
            instancia = new InmuebleRepositorio(context);
        }
        return instancia;
    }

    /** Create: guarda el inmueble y le asigna el id generado por SQLite. */
    public Inmueble agregar(Inmueble inmueble) {
        long id = baseDatos.insertarInmueble(inmueble.getTitulo(), inmueble.getPrecio(),
                inmueble.getUbicacion(), inmueble.getDescripcion());
        inmueble.setId((int) id);
        return inmueble;
    }

    /** Read: devuelve todos los inmuebles (consulta nueva cada vez). */
    public List<Inmueble> obtenerTodos() {
        return baseDatos.listarInmuebles();
    }

    /** Read: busca un inmueble por su id. */
    public Inmueble obtenerPorId(int id) {
        return baseDatos.obtenerInmueblePorId(id);
    }

    /** Update: actualiza un inmueble existente localizándolo por id. */
    public boolean actualizar(Inmueble inmueble) {
        return baseDatos.actualizarInmueble(inmueble);
    }

    /** Delete: elimina un inmueble por id. */
    public boolean eliminar(int id) {
        return baseDatos.eliminarInmueble(id);
    }
}
