package com.example.elitedex.data.entity;

import com.google.gson.annotations.SerializedName;

public class PokemonEntidad {

    @SerializedName(value = "nombrePokemon", alternate = "nombre_pokemon")
    private String nombre_pokemon;

    @SerializedName(value = "idPokemon", alternate = "id_pokemon")
    private int id_pokemon;

    @SerializedName(value = "idEquipo", alternate = "id_equipo")
    private int id_equipo;

    public String getNombre_pokemon() {
        return nombre_pokemon;
    }
    public int getId_pokemon() {
        return id_pokemon;
    }
    public int getId_equipo() {
        return id_equipo;
    }
}