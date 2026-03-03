package com.example.proyectovera2026;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.io.InputStream;
import java.util.Base64;
import org.json.JSONObject;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;


import androidx.appcompat.app.AppCompatActivity;

import com.example.proyectovera2026.Clase.AppDatabase;
import com.example.proyectovera2026.Clase.Pelicula;
import com.example.proyectovera2026.Clase.PeliculasDao;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class InsertEditPeliculaActivity extends AppCompatActivity {

    private EditText etCodigo, etTitulo, etAnio, etFoto;
    private Button btnGuardar, btnVolver;

    private DatabaseReference db;
    private Pelicula peliculaEditar;

    private Button btnSeleccionarImagen;
    private Uri imagenUri;
    private PeliculasDao peliculaDao;

    private static final String API_KEY = "3924ad7a534973778ca73106c431465d";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_insert_edit_pelicula);

        etCodigo = findViewById(R.id.etCodigo);
        etTitulo = findViewById(R.id.etTitulo);
        etAnio = findViewById(R.id.etAnio);
        etFoto = findViewById(R.id.etFoto);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnVolver = findViewById(R.id.btnVolver);

        db = FirebaseDatabase.getInstance().getReference("peliculas");

        btnVolver.setOnClickListener(v -> finish());

        if (getIntent().hasExtra("pelicula")) {
            peliculaEditar = (Pelicula) getIntent().getSerializableExtra("pelicula");

            etCodigo.setText(peliculaEditar.getCodigo());
            etTitulo.setText(peliculaEditar.getTitulo());
            etAnio.setText(peliculaEditar.getAnio());
            etFoto.setText(peliculaEditar.getFoto());

            etCodigo.setEnabled(false);
        }

        btnGuardar.setOnClickListener(v -> guardar());

        btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen);

        btnSeleccionarImagen.setOnClickListener(v -> abrirGaleria());

        AppDatabase database = AppDatabase.getInstance(this);
        peliculaDao = database.peliculaDao();

    }

    private void guardar() {

        String codigo = etCodigo.getText().toString().trim();
        String titulo = etTitulo.getText().toString().trim();
        String anio = etAnio.getText().toString().trim();
        String foto = etFoto.getText().toString().trim();

        if (codigo.isEmpty() || titulo.isEmpty() || anio.isEmpty() || foto.isEmpty()) {
            Toast.makeText(this, "Debes completar todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Pelicula p = new Pelicula(codigo, titulo, anio, foto);

        peliculaDao.insert(p);

        db.child(codigo).setValue(p)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Película guardada en la nube", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Guardada solo en local (sin internet)", Toast.LENGTH_SHORT).show()
                );

        finish();
    }


    private final ActivityResultLauncher<Intent> galeriaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    imagenUri = result.getData().getData();
                    subirImagenAImgBB(imagenUri);
                }
            });

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galeriaLauncher.launch(intent);
    }

    private void subirImagenAImgBB(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            byte[] bytes = new byte[inputStream.available()];
            inputStream.read(bytes);

            String base64Image = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT);

            OkHttpClient client = new OkHttpClient();

            RequestBody body = new FormBody.Builder()
                    .add("image", base64Image)
                    .build();

            Request request = new Request.Builder()
                    .url("https://api.imgbb.com/1/upload?key=" + API_KEY)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, java.io.IOException e) {
                    runOnUiThread(() ->
                            Toast.makeText(InsertEditPeliculaActivity.this,
                                    "Error subiendo imagen", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) {
                    try {
                        String responseData = response.body().string();
                        JSONObject json = new JSONObject(responseData);
                        String imageUrl = json.getJSONObject("data").getString("url");

                        runOnUiThread(() -> {
                            etFoto.setText(imageUrl);
                            Toast.makeText(InsertEditPeliculaActivity.this,
                                    "Imagen subida correctamente", Toast.LENGTH_SHORT).show();
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
