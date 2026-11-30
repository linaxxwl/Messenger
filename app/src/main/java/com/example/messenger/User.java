package com.example.messenger;
public class User {
    private String Name, State;

    public User(String name, String state) {
        Name = name;
        State = state;
    }

    public String getName() { return Name; }
    public void setName(String name) { Name = name; }

    public String getState() { return State; }
    public void setState(String state) { State = state; }
}