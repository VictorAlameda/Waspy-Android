package com.iesazarquiel.trabajofinalgrado.tratamientos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.medicamentos.Medicamento;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SelectorMedicamentoTratamientoAdapter extends RecyclerView.Adapter<SelectorMedicamentoTratamientoAdapter.SelectorMedicamentoTratamientoViewHolder> {

    private List<Medicamento> medicamentosList;
    private Set<String> medicamentosSeleccionadosIds;

    public SelectorMedicamentoTratamientoAdapter(List<Medicamento> medicamentosList) {
        this.medicamentosList = medicamentosList;
        this.medicamentosSeleccionadosIds = new HashSet<>();
    }

    @NonNull
    @Override
    public SelectorMedicamentoTratamientoAdapter.SelectorMedicamentoTratamientoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_list_seleccionar_medicamento_tratamiento, parent, false);
        return new SelectorMedicamentoTratamientoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SelectorMedicamentoTratamientoAdapter.SelectorMedicamentoTratamientoViewHolder holder, int position) {

        Medicamento medicamento = medicamentosList.get(position);
        holder.checkBox.setText(medicamento.getNombreComercial());

        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(medicamentosSeleccionadosIds.contains(medicamento.getDocumentId()));

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            String medId = medicamento.getDocumentId();
            if (isChecked) {
                medicamentosSeleccionadosIds.add(medId);
            } else {
                medicamentosSeleccionadosIds.remove(medId);
            }
        });

    }

    @Override
    public int getItemCount() {
        return medicamentosList.size();
    }

    public List<String> getMedicamentosSeleccionadosIds() {
        return new ArrayList<>(medicamentosSeleccionadosIds);
    }

    public void setMedicamentos(List<Medicamento> nuevaLista) {
        if (this.medicamentosList == nuevaLista) {
            notifyDataSetChanged();
        } else {
            this.medicamentosList.clear();
            this.medicamentosList.addAll(nuevaLista);
            notifyDataSetChanged();
        }
    }

    public class SelectorMedicamentoTratamientoViewHolder extends RecyclerView.ViewHolder {

        CheckBox checkBox;

        public SelectorMedicamentoTratamientoViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkbox_medicamento);
        }
    }
}
