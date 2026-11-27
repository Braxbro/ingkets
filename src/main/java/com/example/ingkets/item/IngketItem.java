package com.example.ingkets.item;

import com.example.ingkets.config.IngketsConfig;
import com.example.ingkets.fluid.EmptyIngketHandler;
import com.example.ingkets.fluid.FluidIngketWrapper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStackSimple;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/** Either the empty ingket (filled == false) or the filled one that carries a fluid tag. */
public class IngketItem extends Item {
    private final int capacity;
    private final boolean filled;
    private final Supplier<Item> emptyItem;
    private final Supplier<Item> filledItem;

    public IngketItem(Properties properties, int capacity, boolean filled,
                      Supplier<Item> emptyItem, Supplier<Item> filledItem) {
        super(properties);
        this.capacity = capacity;
        this.filled = filled;
        this.emptyItem = emptyItem;
        this.filledItem = filledItem;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return IngketsConfig.STACK_SIZE.get();
    }

    @Override
    public Component getName(ItemStack stack) {
        if (filled) {
            CompoundTag tag = stack.getTagElement(FluidHandlerItemStackSimple.FLUID_NBT_KEY);
            if (tag != null) {
                FluidStack fluid = FluidStack.loadFluidStackFromNBT(tag);
                if (!fluid.isEmpty()) return Component.translatable("item.ingkets.ingket.filled", fluid.getDisplayName());
            }
        }
        return super.getName(stack);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        if (filled) return new FluidIngketWrapper(stack, new ItemStack(emptyItem.get()), capacity);
        return new EmptyIngketHandler(stack, capacity, filledItem);
    }
}
