//Name: David Sargent
//Date: 11/30/26
//Desc: Database Helper for preparing the DB and processing functions
package com.example.cis183_hw04;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Random;

public class DatabaseHelper extends SQLiteOpenHelper
{
    //Init Tables
    private static final String database_name = "Homework4.db";
    private static final String users_table_name = "Users";
    private static final String games_table_name = "Games";
    private static final boolean isDemoMode = true;

    //Init DB Helper
    public DatabaseHelper(Context c)
    {
        //Settings of the DB
        //CURR. VERSION: 1;
        super(c, database_name, null, 1);
    }
    @Override
    public void onCreate(SQLiteDatabase db)
    {
        //Init Tables:
        //USERS: email varchar PK nonull; fname varchar nonull; lname varchar nonull; password
        //GAMES: gameId int pk autoinc; userEmail varchar nonull FK(email) on del cascade;
        //       score int nonull; datePlayed datetime not null;
        String userTableCreate = "CREATE TABLE " + users_table_name + " (email varchar(50) primary key not null, fname varchar(50) not null, lname varchar(50) not null, password varchar(255) not null);";
        String gamesTableCreate = "CREATE TABLE " + games_table_name + " (gameId integer primary key autoincrement, userEmail varchar(50) not null, score integer not null, datePlayed text not null default CURRENT_TIMESTAMP, foreign key(userEmail) REFERENCES "+ users_table_name +"(email) ON DELETE CASCADE)";
        //Execute the SQL
        db.execSQL(userTableCreate);
        db.execSQL(gamesTableCreate);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)
    {
        //Delete Tables if they Exist
        String dropCommand = "DROP TABLE IF EXISTS ";
        String dropUsers = dropCommand + users_table_name + ";";
        String dropGames = dropCommand + games_table_name + ";";
        db.execSQL(dropGames);
        db.execSQL(dropUsers);

        //Recreate the Tables
        onCreate(db);
    }
    @Override
    public void onConfigure(SQLiteDatabase db)
    {
        //Configure the SQLite to work with 'ON DELETE CASCADE'
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }
    public void initDummyData()
    {
        //Run a check on a bool, for demoMode, and then do the operation
        if(isDemoMode)
        {
            //Demo-Data needs caps
            int maxUser = 4;
            int maxGame = maxUser;
            String[] fnames = {"Charlotte", "Joan", "Richard", "Frank"};
            String[] lnames = {"Wilson", "Awntum", "Hurley", "Sargent"};
            String baseEmail = "@email.com";
            String basePassword = "password";
            int scoreMax = 78;
            //We perform the Dummy Data here
            String countCommand = "SELECT COUNT(*) FROM " + users_table_name + ";";
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery(countCommand, null);
            cursor.moveToFirst();
            int result = cursor.getInt(0);
            cursor.close();
            if(result == 0)
            {
                db.close();
                db = this.getWritableDatabase();
                String emailString = "";
                Random rand = new Random();
                for(int i = 0; i < maxUser; i++)
                {
                    //Assemble email string, and create the user first then games
                    emailString = (fnames[i].charAt(0) + lnames[i] + baseEmail).trim().toLowerCase();
                    String addUser = "INSERT INTO " + users_table_name + " (email, fname, lname, password) VALUES ('" + emailString + "', '" + fnames[i].trim().toLowerCase() + "', '" + lnames[i].trim().toLowerCase() + "', '" + basePassword + "');";
                    db.execSQL(addUser);
                    for(int g = 0; g < maxGame; g++)
                    {
                        int score = rand.nextInt(scoreMax + 1);
                        String addGame = "INSERT INTO " + games_table_name + " (userEmail, score) VALUES ('" + emailString + "', '" + score + "');";
                        db.execSQL(addGame);
                    }
                }
            }
            db.close();
        }

    }
    public void addUser(User u)
    {
        if(!isUserExist(u.getEmail()))
        {
            SQLiteDatabase db = this.getWritableDatabase();
            String addUser = "INSERT INTO " + users_table_name + " (email, fname, lname, password) VALUES ('" + u.getEmail().trim().toLowerCase() + "', '" + u.getFname().trim().toLowerCase() + "', '" + u.getLname().trim().toLowerCase() + "', '" + u.getPassword() + "');";
            db.execSQL(addUser);
            db.close();
        }
        else
        {
            //User exists
            return;
        }
    }
    public boolean isUserExist(String e)
    {
        //Take all the username from users and check if exists
        SQLiteDatabase db = this.getReadableDatabase();

        String checkString = "SELECT COUNT(email) FROM " + users_table_name + " WHERE email = '" + e.trim().toLowerCase() + "';";

        //Cursor the Query
        Cursor cursor = db.rawQuery(checkString, null);
        cursor.moveToFirst();
        int result = cursor.getInt(0);
        cursor.close();
        db.close();
        if(result != 0)
        {
            return true;
        }
        else
        {
            return false;
        }
    }
    public User checkLogin(String e, String p)
    {
        //Check our db, and if @ found email -> password match
        User loggedUser = getUserByEmail(e);
        //Use .equals() instead of ==
        if(loggedUser != null && loggedUser.getPassword().equals(p.trim()))
        {
            return loggedUser;
        }
        else
        {
            return null;
        }
    }
    public User getUserByEmail(String e)
    {
        //Get our user matching the string
        String getQuery = "SELECT email, fname, lname, password FROM " + users_table_name + " WHERE email = '"+ e.trim().toLowerCase() + "';";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(getQuery, null);
        if(cursor.moveToFirst())
        {
            User u = new User();
            u.setEmail(cursor.getString(0));
            u.setFname(cursor.getString(1));
            u.setLname(cursor.getString(2));
            u.setPassword(cursor.getString(3));
            cursor.close();
            db.close();
            return u;
        }
        else
        {
            cursor.close();
            db.close();
            return null;
        }
    }
    public void updateUser(User u)
    {
        //Take user, and match them to their profile, then update their data
        String updateQuery = "UPDATE " + users_table_name + " SET fname = '" + u.getFname().trim().toLowerCase() + "', lname = '" + u.getLname().trim().toLowerCase() + "', password = '" + u.getPassword().trim() + "' WHERE email = '" + u.getEmail().trim().toLowerCase() + "';";
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(updateQuery);
        db.close();
    }
    public void deleteUser(User u)
    {
        //Match the U totally via bool, then delete
        String delQuery = "DELETE FROM " + users_table_name + " WHERE email = '" + u.getEmail().trim().toLowerCase() + "';";
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(delQuery);
        db.close();
    }
    public void addGame(String e, int s)
    {
        //Add game to Games table for reference
        String addGameQuery = "INSERT INTO " + games_table_name + " (userEmail, score) VALUES ('" + e.trim().toLowerCase() + "', '" + s + "');";
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(addGameQuery);
        db.close();
    }
    public ArrayList<String> getScores(int filterType, String filterValue)
    {
        //Three filters, Best Scores(order by score asc), Specific Player (where userEmail = ?)
        //Lowest Scores (where score <= 10 ORDER by score asc)
        //Simple string on an array adapter; String format: First Name | Score: s | Date
        ArrayList<String> scoresList = new ArrayList<>();
        String u = users_table_name;
        String g = games_table_name;
        String gatherQuery = "SELECT " + u + ".fname, " + u + ".lname, " + g + ".score, " + g + ".datePlayed FROM " + g + " INNER JOIN " + u + " ON " + g + ".userEmail = " + u + ".email ";
        switch (filterType)
        {
            case 0:
                gatherQuery += "ORDER BY " + g + ".score ASC;";
                break;
            case 1:
                gatherQuery += "WHERE " + g + ".userEmail = '" + filterValue.trim().toLowerCase() + "' ORDER BY " + g + ".score ASC;";
                break;
            case 2:
                gatherQuery += "WHERE " + g + ".score <= 10 ORDER BY " + g + ".score ASC;";
                break;
        }

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(gatherQuery, null);
        //Parse the cursor:
        while(cursor.moveToNext())
        {
            String fname = cursor.getString(0);
            String lname = cursor.getString(1);
            int score = cursor.getInt(2);
            String date = cursor.getString(3);

            scoresList.add(fname + " " + lname + " | Score: " + score + " | " + date);
        }
        cursor.close();
        db.close();
        return scoresList;
    }

}
