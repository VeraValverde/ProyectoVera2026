package com.example.proyectovera2026.Clase;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "peliculas")
public class Pelicula implements Serializable {

    @PrimaryKey
    @NonNull
    private String codigo;

    private String titulo;
    private String anio;
    private String foto;

    public Pelicula() {
    }

    public Pelicula(@NonNull String codigo, String titulo, String anio, String foto) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.anio = anio;
        this.foto = foto;
    }

    @NonNull
    public String getCodigo() { return codigo; }

    public void setCodigo(@NonNull String codigo) { this.codigo = codigo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAnio() { return anio; }
    public void setAnio(String anio) { this.anio = anio; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
}
