package com.sebastian.destinozero.ui.history;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.sebastian.destinozero.R;
import com.sebastian.destinozero.data.MatchRepository;
import com.sebastian.destinozero.data.model.JogadasResponse;
import com.sebastian.destinozero.data.model.Match;
import com.sebastian.destinozero.databinding.ActivityHistoryBinding;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;

public class HistoryActivity extends AppCompatActivity {

    private static final String TAG = "HistoryActivity";

    private ActivityHistoryBinding binding;
    private MatchAdapter adapter;
    private MatchRepository repository;
    private List<Match> partidasCarregadas;
    private Call<JogadasResponse> chamadaEmAndamento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new MatchAdapter();
        binding.rvPartidas.setAdapter(adapter);
        repository = new MatchRepository(this);

        binding.toggleLista.addOnButtonCheckedListener((grupo, idBotao, marcado) -> {
            if (marcado) {
                exibirListaSelecionada();
            }
        });
        binding.btnTentarNovamente.setOnClickListener(v -> carregarPartidas());
        binding.btnVoltar.setOnClickListener(v -> finish());

        carregarPartidas();
    }

    @Override
    protected void onDestroy() {
        cancelarCarregamento();
        super.onDestroy();
    }

    private void cancelarCarregamento() {
        if (chamadaEmAndamento != null) {
            chamadaEmAndamento.cancel();
            chamadaEmAndamento = null;
        }
    }

    private void carregarPartidas() {
        cancelarCarregamento();
        partidasCarregadas = null;
        mostrarCarregando();
        chamadaEmAndamento = repository.listarPartidas(new MatchRepository.ListarPartidasCallback() {
            @Override
            public void onSucesso(List<Match> partidas) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                partidasCarregadas = partidas != null ? partidas : new ArrayList<>();
                exibirListaSelecionada();
            }

            @Override
            public void onErro(String mensagem) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Log.w(TAG, "Falha ao carregar o histórico: " + mensagem);
                mostrarEstado(R.string.historico_erro, true);
            }
        });
    }

    private void exibirListaSelecionada() {
        if (partidasCarregadas == null) {
            return;
        }
        boolean top10Selecionado = binding.toggleLista.getCheckedButtonId() == R.id.btnTop10;
        List<Match> exibidas = top10Selecionado
                ? HistoricoOrganizer.top10(partidasCarregadas)
                : HistoricoOrganizer.recentes(partidasCarregadas);
        adapter.atualizar(exibidas);
        if (exibidas.isEmpty()) {
            mostrarEstado(R.string.historico_vazio, false);
            return;
        }
        binding.rvPartidas.scrollToPosition(0);
        binding.rvPartidas.setVisibility(View.VISIBLE);
        binding.pbCarregando.setVisibility(View.GONE);
        binding.layoutEstado.setVisibility(View.GONE);
    }

    private void mostrarCarregando() {
        binding.pbCarregando.setVisibility(View.VISIBLE);
        binding.rvPartidas.setVisibility(View.GONE);
        binding.layoutEstado.setVisibility(View.GONE);
    }

    private void mostrarEstado(@StringRes int mensagem, boolean permitirNovaTentativa) {
        binding.tvEstado.setText(mensagem);
        binding.btnTentarNovamente.setVisibility(permitirNovaTentativa ? View.VISIBLE : View.GONE);
        binding.layoutEstado.setVisibility(View.VISIBLE);
        binding.pbCarregando.setVisibility(View.GONE);
        binding.rvPartidas.setVisibility(View.GONE);
    }
}
