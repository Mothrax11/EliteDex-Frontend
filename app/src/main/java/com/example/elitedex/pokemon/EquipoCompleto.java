package com.example.elitedex.pokemon;

import com.example.elitedex.data.entity.PokemonEntidad;

import java.util.List;

public class EquipoCompleto {
    private int id_equipo;
    private String nombre_equipo;
    private List<PokemonEntidad> pokemons;

    public int getId_equipo() { return id_equipo; }
    public String getNombre_equipo() { return nombre_equipo; }
    public List<PokemonEntidad> getPokemons() { return pokemons; }
}