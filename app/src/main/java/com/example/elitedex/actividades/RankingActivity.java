package com.example.elitedex.actividades;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.elitedex.R;
import com.example.elitedex.adaptadores.RankingAdapter;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.data.dto.VotoDTO;
import com.example.elitedex.data.entity.EquipoRankingEntidad;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RankingActivity extends AppCompatActivity {

    private RecyclerView rvRanking;
    private RankingAdapter adapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking);

        rvRanking = findViewById(R.id.rvRanking);
        rvRanking.setLayoutManager(new LinearLayoutManager(this));

        adapter = new RankingAdapter(this::votarEquipo);
        rvRanking.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE);
        userId = prefs.getInt("CURRENT_USER_ID", -1);

        cargarRanking();
    }

    private void cargarRanking() {
        RetrofitClient.getUserApi().getRanking(userId).enqueue(new Callback<List<EquipoRankingEntidad>>() {
            @Override
            public void onResponse(Call<List<EquipoRankingEntidad>> call, Response<List<EquipoRankingEntidad>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setRanking(response.body());
                } else {
                    Toast.makeText(RankingActivity.this, "Error al cargar ranking", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<List<EquipoRankingEntidad>> call, Throwable t) {
                Toast.makeText(RankingActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void votarEquipo(EquipoRankingEntidad equipo, int position) {
        if (userId == -1) return;

        VotoDTO voto = new VotoDTO(userId, equipo.getId_equipo(), 1);

        RetrofitClient.getUserApi().toggleVote(voto).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    boolean estabaVotado = equipo.isVotado_por_mi();
                    long votosActuales = equipo.getTotal_votos();

                    equipo.setVotado_por_mi(!estabaVotado);
                    equipo.setTotal_votos(estabaVotado ? votosActuales - 1 : votosActuales + 1);

                    adapter.notifyItemChanged(position);
                    cargarRanking();
                } else {
                    Toast.makeText(RankingActivity.this, "No puedes votarte a ti mismo", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(RankingActivity.this, "Error al votar", Toast.LENGTH_SHORT).show();
            }
        });
    }
}