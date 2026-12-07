package com.sebastian.destinozero.ui.history;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.sebastian.destinozero.R;
import com.sebastian.destinozero.data.model.Match;
import com.sebastian.destinozero.databinding.ItemMatchBinding;
import com.sebastian.destinozero.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class MatchAdapter extends RecyclerView.Adapter<MatchAdapter.MatchViewHolder> {

    private final List<Match> partidas = new ArrayList<>();
    private final List<HistoricoOrganizer.Destaque> destaques = new ArrayList<>();

    @SuppressLint("NotifyDataSetChanged")
    public void atualizar(List<Match> novasPartidas) {
        partidas.clear();
        destaques.clear();
        if (novasPartidas != null) {
            partidas.addAll(novasPartidas);
        }
        destaques.addAll(HistoricoOrganizer.destaques(partidas));
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMatchBinding binding = ItemMatchBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MatchViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        holder.vincular(partidas.get(position), position + 1, destaques.get(position));
    }

    @Override
    public int getItemCount() {
        return partidas.size();
    }

    static class MatchViewHolder extends RecyclerView.ViewHolder {

        private final ItemMatchBinding binding;

        MatchViewHolder(ItemMatchBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void vincular(Match partida, int posicao, HistoricoOrganizer.Destaque destaque) {
            Context context = binding.getRoot().getContext();
            binding.tvPosicao.setText(context.getString(R.string.historico_formato_posicao, posicao));
            binding.tvJogador.setText(partida.getJogador());
            binding.tvData.setText(DateUtils.isoParaExibicao(partida.getData(),
                    context.getString(R.string.historico_data_invalida)));
            binding.tvPontuacao.setText(context.getString(R.string.historico_formato_pontos,
                    partida.getPontuacao()));
            binding.tvDuracao.setText(context.getString(R.string.historico_formato_duracao,
                    DateUtils.formatarDuracao(partida.getDuracao())));
            aplicarDestaque(context, destaque);
        }

        private void aplicarDestaque(Context context, HistoricoOrganizer.Destaque destaque) {
            int corFundo;
            int corMedalha;
            switch (destaque) {
                case OURO:
                    corFundo = R.color.medalha_ouro_fundo;
                    corMedalha = R.color.medalha_ouro;
                    break;
                case PRATA:
                    corFundo = R.color.medalha_prata_fundo;
                    corMedalha = R.color.medalha_prata;
                    break;
                case BRONZE:
                    corFundo = R.color.medalha_bronze_fundo;
                    corMedalha = R.color.medalha_bronze;
                    break;
                default:
                    corFundo = R.color.superficie_espaco;
                    corMedalha = 0;
                    break;
            }
            int corBorda = corMedalha != 0 ? corMedalha : R.color.borda_espaco;
            int corPontuacao = corMedalha != 0 ? corMedalha : R.color.texto_primario;
            binding.cardPartida.setCardBackgroundColor(ContextCompat.getColor(context, corFundo));
            binding.cardPartida.setStrokeColor(ContextCompat.getColor(context, corBorda));
            binding.tvPontuacao.setTextColor(ContextCompat.getColor(context, corPontuacao));
            binding.ivTrofeu.setVisibility(
                    destaque == HistoricoOrganizer.Destaque.OURO ? View.VISIBLE : View.GONE);
        }
    }
}
