package com.sebastian.destinozero.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateUtilsTest {

    private static final String INVALIDA = "--/--/----";

    @Test
    public void isoParaExibicao_converteDataValida() {
        assertEquals("05/12/2026", DateUtils.isoParaExibicao("2026-12-05", INVALIDA));
        assertEquals("29/02/2024", DateUtils.isoParaExibicao("2024-02-29", INVALIDA));
        assertEquals("01/01/2000", DateUtils.isoParaExibicao("2000-01-01", INVALIDA));
    }

    @Test
    public void isoParaExibicao_naoSofreComHorarioDeVeraoAMeiaNoite() {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
            assertEquals("04/11/2018", DateUtils.isoParaExibicao("2018-11-04", INVALIDA));
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    public void isoParaExibicao_devolveTextoPadraoParaNulaOuVazia() {
        assertEquals(INVALIDA, DateUtils.isoParaExibicao(null, INVALIDA));
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("", INVALIDA));
    }

    @Test
    public void isoParaExibicao_devolveTextoPadraoParaFormatoErrado() {
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("data-ruim", INVALIDA));
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("05/12/2026", INVALIDA));
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("2026-1-5", INVALIDA));
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("2026-12-05 10:00", INVALIDA));
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("2026/12/05", INVALIDA));
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("2026-12-0a", INVALIDA));
    }

    @Test
    public void isoParaExibicao_devolveTextoPadraoParaDataInexistente() {
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("2026-13-01", INVALIDA));
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("2026-02-30", INVALIDA));
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("2025-02-29", INVALIDA));
        assertEquals(INVALIDA, DateUtils.isoParaExibicao("2026-00-10", INVALIDA));
    }

    @Test
    public void formatarDuracao_usaMinutosESegundosComDoisDigitos() {
        assertEquals("00:00", DateUtils.formatarDuracao(0));
        assertEquals("00:07", DateUtils.formatarDuracao(7));
        assertEquals("01:00", DateUtils.formatarDuracao(60));
        assertEquals("01:27", DateUtils.formatarDuracao(87));
        assertEquals("59:59", DateUtils.formatarDuracao(3599));
        assertEquals("61:01", DateUtils.formatarDuracao(3661));
    }

    @Test
    public void formatarDuracao_trataNegativoComoZero() {
        assertEquals("00:00", DateUtils.formatarDuracao(-5));
    }

    @Test
    public void hojeIso_devolveADataLocalNoFormatoIso() {
        String esperado = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
        String hoje = DateUtils.hojeIso();
        assertEquals(esperado, hoje);
        assertEquals(10, hoje.length());
        assertNotEquals(INVALIDA, DateUtils.isoParaExibicao(hoje, INVALIDA));
    }
}
