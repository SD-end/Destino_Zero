package com.sebastian.destinozero.game;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.Log;

import com.sebastian.destinozero.game.entity.Asteroid;
import com.sebastian.destinozero.game.entity.FloatingText;
import com.sebastian.destinozero.game.entity.Orb;
import com.sebastian.destinozero.game.entity.Ship;

import java.util.Random;

public class GameWorld {

    private static final String TAG = "GameWorld";

    private final Random random;
    private final Spawner spawner;
    private final Ship nave = new Ship();
    private final Asteroid[] asteroides = new Asteroid[GameConfig.POOL_ASTEROIDES];
    private final Orb[] orbs = new Orb[GameConfig.POOL_ORBS];
    private final FloatingText[] textos = new FloatingText[GameConfig.POOL_TEXTOS];
    private final String textoOrb;

    private GameListener listener;

    private float[] centrosFaixas;
    private float alturaTela;
    private float subidaTextoPx;

    private float tempoS;
    private int segundosInteiros;
    private int nivel;
    private int pontos;
    private int vidas;
    private boolean fimDeJogo;
    private float tremorRestanteS;
    private float avisoNivelRestanteS;
    private boolean notificarTudo;

    public GameWorld(Random random, Paint paintTexto, String textoOrb) {
        this.random = random;
        this.spawner = new Spawner(random);
        this.textoOrb = textoOrb;
        for (int i = 0; i < asteroides.length; i++) {
            asteroides[i] = new Asteroid();
        }
        for (int i = 0; i < orbs.length; i++) {
            orbs[i] = new Orb();
        }
        for (int i = 0; i < textos.length; i++) {
            textos[i] = new FloatingText(paintTexto);
        }
    }

    public void setListener(GameListener listener) {
        this.listener = listener;
    }

    public void configurarTela(float larguraTela, float altura, float[] centros,
                               Bitmap imagemNave, Bitmap imagemAsteroide, Bitmap imagemOrb,
                               float subidaTexto) {
        this.centrosFaixas = centros;
        this.alturaTela = altura;
        this.subidaTextoPx = subidaTexto;
        float larguraFaixa = larguraTela / GameConfig.NUM_FAIXAS;

        nave.configurar(centros, imagemNave.getWidth(),
                altura * GameConfig.NAVE_Y_FRACAO_ALTURA, imagemNave);

        float diametroAsteroide =
                imagemAsteroide.getWidth() * GameConfig.ASTEROIDE_IMG_DIAMETRO_FRACAO_LARGURA;
        for (Asteroid a : asteroides) {
            a.configurar(diametroAsteroide, imagemAsteroide);
        }
        float diametroOrb = larguraFaixa * GameConfig.ORB_DIAMETRO_FRACAO_FAIXA;
        for (Orb o : orbs) {
            o.configurar(diametroOrb, imagemOrb);
        }
    }

    public void reiniciar() {
        tempoS = 0f;
        segundosInteiros = 0;
        nivel = GameConfig.NIVEL_MINIMO;
        pontos = 0;
        vidas = GameConfig.VIDAS_INICIAIS;
        fimDeJogo = false;
        tremorRestanteS = 0f;
        avisoNivelRestanteS = GameConfig.AVISO_NIVEL_MS / 1000f;
        spawner.reiniciar();
        nave.reiniciar();
        for (Asteroid a : asteroides) {
            a.desativar();
        }
        for (Orb o : orbs) {
            o.desativar();
        }
        for (FloatingText t : textos) {
            t.desativar();
        }
        notificarTudo = true;
    }

    public void atualizar(float dt) {
        if (notificarTudo) {
            notificarTudo = false;
            if (listener != null) {
                listener.onScore(pontos);
                listener.onLives(vidas);
                listener.onLevelUp(nivel);
                listener.onTime(segundosInteiros);
            }
        }
        if (fimDeJogo) {
            return;
        }

        atualizarTempoEPontos(dt);

        if (spawner.atualizar(dt, nivel)) {
            gerarLinha();
        }

        float velocidadePx = GameConfig.velocidadeTelasPorSegundo(nivel) * alturaTela;

        nave.atualizar(dt);
        for (Asteroid a : asteroides) {
            if (a.isAtivo()) {
                a.atualizar(dt, velocidadePx, alturaTela);
            }
        }
        for (Orb o : orbs) {
            if (o.isAtivo()) {
                o.atualizar(dt, velocidadePx, alturaTela);
            }
        }
        for (FloatingText t : textos) {
            if (t.isAtivo()) {
                t.atualizar(dt);
            }
        }

        verificarColisoes();

        if (tremorRestanteS > 0f) {
            tremorRestanteS = Math.max(0f, tremorRestanteS - dt);
        }
        if (avisoNivelRestanteS > 0f) {
            avisoNivelRestanteS = Math.max(0f, avisoNivelRestanteS - dt);
        }
    }

