package com.example.elitedex.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.elitedex.R;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.pokemon.EquipoCompleto;
import com.example.elitedex.data.entity.PokemonEntidad;
import com.example.elitedex.pokemon.PokemonDetailResponse;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EquiposAdapter extends RecyclerView.Adapter<EquiposAdapter.ViewHolder> {

    private List<EquipoCompleto> equipos = new ArrayList<>();
    private final OnItemClickListener listener;
    private final OnDeleteClickListener deleteListener;
    private final OnPublishClickListener publishListener;

    public interface OnItemClickListener {
        void onItemClick(EquipoCompleto equipo);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(int idEquipo);
    }

    public interface OnPublishClickListener {
        void onPublishClick(int idEquipo);
    }

    public EquiposAdapter(OnItemClickListener clickListener, OnDeleteClickListener deleteListener, OnPublishClickListener publishListener) {
        this.publishListener = publishListener;
        this.deleteListener = deleteListener;
        this.listener = clickListener;
    }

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
        holder.itemView.setOnClickListener(v -> listener.onItemClick(equipo));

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

        holder.itemView.setOnClickListener(v -> listener.onItemClick(equipo));
        holder.btnDelete.setOnClickListener(v -> {
            deleteListener.onDeleteClick(equipo.getId_equipo());
        });

        holder.btnPublish.setOnClickListener(v -> {
            publishListener.onPublishClick(equipo.getId_equipo());
        });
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
        ImageButton btnDelete;
        ImageView[] slots = new ImageView[6];
        ImageButton btnPublish;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvTeamName);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnPublish = itemView.findViewById(R.id.btnPublish);
            slots[0] = itemView.findViewById(R.id.p1);
            slots[1] = itemView.findViewById(R.id.p2);
            slots[2] = itemView.findViewById(R.id.p3);
            slots[3] = itemView.findViewById(R.id.p4);
            slots[4] = itemView.findViewById(R.id.p5);
            slots[5] = itemView.findViewById(R.id.p6);
        }
    }
}