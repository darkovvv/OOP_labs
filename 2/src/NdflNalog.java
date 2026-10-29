public class NdflNalog extends Nalog {
    private String platelshik;
    private double vychet;
    private boolean rezident;
    private int god;

    public NdflNalog() {
        this("НДФЛ", 13, 0, 30, "Иванов", 0, true, 2026);
    }

    public NdflNalog(String name, double stavka, double baseSum, int srokDney,
                     String platelshik, double vychet, boolean rezident, int god) {
        super(name, stavka, baseSum, srokDney);
        this.platelshik = platelshik;
        this.vychet = Math.max(0.0, vychet);
        this.rezident = rezident;
        this.god = god;
    }

    public NdflNalog(NdflNalog source) {
        super(source);
        this.platelshik = source.platelshik;
        this.vychet = source.vychet;
        this.rezident = source.rezident;
        this.god = source.god;
    }

    public String getPlatelshik() {
        return platelshik;
    }

    public void setPlatelshik(String platelshik) {
        this.platelshik = platelshik;
    }

    public double getVychet() {
        return vychet;
    }

    public void setVychet(double vychet) {
        if (vychet >= 0.0) {
            this.vychet = vychet;
        }
    }

    public boolean isRezident() {
        return rezident;
    }

    public void setRezident(boolean rezident) {
        this.rezident = rezident;
    }

    public int getGod() {
        return god;
    }

    public void setGod(int god) {
        if (god > 1990) {
            this.god = god;
        }
    }

    @Override
    public NdflNalog copy() {
        return new NdflNalog(this);
    }

    // вычет уменьшает доход для расчета налога
    @Override
    public double calcNalog() {
        double realBase = Math.max(0.0, getBaseSum() - vychet);
        double realStavka = getStavka();
        if (!rezident) {
            realStavka = 30;
        }
        return realBase * realStavka / 100.0;
    }

    public void applyDetiVychet(int kolvoDetey) {
        if (kolvoDetey > 0) {
            this.vychet += kolvoDetey * 1400.0;
        }
    }

    public double calcChistyDohod() {
        return getBaseSum() - calcNalog();
    }

    public boolean hasVychet() {
        return vychet > 0.0;
    }

    @Override
    public String toString() {
        return super.toString() + ", плательщик " + platelshik + ", вычет " + vychet;
    }
}
