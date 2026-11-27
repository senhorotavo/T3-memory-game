package com.colares_otavio.t3_dengo_momory_game;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    // Variáveis para controlar a transparência (0.0f = 100% transparente, 1.0f = 100% opaco)
    private static final float TRANSPARENCIA_FUNDO = 0.8f;
    private static final float TRANSPARENCIA_TITULO = 0.85f;

    private static final int[] BUTTON_IDS = {
            R.id.button1, R.id.button2, R.id.button3, R.id.button4, R.id.button5,
            R.id.button6, R.id.button7, R.id.button8, R.id.button9, R.id.button10,
            R.id.button11, R.id.button12, R.id.button13, R.id.button14, R.id.button15,
            R.id.button16, R.id.button17, R.id.button18, R.id.button19, R.id.button20,
            R.id.button21, R.id.button22, R.id.button23, R.id.button24, R.id.button25,
            R.id.button26, R.id.button27, R.id.button28, R.id.button29, R.id.button30
    };

    private TextView tvPlayer1, tvPlayer2;
    private Button btnReiniciar;
    private Jogadores jogadores;
    private int score1 = 0, score2 = 0;
    private int currentPlayer = 1;

    // Lógica do jogo
    private ArrayList<Integer> cardsDeck;
    private boolean[] matchedCards = new boolean[30];
    private ImageButton firstButton = null;
    private ImageButton secondButton = null;
    private int firstCardValue = -1;
    private int secondCardValue = -1;
    private boolean isProcessing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Aplica a transparência no plano de fundo do aplicativo
        ScrollView rootScrollView = findViewById(R.id.rootScrollView);
        if (rootScrollView != null && rootScrollView.getBackground() != null) {
            int alphaValue = Math.round(255 * TRANSPARENCIA_FUNDO);
            rootScrollView.getBackground().mutate().setAlpha(alphaValue);
        }

        // Aplica a transparência na caixa do título do jogo
        TextView tvGameTitle = findViewById(R.id.tvGameTitle);
        if (tvGameTitle != null && tvGameTitle.getBackground() != null) {
            int alphaTitulo = Math.round(255 * TRANSPARENCIA_TITULO);
            tvGameTitle.getBackground().mutate().setAlpha(alphaTitulo);
        }

        tvPlayer1 = findViewById(R.id.tvPlayer1);
        tvPlayer2 = findViewById(R.id.tvPlayer2);

        btnReiniciar = findViewById(R.id.btn_reiniciar);
        btnReiniciar.setOnClickListener(v -> reiniciarJogo());

        Button btnSair = findViewById(R.id.btnSair);
        if (btnSair != null) {
            btnSair.setOnClickListener(v -> exibirResultadoFinal());
        }

        conectarBotoes();

        if (savedInstanceState != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                jogadores = savedInstanceState.getSerializable("jogadores", Jogadores.class);
            } else {
                //noinspection deprecation
                jogadores = (Jogadores) savedInstanceState.getSerializable("jogadores");
            }
            if (jogadores == null) {
                jogadores = new Jogadores();
            }
            score1 = savedInstanceState.getInt("score1", 0);
            score2 = savedInstanceState.getInt("score2", 0);
            currentPlayer = savedInstanceState.getInt("currentPlayer", 1);
            cardsDeck = savedInstanceState.getIntegerArrayList("cardsDeck");
            matchedCards = savedInstanceState.getBooleanArray("matchedCards");
            if (matchedCards == null) {
                matchedCards = new boolean[30];
            }
            restaurarEstadoJogo();
        } else {
            jogadores = new Jogadores();
            btnReiniciar.setVisibility(View.GONE);
            iniciarBaralho();
            solicitarNomesJogadores();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable("jogadores", jogadores);
        outState.putInt("score1", score1);
        outState.putInt("score2", score2);
        outState.putInt("currentPlayer", currentPlayer);
        outState.putIntegerArrayList("cardsDeck", cardsDeck);
        outState.putBooleanArray("matchedCards", matchedCards);
    }

    private void solicitarNomesJogadores() {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_nomes_jogadores, null);

        EditText etJogador1 = dialogView.findViewById(R.id.etNomeJogador1);
        EditText etJogador2 = dialogView.findViewById(R.id.etNomeJogador2);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .setPositiveButton(R.string.btn_iniciar_jogo, (dialog, which) -> {
                    String nome1 = etJogador1.getText().toString();
                    String nome2 = etJogador2.getText().toString();

                    jogadores.setNomeJogador1(nome1);
                    jogadores.setNomeJogador2(nome2);

                    atualizarPlacarUI();
                    updateTurnUI();
                })
                .show();
    }

    private void exibirResultadoFinal() {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_placar_final, null);

        TextView tvVencedor = dialogView.findViewById(R.id.tvResultadoVencedor);
        TextView tvDetalhe1 = dialogView.findViewById(R.id.tvDetalheJogador1);
        TextView tvDetalhe2 = dialogView.findViewById(R.id.tvDetalheJogador2);

        String msgVencedor;
        if (score1 > score2) {
            msgVencedor = getString(R.string.vitoria_jogador_format, jogadores.getNomeJogador1());
        } else if (score2 > score1) {
            msgVencedor = getString(R.string.vitoria_jogador_format, jogadores.getNomeJogador2());
        } else {
            msgVencedor = getString(R.string.jogo_empatou_msg);
        }

        tvVencedor.setText(msgVencedor);
        tvDetalhe1.setText(getString(R.string.detalhe_pares_format, jogadores.getNomeJogador1(), score1));
        tvDetalhe2.setText(getString(R.string.detalhe_pares_format, jogadores.getNomeJogador2(), score2));

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .setPositiveButton(R.string.btn_jogar_novamente, (dialog, which) -> reiniciarJogo())
                .setNegativeButton(R.string.btn_exit, (dialog, which) -> finish())
                .show();
    }

    private void atualizarPlacarUI() {
        tvPlayer1.setText(getString(R.string.player_score_name_format, jogadores.getNomeJogador1(), score1));
        tvPlayer2.setText(getString(R.string.player_score_name_format, jogadores.getNomeJogador2(), score2));
    }

    private void iniciarBaralho() {
        cardsDeck = new ArrayList<>();
        matchedCards = new boolean[30];

        int[] imagensDasCartas = {
                R.drawable.img1, R.drawable.img2, R.drawable.img3, R.drawable.img4, R.drawable.img5,
                R.drawable.img6, R.drawable.img7, R.drawable.img8, R.drawable.img9, R.drawable.img10,
                R.drawable.img11, R.drawable.img12, R.drawable.img13, R.drawable.img14, R.drawable.img15
        };

        for (int imagem : imagensDasCartas) {
            cardsDeck.add(imagem);
            cardsDeck.add(imagem);
        }

        Collections.shuffle(cardsDeck);
    }

    private void conectarBotoes() {
        for (int i = 0; i < BUTTON_IDS.length; i++) {
            ImageButton btn = findViewById(BUTTON_IDS[i]);
            if (btn != null) {
                btn.setTag(i);
                btn.setBackgroundResource(R.drawable.verso);
                btn.setOnClickListener(this::onCardClicked);
            }
        }
    }

    private void restaurarEstadoJogo() {
        atualizarPlacarUI();
        updateTurnUI();

        for (int i = 0; i < BUTTON_IDS.length; i++) {
            ImageButton btn = findViewById(BUTTON_IDS[i]);
            if (btn != null && cardsDeck != null && i < cardsDeck.size()) {
                if (matchedCards[i]) {
                    btn.setBackgroundResource(cardsDeck.get(i));
                    btn.setEnabled(false);
                } else {
                    btn.setBackgroundResource(R.drawable.verso);
                    btn.setEnabled(true);
                }
            }
        }

        if ((score1 + score2) == 15) {
            btnReiniciar.setVisibility(View.VISIBLE);
            checkWinner();
        } else {
            btnReiniciar.setVisibility(View.GONE);
        }
    }

    private void onCardClicked(View view) {
        ImageButton clickedBtn = (ImageButton) view;

        if (isProcessing || !clickedBtn.isEnabled()) {
            return;
        }

        int index = (int) clickedBtn.getTag();
        int cardValue = cardsDeck.get(index);

        clickedBtn.setBackgroundResource(cardValue);
        clickedBtn.setEnabled(false);

        if (firstButton == null) {
            firstButton = clickedBtn;
            firstCardValue = cardValue;
        } else {
            secondButton = clickedBtn;
            secondCardValue = cardValue;

            isProcessing = true;
            checkMatch();
        }
    }

    private void checkMatch() {
        if (firstCardValue == secondCardValue) {
            int firstIndex = (int) firstButton.getTag();
            int secondIndex = (int) secondButton.getTag();
            matchedCards[firstIndex] = true;
            matchedCards[secondIndex] = true;

            if (currentPlayer == 1) {
                score1++;
            } else {
                score2++;
            }
            atualizarPlacarUI();

            checkWinner();
            resetTurnSelections();
        } else {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (firstButton != null && secondButton != null) {
                    firstButton.setBackgroundResource(R.drawable.verso);
                    secondButton.setBackgroundResource(R.drawable.verso);

                    firstButton.setEnabled(true);
                    secondButton.setEnabled(true);
                }

                currentPlayer = (currentPlayer == 1) ? 2 : 1;
                updateTurnUI();

                resetTurnSelections();
            }, 1000);
        }
    }

    private void resetTurnSelections() {
        firstButton = null;
        secondButton = null;
        firstCardValue = -1;
        secondCardValue = -1;
        isProcessing = false;
    }

    private void updateTurnUI() {
        if (currentPlayer == 1) {
            tvPlayer1.setBackgroundResource(R.drawable.bg_player_active);
            tvPlayer1.setTextColor(android.graphics.Color.WHITE);
            tvPlayer1.setTypeface(null, android.graphics.Typeface.BOLD);

            tvPlayer2.setBackgroundResource(R.drawable.bg_player_inactive);
            tvPlayer2.setTextColor(android.graphics.Color.BLACK);
            tvPlayer2.setTypeface(null, android.graphics.Typeface.NORMAL);
        } else {
            tvPlayer2.setBackgroundResource(R.drawable.bg_player_active);
            tvPlayer2.setTextColor(android.graphics.Color.WHITE);
            tvPlayer2.setTypeface(null, android.graphics.Typeface.BOLD);

            tvPlayer1.setBackgroundResource(R.drawable.bg_player_inactive);
            tvPlayer1.setTextColor(android.graphics.Color.BLACK);
            tvPlayer1.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
    }

    private void checkWinner() {
        if ((score1 + score2) == 15) {
            exibirResultadoFinal();
            btnReiniciar.setVisibility(View.VISIBLE);
        }
    }

    private void reiniciarJogo() {
        score1 = 0;
        score2 = 0;
        atualizarPlacarUI();

        currentPlayer = 1;
        updateTurnUI();

        iniciarBaralho();

        for (int id : BUTTON_IDS) {
            ImageButton btn = findViewById(id);
            if (btn != null) {
                btn.setBackgroundResource(R.drawable.verso);
                btn.setEnabled(true);
            }
        }

        resetTurnSelections();

        btnReiniciar.setVisibility(View.GONE);
    }
}
