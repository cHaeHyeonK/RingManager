package com.example.ringmanager.Event;

public class EventListItem {
    private String id;
    private String showName;
    private String brand;
    private String date;

    private String time;

    private String location;

    private double latitude;

    private double longitude;

    public EventListItem() {}

    public EventListItem(String id, String showName, String brand, String date, String time, String location,
                   double latitude, double longitude) {
        this.id = id;
        this.showName = showName;
        this.brand = brand;
        this.date = date;
        this.time = time;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setShowName(String showName) {
        this.showName = showName;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getId() {
        return id;
    }

    public String getShowName() {
        return showName;
    }

    public String getBrand() {
        return brand;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getLocation() {
        return location;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
