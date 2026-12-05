package com.sebastian.destinozero.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.sebastian.destinozero.R;

import java.util.Random;

public class GameView extends View {

    private static final String TAG = "GameView";
    private static final float NANOS_POR_S = 1_000_000_000f;

    private final Random random = new Random();
    private final GameWorld mundo;
    private final float[] centrosFaixas = new float[GameConfig.NUM_FAIXAS];

    private final int corFundo;
    private final Paint paintLinhaFaixa = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintAvisoNivel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] textosNivel = new String[GameConfig.NIVEL_MAXIMO + 1];
    private final float amplitudeTremorPx;
    private Bitmap naveAtual;

    private boolean rodando = false;
    private boolean partidaIniciada = false;
    private long ultimoQuadroNs = 0L;

    public GameView(Context context) {
        this(context, null);
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        corFundo = ContextCompat.getColor(context, R.color.fundo_espaco);

        paintLinhaFaixa.setColor(ContextCompat.getColor(context, R.color.linha_faixa));
        paintLinhaFaixa.setStrokeWidth(dp(GameConfig.LINHA_FAIXA_LARGURA_DP));

        paintAvisoNivel.setColor(ContextCompat.getColor(context, R.color.aviso_nivel));
        paintAvisoNivel.setTextAlign(Paint.Align.CENTER);
        paintAvisoNivel.setTypeface(Typeface.DEFAULT_BOLD);
        paintAvisoNivel.setTextSize(sp(GameConfig.TEXTO_NIVEL_TAMANHO_SP));

        Paint corpoAsteroide = new Paint(Paint.ANTI_ALIAS_FLAG);
        corpoAsteroide.setColor(ContextCompat.getColor(context, R.color.asteroide_corpo));
        Paint bordaAsteroide = new Paint(Paint.ANTI_ALIAS_FLAG);
        bordaAsteroide.setColor(ContextCompat.getColor(context, R.color.asteroide_borda));
        bordaAsteroide.setStyle(Paint.Style.STROKE);
        bordaAsteroide.setStrokeWidth(dp(GameConfig.BORDA_ASTEROIDE_DP));

        Paint nucleoOrb = new Paint(Paint.ANTI_ALIAS_FLAG);
        nucleoOrb.setColor(ContextCompat.getColor(context, R.color.orb_nucleo));
        Paint haloOrb = new Paint(Paint.ANTI_ALIAS_FLAG);
        haloOrb.setColor(ContextCompat.getColor(context, R.color.orb_halo));

        Paint paintTexto = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintTexto.setColor(ContextCompat.getColor(context, R.color.texto_flutuante));
        paintTexto.setTextAlign(Paint.Align.CENTER);
        paintTexto.setTypeface(Typeface.DEFAULT_BOLD);
        paintTexto.setTextSize(sp(GameConfig.TEXTO_FLUTUANTE_TAMANHO_SP));

        for (int n = GameConfig.NIVEL_MINIMO; n <= GameConfig.NIVEL_MAXIMO; n++) {
            textosNivel[n] = context.getString(R.string.jogo_aviso_nivel, n);
        }
        amplitudeTremorPx = dp(GameConfig.TREMOR_AMPLITUDE_DP);

        String textoOrb = context.getString(R.string.jogo_texto_orb, GameConfig.PONTOS_POR_ORB);
        mundo = new GameWorld(random, corpoAsteroide, bordaAsteroide, nucleoOrb, haloOrb,
                paintTexto, textoOrb);
    }

    public void setGameListener(GameListener listener) {
        mundo.setListener(listener);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w == 0 || h == 0) {
            return;
        }
        float larguraFaixa = (float) w / GameConfig.NUM_FAIXAS;
        for (int i = 0; i < GameConfig.NUM_FAIXAS; i++) {
            centrosFaixas[i] = larguraFaixa * (i + 0.5f);
        }

        int larguraNave = Math.max(1, (int) (larguraFaixa * GameConfig.NAVE_LARGURA_FRACAO_FAIXA));
        Bitmap naveEscalada = carregarNave(larguraNave);
        if (naveEscalada == null) {
            Log.e(TAG, "Nao foi possivel carregar a imagem da nave.");
            return;
        }

        mundo.configurarTela(w, h, centrosFaixas, naveEscalada,
                dp(GameConfig.TEXTO_FLUTUANTE_SUBIDA_DP));
        if (naveAtual != null && naveAtual != naveEscalada) {
            naveAtual.recycle();
        }
        naveAtual = naveEscalada;

        if (!partidaIniciada) {
            partidaIniciada = true;
            mundo.reiniciar();
        }
    }

    private Bitmap carregarNave(int larguraAlvo) {
        BitmapFactory.Options opcoes = new BitmapFactory.Options();
        opcoes.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(getResources(), R.drawable.nave, opcoes);
        if (opcoes.outWidth <= 0 || opcoes.outHeight <= 0) {
            return null;
        }
        int amostra = 1;
        while (opcoes.outWidth / (amostra * 2) >= larguraAlvo) {
            amostra *= 2;
        }
        opcoes.inJustDecodeBounds = false;
        opcoes.inSampleSize = amostra;
        opcoes.inScaled = false;
        Bitmap original = BitmapFactory.decodeResource(getResources(), R.drawable.nave, opcoes);
        if (original == null) {
            return null;
        }
        int alturaAlvo = Math.max(1, larguraAlvo * original.getHeight() / original.getWidth());
        Bitmap escalada = Bitmap.createScaledBitmap(original, larguraAlvo, alturaAlvo, true);
        if (escalada != original) {
            original.recycle();
        }
        return escalada;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (rodando && partidaIniciada) {
            long agoraNs = System.nanoTime();
            float dt = ultimoQuadroNs == 0L ? 0f : (agoraNs - ultimoQuadroNs) / NANOS_POR_S;
            ultimoQuadroNs = agoraNs;
            dt = Math.min(dt, GameConfig.DT_MAXIMO_MS / 1000f);
            mundo.atualizar(dt);
        }

        canvas.drawColor(corFundo);
        if (partidaIniciada) {
            desenharCena(canvas);
        }

        if (mundo.isFimDeJogo()) {
            rodando = false;
        }
        if (rodando) {
            postInvalidateOnAnimation();
        }
    }

    private void desenharCena(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        canvas.save();
        float tremor = mundo.getTremorRestanteS();
        if (tremor > 0f) {
            float intensidade = tremor * 1000f / GameConfig.TREMOR_BATIDA_MS;
            float dx = (random.nextFloat() * 2f - 1f) * amplitudeTremorPx * intensidade;
            float dy = (random.nextFloat() * 2f - 1f) * amplitudeTremorPx * intensidade;
            canvas.translate(dx, dy);
        }

        for (int i = 1; i < GameConfig.NUM_FAIXAS; i++) {
            float xLinha = (float) w * i / GameConfig.NUM_FAIXAS;
            canvas.drawLine(xLinha, 0, xLinha, h, paintLinhaFaixa);
        }

        mundo.desenhar(canvas);
        canvas.restore();

        if (mundo.getAvisoNivelRestanteS() > 0f) {
            canvas.drawText(textosNivel[mundo.getNivel()], w / 2f,
                    h * GameConfig.AVISO_NIVEL_Y_FRACAO_ALTURA, paintAvisoNivel);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            if (rodando && partidaIniciada && !mundo.isFimDeJogo()) {
                int direcao = event.getX() < getWidth() / 2f ? -1 : 1;
                mundo.moverNave(direcao);
            }
            performClick();
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    public void pausar() {
        rodando = false;
    }

    public void retomar() {
        if (rodando || mundo.isFimDeJogo()) {
            return;
        }
        rodando = true;
        ultimoQuadroNs = 0L;
        postInvalidateOnAnimation();
    }

    public void reiniciarPartida() {
        mundo.reiniciar();
        rodando = false;
        retomar();
    }

    public boolean isFimDeJogo() {
        return mundo.isFimDeJogo();
    }

    @Override
    protected void onDetachedFromWindow() {
        pausar();
        super.onDetachedFromWindow();
    }

    private float dp(float valor) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, valor,
                getResources().getDisplayMetrics());
    }

    private float sp(float valor) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, valor,
                getResources().getDisplayMetrics());
    }
}
