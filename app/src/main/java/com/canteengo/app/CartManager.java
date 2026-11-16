package com.canteengo.app;

import java.util.ArrayList;

public class CartManager {

    public static class CartItem {
        public String itemId;
        public String name;
        public double price;
        public int quantity;

        public CartItem(String itemId, String name, double price) {
            this.itemId = itemId;
            this.name = name;
            this.price = price;
            this.quantity = 1;
        }
    }

    public static ArrayList<CartItem> items = new ArrayList<>();

    public static void addItem(String itemId, String name, double price) {
        for (CartItem item : items) {
            if (item.itemId.equals(itemId)) {
                item.quantity++;
                return;
            }
        }

        items.add(new CartItem(itemId, name, price));
    }

    public static void increaseQuantity(CartItem item) {
        item.quantity++;
    }

    public static void decreaseQuantity(CartItem item) {
        if (item.quantity > 1) {
            item.quantity--;
        } else {
            removeItem(item);
        }
    }

    public static void removeItem(CartItem item) {
        items.remove(item);
    }

    public static void clearCart() {
        items.clear();
    }

    public static double getTotal() {
        double total = 0;

        for (CartItem item : items) {
            total += item.price * item.quantity;
        }

        return total;
    }
}
