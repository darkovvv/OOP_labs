import java.util.HashMap;
import java.util.Map;

public class Zakaz {
    private static int nextId = 1;

    private final int zakazId;
    private final User user;
    private Map<Integer, Integer> items;
    private String status;
    private double sborkaTime;
    private double dostavkaTime;
    private double ozhidaemoeTime;
    private Kladovshik sborshik;
    private Kurer kurer;
    private String skladName;

    public Zakaz(User user, Map<Integer, Integer> items) {
        this.zakazId = nextId++;
        this.user = user;
        this.items = new HashMap<>(items);
        this.status = "new";
    }

    public int getZakazId() {
        return zakazId;
    }

    public User getUser() {
        return user;
    }

    public Map<Integer, Integer> getItems() {
        return new HashMap<>(items);
    }

    public String getStatus() {
        return status;
    }

    public double getSborkaTime() {
        return sborkaTime;
    }

    public double getDostavkaTime() {
        return dostavkaTime;
    }

    public double getOzhidaemoeTime() {
        return ozhidaemoeTime;
    }

    public Kladovshik getSborshik() {
        return sborshik;
    }

    public Kurer getKurer() {
        return kurer;
    }

    public String getSkladName() {
        return skladName;
    }

    // обновление состава заказа
    public void updateItems(Map<Integer, Integer> newItems) {
        this.items = new HashMap<>(newItems);
    }

    public void setStatus(String newStatus) {
        this.status = newStatus;
    }

    // запись данных об исполнении
    public void setInfo(String skladName, Kladovshik sborshik, Kurer kurer,
                        double sborkaTime, double dostavkaTime) {
        this.skladName = skladName;
        this.sborshik = sborshik;
        this.kurer = kurer;
        this.sborkaTime = sborkaTime;
        this.dostavkaTime = dostavkaTime;
        this.ozhidaemoeTime = sborkaTime + dostavkaTime;
    }
}
