//Name: David Sargent
//Date: 12-02-26
//Desc: Register Activity, checking DB for user, then return to log in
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

public class RegisterActivity extends AppCompatActivity {

    TextView tv_j_error;
    EditText et_j_fname;
    EditText et_j_lname;
    EditText et_j_email;
    EditText et_j_password;
    Button btn_j_create;
    Button btn_j_back;
    DatabaseHelper db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        db = new DatabaseHelper(this);
        //GUI
        tv_j_error = findViewById(R.id.tv_v_reg_error);
        et_j_fname = findViewById(R.id.et_v_reg_fname);
        et_j_lname = findViewById(R.id.et_v_reg_lname);
        et_j_email = findViewById(R.id.et_v_reg_email);
        et_j_password = findViewById(R.id.et_v_reg_pass);
        btn_j_back = findViewById(R.id.btn_v_reg_back);
        btn_j_create = findViewById(R.id.btn_v_reg_create);
        tv_j_error.setVisibility(View.INVISIBLE);
        establishListeners();
    }
    private void establishListeners()
    {
        btn_j_create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Gather our text data
                String fname = et_j_fname.getText().toString().trim();
                String lname = et_j_lname.getText().toString().trim();
                String email = et_j_email.getText().toString().trim();
                String pass = et_j_password.getText().toString().trim();
                boolean noEmptyFields = !fname.isEmpty() && !lname.isEmpty() && !email.isEmpty() && !pass.isEmpty();
                //Use the bool to simplify the check
                if(noEmptyFields)
                {
                    if(db.isUserExist(email.toLowerCase()))
                    {
                        //Email already used
                        tv_j_error.setVisibility(View.VISIBLE);
                        tv_j_error.setText("ERROR: Email already registered.");
                    }
                    else
                    {
                        //Create and pass to DB
                        User u = new User(email, fname, lname, pass);
                        db.addUser(u);
                        finish();
                    }
                }
                else
                {
                    //Empty field, and summon error
                    tv_j_error.setVisibility(View.VISIBLE);
                    tv_j_error.setText("ERROR: Empty field detected.");
                }
            }
        });
        btn_j_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Finish returns to main activity
                finish();
            }
        });
    }
}