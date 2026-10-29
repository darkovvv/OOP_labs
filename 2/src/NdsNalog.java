public class NdsNalog extends Nalog {
    private String tovarCategory;
    private boolean lgota;
    private boolean exportFlag;
    private String kodOkved;

    public NdsNalog() {
        this("НДС", 20, 0, 25, "Товары", false, false, "47.11");
    }

    public NdsNalog(String name, double stavka, double baseSum, int srokDney,
                    String tovarCategory, boolean lgota, boolean exportFlag, String kodOkved) {
        super(name, stavka, baseSum, srokDney);
        this.tovarCategory = tovarCategory;
        this.lgota = lgota;
        this.exportFlag = exportFlag;
        this.kodOkved = kodOkved;
    }

    public NdsNalog(NdsNalog source) {
        super(source);
        this.tovarCategory = source.tovarCategory;
        this.lgota = source.lgota;
        this.exportFlag = source.exportFlag;
        this.kodOkved = source.kodOkved;
    }

    public String getTovarCategory() {
        return tovarCategory;
    }

    public void setTovarCategory(String tovarCategory) {
        this.tovarCategory = tovarCategory;
    }

    public boolean isLgota() {
        return lgota;
    }

    public void setLgota(boolean lgota) {
        this.lgota = lgota;
    }

    public boolean isExportFlag() {
        return exportFlag;
    }

    public void setExportFlag(boolean exportFlag) {
        this.exportFlag = exportFlag;
    }

    public String getKodOkved() {
        return kodOkved;
    }

    public void setKodOkved(String kodOkved) {
        this.kodOkved = kodOkved;
    }

    @Override
    public NdsNalog copy() {
        return new NdsNalog(this);
    }

    // при экспорте налог равен нулю
    @Override
    public double calcNalog() {
        if (exportFlag) {
            return 0.0;
        }
        double realStavka = getStavka();
        if (lgota) {
            realStavka = 10;
        }
        return getBaseSum() * realStavka / 100.0;
    }

    public double calcPriceWithNds() {
        return getBaseSum() + calcNalog();
    }

    public void switchLgota() {
        lgota = !lgota;
    }

    public boolean isZeroStavka() {
        return exportFlag || (!lgota && getStavka() == 0);
    }

    @Override
    public String toString() {
        return super.toString() + ", категория " + tovarCategory + ", налог " + calcNalog();
    }
}
