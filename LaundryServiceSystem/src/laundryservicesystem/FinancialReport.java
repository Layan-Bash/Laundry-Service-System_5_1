/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laundryservicesystem;


import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

 * Core Function 4 - Financial Reporting.
 *
 * Use case "Review Reports" (actor: Manager):
 *   - View Income Report : total income of a month per payment method
 *   - View Debt Report   : all customers with an unpaid debt balance
 */
public class FinancialReport {

    public MonthlyReport generateMonthlyReport(YearMonth month) {

        if (month == null) {
            return null;
        }

        double directIncome = 0;
        double subscriptionIncome = 0;
        double debtRecorded = 0;

        // 1. Calculate direct orders and debts recorded
        for (Order order : DataStore.orders) {

            if (order == null
                    || order.getOrderDate() == null
                    || order.getPaymentMethod() == null) {
                continue;
            }

            if (!YearMonth.from(order.getOrderDate()).equals(month)) {
                continue;
            }

            switch (order.getPaymentMethod()) {
                case DIRECT:
                    directIncome += order.getTotalAmount();
                    break;

                case DEBT:
                    debtRecorded += order.getTotalAmount();
                    break;

                case SUBSCRIPTION:
                    // Already counted when the subscription was purchased
                    break;

                default:
                    break;
            }
        }

        // 2. Calculate subscription purchases during the month
        for (Subscription s : DataStore.subscriptions) {

            if (s == null || s.getPurchaseDate() == null) {
                continue;
            }

            if (YearMonth.from(s.getPurchaseDate()).equals(month)) {
                subscriptionIncome += s.getAmountPaid();
            }
        }

        // 3. Calculate current unpaid debt
        double totalUnpaidDebt = 0;

        for (Customer c : getCustomersWithDebt()) {
            totalUnpaidDebt += -c.getAccountBalance();
        }

        return new MonthlyReport(
                round2(directIncome),
                round2(subscriptionIncome),
                round2(debtRecorded),
                round2(totalUnpaidDebt)
        );
    }

    /**
     * Returns all customers with unpaid debt, largest debt first.
     */
    public List<Customer> getCustomersWithDebt() {

        List<Customer> debtors = new ArrayList<>();

        for (Customer c : DataStore.customers) {
            if (c != null && c.getAccountBalance() < 0) {
                debtors.add(c);
            }
        }

        Collections.sort(debtors, new Comparator<Customer>() {
            @Override
            public int compare(Customer a, Customer b) {
                return Double.compare(
                        a.getAccountBalance(),
                        b.getAccountBalance()
                );
            }
        });

        return debtors;
    }

    /**
     * Returns the list of customers with unpaid debts.
     */
    public String trackUnpaidDebts() {

        List<Customer> debtors = getCustomersWithDebt();

        if (debtors.isEmpty()) {
            return "No unpaid debts.\n";
        }

        StringBuilder sb = new StringBuilder();

        for (Customer c : debtors) {
            sb.append(String.format(
                    "%-5d %-15s %-12s %10.2f SAR%n",
                    c.getCustomerId(),
                    c.getName(),
                    c.getPhoneNumber(),
                    -c.getAccountBalance()
            ));
        }

        return sb.toString();
    }

    /**
     * Builds the full monthly report as text.
     */
    public String reportToText(YearMonth month) {

        MonthlyReport r = generateMonthlyReport(month);

        if (r == null) {
            return "";
        }

        double totalIncome
                = r.getDirectIncome() + r.getSubscriptionIncome();

        StringBuilder sb = new StringBuilder();
        String line = "------------------------------------------------\n";

        sb.append("================================================\n");
        sb.append("  White Phil Laundry - Monthly Financial Report\n");
        sb.append("  Month: ").append(month).append("\n");
        sb.append("================================================\n\n");

        sb.append("COLLECTED INCOME BY PAYMENT METHOD\n").append(line);

        sb.append(String.format(
                "%-25s %10.2f SAR%n",
                "Direct", r.getDirectIncome()
        ));
        sb.append(String.format(
                "%-25s %10.2f SAR%n",
                "Subscription Purchases", r.getSubscriptionIncome()
        ));
        sb.append(line);

        sb.append(String.format(
                "%-25s %10.2f SAR%n%n",
                "Total Collected Income", round2(totalIncome)
        ));

        sb.append("DEBT RECORDED DURING THE MONTH\n").append(line);

        sb.append(String.format(
                "%-25s %10.2f SAR%n%n",
                "Debt Recorded", r.getDebtRecorded()
        ));

        sb.append("CURRENT UNPAID DEBTS\n").append(line);

        sb.append(String.format(
                "%-5s %-15s %-12s %14s%n",
                "ID", "Name", "Phone", "Debt"
        ));

        sb.append(trackUnpaidDebts());
        sb.append(line);

        sb.append(String.format(
                "%-25s %10.2f SAR%n",
                "Total Unpaid Debt", r.getTotalUnpaidDebt()
        ));

        return sb.toString();
    }

    /**
     * Saves the monthly report to an output file.
     */
    public String saveReportToFile(YearMonth month) {

        if (month == null) {
            return null;
        }

        String fileName = "financial_report_" + month + ".txt";

        try (PrintWriter out
                = new PrintWriter(new FileWriter(fileName))) {

            out.print(reportToText(month));

        } catch (IOException e) {
            return null;
        }

        return fileName;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

}
