package lilypuree.caloric.lib.logistics.calorics;

public interface CaloricHandler {

    Caloric getCalorics();

    boolean isActive();

    default int getAmount() {
        return getCalorics().amount();
    }

    default Temperature getTemp() {
        return getCalorics().temp();
    }

    int getCapacity();

    /**
     * @param amount Amount of calorics to extract
     * @return actual Calorics extracted, can differ from given amount
     */
    Caloric extract(int amount);

    void insert(Caloric toInsert);


}
