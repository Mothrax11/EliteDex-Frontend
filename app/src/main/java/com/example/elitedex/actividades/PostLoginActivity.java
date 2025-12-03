package com.example.elitedex.actividades;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.elitedex.R;
import com.example.elitedex.adaptadores.PokemonSearchAdapter;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.api.UserApi;
import com.example.elitedex.pokemon.PokemonListResponse;
import com.example.elitedex.pokemon.PokemonResult;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PostLoginActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "UserSessionPrefs";
    private static final String USER_ID_KEY = "CURRENT_USER_ID";
    private static final String USERNAME_KEY = "CURRENT_USERNAME";
    private static final String LOGO_URL_KEY = "CURRENT_LOGO_URL";
    private ImageView imgUserLogo;
    private RecyclerView rvPokemonResults;
    private PokemonSearchAdapter adapter;
    private List<PokemonResult> listaMaestra = new ArrayList<>();
    private int generacionSeleccionada = 0;
    private String textoBusquedaActual = "";
    private ImageButton btnFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_login);

        TextView tvWelcomeMessage = findViewById(R.id.tvWelcomeMessageName);
        imgUserLogo = findViewById(R.id.imgUserLogo);
        ImageView btnAjustes = findViewById(R.id.btnAjustes);

        Button btnMisFavoritos = findViewById(R.id.btnMisFavoritos);
        Button btnMisEquipos = findViewById(R.id.btnMisEquipos);
        Button btnRanking = findViewById(R.id.btnRanking);
        SearchView searchView = findViewById(R.id.searchViewPokemon);
        btnFilter = findViewById(R.id.btnFilter);

        String username = getIntent().getStringExtra("EXTRA_USERNAME");
        int userId = getIntent().getIntExtra("EXTRA_USER_ID", -1);
        String logoUrl = getIntent().getStringExtra("EXTRA_LOGO_URL");

        rvPokemonResults = findViewById(R.id.rvPokemonResults);
        rvPokemonResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PokemonSearchAdapter(this::abrirDetallePokemon);
        rvPokemonResults.setAdapter(adapter);

        if(userId != -1) {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(USER_ID_KEY, userId);
            editor.putString(USERNAME_KEY, username);

            if (logoUrl != null && !logoUrl.isEmpty()) {
                editor.putString(LOGO_URL_KEY, logoUrl);
            } else {
                editor.remove(LOGO_URL_KEY);
            }
            editor.apply();
        }

        if (username != null && !username.isEmpty()) {
            String welcomeText =" Bienvenido de nuevo, \n"  + " " + username + "!";
            tvWelcomeMessage.setText(welcomeText);
        } else {
            tvWelcomeMessage.setText("Bienvenido de nuevo.");
        }

        btnAjustes.setOnClickListener(v -> {
            Intent intent = new Intent(PostLoginActivity.this, UserSettingsActivity.class);
            intent.putExtra("EXTRA_USER_ID", userId);
            startActivity(intent);
        });

        btnMisEquipos.setOnClickListener(v -> {
            Intent intent = new Intent(PostLoginActivity.this, MisEquiposActivity.class);
            intent.putExtra("EXTRA_USER_ID", userId);
            startActivity(intent);
        });

        btnMisFavoritos.setOnClickListener(v -> {
            Intent intent = new Intent(PostLoginActivity.this, MisFavoritosActivity.class);
            intent.putExtra("EXTRA_USER_ID", userId);
            startActivity(intent);
        });

        btnRanking.setOnClickListener(v -> {
            Intent intent = new Intent(PostLoginActivity.this, RankingActivity.class);
            intent.putExtra("EXTRA_USER_ID", userId);
            startActivity(intent);
        });

        btnFilter.setOnClickListener(v -> mostrarDialogoFiltros());

        descargarPokemonDeMiAPI();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                textoBusquedaActual = newText;
                aplicarFiltrosCombinados();
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarFotoPerfil();
    }

    private void actualizarFotoPerfil() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String currentUrl = prefs.getString(LOGO_URL_KEY, null);

        if (imgUserLogo != null) {
            Glide.with(this)
                    .load(currentUrl)
                    .circleCrop()
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .placeholder(R.drawable.loader_animated)
                    .error(R.drawable.pp)
                    .fallback(R.drawable.pp)
                    .into(imgUserLogo);
        }
    }

    private void mostrarDialogoFiltros() {
        String[] opciones = {
                "Todas las Generaciones",
                "Gen 1: Kanto (1-151)",
                "Gen 2: Johto (152-251)",
                "Gen 3: Hoenn (252-386)",
                "Gen 4: Sinnoh (387-493)",
                "Gen 5: Teselia (494-649)",
                "Gen 6: Kalos (650-721)",
                "Gen 7: Alola (722-809)",
                "Gen 8: Galar (810-905)",
                "Gen 9: Paldea (906+)"
        };

        new android.app.AlertDialog.Builder(this)
                .setTitle("Filtrar por Generación")
                .setSingleChoiceItems(opciones, generacionSeleccionada, (dialog, which) -> {
                    generacionSeleccionada = which;
                    aplicarFiltrosCombinados();

                    dialog.dismiss();
                })
                .show();
    }

    private void aplicarFiltrosCombinados() {
        if (listaMaestra.isEmpty()) {
            Toast.makeText(this, "Los datos aún no han cargado, espera...", Toast.LENGTH_SHORT).show();
            return;
        }

        List<PokemonResult> resultados = new ArrayList<>();
        String busqueda = textoBusquedaActual.toLowerCase().trim();

        for (PokemonResult p : listaMaestra) {
            int id = p.getId();

            boolean pasaFiltroGen = false;
            switch (generacionSeleccionada) {
                case 0: pasaFiltroGen = true; break;
                case 1: pasaFiltroGen = (id >= 1 && id <= 151); break;
                case 2: pasaFiltroGen = (id >= 152 && id <= 251); break;
                case 3: pasaFiltroGen = (id >= 252 && id <= 386); break;
                case 4: pasaFiltroGen = (id >= 387 && id <= 493); break;
                case 5: pasaFiltroGen = (id >= 494 && id <= 649); break;
                case 6: pasaFiltroGen = (id >= 650 && id <= 721); break;
                case 7: pasaFiltroGen = (id >= 722 && id <= 809); break;
                case 8: pasaFiltroGen = (id >= 810 && id <= 905); break;
                case 9: pasaFiltroGen = (id >= 906 && id < 10000); break;
            }

            boolean pasaFiltroNombre = true;
            if (!busqueda.isEmpty()) {
                pasaFiltroNombre = p.getName().toLowerCase().contains(busqueda);
            }

            if (pasaFiltroGen && pasaFiltroNombre) {
                resultados.add(p);
            }
        }

        if (busqueda.isEmpty() && generacionSeleccionada == 0) {
            rvPokemonResults.setVisibility(View.GONE);
        } else {
            rvPokemonResults.setVisibility(View.VISIBLE);
            adapter.setPokemonList(resultados);
        }
    }

    private void descargarPokemonDeMiAPI() {
        UserApi service = RetrofitClient.getUserApi();

        service.getAllPokemonFromBackend().enqueue(new Callback<PokemonListResponse>() {
            @Override
            public void onResponse(Call<PokemonListResponse> call, Response<PokemonListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaMaestra = response.body().getResults();
                    android.util.Log.d("DEBUG_POKE", "Recibidos: " + listaMaestra.size());
                    Toast.makeText(PostLoginActivity.this, "Base de datos Pokémon cargada", Toast.LENGTH_SHORT).show();
                } else {
                    android.util.Log.e("DEBUG_POKE", "Error API: " + response.code());
                    Toast.makeText(PostLoginActivity.this, "Error API: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PokemonListResponse> call, Throwable t) {
                android.util.Log.e("DEBUG_POKE", "Fallo Red: " + t.getMessage());
                Toast.makeText(PostLoginActivity.this, "Fallo conexión", Toast.LENGTH_SHORT).show();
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
