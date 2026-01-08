package com.iesazarquiel.trabajofinalgrado.medicamentos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.iesazarquiel.trabajofinalgrado.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class MedicamentoAdapter extends RecyclerView.Adapter<MedicamentoAdapter.MedicamentoViewHolder> {
    private Context context;
    private List<Medicamento> medicamentosList = new ArrayList<>();


    public MedicamentoAdapter(List<Medicamento> medicamentosList) {
        this.medicamentosList = medicamentosList;
    }

    @NonNull
    @Override
    public MedicamentoAdapter.MedicamentoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_list_medicamento, parent, false);
        return new MedicamentoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicamentoAdapter.MedicamentoViewHolder holder, int position) {
        Medicamento medicamento = medicamentosList.get(position);
        holder.textViewNombre.setText(medicamento.getNombreComercial());
        holder.textViewDescripcion.setText(medicamento.getDescripcion());
        Picasso.get()
                .load(medicamento.getImagenURL())
                .placeholder(R.drawable.vector_placeholder)
                .error(R.drawable.vector_placeholder)
                .into(holder.imageViewMedicamento);

    }

    @Override
    public int getItemCount() {
        return medicamentosList.size();
    }

    public class MedicamentoViewHolder extends RecyclerView.ViewHolder {

        ImageView imageViewMedicamento;
        TextView textViewNombre;
        TextView textViewDescripcion;

        public MedicamentoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewMedicamento = itemView.findViewById(R.id.imageview_medicamento);
            textViewNombre = itemView.findViewById(R.id.nombre_comercial_medicamento);
            textViewDescripcion = itemView.findViewById(R.id.desc_medicamento);

        }
    }

    public void setMedicamentos(List<Medicamento> nuevosMedicamentos) {
        if (this.medicamentosList == nuevosMedicamentos) {
            notifyDataSetChanged();
        } else {
            this.medicamentosList.clear();
            this.medicamentosList.addAll(nuevosMedicamentos);
            notifyDataSetChanged();
        }
    }


}
