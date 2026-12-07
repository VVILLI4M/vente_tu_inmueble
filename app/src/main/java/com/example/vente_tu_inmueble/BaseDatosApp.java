package com.example.vente_tu_inmueble;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BaseDatosApp extends SQLiteOpenHelper {

    public BaseDatosApp(@Nullable Context context) {
        super(context, "VenteTuInmueble.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE inmuebles(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titulo TEXT, " +
                "precio REAL, " +
                "ubicacion TEXT, " +
                "descripcion TEXT, " +
                "created_at TEXT, " +
                "updated_at TEXT)");

        db.execSQL("CREATE TABLE clientes(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT, " +
                "apellido TEXT, " +
                "ci TEXT UNIQUE, " +
                "email TEXT, " +
                "telefono TEXT, " +
                "direccion TEXT, " +
                "created_at TEXT, " +
                "updated_at TEXT)");

        db.execSQL("CREATE TABLE tipos_prestamo(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT, " +
                "interes REAL, " +
                "plazo INTEGER, " +
                "descripcion TEXT, " +
                "created_at TEXT, " +
                "updated_at TEXT)");

        db.execSQL("CREATE TABLE prestamos(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "cliente_id INTEGER, " +
                "tipo_prestamo_id INTEGER, " +
                "inmueble_id INTEGER, " +
                "monto REAL, " +
                "fecha TEXT, " +
                "estado TEXT, " +
                "created_at TEXT, " +
                "updated_at TEXT, " +
                "FOREIGN KEY(cliente_id) REFERENCES clientes(id), " +
                "FOREIGN KEY(tipo_prestamo_id) REFERENCES tipos_prestamo(id), " +
                "FOREIGN KEY(inmueble_id) REFERENCES inmuebles(id))");

        db.execSQL("CREATE TABLE cuotas(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "prestamo_id INTEGER, " +
                "numero INTEGER, " +
                "vencimiento TEXT, " +
                "monto REAL, " +
                "saldo REAL, " +
                "estado TEXT, " +
                "created_at TEXT, " +
                "updated_at TEXT, " +
                "FOREIGN KEY(prestamo_id) REFERENCES prestamos(id))");

        db.execSQL("CREATE TABLE pagos(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "cuota_id INTEGER, " +
                "fecha TEXT, " +
                "monto REAL, " +
                "metodo TEXT, " +
                "created_at TEXT, " +
                "updated_at TEXT, " +
                "FOREIGN KEY(cuota_id) REFERENCES cuotas(id))");

        // Datos de ejemplo para que la lista de inmuebles no arranque vacía
        insertarInmuebleEn(db, "Casa en Equipetrol", 850000,
                "Equipetrol, Santa Cruz", "Casa de 3 dormitorios con piscina y jardín amplio.");
        insertarInmuebleEn(db, "Departamento en Urubó", 620000,
                "Urubó, Santa Cruz", "Departamento moderno de 2 dormitorios con vista al río.");
        insertarInmuebleEn(db, "Terreno en Warnes", 180000,
                "Warnes, Santa Cruz", "Terreno de 500 m2, listo para construir.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS pagos");
        db.execSQL("DROP TABLE IF EXISTS cuotas");
        db.execSQL("DROP TABLE IF EXISTS prestamos");
        db.execSQL("DROP TABLE IF EXISTS tipos_prestamo");
        db.execSQL("DROP TABLE IF EXISTS clientes");
        db.execSQL("DROP TABLE IF EXISTS inmuebles");
        onCreate(db);
    }

    private String fechaActual() {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return formato.format(new Date());
    }

    // ---------- INMUEBLES ----------

    private void insertarInmuebleEn(SQLiteDatabase db, String titulo, double precio, String ubicacion, String descripcion) {
        String ahora = fechaActual();
        ContentValues valores = new ContentValues();
        valores.put("titulo", titulo);
        valores.put("precio", precio);
        valores.put("ubicacion", ubicacion);
        valores.put("descripcion", descripcion);
        valores.put("created_at", ahora);
        valores.put("updated_at", ahora);
        db.insert("inmuebles", null, valores);
    }

    /** Inserta un inmueble y devuelve su id (o -1 si falló). */
    public long insertarInmueble(String titulo, double precio, String ubicacion, String descripcion) {
        SQLiteDatabase db = this.getWritableDatabase();
        String ahora = fechaActual();
        ContentValues valores = new ContentValues();
        valores.put("titulo", titulo);
        valores.put("precio", precio);
        valores.put("ubicacion", ubicacion);
        valores.put("descripcion", descripcion);
        valores.put("created_at", ahora);
        valores.put("updated_at", ahora);
        long resultado = db.insert("inmuebles", null, valores);
        db.close();
        return resultado;
    }

    public List<Inmueble> listarInmuebles() {
        List<Inmueble> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, titulo, precio, ubicacion, descripcion FROM inmuebles ORDER BY id DESC", null);
        while (cursor.moveToNext()) {
            lista.add(new Inmueble(cursor.getInt(0), cursor.getString(1), cursor.getDouble(2),
                    cursor.getString(3), cursor.getString(4)));
        }
        cursor.close();
        db.close();
        return lista;
    }

    public Inmueble obtenerInmueblePorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, titulo, precio, ubicacion, descripcion FROM inmuebles WHERE id = ?",
                new String[]{String.valueOf(id)});
        Inmueble inmueble = null;
        if (cursor.moveToFirst()) {
            inmueble = new Inmueble(cursor.getInt(0), cursor.getString(1), cursor.getDouble(2),
                    cursor.getString(3), cursor.getString(4));
        }
        cursor.close();
        db.close();
        return inmueble;
    }

    public boolean actualizarInmueble(Inmueble inmueble) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("titulo", inmueble.getTitulo());
        valores.put("precio", inmueble.getPrecio());
        valores.put("ubicacion", inmueble.getUbicacion());
        valores.put("descripcion", inmueble.getDescripcion());
        valores.put("updated_at", fechaActual());
        int filas = db.update("inmuebles", valores, "id = ?", new String[]{String.valueOf(inmueble.getId())});
        db.close();
        return filas > 0;
    }

    /** Elimina el inmueble; los préstamos que lo financiaban quedan como "sin inmueble". */
    public boolean eliminarInmueble(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean exito = false;
        db.beginTransaction();
        try {
            db.execSQL("UPDATE prestamos SET inmueble_id = NULL WHERE inmueble_id = ?", new Object[]{id});
            int filas = db.delete("inmuebles", "id = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
            exito = filas > 0;
        } catch (Exception e) {
            exito = false;
        } finally {
            db.endTransaction();
            db.close();
        }
        return exito;
    }

    public List<String> obtenerNombresInmuebles(List<Integer> idsOut) {
        List<String> nombres = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, titulo, precio FROM inmuebles ORDER BY titulo", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            nombres.add(cursor.getString(1) + " (Bs. " + cursor.getDouble(2) + ")");
        }
        cursor.close();
        db.close();
        return nombres;
    }

    // ---------- CLIENTES ----------

    public boolean insertarCliente(String nombre, String apellido, String ci, String email, String telefono, String direccion) {
        SQLiteDatabase db = this.getWritableDatabase();
        String ahora = fechaActual();

        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("apellido", apellido);
        valores.put("ci", ci);
        valores.put("email", email);
        valores.put("telefono", telefono);
        valores.put("direccion", direccion);
        valores.put("created_at", ahora);
        valores.put("updated_at", ahora);

        long resultado = db.insert("clientes", null, valores);
        db.close();
        return resultado != -1;
    }

    public boolean existeCliente(String ci) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM clientes WHERE ci = ?", new String[]{ci});
        boolean existe = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return existe;
    }

    public List<String> obtenerNombresClientes(List<Integer> idsOut) {
        List<String> nombres = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, nombre, apellido FROM clientes ORDER BY nombre", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            nombres.add(cursor.getString(1) + " " + cursor.getString(2));
        }
        cursor.close();
        db.close();
        return nombres;
    }

    //aqui estan los tipos de prestamos

    public boolean insertarTipoPrestamo(String nombre, double interes, int plazo, String descripcion) {
        SQLiteDatabase db = this.getWritableDatabase();
        String ahora = fechaActual();

        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("interes", interes);
        valores.put("plazo", plazo);
        valores.put("descripcion", descripcion);
        valores.put("created_at", ahora);
        valores.put("updated_at", ahora);

        long resultado = db.insert("tipos_prestamo", null, valores);
        db.close();
        return resultado != -1;
    }

    public List<String> obtenerNombresTiposPrestamo(List<Integer> idsOut) {
        List<String> nombres = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, nombre, interes FROM tipos_prestamo ORDER BY nombre", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            nombres.add(cursor.getString(1) + " (" + cursor.getDouble(2) + "%)");
        }
        cursor.close();
        db.close();
        return nombres;
    }

    // prestamos

    public boolean insertarPrestamo(int clienteId, int tipoPrestamoId, int inmuebleId, double monto, String fecha, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        String ahora = fechaActual();

        ContentValues valores = new ContentValues();
        valores.put("cliente_id", clienteId);
        valores.put("tipo_prestamo_id", tipoPrestamoId);
        if (inmuebleId == -1) {
            valores.putNull("inmueble_id");
        } else {
            valores.put("inmueble_id", inmuebleId);
        }
        valores.put("monto", monto);
        valores.put("fecha", fecha);
        valores.put("estado", estado);
        valores.put("created_at", ahora);
        valores.put("updated_at", ahora);

        long resultado = db.insert("prestamos", null, valores);
        db.close();
        return resultado != -1;
    }

    public List<String> obtenerResumenPrestamos(List<Integer> idsOut) {
        List<String> resumen = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, monto, fecha FROM prestamos ORDER BY id DESC", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            resumen.add("Préstamo #" + cursor.getInt(0) + " - " + cursor.getDouble(1) + " (" + cursor.getString(2) + ")");
        }
        cursor.close();
        db.close();
        return resumen;
    }

    //las coutas

    public boolean insertarCuota(int prestamoId, int numero, String vencimiento, double monto, double saldo, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        String ahora = fechaActual();

        ContentValues valores = new ContentValues();
        valores.put("prestamo_id", prestamoId);
        valores.put("numero", numero);
        valores.put("vencimiento", vencimiento);
        valores.put("monto", monto);
        valores.put("saldo", saldo);
        valores.put("estado", estado);
        valores.put("created_at", ahora);
        valores.put("updated_at", ahora);

        long resultado = db.insert("cuotas", null, valores);
        db.close();
        return resultado != -1;
    }

    public List<String> obtenerResumenCuotas(List<Integer> idsOut) {
        List<String> resumen = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, numero, prestamo_id FROM cuotas ORDER BY id DESC", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            resumen.add("Cuota #" + cursor.getInt(1) + " del préstamo " + cursor.getInt(2));
        }
        cursor.close();
        db.close();
        return resumen;
    }

    // los pagos

    public boolean insertarPago(int cuotaId, String fecha, double monto, String metodo) {
        SQLiteDatabase db = this.getWritableDatabase();
        String ahora = fechaActual();

        ContentValues valores = new ContentValues();
        valores.put("cuota_id", cuotaId);
        valores.put("fecha", fecha);
        valores.put("monto", monto);
        valores.put("metodo", metodo);
        valores.put("created_at", ahora);
        valores.put("updated_at", ahora);

        long resultado = db.insert("pagos", null, valores);
        db.close();
        return resultado != -1;
    }

    // ==================== LISTAR ====================

    public List<String> listarClientes(List<Integer> idsOut) {
        List<String> registros = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, nombre, apellido, ci, telefono, email FROM clientes ORDER BY nombre, apellido", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            registros.add(cursor.getString(1) + " " + cursor.getString(2) +
                    " | CI: " + cursor.getString(3) +
                    " | Tel: " + cursor.getString(4) +
                    " | " + cursor.getString(5));
        }
        cursor.close();
        db.close();
        return registros;
    }

    public List<String> listarTiposPrestamo(List<Integer> idsOut) {
        List<String> registros = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, nombre, interes, plazo, descripcion FROM tipos_prestamo ORDER BY nombre", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            String descripcion = cursor.getString(4);
            if (descripcion == null) {
                descripcion = "";
            }
            registros.add(cursor.getString(1) +
                    " | Interés: " + cursor.getDouble(2) + "%" +
                    " | Plazo: " + cursor.getInt(3) + " meses" +
                    (descripcion.isEmpty() ? "" : " | " + descripcion));
        }
        cursor.close();
        db.close();
        return registros;
    }

    public List<String> listarPrestamos(List<Integer> idsOut) {
        List<String> registros = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT p.id, c.nombre || ' ' || c.apellido, p.monto, p.fecha, p.estado, " +
                        "COALESCE(i.titulo, 'Sin inmueble') " +
                        "FROM prestamos p " +
                        "LEFT JOIN clientes c ON p.cliente_id = c.id " +
                        "LEFT JOIN inmuebles i ON p.inmueble_id = i.id ORDER BY p.id DESC", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            registros.add("Préstamo #" + cursor.getInt(0) +
                    " | Cliente: " + cursor.getString(1) +
                    " | Inmueble: " + cursor.getString(5) +
                    " | Monto: " + cursor.getDouble(2) +
                    " | Estado: " + cursor.getString(4) +
                    " | Fecha: " + cursor.getString(3));
        }
        cursor.close();
        db.close();
        return registros;
    }

    public List<String> listarCuotas(List<Integer> idsOut) {
        List<String> registros = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, numero, prestamo_id, monto, saldo, estado, vencimiento FROM cuotas ORDER BY prestamo_id, numero", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            registros.add("Cuota #" + cursor.getInt(1) +
                    " | Préstamo #" + cursor.getInt(2) +
                    " | Monto: " + cursor.getDouble(3) +
                    " | Saldo: " + cursor.getDouble(4) +
                    " | " + cursor.getString(5) +
                    " | Vence: " + cursor.getString(6));
        }
        cursor.close();
        db.close();
        return registros;
    }

    public List<String> listarPagos(List<Integer> idsOut) {
        List<String> registros = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, cuota_id, monto, metodo, fecha FROM pagos ORDER BY id DESC", null);
        while (cursor.moveToNext()) {
            idsOut.add(cursor.getInt(0));
            registros.add("Pago #" + cursor.getInt(0) +
                    " | Cuota #" + cursor.getInt(1) +
                    " | Monto: " + cursor.getDouble(2) +
                    " | Método: " + cursor.getString(3) +
                    " | Fecha: " + cursor.getString(4));
        }
        cursor.close();
        db.close();
        return registros;
    }

    // ==================== OBTENER UN REGISTRO PARA EDITAR =

    public String[] obtenerClientePorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT nombre, apellido, ci, email, telefono, direccion FROM clientes WHERE id = ?",
                new String[]{String.valueOf(id)});
        String[] datos = null;
        if (cursor.moveToFirst()) {
            datos = new String[]{
                    cursor.getString(0), cursor.getString(1), cursor.getString(2),
                    cursor.getString(3), cursor.getString(4), cursor.getString(5)};
        }
        cursor.close();
        db.close();
        return datos;
    }

    public String[] obtenerTipoPrestamoPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT nombre, interes, plazo, descripcion FROM tipos_prestamo WHERE id = ?",
                new String[]{String.valueOf(id)});
        String[] datos = null;
        if (cursor.moveToFirst()) {
            datos = new String[]{
                    cursor.getString(0),
                    String.valueOf(cursor.getDouble(1)),
                    String.valueOf(cursor.getInt(2)),
                    cursor.getString(3)};
        }
        cursor.close();
        db.close();
        return datos;
    }

    public String[] obtenerPrestamoPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT cliente_id, tipo_prestamo_id, monto, fecha, estado, COALESCE(inmueble_id, -1) FROM prestamos WHERE id = ?",
                new String[]{String.valueOf(id)});
        String[] datos = null;
        if (cursor.moveToFirst()) {
            datos = new String[]{
                    String.valueOf(cursor.getInt(0)),
                    String.valueOf(cursor.getInt(1)),
                    String.valueOf(cursor.getDouble(2)),
                    cursor.getString(3),
                    cursor.getString(4),
                    String.valueOf(cursor.getInt(5))};
        }
        cursor.close();
        db.close();
        return datos;
    }

    public String[] obtenerCuotaPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT prestamo_id, numero, vencimiento, monto, saldo, estado FROM cuotas WHERE id = ?",
                new String[]{String.valueOf(id)});
        String[] datos = null;
        if (cursor.moveToFirst()) {
            datos = new String[]{
                    String.valueOf(cursor.getInt(0)),
                    String.valueOf(cursor.getInt(1)),
                    cursor.getString(2),
                    String.valueOf(cursor.getDouble(3)),
                    String.valueOf(cursor.getDouble(4)),
                    cursor.getString(5)};
        }
        cursor.close();
        db.close();
        return datos;
    }

    public String[] obtenerPagoPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT cuota_id, fecha, monto, metodo FROM pagos WHERE id = ?",
                new String[]{String.valueOf(id)});
        String[] datos = null;
        if (cursor.moveToFirst()) {
            datos = new String[]{
                    String.valueOf(cursor.getInt(0)),
                    cursor.getString(1),
                    String.valueOf(cursor.getDouble(2)),
                    cursor.getString(3)};
        }
        cursor.close();
        db.close();
        return datos;
    }

    //  ACTUALIZA

    public boolean actualizarCliente(int id, String nombre, String apellido, String ci, String email, String telefono, String direccion) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("apellido", apellido);
        valores.put("ci", ci);
        valores.put("email", email);
        valores.put("telefono", telefono);
        valores.put("direccion", direccion);
        valores.put("updated_at", fechaActual());
        int filas = db.update("clientes", valores, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return filas > 0;
    }

    public boolean actualizarTipoPrestamo(int id, String nombre, double interes, int plazo, String descripcion) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("interes", interes);
        valores.put("plazo", plazo);
        valores.put("descripcion", descripcion);
        valores.put("updated_at", fechaActual());
        int filas = db.update("tipos_prestamo", valores, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return filas > 0;
    }

    public boolean actualizarPrestamo(int id, int clienteId, int tipoPrestamoId, int inmuebleId, double monto, String fecha, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("cliente_id", clienteId);
        valores.put("tipo_prestamo_id", tipoPrestamoId);
        if (inmuebleId == -1) {
            valores.putNull("inmueble_id");
        } else {
            valores.put("inmueble_id", inmuebleId);
        }
        valores.put("monto", monto);
        valores.put("fecha", fecha);
        valores.put("estado", estado);
        valores.put("updated_at", fechaActual());
        int filas = db.update("prestamos", valores, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return filas > 0;
    }

    public boolean actualizarCuota(int id, int prestamoId, int numero, String vencimiento, double monto, double saldo, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("prestamo_id", prestamoId);
        valores.put("numero", numero);
        valores.put("vencimiento", vencimiento);
        valores.put("monto", monto);
        valores.put("saldo", saldo);
        valores.put("estado", estado);
        valores.put("updated_at", fechaActual());
        int filas = db.update("cuotas", valores, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return filas > 0;
    }

    public boolean actualizarPago(int id, int cuotaId, String fecha, double monto, String metodo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("cuota_id", cuotaId);
        valores.put("fecha", fecha);
        valores.put("monto", monto);
        valores.put("metodo", metodo);
        valores.put("updated_at", fechaActual());
        int filas = db.update("pagos", valores, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return filas > 0;
    }

    public boolean existeCliente(String ci, int idExcluir) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM clientes WHERE ci = ? AND id != ?",
                new String[]{ci, String.valueOf(idExcluir)});
        boolean existe = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return existe;
    }

    // ==================== ELIMINAR (borrado en cascada) ====================

    public boolean eliminarCliente(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean exito = false;
        db.beginTransaction();
        try {
            db.execSQL("DELETE FROM pagos WHERE cuota_id IN " +
                    "(SELECT id FROM cuotas WHERE prestamo_id IN " +
                    "(SELECT id FROM prestamos WHERE cliente_id = ?))", new Object[]{id});
            db.execSQL("DELETE FROM cuotas WHERE prestamo_id IN " +
                    "(SELECT id FROM prestamos WHERE cliente_id = ?)", new Object[]{id});
            db.execSQL("DELETE FROM prestamos WHERE cliente_id = ?", new Object[]{id});
            int filas = db.delete("clientes", "id = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
            exito = filas > 0;
        } catch (Exception e) {
            exito = false;
        } finally {
            db.endTransaction();
            db.close();
        }
        return exito;
    }

    public boolean eliminarTipoPrestamo(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean exito = false;
        db.beginTransaction();
        try {
            db.execSQL("DELETE FROM pagos WHERE cuota_id IN " +
                    "(SELECT id FROM cuotas WHERE prestamo_id IN " +
                    "(SELECT id FROM prestamos WHERE tipo_prestamo_id = ?))", new Object[]{id});
            db.execSQL("DELETE FROM cuotas WHERE prestamo_id IN " +
                    "(SELECT id FROM prestamos WHERE tipo_prestamo_id = ?)", new Object[]{id});
            db.execSQL("DELETE FROM prestamos WHERE tipo_prestamo_id = ?", new Object[]{id});
            int filas = db.delete("tipos_prestamo", "id = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
            exito = filas > 0;
        } catch (Exception e) {
            exito = false;
        } finally {
            db.endTransaction();
            db.close();
        }
        return exito;
    }

    public boolean eliminarPrestamo(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean exito = false;
        db.beginTransaction();
        try {
            db.execSQL("DELETE FROM pagos WHERE cuota_id IN " +
                    "(SELECT id FROM cuotas WHERE prestamo_id = ?)", new Object[]{id});
            db.execSQL("DELETE FROM cuotas WHERE prestamo_id = ?", new Object[]{id});
            int filas = db.delete("prestamos", "id = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
            exito = filas > 0;
        } catch (Exception e) {
            exito = false;
        } finally {
            db.endTransaction();
            db.close();
        }
        return exito;
    }

    public boolean eliminarCuota(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        boolean exito = false;
        db.beginTransaction();
        try {
            db.execSQL("DELETE FROM pagos WHERE cuota_id = ?", new Object[]{id});
            int filas = db.delete("cuotas", "id = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
            exito = filas > 0;
        } catch (Exception e) {
            exito = false;
        } finally {
            db.endTransaction();
            db.close();
        }
        return exito;
    }

    public boolean eliminarPago(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filas = db.delete("pagos", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return filas > 0;
    }
}
