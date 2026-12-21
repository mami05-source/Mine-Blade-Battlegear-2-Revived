/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.RenderPlayer
 *  net.minecraft.entity.player.EntityPlayer
 */
package mods.battlegear2.client.renderer;

import mods.battlegear2.client.renderer.LayerPlayerBase;
import mods.battlegear2.client.utils.BattlegearRenderHelper;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;

public class LayerOffhandItem
extends LayerPlayerBase {
    public LayerOffhandItem(RenderPlayer playerRenderer) {
        super(playerRenderer);
    }

    @Override
    protected void doRender(EntityPlayer player, float partialTicks, float scale) {
        BattlegearRenderHelper.renderItemIn3rdPerson(player, this.renderer, partialTicks);
    }
}

