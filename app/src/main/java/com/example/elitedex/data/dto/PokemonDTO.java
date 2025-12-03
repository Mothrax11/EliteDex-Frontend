package com.example.elitedex.data.dto;

public class PokemonDTO {
    private String nombre_pokemon;
    private String tipo1;
    private String tipo2;
    private String movimiento1;
    private String movimiento2;
    private String movimiento3;
    private String movimiento4;
    private int id_equipo;
    private String habilidad;

    public PokemonDTO() {}

    public String getNombre_pokemon() { return nombre_pokemon; }
    public void setNombre_pokemon(String nombre_pokemon) { this.nombre_pokemon = nombre_pokemon; }

    public String getTipo1() { return tipo1; }
    public void setTipo1(String tipo1) { this.tipo1 = tipo1; }

    public String getTipo2() { return tipo2; }
    public void setTipo2(String tipo2) { this.tipo2 = tipo2; }

    public String getMovimiento1() { return movimiento1; }
    public void setMovimiento1(String movimiento1) { this.movimiento1 = movimiento1; }

    public String getMovimiento2() { return movimiento2; }
    public void setMovimiento2(String movimiento2) { this.movimiento2 = movimiento2; }

    public String getMovimiento3() { return movimiento3; }
    public void setMovimiento3(String movimiento3) { this.movimiento3 = movimiento3; }

    public String getMovimiento4() { return movimiento4; }
    public void setMovimiento4(String movimiento4) { this.movimiento4 = movimiento4; }

    public int getId_equipo() { return id_equipo; }
    public void setId_equipo(int id_equipo) { this.id_equipo = id_equipo; }

    public String getHabilidad() { return habilidad; }
    public void setHabilidad(String habilidad) { this.habilidad = habilidad; }
}