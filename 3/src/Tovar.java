public final class Tovar {
    private final int tovarId;
    private final String name;
    private final double price;

    public Tovar(int tovarId, String name, double price) {
        this.tovarId = tovarId;
        this.name = name;
        this.price = price;
    }

    public int getTovarId() {
        return tovarId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}
