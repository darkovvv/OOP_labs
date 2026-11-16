import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// класс закрыт от расширения
public final class Sklad {
    private final String name;
    private final int x;
    private final int y;
    private final int openHour;
    private final int closeHour;
    private final Map<Integer, Tovar> tovary;
    private final Map<Integer, Integer> stoki;
    private final List<Kladovshik> kladovshiki;
    private final List<Kurer> kurery;
    private final List<Zakaz> zakazy;

    public Sklad(String name, int x, int y) {
        this(name, x, y, 0, 24);
    }

    public Sklad(String name, int x, int y, int openHour, int closeHour) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.openHour = openHour;
        this.closeHour = closeHour;
        this.tovary = new HashMap<>();
        this.stoki = new HashMap<>();
        this.kladovshiki = new ArrayList<>();
        this.kurery = new ArrayList<>();
        this.zakazy = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public boolean vernyKoordinaty() {
        return x >= 1 && x <= 100 && y >= 1 && y <= 100;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getOpenHour() {
        return openHour;
    }

    public int getCloseHour() {
        return closeHour;
    }

    public int getOstatok(int tovarId) {
        return stoki.getOrDefault(tovarId, 0);
    }

    public int getZakazyCount() {
        return zakazy.size();
    }

    // проверка графика работы склада
    public boolean isOpen(int currentHour) {
        if (openHour == 0 && closeHour == 24) {
            return true;
        }
        if (openHour < closeHour) {
            return currentHour >= openHour && currentHour < closeHour;
        }
        return currentHour >= openHour || currentHour < closeHour;
    }

    public boolean isOpen() {
        return isOpen(LocalTime.now().getHour());
    }

    // пополнение стоков от поставщика
    public Map<Integer, Integer> zakazatUPostavshika(Postavshik postavshik, Map<Integer, Integer> zapros) {
        Map<Integer, Integer> privezeno = postavshik.otgruzit(zapros);
        for (Map.Entry<Integer, Integer> entry : privezeno.entrySet()) {
            int tid = entry.getKey();
            int count = entry.getValue();
            stoki.put(tid, stoki.getOrDefault(tid, 0) + count);
            tovary.put(tid, postavshik.getTovar(tid));
        }
        return privezeno;
    }

    // добавление работника на смену
    public void prinyatRabotnika(Rabotnik rabotnik) {
        if (rabotnik instanceof Kladovshik) {
            Kladovshik k = (Kladovshik) rabotnik;
            if (!kladovshiki.contains(k)) {
                kladovshiki.add(k);
            }
        } else if (rabotnik instanceof Kurer) {
            Kurer k = (Kurer) rabotnik;
            if (!kurery.contains(k)) {
                kurery.add(k);
            }
        }
    }

    // снятие работника со смены
    public void ubratRabotnika(Rabotnik rabotnik) {
        kladovshiki.remove(rabotnik);
        kurery.remove(rabotnik);
    }

    // сверка наличия товаров
    private void proveritStoki(Map<Integer, Integer> items,
                               Map<Integer, Integer> dostupno,
                               Map<Integer, Integer> neHvataet) {
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            int tid = entry.getKey();
            int nuzhno = entry.getValue();
            if (nuzhno <= 0) {
                continue;
            }
            int est = stoki.getOrDefault(tid, 0);
            if (est >= nuzhno) {
                dostupno.put(tid, nuzhno);
            } else if (est > 0) {
                dostupno.put(tid, est);
                neHvataet.put(tid, nuzhno - est);
            } else {
                neHvataet.put(tid, nuzhno);
            }
        }
    }

    private Kladovshik naitiKladovshika(double now, double sborka) {
        for (Kladovshik k : kladovshiki) {
            if (k.canWork(now, sborka)) {
                return k;
            }
        }
        return null;
    }

    // курьер должен успеть вернуться до конца смены
    private Kurer naitiKurera(User user, double start) {
        for (Kurer k : kurery) {
            double vremya = k.calcDostavkaTime(this, user) + k.calcVozvratTime(this, user);
            if (k.canWork(start, vremya)) {
                return k;
            }
        }
        return null;
    }

    // расчет ожидаемого времени обработки
    public double otsenitVremya(Zakaz zakaz, double now, int currentHour) {
        if (!isOpen(currentHour) || !vernyKoordinaty() || !zakaz.getUser().vernyKoordinaty()) {
            return -1.0;
        }
        Map<Integer, Integer> dostupno = new HashMap<>();
        Map<Integer, Integer> neHvataet = new HashMap<>();
        proveritStoki(zakaz.getItems(), dostupno, neHvataet);
        if (dostupno.isEmpty()) {
            return -1.0;
        }
        double sborka = Kladovshik.calcSborkaTime(dostupno);
        if (naitiKladovshika(now, sborka) == null) {
            return -1.0;
        }
        Kurer kurer = naitiKurera(zakaz.getUser(), now + sborka);
        if (kurer == null) {
            return -1.0;
        }
        return sborka + kurer.calcDostavkaTime(this, zakaz.getUser());
    }

    // прием и выполнение заказа
    public boolean prinyatZakaz(Zakaz zakaz, double now, int currentHour, boolean askClient) {
        if (!vernyKoordinaty() || !zakaz.getUser().vernyKoordinaty()) {
            zakaz.setStatus("neverny_koordinaty");
            return false;
        }
        if (!isOpen(currentHour)) {
            zakaz.setStatus("sklad_zakryt");
            return false;
        }

        Map<Integer, Integer> dostupno = new HashMap<>();
        Map<Integer, Integer> neHvataet = new HashMap<>();
        proveritStoki(zakaz.getItems(), dostupno, neHvataet);

        if (!neHvataet.isEmpty() && askClient) {
            if (!zakaz.getUser().sprositChastichno()) {
                zakaz.setStatus("otmenen");
                return false;
            }
        }

        if (dostupno.isEmpty()) {
            zakaz.setStatus("net_tovarov");
            return false;
        }

        double sborka = Kladovshik.calcSborkaTime(dostupno);
        Kladovshik kladovshik = naitiKladovshika(now, sborka);
        Kurer kurer = naitiKurera(zakaz.getUser(), now + sborka);
        if (kladovshik == null || kurer == null) {
            zakaz.setStatus("net_rabotnikov");
            return false;
        }

        // списание товаров со склада
        for (Map.Entry<Integer, Integer> entry : dostupno.entrySet()) {
            int tid = entry.getKey();
            stoki.put(tid, stoki.get(tid) - entry.getValue());
        }

        zakaz.updateItems(dostupno);
        kladovshik.vypolnitRabotu(zakaz, now, this);
        double dostavka = kurer.vypolnitRabotu(zakaz, now + sborka, this);

        zakaz.setInfo(name, kladovshik, kurer, sborka, dostavka);
        zakaz.setStatus("dostavlen");
        zakazy.add(zakaz);
        return true;
    }
}
