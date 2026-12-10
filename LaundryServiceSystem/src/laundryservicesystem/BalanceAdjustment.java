/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;

/**
 *
 * @author alhar
 */
import java.time.LocalDate;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class BalanceAdjustment {

    public boolean adjustBalance(
            int customerId,
            double amount,
            PaymentMethod paymentMethod) {

        return adjustBalance(
                customerId, amount, paymentMethod, LocalDate.now());
    }

    // Allows tests to provide a specific date
    public boolean adjustBalance(
            int customerId,
            double amount,
            PaymentMethod paymentMethod,
            LocalDate today) {

        if (amount <= 0 || paymentMethod == null || today == null) {
            return false;
        }

        // Find the customer
        Customer customer = null;

        for (Customer c : DataStore.customers) {
            if (c.getCustomerId() == customerId) {
                customer = c;
                break;
            }
        }

        if (customer == null) {
            return false;
        }

        // Block customers whose debt passed its due month
        if (customer.hasOverdueDebt(today)) {
            return false;
        }

        // Apply payment method
        switch (paymentMethod) {

            case DIRECT:
                // No balance adjustment is needed
                return true;

            case DEBT:
                // Add the order amount to customer debt
                customer.setAccountBalance(
                        customer.getAccountBalance() - amount,
                        today);
                return true;

            case SUBSCRIPTION:

                // Find an active subscription with enough credit
                for (Subscription s : DataStore.subscriptions) {

                    if (s.getCustomerId() == customerId
                            && !today.isAfter(s.getExpiryDate())
                            && s.getCreditBalance() >= amount) {

                        s.setCreditBalance(
                                s.getCreditBalance() - amount);

                        return true;
                    }
                }

                return false;

            default:
                return false;
        }
    }

    public void saveToFile(String fileName) {

        try (PrintWriter writer
                = new PrintWriter(new FileWriter(fileName))) {

            writer.println("===== Balance Adjustment Results =====");
            writer.println();

            writer.println("CUSTOMER BALANCES");

            for (Customer c : DataStore.customers) {
                writer.println(
                        c.getName() + " | Balance: "
                        + c.getAccountBalance() + " SAR");
            }

            writer.println();
            writer.println("SUBSCRIPTION CREDITS");

            for (Subscription s : DataStore.subscriptions) {
                writer.println(
                        "Customer ID: " + s.getCustomerId()
                        + " | Remaining Credit: "
                        + s.getCreditBalance() + " SAR");
            }

        } catch (IOException e) {
            System.out.println(
                    "Could not write file: " + e.getMessage());
        }
    }

}
