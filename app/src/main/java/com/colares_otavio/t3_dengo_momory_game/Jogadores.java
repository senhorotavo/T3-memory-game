package com.colares_otavio.t3_dengo_momory_game;

import java.io.Serializable;

/**
 * Classe responsável por armazenar e gerenciar os nomes dos jogadores do jogo de memória.
 */
public class Jogadores implements Serializable {
    private String nomeJogador1;
    private String nomeJogador2;

    public Jogadores() {
        this.nomeJogador1 = "Jogador 1";
        this.nomeJogador2 = "Jogador 2";
    }

    public Jogadores(String nomeJogador1, String nomeJogador2) {
        setNomeJogador1(nomeJogador1);
        setNomeJogador2(nomeJogador2);
    }

    public String getNomeJogador1() {
        return nomeJogador1;
    }

    public void setNomeJogador1(String nomeJogador1) {
        if (nomeJogador1 != null && !nomeJogador1.trim().isEmpty()) {
            this.nomeJogador1 = nomeJogador1.trim();
        } else {
            this.nomeJogador1 = "Jogador 1";
        }
    }

    public String getNomeJogador2() {
        return nomeJogador2;
    }

    public void setNomeJogador2(String nomeJogador2) {
        if (nomeJogador2 != null && !nomeJogador2.trim().isEmpty()) {
            this.nomeJogador2 = nomeJogador2.trim();
        } else {
            this.nomeJogador2 = "Jogador 2";
        }
    }

    public String getNomeJogadorAtual(int currentPlayer) {
        return (currentPlayer == 1) ? nomeJogador1 : nomeJogador2;
    }
}
