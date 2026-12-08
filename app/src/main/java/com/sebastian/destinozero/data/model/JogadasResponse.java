package com.sebastian.destinozero.data.model;

import java.util.List;

public class JogadasResponse {

    private boolean sucesso;
    private List<Match> jogadas;

    public JogadasResponse() {
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public List<Match> getJogadas() {
        return jogadas;
    }
}
