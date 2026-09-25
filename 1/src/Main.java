import java.util.Scanner;

public class Main {
    private static Scanner in = new Scanner(System.in);
    private static boolean auto;
    private static int count;

    public static Scanner getIn() { return in; }
    public static void setIn(Scanner input) { in = input; }
    public static boolean isAuto() { return auto; }
    public static void setAuto(boolean mode) { auto = mode; }
    public static int getCount() { return count; }
    public static void setCount(int value) { count = value; }

    private static void shag(String text) {
        System.out.println("\n" + text);
        if (!auto) {
            System.out.println("Нажмите ввод для выполнения");
            if (in.hasNextLine()) {
                in.nextLine();
            } else {
                auto = true;
            }
        }
    }

    private static void proverit(String text, Object plan, Object fakt) {
        count++;
        System.out.println(count + ". " + text + ". Ожидалось " + plan + ", получено " + fakt);
        if (!plan.equals(fakt)) {
            System.out.println("Ошибка в проверке " + count);
            System.exit(1);
        }
    }

    private static void proverit(String text, boolean plan, boolean fakt) {
        proverit(text, plan ? "да" : "нет", fakt ? "да" : "нет");
    }

    public static void main(String[] args) {
        setAuto(args.length > 0 && args[0].equals("auto"));

        shag("Сундук стоит в точке 3 и 4. Сдвигаем его и скрываем");
        GameObject sunduk = new GameObject("Сундук", 3, 4, true);
        proverit("Расстояние до начала координат", 5.0, sunduk.distToZero());
        sunduk.move(2, 1);
        proverit("Координата по горизонтали", 5, sunduk.getPosX());
        proverit("Координата по вертикали", 5, sunduk.getPosY());
        sunduk.toggleVidimost();
        proverit("Сундук виден", false, sunduk.isVidimost());
        sunduk.resetPosition();
        proverit("Расстояние после возврата", 0.0, sunduk.distToZero());

        shag("У торговца 40 опыта. Добавляем ещё 75");
        GameCharacter npc = new GameCharacter("Торговец", 10, 5, true, 80, 2, 40, 30);
        npc.addOpyt(75);
        proverit("Уровень", 3, npc.getLevel());
        proverit("Остаток опыта", 15, npc.getOpyt());
        proverit("Выносливость", 40, npc.getVynoslivost());

        shag("Воин издаёт боевой клич, усиливает оружие и атакует торговца");
        Warrior voin = new Warrior("Арсений", 0, 0, true, 120, 3, 20, 60, 12, 25, "Топор", 10);
        voin.battleCry();
        voin.upOruzhie(5);
        proverit("Выносливость воина", 50, voin.getVynoslivost());
        proverit("Ярость до удара", 25, voin.getYarost());
        proverit("Сила удара", 30, voin.getSilaUdara());
        proverit("Урон с учётом ярости", 42, voin.attack(npc));
        proverit("Здоровье торговца", 38, npc.getHp());
        proverit("Ярость после удара", 30, voin.getYarost());

        shag("Воин получает удар на 30. Броня поглощает 12");
        voin.blockUron(30);
        proverit("Здоровье воина", 102, voin.getHp());
        voin.blockUron(8);
        proverit("Здоровье после слабого удара", 102, voin.getHp());

        shag("Сравниваем копию воина и вторую ссылку на него");
        Warrior copy = new Warrior(voin);
        copy.setName("Копия");
        copy.move(3, 4);
        proverit("Имя исходного воина", "Арсений", voin.getName());
        proverit("Копия переместилась", 5.0, copy.distToZero());
        proverit("Воин остался на месте", 0.0, voin.distToZero());
        GameCharacter ref = voin;
        ref.heal(10);
        System.out.println(ref);
        proverit("Здоровье воина после лечения", 112, voin.getHp());
        proverit("Здоровье копии", 102, copy.getHp());

        shag("Проверяем нулевое здоровье и нехватку выносливости");
        Warrior novichok = new Warrior();
        novichok.setVynoslivost(5);
        novichok.battleCry();
        proverit("Ярость без сил на клич", 0, novichok.getYarost());
        novichok.takeDamage(150);
        novichok.heal(10);
        proverit("Здоровье после смертельного удара и лечения", 0, novichok.getHp());
        proverit("Урон от погибшего воина", 0, novichok.attack(npc));

        System.out.println("\nВсе проверки пройдены. Всего " + getCount());
    }
}
