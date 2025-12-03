package com.example.elitedex.pokemon;

import com.google.gson.annotations.SerializedName;

public class PokemonResult {

    private String name;
    private String url;

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUrl(String url) {
        this.url = url;
    }


    public int getId() {
        try {
            if (url == null || url.isEmpty()) return -1;

            String urlLimpia = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
            String[] partes = urlLimpia.split("/");
            String ultimoTrozo = partes[partes.length - 1];

            return Integer.parseInt(ultimoTrozo);

        } catch (Exception e) {
            return -1;
        }
    }

    public String getImageUrl() {
        int id = getId();
        if (id > 0) {
            return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/" + id + ".png";
        }
        return null;
    }
}