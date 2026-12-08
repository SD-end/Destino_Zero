package com.sebastian.destinozero.game;

public final class GameConfig {

    private GameConfig() {
    }

    public static final int NUM_FAIXAS = 3;
    public static final int FAIXA_ESQUERDA = 0;
    public static final int FAIXA_CENTRO = 1;
    public static final int FAIXA_DIREITA = 2;
    public static final int FAIXA_INICIAL = FAIXA_CENTRO;

    public static final int VIDAS_INICIAIS = 3;
    public static final long TROCA_FAIXA_MS = 120L;
    public static final long INVULNERABILIDADE_MS = 1500L;
    public static final long PISCAR_INTERVALO_MS = 100L;
    public static final long TREMOR_BATIDA_MS = 200L;
    public static final long AVISO_NIVEL_MS = 1000L;
    public static final long TEXTO_FLUTUANTE_MS = 800L;

    public static final long DT_MAXIMO_MS = 50L;

    public static final int PONTOS_POR_SEGUNDO_BASE = 10;
    public static final int PONTOS_POR_ORB = 50;

    public static final int SEGUNDOS_POR_NIVEL = 15;
    public static final int NIVEL_MINIMO = 1;
    public static final int NIVEL_MAXIMO = 10;

    public static final float VELOCIDADE_BASE_TELAS_POR_S = 0.45f;
    public static final float VELOCIDADE_INCREMENTO_POR_NIVEL = 0.12f;

    public static final long INTERVALO_LINHAS_BASE_MS = 1100L;
    public static final long INTERVALO_LINHAS_REDUCAO_POR_NIVEL_MS = 80L;
    public static final long INTERVALO_LINHAS_MINIMO_MS = 380L;

    public static final float CHANCE_PAR_INCREMENTO_POR_NIVEL = 0.08f;
    public static final float CHANCE_PAR_MAXIMA = 0.60f;
    public static final float CHANCE_ORB = 0.25f;

    public static final float NAVE_LARGURA_FRACAO_FAIXA = 0.60f;
    public static final float NAVE_Y_FRACAO_ALTURA = 0.84f;
    public static final float ASTEROIDE_DIAMETRO_FRACAO_FAIXA = 0.55f;
    public static final float ORB_DIAMETRO_FRACAO_FAIXA = 0.28f;
    public static final float FATOR_HITBOX = 0.70f;
    public static final float FATOR_HITBOX_ORB = 1.20f;

    public static final float ASTEROIDE_IMG_DIAMETRO_FRACAO_LARGURA = 1.0f;
    public static final float ASTEROIDE_IMG_CENTRO_X_FRACAO = 0.509f;
    public static final float ASTEROIDE_IMG_CENTRO_Y_FRACAO = 0.713f;

    public static final float TREMOR_AMPLITUDE_DP = 8f;
    public static final float TEXTO_FLUTUANTE_SUBIDA_DP = 60f;
    public static final float TEXTO_FLUTUANTE_TAMANHO_SP = 22f;
    public static final float TEXTO_NIVEL_TAMANHO_SP = 40f;
    public static final float AVISO_NIVEL_Y_FRACAO_ALTURA = 0.40f;
    public static final float LINHA_FAIXA_LARGURA_DP = 1f;
    public static final float ORB_IMG_LARGURA_FATOR = 1.6f;
    public static final float ORB_IMG_CENTRO_X_FRACAO = 0.488f;
    public static final float ORB_IMG_CENTRO_Y_FRACAO = 0.514f;

    public static final int POOL_ASTEROIDES = 24;
    public static final int POOL_ORBS = 12;
    public static final int POOL_TEXTOS = 8;

    public static final float FATOR_FUNDO = 0.15f;
    public static final float FUNDO_ESCURECIMENTO_ALFA = 0.45f;

    public static final float VOLUME_MUSICA = 0.4f;
    public static final float VOLUME_EFEITOS = 0.8f;
    public static final int SOM_MAX_STREAMS = 4;

    public static float velocidadeFundoTelasPorSegundo(int nivel) {
        return FATOR_FUNDO * velocidadeTelasPorSegundo(nivel);
    }

    public static int nivelPorTempo(float segundosSobrevividos) {
        if (segundosSobrevividos <= 0f) {
            return NIVEL_MINIMO;
        }
        int nivel = NIVEL_MINIMO + (int) Math.floor(segundosSobrevividos / SEGUNDOS_POR_NIVEL);
        return Math.min(nivel, NIVEL_MAXIMO);
    }

    public static float velocidadeTelasPorSegundo(int nivel) {
        return VELOCIDADE_BASE_TELAS_POR_S
                * (1f + VELOCIDADE_INCREMENTO_POR_NIVEL * (limitarNivel(nivel) - 1));
    }

    public static long intervaloLinhasMs(int nivel) {
        long intervalo = INTERVALO_LINHAS_BASE_MS
                - INTERVALO_LINHAS_REDUCAO_POR_NIVEL_MS * (limitarNivel(nivel) - 1);
        return Math.max(intervalo, INTERVALO_LINHAS_MINIMO_MS);
    }

    public static float chanceDoisAsteroides(int nivel) {
        return Math.min(CHANCE_PAR_INCREMENTO_POR_NIVEL * (limitarNivel(nivel) - 1), CHANCE_PAR_MAXIMA);
    }

    public static int pontosPorSegundo(int nivel) {
        return PONTOS_POR_SEGUNDO_BASE * limitarNivel(nivel);
    }

    public static int limitarNivel(int nivel) {
        return Math.max(NIVEL_MINIMO, Math.min(nivel, NIVEL_MAXIMO));
    }
}
