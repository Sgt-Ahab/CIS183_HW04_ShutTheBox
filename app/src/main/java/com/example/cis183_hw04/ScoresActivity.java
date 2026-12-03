//Name: David Sargent
//Date: 11/30/26
//Desc: Filter Search for scores: BestScores; Under 10; Search Player;
package com.example.cis183_hw04;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class ScoresActivity extends AppCompatActivity {
    Button btn_j_bestScore;
    Button btn_j_under10;
    Button btn_j_searchEmail;
    Button btn_j_back;
    EditText et_j_email;
    ListView lv_j_scores;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scores);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        db = new DatabaseHelper(this);
        btn_j_back = findViewById(R.id.btn_v_filt_back);
        btn_j_bestScore = findViewById(R.id.btn_v_filt_bestScore);
        btn_j_searchEmail = findViewById(R.id.btn_v_filt_search);
        btn_j_under10 = findViewById(R.id.btn_v_filt_underTen);
        et_j_email = findViewById(R.id.et_v_filt_email);
        lv_j_scores = findViewById(R.id.lv_v_filt_scores);
        loadScores(0, "");
        filterButtonListeners();
        btn_j_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void loadScores(int filterType, String filterValue)
    {
        ArrayList<String> list = db.getScores(filterType, filterValue);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);
        lv_j_scores.setAdapter(adapter);
    }
    private void filterButtonListeners()
    {
        btn_j_bestScore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadScores(0, "");
            }
        });
        btn_j_under10.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadScores(2, "");
            }
        });
        btn_j_searchEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadScores(1, et_j_email.getText().toString().trim());
            }
        });
    }
}