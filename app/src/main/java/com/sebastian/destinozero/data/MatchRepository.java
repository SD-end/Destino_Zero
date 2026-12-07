package com.sebastian.destinozero.data;

import android.content.Context;

import com.sebastian.destinozero.R;
import com.sebastian.destinozero.data.model.Match;

import java.util.List;

public class MatchRepository {

    public interface ListarPartidasCallback {
        void onSucesso(List<Match> partidas);

        void onErro(String mensagem);
    }

    private final Context contexto;

    public MatchRepository(Context contexto) {
        this.contexto = contexto.getApplicationContext();
    }

    public void listarPartidas(ListarPartidasCallback callback) {
        callback.onErro(contexto.getString(R.string.historico_indisponivel));
    }
}
