package com.example.ingkets.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Wraps the regular ingket model. For a stack, picks the regular or drip fluid_container
 * model based on its fluid, then lets that model resolve the per-fluid variant itself.
 * The final model is cached per fluid; the cache is dropped whenever {@link DripFluids}
 * reloads (a new wrapper is also built on every model bake).
 */
public class DripAwareModel extends BakedModelWrapper<BakedModel> {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final ItemOverrides overrides;
    private final Map<Fluid, BakedModel> cache = new ConcurrentHashMap<>();
    private volatile int cacheGeneration = -1;

    public DripAwareModel(BakedModel regular, BakedModel drip) {
        super(regular);
        this.overrides = new ItemOverrides() {
            @Nullable
            @Override
            public BakedModel resolve(BakedModel original, ItemStack stack, @Nullable ClientLevel level,
                                      @Nullable LivingEntity entity, int seed) {
                var contained = FluidUtil.getFluidContained(stack);
                if (contained.isEmpty()) return regular;
                Fluid fluid = contained.get().getFluid();

                int gen = DripFluids.generation();
                if (cacheGeneration != gen) {
                    cache.clear();
                    cacheGeneration = gen;
                }
                BakedModel cached = cache.get(fluid);
                if (cached != null) return cached;

                boolean isDrip = DripFluids.isDrip(fluid);
                BakedModel chosen = isDrip ? drip : regular;
                BakedModel resolved = chosen.getOverrides().resolve(chosen, stack, level, entity, seed);
                if (resolved == null) resolved = chosen;
                cache.put(fluid, resolved);
                LOGGER.debug("Ingket resolve: {} -> {}", ForgeRegistries.FLUIDS.getKey(fluid), isDrip ? "drip" : "regular");
                return resolved;
            }
        };
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }
}
