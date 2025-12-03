package com.example.elitedex.actividades;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.elitedex.R;
import com.example.elitedex.adaptadores.EquiposAdapter;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.data.dto.FavoritoDTO;
import com.example.elitedex.pokemon.EquipoCompleto;
import com.example.elitedex.pokemon.PokemonDetailResponse;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PokemonDetailActivity extends AppCompatActivity {

    private TextView tvName, tvTypes, tvAbilities;
    private ImageView ivImage;
    private ProgressBar pbHP, pbAtk, pbDef, pbSpA, pbSpD, pbSpe;
    private TextView txtHP, txtAtk, txtDef, txtSpA, txtSpD, txtSpe;
    private ImageButton btnAddFavorite;
    private View loadingSpinner;
    private View contentScrollView;
    private int currentPokeId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pokemon_detail);

        loadingSpinner = findViewById(R.id.loadingSpinner);
        contentScrollView = findViewById(R.id.contentScrollView);
        initViews();

        currentPokeId = getIntent().getIntExtra("POKE_ID", -1);
        String pokeName = getIntent().getStringExtra("POKE_NAME");

        if (pokeName != null) tvName.setText(pokeName.toUpperCase());

        if (currentPokeId != -1) {
            cargarDetalle(String.valueOf(currentPokeId));
        } else {
            Toast.makeText(this, "Error: ID inválido", Toast.LENGTH_SHORT).show();
        }

        btnAddFavorite.setOnClickListener(v -> addToFavorites());
    }

    private void initViews() {
        tvName = findViewById(R.id.tvDetailName);
        tvTypes = findViewById(R.id.tvDetailTypes);
        tvAbilities = findViewById(R.id.tvAbilities);
        ivImage = findViewById(R.id.ivDetailImage);
        btnAddFavorite = findViewById(R.id.btnAddFavorite);

        pbHP = findViewById(R.id.pbHP); txtHP = findViewById(R.id.tvHP);
        pbAtk = findViewById(R.id.pbAtk); txtAtk = findViewById(R.id.tvAtk);
        pbDef = findViewById(R.id.pbDef); txtDef = findViewById(R.id.tvDef);
        pbSpA = findViewById(R.id.pbSpA); txtSpA = findViewById(R.id.tvSpA);
        pbSpD = findViewById(R.id.pbSpD); txtSpD = findViewById(R.id.tvSpD);
        pbSpe = findViewById(R.id.pbSpe); txtSpe = findViewById(R.id.tvSpe);
    }

    private void addToFavorites() {
        SharedPreferences prefs = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("CURRENT_USER_ID", -1);

        if (userId == -1) return;

        String pokeName = tvName.getText().toString();
        FavoritoDTO favorito = new FavoritoDTO(userId, currentPokeId, pokeName);

        RetrofitClient.getUserApi().toggleFavorite(favorito).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String estado = (String) response.body().get("mensaje");

                    if ("anadido".equals(estado)) {
                        Toast.makeText(PokemonDetailActivity.this, "Añadido a favoritos", Toast.LENGTH_SHORT).show();
                        btnAddFavorite.setImageResource(R.drawable.baseline_assistant_24);
                    } else {
                        Toast.makeText(PokemonDetailActivity.this, "Eliminado de favoritos", Toast.LENGTH_SHORT).show();
                        btnAddFavorite.setImageResource(R.drawable.baseline_close_24);
                    }
                } else {
                    Toast.makeText(PokemonDetailActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(PokemonDetailActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarDetalle(String id) {
        loadingSpinner.setVisibility(View.VISIBLE);
        contentScrollView.setVisibility(View.GONE);

        RetrofitClient.getUserApi().getPokemonDetail(id).enqueue(new Callback<PokemonDetailResponse>() {
            @Override
            public void onResponse(Call<PokemonDetailResponse> call, Response<PokemonDetailResponse> response) {
                loadingSpinner.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    contentScrollView.setVisibility(View.VISIBLE);
                    PokemonDetailResponse p = response.body();

                    if (p.types != null) {
                        StringBuilder tipos = new StringBuilder();
                        for (PokemonDetailResponse.TypeSlot t : p.types) {
                            if (t.type != null) tipos.append(t.type.name.toUpperCase()).append(" / ");
                        }
                        if (tipos.length() > 3) tipos.setLength(tipos.length() - 3);
                        tvTypes.setText(tipos.toString());
                    }

                    if (p.abilities != null) {
                        StringBuilder habs = new StringBuilder();
                        for (PokemonDetailResponse.AbilitySlot a : p.abilities) {
                            if (a.ability != null) {
                                habs.append("• ").append(a.ability.name);
                                if (a.isHidden) habs.append(" (Oculta)");
                                habs.append("\n");
                            }
                        }
                        tvAbilities.setText(habs.toString());
                    }

                    if (p.stats != null) {
                        for (PokemonDetailResponse.StatSlot s : p.stats) {
                            if (s.stat == null) continue;
                            int base = s.baseStat;
                            int val50;

                            if (s.stat.name.equals("hp")) {
                                val50 = (int) ((2 * base + 31) * 50 / 100.0) + 60;
                            } else {
                                val50 = (int) (((2 * base + 31) * 50 / 100.0) + 5);
                            }

                            switch (s.stat.name) {
                                case "hp": pbHP.setProgress(val50); txtHP.setText(String.valueOf(val50)); break;
                                case "attack": pbAtk.setProgress(val50); txtAtk.setText(String.valueOf(val50)); break;
                                case "defense": pbDef.setProgress(val50); txtDef.setText(String.valueOf(val50)); break;
                                case "special-attack": pbSpA.setProgress(val50); txtSpA.setText(String.valueOf(val50)); break;
                                case "special-defense": pbSpD.setProgress(val50); txtSpD.setText(String.valueOf(val50)); break;
                                case "speed": pbSpe.setProgress(val50); txtSpe.setText(String.valueOf(val50)); break;
                            }
                        }
                    }

                    String urlImagen = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/showdown/"+ p.id + ".gif";


                    Glide.with(PokemonDetailActivity.this)
                            .load(urlImagen)
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .placeholder(R.drawable.loader_shape)
                            .error(R.drawable.loader_shape)
                            .into(ivImage);
                }
            }

            @Override
            public void onFailure(Call<PokemonDetailResponse> call, Throwable t) {
                loadingSpinner.setVisibility(View.GONE);
                Toast.makeText(PokemonDetailActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static class MisEquiposActivity extends AppCompatActivity {

        private RecyclerView rvTeams;
        private EquiposAdapter adapter;
        private int userId;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_mis_equipos);

            rvTeams = findViewById(R.id.rvTeams);
            FloatingActionButton fabCreateTeam = findViewById(R.id.fabCreateTeam);

            rvTeams.setLayoutManager(new LinearLayoutManager(this));
            rvTeams.setAdapter(adapter);

            SharedPreferences prefs = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE);
            userId = prefs.getInt("CURRENT_USER_ID", -1);

            cargarEquipos();

            fabCreateTeam.setOnClickListener(v -> {
                Intent intent = new Intent(this, CrearEquipoActivity.class);
                startActivity(intent);
            });
        }

        @Override
        protected void onResume() {
            super.onResume();
            cargarEquipos();
        }

        private void cargarEquipos() {
            if (userId == -1) return;

            RetrofitClient.getUserApi().getUserTeams(userId).enqueue(new Callback<List<EquipoCompleto>>() {
                @Override
                public void onResponse(Call<List<EquipoCompleto>> call, Response<List<EquipoCompleto>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        adapter.setEquipos(response.body());
                    } else {
                        Toast.makeText(MisEquiposActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<List<EquipoCompleto>> call, Throwable t) {
                    Toast.makeText(MisEquiposActivity.this, "Fallo de red al listar equipos", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private void abrirVistaDetalleEquipo(EquipoCompleto equipo) {
            Toast.makeText(this, "Abriendo equipo: " + equipo.getNombre_equipo(), Toast.LENGTH_SHORT).show();
        }
    }
}