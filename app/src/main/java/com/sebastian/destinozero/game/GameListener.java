package com.sebastian.destinozero.game;

public interface GameListener {

    void onScore(int pontos);

    void onLives(int vidas);

    void onLevelUp(int nivel);

    void onTime(int segundos);

    void onGameOver(int pontuacao, int duracaoSegundos);
}
