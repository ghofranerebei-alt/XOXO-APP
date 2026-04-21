package com.example.xoxo;

import java.io.Serializable;

public class ResultatTournoi implements Serializable {
    public String totalParties;
    int scoreX, scoreO, nuls, nbPartiesTotal;
    String vainqueur;

    public ResultatTournoi(int scoreX, int scoreO, int nuls, int nbPartiesTotal, String vainqueur) {
        this.scoreX = scoreX;
        this.scoreO = scoreO;
        this.nuls = nuls;
        this.nbPartiesTotal = nbPartiesTotal;
        this.vainqueur = vainqueur;
    }
}
