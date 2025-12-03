package com.example.elitedex.data.dto;

public class FavoritoDTO {
    private int id_usuario;
    private int id_pokemon;
    private String nombre_pokemon;

    public FavoritoDTO() {}

    public FavoritoDTO(int id_usuario, int id_pokemon, String nombre_pokemon) {
        this.id_usuario = id_usuario;
        this.id_pokemon = id_pokemon;
        this.nombre_pokemon = nombre_pokemon;
    }

    public int getId_usuario() {
        return id_usuario;
    }

    public void setId_usuario(int id_usuario) {
        this.id_usuario = id_usuario;
    }

    public int getId_pokemon() {
        return id_pokemon;
    }

    public void setId_pokemon(int id_pokemon) {
        this.id_pokemon = id_pokemon;
    }
}