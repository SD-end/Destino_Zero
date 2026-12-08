package com.sebastian.destinozero.game;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

public class SpaceBackground {

    private final Bitmap[] partes;
    private final int larguraParte;
    private final int alturaParte;
    private final float alturaTotalFonte;
    private final int corEscurecimento;
    private final Paint paintParte = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect origem = new Rect();
    private final RectF destino = new RectF();

    private float larguraTela;
    private float alturaTela;
    private float escala;
    private float deslocamentoFonte;

    private SpaceBackground(Bitmap[] partes, int corEscurecimento) {
        this.partes = partes;
        this.larguraParte = partes[0].getWidth();
        this.alturaParte = partes[0].getHeight();
        this.alturaTotalFonte = (float) alturaParte * partes.length;
        this.corEscurecimento = corEscurecimento;
    }

    public static SpaceBackground carregar(Resources resources, int[] idsPartes, int corEscurecimento) {
        if (idsPartes.length == 0) {
            return null;
        }
        BitmapFactory.Options opcoes = new BitmapFactory.Options();
        opcoes.inScaled = false;
        Bitmap[] partes = new Bitmap[idsPartes.length];
        for (int i = 0; i < idsPartes.length; i++) {
            partes[i] = BitmapFactory.decodeResource(resources, idsPartes[i], opcoes);
            boolean invalida = partes[i] == null
                    || partes[i].getWidth() != partes[0].getWidth()
                    || partes[i].getHeight() != partes[0].getHeight();
            if (invalida) {
                reciclar(partes);
                return null;
            }
        }
        return new SpaceBackground(partes, corEscurecimento);
    }

    private static void reciclar(Bitmap[] partes) {
        for (Bitmap parte : partes) {
            if (parte != null) {
                parte.recycle();
            }
        }
    }

    public void configurarTela(float largura, float altura) {
        larguraTela = largura;
        alturaTela = altura;
        escala = largura / larguraParte;
    }

    public void reiniciar() {
        deslocamentoFonte = 0f;
    }

    public void atualizar(float dt, float telasPorSegundo) {
        if (escala <= 0f) {
            return;
        }
        float avancoFonte = telasPorSegundo * alturaTela * dt / escala;
        deslocamentoFonte = (deslocamentoFonte + avancoFonte) % alturaTotalFonte;
    }

    public boolean desenhar(Canvas canvas) {
        if (escala <= 0f) {
            return false;
        }
        float fonte = (alturaTotalFonte - alturaTela / escala - deslocamentoFonte) % alturaTotalFonte;
        if (fonte < 0f) {
            fonte += alturaTotalFonte;
        }
        float yTela = 0f;
        for (int desenhos = 0; desenhos <= partes.length && yTela < alturaTela; desenhos++) {
            int indice = (int) (fonte / alturaParte);
            if (indice >= partes.length) {
                indice = 0;
                fonte = 0f;
            }
            float dentroDaParte = fonte - (float) indice * alturaParte;
            float restanteFonte = (alturaTela - yTela) / escala;
            int origemTopo = (int) dentroDaParte;
            int origemBase = Math.min(alturaParte, (int) Math.ceil(dentroDaParte + restanteFonte));
            float destinoTopo = yTela - (dentroDaParte - origemTopo) * escala;
            origem.set(0, origemTopo, larguraParte, origemBase);
            destino.set(0f, destinoTopo, larguraTela, destinoTopo + (origemBase - origemTopo) * escala);
            canvas.drawBitmap(partes[indice], origem, destino, paintParte);

            yTela += (alturaParte - dentroDaParte) * escala;
            fonte = (float) (indice + 1) * alturaParte;
        }
        canvas.drawColor(corEscurecimento);
        return true;
    }
}
