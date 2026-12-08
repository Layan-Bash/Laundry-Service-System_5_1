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
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Core Function 4 - Financial Reporting.
 *
 * Use case "Review Reports" (actor: Manager):
 *   - View Income Report : total income of a month per payment method
 *   - View Debt Report   : all customers with an unpaid debt balance
 */
public class FinancialReport {

    /**
     * Generates the monthly financial report from the orders in DataStore.
     *
     * @param month the month to report on (e.g. YearMonth.of(2026, 12))
     * @return the monthly report, or null if month is null
     */
    public MonthlyReport generateMonthlyReport(YearMonth month) {

        if (month == null) {
            return null;
        }

        double directIncome = 0;
        double subscriptionIncome = 0;
        double debtRecorded = 0;

        // 1. Total income of the month per payment method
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
                case SUBSCRIPTION:
                    subscriptionIncome += order.getTotalAmount();
                    break;
                case DEBT:
                    debtRecorded += order.getTotalAmount();
                    break;
                default:
                    break;
            }
        }

        // 2. Total unpaid debt of all customers
        double totalUnpaidDebt = 0;

        for (Customer c : getCustomersWithDebt()) {
            totalUnpaidDebt += -c.getAccountBalance();
        }

        // 3. Build the report (money stored with two decimal places)
        return new MonthlyReport(
                round2(directIncome),
                round2(subscriptionIncome),
                round2(debtRecorded),
                round2(totalUnpaidDebt)
        );
    }

    /**
     * Returns all customers with an unpaid debt (negative balance),
     * largest debt first.
     */
    public List<Customer> getCustomersWithDebt() {

        List<Customer> debtors = new ArrayList<>();

        for (Customer c : DataStore.customers) {
            if (c != null && c.getAccountBalance() < 0) {
                debtors.add(c);
            }
        }

        // most negative balance (largest debt) first
        Collections.sort(debtors, new Comparator<Customer>() {
            @Override
            public int compare(Customer a, Customer b) {
                return Double.compare(a.getAccountBalance(), b.getAccountBalance());
            }
        });

        return debtors;
    }

    /**
     * Debt report as text (trackUnpaidDebts() in the class diagram).
     */
    public String trackUnpaidDebts() {

        List<Customer> debtors = getCustomersWithDebt();

        if (debtors.isEmpty()) {
            return "No unpaid debts.\n";
        }

        StringBuilder sb = new StringBuilder();

        for (Customer c : debtors) {
            sb.append(String.format("%-5d %-15s %-12s %10.2f SAR%n",
                    c.getCustomerId(),
                    c.getName(),
                    c.getPhoneNumber(),
                    -c.getAccountBalance()));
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

        double totalIncome = r.getDirectIncome()
                + r.getSubscriptionIncome()
                + r.getDebtRecorded();

        StringBuilder sb = new StringBuilder();
        String line = "------------------------------------------------\n";

        sb.append("================================================\n");
        sb.append("  White Phil Laundry - Monthly Financial Report\n");
        sb.append("  Month: ").append(month).append("\n");
        sb.append("================================================\n\n");

        sb.append("INCOME BY PAYMENT METHOD\n").append(line);
        sb.append(String.format("%-25s %10.2f SAR%n", "Direct", r.getDirectIncome()));
        sb.append(String.format("%-25s %10.2f SAR%n", "Subscription", r.getSubscriptionIncome()));
        sb.append(String.format("%-25s %10.2f SAR%n", "Debt (recorded)", r.getDebtRecorded()));
        sb.append(line);
        sb.append(String.format("%-25s %10.2f SAR%n%n", "Total", round2(totalIncome)));

        sb.append("UNPAID DEBTS\n").append(line);
        sb.append(String.format("%-5s %-15s %-12s %14s%n", "ID", "Name", "Phone", "Debt"));
        sb.append(trackUnpaidDebts());
        sb.append(line);
        sb.append(String.format("%-25s %10.2f SAR%n", "Total unpaid debt", r.getTotalUnpaidDebt()));

        return sb.toString();
    }

    /**
     * Saves the monthly report to an output file,
     * e.g. financial_report_2026-12.txt
     *
     * @return the file name, or null if the month is null or saving failed
     */
    public String saveReportToFile(YearMonth month) {

        if (month == null) {
            return null;
        }

        String fileName = "financial_report_" + month + ".txt";

        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            out.print(reportToText(month));
        } catch (IOException e) {
            return null;
        }

        return fileName;
    }

    // Rounds money to two decimal places
    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

}
