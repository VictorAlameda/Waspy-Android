package com.iesazarquiel.trabajofinalgrado.citas;

import com.google.firebase.firestore.DocumentId;

public class Cita {

    @DocumentId
    private String documentId;
    private String titulo;
    private String descripcion;
    private long fechaTimestamp;
    private int notificationId;
    private String usuarioID;

    public Cita() {
    }

    public Cita(String titulo, String descripcion, long fechaTimestamp, int notificationId, String usuarioID) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaTimestamp = fechaTimestamp;
        this.notificationId = notificationId;
        this.usuarioID = usuarioID;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public long getFechaTimestamp() {
        return fechaTimestamp;
    }

    public void setFechaTimestamp(long fechaTimestamp) {
        this.fechaTimestamp = fechaTimestamp;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public String getUsuarioID() {
        return usuarioID;
    }

    public void setUsuarioID(String usuarioID) {
        this.usuarioID = usuarioID;
    }
}
