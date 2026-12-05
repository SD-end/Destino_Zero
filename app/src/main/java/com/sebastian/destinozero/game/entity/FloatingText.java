package com.sebastian.destinozero.game.entity;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.sebastian.destinozero.game.GameConfig;

public class FloatingText extends Entity {

    private static final int ALFA_OPACO = 255;

    private final Paint paint;
    private String texto = "";
    private float yInicial;
    private float subidaPx;
    private float decorridoS;

    public FloatingText(Paint paint) {
        this.paint = paint;
    }

    public void ativar(String texto, float x, float y, float subidaPx) {
        this.texto = texto;
        this.x = x;
        this.y = y;
        this.yInicial = y;
        this.subidaPx = subidaPx;
        this.decorridoS = 0f;
        this.ativo = true;
    }

    public void atualizar(float dt) {
        decorridoS += dt;
        float progresso = decorridoS * 1000f / GameConfig.TEXTO_FLUTUANTE_MS;
        if (progresso >= 1f) {
            desativar();
            return;
        }
        y = yInicial - subidaPx * progresso;
    }

    @Override
    public void desenhar(Canvas canvas) {
        float progresso = decorridoS * 1000f / GameConfig.TEXTO_FLUTUANTE_MS;
        paint.setAlpha((int) (ALFA_OPACO * (1f - Math.min(progresso, 1f))));
        canvas.drawText(texto, x, y, paint);
        paint.setAlpha(ALFA_OPACO);
    }
}
