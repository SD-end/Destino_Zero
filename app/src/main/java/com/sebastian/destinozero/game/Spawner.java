package com.sebastian.destinozero.game;

import java.util.Random;

public class Spawner {

    public static final int SEM_ORB = -1;

    private final Random random;
    private float acumuladoS;

    public final boolean[] asteroidesNaLinha = new boolean[GameConfig.NUM_FAIXAS];
    public int faixaOrb = SEM_ORB;

    public Spawner(Random random) {
        this.random = random;
    }

    public void reiniciar() {
        acumuladoS = 0f;
        faixaOrb = SEM_ORB;
    }

    public boolean atualizar(float dt, int nivel) {
        acumuladoS += dt;
        float intervaloS = GameConfig.intervaloLinhasMs(nivel) / 1000f;
        if (acumuladoS < intervaloS) {
            return false;
        }
        acumuladoS -= intervaloS;
        sortearLinha(nivel);
        return true;
    }

    private void sortearLinha(int nivel) {
        for (int i = 0; i < GameConfig.NUM_FAIXAS; i++) {
            asteroidesNaLinha[i] = false;
        }

        if (random.nextFloat() < GameConfig.chanceDoisAsteroides(nivel)) {
            int livre = random.nextInt(GameConfig.NUM_FAIXAS);
            for (int i = 0; i < GameConfig.NUM_FAIXAS; i++) {
                asteroidesNaLinha[i] = i != livre;
            }
        } else {
            asteroidesNaLinha[random.nextInt(GameConfig.NUM_FAIXAS)] = true;
        }

        faixaOrb = SEM_ORB;
        if (random.nextFloat() < GameConfig.CHANCE_ORB) {
            faixaOrb = sortearFaixaLivre();
        }
    }

    private int sortearFaixaLivre() {
        int livres = 0;
        for (int i = 0; i < GameConfig.NUM_FAIXAS; i++) {
            if (!asteroidesNaLinha[i]) {
                livres++;
            }
        }
        int escolhida = random.nextInt(livres);
        for (int i = 0; i < GameConfig.NUM_FAIXAS; i++) {
            if (!asteroidesNaLinha[i]) {
                if (escolhida == 0) {
                    return i;
                }
                escolhida--;
            }
        }
        return SEM_ORB;
    }
}
