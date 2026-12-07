package com.sebastian.destinozero.util;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class DateUtils {

    private static final int SEGUNDOS_POR_MINUTO = 60;
    private static final String FORMATO_ISO = "yyyy-MM-dd";
    private static final String FORMATO_EXIBICAO = "dd/MM/yyyy";
    private static final int TAMANHO_DATA_ISO = 10;
    private static final int POSICAO_HIFEN_MES = 4;
    private static final int POSICAO_HIFEN_DIA = 7;
    private static final String FUSO_CONVERSAO = "UTC";

    private DateUtils() {
    }

    public static String formatarDuracao(int segundos) {
        int total = Math.max(0, segundos);
        return String.format(Locale.ROOT, "%02d:%02d",
                total / SEGUNDOS_POR_MINUTO, total % SEGUNDOS_POR_MINUTO);
    }

    public static String hojeIso() {
        return new SimpleDateFormat(FORMATO_ISO, Locale.ROOT).format(new Date());
    }

    public static String isoParaExibicao(String dataIso, String textoSeInvalida) {
        if (!temFormatoIso(dataIso)) {
            return textoSeInvalida;
        }
        SimpleDateFormat leitura = criarFormatoUtc(FORMATO_ISO);
        ParsePosition posicao = new ParsePosition(0);
        Date data = leitura.parse(dataIso, posicao);
        if (data == null || posicao.getIndex() != dataIso.length()) {
            return textoSeInvalida;
        }
        return criarFormatoUtc(FORMATO_EXIBICAO).format(data);
    }

    private static boolean temFormatoIso(String texto) {
        if (texto == null || texto.length() != TAMANHO_DATA_ISO) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            boolean posicaoDeHifen = i == POSICAO_HIFEN_MES || i == POSICAO_HIFEN_DIA;
            boolean valido = posicaoDeHifen ? c == '-' : c >= '0' && c <= '9';
            if (!valido) {
                return false;
            }
        }
        return true;
    }

    private static SimpleDateFormat criarFormatoUtc(String padrao) {
        SimpleDateFormat formato = new SimpleDateFormat(padrao, Locale.ROOT);
        formato.setLenient(false);
        formato.setTimeZone(TimeZone.getTimeZone(FUSO_CONVERSAO));
        return formato;
    }
}
