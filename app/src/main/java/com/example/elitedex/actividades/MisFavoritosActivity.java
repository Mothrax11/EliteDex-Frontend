package com.example.elitedex.actividades;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.elitedex.R;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.data.entity.FavoritoEntidad;
import com.example.elitedex.adaptadores.PokemonSearchAdapter;
import com.example.elitedex.pokemon.PokemonResult;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MisFavoritosActivity extends AppCompatActivity {

    private RecyclerView rvFavorites;
    private PokemonSearchAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_favoritos);

        rvFavorites = findViewById(R.id.rvFavorites);
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));

        adapter = new PokemonSearchAdapter(this::abrirDetallePokemon);
        rvFavorites.setAdapter(adapter);

        cargarFavoritos();
    }

    private void cargarFavoritos() {
        SharedPreferences prefs = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("CURRENT_USER_ID", -1);

        if (userId == -1) return;

        RetrofitClient.getUserApi().listFavorites(userId).enqueue(new Callback<List<FavoritoEntidad>>() {
            @Override
            public void onResponse(Call<List<FavoritoEntidad>> call, Response<List<FavoritoEntidad>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<FavoritoEntidad> favsBD = response.body();
                    List<PokemonResult> listaParaAdaptador = new ArrayList<>();

                    for (FavoritoEntidad fav : favsBD) {
                        PokemonResult p = new PokemonResult();
                        p.setName(fav.getNombre_pokemon());
                        p.setUrl("https://pokeapi.co/api/v2/pokemon/" + fav.getId_pokemon() + "/");
                        listaParaAdaptador.add(p);
                    }

                    if (listaParaAdaptador.isEmpty()) {
                        Toast.makeText(MisFavoritosActivity.this, "No tienes favoritos aún", Toast.LENGTH_SHORT).show();
                    }

                    adapter.setPokemonList(listaParaAdaptador);
                }
            }

            @Override
            public void onFailure(Call<List<FavoritoEntidad>> call, Throwable t) {
                Toast.makeText(MisFavoritosActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void abrirDetallePokemon(PokemonResult pokemon) {
        Intent intent = new Intent(this, PokemonDetailActivity.class);
        intent.putExtra("POKE_ID", pokemon.getId());
        intent.putExtra("POKE_NAME", pokemon.getName());
        startActivity(intent);
    }
}