import java.util.Scanner;

public class Main {
    private static Scanner in;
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
        if (!isAuto()) {
            System.out.println("Нажмите ввод для выполнения");
            if (getIn().hasNextLine()) {
                getIn().nextLine();
            } else {
                setAuto(true);
            }
        }
    }

    private static void proverit(String text, boolean ok) {
        count++;
        if (!ok) {
            System.out.println(count + ". Ошибка. " + text);
            System.exit(1);
        }
        System.out.println(count + ". Верно. " + text);
    }

    private static void proverit(String text, double plan, double fakt) {
        proverit(text + ". Ожидалось " + plan + ", получено " + fakt, Math.abs(plan - fakt) < 0.000001);
    }

    // проверяем тип до приведения
    private static NdflNalog kopiyaNdfl(NalogReestr reestr, String key) {
        TaxPrototype tax = reestr.createCopy(key);
        if (tax instanceof NdflNalog) {
            return (NdflNalog) tax;
        }
        return null;
    }

    public static void main(String[] args) {
        setIn(new Scanner(System.in));
        setCount(0);
        setAuto(args.length > 0 && args[0].equals("auto"));

        System.out.println("Все ставки и вычеты в примере условные");
        shag("Добавляем в реестр два шаблона налогов");
        NalogReestr reestr = new NalogReestr("Налоги", 2);
        NdflNalog ndfl = new NdflNalog("НДФЛ", 13, 100000, 30, "Образец", 0, true, 2026);
        NdsNalog nds = new NdsNalog("НДС", 20, 50000, 25, "Техника", false, false, "47.41");
        reestr.addShablon("НДФЛ", ndfl);
        reestr.addShablon("НДС", nds);
        reestr.printAllKeys();
        proverit("Шаблонов в реестре", 2, reestr.countShablony());
        proverit("Налог по исходному НДФЛ", 13000.0, ndfl.calcNalog());
        proverit("Налог по исходному НДС", 10000.0, nds.calcNalog());

        shag("Пробуем получить НДФЛ по неверным ключам");
        proverit("НДС не подходит для расчёта НДФЛ", kopiyaNdfl(reestr, "НДС") == null);
        proverit("Неизвестный шаблон отсутствует", kopiyaNdfl(reestr, "Другой") == null);

        shag("Берём копию НДФЛ для Петрова. Доход 150000, двое детей");
        NdflNalog petrov = kopiyaNdfl(reestr, "НДФЛ");
        proverit("Копия создана", petrov != null);
        petrov.setPlatelshik("Петров");
        petrov.setBaseSum(150000);
        petrov.applyDetiVychet(2);
        System.out.println(petrov);
        proverit("Вычет за двух детей", 2800.0, petrov.getVychet());
        proverit("Налог Петрова", 19136.0, petrov.calcNalog());
        proverit("Доход после налога", 130864.0, petrov.calcChistyDohod());

        shag("Снова берём НДФЛ из реестра и проверяем независимость копий");
        NdflNalog drugoy = kopiyaNdfl(reestr, "НДФЛ");
        proverit("Вторая копия создана", drugoy != null);
        proverit("Копии являются разными объектами", drugoy != petrov);
        proverit("В шаблоне осталось имя Образец", "Образец".equals(drugoy.getPlatelshik()));
        proverit("Исходный доход", 100000.0, drugoy.getBaseSum());
        proverit("Вычет в шаблоне", 0.0, drugoy.getVychet());
        drugoy.setRezident(false);
        proverit("Налог нерезидента", 30000.0, drugoy.calcNalog());
        drugoy.setVychet(120000);
        proverit("Налог при вычете больше дохода", 0.0, drugoy.calcNalog());

        shag("Копируем НДС напрямую и включаем льготу только для копии");
        NdsNalog tovar = nds.copy();
        tovar.setTovarCategory("Продукты");
        tovar.switchLgota();
        proverit("НДС со льготой", 5000.0, tovar.calcNalog());
        proverit("Цена с налогом", 55000.0, tovar.calcPriceWithNds());
        proverit("Пеня за десять дней", 15.0, tovar.calcPenya(10));
        proverit("НДС исходного товара", 10000.0, nds.calcNalog());

        shag("Складываем два налога через общий интерфейс");
        TaxCalculable[] spisok = {petrov, tovar};
        double itogo = 0;
        for (TaxCalculable item : spisok) {
            itogo += item.calcNalog();
        }
        proverit("Сумма налогов", 24136.0, itogo);

        shag("Проверяем экспорт и возврат к своей ставке после льготы");
        tovar.setExportFlag(true);
        proverit("НДС при экспорте", 0.0, tovar.calcNalog());
        tovar.setExportFlag(false);
        tovar.setStavka(18);
        tovar.switchLgota();
        proverit("НДС по ставке 18 процентов", 9000.0, tovar.calcNalog());

        shag("Проверяем лимит, удаление и копирование реестра");
        reestr.addShablon("Лишний", nds);
        proverit("Лишний шаблон отклонён", reestr.createCopy("Лишний") == null);
        NalogReestr copy = new NalogReestr(reestr);
        proverit("Удалили НДС из копии", copy.removeShablon("НДС"));
        proverit("Шаблонов в копии", 1, copy.countShablony());
        proverit("Шаблонов в исходном реестре", 2, reestr.countShablony());
        proverit("Удалённый шаблон отсутствует", copy.createCopy("НДС") == null);

        System.out.println("\nВсе проверки пройдены. Всего " + getCount());
    }
}
