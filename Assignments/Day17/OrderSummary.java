package com.example;




import java.sql.Timestamp;

public class OrderSummary {

    private int orderId;
    private String customerName;
    private String productName;
    private int quantity;
    private String status;
    private Timestamp orderDate;

    public OrderSummary(int orderId,
                        String customerName,
                        String productName,
                        int quantity,
                        String status,
                        Timestamp orderDate) {

        this.orderId = orderId;
        this.customerName = customerName;
        this.productName = productName;
        this.quantity = quantity;
        this.status = status;
        this.orderDate = orderDate;
    }

    @Override
    public String toString() {
        return "OrderSummary{" +
                "orderId=" + orderId +
                ", customerName='" + customerName + '\'' +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", status='" + status + '\'' +
                ", orderDate=" + orderDate +
                '}';
    }
}
