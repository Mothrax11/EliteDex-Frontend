package com.example.elitedex.data.entity;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EquipoRankingEntidad {

    private int id_equipo;
    private String nombre_equipo;
    private String nombre_creador;
    private List<PokemonEntidad> pokemons;
    private long total_votos;

    @SerializedName(value = "votado_por_mi", alternate = "votadoPorMi")
    private boolean votado_por_mi;

    public int getId_equipo() { return id_equipo; }
    public String getNombre_equipo() { return nombre_equipo; }
    public String getNombre_creador() { return nombre_creador; }
    public List<PokemonEntidad> getPokemons() { return pokemons; }
    public long getTotal_votos() { return total_votos; }
    public boolean isVotado_por_mi() { return votado_por_mi; }

    public void setVotado_por_mi(boolean v) { this.votado_por_mi = v; }
    public void setTotal_votos(long v) { this.total_votos = v; }
}