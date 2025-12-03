package com.example.elitedex.adaptadores;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.elitedex.R;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.data.entity.EquipoRankingEntidad;
import com.example.elitedex.data.entity.PokemonEntidad;
import com.example.elitedex.pokemon.PokemonDetailResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.ViewHolder> {

    private List<EquipoRankingEntidad> rankingList = new ArrayList<>();
    private final OnVoteClickListener voteListener;

    public interface OnVoteClickListener {
        void onVoteClick(EquipoRankingEntidad equipo, int position);
    }

    public RankingAdapter(OnVoteClickListener voteListener) {
        this.voteListener = voteListener;
    }

    public void setRanking(List<EquipoRankingEntidad> list) {
        this.rankingList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ranking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EquipoRankingEntidad equipo = rankingList.get(position);

        holder.tvName.setText(equipo.getNombre_equipo());
        holder.tvCreator.setText("Por: " + equipo.getNombre_creador());
        holder.tvVotes.setText(String.valueOf(equipo.getTotal_votos()));

        if (equipo.isVotado_por_mi()) {
            holder.btnUpvote.setColorFilter(Color.parseColor("#FFD700"));
        } else {
            holder.btnUpvote.setColorFilter(Color.parseColor("#AAAAAA"));
        }

        holder.btnUpvote.setOnClickListener(v -> voteListener.onVoteClick(equipo, position));

        for (ImageView iv : holder.slots) {
            iv.setImageDrawable(null);
            iv.setBackgroundColor(0xFFF0F0F0);
        }

        List<PokemonEntidad> pokemons = equipo.getPokemons();
        if (pokemons != null) {
            for (int i = 0; i < pokemons.size() && i < 6; i++) {
                PokemonEntidad p = pokemons.get(i);
                if (p != null && p.getNombre_pokemon() != null) {
                    cargarImagenPorNombre(p.getNombre_pokemon(), holder.slots[i]);
                }
            }
        }
    }

    private void cargarImagenPorNombre(String nombre, ImageView imageView) {
        RetrofitClient.getUserApi().getPokemonDetail(nombre.toLowerCase()).enqueue(new Callback<PokemonDetailResponse>() {
            @Override
            public void onResponse(Call<PokemonDetailResponse> call, Response<PokemonDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    PokemonDetailResponse p = response.body();
                    String urlImagen = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" + p.id + ".png";

                    Glide.with(imageView.getContext())
                            .load(urlImagen)
                            .placeholder(R.drawable.loader_shape)
                            .error(R.drawable.loader_animated)
                            .into(imageView);
                }
            }
            @Override public void onFailure(Call<PokemonDetailResponse> call, Throwable t) {}
        });
    }

    @Override
    public int getItemCount() { return rankingList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCreator, tvVotes;
        ImageButton btnUpvote;
        ImageView[] slots = new ImageView[6];

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvTeamName);
            tvCreator = itemView.findViewById(R.id.tvCreatorName);
            tvVotes = itemView.findViewById(R.id.tvVoteCount);
            btnUpvote = itemView.findViewById(R.id.btnUpvote);

            slots[0] = itemView.findViewById(R.id.p1);
            slots[1] = itemView.findViewById(R.id.p2);
            slots[2] = itemView.findViewById(R.id.p3);
            slots[3] = itemView.findViewById(R.id.p4);
            slots[4] = itemView.findViewById(R.id.p5);
            slots[5] = itemView.findViewById(R.id.p6);
        }
    }
}