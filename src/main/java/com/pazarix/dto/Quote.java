package com.pazarix.dto;

import java.math.BigDecimal;

/** Ödeme özeti: ara toplam, kupon indirimi, ödenecek tutar. OrderService.quote() üretir; ödeme sayfası ve AJAX kullanır. */
public class Quote {
    private BigDecimal subtotal;
    private String couponCode;
    private String couponLabel;
    private String couponError;
    private BigDecimal couponDiscount;
    private BigDecimal finalAmount;

    public Quote() {}

    public Quote(BigDecimal subtotal, String couponCode, String couponLabel, String couponError,
                 BigDecimal couponDiscount, BigDecimal finalAmount) {
        this.subtotal = subtotal;
        this.couponCode = couponCode;
        this.couponLabel = couponLabel;
        this.couponError = couponError;
        this.couponDiscount = couponDiscount;
        this.finalAmount = finalAmount;
    }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public String getCouponLabel() { return couponLabel; }
    public void setCouponLabel(String couponLabel) { this.couponLabel = couponLabel; }
    public String getCouponError() { return couponError; }
    public void setCouponError(String couponError) { this.couponError = couponError; }
    public BigDecimal getCouponDiscount() { return couponDiscount; }
    public void setCouponDiscount(BigDecimal couponDiscount) { this.couponDiscount = couponDiscount; }
    public BigDecimal getFinalAmount() { return finalAmount; }
    public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }
}
