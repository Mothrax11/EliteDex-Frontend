package com.example.elitedex.pokemon;
import com.example.elitedex.pokemon.PokemonResult;

import java.util.List;

public class PokemonListResponse {

    private List<PokemonResult> results;

    public List<PokemonResult> getResults() {
        return results;
    }

    public void setResults(List<PokemonResult> results) {
        this.results = results;
    }
}