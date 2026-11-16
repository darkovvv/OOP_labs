import java.util.Map;

public final class Kladovshik extends Rabotnik {
    public Kladovshik(int workerId, String name) {
        super(workerId, name, 300.0);
    }

    @Override
    public String getRole() {
        return "kladovshik";
    }

    // подсчет времени сборки заказа
    public static double calcSborkaTime(Map<Integer, Integer> items) {
        return items.size() * 45.0;
    }

    // сборка позиций заказа
    @Override
    public double vypolnitRabotu(Zakaz zakaz, double startTime, Sklad sklad) {
        double sborka = calcSborkaTime(zakaz.getItems());
        if (!canWork(startTime, sborka)) {
            return -1.0;
        }
        zanyatDo(startTime + sborka);
        return sborka;
    }
}
