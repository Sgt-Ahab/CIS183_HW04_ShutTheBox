//Name: David Sargent
//Date: 12-02-26
//Desc: Main Activity, this is the login process / hand to register
package com.example.cis183_hw04;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    //Wire the gui
    TextView tv_j_error;
    Button btn_j_login;
    Button btn_j_register;
    EditText et_j_email;
    EditText et_j_pass;
    DatabaseHelper db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        db = new DatabaseHelper(this);
        db.initDummyData();
        //GUI connections
        tv_j_error = findViewById(R.id.tv_v_main_error);
        btn_j_login = findViewById(R.id.btn_v_main_login);
        btn_j_register = findViewById(R.id.btn_v_main_register);
        et_j_email = findViewById(R.id.et_v_main_email);
        et_j_pass = findViewById(R.id.et_v_main_pass);
        tv_j_error.setVisibility(View.INVISIBLE);
        establishListeners();
    }
    private void establishListeners()
    {
        btn_j_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Gather the text data on click
                String email = et_j_email.getText().toString().trim().toLowerCase();
                String pass = et_j_pass.getText().toString().trim();
                //Grab the user of reference then check
                User u = db.checkLogin(email, pass);
                if(u != null)
                {
                    SessionData.setLoggedInUser(u);
                    startActivity(new Intent(MainActivity.this, GameActivity.class));
                    finish();
                }
                else
                {
                    tv_j_error.setVisibility(View.VISIBLE);
                    tv_j_error.setText("ERROR: Wrong username/password.");
                }
            }
        });
        btn_j_register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                //Open Register Activity
                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
            }
        });
    }
}