package com.sebastian.destinozero.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.sebastian.destinozero.R;
import com.sebastian.destinozero.data.local.PrefsManager;
import com.sebastian.destinozero.databinding.ActivityMainBinding;
import com.sebastian.destinozero.ui.history.HistoryActivity;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new PrefsManager(this);
        binding.etApelido.setText(prefs.getApelido());

        binding.btnJogar.setOnClickListener(v -> jogar());
        binding.btnHistorico.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        binding.btnSom.setOnClickListener(v -> alternarSom());
        mostrarEstadoSom(prefs.isSomAtivo());
    }

    private void alternarSom() {
        boolean ativo = !prefs.isSomAtivo();
        prefs.salvarSomAtivo(ativo);
        mostrarEstadoSom(ativo);
    }

    private void mostrarEstadoSom(boolean ativo) {
        binding.btnSom.setImageResource(ativo ? R.drawable.ic_som_ligado : R.drawable.ic_som_desligado);
        binding.btnSom.setContentDescription(getString(
                ativo ? R.string.menu_som_desligar : R.string.menu_som_ligar));
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.tvRecorde.setText(getString(R.string.menu_formato_recorde, prefs.getRecorde()));
    }

    private void jogar() {
        String texto = binding.etApelido.getText().toString().trim();
        String jogador;
        if (texto.isEmpty()) {
            jogador = getString(R.string.menu_apelido_padrao);
        } else {
            int erro = validarApelido(texto);
            if (erro != 0) {
                binding.etApelido.setError(getString(erro,
                        getResources().getInteger(R.integer.apelido_min),
                        getResources().getInteger(R.integer.apelido_max)));
                binding.etApelido.requestFocus();
                return;
            }
            jogador = texto;
        }
        binding.etApelido.setError(null);
        prefs.salvarApelido(texto);

        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameActivity.EXTRA_JOGADOR, jogador);
        startActivity(intent);
    }

    private int validarApelido(String apelido) {
        int minimo = getResources().getInteger(R.integer.apelido_min);
        int maximo = getResources().getInteger(R.integer.apelido_max);
        if (apelido.length() < minimo || apelido.length() > maximo) {
            return R.string.menu_erro_apelido_tamanho;
        }
        for (int i = 0; i < apelido.length(); i++) {
            char c = apelido.charAt(i);
            boolean permitido = Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-';
            if (!permitido) {
                return R.string.menu_erro_apelido_caractere;
            }
        }
        return 0;
    }
}
