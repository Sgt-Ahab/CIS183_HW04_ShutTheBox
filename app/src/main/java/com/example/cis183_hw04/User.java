//Name: David Sargent
//Date: 12/01/26
//Desc: User Object to make DB writes + SessionData
package com.example.cis183_hw04;

import java.io.Serializable;

public class User implements Serializable
{
    private String email;
    private String fname;
    private String lname;
    private String password;

    public User()
    {

    }
    public User(String e, String f, String l, String p)
    {
        email = e;
        fname = f;
        lname = l;
        password = p;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFname() {
        return fname;
    }

    public void setFname(String fname) {
        this.fname = fname;
    }

    public String getLname() {
        return lname;
    }

    public void setLname(String lname) {
        this.lname = lname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
