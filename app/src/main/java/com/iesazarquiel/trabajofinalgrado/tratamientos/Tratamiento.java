package com.iesazarquiel.trabajofinalgrado.tratamientos;

import com.google.firebase.firestore.DocumentId;

import java.util.List;

public class Tratamiento {

    @DocumentId
    private String documentId;

    private String nombre;
    private String descripcion;
    private List<String> medicamentoIds;
    private String usuarioID;

    public Tratamiento() {
    }

    public Tratamiento(String nombre, String descripcion, List<String> medicamentoIds, String usuarioID) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.medicamentoIds = medicamentoIds;
        this.usuarioID = usuarioID;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<String> getMedicamentoIds() {
        return medicamentoIds;
    }

    public void setMedicamentoIds(List<String> medicamentoIds) {
        this.medicamentoIds = medicamentoIds;
    }

    public String getUsuarioID() {
        return usuarioID;
    }

    public void setUsuarioID(String usuarioID) {
        this.usuarioID = usuarioID;
    }
}
