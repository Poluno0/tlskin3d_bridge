package net.mcreator.sleepingforce.world.inventory;

import net.minecraft.world.inventory.AbstractContainerMenu;

/** Заглушка ТОЛЬКО для компиляции. В готовый jar не попадает. */
public abstract class InventMenu extends AbstractContainerMenu {
    public int x;
    public int y;
    public int z;

    protected InventMenu() {
        super(null, 0);
    }
}
