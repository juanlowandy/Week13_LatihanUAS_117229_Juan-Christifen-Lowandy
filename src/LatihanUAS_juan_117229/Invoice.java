package LatihanUAS_juan_117229;

import java.time.LocalDate;

public class Invoice implements Printable {

    private Item item;
    private int quantity;
    private double totalAmount;
    private LocalDate purchasedDate;

    public Invoice(Item item, int quantity, double total) {
        this.item = item;
        this.quantity = quantity;
        this.totalAmount = total;
        this.purchasedDate = LocalDate.now();
    }

    public Item getItem() { return item; }
    public int getQuantity() { return quantity; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDate getPurchasedDate() { return purchasedDate; }

    @Override
    public String printDetails() {
        return String.format("%s | Qty: %d | Total: Rp %.2f | Tanggal: %s",
                item.getName(), quantity, totalAmount, purchasedDate);
    }
}
