package com.sebastian.destinozero.game;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.util.Log;
import android.util.SparseBooleanArray;

import com.sebastian.destinozero.R;

public class SoundManager {

    private static final String TAG = "SoundManager";
    private static final int PRIORIDADE = 1;
    private static final int SEM_REPETICAO = 0;
    private static final float TAXA_NORMAL = 1f;
    private static final int CARREGADO_SEM_ERRO = 0;
    private static final int INICIO_MS = 0;

    private final SoundPool soundPool;
    private final MediaPlayer musica;
    private final SparseBooleanArray efeitosProntos = new SparseBooleanArray();
    private final int idOrb;
    private final int idBatida;
    private final int idNivel;
    private final int idGameOver;

    private boolean musicaComErro;
    private boolean musicaTocando;
    private boolean liberado;

    public SoundManager(Context context, boolean ativo) {
        Context app = context.getApplicationContext();
        if (ativo) {
            soundPool = criarSoundPool();
            idOrb = soundPool.load(app, R.raw.sfx_orb, PRIORIDADE);
            idBatida = soundPool.load(app, R.raw.sfx_batida, PRIORIDADE);
            idNivel = soundPool.load(app, R.raw.sfx_nivel, PRIORIDADE);
            idGameOver = soundPool.load(app, R.raw.sfx_game_over, PRIORIDADE);
            musica = criarMusica(app);
        } else {
            soundPool = null;
            idOrb = 0;
            idBatida = 0;
            idNivel = 0;
            idGameOver = 0;
            musica = null;
        }
    }

    private SoundPool criarSoundPool() {
        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        SoundPool pool = new SoundPool.Builder()
                .setMaxStreams(GameConfig.SOM_MAX_STREAMS)
                .setAudioAttributes(atributos)
                .build();
        pool.setOnLoadCompleteListener((p, idEfeito, status) -> {
            if (status == CARREGADO_SEM_ERRO) {
                efeitosProntos.put(idEfeito, true);
            } else {
                Log.w(TAG, "Falha ao carregar efeito " + idEfeito + ": status " + status);
            }
        });
        return pool;
    }

    private MediaPlayer criarMusica(Context app) {
        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build();
        AudioManager audioManager = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        int sessao = audioManager.generateAudioSessionId();
        MediaPlayer player = MediaPlayer.create(app, R.raw.musica_jogo, atributos, sessao);
        if (player == null) {
            Log.w(TAG, "Nao foi possivel preparar a musica.");
            return null;
        }
        player.setLooping(true);
        player.setVolume(GameConfig.VOLUME_MUSICA, GameConfig.VOLUME_MUSICA);
        player.setOnErrorListener((mp, tipo, extra) -> {
            Log.w(TAG, "Erro na musica: " + tipo + "/" + extra);
            musicaComErro = true;
            return true;
        });
        return player;
    }

    public void tocarOrb() {
        tocarEfeito(idOrb);
    }

    public void tocarBatida() {
        tocarEfeito(idBatida);
    }

    public void tocarNivel() {
        tocarEfeito(idNivel);
    }

    public void tocarGameOver() {
        tocarEfeito(idGameOver);
    }

    private void tocarEfeito(int idEfeito) {
        if (soundPool == null || liberado || !efeitosProntos.get(idEfeito)) {
            return;
        }
        soundPool.play(idEfeito, GameConfig.VOLUME_EFEITOS, GameConfig.VOLUME_EFEITOS,
                PRIORIDADE, SEM_REPETICAO, TAXA_NORMAL);
    }

    public void tocarMusica() {
        if (musicaDisponivel() && !musicaTocando) {
            musica.start();
            musicaTocando = true;
        }
    }

    public void pausarMusica() {
        if (musicaDisponivel() && musicaTocando) {
            musica.pause();
            musicaTocando = false;
        }
    }

    public void reiniciarMusica() {
        if (!musicaDisponivel()) {
            return;
        }
        musica.seekTo(INICIO_MS);
        tocarMusica();
    }

    public void pararMusica() {
        if (!musicaDisponivel()) {
            return;
        }
        pausarMusica();
        musica.seekTo(INICIO_MS);
    }

    private boolean musicaDisponivel() {
        return musica != null && !liberado && !musicaComErro;
    }

    public void liberar() {
        if (liberado) {
            return;
        }
        liberado = true;
        efeitosProntos.clear();
        if (soundPool != null) {
            soundPool.release();
        }
        if (musica != null) {
            musica.release();
        }
    }
}
