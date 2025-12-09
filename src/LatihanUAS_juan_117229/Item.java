package LatihanUAS_juan_117229;

import java.io.Serializable;

public abstract class Item implements Discountable, Printable, Serializable {

    protected int id;
    protected String name;
    protected double price;
    protected int stock;
    protected String category;

    public Item(int id, String name, double price, int stock, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public String getCategory() { return category; }

    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }
    public void setCategory(String category) { this.category = category; }

    public void addStock(int qty) { this.stock += qty; }
    public void minusStock(int qty) { this.stock -= qty; }

    @Override
    public String printDetails() {
        return String.format("[%d] %s | Rp %.2f | Stok: %d | Kategori: %s",
                id, name, price, stock, category);
    }
}
