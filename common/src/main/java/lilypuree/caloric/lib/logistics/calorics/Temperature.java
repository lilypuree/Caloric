package lilypuree.caloric.lib.logistics.calorics;

public enum Temperature implements Comparable<Temperature> {
    EMPTY(0), I(1), II(2), III(3), IV(4), V(4);

    Temperature(int value) {
        this.value = value;
    }

    private int value;
}
