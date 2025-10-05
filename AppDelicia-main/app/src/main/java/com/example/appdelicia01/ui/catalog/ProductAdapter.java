package com.example.appdelicia01.ui.catalog;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdelicia01.R;
import com.example.appdelicia01.domain.model.Product;

import java.util.List;
import java.util.Locale;
import com.bumptech.glide.Glide;

import android.app.AlertDialog;
import android.widget.NumberPicker;


public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {
    public interface Listener {
        void onAdd(Product p, int quantity); // 🔹 ahora también recibe cantidad

        void onShare(Product p);
    }

    private final List<Product> data;
    private final Listener listener;

    public ProductAdapter(List<Product> data, Listener l) {
        this.data = data;
        this.listener = l;
    }
    static class VH extends RecyclerView.ViewHolder {
        TextView name, price;
        Button add, share;
        ImageView img; // 🔹 nuevo

        VH(View v){
            super(v);
            name = v.findViewById(R.id.txtName);
            price = v.findViewById(R.id.txtPrice);
            add = v.findViewById(R.id.btnAdd);
            share = v.findViewById(R.id.btnShare);
            img = v.findViewById(R.id.imgProduct); // 🔹 inicializar imagen
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int
            vt) {
        return new
                VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_product, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i){
        Product p = data.get(i);

        h.name.setText(p.getName());
        h.price.setText(String.format(Locale.getDefault(),"S/ %.2f", p.getPrice()));

        // 🔹 Cargar imagen con Glide (desde drawable local)
        Glide.with(h.itemView.getContext())
                .load(p.getImageResId()) // también puede ser .load(p.getImageUrl())
                .centerCrop() // para que no se deforme
                .into(h.img);

        // Aquí es donde se hace el cambio
        h.add.setOnClickListener(v -> {
            // Crear un NumberPicker en un AlertDialog
            NumberPicker numberPicker = new NumberPicker(v.getContext());
            numberPicker.setMinValue(1);
            numberPicker.setMaxValue(20);
            numberPicker.setValue(1);

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Selecciona cantidad")
                    .setView(numberPicker)
                    .setPositiveButton("Agregar", (dialog, which) -> {
                        int cantidad = numberPicker.getValue();
                        listener.onAdd(p, cantidad); // Asegúrate que tu listener.onAdd acepte la cantidad
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        h.share.setOnClickListener(v -> listener.onShare(p));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }
}