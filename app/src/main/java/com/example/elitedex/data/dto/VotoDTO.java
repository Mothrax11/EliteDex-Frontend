package com.example.elitedex.data.dto;

public class VotoDTO {
    private int id_usuario;
    private int id_equipo;
    private int voto;

    public VotoDTO(int id_usuario, int id_equipo, int voto) {
        this.id_usuario = id_usuario;
        this.id_equipo = id_equipo;
        this.voto = voto;
    }

    public VotoDTO() {

    }

    public int getId_usuario() { return id_usuario; }
    public void setId_usuario(int id_usuario) { this.id_usuario = id_usuario; }

    public int getId_equipo() { return id_equipo; }
    public void setId_equipo(int id_equipo) { this.id_equipo = id_equipo; }

    public int getVoto() { return voto; }
    public void setVoto(int voto) { this.voto = voto; }
}