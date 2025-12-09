package LatihanUAS_juan_117229;

public class Merchandise extends Item {

    private String type;

    public Merchandise(int id, String name, double price, int stock, String type) {
        super(id, name, price, stock, "Merchandise");
        this.type = type;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public double countDiscount(int quantity) {
        if (quantity > 3) return 0.10; // Diskon 10%
        return 0;
    }

    @Override
    public String printDetails() {
        return super.printDetails() + " | Type: " + type;
    }
}
