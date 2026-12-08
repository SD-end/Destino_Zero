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
import androidx.core.graphics.ColorUtils;

import com.sebastian.destinozero.R;

import java.util.Random;

public class GameView extends View {

    private static final String TAG = "GameView";
    private static final float NANOS_POR_S = 1_000_000_000f;
    private static final int ALFA_MAXIMO = 255;
    private static final int[] PARTES_FUNDO = {
            R.drawable.bg_espaco_0,
            R.drawable.bg_espaco_1,
            R.drawable.bg_espaco_2,
            R.drawable.bg_espaco_3
    };

    private final Random random = new Random();
    private final GameWorld mundo;
    private final SpaceBackground fundo;
    private final float[] centrosFaixas = new float[GameConfig.NUM_FAIXAS];

    private final int corFundo;
    private final Paint paintLinhaFaixa = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintAvisoNivel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] textosNivel = new String[GameConfig.NIVEL_MAXIMO + 1];
    private final float amplitudeTremorPx;
    private Bitmap naveAtual;
    private Bitmap asteroideAtual;
    private Bitmap orbAtual;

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
        mundo = new GameWorld(random, paintTexto, textoOrb);

        int corEscurecimento = ColorUtils.setAlphaComponent(
                ContextCompat.getColor(context, R.color.black),
                Math.round(GameConfig.FUNDO_ESCURECIMENTO_ALFA * ALFA_MAXIMO));
        fundo = SpaceBackground.carregar(getResources(), PARTES_FUNDO, corEscurecimento);
        if (fundo == null) {
            Log.e(TAG, "Nao foi possivel carregar o fundo espacial.");
        }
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
        if (fundo != null) {
            fundo.configurarTela(w, h);
        }
        float larguraFaixa = (float) w / GameConfig.NUM_FAIXAS;
        for (int i = 0; i < GameConfig.NUM_FAIXAS; i++) {
            centrosFaixas[i] = larguraFaixa * (i + 0.5f);
        }

        int larguraNave = Math.max(1, (int) (larguraFaixa * GameConfig.NAVE_LARGURA_FRACAO_FAIXA));
        int larguraAsteroide = Math.max(1, (int) (larguraFaixa
                * GameConfig.ASTEROIDE_DIAMETRO_FRACAO_FAIXA
                / GameConfig.ASTEROIDE_IMG_DIAMETRO_FRACAO_LARGURA));
        int larguraOrb = Math.max(1, (int) (larguraFaixa
                * GameConfig.ORB_DIAMETRO_FRACAO_FAIXA * GameConfig.ORB_IMG_LARGURA_FATOR));
        Bitmap naveEscalada = carregarImagemEscalada(R.drawable.nave, larguraNave);
        Bitmap asteroideEscalado = carregarImagemEscalada(R.drawable.asteroide, larguraAsteroide);
        Bitmap orbEscalado = carregarImagemEscalada(R.drawable.icone_orbe, larguraOrb);
        if (naveEscalada == null || asteroideEscalado == null || orbEscalado == null) {
            Log.e(TAG, "Nao foi possivel carregar as imagens do jogo.");
            return;
        }

        mundo.configurarTela(w, h, centrosFaixas, naveEscalada, asteroideEscalado, orbEscalado,
                dp(GameConfig.TEXTO_FLUTUANTE_SUBIDA_DP));
        reciclarSeTrocou(naveAtual, naveEscalada);
        reciclarSeTrocou(asteroideAtual, asteroideEscalado);
        reciclarSeTrocou(orbAtual, orbEscalado);
        naveAtual = naveEscalada;
        asteroideAtual = asteroideEscalado;
        orbAtual = orbEscalado;

        if (!partidaIniciada) {
            partidaIniciada = true;
            mundo.reiniciar();
        }
    }

    private static void reciclarSeTrocou(Bitmap anterior, Bitmap nova) {
        if (anterior != null && anterior != nova) {
            anterior.recycle();
        }
    }

    private Bitmap carregarImagemEscalada(int idImagem, int larguraAlvo) {
        BitmapFactory.Options opcoes = new BitmapFactory.Options();
        opcoes.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(getResources(), idImagem, opcoes);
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
        Bitmap original = BitmapFactory.decodeResource(getResources(), idImagem, opcoes);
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
            if (fundo != null && !mundo.isFimDeJogo()) {
                fundo.atualizar(dt, GameConfig.velocidadeFundoTelasPorSegundo(mundo.getNivel()));
            }
        }

        if (fundo == null || !fundo.desenhar(canvas)) {
            canvas.drawColor(corFundo);
        }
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
        if (fundo != null) {
            fundo.reiniciar();
        }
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
