package model;

public enum Tariff {

    START("Старт", 300),
    OPTIMUM("Оптимум", 500),
    UNLIMITED("Безлим", 900),
    PREMIUM("Премиум", 1500);

    private final String label;
    private final int price;

    Tariff(String label, int price) {
        this.label = label;
        this.price = price;
    }

    public int price() {
        return price;
    }

    public static Tariff fromLabel(String label) {
        for (Tariff tariff : values()) {
            if (tariff.label.equals(label)) return tariff;
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
