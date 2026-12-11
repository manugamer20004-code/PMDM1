package com.example.ejerciciot9;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // 1. Atributos: la lista de datos y el adaptador
    private final List<Videojuegos> videojuegos = new ArrayList<>();
    private AdaptadorClaseVideojuegos adaptador;

    private static final String URL_LISTAR = "http://10.0.2.2/api/listar.php";
    private RequestQueue cola;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 2. El RecyclerView con su adaptador
        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new AdaptadorClaseVideojuegos(videojuegos);
        recycler.setAdapter(adaptador);

        // 3. La cola de Volley y la petición, después de crear el adaptador
        cola = Volley.newRequestQueue(this);
        cargarVideojuegos();
    }

    private void cargarVideojuegos() {
        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET, URL_LISTAR, null,
                respuesta -> rellenarLista(respuesta),
                error -> {
                    Log.e("API", "Error al pedir la lista: " + error.toString());
                    Toast.makeText(this, "No se ha podido conectar con el servidor",
                            Toast.LENGTH_LONG).show();
                });
        cola.add(peticion);
    }

    private void rellenarLista(JSONArray array) {
        videojuegos.clear();
        Log.d("API", "Recibidos: " + array.length());
        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject objeto = array.getJSONObject(i);
                videojuegos.add(new Videojuegos(
                        objeto.getInt("id"),
                        objeto.getString("titulo"),
                        objeto.getString("plataforma"),
                        objeto.getString("imagen")));
            }
        } catch (JSONException e) {
            Log.e("API", "JSON mal formado: " + e.getMessage());
            Toast.makeText(this, "Los datos recibidos no son válidos",
                    Toast.LENGTH_LONG).show();
        }
        adaptador.notifyDataSetChanged();
    }
}