//Name: David Sargent
//Date: 12-2-26
//Desc: Game Activity, using arrays to keep track of the game
package com.example.cis183_hw04;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class GameActivity extends AppCompatActivity {
    //Buttons are on here, use the boolean as reference + scoring
    //Remember 1 + 1 at start;
    Button[] tiles = new Button[13];
    boolean[] isFlipped = new boolean[13];
    boolean[] isSelected = new boolean[13];
    boolean[] isAvailable = new boolean[13];
    TextView tv_j_title;
    TextView tv_j_score;
    Button btn_j_scores;
    Button btn_j_profile;
    Button btn_j_return;
    Button btn_j_roll;
    TextView tv_j_dice;
    DatabaseHelper db;
    User currUser;
    int CurrentRoll = 0;
    boolean isGameOver = false;
    Random rand = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        db = new DatabaseHelper(this);
        currUser = SessionData.getLoggedInUser();
        tv_j_score = findViewById(R.id.tv_v_game_score);
        tv_j_title = findViewById(R.id.tv_v_game_title);
        tv_j_dice = findViewById(R.id.tv_v_game_roll);
        btn_j_profile = findViewById(R.id.btn_v_game_prof);
        btn_j_return = findViewById(R.id.btn_v_game_back);
        btn_j_roll = findViewById(R.id.btn_v_game_roll);
        btn_j_scores = findViewById(R.id.btn_v_game_score);
        int[] tileIds = {
                0, R.id.btn_v_game_1, R.id.btn_v_game_2, R.id.btn_v_game_3, R.id.btn_v_game_4,
                R.id.btn_v_game_5, R.id.btn_v_game_6, R.id.btn_v_game_7, R.id.btn_v_game_8,
                R.id.btn_v_game_9, R.id.btn_v_game_10, R.id.btn_v_game_11, R.id.btn_v_game_12};
        for(int i = 1; i <= 12; i++)
        {
            tiles[i] = findViewById(tileIds[i]);
            //Needs to be final for onClick
            final int tileNum = i;
            tiles[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    handleTileClick(tileNum);
                }
            });
        }
        establishListeners();
        resetGame();
    }
    private void establishListeners()
    {
        btn_j_return.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SessionData.setLoggedInUser(null);
                //Set our main intent, with a flag using Intent.
                startActivity(new Intent(GameActivity.this, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            }
        });
        btn_j_profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Go to Profile Activity
                startActivity(new Intent(GameActivity.this, ProfileActivity.class));
            }
        });
        btn_j_scores.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(GameActivity.this, ScoresActivity.class));
            }
        });
        btn_j_roll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Run our game logic via Roll, and change the Text for Reset
                if(isGameOver)
                {
                    resetGame();
                    return;
                }
                else
                {
                    //Localized Ints for Dice Roll
                    int d1 = rand.nextInt(6) + 1;
                    //upperLimit check, and output + dice roll reflects it
                    if(upperLimitBound())
                    {
                        CurrentRoll = d1;
                        tv_j_dice.setText("Single Die: " + d1 + "\nSum: " + CurrentRoll);
                    }
                    else
                    {
                        int d2 = rand.nextInt(6) + 1;
                        CurrentRoll = d1 + d2;
                        tv_j_dice.setText("Dice 1: " + d1 + "  Dice 2: " + d2 + "\nSum: " + CurrentRoll);
                    }
                    if(findAvailableMoves(CurrentRoll))
                    {
                        btn_j_roll.setEnabled(false);
                        refreshBoard();
                    }
                    else
                    {
                        int finalScore = 0;
                        for(int i = 1; i <= 12; i++)
                        {
                            if(!isFlipped[i])
                            {
                                finalScore += i;
                            }
                        }
                        db.addGame(currUser.getEmail(), finalScore);
                        tv_j_dice.setText("GAME OVER!\nNo moves for " + CurrentRoll);
                        tv_j_score.setText("Score: " + String.valueOf(finalScore));
                        isGameOver = true;
                        refreshBoard();
                        btn_j_roll.setText("New Game");
                    }

                }
            }
        });
    }
    private void handleTileClick(int buttonValue)
    {
        isSelected[buttonValue] = !isSelected[buttonValue];
        int selectedSum = 0;

        for(int i = 1; i <= 12; i++)
        {
            if(isSelected[i])
            {
                selectedSum += i;
            }
        }
        if(selectedSum == CurrentRoll)
        {
            int remainingScore = 0;
            for(int i = 1; i <= 12; i++)
            {
                if(isSelected[i])
                {
                   isFlipped[i] = true;
                   isSelected[i] = false;
                }
                isAvailable[i] = false;
                if(!isFlipped[i])
                {
                    remainingScore += i;
                }
            }
            CurrentRoll = 0;
            tv_j_score.setText("Score: " + remainingScore);
            btn_j_roll.setEnabled(true);
            if(remainingScore == 0)
            {
                db.addGame(currUser.getEmail(), 0);
                tv_j_dice.setText("BOX SHUT! YOU WIN!");
                isGameOver = true;
                btn_j_roll.setText("New Game");
            }
        }
        refreshBoard();
    }
    private void resetGame()
    {
        for(int i = 1; i <= 12; i++)
        {
            isFlipped[i] = false;
            isSelected[i] = false;
            isAvailable[i] = false;

        }
        CurrentRoll = 0;
        isGameOver = false;
        btn_j_roll.setEnabled(true);
        btn_j_roll.setText("Roll Dice");
        tv_j_score.setText("Score: 78");
        tv_j_dice.setText("Dice 1: 0  Dice 2: 0\nSum: 0");
        refreshBoard();
    }
    private void refreshBoard()
    {
        for(int i = 1; i <= 12; i++)
        {
            if(isFlipped[i])
            {
                //Dull color of tile
                tiles[i].setEnabled(false);
                tiles[i].setAlpha(0.25f);
                tiles[i].setBackgroundColor(Color.parseColor("#337668"));
            }
            else if(isSelected[i])
            {
                //Highlight Tile
                tiles[i].setEnabled(true);
                tiles[i].setAlpha(1.0f);
                //Set the highlight color
                tiles[i].setBackgroundColor(Color.parseColor("#52CEC8"));
            }
            else if(isAvailable[i])
            {
                tiles[i].setEnabled(true);
                tiles[i].setAlpha(1.0f);
                tiles[i].setBackgroundColor(Color.parseColor("#337668"));
            }
            else
            {
                tiles[i].setEnabled(false);
                tiles[i].setAlpha(0.5f);
                tiles[i].setBackgroundColor(Color.parseColor("#52CEC8"));
            }
        }
    }
    private boolean findAvailableMoves(int roll)
    {
        boolean hasMove = false;
        for(int i = 1; i <= 12; i++)
        {
            //Reset the available bool
            isAvailable[i] = false;
        }
        if(roll <= 12 && !isFlipped[roll])
        {
            isAvailable[roll] = true;
            hasMove = true;
        }
        //Nested-loop for a two-sum check with our boolean arrays
        for(int i = 1; i <= 12; i++)
        {
            for(int j = i + 1; j <= 12; j++)
            {
                if(!isFlipped[i] && !isFlipped[j] && (i + j == roll))
                {
                    isAvailable[i] = true;
                    isAvailable[j] = true;
                    hasMove = true;
                }
            }
        }
        return hasMove;
    }
    private boolean upperLimitBound()
    {
        //Check isFlipped 7 - 12, and return true else false
        for(int i = 7; i <= 12; i++)
        {
            if(!isFlipped[i])
            {
                return false;
            }
        }
        return true;
    }

}