package com.iesazarquiel.trabajofinalgrado.citas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.iesazarquiel.trabajofinalgrado.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CitaAdapter extends RecyclerView.Adapter<CitaAdapter.CitaViewHolder> {

    private List<Cita> citasList;
    private OnDeleteCitaClickListener listener;
    private SimpleDateFormat timeFormatter;

    public interface OnDeleteCitaClickListener {
        void onDeleteCitaClick(Cita cita);
    }

    public CitaAdapter(List<Cita> citasList, OnDeleteCitaClickListener listener) {
        this.citasList = citasList;
        this.listener = listener;
        this.timeFormatter = new SimpleDateFormat("HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public CitaAdapter.CitaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_list_citas, parent, false);
        return new CitaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CitaAdapter.CitaViewHolder holder, int position) {
        Cita cita = citasList.get(position);

        holder.textViewTitulo.setText(cita.getTitulo());
        holder.textViewDescripcion.setText(cita.getDescripcion());

        String horaFormateada = timeFormatter.format(new Date(cita.getFechaTimestamp()));
        holder.textViewHora.setText(horaFormateada);

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteCitaClick(cita);
            }
        });

    }

    @Override
    public int getItemCount() {
        return citasList.size();
    }

    public void setCitas(List<Cita> nuevasCitas) {
        if (this.citasList == nuevasCitas) {
            notifyDataSetChanged();
        } else {
            this.citasList.clear();
            this.citasList.addAll(nuevasCitas);
            notifyDataSetChanged();
        }
    }

    public class CitaViewHolder extends RecyclerView.ViewHolder {

        TextView textViewHora;
        TextView textViewTitulo;
        TextView textViewDescripcion;
        ImageButton buttonDelete;

        public CitaViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewHora = itemView.findViewById(R.id.textview_hora_cita);
            textViewTitulo = itemView.findViewById(R.id.textview_titulo_cita);
            textViewDescripcion = itemView.findViewById(R.id.textview_desc_cita);
            buttonDelete = itemView.findViewById(R.id.button_delete_cita);
        }
    }
}
