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
import java.util.ArrayList;

public class DataStore {
   

    public static ArrayList<Customer> customers
            = new ArrayList<>();

    public static ArrayList<Service> services
            = new ArrayList<>();

    public static ArrayList<Order> orders
            = new ArrayList<>();
    
    public static int nextOrderId = 1;

    public static ArrayList<OrderDetail> orderDetails
            = new ArrayList<>();

    public static ArrayList<Subscription> subscriptions
            = new ArrayList<>();

}
