package lilypuree.caloric.lib.logistics.calorics;

import net.minecraft.util.SortedArraySet;

import java.util.Iterator;
import java.util.List;
import java.util.SortedSet;

public class CaloricNetwork {
    private CaloricHandler dest;
    int transferLimit;
    Temperature maxTemp;

    SortedSet<Source> sources;

    public void addSource() {

    }


    public void tick() {
        int toExtract = Math.min(transferLimit, dest.getCapacity() - dest.getCalorics().amount());
        Caloric toSend = Caloric.empty();
        Iterator<Source> iterator = sources.iterator();
        while (iterator.hasNext() && toExtract > 0) {
            Source src = iterator.next();
            if (!src.storage.isActive()) {                              // source is offline
                iterator.remove();
            } else if (src.storage.getTemp().compareTo(maxTemp) > 0) {  // source is hotter than limit of network
                //handle overheating of network
                iterator.remove();
            } else {
                Caloric extracted = src.extract(toExtract);
                toSend.add(extracted);
                toExtract -= extracted.amount();
            }
        }
        dest.insert(toSend);
    }

    public class Source {
        public CaloricHandler storage;
        public int priority;
        public int extractLimit;


        public Caloric extract(int amount) {
            return storage.extract(Math.min(extractLimit, amount));
        }
    }
}
