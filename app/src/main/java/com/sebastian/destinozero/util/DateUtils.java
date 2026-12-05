package com.sebastian.destinozero.util;

import java.util.Locale;

public final class DateUtils {

    private static final int SEGUNDOS_POR_MINUTO = 60;

    private DateUtils() {
    }

    public static String formatarDuracao(int segundos) {
        int total = Math.max(0, segundos);
        return String.format(Locale.ROOT, "%02d:%02d",
                total / SEGUNDOS_POR_MINUTO, total % SEGUNDOS_POR_MINUTO);
    }
}
