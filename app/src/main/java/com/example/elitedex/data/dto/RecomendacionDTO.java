package com.example.elitedex.data.dto;
import java.util.List;

public class RecomendacionDTO {
    private List<String> tiposRecomendados;
    private String analisis;
    public List<String> getTiposRecomendados() { return tiposRecomendados; }
    public String getAnalisis() { return analisis; }
}