    private void atualizarTempoEPontos(float dt) {
        tempoS += dt;
        boolean mudouPontos = false;
        while (tempoS >= segundosInteiros + 1) {
            segundosInteiros++;
            pontos += GameConfig.pontosPorSegundo(nivel);
            mudouPontos = true;
            if (listener != null) {
                listener.onTime(segundosInteiros);
            }
        }
        if (mudouPontos && listener != null) {
            listener.onScore(pontos);
        }

        int novoNivel = GameConfig.nivelPorTempo(tempoS);
        if (novoNivel != nivel) {
            nivel = novoNivel;
            avisoNivelRestanteS = GameConfig.AVISO_NIVEL_MS / 1000f;
            if (listener != null) {
                listener.onLevelUp(nivel);
            }
        }
    }

    private void gerarLinha() {
        for (int faixa = 0; faixa < GameConfig.NUM_FAIXAS; faixa++) {
            if (spawner.asteroidesNaLinha[faixa]) {
                Asteroid livre = pegarAsteroideLivre();
                if (livre != null) {
                    livre.ativar(faixa, centrosFaixas[faixa]);
                }
            }
        }
        if (spawner.faixaOrb != Spawner.SEM_ORB) {
            Orb livre = pegarOrbLivre();
            if (livre != null) {
                livre.ativar(spawner.faixaOrb, centrosFaixas[spawner.faixaOrb]);
            }
        }
    }

    private void verificarColisoes() {
        if (!nave.isInvulneravel()) {
            for (Asteroid a : asteroides) {
                if (a.isAtivo() && RectF.intersects(nave.getHitbox(), a.getHitbox())) {
                    sofrerBatida(a);
                    break;
                }
            }
        }
        if (fimDeJogo) {
            return;
        }
        for (Orb o : orbs) {
            if (o.isAtivo() && RectF.intersects(nave.getHitbox(), o.getHitbox())) {
                coletarOrb(o);
            }
        }
    }

    private void sofrerBatida(Asteroid asteroide) {
        asteroide.desativar();
        vidas--;
        tremorRestanteS = GameConfig.TREMOR_BATIDA_MS / 1000f;
        nave.tornarInvulneravel();
        if (listener != null) {
            listener.onShipHit();
            listener.onLives(vidas);
        }
        if (vidas <= 0) {
            fimDeJogo = true;
            Log.i(TAG, "Fim de jogo: pontuacao=" + pontos + " duracao=" + segundosInteiros + "s nivel=" + nivel);
            if (listener != null) {
                listener.onGameOver(pontos, segundosInteiros);
            }
        }
    }

    private void coletarOrb(Orb orb) {
        orb.desativar();
        pontos += GameConfig.PONTOS_POR_ORB;
        FloatingText texto = pegarTextoLivre();
        if (texto != null) {
            texto.ativar(textoOrb, orb.getX(), orb.getY(), subidaTextoPx);
        }
        if (listener != null) {
            listener.onOrbCollected();
            listener.onScore(pontos);
        }
    }

    private Asteroid pegarAsteroideLivre() {
        for (Asteroid a : asteroides) {
            if (!a.isAtivo()) {
                return a;
            }
        }
        return null;
    }

    private Orb pegarOrbLivre() {
        for (Orb o : orbs) {
            if (!o.isAtivo()) {
                return o;
            }
        }
        return null;
    }

    private FloatingText pegarTextoLivre() {
        for (FloatingText t : textos) {
            if (!t.isAtivo()) {
                return t;
            }
        }
        return null;
    }

    public void desenhar(Canvas canvas) {
        for (Orb o : orbs) {
            if (o.isAtivo()) {
                o.desenhar(canvas);
            }
        }
        for (Asteroid a : asteroides) {
            if (a.isAtivo()) {
                a.desenhar(canvas);
            }
        }
        nave.desenhar(canvas);
        for (FloatingText t : textos) {
            if (t.isAtivo()) {
                t.desenhar(canvas);
            }
        }
    }

    public void moverNave(int direcao) {
        if (!fimDeJogo) {
            nave.mover(direcao);
        }
    }

    public boolean isFimDeJogo() {
        return fimDeJogo;
    }

    public int getNivel() {
        return nivel;
    }

    public float getTremorRestanteS() {
        return tremorRestanteS;
    }

    public float getAvisoNivelRestanteS() {
        return avisoNivelRestanteS;
    }
}
