package com.infesports.infamousesports;

public class Event {
    private String title;
    private String status;
    private boolean isLive;

    public Event(String title, String status, boolean isLive) {
        this.title = title;
        this.status = status;
        this.isLive = isLive;
    }

    public String getTitle() {
        return title;
    }

    public String getStatus() {
        return status;
    }

    public boolean isLive() {
        return isLive;
    }
}
