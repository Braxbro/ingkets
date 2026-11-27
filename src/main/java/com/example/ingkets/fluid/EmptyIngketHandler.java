package com.example.ingkets.fluid;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStackSimple;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Handler for an EMPTY ingket. Fills all-or-nothing: only accepts at least {@code capacity} mB and takes exactly
 * that much, after which {@link #getContainer()} returns the filled ingket. Like the filled handler, SIMULATE
 * ignores the stack count and EXECUTE only acts on a stack of exactly one.
 */
public class EmptyIngketHandler implements IFluidHandlerItem, ICapabilityProvider {
    private final LazyOptional<IFluidHandlerItem> holder = LazyOptional.of(() -> this);
    private final int capacity;
    private final Supplier<Item> filledItem;
    private ItemStack container;

    public EmptyIngketHandler(ItemStack container, int capacity, Supplier<Item> filledItem) {
        this.container = container;
        this.capacity = capacity;
        this.filledItem = filledItem;
    }

    @NotNull
    @Override
    public ItemStack getContainer() {
        return container;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @NotNull
    @Override
    public FluidStack getFluidInTank(int tank) {
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return capacity;
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        return FluidIngketWrapper.isAllowed(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (container.isEmpty() || resource.isEmpty() || resource.getAmount() < capacity) return 0;
        if (!FluidIngketWrapper.isAllowed(resource)) return 0;
        if (action.execute()) {
            if (container.getCount() != 1) return 0;
            FluidStack stored = resource.copy();
            stored.setAmount(capacity);
            ItemStack filled = new ItemStack(filledItem.get());
            filled.getOrCreateTag().put(FluidHandlerItemStackSimple.FLUID_NBT_KEY, stored.writeToNBT(new CompoundTag()));
            container = filled;
        }
        return capacity;
    }

    @NotNull
    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @NotNull
    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return ForgeCapabilities.FLUID_HANDLER_ITEM.orEmpty(cap, holder);
    }
}
