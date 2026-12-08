package com.sebastian.destinozero.data.remote;

import com.sebastian.destinozero.data.model.JogadasResponse;
import com.sebastian.destinozero.data.model.Match;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface MatchApi {

    @POST("jogadas.php")
    Call<ResponseBody> registrarPartida(@Body Match partida);

    @GET("jogadas.php")
    Call<JogadasResponse> listarPartidas(@Query("grupo") String grupo, @Query("limite") int limite);
}
