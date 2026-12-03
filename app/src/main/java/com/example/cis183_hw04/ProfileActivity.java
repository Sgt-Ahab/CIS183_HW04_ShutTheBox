//Name: David Sargent
//Date: 12-02-26
//Desc: Update Activity, this is where the profile details are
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

public class ProfileActivity extends AppCompatActivity {
    TextView tv_j_welcome;
    TextView tv_j_error;
    TextView tv_j_status;
    EditText et_j_fname;
    EditText et_j_lname;
    EditText et_j_pass;
    Button btn_j_back;
    Button btn_j_update;
    Button btn_j_delete;
    DatabaseHelper db;
    User currUser;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        db = new DatabaseHelper(this);
        currUser = SessionData.getLoggedInUser();
        //GUI
        tv_j_welcome = findViewById(R.id.tv_v_prof_title);
        tv_j_error = findViewById(R.id.tv_v_prof_error);
        tv_j_status = findViewById(R.id.tv_v_prof_status);
        et_j_fname = findViewById(R.id.et_v_prof_fname);
        et_j_lname = findViewById(R.id.et_v_prof_lname);
        et_j_pass = findViewById(R.id.et_v_prof_pass);
        btn_j_back = findViewById(R.id.btn_v_prof_back);
        btn_j_delete = findViewById(R.id.btn_v_prof_delete);
        btn_j_update = findViewById(R.id.btn_v_prof_update);
        tv_j_error.setVisibility(View.INVISIBLE);
        tv_j_status.setVisibility(View.INVISIBLE);
        if(currUser != null)
        {
            tv_j_welcome.setText("Welcome: " + currUser.getEmail());
            et_j_lname.setText(currUser.getLname());
            et_j_fname.setText(currUser.getFname());
            et_j_pass.setText(currUser.getPassword());
            tv_j_status.setVisibility(View.VISIBLE);
            tv_j_status.setText("Logged in Status: True");
        }
        else
        {
            tv_j_status.setVisibility(View.VISIBLE);
            tv_j_status.setText("Logged in Status: NULL");
        }
        establishListeners();
    }
    private void establishListeners()
    {
        btn_j_update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String fname = et_j_fname.getText().toString().trim();
                String lname = et_j_lname.getText().toString().trim();
                String pass = et_j_pass.getText().toString().trim();
                boolean noEmptyFields = !fname.isEmpty() && !lname.isEmpty() && !pass.isEmpty();
                if(noEmptyFields)
                {
                    currUser.setFname(fname);
                    currUser.setLname(lname);
                    currUser.setPassword(pass);
                    db.updateUser(currUser);
                    SessionData.setLoggedInUser(currUser);
                    tv_j_error.setVisibility(View.INVISIBLE);
                    tv_j_status.setText("Update Status: COMPLETE");
                }
                else
                {
                    tv_j_error.setVisibility(View.VISIBLE);
                    tv_j_error.setText("ERROR: Empty field detected.");
                }
            }
        });
        btn_j_delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.deleteUser(currUser);
                SessionData.setLoggedInUser(null);
                //Add an intent flag to prevent back button into null session
                startActivity(new Intent(ProfileActivity.this, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();
            }
        });
        btn_j_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

}