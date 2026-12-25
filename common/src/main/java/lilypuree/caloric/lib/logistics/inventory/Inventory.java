package lilypuree.caloric.lib.logistics.inventory;

import lilypuree.caloric.lib.block.IInventoryHolder;

import javax.annotation.Nullable;

public class Inventory extends ItemStackHandler{
    private IInventoryHolder tile;

    public Inventory(int size) {
        super();
    }
    public Inventory(Stacks stacks) {
        this(stacks, null);
    }

    public Inventory(Stacks stacks, @Nullable IInventoryHolder tile) {
        super(stacks);
        this.tile = tile;
    }

}
