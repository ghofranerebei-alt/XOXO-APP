package com.example.xoxo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class InfoActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info);

        TextView tvTitle = findViewById(R.id.tv_title_info);
        TextView tvContent = findViewById(R.id.tv_content_info);
        Button btnBack = findViewById(R.id.btn_back);

        String type = getIntent().getStringExtra("type");
        String content = getIntent().getStringExtra("content");

        if ("principe".equals(type)) {
            tvTitle.setText("Principe du jeu");
        } else {
            tvTitle.setText("Dernier Score");
        }

        tvContent.setText(content);

        btnBack.setOnClickListener(v -> finish());
    }
}