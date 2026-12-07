package com.sebastian.destinozero.data.model;

public class Match {

    private Integer id;
    private String jogador;
    private String grupo;
    private String data;
    private int pontuacao;
    private int duracao;
    private Boolean novoRecorde;

    public Match() {
    }

    public Match(String jogador, String grupo, String data, int pontuacao, int duracao,
                 boolean novoRecorde) {
        this(null, jogador, grupo, data, pontuacao, duracao, novoRecorde);
    }

    public Match(Integer id, String jogador, String grupo, String data, int pontuacao,
                 int duracao, Boolean novoRecorde) {
        this.id = id;
        this.jogador = jogador;
        this.grupo = grupo;
        this.data = data;
        this.pontuacao = pontuacao;
        this.duracao = duracao;
        this.novoRecorde = novoRecorde;
    }

    public Integer getId() {
        return id;
    }

    public String getJogador() {
        return jogador;
    }

    public String getGrupo() {
        return grupo;
    }

    public String getData() {
        return data;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getDuracao() {
        return duracao;
    }

    public Boolean getNovoRecorde() {
        return novoRecorde;
    }
}
