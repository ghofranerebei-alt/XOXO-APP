package com.example.xoxo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.FileInputStream;
import java.io.ObjectInputStream;

public class java1 extends AppCompatActivity {
    private Spinner spinnerParties;
    private RadioGroup radioGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        spinnerParties = findViewById(R.id.spinner_parties);
        radioGroup = findViewById(R.id.radioGroup_symbole);
        Button btnJouer = findViewById(R.id.btn_jouer);
        Button btnScores = findViewById(R.id.btn_scores);
        Button btnPrincipe = findViewById(R.id.btn_principe);

        btnJouer.setOnClickListener(v -> {
            Object selectedItem = spinnerParties.getSelectedItem();
            if (selectedItem == null) {
                Toast.makeText(this, "Veuillez choisir le nombre de parties", Toast.LENGTH_SHORT).show();
                return;
            }
            String selected = selectedItem.toString();
            int nbParties = Integer.parseInt(selected.replaceAll("[^0-9]", ""));
            int checkedId = radioGroup.getCheckedRadioButtonId();
            RadioButton rb = findViewById(checkedId);
            String symbole = (rb != null) ? rb.getText().toString() : "X";

            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("nbParties", nbParties);
            intent.putExtra("symboleDepart", symbole);
            startActivity(intent);
        });

        btnScores.setOnClickListener(v -> {
            try (FileInputStream fis = openFileInput("scores.ser");
                 ObjectInputStream ois = new ObjectInputStream(fis)) {
                ResultatTournoi res = (ResultatTournoi) ois.readObject();

                String info = "Dernier Tournoi :\n\n" +
                        "Vainqueur : " + res.vainqueur + "\n" +
                        "Score X : " + res.scoreX + "\n" +
                        "Score O : " + res.scoreO + "\n" +
                        "Parties nulles : " + res.nuls + "\n" +
                        "Total parties : " + res.nbPartiesTotal;

                Intent intent = new Intent(this, InfoActivity.class);
                intent.putExtra("type", "score");
                intent.putExtra("content", info);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Aucun tournoi sauvegardé", Toast.LENGTH_SHORT).show();
            }
        });

        btnPrincipe.setOnClickListener(v -> {
            String principe = "Le jeu se joue sur une grille 3x3.\n\nAlignez 3 symboles identiques " +
                    "(horizontalement, verticalement ou en diagonale) pour gagner une partie.\n\n" +
                    "Le tournoi se joue en plusieurs parties selon votre choix.";
            
            Intent intent = new Intent(this, InfoActivity.class);
            intent.putExtra("type", "principe");
            intent.putExtra("content", principe);
            startActivity(intent);
        });
    }
}