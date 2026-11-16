// абстрактный базовый класс работника
public abstract class Rabotnik {
    private final int workerId;
    private final String name;
    private final double stavkaChas;
    private int smenaHours;
    private double smenaStart;
    private double smenaEnd;
    private double busyUntil;
    private double money;
    private double shtraf;
    private boolean naSmene;
    private Sklad sklad;

    public Rabotnik(int workerId, String name, double stavkaChas) {
        this.workerId = workerId;
        this.name = name;
        this.stavkaChas = stavkaChas;
    }

    public int getWorkerId() {
        return workerId;
    }

    public String getName() {
        return name;
    }

    public double getMoney() {
        return money;
    }

    public double getShtraf() {
        return shtraf;
    }

    public boolean isNaSmene() {
        return naSmene;
    }

    public double getBusyUntil() {
        return busyUntil;
    }

    public double getSmenaStart() {
        return smenaStart;
    }

    public double getSmenaEnd() {
        return smenaEnd;
    }

    public abstract String getRole();

    public abstract double vypolnitRabotu(Zakaz zakaz, double startTime, Sklad sklad);

    // выход работника на смену
    public boolean nachatSmenu(Sklad sklad, int hours, double now) {
        if (hours <= 0 || naSmene || sklad == null) {
            return false;
        }
        this.smenaHours = hours;
        this.smenaStart = now;
        this.smenaEnd = now + hours * 3600.0;
        this.busyUntil = now;
        this.naSmene = true;
        this.sklad = sklad;
        sklad.prinyatRabotnika(this);
        return true;
    }

    public boolean nachatSmenu(Sklad sklad, int hours) {
        return nachatSmenu(sklad, hours, System.currentTimeMillis() / 1000.0);
    }

    // проверка доступности на интервале
    public boolean canWork(double startTime, double duration) {
        if (!naSmene) {
            return false;
        }
        if (startTime < busyUntil) {
            return false;
        }
        return startTime + duration <= smenaEnd;
    }

    // фиксация времени занятости
    protected void zanyatDo(double endTime) {
        this.busyUntil = endTime;
    }

    // добавление штрафа работнику
    public void addShtraf(double summa) {
        if (summa > 0) {
            this.shtraf += summa;
        }
    }

    // завершение смены и оплата
    public double zakonchitSmenu(double now) {
        if (!naSmene || now < smenaEnd) {
            return 0.0;
        }
        double oplata = smenaHours * stavkaChas;
        if (shtraf > 0) {
            double spisanie = Math.min(oplata, shtraf);
            oplata -= spisanie;
            shtraf -= spisanie;
        }
        money += oplata;
        if (sklad != null) {
            sklad.ubratRabotnika(this);
        }
        naSmene = false;
        smenaHours = 0;
        sklad = null;
        return oplata;
    }

    public double zakonchitSmenu() {
        return zakonchitSmenu(System.currentTimeMillis() / 1000.0);
    }
}
