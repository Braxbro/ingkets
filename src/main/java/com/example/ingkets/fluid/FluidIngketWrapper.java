package com.example.ingkets.fluid;

import com.example.ingkets.IngketsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStackSimple;

/**
 * Handler for a FILLED ingket. All-or-nothing:
 * <ul>
 *   <li>Drains only when asked for at least {@code capacity} mB and yields exactly {@code capacity};
 *       the container then becomes an empty ingket (see {@link #getContainer()}).</li>
 *   <li>SIMULATE behaves as if the stack were a single item; EXECUTE only acts on a stack of exactly one,
 *       so callers that split the stack first work and callers that don't are refused safely.</li>
 *   <li>The only NBT is the base class's fluid tag, so identical filled ingkets stack.</li>
 * </ul>
 */
public class FluidIngketWrapper extends FluidHandlerItemStackSimple.SwapEmpty {
    public static final TagKey<Fluid> BLACKLIST =
            TagKey.create(Registries.FLUID, new ResourceLocation(IngketsMod.MOD_ID, "ingket_blacklist"));

    public FluidIngketWrapper(ItemStack container, ItemStack emptyContainer, int capacity) {
        super(container, emptyContainer, capacity);
    }

    /** True if this fluid may be stored in an ingket. */
    public static boolean isAllowed(FluidStack fluid) {
        return !fluid.isEmpty() && !fluid.getFluid().is(BLACKLIST);
    }

    @Override
    public int getTankCapacity(int tank) {
        return capacity; // one item's capacity, regardless of stack count
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return isAllowed(stack);
    }

    @Override
    public boolean canFillFluidType(FluidStack fluid) {
        return isAllowed(fluid);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (container.isEmpty() || resource.isEmpty() || resource.getAmount() < capacity) return 0;
        if (!isAllowed(resource) || !getFluid().isEmpty()) return 0;
        if (action.execute()) {
            if (container.getCount() != 1) return 0;
            FluidStack filled = resource.copy();
            filled.setAmount(capacity);
            setFluid(filled);
        }
        return capacity;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || resource.getAmount() < capacity) return FluidStack.EMPTY;
        FluidStack contained = getFluid();
        if (contained.isEmpty() || !contained.isFluidEqual(resource)) return FluidStack.EMPTY;
        return drainInternal(contained, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain < capacity) return FluidStack.EMPTY;
        FluidStack contained = getFluid();
        if (contained.isEmpty()) return FluidStack.EMPTY;
        return drainInternal(contained, action);
    }

    private FluidStack drainInternal(FluidStack contained, FluidAction action) {
        if (action.execute()) {
            if (container.getCount() != 1) return FluidStack.EMPTY;
            setContainerToEmpty(); // swaps to the empty ingket
        }
        FluidStack out = contained.copy();
        out.setAmount(capacity);
        return out;
    }
}
