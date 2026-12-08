package com.sebastian.destinozero.data.local;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

import com.sebastian.destinozero.util.DateUtils;

public class PrefsManager {

    private static final String ARQUIVO = "destinozero_prefs";
    private static final String CHAVE_RECORDE = "high_score";
    private static final String CHAVE_DATA_RECORDE = "high_score_date";
    private static final String CHAVE_APELIDO = "player_nick";
    private static final String CHAVE_SOM_ATIVO = "som_ativo";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    public int getRecorde() {
        return prefs.getInt(CHAVE_RECORDE, 0);
    }

    @SuppressLint("ApplySharedPref")
    public boolean salvarRecordeSeMaior(int pontuacao) {
        if (pontuacao <= getRecorde()) {
            return false;
        }
        prefs.edit()
                .putInt(CHAVE_RECORDE, pontuacao)
                .putString(CHAVE_DATA_RECORDE, DateUtils.hojeIso())
                .commit();
        return true;
    }

    public String getApelido() {
        return prefs.getString(CHAVE_APELIDO, "");
    }

    public void salvarApelido(String apelido) {
        prefs.edit().putString(CHAVE_APELIDO, apelido).apply();
    }

    public boolean isSomAtivo() {
        return prefs.getBoolean(CHAVE_SOM_ATIVO, true);
    }

    public void salvarSomAtivo(boolean ativo) {
        prefs.edit().putBoolean(CHAVE_SOM_ATIVO, ativo).apply();
    }
}
