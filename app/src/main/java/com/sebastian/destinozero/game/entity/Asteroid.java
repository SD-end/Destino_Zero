package com.sebastian.destinozero.game.entity;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import com.sebastian.destinozero.game.GameConfig;

import java.util.Random;

public class Asteroid extends Entity {

    private static final float GRAUS_VOLTA = 360f;

    private final Paint paintCorpo;
    private final Paint paintBorda;
    private final Path contorno = new Path();

    private float angulo;
    private float rotacaoGrausS;

    public Asteroid(Paint paintCorpo, Paint paintBorda) {
        this.paintCorpo = paintCorpo;
        this.paintBorda = paintBorda;
        this.fatorHitbox = GameConfig.FATOR_HITBOX;
    }

    public void configurar(float diametroPx, Random random) {
        largura = diametroPx;
        altura = diametroPx;
        float raio = diametroPx / 2f;
        contorno.reset();
        int n = GameConfig.ASTEROIDE_VERTICES;
        for (int i = 0; i < n; i++) {
            double ang = 2 * Math.PI * i / n;
            float r = raio * (GameConfig.ASTEROIDE_RAIO_MIN_FRACAO
                    + random.nextFloat() * (1f - GameConfig.ASTEROIDE_RAIO_MIN_FRACAO));
            float px = (float) (Math.cos(ang) * r);
            float py = (float) (Math.sin(ang) * r);
            if (i == 0) {
                contorno.moveTo(px, py);
            } else {
                contorno.lineTo(px, py);
            }
        }
        contorno.close();
    }

    public void ativar(int faixa, float xCentro, Random random) {
        this.faixa = faixa;
        this.x = xCentro;
        this.y = -altura / 2f;
        this.angulo = random.nextFloat() * GRAUS_VOLTA;
        this.rotacaoGrausS = (random.nextFloat() * 2f - 1f) * GameConfig.ASTEROIDE_ROTACAO_MAX_GRAUS_S;
        this.ativo = true;
        atualizarHitbox();
    }

    public void atualizar(float dt, float velocidadePx, float alturaTela) {
        y += velocidadePx * dt;
        angulo += rotacaoGrausS * dt;
        if (y - altura / 2f > alturaTela) {
            desativar();
            return;
        }
        atualizarHitbox();
    }

    @Override
    public void desenhar(Canvas canvas) {
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(angulo);
        canvas.drawPath(contorno, paintCorpo);
        canvas.drawPath(contorno, paintBorda);
        canvas.restore();
    }
}
