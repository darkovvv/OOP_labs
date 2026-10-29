import java.util.HashMap;
import java.util.Map;

public class NalogReestr {
    private Map<String, TaxPrototype> shablony;
    private String reestrName;
    private int maxRazmer;

    public NalogReestr() {
        this("Реестр", 20);
    }

    public NalogReestr(String reestrName, int maxRazmer) {
        this.shablony = new HashMap<>();
        this.reestrName = reestrName;
        this.maxRazmer = Math.max(1, maxRazmer);
    }

    public NalogReestr(NalogReestr source) {
        this(source.reestrName, source.maxRazmer);
        shablony = copyMap(source.shablony);
    }

    private static Map<String, TaxPrototype> copyMap(Map<String, TaxPrototype> source) {
        Map<String, TaxPrototype> copy = new HashMap<>();
        for (String key : source.keySet()) {
            TaxPrototype tax = source.get(key);
            if (key != null && tax != null) {
                copy.put(key, tax.copy());
            }
        }
        return copy;
    }

    public Map<String, TaxPrototype> getShablony() {
        return copyMap(shablony);
    }

    public void setShablony(Map<String, TaxPrototype> shablony) {
        if (shablony != null && shablony.size() <= maxRazmer) {
            this.shablony = copyMap(shablony);
        }
    }

    public String getReestrName() {
        return reestrName;
    }

    public void setReestrName(String reestrName) {
        this.reestrName = reestrName;
    }

    public int getMaxRazmer() {
        return maxRazmer;
    }

    public void setMaxRazmer(int maxRazmer) {
        if (maxRazmer > 0 && maxRazmer >= shablony.size()) {
            this.maxRazmer = maxRazmer;
        }
    }

    public void addShablon(String key, TaxPrototype shablon) {
        if (key == null || shablon == null) {
            return;
        }
        if (shablony.size() < maxRazmer || shablony.containsKey(key)) {
            shablony.put(key, shablon.copy());
        }
    }

    // выдает клон нужного прототипа по ключу
    public TaxPrototype createCopy(String key) {
        TaxPrototype orig = shablony.get(key);
        if (orig == null) {
            return null;
        }
        return orig.copy();
    }

    public boolean removeShablon(String key) {
        return shablony.remove(key) != null;
    }

    public int countShablony() {
        return shablony.size();
    }

    public void printAllKeys() {
        System.out.println("Шаблоны в реестре '" + reestrName + "': " + shablony.keySet());
    }
}
