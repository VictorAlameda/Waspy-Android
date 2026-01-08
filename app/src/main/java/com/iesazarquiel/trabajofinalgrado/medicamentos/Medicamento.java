package com.iesazarquiel.trabajofinalgrado.medicamentos;

import com.google.firebase.firestore.DocumentId;

public class Medicamento {

    @DocumentId
    private String documentId;

    private String nombreComercial;
    private String descripcion;
    private String imagenURL;
    private String usuarioID;


    public Medicamento(String nombreComercial, String descripcion, String imagenURL, String usuarioID) {
        this.nombreComercial = nombreComercial;
        this.descripcion = descripcion;
        this.imagenURL = imagenURL;
        this.usuarioID = usuarioID;
    }

    public Medicamento() {
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public void setNombreComercial(String nombreComercial) {
        this.nombreComercial = nombreComercial;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagenURL() {
        return imagenURL;
    }

    public void setImagenURL(String imagenURL) {
        this.imagenURL = imagenURL;
    }

    public String getUsuarioID() {
        return usuarioID;
    }

    public void setUsuarioID(String usuarioID) {
        this.usuarioID = usuarioID;
    }
}
