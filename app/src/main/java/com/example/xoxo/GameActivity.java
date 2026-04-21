package com.example.xoxo;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import nl.dionsegijn.konfetti.core.PartyFactory;
import nl.dionsegijn.konfetti.core.emitter.Emitter;
import nl.dionsegijn.konfetti.core.emitter.EmitterConfig;
import nl.dionsegijn.konfetti.core.models.Shape;
import nl.dionsegijn.konfetti.core.models.Size;
import nl.dionsegijn.konfetti.xml.KonfettiView;

public class GameActivity extends AppCompatActivity {

    private Button[] buttons = new Button[9];
    private boolean tourX = true; // Détermine si c'est au tour de X ou O
    private int nbPartiesTotal;
    private int partieActuelle = 1;
    private int scoreX = 0, scoreO = 0, nuls = 0;
    private TextView tvPartieNum, tvScoreX, tvScoreO, tvScoreNuls;
    private TextView tvBigWinner;
    private KonfettiView konfettiView;
    private boolean jeuTermine = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        nbPartiesTotal = getIntent().getIntExtra("nbParties", 1);
        String symboleDepart = getIntent().getStringExtra("symboleDepart");
        if (symboleDepart != null) {
            tourX = symboleDepart.equals("X");
        }

        tvPartieNum = findViewById(R.id.tv_partie_num);
        tvScoreX = findViewById(R.id.score_x);
        tvScoreO = findViewById(R.id.score_o);
        tvScoreNuls = findViewById(R.id.score_nulles);
        tvBigWinner = findViewById(R.id.tv_big_winner);
        konfettiView = findViewById(R.id.konfettiView);

        initialiserGrille();
        majAffichage();
    }

    private void initialiserGrille() {
        for (int i = 0; i < 9; i++) {
            int resId = getResources().getIdentifier("btn" + i, "id", getPackageName());
            buttons[i] = findViewById(resId);
            int finalI = i;
            buttons[i].setOnClickListener(v -> clicsurCase(finalI));
        }
    }

    private void clicsurCase(int i) {
        // Si le jeu est fini ou la case est déjà prise, on ne fait rien
        if (jeuTermine || !buttons[i].getText().toString().isEmpty()) return;

        // On pose le symbole du joueur actuel
        buttons[i].setText(tourX ? "X" : "O");

        if (verifierGagnant()) {
            if (tourX) scoreX++; else scoreO++;
            afficherGagnantAnime(tourX ? "X" : "O");
        } else if (grillePleine()) {
            nuls++;
            finirPartie("Match nul !");
        } else {
            // On passe simplement au joueur suivant (PAS d'ordinateur ici)
            tourX = !tourX;
        }
    }

    private void afficherGagnantAnime(String symbole) {
        jeuTermine = true;
        if (tvBigWinner != null) {
            tvBigWinner.setText(symbole);
            tvBigWinner.setVisibility(View.VISIBLE);
            tvBigWinner.setTextColor(symbole.equals("X") ? Color.WHITE : Color.parseColor("#448AFF"));

            ScaleAnimation anim = new ScaleAnimation(0f, 1f, 0f, 1f,
                    Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
            anim.setDuration(1000);
            tvBigWinner.startAnimation(anim);
        }

        lancerConfettis();

        new Handler().postDelayed(() -> {
            if (tvBigWinner != null) tvBigWinner.setVisibility(View.GONE);
            finirPartie(symbole + " a gagné !");
        }, 2500);
    }

    private void lancerConfettis() {
        if (konfettiView == null) return;
        
        EmitterConfig emitterConfig = new Emitter(300, TimeUnit.MILLISECONDS).max(300);
        konfettiView.start(
                new PartyFactory(emitterConfig)
                        .shapes(Shape.Square.INSTANCE, Shape.Circle.INSTANCE)
                        .spread(360)
                        .position(0.5, 0.5)
                        .sizes(new Size(12, 5f, 0.2f))
                        .colors(Arrays.asList(0xfce18a, 0xff726d, 0xb48def, 0xf4306d))
                        .timeToLive(3000L)
                        .build()
        );
    }

    private boolean verifierGagnant() {
        int[][] winPos = {{0,1,2}, {3,4,5}, {6,7,8}, {0,3,6}, {1,4,7}, {2,5,8}, {0,4,8}, {2,4,6}};
        for (int[] pos : winPos) {
            String b1 = buttons[pos[0]].getText().toString();
            String b2 = buttons[pos[1]].getText().toString();
            String b3 = buttons[pos[2]].getText().toString();
            if (!b1.isEmpty() && b1.equals(b2) && b2.equals(b3)) return true;
        }
        return false;
    }

    private boolean grillePleine() {
        for (Button b : buttons) if (b.getText().toString().isEmpty()) return false;
        return true;
    }

    private void finirPartie(String message) {
        jeuTermine = true;
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        new Handler().postDelayed(() -> {
            if (partieActuelle < nbPartiesTotal) {
                partieActuelle++;
                reinitialiserGrille();
                majAffichage();
                jeuTermine = false;
            } else {
                sauvegarderEtQuitter();
            }
        }, 1000);
    }

    private void reinitialiserGrille() {
        for (Button b : buttons) b.setText("");
        // Le gagnant de la manche précédente pourrait commencer, ou on reset à X
        tourX = true; 
    }

    private void majAffichage() {
        tvPartieNum.setText("Partie " + partieActuelle + " / " + nbPartiesTotal);
        tvScoreX.setText("X: " + scoreX);
        tvScoreO.setText("O: " + scoreO);
        tvScoreNuls.setText("Nuls: " + nuls);
    }

    private void sauvegarderEtQuitter() {
        String vainqueur = (scoreX > scoreO) ? "X" : (scoreO > scoreX ? "O" : "Égalité");
        ResultatTournoi res = new ResultatTournoi(scoreX, scoreO, nuls, nbPartiesTotal, vainqueur);
        try (FileOutputStream fos = openFileOutput("scores.ser", MODE_PRIVATE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(res);
        } catch (Exception e) { e.printStackTrace(); }
        finish();
    }
}