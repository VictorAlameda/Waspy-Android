package com.iesazarquiel.trabajofinalgrado.tratamientos;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.iesazarquiel.trabajofinalgrado.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TratamientoAdapter extends RecyclerView.Adapter<TratamientoAdapter.TratamientoViewHolder> {

    private List<Tratamiento> tratamientosList;
    private OnDeleteClickListener listener;

    private Map<String, String> mapaNombresMedicamentos;

    public interface OnDeleteClickListener {
        void onDeleteClick(Tratamiento tratamiento);
    }

    public TratamientoAdapter(List<Tratamiento> tratamientosList, OnDeleteClickListener listener, Map<String, String> mapaNombresMedicamentos) {
        this.tratamientosList = tratamientosList;
        this.listener = listener;
        this.mapaNombresMedicamentos = new HashMap<>(mapaNombresMedicamentos);
    }

    @NonNull
    @Override
    public TratamientoAdapter.TratamientoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_list_tratamiento, parent, false);
        return new TratamientoViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull TratamientoAdapter.TratamientoViewHolder holder, int position) {

        Tratamiento tratamiento = tratamientosList.get(position);

        holder.textViewNombre.setText(tratamiento.getNombre());
        holder.textViewDescripcion.setText(tratamiento.getDescripcion());

        List<String> nombresMedicamentos = new ArrayList<>();
        if (tratamiento.getMedicamentoIds() != null && !mapaNombresMedicamentos.isEmpty()) {
            for (String id : tratamiento.getMedicamentoIds()) {
                String nombre = mapaNombresMedicamentos.get(id);
                if (nombre != null) {
                    nombresMedicamentos.add(nombre);
                } else {
                    nombresMedicamentos.add("Medicamento desconocido");
                }
            }
        }

        if (nombresMedicamentos.isEmpty()) {
            if (tratamiento.getMedicamentoIds() != null && !tratamiento.getMedicamentoIds().isEmpty()) {
                holder.textViewConteo.setText("Cargando medicamentos.");
            } else {
                holder.textViewConteo.setText("No contiene medicamentos");
            }
        } else {
            String listaString = TextUtils.join(", ", nombresMedicamentos);
            holder.textViewConteo.setText("Contiene: " + listaString);
        }

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(tratamiento);
            }
        });

    }

    @Override
    public int getItemCount() {
        return tratamientosList.size();
    }

    public void setTratamientos(List<Tratamiento> nuevosTratamientos) {
        if (this.tratamientosList == nuevosTratamientos) {
            notifyDataSetChanged();
        } else {
            this.tratamientosList.clear();
            this.tratamientosList.addAll(nuevosTratamientos);
            notifyDataSetChanged();
        }
    }

    public void setMapaMedicamentos(Map<String, String> nuevoMapa) {

        if (this.mapaNombresMedicamentos == nuevoMapa) {
            notifyDataSetChanged();
        } else {
            this.mapaNombresMedicamentos.clear();
            this.mapaNombresMedicamentos.putAll(nuevoMapa);
            notifyDataSetChanged();
        }

    }

    public static class TratamientoViewHolder extends RecyclerView.ViewHolder {
        TextView textViewNombre;
        TextView textViewDescripcion;
        TextView textViewConteo;
        ImageButton buttonDelete;

        public TratamientoViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewNombre = itemView.findViewById(R.id.textview_nombre_tratamiento);
            textViewDescripcion = itemView.findViewById(R.id.textview_desc_tratamiento);
            textViewConteo = itemView.findViewById(R.id.textview_conteo_medicamentos);
            buttonDelete = itemView.findViewById(R.id.button_delete_tratamiento);
        }
    }
}
