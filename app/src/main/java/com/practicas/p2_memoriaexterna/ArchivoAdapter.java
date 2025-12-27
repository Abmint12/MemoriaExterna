package com.practicas.p2_memoriaexterna;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ArchivoAdapter extends RecyclerView.Adapter<ArchivoAdapter.ViewHolder> {

    private List<ArchivoInfo> archivos = new ArrayList<>();
    private OnItemClickListener listener;

    public void setArchivos(List<ArchivoInfo> archivos) {
        this.archivos = archivos;
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ArchivoAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_archivo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ArchivoAdapter.ViewHolder holder, int position) {
        ArchivoInfo info = archivos.get(position);

        holder.tvNombre.setText(info.nombre);
        holder.tvInfo.setText(info.tamaño + " • " + info.fecha);

        holder.btnLeer.setOnClickListener(v -> {
            if (listener != null)
                listener.onLeer(info.archivo);
        });

        holder.btnBorrar.setOnClickListener(v -> {
            if (listener != null)
                listener.onBorrar(info.archivo);
        });
    }

    @Override
    public int getItemCount() {
        return archivos.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvInfo;
        Button btnLeer, btnBorrar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreArchivo);
            tvInfo = itemView.findViewById(R.id.tvInfoArchivo);
            btnLeer = itemView.findViewById(R.id.btnLeerArchivo);
            btnBorrar = itemView.findViewById(R.id.btnBorrarArchivo);
        }
    }

    public interface OnItemClickListener {
        void onLeer(File archivo);
        void onBorrar(File archivo);
    }
}
