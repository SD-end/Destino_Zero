package com.sebastian.destinozero.data.remote;

import android.util.Log;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {

    public static final String BASE_URL = "https://ferdinandizdoom.com/trabalho_final/api/";
    public static final String GRUPO = "destino-zero";
    public static final int LIMITE_HISTORICO = 200;

    private static final String TAG_HTTP = "HTTP";
    private static final long TIMEOUT_SEGUNDOS = 10;
    private static final int TAMANHO_MAXIMO_LINHA_LOG = 4000;

    private static MatchApi matchApi;

    private ApiClient() {
    }

    public static synchronized MatchApi getMatchApi() {
        if (matchApi == null) {
            matchApi = criarRetrofit().create(MatchApi.class);
        }
        return matchApi;
    }

    private static Retrofit criarRetrofit() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor(ApiClient::logarEmPartes);
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient cliente = new OkHttpClient.Builder()
                .callTimeout(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                .connectTimeout(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(cliente)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    private static void logarEmPartes(String mensagem) {
        if (mensagem.isEmpty()) {
            Log.d(TAG_HTTP, mensagem);
            return;
        }
        for (int inicio = 0; inicio < mensagem.length(); inicio += TAMANHO_MAXIMO_LINHA_LOG) {
            int fim = Math.min(inicio + TAMANHO_MAXIMO_LINHA_LOG, mensagem.length());
            Log.d(TAG_HTTP, mensagem.substring(inicio, fim));
        }
    }
}
