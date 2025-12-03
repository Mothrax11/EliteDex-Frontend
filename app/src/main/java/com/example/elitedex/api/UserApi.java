package com.example.elitedex.api;

import com.example.elitedex.data.dto.RecomendacionDTO;
import com.example.elitedex.data.dto.VotoDTO;
import com.example.elitedex.data.dto.EquipoDTO;
import com.example.elitedex.data.dto.FavoritoDTO;
import com.example.elitedex.data.dto.PokemonDTO;
import com.example.elitedex.data.entity.EquipoEntidad;
import com.example.elitedex.data.entity.FavoritoEntidad;
import com.example.elitedex.data.dto.LoginDTO;
import com.example.elitedex.pokemon.EquipoCompleto;
import com.example.elitedex.pokemon.PokemonDetailResponse;
import com.example.elitedex.pokemon.PokemonListResponse;
import com.example.elitedex.data.dto.RegistroDTO;
import com.example.elitedex.data.entity.EquipoRankingEntidad;
import com.example.elitedex.pokemon.PokemonResult;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import java.util.List;
import java.util.Map;

public interface UserApi {

    @POST("/auth/register")
    Call<Map<String, Object>> registerUser(@Body RegistroDTO user);

    @POST("/auth/login")
    Call<Map<String, Object>> loginUser(@Body LoginDTO credentials);

    @GET("/pokemon/todos")
    Call<PokemonListResponse> getAllPokemonFromBackend();

    @GET("/pokemon/detalle/{id}")
    Call<PokemonDetailResponse> getPokemonDetail(@Path("id") String id);

    @POST("/favoritos/add")
    Call<Map<String, Object>> addFavorite(@Body FavoritoDTO favorite);

    @GET("/favoritos/user/{idUsuario}")
    Call<List<FavoritoEntidad>> listFavorites(@Path("idUsuario") int idUsuario);

    @Multipart
    @POST("/auth/upload-logo/{id}")
    Call<Map<String, String>> uploadLogo( @Path("id") int idUsuario, @Part MultipartBody.Part file);

    @GET("/equipo/user/{idUsuario}")
    Call<List<EquipoCompleto>> getUserTeams(@Path("idUsuario") int idUsuario);

    @POST("/equipo/crear")
    Call<EquipoEntidad> createTeam(@Body EquipoDTO equipo);

    @POST("/pokemon/crear")
    Call<Map<String, Object>> addPokemonToTeam(@Body PokemonDTO pokemon);

    @PUT("/equipo/actualizar/{id}")
    Call<EquipoEntidad> updateTeam(@Path("id") int id, @Body EquipoDTO equipo);

    @DELETE("/equipo/eliminar/{id}")
    Call<Map<String, String>> deleteTeam(@Path("id") int id);

    @POST("/votos/publicar")
    Call<Map<String, Object>> registrarVoto(@Body VotoDTO voto);

    @GET("/equipo/ranking/{idUsuario}")
    Call<List<EquipoRankingEntidad>> getRanking(@Path("idUsuario") int idUsuario);

    @POST("/votos/toggle")
    Call<Map<String, String>> toggleVote(@Body com.example.elitedex.data.dto.VotoDTO voto);

    @POST("/favoritos/toggle")
    Call<Map<String, Object>> toggleFavorite(@Body FavoritoDTO favorite);

    @GET("/pokemon/todos-con-tipos")
    Call<List<PokemonResult>> getAllPokemonWithTypes();

    @GET("/equipo/recomendar/{id}")
    Call<RecomendacionDTO> getTeamRecommendation(@Path("id") int idEquipo);


}