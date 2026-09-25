public class GameCharacter extends GameObject {
    private int hp;
    private int level;
    private int opyt;
    private int vynoslivost;

    public GameCharacter() {
        this("Персонаж", 0, 0, true, 100, 1, 0, 50);
    }

    public GameCharacter(String name, int posX, int posY, boolean vidimost,
                         int hp, int level, int opyt, int vynoslivost) {
        super(name, posX, posY, vidimost);
        this.hp = Math.max(0, hp);
        this.level = Math.max(1, level);
        this.opyt = Math.max(0, opyt);
        this.vynoslivost = Math.max(0, vynoslivost);
    }

    public GameCharacter(GameCharacter other) {
        super(other);
        this.hp = other.hp;
        this.level = other.level;
        this.opyt = other.opyt;
        this.vynoslivost = other.vynoslivost;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, hp);
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        if (level >= 1) {
            this.level = level;
        }
    }

    public int getOpyt() {
        return opyt;
    }

    public void setOpyt(int opyt) {
        this.opyt = Math.max(0, opyt);
    }

    public int getVynoslivost() {
        return vynoslivost;
    }

    public void setVynoslivost(int vynoslivost) {
        this.vynoslivost = Math.max(0, vynoslivost);
    }

    public void takeDamage(int uron) {
        if (uron <= 0) {
            return;
        }
        setHp(hp - uron);
    }

    public void heal(int amount) {
        if (amount > 0 && isAlive()) {
            hp += amount;
        }
    }

    // каждая сотня опыта дает уровень
    public void addOpyt(int points) {
        if (points <= 0) {
            return;
        }
        opyt += points;
        while (opyt >= 100) {
            opyt -= 100;
            level++;
            vynoslivost += 10;
        }
    }

    public boolean isAlive() {
        return hp > 0;
    }

    @Override
    public String toString() {
        return super.toString() + ", здоровье " + hp + ", уровень " + level;
    }
}
