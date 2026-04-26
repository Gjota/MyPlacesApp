package uax.guillermo.sanchez.perez.myplacesapp.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

// Serializable permite pasar este objeto entero entre Activities mediante Intents
//Marcamos la clase como Entidad de base de datos para ROOM
@Entity(tableName = "place_table")
public class Place implements Serializable {

    //Definimos la primary key
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String titulo;
    private String descripcion;
    private boolean isFavorito = false;
    private double latitud;
    private double longitud;


    // Constructor
    public Place(String titulo, String descripcion,boolean isFavorito, double latitud, double longitud) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.isFavorito = isFavorito; // Por defecto no es favorito
        this.latitud = latitud;
        this.longitud = longitud;
    }

    //El ROOM utiliza los getters y setters para leer y escribir los datos
    public int getId() { return id; }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public boolean isFavorito() { return isFavorito; }
    public void setIsFavorito(boolean favorito) { isFavorito = favorito; }

    public double getLatitud() {
        return latitud;
    }
    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }
    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    @NonNull
    @Override
    public String toString() {
        return "Place { "+
                "Titulo: "+this.getTitulo()+
                "Descripción: "+this.getDescripcion()+
                "Latitud: "+this.getLatitud()+
                "Longitud: "+this.getLongitud()+
                "Favorita: "+this.isFavorito();
    }
}
