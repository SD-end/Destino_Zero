package com.sebastian.destinozero.game.entity;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.sebastian.destinozero.game.GameConfig;

public class Orb extends Entity {

    private final Paint paintNucleo;
    private final Paint paintHalo;

    public Orb(Paint paintNucleo, Paint paintHalo) {
        this.paintNucleo = paintNucleo;
        this.paintHalo = paintHalo;
        this.fatorHitbox = GameConfig.FATOR_HITBOX_ORB;
    }

    public void configurar(float diametroPx) {
        largura = diametroPx;
        altura = diametroPx;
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
        if (y - altura / 2f > alturaTela) {
            desativar();
            return;
        }
        atualizarHitbox();
    }

    @Override
    public void desenhar(Canvas canvas) {
        float raio = largura / 2f;
        canvas.drawCircle(x, y, raio * GameConfig.ORB_HALO_FATOR, paintHalo);
        canvas.drawCircle(x, y, raio, paintNucleo);
    }
}
