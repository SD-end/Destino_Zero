package com.sebastian.destinozero.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.sebastian.destinozero.R;
import com.sebastian.destinozero.data.local.PrefsManager;
import com.sebastian.destinozero.databinding.ActivityGameBinding;
import com.sebastian.destinozero.game.GameListener;
import com.sebastian.destinozero.util.DateUtils;

public class GameActivity extends AppCompatActivity implements GameListener {

    public static final String EXTRA_JOGADOR = "jogador";

    private static final String TAG = "GameActivity";

    private ActivityGameBinding binding;
    private PrefsManager prefs;
    private String jogador;
    private ImageView[] iconesVida;

    private int recordeAnterior;
    private boolean passouRecorde;
    private int corPontosNormal;
    private int corPontosRecorde;

    private AlertDialog dialogoAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new PrefsManager(this);
        jogador = getIntent().getStringExtra(EXTRA_JOGADOR);
        if (jogador == null) {
            jogador = getString(R.string.menu_apelido_padrao);
        }
        recordeAnterior = prefs.getRecorde();
        corPontosNormal = ContextCompat.getColor(this, R.color.hud_texto);
        corPontosRecorde = ContextCompat.getColor(this, R.color.hud_pontos_recorde);
        iconesVida = new ImageView[]{binding.ivVida1, binding.ivVida2, binding.ivVida3};

        binding.gameView.setGameListener(this);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                mostrarDialogoPausa();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!dialogoAberto()) {
            binding.gameView.retomar();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        binding.gameView.pausar();
    }

    @Override
    protected void onDestroy() {
        if (dialogoAberto()) {
            dialogoAtual.dismiss();
        }
        dialogoAtual = null;
        super.onDestroy();
    }

    @Override
    public void onScore(int pontos) {
        binding.tvPontos.setText(getString(R.string.hud_pontos, pontos));
        if (!passouRecorde && recordeAnterior > 0 && pontos > recordeAnterior) {
            passouRecorde = true;
            binding.tvPontos.setTextColor(corPontosRecorde);
        }
    }

    @Override
    public void onLives(int vidas) {
        for (int i = 0; i < iconesVida.length; i++) {
            iconesVida[i].setVisibility(i < vidas ? View.VISIBLE : View.INVISIBLE);
        }
    }

    @Override
    public void onLevelUp(int nivel) {
        binding.tvNivel.setText(getString(R.string.hud_nivel, nivel));
    }

    @Override
    public void onTime(int segundos) {
        binding.tvTempo.setText(DateUtils.formatarDuracao(segundos));
    }

    @Override
    public void onGameOver(int pontuacao, int duracaoSegundos) {
        boolean novoRecorde = prefs.salvarRecordeSeMaior(pontuacao);
        Log.i(TAG, "Partida encerrada: jogador=" + jogador + " pontuacao=" + pontuacao
                + " duracao=" + duracaoSegundos + "s novoRecorde=" + novoRecorde);

        binding.getRoot().post(() -> mostrarDialogoFim(pontuacao, duracaoSegundos, novoRecorde));
    }

    private void mostrarDialogoFim(int pontuacao, int duracaoSegundos, boolean novoRecorde) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        String mensagem = getString(R.string.fim_mensagem, pontuacao,
                DateUtils.formatarDuracao(duracaoSegundos));
        dialogoAtual = new AlertDialog.Builder(this)
                .setTitle(novoRecorde ? R.string.fim_titulo_recorde : R.string.fim_titulo)
                .setMessage(mensagem)
                .setCancelable(false)
                .setPositiveButton(R.string.fim_jogar_novamente, (d, w) -> jogarNovamente())
                .setNegativeButton(R.string.fim_menu, (d, w) -> {
                    dialogoAtual = null;
                    finish();
                })
                .show();
    }

    private void mostrarDialogoPausa() {
        if (binding.gameView.isFimDeJogo() || dialogoAberto()) {
            return;
        }
        binding.gameView.pausar();
        dialogoAtual = new AlertDialog.Builder(this)
                .setTitle(R.string.pausa_titulo)
                .setMessage(R.string.pausa_mensagem)
                .setCancelable(false)
                .setPositiveButton(R.string.pausa_continuar, (d, w) -> {
                    dialogoAtual = null;
                    binding.gameView.retomar();
                })
                .setNegativeButton(R.string.pausa_desistir, (d, w) -> {
                    dialogoAtual = null;
                    Log.i(TAG, "Partida abandonada pelo jogador (nao sera registrada).");
                    finish();
                })
                .show();
    }

    private void jogarNovamente() {
        dialogoAtual = null;
        recordeAnterior = prefs.getRecorde();
        passouRecorde = false;
        binding.tvPontos.setTextColor(corPontosNormal);
        binding.gameView.reiniciarPartida();
    }

    private boolean dialogoAberto() {
        return dialogoAtual != null && dialogoAtual.isShowing();
    }
}
