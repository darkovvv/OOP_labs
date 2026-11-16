import java.util.ArrayList;
import java.util.List;

// управление несколькими складами
public class DostavkaService {
    private final List<Sklad> sklady;

    public DostavkaService() {
        this.sklady = new ArrayList<>();
    }

    public void addSklad(Sklad sklad) {
        if (sklad != null) {
            sklady.add(sklad);
        }
    }

    // выбор самого быстрого открытого склада
    public Sklad vybratSklad(Zakaz zakaz, double now, int currentHour) {
        Sklad bestSklad = null;
        double bestTime = -1.0;
        for (Sklad sklad : sklady) {
            double ozhidaemoe = sklad.otsenitVremya(zakaz, now, currentHour);
            if (ozhidaemoe < 0) {
                continue;
            }
            if (bestSklad == null || ozhidaemoe < bestTime) {
                bestTime = ozhidaemoe;
                bestSklad = sklad;
            }
        }
        return bestSklad;
    }

    // передача заказа на лучший склад
    public boolean obrabotatZakaz(Zakaz zakaz, double now, int currentHour, boolean askClient) {
        Sklad bestSklad = vybratSklad(zakaz, now, currentHour);
        if (bestSklad == null) {
            zakaz.setStatus("net_sklada");
            return false;
        }
        return bestSklad.prinyatZakaz(zakaz, now, currentHour, askClient);
    }
}
