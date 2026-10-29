public abstract class Nalog implements TaxPrototype, TaxCalculable {
    private String name;
    private double stavka;
    private double baseSum;
    private int srokDney;

    public Nalog() {
        this("Налог", 13, 0, 30);
    }

    public Nalog(String name, double stavka, double baseSum, int srokDney) {
        this.name = name;
        this.stavka = Math.max(0.0, stavka);
        this.baseSum = Math.max(0.0, baseSum);
        this.srokDney = Math.max(1, srokDney);
    }

    public Nalog(Nalog source) {
        this.name = source.name;
        this.stavka = source.stavka;
        this.baseSum = source.baseSum;
        this.srokDney = source.srokDney;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getStavka() {
        return stavka;
    }

    public void setStavka(double stavka) {
        if (stavka >= 0.0) {
            this.stavka = stavka;
        }
    }

    public double getBaseSum() {
        return baseSum;
    }

    public void setBaseSum(double baseSum) {
        if (baseSum >= 0.0) {
            this.baseSum = baseSum;
        }
    }

    public int getSrokDney() {
        return srokDney;
    }

    public void setSrokDney(int srokDney) {
        if (srokDney > 0) {
            this.srokDney = srokDney;
        }
    }

    @Override
    public abstract Nalog copy();

    @Override
    public double calcNalog() {
        return baseSum * stavka / 100.0;
    }

    // пеня за дни просрочки
    public double calcPenya(int prosrochkaDney) {
        if (prosrochkaDney <= 0) {
            return 0.0;
        }
        double raw = calcNalog() * 0.0003 * prosrochkaDney;
        return Math.round(raw * 100.0) / 100.0;
    }

    public boolean isBolshayaStavka() {
        return stavka >= 15.0;
    }

    public void changeStavka(double delta) {
        setStavka(stavka + delta);
    }

    @Override
    public String toString() {
        return name + ", база " + baseSum + ", ставка " + stavka + "%";
    }
}
