package com.sebastian.destinozero.ui.history;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.sebastian.destinozero.data.model.Match;
import com.sebastian.destinozero.ui.history.HistoricoOrganizer.Destaque;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class HistoricoOrganizerTest {

    private static Match partida(Integer id, String jogador, int pontuacao, int duracao) {
        return new Match(id, jogador, "destino-zero", "2026-12-05", pontuacao, duracao, null);
    }

    private static List<Integer> ids(List<Match> partidas) {
        List<Integer> resultado = new ArrayList<>();
        for (Match partida : partidas) {
            resultado.add(partida.getId());
        }
        return resultado;
    }

    private static List<Match> partidasDeIdsUmAte(int quantidade) {
        List<Match> partidas = new ArrayList<>();
        for (int id = 1; id <= quantidade; id++) {
            partidas.add(partida(id, "J" + id, id * 10, 30));
        }
        Collections.shuffle(partidas, new Random(42));
        return partidas;
    }

    @Test
    public void recentes_ordenaPorIdDecrescenteELimitaEmDez() {
        List<Match> recentes = HistoricoOrganizer.recentes(partidasDeIdsUmAte(15));
        assertEquals(Arrays.asList(15, 14, 13, 12, 11, 10, 9, 8, 7, 6), ids(recentes));
    }

    @Test
    public void recentes_ignoraPontuacao() {
        List<Match> partidas = Arrays.asList(
                partida(1, "A", 5000, 10),
                partida(3, "B", 10, 10),
                partida(2, "C", 900, 10));
        assertEquals(Arrays.asList(3, 2, 1), ids(HistoricoOrganizer.recentes(partidas)));
    }

    @Test
    public void top10_ordenaPorPontuacaoDecrescenteELimitaEmDez() {
        List<Match> top = HistoricoOrganizer.top10(partidasDeIdsUmAte(15));
        assertEquals(Arrays.asList(15, 14, 13, 12, 11, 10, 9, 8, 7, 6), ids(top));
        assertEquals(150, top.get(0).getPontuacao());
    }

    @Test
    public void top10_desempataPorMenorDuracao() {
        List<Match> partidas = Arrays.asList(
                partida(1, "Lento", 1000, 90),
                partida(2, "Rapido", 1000, 60),
                partida(3, "Medio", 1000, 75));
        assertEquals(Arrays.asList(2, 3, 1), ids(HistoricoOrganizer.top10(partidas)));
    }

    @Test
    public void top10_desempataPorMenorIdQuandoDuracaoIgual() {
        List<Match> partidas = Arrays.asList(
                partida(8, "C", 1200, 74),
                partida(5, "B", 1200, 74),
                partida(6, "A", 1200, 74));
        assertEquals(Arrays.asList(5, 6, 8), ids(HistoricoOrganizer.top10(partidas)));
    }

    @Test
    public void listasVaziasOuNulasDevolvemListaVazia() {
        assertTrue(HistoricoOrganizer.recentes(new ArrayList<>()).isEmpty());
        assertTrue(HistoricoOrganizer.top10(new ArrayList<>()).isEmpty());
        assertTrue(HistoricoOrganizer.recentes(null).isEmpty());
        assertTrue(HistoricoOrganizer.top10(null).isEmpty());
        assertTrue(HistoricoOrganizer.destaques(null).isEmpty());
        assertTrue(HistoricoOrganizer.destaques(new ArrayList<>()).isEmpty());
    }

    @Test
    public void itensInvalidosSaoIgnorados() {
        List<Match> partidas = Arrays.asList(
                null,
                partida(1, null, 9999, 10),
                partida(2, "", 9998, 10),
                partida(3, "   ", 9997, 10),
                partida(null, "SemId", 9996, 10),
                partida(4, "Valido", 100, 10));
        assertEquals(Collections.singletonList(4), ids(HistoricoOrganizer.recentes(partidas)));
        assertEquals(Collections.singletonList(4), ids(HistoricoOrganizer.top10(partidas)));
    }

    @Test
    public void somenteItensInvalidosResultaEmListaVazia() {
        List<Match> partidas = Arrays.asList(null, partida(1, null, 10, 10));
        assertTrue(HistoricoOrganizer.recentes(partidas).isEmpty());
        assertTrue(HistoricoOrganizer.top10(partidas).isEmpty());
    }

    @Test
    public void isValida_exigeIdEJogador() {
        assertFalse(HistoricoOrganizer.isValida(null));
        assertFalse(HistoricoOrganizer.isValida(partida(null, "A", 1, 1)));
        assertFalse(HistoricoOrganizer.isValida(partida(1, " ", 1, 1)));
        assertTrue(HistoricoOrganizer.isValida(partida(1, "A", 1, 1)));
    }

    @Test
    public void destaques_noTop10SeguemAsTresPrimeirasPosicoes() {
        List<Match> top = HistoricoOrganizer.top10(partidasDeIdsUmAte(12));
        List<Destaque> destaques = HistoricoOrganizer.destaques(top);
        assertEquals(top.size(), destaques.size());
        assertEquals(Destaque.OURO, destaques.get(0));
        assertEquals(Destaque.PRATA, destaques.get(1));
        assertEquals(Destaque.BRONZE, destaques.get(2));
        for (int i = 3; i < destaques.size(); i++) {
            assertEquals(Destaque.NENHUM, destaques.get(i));
        }
    }

    @Test
    public void destaques_naListaRecentesMarcamAsMaioresPontuacoesOndeEstiverem() {
        List<Match> recentes = Arrays.asList(
                partida(10, "A", 300, 30),
                partida(9, "B", 1500, 30),
                partida(8, "C", 200, 30),
                partida(7, "D", 900, 30),
                partida(6, "E", 1200, 30));
        List<Destaque> destaques = HistoricoOrganizer.destaques(recentes);
        assertEquals(Arrays.asList(
                Destaque.NENHUM, Destaque.OURO, Destaque.NENHUM, Destaque.BRONZE, Destaque.PRATA),
                destaques);
    }

    @Test
    public void destaques_usamOMesmoDesempateDoTop10() {
        List<Match> recentes = Arrays.asList(
                partida(8, "Hugo", 1200, 74),
                partida(7, "Eva", 1200, 80),
                partida(6, "Felipe", 1200, 74));
        List<Destaque> destaques = HistoricoOrganizer.destaques(recentes);
        assertEquals(Arrays.asList(Destaque.PRATA, Destaque.BRONZE, Destaque.OURO), destaques);
    }

    @Test
    public void destaques_comMenosDeTresItens() {
        List<Match> exibidas = Arrays.asList(partida(1, "A", 10, 5), partida(2, "B", 20, 5));
        assertEquals(Arrays.asList(Destaque.PRATA, Destaque.OURO),
                HistoricoOrganizer.destaques(exibidas));
    }

    @Test
    public void destaques_ignoramItensInvalidos() {
        List<Match> exibidas = Arrays.asList(null, partida(1, "A", 10, 5));
        assertEquals(Arrays.asList(Destaque.NENHUM, Destaque.OURO),
                HistoricoOrganizer.destaques(exibidas));
    }
}
