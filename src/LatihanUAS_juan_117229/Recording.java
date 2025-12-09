package LatihanUAS_juan_117229;

public class Recording extends Item {

    private int durationInMinutes;

    public Recording(int id, String name, double price, int stock, int duration) {
        super(id, name, price, stock, "Recording");
        this.durationInMinutes = duration;
    }

    public int getDurationInMinutes() { return durationInMinutes; }
    public void setDurationInMinutes(int duration) { this.durationInMinutes = duration; }

    @Override
    public double countDiscount(int quantity) {
        return 0; 
    }

    @Override
    public String printDetails() {
        return super.printDetails() + " | Durasi: " + durationInMinutes + " menit";
    }
}
