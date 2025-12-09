package LatihanUAS_juan_117229;

import java.time.LocalDate;

public class Ticket extends Item {

    private LocalDate validUntil;

    public Ticket(int id, String name, double price, int stock, LocalDate validUntil) {
        super(id, name, price, stock, "Ticket");
        this.validUntil = validUntil;
    }

    public LocalDate getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDate date) { this.validUntil = date; }

    @Override
    public double countDiscount(int quantity) {
        return 0; 
    }

    @Override
    public String printDetails() {
        return super.printDetails() + " | Berlaku Sampai: " + validUntil;
    }
}
