package com.pazarix.dto;

import java.util.List;

/** Kargo takip sorgusunun sonucu (simülasyon, veritabanında tablosu yok). */
public class Tracking {
    private String trackingNo;
    private String carrier;
    private String orderNo;
    private String status;
    private String statusLabel;
    private int step;
    private String destination;
    private String estimatedDelivery;
    private List<TrackingEvent> events;

    public Tracking() {}

    public Tracking(String trackingNo, String carrier, String orderNo, String status, String statusLabel, int step, String destination, String estimatedDelivery, List<TrackingEvent> events) {
        this.trackingNo = trackingNo;
        this.carrier = carrier;
        this.orderNo = orderNo;
        this.status = status;
        this.statusLabel = statusLabel;
        this.step = step;
        this.destination = destination;
        this.estimatedDelivery = estimatedDelivery;
        this.events = events;
    }

    public String getTrackingNo() { return trackingNo; }
    public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }
    public String getCarrier() { return carrier; }
    public void setCarrier(String carrier) { this.carrier = carrier; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStatusLabel() { return statusLabel; }
    public void setStatusLabel(String statusLabel) { this.statusLabel = statusLabel; }
    public int getStep() { return step; }
    public void setStep(int step) { this.step = step; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getEstimatedDelivery() { return estimatedDelivery; }
    public void setEstimatedDelivery(String estimatedDelivery) { this.estimatedDelivery = estimatedDelivery; }
    public List<TrackingEvent> getEvents() { return events; }
    public void setEvents(List<TrackingEvent> events) { this.events = events; }
}
