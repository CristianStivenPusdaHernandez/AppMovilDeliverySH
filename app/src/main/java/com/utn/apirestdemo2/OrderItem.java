package com.utn.apirestdemo2;

public class OrderItem {
    public int product_id;
    public int quantity;
    public double price_at_time;
    public OrderItem() {}
    public OrderItem(int product_id, int quantity) {
        this.product_id = product_id;
        this.quantity = quantity;
    }
}