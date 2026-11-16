import java.util.Map;

// класс закрыт от расширения
public final class User {
    private final int userId;
    private final String name;
    private final int x;
    private final int y;
    private final boolean soglasieChastichno;

    public User(int userId, String name, int x, int y) {
        this(userId, name, x, y, true);
    }

    public User(int userId, String name, int x, int y, boolean soglasieChastichno) {
        this.userId = userId;
        this.name = name;
        this.x = x;
        this.y = y;
        this.soglasieChastichno = soglasieChastichno;
    }

    public int getUserId() {
        return userId;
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

    // создание нового заказа
    public Zakaz sozdatZakaz(Map<Integer, Integer> items) {
        return new Zakaz(this, items);
    }

    // уточнение согласия на неполный заказ
    public boolean sprositChastichno() {
        return soglasieChastichno;
    }
}
