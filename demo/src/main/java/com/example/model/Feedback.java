package com.example.model;

public class Feedback {

    private int id;
    private int customerId;
    private String comments;

    public Feedback(int id, int customerId, String comments) {
        this.id = id;
        this.customerId = customerId;
        this.comments = comments;
    }

    // getters
    public int getId() {
        return id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getComments() {
        return comments;
    }
}
