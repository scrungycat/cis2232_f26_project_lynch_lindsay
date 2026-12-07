package info.hccis.model;

import info.hccis.student.util.CisUtility;

public class CoffeeOrder {
    private Integer id;
    private String customerName;
    private String drinkType;
    private String drinkSize;
    private String milkType;
    private Integer quantity;
    private Double unitPrice;
    private Integer extraShots;
    private Double milkSurcharge;
    private String orderStatus;
    private String orderDate;
    private double subtotal;
    private double tax;
    private double grandTotal;

    public CoffeeOrder() {
        this.orderDate = CisUtility.getCurrentDate("yyyy-MM-dd");   // satisfies @NotBlank on server
        this.orderStatus = "Pending";
        this.quantity = 1;
        this.extraShots = 0;
    }

    public void getInformation() {
        customerName = CisUtility.getInputString("Customer name: ");
        drinkType    = CisUtility.getInputString("Drink type: ");
        drinkSize    = CisUtility.getInputString("Size (Small/Medium/Large): ");
        milkType     = CisUtility.getInputString("Milk (None/Whole/Oat/Almond): ");
        quantity     = CisUtility.getInputInt("Quantity: ");
        extraShots   = CisUtility.getInputInt("Extra shots: ");
    }

    public Integer getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getDrinkType() { return drinkType; }

    @Override
    public String toString() {
        return "Order #" + id + " | " + customerName + " | " + drinkSize + " " + drinkType
                + " x" + quantity + " | " + orderStatus + " | " + orderDate
                + String.format(" | Total $%.2f", grandTotal);
    }
}