package lilypuree.caloric.lib.logistics.calorics;

public record Caloric(Temperature temp, int amount) {

    public static Caloric empty() {
        return new Caloric(Temperature.EMPTY, 0);
    }

    public void add(Caloric toAdd) {

    }
}
