package com.sebastian.destinozero.game.entity;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import com.sebastian.destinozero.game.GameConfig;

public class Ship extends Entity {

    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);

    private float[] centrosFaixas;
    private Bitmap imagem;

    private float xOrigem;
    private float xDestino;
    private float tempoTrocaS;
    private boolean trocando;

    private float invulneravelRestanteS;

    public void configurar(float[] centros, float larguraPx, float yCentro, Bitmap imagem) {
        this.centrosFaixas = centros;
        this.imagem = imagem;
        this.largura = larguraPx;
        this.altura = imagem.getHeight();
        this.y = yCentro;
        this.fatorHitbox = GameConfig.FATOR_HITBOX;
        if (!ativo) {
            reiniciar();
        } else {
            trocando = false;
            x = centrosFaixas[faixa];
            atualizarHitbox();
        }
    }

    public void reiniciar() {
        faixa = GameConfig.FAIXA_INICIAL;
        trocando = false;
        invulneravelRestanteS = 0f;
        ativo = true;
        if (centrosFaixas != null) {
            x = centrosFaixas[faixa];
            atualizarHitbox();
        }
    }

    public void mover(int direcao) {
        int nova = faixa + direcao;
        if (nova < GameConfig.FAIXA_ESQUERDA || nova > GameConfig.FAIXA_DIREITA) {
            return;
        }
        faixa = nova;
        xOrigem = x;
        xDestino = centrosFaixas[faixa];
        tempoTrocaS = 0f;
        trocando = true;
    }

    public void atualizar(float dt) {
        if (trocando) {
            tempoTrocaS += dt;
            float t = tempoTrocaS * 1000f / GameConfig.TROCA_FAIXA_MS;
            if (t >= 1f) {
                t = 1f;
                trocando = false;
            }
            float suavizado = 1f - (1f - t) * (1f - t);
            x = xOrigem + (xDestino - xOrigem) * suavizado;
            atualizarHitbox();
        }
        if (invulneravelRestanteS > 0f) {
            invulneravelRestanteS = Math.max(0f, invulneravelRestanteS - dt);
        }
    }

    public void tornarInvulneravel() {
        invulneravelRestanteS = GameConfig.INVULNERABILIDADE_MS / 1000f;
    }

    public boolean isInvulneravel() {
        return invulneravelRestanteS > 0f;
    }

    @Override
    public void desenhar(Canvas canvas) {
        if (imagem == null) {
            return;
        }
        if (isInvulneravel()) {
            int fase = (int) (invulneravelRestanteS * 1000f / GameConfig.PISCAR_INTERVALO_MS);
            if (fase % 2 == 1) {
                return;
            }
        }
        canvas.drawBitmap(imagem, x - imagem.getWidth() / 2f, y - imagem.getHeight() / 2f, paint);
    }
}
