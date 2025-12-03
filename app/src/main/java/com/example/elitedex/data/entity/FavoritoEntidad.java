package com.example.elitedex.data.entity;

import com.google.gson.annotations.SerializedName;

public class FavoritoEntidad {
    @SerializedName(value = "idFavorito", alternate = "id_favorito")
    private int id_favorito;
    @SerializedName(value = "idUsuario", alternate = "id_usuario")
    private int id_usuario;
    @SerializedName(value = "idPokemon", alternate = "id_pokemon")
    private int id_pokemon;

    @SerializedName(value = "nombrePokemon", alternate = "nombre_pokemon")
    private String nombre_pokemon;

    public int getId_favorito(){
        return id_favorito;
    }

    public void setId_favorito(int id_favorito){
        this.id_favorito = id_favorito;
    }

    public int getId_usuario(){
        return id_usuario;
    }

    public void setId_usuario(int id_usuario){
        this.id_usuario = id_usuario;
    }

    public int getId_pokemon(){
        return id_pokemon;
    }

    public void setId_pokemon(int id_pokemon){
        this.id_pokemon = id_pokemon;
    }

    public String getNombre_pokemon(){
        return nombre_pokemon;
    }
    public void setNombre_pokemon(String n){
        this.nombre_pokemon = n;
    }
}