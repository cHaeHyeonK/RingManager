package com.example.ringmanager.title;

public class Champion {

    private String playerId;
    private String titleId;

    private String  wonDate;

    private String lostDate;

    // Firebase 기본 생성자
    public Champion(){

    }

    public Champion(
            String playerId,
            String titleId,
            String wonDate,
            String lostDate
    ){
        this.playerId= playerId;
        this.titleId= titleId;
        this.wonDate= wonDate;
        this.lostDate=lostDate;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getTitleId() {
        return titleId;
    }

    public void setTitleId(String titleId) {
        this.titleId = titleId;
    }

    public String getWonDate() {
        return wonDate;
    }

    public void setWonDate(String wonDate) {
        this.wonDate = wonDate;
    }

    public String getLostDate() {
        return lostDate;
    }
}
