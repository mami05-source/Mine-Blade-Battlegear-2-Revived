/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.renderer.ItemMeshDefinition
 *  net.minecraft.client.renderer.ItemModelMesher
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
 *  net.minecraft.client.resources.model.ModelResourceLocation
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.network.Packet
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.Vec3
 *  net.minecraftforge.client.model.ModelLoader
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.client.registry.ClientRegistry
 *  net.minecraftforge.fml.common.Loader
 *  net.minecraftforge.fml.common.ModContainer
 *  net.minecraftforge.fml.common.network.internal.FMLProxyPacket
 */
package mods.battlegear2.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import mods.battlegear2.Battlegear;
import mods.battlegear2.CommonProxy;
import mods.battlegear2.api.DefaultMesh;
import mods.battlegear2.api.ISheathed;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.api.quiver.QuiverMesh;
import mods.battlegear2.api.shield.IShield;
import mods.battlegear2.client.BattlegearClientEvents;
import mods.battlegear2.client.BattlegearClientTickHandeler;
import mods.battlegear2.client.gui.BattlegearGuiKeyHandler;
import mods.battlegear2.client.renderer.FlagPoleTileRenderer;
import mods.battlegear2.client.renderer.ShieldModelLoader;
import mods.battlegear2.client.utils.BattlegearClientUtils;
import mods.battlegear2.client.utils.BattlegearRenderHelper;
import mods.battlegear2.heraldry.BlockFlagPole;
import mods.battlegear2.heraldry.TileEntityFlagPole;
import mods.battlegear2.items.ItemMBArrow;
import mods.battlegear2.items.ItemWeapon;
import mods.battlegear2.packet.BattlegearAnimationPacket;
import mods.battlegear2.packet.SpecialActionPacket;
import mods.battlegear2.utils.BattlegearConfig;
import mods.battlegear2.utils.EnumBGAnimations;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.renderer.ItemModelMesher;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;

