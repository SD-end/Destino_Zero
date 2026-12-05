package com.sebastian.destinozero.game.entity;

import android.graphics.Canvas;
import android.graphics.RectF;

public abstract class Entity {

    protected float x;
    protected float y;
    protected float largura;
    protected float altura;
    protected int faixa;

    protected boolean ativo;

    protected float fatorHitbox = 1f;

    private final RectF hitbox = new RectF();

    protected void atualizarHitbox() {
        float meiaLargura = largura * fatorHitbox / 2f;
        float meiaAltura = altura * fatorHitbox / 2f;
        hitbox.set(x - meiaLargura, y - meiaAltura, x + meiaLargura, y + meiaAltura);
    }

    public abstract void desenhar(Canvas canvas);

    public RectF getHitbox() {
        return hitbox;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void desativar() {
        ativo = false;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getAltura() {
        return altura;
    }

    public int getFaixa() {
        return faixa;
    }
}
