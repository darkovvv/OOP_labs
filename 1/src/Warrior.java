public class Warrior extends GameCharacter {
    private int bronya;
    private int silaUdara;
    private String oruzhie;
    private int yarost;

    public Warrior() {
        this("Воин", 0, 0, true, 100, 1, 0, 50, 10, 15, "Меч", 0);
    }

    public Warrior(String name, int posX, int posY, boolean vidimost,
                   int hp, int level, int opyt, int vynoslivost,
                   int bronya, int silaUdara, String oruzhie, int yarost) {
        super(name, posX, posY, vidimost, hp, level, opyt, vynoslivost);
        this.bronya = Math.max(0, bronya);
        this.silaUdara = Math.max(1, silaUdara);
        this.oruzhie = oruzhie;
        this.yarost = Math.max(0, yarost);
    }

    public Warrior(Warrior other) {
        super(other);
        this.bronya = other.bronya;
        this.silaUdara = other.silaUdara;
        this.oruzhie = other.oruzhie;
        this.yarost = other.yarost;
    }

    public int getBronya() {
        return bronya;
    }

    public void setBronya(int bronya) {
        this.bronya = Math.max(0, bronya);
    }

    public int getSilaUdara() {
        return silaUdara;
    }

    public void setSilaUdara(int silaUdara) {
        if (silaUdara > 0) {
            this.silaUdara = silaUdara;
        }
    }

    public String getOruzhie() {
        return oruzhie;
    }

    public void setOruzhie(String oruzhie) {
        this.oruzhie = oruzhie;
    }

    public int getYarost() {
        return yarost;
    }

    public void setYarost(int yarost) {
        this.yarost = Math.max(0, yarost);
    }

    // ярость усиливает удар
    public int attack(GameCharacter target) {
        if (target == null || !isAlive() || !target.isAlive()) {
            return 0;
        }
        int totalUron = silaUdara + yarost / 2;
        target.takeDamage(totalUron);
        yarost += 5;
        return totalUron;
    }

    // часть входящего урона гасится броней
    public void blockUron(int incomingUron) {
        if (incomingUron > bronya) {
            takeDamage(incomingUron - bronya);
        }
    }

    public void upOruzhie(int bonus) {
        if (bonus > 0) {
            silaUdara += bonus;
        }
    }

    public void battleCry() {
        if (getVynoslivost() >= 10) {
            setVynoslivost(getVynoslivost() - 10);
            yarost += 15;
        }
    }

    @Override
    public String toString() {
        return super.toString() + ", оружие " + oruzhie + ", броня " + bronya;
    }
}
