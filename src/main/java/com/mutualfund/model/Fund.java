package com.mutualfund.model;

import java.util.Date;

/**
 * Model class representing a Mutual Fund scheme
 */
public class Fund {
    private int fundId;
    private int amcId;
    private int categoryId;
    private String fundName;
    private String fundType;
    private double nav;
    private double minInvestment;
    private double expenseRatio;
    private Date launchDate;
    private String fundManager;
    private String benchmark;
    private String investmentObjective;
    private String exitLoad;
    private int lockInPeriod;
    private double fundSize;
    private boolean isActive;
    private Date createdAt;
    private Date updatedAt;

    // Joined / derived fields (not columns of mutual_funds)
    private String amcName;
    private String categoryName;
    private Double oneYearReturn;
    private Double threeYearReturn;
    private Double fiveYearReturn;

    public Fund() {
        this.isActive = true;
        this.launchDate = new Date();
        this.minInvestment = 500;
    }

    public int getFundId() { return fundId; }
    public void setFundId(int fundId) { this.fundId = fundId; }

    public int getAmcId() { return amcId; }
    public void setAmcId(int amcId) { this.amcId = amcId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getFundName() { return fundName; }
    public void setFundName(String fundName) { this.fundName = fundName; }

    public String getFundType() { return fundType; }
    public void setFundType(String fundType) { this.fundType = fundType; }

    public double getNav() { return nav; }
    public void setNav(double nav) { this.nav = nav; }

    public double getMinInvestment() { return minInvestment; }
    public void setMinInvestment(double minInvestment) { this.minInvestment = minInvestment; }

    public double getExpenseRatio() { return expenseRatio; }
    public void setExpenseRatio(double expenseRatio) { this.expenseRatio = expenseRatio; }

    public Date getLaunchDate() { return launchDate; }
    public void setLaunchDate(Date launchDate) { this.launchDate = launchDate; }

    public String getFundManager() { return fundManager; }
    public void setFundManager(String fundManager) { this.fundManager = fundManager; }

    public String getBenchmark() { return benchmark; }
    public void setBenchmark(String benchmark) { this.benchmark = benchmark; }

    public String getInvestmentObjective() { return investmentObjective; }
    public void setInvestmentObjective(String investmentObjective) { this.investmentObjective = investmentObjective; }

    public String getExitLoad() { return exitLoad; }
    public void setExitLoad(String exitLoad) { this.exitLoad = exitLoad; }

    public int getLockInPeriod() { return lockInPeriod; }
    public void setLockInPeriod(int lockInPeriod) { this.lockInPeriod = lockInPeriod; }

    public double getFundSize() { return fundSize; }
    public void setFundSize(double fundSize) { this.fundSize = fundSize; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) { this.isActive = isActive; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public String getAmcName() { return amcName; }
    public void setAmcName(String amcName) { this.amcName = amcName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public Double getOneYearReturn() { return oneYearReturn; }
    public void setOneYearReturn(Double oneYearReturn) { this.oneYearReturn = oneYearReturn; }

    public Double getThreeYearReturn() { return threeYearReturn; }
    public void setThreeYearReturn(Double threeYearReturn) { this.threeYearReturn = threeYearReturn; }

    public Double getFiveYearReturn() { return fiveYearReturn; }
    public void setFiveYearReturn(Double fiveYearReturn) { this.fiveYearReturn = fiveYearReturn; }

    @Override
    public String toString() {
        return fundName;
    }

    /**
     * Simple id/name pair for drop-downs (AMCs, categories)
     */
    public static class Option {
        private final int id;
        private final String name;

        public Option(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() { return id; }
        public String getName() { return name; }

        @Override
        public String toString() { return name; }
    }
}
