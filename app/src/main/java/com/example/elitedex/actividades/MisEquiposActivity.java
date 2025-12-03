package com.example.elitedex.actividades;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.elitedex.R;
import com.example.elitedex.adaptadores.EquiposAdapter;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.data.dto.VotoDTO;
import com.example.elitedex.pokemon.EquipoCompleto;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MisEquiposActivity extends AppCompatActivity {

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

        adapter = new EquiposAdapter(
                this::abrirVistaDetalleEquipo,
                this::eliminarEquipo,
                this::publicarEquipo
        );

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
                    Toast.makeText(MisEquiposActivity.this, "Error cargando equipos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<EquipoCompleto>> call, Throwable t) {
                Toast.makeText(MisEquiposActivity.this, "Fallo de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void abrirVistaDetalleEquipo(EquipoCompleto equipo) {
        Intent intent = new Intent(this, CrearEquipoActivity.class);
        intent.putExtra("EDIT_MODE", true);
        intent.putExtra("TEAM_ID", equipo.getId_equipo());
        intent.putExtra("TEAM_NAME", equipo.getNombre_equipo());

        java.util.ArrayList<String> nombres = new java.util.ArrayList<>();
        if (equipo.getPokemons() != null) {
            for (com.example.elitedex.data.entity.PokemonEntidad p : equipo.getPokemons()) {
                nombres.add(p.getNombre_pokemon());
            }
        }
        intent.putStringArrayListExtra("TEAM_POKES", nombres);

        startActivity(intent);
    }

    private void eliminarEquipo(int idEquipo) {
        RetrofitClient.getUserApi().deleteTeam(idEquipo).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MisEquiposActivity.this, "Equipo eliminado", Toast.LENGTH_SHORT).show();
                    cargarEquipos();
                } else {
                    android.util.Log.e("DELETE_FAIL", "Servidor respondió con código: " + response.code());
                    Toast.makeText(MisEquiposActivity.this, "No se pudo eliminar (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(MisEquiposActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void publicarEquipo(int idEquipo) {
        int userId = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE).getInt("CURRENT_USER_ID", -1);
        if (userId == -1) return;

        VotoDTO voto = new VotoDTO();
        voto.setId_usuario(userId);
        voto.setId_equipo(idEquipo);
        voto.setVoto(1);

        RetrofitClient.getUserApi().registrarVoto(voto).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() || response.code() == 409) {
                    Toast.makeText(MisEquiposActivity.this, "¡Equipo publicado!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MisEquiposActivity.this, "Error al publicar: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(MisEquiposActivity.this, "Fallo de red al publicar", Toast.LENGTH_SHORT).show();
            }
        });
    }
}