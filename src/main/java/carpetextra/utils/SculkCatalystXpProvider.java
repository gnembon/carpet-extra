package carpetextra.utils;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.math.intprovider.ConstantIntProvider;
import net.minecraft.util.math.intprovider.IntProvider;
import net.minecraft.util.math.random.Random;

import static carpetextra.CarpetExtraSettings.xpPerSculkCatalyst;

/**
 * IntProvider that reads the carpet rule at drop time, so changing
 * xpPerSculkCatalyst at runtime keeps working in Minecraft 26.4 where the
 * provider is baked into the block at bootstrap.
 */
public class SculkCatalystXpProvider implements IntProvider {
    public static final SculkCatalystXpProvider INSTANCE = new SculkCatalystXpProvider();

    @Override
    public int get(Random random) {
        return xpPerSculkCatalyst;
    }

    @Override
    public int min() {
        return xpPerSculkCatalyst;
    }

    @Override
    public int max() {
        return xpPerSculkCatalyst;
    }

    @Override
    public MapCodec<? extends IntProvider> getCodec() {
        return ConstantIntProvider.CODEC;
    }
}
