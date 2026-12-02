//Name: David Sargent
//Date: 12-02-26
//Desc: Session Data
package com.example.cis183_hw04;

public class SessionData
{
    private static User loggedInUser = null;
    public static User getLoggedInUser(){return loggedInUser;}
    public static void setLoggedInUser(User u){SessionData.loggedInUser = u;}
    public static void clearLoggedInUser() {SessionData.loggedInUser = null;}
}
