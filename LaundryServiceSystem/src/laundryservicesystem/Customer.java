/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;

import java.time.LocalDate;
import java.time.YearMonth;

public class Customer {

    private int customerId;
    private String name;
    private String phoneNumber;
    private double accountBalance;
    
    private LocalDate debtStartDate;

    public Customer(int customerId, String name,
            String phoneNumber, double accountBalance) {
        this.customerId = customerId;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.accountBalance = accountBalance;

        // If the customer already has debt, record its starting date
        if (accountBalance < 0) {
            this.debtStartDate = LocalDate.now();
        } else {
            this.debtStartDate = null;
        }
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public double getAccountBalance() {
        return accountBalance;
    }
    
    public LocalDate getDebtStartDate() {
        return debtStartDate;
    }

    public void setAccountBalance(double accountBalance) {
        setAccountBalance(accountBalance, LocalDate.now());
    }

    // Allows the system to record the date of a balance change
    public void setAccountBalance(double accountBalance,
            LocalDate changeDate) {

        if (changeDate == null) {
            throw new IllegalArgumentException(
                    "Change date cannot be null");
        }

        // First time the balance becomes negative
        if (this.accountBalance >= 0 && accountBalance < 0) {
            this.debtStartDate = changeDate;
        }

        // Clear the debt date when the debt is fully paid
        if (accountBalance >= 0) {
            this.debtStartDate = null;
        }

        this.accountBalance = accountBalance;
    }

    // Debt becomes overdue after the end of the month
    // in which it first started
    public boolean hasOverdueDebt(LocalDate today) {

        if (accountBalance >= 0 || debtStartDate == null
                || today == null) {
            return false;
        }

        YearMonth debtMonth = YearMonth.from(debtStartDate);
        LocalDate monthEnd = debtMonth.atEndOfMonth();

        return today.isAfter(monthEnd);
    }

}
