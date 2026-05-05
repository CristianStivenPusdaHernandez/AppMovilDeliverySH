package com.utn.apirestdemo2;

import java.util.List;

public class Order {
    public int id;
    public int customer_id;
    public int restaurant_id;
    public Integer driver_id;
    public String delivery_address;
    public double total_amount;
    public String status;

    public List<OrderItem> items;
}