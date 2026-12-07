/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;

/**
 *
 * @author ziadb
 */
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderProcessing {

    public Order createOrder(
            int customerId,
            List<OrderDetail> details,
            PaymentMethod paymentMethod,
            OrderType orderType,
            LocalDate expectedPickupDate) {

        if (details == null || details.isEmpty()
                || paymentMethod == null
                || orderType == null
                || expectedPickupDate == null) {

            return null;
        }

        if (expectedPickupDate.isBefore(LocalDate.now())) {
            return null;
        }

        // 2. Find customer
        Customer customer = null;

        for (Customer c : DataStore.customers) {
            if (c.getCustomerId() == customerId) {
                customer = c;
                break;
            }
        }

        if (customer == null) {
            return null;
        }

        // 3. Validate details and calculate total
        double totalAmount = 0;

        List<OrderDetail> validDetails = new ArrayList<>();

        for (OrderDetail detail : details) {

            if (detail == null || detail.getQuantity() <= 0) {
                return null;
            }

            // Find service
            Service service = null;

            for (Service s : DataStore.services) {
                if (s.getServiceId() == detail.getServiceId()) {
                    service = s;
                    break;
                }
            }

            if (service == null || service.getPrice() <= 0) {
                return null;
            }

            // Calculate subtotal using actual service price
            double subtotal
                    = service.getPrice() * detail.getQuantity();

            totalAmount += subtotal;

            // Create validated order detail
            OrderDetail newDetail = new OrderDetail(
                    service.getServiceId(),
                    detail.getQuantity(),
                    subtotal
            );

            validDetails.add(newDetail);
        }

        if (totalAmount <= 0) {
            return null;
        }

        // 4. Adjust balance according to payment method
        BalanceAdjustment balanceAdjustment
                = new BalanceAdjustment();

        boolean paymentSuccessful
                = balanceAdjustment.adjustBalance(
                        customerId,
                        totalAmount,
                        paymentMethod
                );

        if (!paymentSuccessful) {
            return null;
        }

        // 5. Create order
        int orderId = DataStore.nextOrderId++;

        Order newOrder = new Order(
                orderId,
                customerId,
                LocalDate.now(),
                totalAmount,
                "Pending",
                paymentMethod,
                expectedPickupDate,
                orderType,
                validDetails
        );

        // 6. Save order and its details
        DataStore.orders.add(newOrder);
        DataStore.orderDetails.addAll(validDetails);

        return newOrder;
    }

}
