package com.example.ejerciciot9;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String URL_LISTAR = "http://10.0.2.2/api/listar.php";

    private RecyclerView recyclerView;
    private AdaptadorClaseVideojuegos adaptador;
    private List<Videojuegos> listaVideojuegos;
    private RequestQueue cola;
    private CircularProgressIndicator progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recycler);
        progressBar = findViewById(R.id.progressBar);

        listaVideojuegos = new ArrayList<>();
        adaptador = new AdaptadorClaseVideojuegos(listaVideojuegos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adaptador);

        cola = Volley.newRequestQueue(this);
        cargarVideojuegos();
    }

    private void cargarVideojuegos() {
        progressBar.setVisibility(View.VISIBLE);

        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET, URL_LISTAR, null,
                respuesta -> {
                    progressBar.setVisibility(View.GONE);
                    rellenarLista(respuesta);
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e("API", "Error al pedir la lista: " + error.toString());
                    Toast.makeText(this, "No se ha podido conectar con el servidor", Toast.LENGTH_SHORT).show();
                });
        cola.add(peticion);
    }

    private void rellenarLista(JSONArray array) {
        listaVideojuegos.clear();
        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject objeto = array.getJSONObject(i);
                int id = objeto.getInt("id");
                String titulo = objeto.getString("titulo");
                String anio = objeto.getString("plataforma");
                String imagen = objeto.getString("imagen");

                listaVideojuegos.add(new Videojuegos(id, titulo, anio, imagen));
            }
        } catch (JSONException e) {
            Log.e("API", "Error leyendo el JSON: " + e.toString());
            Toast.makeText(this, "Error al procesar los datos", Toast.LENGTH_SHORT).show();
        }
        adaptador.notifyDataSetChanged();
    }
}