public class GameObject {
    private String name;
    private int posX;
    private int posY;
    private boolean vidimost;

    public GameObject() {
        this("Объект", 0, 0, true);
    }

    public GameObject(String name, int posX, int posY, boolean vidimost) {
        this.name = name;
        this.posX = posX;
        this.posY = posY;
        this.vidimost = vidimost;
    }

    public GameObject(GameObject other) {
        this.name = other.name;
        this.posX = other.posX;
        this.posY = other.posY;
        this.vidimost = other.vidimost;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPosX() {
        return posX;
    }

    public void setPosX(int posX) {
        this.posX = posX;
    }

    public int getPosY() {
        return posY;
    }

    public void setPosY(int posY) {
        this.posY = posY;
    }

    public boolean isVidimost() {
        return vidimost;
    }

    public void setVidimost(boolean vidimost) {
        this.vidimost = vidimost;
    }

    // сдвиг объекта по карте
    public void move(int dx, int dy) {
        this.posX += dx;
        this.posY += dy;
    }

    public void toggleVidimost() {
        this.vidimost = !this.vidimost;
    }

    public double distToZero() {
        return Math.hypot(posX, posY);
    }

    public void resetPosition() {
        this.posX = 0;
        this.posY = 0;
    }

    @Override
    public String toString() {
        return name + ", координаты " + posX + ", " + posY;
    }
}
