package com.example.ejerciciot9;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONException;

public class DetalleActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private ImageView ivImagen;
    private TextView tvTitulo, tvSubtitulo, tvError;
    private RequestQueue cola;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle);

        MaterialToolbar toolbar = findViewById(R.id.toolbarDetalle);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ivImagen = findViewById(R.id.ivDetalleImagen);
        tvTitulo = findViewById(R.id.tvDetalleTitulo);
        tvSubtitulo = findViewById(R.id.tvDetalleSubtitulo);
        tvError = findViewById(R.id.tvDetalleError);

        cola = Volley.newRequestQueue(this);

        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        if (id != -1) {
            cargarDetalle(id);
        }
    }

    private void cargarDetalle(int id) {
        String url = Uri.parse("http://10.0.2.2/api/ver.php").buildUpon()
                .appendQueryParameter("id", String.valueOf(id))
                .build().toString();

        JsonObjectRequest peticion = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        String titulo = response.getString("titulo");
                        String subtitulo = response.getString("plataforma");
                        String imagen = response.getString("imagen");

                        tvTitulo.setText(titulo);
                        tvSubtitulo.setText(subtitulo);

                        if (getSupportActionBar() != null) {
                            getSupportActionBar().setTitle(titulo);
                        }

                        Glide.with(this)
                                .load(imagen)
                                .into(ivImagen);

                    } catch (JSONException e) {
                        Log.e("API", "Error leyendo el JSON del detalle: " + e.toString());
                    }
                },
                error -> {
                    ivImagen.setVisibility(View.GONE);
                    tvTitulo.setVisibility(View.GONE);
                    tvSubtitulo.setVisibility(View.GONE);
                    tvError.setVisibility(View.VISIBLE);

                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                        tvError.setText("Este elemento ya no está en el servidor");
                    } else {
                        tvError.setText("No se ha podido conectar con el servidor");
                    }
                });

        cola.add(peticion);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}