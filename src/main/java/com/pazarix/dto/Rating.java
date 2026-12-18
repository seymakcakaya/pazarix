package com.pazarix.dto;

/** Bir ürünün ortalama puanı ve yorum sayısı (ProductService.ratingSummary() üretir). */
public class Rating {
    private double average;
    private long count;

    public Rating() {}

    public Rating(double average, long count) {
        this.average = average;
        this.count = count;
    }

    public double getAverage() { return average; }
    public void setAverage(double average) { this.average = average; }
    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
}
