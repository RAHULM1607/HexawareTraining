package com.example.entity;




public class Rating {

    private int ratingID;
    private int tripID;
    private int stars;
    private String comment;

    // Default constructor
    public Rating() {
    }

    // Parameterized constructor
    public Rating(int ratingID, int tripID,
                  int stars, String comment) {
        this.ratingID = ratingID;
        this.tripID = tripID;
        setStars(stars);
        this.comment = comment;
    }

    public int getRatingID() {
        return ratingID;
    }

    public void setRatingID(int ratingID) {
        this.ratingID = ratingID;
    }

    public int getTripID() {
        return tripID;
    }

    public void setTripID(int tripID) {
        this.tripID = tripID;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5"
            );
        }
        this.stars = stars;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}

