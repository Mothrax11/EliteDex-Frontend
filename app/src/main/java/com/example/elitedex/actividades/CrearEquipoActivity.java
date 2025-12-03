package com.example.elitedex.actividades;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.elitedex.R;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.data.dto.EquipoDTO;
import com.example.elitedex.data.dto.RecomendacionDTO;
import com.example.elitedex.data.entity.EquipoEntidad;
import com.example.elitedex.pokemon.PokemonDetailResponse;
import com.example.elitedex.pokemon.PokemonListResponse;
import com.example.elitedex.pokemon.PokemonResult;
import com.example.elitedex.adaptadores.PokemonSearchAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CrearEquipoActivity extends AppCompatActivity {

    private EditText etTeamName;
    private ImageView[] slots = new ImageView[6];
    ImageButton btnRecommend;
    private PokemonResult[] selectedPokemons = new PokemonResult[6];

    private boolean isEditMode = false;
    private int teamIdToEdit = -1;

    private List<PokemonResult> listaMaestra = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_equipo);

        etTeamName = findViewById(R.id.etTeamName);

        slots[0] = findViewById(R.id.slot1);
        slots[1] = findViewById(R.id.slot2);
        slots[2] = findViewById(R.id.slot3);
        slots[3] = findViewById(R.id.slot4);
        slots[4] = findViewById(R.id.slot5);
        slots[5] = findViewById(R.id.slot6);

        Button btnSave = findViewById(R.id.btnSaveTeam);
        btnRecommend = findViewById(R.id.btnRecommend);
        descargarListaPokemon();

        isEditMode = getIntent().getBooleanExtra("EDIT_MODE", false);

        if (isEditMode) {
            teamIdToEdit = getIntent().getIntExtra("TEAM_ID", -1);
            String nombreTraido = getIntent().getStringExtra("TEAM_NAME");
            ArrayList<String> pokesTraidos = getIntent().getStringArrayListExtra("TEAM_POKES");

            if (nombreTraido != null) {
                etTeamName.setText(nombreTraido);
            }
            btnSave.setText("Actualizar Equipo");

            if (pokesTraidos != null) {
                for (int i = 0; i < pokesTraidos.size() && i < 6; i++) {
                    String nombrePoke = pokesTraidos.get(i);
                    cargarYSeleccionarPokemon(i, nombrePoke);
                }
            }
        }

        for (int i = 0; i < 6; i++) {
            int index = i;
            if (slots[i] != null) {
                slots[i].setOnClickListener(v -> mostrarBuscador(index));
            }
        }

        btnSave.setOnClickListener(v -> {
            if (isEditMode) {
                actualizarEquipo();
            } else {
                guardarEquipo();
            }
        });

        if (!isEditMode) {
            btnRecommend.setVisibility(View.GONE);
        }

        btnRecommend.setOnClickListener(v -> pedirRecomendacion());
    }

    private void pedirRecomendacion() {
        if (teamIdToEdit == -1) return;

        Toast.makeText(this, "Analizando equipo...", Toast.LENGTH_SHORT).show();

        RetrofitClient.getUserApi().getTeamRecommendation(teamIdToEdit).enqueue(new Callback<RecomendacionDTO>() {
            @Override
            public void onResponse(Call<RecomendacionDTO> call, Response<RecomendacionDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mostrarPopupRecomendacion(response.body());
                } else {
                    Toast.makeText(CrearEquipoActivity.this, "Error al analizar", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<RecomendacionDTO> call, Throwable t) {
                Toast.makeText(CrearEquipoActivity.this, "Fallo de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarPopupRecomendacion(RecomendacionDTO datos) {
        StringBuilder mensaje = new StringBuilder();
        mensaje.append(datos.getAnalisis()).append("\n\n");
        mensaje.append("⚠️ Tipos peligrosos para tu equipo:\n");

        for (String tipo : datos.getTiposRecomendados()) {
            mensaje.append("- ").append(tipo.toUpperCase()).append("\n");
        }
        mensaje.append("\nConsejo: ¡Busca Pokémon que resistan o ganen a estos tipos!");

        new android.app.AlertDialog.Builder(this)
                .setTitle("Análisis de Cobertura")
                .setMessage(mensaje.toString())
                .setPositiveButton("Entendido", (d, w) -> d.dismiss())
                .show();
    }

    private void descargarListaPokemon() {
        RetrofitClient.getUserApi().getAllPokemonFromBackend().enqueue(new Callback<PokemonListResponse>() {
            @Override
            public void onResponse(Call<PokemonListResponse> call, Response<PokemonListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaMaestra = response.body().getResults();
                }
            }
            @Override public void onFailure(Call<PokemonListResponse> call, Throwable t) {}
        });
    }

    private void cargarYSeleccionarPokemon(int slotIndex, String nombre) {
        if (nombre == null || nombre.isEmpty()) return;
        if (slots[slotIndex] == null) return;

        RetrofitClient.getUserApi().getPokemonDetail(nombre.toLowerCase()).enqueue(new Callback<PokemonDetailResponse>() {
            @Override
            public void onResponse(Call<PokemonDetailResponse> call, Response<PokemonDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    PokemonDetailResponse p = response.body();

                    PokemonResult reconstructed = new PokemonResult();
                    reconstructed.setName(p.name);
                    reconstructed.setUrl("https://pokeapi.co/api/v2/pokemon/" + p.id + "/");

                    selectedPokemons[slotIndex] = reconstructed;

                    if (slots[slotIndex] != null) {
                        slots[slotIndex].setPadding(0,0,0,0);
                        String urlImg = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" + p.id + ".png";

                        Glide.with(CrearEquipoActivity.this)
                                .load(urlImg)
                                .into(slots[slotIndex]);
                    }
                }
            }
            @Override public void onFailure(Call<PokemonDetailResponse> call, Throwable t) {}
        });
    }

    private void mostrarBuscador(int slotIndex) {
        if (listaMaestra.isEmpty()) {
            Toast.makeText(this, "Cargando lista...", Toast.LENGTH_SHORT).show();
            return;
        }

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_search_pokemon);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

        SearchView sv = dialog.findViewById(R.id.searchViewDialog);
        RecyclerView rv = dialog.findViewById(R.id.rvDialogResults);
        Button btnClose = dialog.findViewById(R.id.btnCloseDialog);

        rv.setLayoutManager(new LinearLayoutManager(this));
        PokemonSearchAdapter adapter = new PokemonSearchAdapter(pokemon -> {
            seleccionarPokemon(slotIndex, pokemon);
            dialog.dismiss();
        });
        rv.setAdapter(adapter);

        adapter.setPokemonList(listaMaestra);

        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { return false; }
            @Override
            public boolean onQueryTextChange(String newText) {
                List<PokemonResult> filtrados = new ArrayList<>();
                String busqueda = newText.toLowerCase().trim();
                for (PokemonResult p : listaMaestra) {
                    if (p.getName().toLowerCase().contains(busqueda)) filtrados.add(p);
                }
                adapter.setPokemonList(filtrados);
                return true;
            }
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void seleccionarPokemon(int slotIndex, PokemonResult pokemon) {
        selectedPokemons[slotIndex] = pokemon;

        if (slots[slotIndex] != null) {
            slots[slotIndex].setPadding(0,0,0,0);
            Glide.with(this).load(pokemon.getImageUrl()).into(slots[slotIndex]);
        }
    }

    private void guardarEquipo() {
        String nombreEquipo = etTeamName.getText().toString();
        if (nombreEquipo.isEmpty()) {
            etTeamName.setError("Pon un nombre");
            return;
        }

        List<String> nombresParaEnviar = new ArrayList<>();
        for (PokemonResult p : selectedPokemons) {
            if (p != null) nombresParaEnviar.add(p.getName());
        }

        if (nombresParaEnviar.isEmpty()) {
            Toast.makeText(this, "Elige al menos 1 Pokémon", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("CURRENT_USER_ID", -1);

        if (userId == -1) return;

        EquipoDTO equipoDTO = new EquipoDTO(nombreEquipo, userId, nombresParaEnviar);

        RetrofitClient.getUserApi().createTeam(equipoDTO).enqueue(new Callback<EquipoEntidad>() {
            @Override
            public void onResponse(Call<EquipoEntidad> call, Response<EquipoEntidad> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(CrearEquipoActivity.this, "¡Equipo guardado!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(CrearEquipoActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<EquipoEntidad> call, Throwable t) {
                Toast.makeText(CrearEquipoActivity.this, "Fallo de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void actualizarEquipo() {
        String nombreEquipo = etTeamName.getText().toString();
        if (nombreEquipo.isEmpty()) {
            etTeamName.setError("Pon un nombre");
            return;
        }

        List<String> nombresParaEnviar = new ArrayList<>();
        for (PokemonResult p : selectedPokemons) {
            if (p != null) nombresParaEnviar.add(p.getName());
        }

        SharedPreferences prefs = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("CURRENT_USER_ID", -1);

        EquipoDTO equipoDTO = new EquipoDTO(nombreEquipo, userId, nombresParaEnviar);

        RetrofitClient.getUserApi().updateTeam(teamIdToEdit, equipoDTO).enqueue(new Callback<EquipoEntidad>() {
            @Override
            public void onResponse(Call<EquipoEntidad> call, Response<EquipoEntidad> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(CrearEquipoActivity.this, "Equipo actualizado", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(CrearEquipoActivity.this, "Error actualizando", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<EquipoEntidad> call, Throwable t) {}
        });
    }
}