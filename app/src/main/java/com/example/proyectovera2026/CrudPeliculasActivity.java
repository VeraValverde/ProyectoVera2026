package com.example.proyectovera2026;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectovera2026.Adapter.PeliculasAdapter;
import com.example.proyectovera2026.Clase.AppDatabase;
import com.example.proyectovera2026.Clase.Pelicula;
import com.example.proyectovera2026.Clase.PeliculasDao;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CrudPeliculasActivity extends AppCompatActivity {

    private EditText etBuscar;
    private Button btnBuscar, btnInsertar, btnHome;
    private RecyclerView recyclerView;

    private DatabaseReference db;
    private List<Pelicula> listaCompleta;
    private List<Pelicula> lista;
    private PeliculasAdapter adapter;

    private AppDatabase database;
    private PeliculasDao peliculaDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crud_peliculas);

        etBuscar = findViewById(R.id.etBuscar);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnInsertar = findViewById(R.id.btnInsertar);
        btnHome = findViewById(R.id.btnHome);
        recyclerView = findViewById(R.id.recyclerPeliculas);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listaCompleta = new ArrayList<>();
        lista = new ArrayList<>();

        adapter = new PeliculasAdapter(lista);
        recyclerView.setAdapter(adapter);

        db = FirebaseDatabase.getInstance().getReference("peliculas");

        cargarPeliculas();

        btnBuscar.setOnClickListener(v -> buscar());

        btnInsertar.setOnClickListener(v ->
                startActivity(new Intent(CrudPeliculasActivity.this,
                        InsertEditPeliculaActivity.class)));

        btnHome.setOnClickListener(v ->
                finish());

        database = AppDatabase.getInstance(this);
        peliculaDao = database.peliculaDao();

    }

    private void cargarPeliculas() {

        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                listaCompleta.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Pelicula p = ds.getValue(Pelicula.class);
                    if (p != null) {
                        listaCompleta.add(p);
                    }
                }

                if (!listaCompleta.isEmpty()) {

                    peliculaDao.deleteAll();
                    peliculaDao.insertAll(listaCompleta);

                    lista.clear();
                    lista.addAll(listaCompleta);

                } else {

                    lista.clear();
                    lista.addAll(peliculaDao.getAll());
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                lista.clear();
                lista.addAll(peliculaDao.getAll());
                adapter.notifyDataSetChanged();
            }
        });
    }


    private void buscar() {
        String texto = etBuscar.getText().toString().toLowerCase();

        if (texto.isEmpty()) {
            lista.clear();
            lista.addAll(listaCompleta);
        } else {
            List<Pelicula> filtradas = new ArrayList<>();

            for (Pelicula p : listaCompleta) {
                if (p.getTitulo().toLowerCase().contains(texto) ||
                        p.getCodigo().toLowerCase().contains(texto)) {
                    filtradas.add(p);
                }
            }

            lista.clear();
            lista.addAll(filtradas);
        }

        adapter.notifyDataSetChanged();
    }
}