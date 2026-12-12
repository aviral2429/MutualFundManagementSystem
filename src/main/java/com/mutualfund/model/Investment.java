package com.mutualfund.model;

import java.util.Date;

/**
 * Model class representing an Investment Transaction
 */
public class Investment {
    private int transactionId;
    private int investorId;
    private int fundId;
    private String transactionType;
    private double amount;
    private double units;
    private double nav;
    private Date transactionDate;
    private String status;
    private String paymentMode;
    private String paymentReference;
    private double transactionCharges;
    private double gst;
    private double totalAmount;
    private int createdBy;
    private Date createdAt;

    // Extra fields not directly in the database
    private String investorName;
    private String fundName;
    private String fundType;
    private String createdByUsername;

    // Default constructor
    public Investment() {
        this.transactionDate = new Date();
        this.createdAt = new Date();
        this.status = "PENDING";
        this.transactionCharges = 0;
        this.gst = 0;
    }

    // Constructor with essential fields
    public Investment(int investorId, int fundId, String transactionType,
                      double amount, double units, double nav,
                      String paymentMode, String paymentReference) {
        this();
        this.investorId = investorId;
        this.fundId = fundId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.units = units;
        this.nav = nav;
        this.paymentMode = paymentMode;
        this.paymentReference = paymentReference;
        this.totalAmount = amount + transactionCharges + gst;
    }

    // Getters and Setters
    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public int getInvestorId() {
        return investorId;
    }

    public void setInvestorId(int investorId) {
        this.investorId = investorId;
    }

    public int getFundId() {
        return fundId;
    }

    public void setFundId(int fundId) {
        this.fundId = fundId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
        this.totalAmount = this.amount + this.transactionCharges + this.gst;
    }

    public double getUnits() {
        return units;
    }

    public void setUnits(double units) {
        this.units = units;
    }

    public double getNav() {
        return nav;
    }

    public void setNav(double nav) {
        this.nav = nav;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Date transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public double getTransactionCharges() {
        return transactionCharges;
    }

    public void setTransactionCharges(double transactionCharges) {
        this.transactionCharges = transactionCharges;
        this.totalAmount = this.amount + this.transactionCharges + this.gst;
    }

    public double getGst() {
        return gst;
    }

    public void setGst(double gst) {
        this.gst = gst;
        this.totalAmount = this.amount + this.transactionCharges + this.gst;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getInvestorName() {
        return investorName;
    }

    public void setInvestorName(String investorName) {
        this.investorName = investorName;
    }

    public String getFundName() {
        return fundName;
    }

    public void setFundName(String fundName) {
        this.fundName = fundName;
    }

    public String getFundType() {
        return fundType;
    }

    public void setFundType(String fundType) {
        this.fundType = fundType;
    }

    public String getCreatedByUsername() {
        return createdByUsername;
    }

    public void setCreatedByUsername(String createdByUsername) {
        this.createdByUsername = createdByUsername;
    }

    @Override
    public String toString() {
        return "Transaction [" + transactionId + "] " + transactionType + " of " + amount;
    }
}