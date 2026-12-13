package com.createmotorsport.menu;

import com.createmotorsport.CreateMotorsport;
import com.createmotorsport.registry.SpecRegistries;
import com.createmotorsport.registry.TireEntry;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TireCutterMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final DataSlot selected = DataSlot.standalone();
    private final Level level;
    private final List<ResourceLocation> ids = new ArrayList<>();
    private final List<ItemStack> previews = new ArrayList<>();
    private ItemStack lastInput = ItemStack.EMPTY;

    private final Container input = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            TireCutterMenu.this.slotsChanged(this);
        }
    };
    private final ResultContainer result = new ResultContainer();
    private final Slot inputSlot;
    private final Slot resultSlot;

    public TireCutterMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public TireCutterMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(CreateMotorsport.TIRE_CUTTER_MENU.get(), id);
        this.access = access;
        this.level = inv.player.level();
        Registry<TireEntry> reg = level.registryAccess().registryOrThrow(SpecRegistries.TIRE);
        reg.keySet().stream()
                .sorted(Comparator.comparing(ResourceLocation::toString))
                .forEach(rl -> {
                    ids.add(rl);
                    previews.add(reg.get(rl).asStack(rl));
                });

        inputSlot = addSlot(new Slot(input, 0, 20, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return canCut(stack);
            }
        });
        resultSlot = addSlot(new Slot(result, 0, 143, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                inputSlot.remove(1);
                setupResult();
                super.onTake(player, stack);
            }
        });

        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++)
            addSlot(new Slot(inv, c, 8 + c * 18, 142));

        addDataSlot(selected);
        selected.set(-1);
    }
    public static boolean canCut(ItemStack stack) {
        return stack.is(CreateMotorsport.RACING_TIRE.get());
    }

    public int getSelectedIndex() { return selected.get(); }
    public List<ResourceLocation> getIds() { return ids; }
    public List<ItemStack> getPreviews() { return previews; }
    public boolean hasInput() { return inputSlot.hasItem(); }

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (index >= 0 && index < ids.size()) {
            selected.set(index);
            setupResult();
            return true;
        }
        return false;
    }

    @Override
    public void slotsChanged(Container container) {
        if (container != input) return;
        ItemStack stack = inputSlot.getItem();
        if (!stack.is(lastInput.getItem())) {
            lastInput = stack.copy();
            selected.set(-1);
        }
        setupResult();
    }

    private void setupResult() {
        int i = selected.get();
        if (i >= 0 && i < previews.size() && canCut(inputSlot.getItem())) {
            result.setItem(0, previews.get(i).copy());
        } else {
            result.setItem(0, ItemStack.EMPTY);
        }
        broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index == 1) {
                if (!moveItemStackTo(stack, 2, 38, true)) return ItemStack.EMPTY;
                slot.onQuickCraft(stack, copy);
            } else if (index == 0) {
                if (!moveItemStackTo(stack, 2, 38, false)) return ItemStack.EMPTY;
            } else if (canCut(stack)) {
                if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
            } else if (index < 29) {
                if (!moveItemStackTo(stack, 29, 38, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 2, 29, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            slot.setChanged();
            if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
            broadcastChanges();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, CreateMotorsport.TIRE_CUTTER.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        result.removeItemNoUpdate(0);
        access.execute((lvl, pos) -> clearContainer(player, input));
    }
}