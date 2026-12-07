package com.sebastian.destinozero.game.entity;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.sebastian.destinozero.game.GameConfig;

public class Orb extends Entity {

    private Bitmap imagem;
    private float deslocamentoEsquerdaPx;
    private float deslocamentoTopoPx;

    public Orb() {
        this.fatorHitbox = GameConfig.FATOR_HITBOX_ORB;
    }

    public void configurar(float diametroPx, Bitmap imagem) {
        largura = diametroPx;
        altura = diametroPx;
        this.imagem = imagem;
        deslocamentoEsquerdaPx = imagem.getWidth() * GameConfig.ORB_IMG_CENTRO_X_FRACAO;
        deslocamentoTopoPx = imagem.getHeight() * GameConfig.ORB_IMG_CENTRO_Y_FRACAO;
    }

    public void ativar(int faixa, float xCentro) {
        this.faixa = faixa;
        this.x = xCentro;
        this.y = -altura / 2f;
        this.ativo = true;
        atualizarHitbox();
    }

    public void atualizar(float dt, float velocidadePx, float alturaTela) {
        y += velocidadePx * dt;
        if (y - deslocamentoTopoPx > alturaTela) {
            desativar();
            return;
        }
        atualizarHitbox();
    }

    @Override
    public void desenhar(Canvas canvas) {
        canvas.drawBitmap(imagem, x - deslocamentoEsquerdaPx, y - deslocamentoTopoPx, null);
    }
}
