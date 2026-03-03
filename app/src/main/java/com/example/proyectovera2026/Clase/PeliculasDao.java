package com.example.proyectovera2026.Clase;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.proyectovera2026.Clase.Pelicula;

import java.util.List;

@Dao
public interface PeliculasDao {

    @Query("SELECT * FROM peliculas")
    List<Pelicula> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Pelicula> peliculas);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Pelicula pelicula);

    @Query("DELETE FROM peliculas WHERE codigo = :codigo")
    void deleteByCodigo(String codigo);

    @Query("DELETE FROM peliculas")
    void deleteAll();
}

