import java.util.Random;

// класс закрыт от расширения
public final class Kurer extends Rabotnik {
    private final double shansNeyavki;
    private final double shtrafNeyavka;
    private final int secNaEd;
    private final int vyhodSec;
    private final int vydachaSec;
    private final Random rand;

    public Kurer(int workerId, String name) {
        this(workerId, name, 0.0, 500.0);
    }

    public Kurer(int workerId, String name, double shansNeyavki, double shtrafNeyavka) {
        super(workerId, name, 300.0);
        this.shansNeyavki = shansNeyavki;
        this.shtrafNeyavka = shtrafNeyavka;
        this.secNaEd = 30;
        this.vyhodSec = 60;
        this.vydachaSec = 60;
        this.rand = new Random();
    }

    @Override
    public String getRole() {
        return "kurer";
    }

    // проверка неявки на склад
    @Override
    public boolean nachatSmenu(Sklad sklad, int hours, double now) {
        if (shansNeyavki > 0.0 && rand.nextDouble() < shansNeyavki) {
            addShtraf(shtrafNeyavka);
            return false;
        }
        return super.nachatSmenu(sklad, hours, now);
    }

    // расчет времени доставки клиенту
    public double calcDostavkaTime(Sklad sklad, User user) {
        double dist = Math.hypot(user.getX() - sklad.getX(), user.getY() - sklad.getY());
        return vyhodSec + dist * secNaEd + vydachaSec;
    }

    // расчет времени возврата обратно
    public double calcVozvratTime(Sklad sklad, User user) {
        double dist = Math.hypot(user.getX() - sklad.getX(), user.getY() - sklad.getY());
        return dist * secNaEd;
    }

    // доставка заказа и возврат
    @Override
    public double vypolnitRabotu(Zakaz zakaz, double startTime, Sklad sklad) {
        if (sklad == null) {
            return -1.0;
        }
        double dostavka = calcDostavkaTime(sklad, zakaz.getUser());
        double vozvrat = calcVozvratTime(sklad, zakaz.getUser());
        if (!canWork(startTime, dostavka + vozvrat)) {
            return -1.0;
        }
        zanyatDo(startTime + dostavka + vozvrat);
        return dostavka;
    }
}
