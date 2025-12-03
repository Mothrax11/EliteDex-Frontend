package com.example.elitedex.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.elitedex.R;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.data.entity.PokemonEntidad;
import com.example.elitedex.pokemon.EquipoCompleto;
import com.example.elitedex.pokemon.PokemonDetailResponse;
import com.example.elitedex.pokemon.PokemonResult;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PokemonSearchAdapter extends RecyclerView.Adapter<PokemonSearchAdapter.ViewHolder> {

    private List<PokemonResult> pokemonList = new ArrayList<>();
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(PokemonResult item);
    }

    public PokemonSearchAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setPokemonList(List<PokemonResult> list) {
        this.pokemonList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pokemon_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PokemonResult p = pokemonList.get(position);

        if (p.getName() != null && !p.getName().isEmpty()) {
            String nombre = p.getName().substring(0, 1).toUpperCase() + p.getName().substring(1);
            holder.tvName.setText(nombre);
        } else {
            holder.tvName.setText("???");
        }

        String nombre = p.getName().substring(0, 1).toUpperCase() + p.getName().substring(1);
        holder.tvName.setText(nombre);
        holder.tvId.setText("#" + p.getId());

        String urlEstatica = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/showdown/"+ p.getId() + ".gif";

        Glide.with(holder.itemView.getContext())
                .load(urlEstatica)
                .placeholder(R.drawable.loader_shape)
                .error(R.drawable.loader_shape)
                .into(holder.ivImage);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(p));

    }

    @Override
    public int getItemCount() { return pokemonList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        TextView tvId;
        ImageView ivImage;
        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvPokemonName);
            tvId = itemView.findViewById(R.id.tvPokemonId);
            ivImage = itemView.findViewById(R.id.ivPokemonImage);
        }
    }

    public static class EquiposAdapter extends RecyclerView.Adapter<EquiposAdapter.ViewHolder> {

        private List<EquipoCompleto> equipos = new ArrayList<>();

        public void setEquipos(List<EquipoCompleto> list) {
            this.equipos = list;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_equipo, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            EquipoCompleto equipo = equipos.get(position);
            holder.tvName.setText(equipo.getNombre_equipo());

            for (ImageView iv : holder.slots) {
                iv.setImageDrawable(null);
            }

            List<PokemonEntidad> pokemons = equipo.getPokemons();
            if (pokemons != null) {
                for (int i = 0; i < pokemons.size() && i < 6; i++) {
                    PokemonEntidad poke = pokemons.get(i);
                    if (poke != null && poke.getNombre_pokemon() != null) {
                        cargarImagenPorNombre(poke.getNombre_pokemon(), holder.slots[i]);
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
                        String urlImagen = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/showdown/"+ p.id + ".gif";

                        Glide.with(imageView.getContext())
                                .load(urlImagen)
                                .placeholder(R.drawable.loader_shape)
                                .error(R.drawable.pp)
                                .into(imageView);
                    }
                }
                @Override public void onFailure(Call<PokemonDetailResponse> call, Throwable t) {}
            });
        }

        @Override
        public int getItemCount() { return equipos.size(); }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName;
            ImageView[] slots = new ImageView[6];

            public ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvTeamName);
                slots[0] = itemView.findViewById(R.id.p1);
                slots[1] = itemView.findViewById(R.id.p2);
                slots[2] = itemView.findViewById(R.id.p3);
                slots[3] = itemView.findViewById(R.id.p4);
                slots[4] = itemView.findViewById(R.id.p5);
                slots[5] = itemView.findViewById(R.id.p6);
            }
        }
    }
}