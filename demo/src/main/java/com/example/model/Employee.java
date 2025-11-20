package com.example.model;

public class Employee {
    public int id;
    public String firstName;
    public String lastName;
    public String email;

    public String fullName() {
        return firstName + " " + lastName;
    }
}
