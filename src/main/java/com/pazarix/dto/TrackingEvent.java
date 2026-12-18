package com.pazarix.dto;

/** Kargo takip ekranındaki tek bir hareket satırı (simülasyon). */
public class TrackingEvent {
    private String time;
    private String title;
    private String location;
    private String icon;

    public TrackingEvent() {}

    public TrackingEvent(String time, String title, String location, String icon) {
        this.time = time;
        this.title = title;
        this.location = location;
        this.icon = icon;
    }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
