package com.sebastian.destinozero.ui.history;

import com.sebastian.destinozero.data.model.Match;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class HistoricoOrganizer {

    public static final int LIMITE_LISTA = 10;

    public enum Destaque {
        NENHUM, OURO, PRATA, BRONZE
    }

    private static final Destaque[] DESTAQUES_DO_PODIO = {
            Destaque.OURO, Destaque.PRATA, Destaque.BRONZE
    };

    private static final Comparator<Match> MAIS_RECENTE_PRIMEIRO =
            (a, b) -> Integer.compare(b.getId(), a.getId());

    private static final Comparator<Match> MELHOR_PONTUACAO_PRIMEIRO = (a, b) -> {
        int porPontuacao = Integer.compare(b.getPontuacao(), a.getPontuacao());
        if (porPontuacao != 0) {
            return porPontuacao;
        }
        int porDuracao = Integer.compare(a.getDuracao(), b.getDuracao());
        if (porDuracao != 0) {
            return porDuracao;
        }
        return Integer.compare(a.getId(), b.getId());
    };

    private HistoricoOrganizer() {
    }

    public static List<Match> recentes(List<Match> partidas) {
        return ordenarELimitar(partidas, MAIS_RECENTE_PRIMEIRO);
    }

    public static List<Match> top10(List<Match> partidas) {
        return ordenarELimitar(partidas, MELHOR_PONTUACAO_PRIMEIRO);
    }

    public static List<Destaque> destaques(List<Match> exibidas) {
        List<Destaque> resultado = new ArrayList<>();
        if (exibidas == null) {
            return resultado;
        }
        List<Integer> indicesValidos = new ArrayList<>();
        for (int i = 0; i < exibidas.size(); i++) {
            resultado.add(Destaque.NENHUM);
            if (isValida(exibidas.get(i))) {
                indicesValidos.add(i);
            }
        }
        Collections.sort(indicesValidos, (indiceA, indiceB) ->
                MELHOR_PONTUACAO_PRIMEIRO.compare(exibidas.get(indiceA), exibidas.get(indiceB)));
        int quantidade = Math.min(DESTAQUES_DO_PODIO.length, indicesValidos.size());
        for (int lugar = 0; lugar < quantidade; lugar++) {
            resultado.set(indicesValidos.get(lugar), DESTAQUES_DO_PODIO[lugar]);
        }
        return resultado;
    }

    public static boolean isValida(Match partida) {
        return partida != null
                && partida.getId() != null
                && partida.getJogador() != null
                && !partida.getJogador().trim().isEmpty();
    }

    private static List<Match> ordenarELimitar(List<Match> partidas, Comparator<Match> ordem) {
        List<Match> validas = new ArrayList<>();
        if (partidas == null) {
            return validas;
        }
        for (Match partida : partidas) {
            if (isValida(partida)) {
                validas.add(partida);
            }
        }
        Collections.sort(validas, ordem);
        if (validas.size() > LIMITE_LISTA) {
            return new ArrayList<>(validas.subList(0, LIMITE_LISTA));
        }
        return validas;
    }
}
