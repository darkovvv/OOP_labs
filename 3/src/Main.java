import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static boolean auto;
    private static int count;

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

    private static void test1() {
        shag("Задание 1. Проверяем координаты от 1 до 100");
        Sklad granica = new Sklad("Юг", 1, 100);
        Sklad oshibka = new Sklad("Запад", 101, 10);
        User klient = new User(1, "Иван", 100, 1);
        User adres = new User(2, "Ира", 10, 0);
        proverit("Координаты склада на границе", true, granica.vernyKoordinaty());
        proverit("Координаты клиента на границе", true, klient.vernyKoordinaty());
        Zakaz test = adres.sozdatZakaz(Map.of(1, 1));
        granica.prinyatZakaz(test, 0, 0, false);
        proverit("Отклонен заказ с неверным адресом клиента", true, test.getStatus().equals("neverny_koordinaty"));
        test = klient.sozdatZakaz(Map.of(1, 1));
        oshibka.prinyatZakaz(test, 0, 0, false);
        proverit("Отклонен заказ с неверным адресом склада", true, test.getStatus().equals("neverny_koordinaty"));

        shag("Заказываем 4 упаковки молока, 5 буханок хлеба и 3 пачки чая");
        Postavshik baza = new Postavshik("База");
        baza.addTovar(new Tovar(1, "Молоко", 90), 5);
        baza.addTovar(new Tovar(2, "Хлеб", 50), 2);
        Sklad sklad = new Sklad("Центр", 10, 10);
        Map<Integer, Integer> partiya = sklad.zakazatUPostavshika(baza, Map.of(1, 4, 2, 5, 3, 3));
        proverit("Поставка молока", 4, partiya.get(1));
        proverit("На базе было только две буханки", 2, partiya.get(2));
        proverit("Молоко на складе", 4, sklad.getOstatok(1));
        proverit("Хлеб на складе", 2, sklad.getOstatok(2));
        proverit("Чай на складе", 0, sklad.getOstatok(3));

        shag("12:00. Олег и Дима выходят на два часа. Иван просит два молока, хлеб и чай");
        int now = 12 * 3600;
        Kladovshik oleg = new Kladovshik(1, "Олег");
        Kurer dima = new Kurer(2, "Дима");
        proverit("Кладовщик вышел", true, oleg.nachatSmenu(sklad, 2, now));
        proverit("Курьер вышел", true, dima.nachatSmenu(sklad, 2, now));
        User ivan = new User(1, "Иван", 13, 14);
        Zakaz zakaz = ivan.sozdatZakaz(Map.of(1, 2, 2, 1, 3, 1));
        proverit("Заказ принят", true, sklad.prinyatZakaz(zakaz, now, 12, false));
        proverit("Заказ доставлен", true, zakaz.getStatus().equals("dostavlen"));
        proverit("В заказе только молоко и хлеб", Map.of(1, 2, 2, 1), zakaz.getItems());
        proverit("Осталось молока", 2, sklad.getOstatok(1));
        proverit("Осталось хлеба", 1, sklad.getOstatok(2));
        proverit("Сборка двух видов товара в секундах", 90.0, zakaz.getSborkaTime());
        proverit("Доставка на расстояние 5 в секундах", 270.0, zakaz.getDostavkaTime());
        proverit("Всего до получения в секундах", 360.0, zakaz.getOzhidaemoeTime());

        shag("Пробуем заказать молоко до и после возвращения Димы");
        proverit("Возврат с начала смены в секундах", 510.0, dima.getBusyUntil() - now);
        Zakaz vtoroy = ivan.sozdatZakaz(Map.of(1, 1));
        proverit("Через 400 секунд заказ принят", false, sklad.prinyatZakaz(vtoroy, now + 400, 12, false));
        proverit("Нет свободных работников", true, vtoroy.getStatus().equals("net_rabotnikov"));
        proverit("Молоко не списали", 2, sklad.getOstatok(1));
        Zakaz tretiy = ivan.sozdatZakaz(Map.of(1, 1));
        proverit("Через 520 секунд заказ принят", true, sklad.prinyatZakaz(tretiy, now + 520, 12, false));
        proverit("Осталось молока", 1, sklad.getOstatok(1));

        shag("14:00. Завершаем смену по ставке 300 рублей в час");
        int konec = now + 7200;
        proverit("Оплата Олегу", 600.0, oleg.zakonchitSmenu(konec));
        proverit("Оплата Диме", 600.0, dima.zakonchitSmenu(konec));
        proverit("Дима вышел на новую смену", true, dima.nachatSmenu(sklad, 3, konec));
    }

    private static void test2() {
        shag("Задание 2. В 14:00 Анна заказывает кофе. Сравниваем два открытых склада");
        Sklad den = new Sklad("Дневной", 12, 12, 8, 22);
        Sklad noch = new Sklad("Ночной", 21, 24, 22, 6);
        Sklad sutki = new Sklad("Круглосуточный", 24, 28);
        Postavshik baza = new Postavshik("База");
        baza.addTovar(new Tovar(1, "Кофе", 300), 15);
        DostavkaService service = new DostavkaService();
        for (Sklad sklad : new Sklad[]{den, noch, sutki}) {
            sklad.zakazatUPostavshika(baza, Map.of(1, 5));
            service.addSklad(sklad);
        }

        int now = 14 * 3600;
        new Kladovshik(1, "Максим").nachatSmenu(den, 8, now);
        new Kurer(2, "Антон").nachatSmenu(den, 8, now);
        new Kladovshik(3, "Игорь").nachatSmenu(sutki, 8, now);
        new Kurer(4, "Петр").nachatSmenu(sutki, 8, now);
        User anna = new User(1, "Анна", 15, 16);
        Zakaz zakaz = anna.sozdatZakaz(Map.of(1, 1));
        proverit("Дневной в секундах", 315.0, den.otsenitVremya(zakaz, now, 14));
        proverit("Круглосуточный в секундах", 615.0, sutki.otsenitVremya(zakaz, now, 14));
        proverit("Заказ принят", true, service.obrabotatZakaz(zakaz, now, 14, true));
        proverit("Самый быстрый склад", "Дневной", zakaz.getSkladName());
        proverit("Ожидание в секундах", 315.0, zakaz.getOzhidaemoeTime());

        shag("22:00. Дневной склад закрывается. Ночная смена работает до шести утра");
        now = 22 * 3600;
        proverit("Дневной открыт", false, den.isOpen(22));
        proverit("Ночной открыт", true, noch.isOpen(22));
        Kladovshik lena = new Kladovshik(5, "Лена");
        Kurer oleg = new Kurer(6, "Олег");
        proverit("Лена вышла на смену", true, lena.nachatSmenu(noch, 8, now));
        proverit("Олег вышел на смену", true, oleg.nachatSmenu(noch, 8, now));
        new Kladovshik(7, "Ира").nachatSmenu(sutki, 8, now);
        new Kurer(8, "Илья").nachatSmenu(sutki, 8, now);

        shag("02:00. Анна снова заказывает кофе. Сравниваем склады после полуночи");
        // два часа следующих суток
        now = 24 * 3600 + 2 * 3600;
        zakaz = anna.sozdatZakaz(Map.of(1, 1));
        proverit("Дневной открыт", false, den.isOpen(2));
        proverit("Ночной в секундах", 465.0, noch.otsenitVremya(zakaz, now, 2));
        proverit("Круглосуточный в секундах", 615.0, sutki.otsenitVremya(zakaz, now, 2));
        proverit("Кофе до заказа", 5, noch.getOstatok(1));
        proverit("Заказ принят", true, service.obrabotatZakaz(zakaz, now, 2, true));
        proverit("Выбран склад", "Ночной", zakaz.getSkladName());
        proverit("Собирает", "Лена", zakaz.getSborshik().getName());
        proverit("Сборка в секундах", 45.0, zakaz.getSborkaTime());
        proverit("Доставляет", "Олег", zakaz.getKurer().getName());
        proverit("Доставка в секундах", 420.0, zakaz.getDostavkaTime());
        proverit("Заказ доставлен", true, zakaz.getStatus().equals("dostavlen"));
        proverit("Кофе после заказа", 4, noch.getOstatok(1));
        proverit("Время от заказа до возврата в секундах", 765.0, oleg.getBusyUntil() - now);

        shag("03:00. Заказываем кофе и чай. На складе есть только кофе");
        boolean soglasie = false;
        if (!auto) {
            System.out.println("Оставить только кофе? Введите 1 для согласия или 0 для отказа");
            while (in.hasNextLine()) {
                String otvet = in.nextLine();
                if (otvet.equals("1") || otvet.equals("0")) {
                    soglasie = otvet.equals("1");
                    break;
                }
                System.out.println("Введите 1 или 0");
            }
        }

        // проверяем оба ответа клиента
        for (int hour = 3; hour <= 4; hour++) {
            now += 3600;
            if (hour == 4) {
                shag("04:00. Повторяем заказ с другим ответом");
            }
            User pavel = new User(2, "Павел", 15, 16, soglasie);
            Zakaz chast = pavel.sozdatZakaz(Map.of(1, 1, 2, 1));
            int ost = noch.getOstatok(1);
            System.out.println(soglasie ? "Павел согласился" : "Павел отказался");
            proverit("Заказ принят", soglasie, noch.prinyatZakaz(chast, now, hour, true));
            if (soglasie) {
                proverit("В заказе только кофе", Map.of(1, 1), chast.getItems());
                proverit("Кофе после согласия", ost - 1, noch.getOstatok(1));
            } else {
                proverit("Заказ отменен", true, chast.getStatus().equals("otmenen"));
                proverit("Кофе после отказа", ost, noch.getOstatok(1));
            }
            soglasie = !soglasie;
        }

        shag("06:00. Закрываем ночной склад и передаем следующий заказ круглосуточному");
        now += 2 * 3600;
        proverit("Ночной открыт", false, noch.isOpen(6));
        proverit("Оплата Лене", 2400.0, lena.zakonchitSmenu(now));
        proverit("Оплата Олегу", 2400.0, oleg.zakonchitSmenu(now));
        new Kladovshik(9, "Маша").nachatSmenu(sutki, 8, now);
        new Kurer(10, "Стас").nachatSmenu(sutki, 8, now);
        zakaz = anna.sozdatZakaz(Map.of(1, 1));
        proverit("Заказ принят", true, service.obrabotatZakaz(zakaz, now, 6, true));
        proverit("Выбран склад", "Круглосуточный", zakaz.getSkladName());

        shag("Проверяем неявку и удержание штрафа из оплаты за два часа");
        Kurer sasha = new Kurer(11, "Саша", 1, 500);
        proverit("Саша вышел", false, sasha.nachatSmenu(sutki, 2, now));
        proverit("Саша на смене", false, sasha.isNaSmene());
        proverit("Штраф за неявку", 500.0, sasha.getShtraf());
        Kurer vanya = new Kurer(12, "Ваня");
        vanya.addShtraf(500);
        proverit("Ваня вышел", true, vanya.nachatSmenu(sutki, 2, now));
        proverit("Оплата Ване после штрафа", 100.0, vanya.zakonchitSmenu(now + 7200));
        proverit("Остаток штрафа", 0.0, vanya.getShtraf());
    }

    public static void main(String[] args) {
        auto = args.length > 0 && args[0].equals("auto");
        test1();
        test2();
        System.out.println("\nВсе проверки пройдены. Всего " + count);
    }
}
