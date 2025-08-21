package com.spring.model;

public enum AccountType {
    SAVING(500),
    CURRENT(1000);

    private final double minimumBalance;

    AccountType(double minimumBalance) {
        this.minimumBalance = minimumBalance;
    }

    public double getMinimumBalance() {
        return minimumBalance;
    }
}

