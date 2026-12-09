package com.example.ringmanager.title;

import java.util.ArrayList;
import java.util.List;

public class Championship {

    private String titleId;
    private String titleName;
    private String championName;
    private String brand;
    private String wonDate;
    private String imageUrl;
    private long reignDays;

    private List<String> history = new ArrayList<>();

    public Championship(){
    }
    public Championship(
            String titleId,
            String titleName,
            String championName,
            String brand,
            String wonDate,
            String imageUrl,
            long reignDays,
            List<String> history
    ){
        this.titleId = titleId;
        this.titleName = titleName;
        this.championName= championName;
        this.brand = brand;
        this.wonDate=wonDate;
        this.imageUrl= imageUrl;
        this.reignDays = reignDays;
        this.history=history;
    }

    public String getTitleId() {
        return titleId;
    }

    public String getTitleName() {
        return titleName;
    }

    public String getChampionName() {
        return championName;
    }

    public String getBrand() {
        return brand;
    }

    public String getWonDate() {
        return wonDate;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public long getReignDays() {
        return reignDays;
    }

    public List<String> getHistory() {
        return history;
    }
}
