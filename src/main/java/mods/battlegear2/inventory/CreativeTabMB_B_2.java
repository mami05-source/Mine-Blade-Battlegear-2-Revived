/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.item.Item
 *  net.minecraft.util.StatCollector
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package mods.battlegear2.inventory;

import java.util.List;
import mods.battlegear2.enchantments.BaseEnchantment;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class CreativeTabMB_B_2
extends CreativeTabs {
    public CreativeTabMB_B_2(String label) {
        super(label);
    }

    @SideOnly(value=Side.CLIENT)
    public String getTranslatedTabLabel() {
        return StatCollector.translateToLocal((String)"tab.battle.title");
    }

    @SideOnly(value=Side.CLIENT)
    public Item getTabIconItem() {
        return BattlegearConfig.findNonNullItemIcon();
    }

    @SideOnly(value=Side.CLIENT)
    public void displayAllReleventItems(List list) {
        super.displayAllReleventItems(list);
        list.addAll(BaseEnchantment.helper.getEnchantmentBooks());
    }
}

