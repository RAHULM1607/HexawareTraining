package Day15assign;


import java.time.LocalDate;

class Order {
    int orderId;
    double amount;
    String pincode;
    boolean stockAvailable;
    LocalDate couponExpiry;
    String paymentMode;

    public Order(int orderId, double amount, String pincode,
                 boolean stockAvailable, LocalDate couponExpiry,
                 String paymentMode) {

        this.orderId = orderId;
        this.amount = amount;
        this.pincode = pincode;
        this.stockAvailable = stockAvailable;
        this.couponExpiry = couponExpiry;
        this.paymentMode = paymentMode;
    }

    public int getOrderId() {
        return orderId;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return "Order ID: " + orderId + ", Amount: " + amount;
    }
}

