package com.example.ejerciciot9;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
import android.content.Intent;

public class AdaptadorClaseVideojuegos
        extends RecyclerView.Adapter<AdaptadorClaseVideojuegos.ViewHolder> {

    private final List<Videojuegos> lista;

    public AdaptadorClaseVideojuegos(List<Videojuegos> lista) {
        this.lista = lista;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPortada;
        TextView txtTitulo, txtPlataforma;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPortada = itemView.findViewById(R.id.imgPortada);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtPlataforma = itemView.findViewById(R.id.txtPlataforma);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_videojuego, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Videojuegos videojuego = lista.get(position);
        holder.txtTitulo.setText(videojuego.getTitulo());
        holder.txtPlataforma.setText(videojuego.getPlataforma());
        Glide.with(holder.itemView.getContext())
                .load(videojuego.getImagen())
                .into(holder.imgPortada);
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), DetalleActivity.class);
            intent.putExtra("id", videojuego.getId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}