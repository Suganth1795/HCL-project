package com.hcl.realestate.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalized platform configuration bound from application.yml / profile YAML (Day 26).
 */
@ConfigurationProperties(prefix = "platform")
public class PlatformProperties {

    private String currency = "INR";
    private double minMonthlyRent = 1000.0;
    private double maxMonthlyRent = 1000000.0;
    private int rentDueDay = 5;

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public double getMinMonthlyRent() {
        return minMonthlyRent;
    }

    public void setMinMonthlyRent(double minMonthlyRent) {
        this.minMonthlyRent = minMonthlyRent;
    }

    public double getMaxMonthlyRent() {
        return maxMonthlyRent;
    }

    public void setMaxMonthlyRent(double maxMonthlyRent) {
        this.maxMonthlyRent = maxMonthlyRent;
    }

    public int getRentDueDay() {
        return rentDueDay;
    }

    public void setRentDueDay(int rentDueDay) {
        this.rentDueDay = rentDueDay;
    }
}
