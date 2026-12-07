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
public class BalanceAdjustment {

    public boolean adjustBalance(
            int customerId,
            double amount,
            PaymentMethod paymentMethod) {

        if (amount <= 0 || paymentMethod == null) {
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

        // Check outstanding debt
        if (customer.getAccountBalance() < 0) {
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
                        customer.getAccountBalance() - amount
                );
                return true;

            case SUBSCRIPTION:

                // Find an active subscription with enough credit
                for (Subscription s : DataStore.subscriptions) {

                    if (s.getCustomerId() == customerId
                            && !LocalDate.now().isAfter(s.getExpiryDate())
                            && s.getCreditBalance() >= amount) {

                        s.setCreditBalance(
                                s.getCreditBalance() - amount
                        );

                        return true;
                    }
                }

                return false;

            default:
                return false;
        }

    }

}
