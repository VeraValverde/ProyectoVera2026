package com.example.proyectovera2026.Adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.proyectovera2026.Clase.AppDatabase;
import com.example.proyectovera2026.Clase.Pelicula;
import com.example.proyectovera2026.InsertEditPeliculaActivity;
import com.example.proyectovera2026.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class PeliculasAdapter extends RecyclerView.Adapter<PeliculasAdapter.ViewHolder> {

    private List<Pelicula> lista;
    private DatabaseReference db;

    public PeliculasAdapter(List<Pelicula> lista) {
        this.lista = lista;
        db = FirebaseDatabase.getInstance().getReference("peliculas");
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pelicula, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Pelicula p = lista.get(position);

        holder.tvTitulo.setText(p.getTitulo());
        holder.tvAnio.setText("Año: " + p.getAnio());

        Glide.with(holder.ivFoto.getContext())
                .load(p.getFoto())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_foreground)
                .into(holder.ivFoto);

        holder.btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Eliminar")
                    .setMessage("¿Seguro que quieres borrar esta película?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        db.child(p.getCodigo()).removeValue()
                                .addOnSuccessListener(aVoid -> {
                                    AppDatabase database = AppDatabase.getInstance(v.getContext());
                                    database.peliculaDao().deleteByCodigo(p.getCodigo());
                                });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        // Editar
        holder.btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), InsertEditPeliculaActivity.class);
            intent.putExtra("pelicula", p);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitulo, tvAnio;
        Button btnEditar, btnEliminar;
        ImageView ivFoto;

        ViewHolder(View itemView) {
            super(itemView);

            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvAnio = itemView.findViewById(R.id.tvAnio);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
            ivFoto = itemView.findViewById(R.id.ivFoto);
        }
    }
}

