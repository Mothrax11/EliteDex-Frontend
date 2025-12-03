package com.example.elitedex.data.dto;
import java.util.List;

public class EquipoDTO {
    private String nombre_equipo;
    private int id_usuario;
    private List<String> pokemons;

    public EquipoDTO(String nombre_equipo, int id_usuario, List<String> pokemons) {
        this.nombre_equipo = nombre_equipo;
        this.id_usuario = id_usuario;
        this.pokemons = pokemons;
    }
}