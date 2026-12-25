package lilypuree.caloric.world.level.block;

import lilypuree.caloric.Constants;
import lilypuree.caloric.registration.RegistrationProvider;
import lilypuree.caloric.registration.RegistryObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

public class CaloricBlocks {
    public static final RegistrationProvider<Block> BLOCKS = RegistrationProvider.get(Registries.BLOCK, Constants.MOD_ID);

//    public static final RegistryObject<Block> FIREBOX = BLOCKS.register("firebox", ()->new Block());

}
