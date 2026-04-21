package com.example.xoxo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

public class game extends AppCompatActivity {
    private Button[] buttons = new Button[9];
    private boolean tourX;
    private int nbPartiesTotal, partieActuelle = 1;
    private int scoreX = 0, scoreO = 0, nuls = 0;
    private String symboleUtilisateur;
    private TextView tvPartieNum, tvScoreX, tvScoreO, tvScoreNuls;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        nbPartiesTotal = getIntent().getIntExtra("nbParties", 1);
        symboleUtilisateur = getIntent().getStringExtra("symboleDepart");
        tourX = "X".equals(symboleUtilisateur);

        tvPartieNum = findViewById(R.id.tv_partie_num);
        tvScoreX = findViewById(R.id.score_x);
        tvScoreO = findViewById(R.id.score_o);
        tvScoreNuls = findViewById(R.id.score_nulles);

        for (int i = 0; i < 9; i++) {
            int resId = getResources().getIdentifier("btn" + i, "id", getPackageName());
            buttons[i] = findViewById(resId);
            int finalI = i;
            buttons[i].setOnClickListener(v -> clicsurCase(finalI));
        }
        majAffichage();
    }

    private void clicsurCase(int i) {
        if (!buttons[i].getText().toString().isEmpty()) return;

        buttons[i].setText(tourX ? "X" : "O");

        if (verifierGagnant()) {
            if (tourX) scoreX++; else scoreO++;
            finirPartie(tourX ? "X a gagné !" : "O a gagné !");
        } else if (grillePleine()) {
            nuls++;
            finirPartie("Match nul !");
        } else {
            tourX = !tourX;
        }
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
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        if (partieActuelle < nbPartiesTotal) {
            partieActuelle++;
            for (Button b : buttons) b.setText("");
            tourX = "X".equals(symboleUtilisateur);
            majAffichage();
        } else {
            sauvegarderEtQuitter();
        }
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