public final class ClientProxy
extends CommonProxy {
    public static boolean tconstructEnabled = false;
    public static Method updateTab;
    public static Method addTabs;
    private static Object dynLightPlayerMod;
    private static Method dynLightFromItemStack;
    private static Method refresh;
    public static ItemStack heldCache;
    public static TextureAtlasSprite[] backgroundIcon;

    @Override
    public void registerHandlers() {
        if (BattlegearConfig.enableGUIKeys) {
            MinecraftForge.EVENT_BUS.register((Object)BattlegearGuiKeyHandler.INSTANCE);
        }
        super.registerHandlers();
        MinecraftForge.EVENT_BUS.register((Object)BattlegearClientEvents.INSTANCE);
        MinecraftForge.EVENT_BUS.register((Object)BattlegearClientTickHandeler.INSTANCE);
        BattlegearUtils.RENDER_BUS.register((Object)new BattlegearClientUtils());
    }

    @Override
    public void sendAnimationPacket(EnumBGAnimations animation, EntityPlayer entityPlayer) {
        if (entityPlayer instanceof EntityPlayerSP) {
            ((EntityPlayerSP)entityPlayer).sendQueue.addToSendQueue((Packet)new BattlegearAnimationPacket(animation, entityPlayer).generatePacket());
        }
    }

    @Override
    public void startFlash(EntityPlayer player, float damage) {
        if (player.getName().equals(Minecraft.getMinecraft().thePlayer.getName())) {
            BattlegearClientTickHandeler.resetFlash();
            ItemStack offhand = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon();
            if (offhand != null && offhand.getItem() instanceof IShield) {
                BattlegearClientTickHandeler.reduceBlockTime(((IShield)offhand.getItem()).getDamageDecayRate(offhand, damage));
            }
        }
    }

    @Override
    public void registerItemRenderers() {
        if (BattlegearConfig.hasRender("shield")) {
            MinecraftForge.EVENT_BUS.register((Object)new ShieldModelLoader());
        }
        ItemModelMesher modelMesher = Minecraft.getMinecraft().getRenderItem().getItemModelMesher();
        if (BattlegearConfig.hasRender("bow")) {
            this.registerArrows();
        }
        for (ItemWeapon itemWeapon : BattlegearConfig.dagger) {
            if (itemWeapon == null) continue;
            modelMesher.register((Item)itemWeapon, DefaultMesh.INVENTORY);
        }
        for (ItemWeapon itemWeapon : BattlegearConfig.warAxe) {
            if (itemWeapon == null) continue;
            modelMesher.register((Item)itemWeapon, DefaultMesh.INVENTORY);
        }
        for (ItemWeapon itemWeapon : BattlegearConfig.mace) {
            if (itemWeapon == null) continue;
            modelMesher.register((Item)itemWeapon, DefaultMesh.INVENTORY);
        }
        for (ItemWeapon itemWeapon : BattlegearConfig.spear) {
            if (itemWeapon == null) continue;
            modelMesher.register((Item)itemWeapon, DefaultMesh.INVENTORY);
        }
        for (ISheathed iSheathed : BattlegearConfig.shield) {
            if (iSheathed == null) continue;
            modelMesher.register((Item)iSheathed, DefaultMesh.INVENTORY);
        }
        for (ISheathed iSheathed : BattlegearConfig.knightArmor) {
            if (iSheathed == null) continue;
            modelMesher.register((Item)iSheathed, DefaultMesh.INVENTORY);
        }
        if (BattlegearConfig.chain != null) {
            modelMesher.register(BattlegearConfig.chain, DefaultMesh.INVENTORY);
        }
        if (BattlegearConfig.quiver != null) {
            modelMesher.register(BattlegearConfig.quiver, (ItemMeshDefinition)new QuiverMesh("_full", DefaultMesh.INVENTORY));
            ModelLoader.addVariantName((Item)BattlegearConfig.quiver, (String[])new String[]{"battlegear2:quiver", "battlegear2:quiver_full"});
        }
        if (BattlegearConfig.heradricItem != null) {
            modelMesher.register(BattlegearConfig.heradricItem, DefaultMesh.INVENTORY);
        }
        if (BattlegearConfig.MbArrows != null) {
            String[] variants = new String[ItemMBArrow.names.length];
            for (int i = 0; i < variants.length; ++i) {
                variants[i] = "battlegear2:" + BattlegearConfig.itemNames[9] + "." + ItemMBArrow.names[i];
            }
            ModelLoader.addVariantName((Item)BattlegearConfig.MbArrows, (String[])variants);
            modelMesher.register(BattlegearConfig.MbArrows, DefaultMesh.INVENTORY);
        }
        if (BattlegearConfig.banner != null) {
            Collection collec = BlockFlagPole.VARIANT.getAllowedValues();
            final String[] variants = new String[collec.size()];
            int i = 0;
            for (BlockFlagPole.Variants comparable : collec) {
                variants[i] = "battlegear2:" + BattlegearConfig.itemNames[10] + "/" + BlockFlagPole.VARIANT.getName((Enum)comparable);
                ++i;
            }
            ModelLoader.addVariantName((Item)Item.getItemFromBlock((Block)BattlegearConfig.banner), (String[])variants);
            modelMesher.register(Item.getItemFromBlock((Block)BattlegearConfig.banner), new ItemMeshDefinition(){

                public ModelResourceLocation getModelLocation(ItemStack stack) {
                    return new ModelResourceLocation(variants[stack.getMetadata()], "inventory");
                }
            });
            ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFlagPole.class, (TileEntitySpecialRenderer)new FlagPoleTileRenderer());
        }
    }

    private void registerArrows() {
        ModelLoader.addVariantName((Item)Items.bow, (String[])new String[]{"bow", "bow_pulling_0", "bow_pulling_1", "bow_pulling_2"});
        for (ItemStack itemStack : QuiverArrowRegistry.getKnownArrows()) {
            String location = BattlegearRenderHelper.getArrowLocation(itemStack);
            if (BattlegearConfig.arrowForceRendered) {
                ModelLoader.addVariantName((Item)Items.bow, (String[])new String[]{location});
            }
            location = location + "_pulling_";
            ModelLoader.addVariantName((Item)Items.bow, (String[])new String[]{location + "0", location + "1", location + "2"});
        }
    }

    public TextureAtlasSprite getSlotIcon(int index) {
        if (backgroundIcon != null) {
            return backgroundIcon[index];
        }
        return null;
    }

    @Override
    public void doSpecialAction(EntityPlayer entityPlayer, ItemStack itemStack) {
        FMLProxyPacket p;
        MovingObjectPosition mop = null;
        if (itemStack != null && itemStack.getItem() instanceof IShield) {
            mop = this.getMouseOver(4.0);
        }
        if (mop != null && mop.entityHit instanceof EntityLivingBase) {
            p = new SpecialActionPacket(entityPlayer, mop.entityHit).generatePacket();
            if (mop.entityHit instanceof EntityPlayerMP) {
                Battlegear.packetHandler.sendPacketToPlayer(p, (EntityPlayerMP)mop.entityHit);
            }
        } else {
            p = new SpecialActionPacket(entityPlayer, null).generatePacket();
        }
        Battlegear.packetHandler.sendPacketToServer(p);
    }

    @Override
    public boolean handleAttack(EntityPlayer entityPlayer) {
        if (Minecraft.getMinecraft().thePlayer == entityPlayer && super.handleAttack(entityPlayer)) {
            KeyBinding use = Minecraft.getMinecraft().gameSettings.keyBindUseItem;
            KeyBinding.setKeyBindState((int)use.getKeyCode(), (boolean)false);
            while (use.isPressed()) {
            }
            return true;
        }
        return false;
    }

    @Override
    public MovingObjectPosition getMouseOver(double d0) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.getRenderViewEntity() != null && mc.theWorld != null) {
            float tickPart = BattlegearClientTickHandeler.getPartialTick();
            MovingObjectPosition objectMouseOver = mc.getRenderViewEntity().rayTrace(d0, tickPart);
            double d1 = d0;
            Vec3 vec3 = mc.getRenderViewEntity().getPositionEyes(tickPart);
            if (objectMouseOver != null) {
                d1 = objectMouseOver.hitVec.distanceTo(vec3);
            }
            Vec3 vec31 = mc.getRenderViewEntity().getLook(tickPart);
            Vec3 vec32 = vec3.addVector(vec31.xCoord * d0, vec31.yCoord * d0, vec31.zCoord * d0);
            Vec3 vec33 = null;
            Entity pointedEntity = null;
            List list = mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.getRenderViewEntity(), mc.getRenderViewEntity().getEntityBoundingBox().addCoord(vec31.xCoord * d0, vec31.yCoord * d0, vec31.zCoord * d0).expand(1.0, 1.0, 1.0));
            double d2 = d1;
            for (Object o : list) {
                double d3;
                Entity entity = (Entity)o;
                if (!entity.canBeCollidedWith()) continue;
                double f2 = entity.getCollisionBorderSize();
                AxisAlignedBB axisalignedbb = entity.getEntityBoundingBox().expand(f2, f2, f2);
                MovingObjectPosition movingobjectposition = axisalignedbb.calculateIntercept(vec3, vec32);
                if (axisalignedbb.isVecInside(vec3)) {
                    if (!(d2 >= 0.0)) continue;
                    pointedEntity = entity;
                    vec33 = movingobjectposition == null ? vec3 : movingobjectposition.hitVec;
                    d2 = 0.0;
                    continue;
                }
                if (movingobjectposition == null || !((d3 = vec3.distanceTo(movingobjectposition.hitVec)) < d2) && d2 != 0.0) continue;
                if (entity == entity.ridingEntity && !entity.canRiderInteract()) {
                    if (d2 != 0.0) continue;
                    pointedEntity = entity;
                    vec33 = movingobjectposition.hitVec;
                    continue;
                }
                pointedEntity = entity;
                vec33 = movingobjectposition.hitVec;
                d2 = d3;
            }
            if (pointedEntity != null && (d2 < d1 || objectMouseOver == null)) {
                objectMouseOver = new MovingObjectPosition(pointedEntity, vec33);
            }
            return objectMouseOver;
        }
        return null;
    }

    @Override
    public void tryUseTConstruct() {
        try {
            Object tcManager = Class.forName("tconstruct.TConstruct").getField("pulsar").get(null);
            if (((Boolean)tcManager.getClass().getMethod("isPulseLoaded", String.class).invoke(tcManager, "Tinkers' Armory")).booleanValue()) {
                Class<?> tabRegistry = Class.forName("tconstruct.client.tabs.TabRegistry");
                Class<?> abstractTab = Class.forName("tconstruct.client.tabs.AbstractTab");
                Method registerTab = tabRegistry.getMethod("registerTab", abstractTab);
                updateTab = tabRegistry.getMethod("updateTabValues", Integer.TYPE, Integer.TYPE, Class.class);
                addTabs = tabRegistry.getMethod("addTabsToList", List.class);
                registerTab.invoke(null, Class.forName("mods.battlegear2.client.gui.controls.EquipGearTab").newInstance());
                if (Battlegear.debug) {
                    registerTab.invoke(null, Class.forName("mods.battlegear2.client.gui.controls.SigilTab").newInstance());
                }
                tconstructEnabled = true;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    @Override
    public void tryUseDynamicLight(EntityPlayer player, ItemStack stack) {
        if (player == null && stack == null && (dynLightPlayerMod = ((ModContainer)Loader.instance().getIndexedModList().get("DynamicLights_thePlayer")).getMod()) != null) {
            try {
                refresh = Class.forName("mods.battlegear2.client.utils.DualHeldLight").getMethod("refresh", EntityPlayer.class, Integer.TYPE, Integer.TYPE);
                dynLightFromItemStack = dynLightPlayerMod.getClass().getDeclaredMethod("getLightFromItemStack", ItemStack.class);
                dynLightFromItemStack.setAccessible(true);
            }
            catch (Exception first) {
                try {
                    Class<?> helper = Class.forName("atomicstryker.dynamiclights.client.ItemConfigHelper");
                    Field config = dynLightPlayerMod.getClass().getDeclaredField("itemsMap");
                    config.setAccessible(true);
                    dynLightFromItemStack = helper.getMethod("getLightFromItemStack", ItemStack.class);
                    dynLightPlayerMod = config.get(dynLightPlayerMod);
                }
                catch (Exception second) {
                    return;
                }
            }
        }
        if (dynLightFromItemStack != null && refresh != null && !ItemStack.areItemStacksEqual((ItemStack)stack, (ItemStack)heldCache)) {
            try {
                int lightNew = (Integer)Integer.class.cast(dynLightFromItemStack.invoke(dynLightPlayerMod, stack));
                int lightOld = (Integer)Integer.class.cast(dynLightFromItemStack.invoke(dynLightPlayerMod, heldCache));
                if (lightNew != lightOld) {
                    refresh.invoke(null, player, lightNew, lightOld);
                }
            }
            catch (Exception e) {
                return;
            }
            heldCache = stack;
        }
    }

    @Override
    public EntityPlayer getClientPlayer() {
        return Minecraft.getMinecraft().thePlayer;
    }

    @Override
    public void scheduleTask(Runnable runnable) {
        Minecraft.getMinecraft().addScheduledTask(runnable);
    }
}

