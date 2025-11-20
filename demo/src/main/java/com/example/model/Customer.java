package com.example.model;

public class Customer {

    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String password; // for login only

    public Customer() {
    }

    public Customer(String firstName, String lastName, String email, String password) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.email     = email;
        this.password  = password;
    }

    // ---- getters & setters ----
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() {
        String f = firstName == null ? "" : firstName;
        String l = lastName  == null ? "" : lastName;
        return (f + " " + l).trim();
    }
}
