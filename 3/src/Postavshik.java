import java.util.HashMap;
import java.util.Map;

public class Postavshik {
    private final String name;
    private final Map<Integer, Tovar> tovary;
    private final Map<Integer, Integer> stoki;

    public Postavshik(String name) {
        this.name = name;
        this.tovary = new HashMap<>();
        this.stoki = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    // добавление товара поставщику
    public void addTovar(Tovar tovar, int count) {
        if (count <= 0) {
            return;
        }
        int tid = tovar.getTovarId();
        tovary.put(tid, tovar);
        stoki.put(tid, stoki.getOrDefault(tid, 0) + count);
    }

    public int getOstatok(int tovarId) {
        return stoki.getOrDefault(tovarId, 0);
    }

    public Tovar getTovar(int tovarId) {
        return tovary.get(tovarId);
    }

    // отгрузка доступного количества товара
    public Map<Integer, Integer> otgruzit(Map<Integer, Integer> zapros) {
        Map<Integer, Integer> privezeno = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : zapros.entrySet()) {
            int tid = entry.getKey();
            int nuzhno = entry.getValue();
            int est = stoki.getOrDefault(tid, 0);
            if (est <= 0 || nuzhno <= 0) {
                continue;
            }
            int otdat = Math.min(est, nuzhno);
            stoki.put(tid, est - otdat);
            privezeno.put(tid, otdat);
        }
        return privezeno;
    }
}
