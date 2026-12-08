package com.sebastian.destinozero.data;

import android.content.Context;

import androidx.annotation.NonNull;

import com.sebastian.destinozero.R;
import com.sebastian.destinozero.data.model.JogadasResponse;
import com.sebastian.destinozero.data.model.Match;
import com.sebastian.destinozero.data.remote.ApiClient;
import com.sebastian.destinozero.data.remote.MatchApi;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MatchRepository {

    public interface RegistrarPartidaCallback {
        void onSucesso();

        void onErro(String mensagem);
    }

    public interface ListarPartidasCallback {
        void onSucesso(List<Match> partidas);

        void onErro(String mensagem);
    }

    private final Context contexto;
    private final MatchApi api;

    public MatchRepository(Context contexto) {
        this.contexto = contexto.getApplicationContext();
        this.api = ApiClient.getMatchApi();
    }

    public Call<ResponseBody> registrarPartida(Match partida, RegistrarPartidaCallback callback) {
        Call<ResponseBody> chamada = api.registrarPartida(partida);
        chamada.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call,
                                   @NonNull Response<ResponseBody> response) {
                fecharCorpoDeErro(response);
                fecharCorpo(response.body());
                if (response.isSuccessful()) {
                    callback.onSucesso();
                } else {
                    callback.onErro(mensagemDeStatus(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable erro) {
                if (!call.isCanceled()) {
                    callback.onErro(mensagemDeFalha(erro));
                }
            }
        });
        return chamada;
    }

    public Call<JogadasResponse> listarPartidas(ListarPartidasCallback callback) {
        Call<JogadasResponse> chamada = api.listarPartidas(ApiClient.GRUPO, ApiClient.LIMITE_HISTORICO);
        chamada.enqueue(new Callback<JogadasResponse>() {
            @Override
            public void onResponse(@NonNull Call<JogadasResponse> call,
                                   @NonNull Response<JogadasResponse> response) {
                fecharCorpoDeErro(response);
                if (!response.isSuccessful()) {
                    callback.onErro(mensagemDeStatus(response));
                    return;
                }
                JogadasResponse corpo = response.body();
                if (corpo == null || !corpo.isSucesso()) {
                    callback.onErro(contexto.getString(R.string.rede_erro_resposta_invalida));
                    return;
                }
                List<Match> jogadas = corpo.getJogadas();
                callback.onSucesso(jogadas != null ? jogadas : new ArrayList<>());
            }

            @Override
            public void onFailure(@NonNull Call<JogadasResponse> call, @NonNull Throwable erro) {
                if (!call.isCanceled()) {
                    callback.onErro(mensagemDeFalha(erro));
                }
            }
        });
        return chamada;
    }

    private String mensagemDeStatus(Response<?> response) {
        return contexto.getString(R.string.rede_erro_status, response.code());
    }

    private String mensagemDeFalha(Throwable erro) {
        return contexto.getString(R.string.rede_erro_conexao, String.valueOf(erro.getMessage()));
    }

    private static void fecharCorpoDeErro(Response<?> response) {
        fecharCorpo(response.errorBody());
    }

    private static void fecharCorpo(ResponseBody corpo) {
        if (corpo != null) {
            corpo.close();
        }
    }
}
