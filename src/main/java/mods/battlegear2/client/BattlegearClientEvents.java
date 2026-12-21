/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelPlayer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.InventoryEffectRenderer
 *  net.minecraft.client.renderer.entity.RenderPlayer
 *  net.minecraft.client.renderer.entity.RenderSkeleton
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.client.resources.IReloadableResourceManager
 *  net.minecraft.client.resources.IResourceManager
 *  net.minecraft.client.resources.IResourceManagerReloadListener
 *  net.minecraft.entity.ai.attributes.BaseAttribute
 *  net.minecraft.entity.monster.EntitySkeleton
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.nbt.NBTTagList
 *  net.minecraft.nbt.NBTTagString
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.MovingObjectPosition$MovingObjectType
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.util.StatCollector
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 *  net.minecraftforge.client.event.FOVUpdateEvent
 *  net.minecraftforge.client.event.GuiScreenEvent$InitGuiEvent$Post
 *  net.minecraftforge.client.event.MouseEvent
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Post
 *  net.minecraftforge.client.event.RenderLivingEvent$Post
 *  net.minecraftforge.client.event.RenderLivingEvent$Pre
 *  net.minecraftforge.client.event.RenderPlayerEvent$Post
 *  net.minecraftforge.client.event.TextureStitchEvent$Pre
 *  net.minecraftforge.event.entity.player.ItemTooltipEvent
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 */
package mods.battlegear2.client;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import mods.battlegear2.Battlegear;
import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.weapons.Attributes;
import mods.battlegear2.api.weapons.IBackStabbable;
import mods.battlegear2.client.BattlegearClientTickHandeler;
import mods.battlegear2.client.ClientProxy;
import mods.battlegear2.client.gui.BattlegearInGameGUI;
import mods.battlegear2.client.gui.controls.GuiBGInventoryButton;
import mods.battlegear2.client.gui.controls.GuiPlaceableButton;
import mods.battlegear2.client.gui.controls.GuiSigilButton;
import mods.battlegear2.client.model.QuiverModel;
import mods.battlegear2.enchantments.BaseEnchantment;
import mods.battlegear2.packet.PickBlockPacket;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RenderSkeleton;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.ai.attributes.BaseAttribute;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class BattlegearClientEvents
implements IResourceManagerReloadListener {
    private final BattlegearInGameGUI inGameGUI = new BattlegearInGameGUI();
    public final QuiverModel quiverModel = new QuiverModel();
    public final ResourceLocation quiverDetails = new ResourceLocation("battlegear2", "textures/armours/quiver/QuiverDetails.png");
    public final ResourceLocation quiverBase = new ResourceLocation("battlegear2", "textures/armours/quiver/QuiverBase.png");
    private static final int MAIN_INV = InventoryPlayer.getHotbarSize();
    public static final GuiPlaceableButton[] tabsList = new GuiPlaceableButton[]{new GuiBGInventoryButton(0), new GuiSigilButton(1)};
    public static final BattlegearClientEvents INSTANCE = new BattlegearClientEvents();
    private String[] attributeNames;
    private static final int SKELETON_ARROW = 5;
    private static final Pattern FLOAT = Pattern.compile("\\d.\\d+");

    private BattlegearClientEvents() {
        ((IReloadableResourceManager)Minecraft.getMinecraft().getResourceManager()).registerReloadListener((IResourceManagerReloadListener)this);
    }

    @SubscribeEvent(receiveCanceled=true)
    public void postRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type == RenderGameOverlayEvent.ElementType.HOTBAR && (BattlegearConfig.forceHUD || !event.isCanceled())) {
            this.inGameGUI.renderGameOverlay(event.partialTicks);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public void renderPlayerLeftItemUsage(RenderLivingEvent.Pre event) {
        ItemStack offhand;
        EntityPlayer entityPlayer;
        if (event.entity instanceof EntityPlayer && !(entityPlayer = (EntityPlayer)event.entity).isSpectator() && event.renderer instanceof RenderPlayer && entityPlayer.inventory instanceof InventoryPlayerBattle && (offhand = ((InventoryPlayerBattle)entityPlayer.inventory).getCurrentOffhandWeapon()) != null) {
            ModelPlayer renderer = ((RenderPlayer)event.renderer).getMainModel();
            renderer.heldItemLeft = 1;
            if (entityPlayer.getItemInUseCount() > 0 && entityPlayer.getItemInUse() == offhand) {
                EnumAction enumaction = offhand.getItemUseAction();
                if (enumaction == EnumAction.BLOCK) {
                    renderer.heldItemLeft = 3;
                } else if (enumaction == EnumAction.BOW) {
                    renderer.aimedBow = true;
                }
                ItemStack mainhand = entityPlayer.inventory.getCurrentItem();
                renderer.heldItemRight = mainhand != null ? 1 : 0;
            } else if (((IBattlePlayer)entityPlayer).isBlockingWithShield()) {
                renderer.heldItemLeft = 3;
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public void resetPlayerLeftHand(RenderPlayerEvent.Post event) {
        event.renderer.getMainModel().heldItemLeft = 0;
    }

    @SubscribeEvent
    public void renderLiving(RenderLivingEvent.Post event) {
        if (BattlegearConfig.enableSkeletonQuiver && event.entity instanceof EntitySkeleton && event.renderer instanceof RenderSkeleton) {
            GlStateManager.pushMatrix();
            GlStateManager.disableCull();
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
            Minecraft.getMinecraft().getTextureManager().bindTexture(this.quiverDetails);
            GlStateManager.translate((float)((float)event.x), (float)((float)event.y), (float)((float)event.z));
            GlStateManager.scale((float)1.0f, (float)-1.0f, (float)1.0f);
            float f2 = this.interpolateRotation(event.entity.prevRenderYawOffset, event.entity.renderYawOffset, 0.0f);
            GlStateManager.rotate((float)(180.0f - f2), (float)0.0f, (float)1.0f, (float)0.0f);
            if (event.entity.deathTime > 0) {
                float f3 = ((float)event.entity.deathTime + BattlegearClientTickHandeler.getPartialTick() - 1.0f) / 20.0f * 1.6f;
                if ((f3 = MathHelper.sqrt_float((float)f3)) > 1.0f) {
                    f3 = 1.0f;
                }
                GlStateManager.rotate((float)(-f3 * 90.0f), (float)0.0f, (float)0.0f, (float)1.0f);
            }
            GlStateManager.translate((float)0.0f, (float)-1.5f, (float)0.0f);
            GlStateManager.rotate((float)event.entity.rotationPitch, (float)0.0f, (float)1.0f, (float)0.0f);
            if (event.entity.getEquipmentInSlot(3) != null) {
                GlStateManager.translate((float)0.0f, (float)0.0f, (float)0.0625f);
            }
            ((ModelBiped)event.renderer.mainModel).bipedBody.postRender(0.0625f);
            GlStateManager.scale((float)1.05f, (float)1.05f, (float)1.05f);
            this.quiverModel.render(5, 0.0625f);
            Minecraft.getMinecraft().getTextureManager().bindTexture(this.quiverBase);
            GlStateManager.color((float)0.1f, (float)0.1f, (float)0.1f);
            this.quiverModel.render(0, 0.0625f);
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
            GlStateManager.enableCull();
            GlStateManager.popMatrix();
        }
    }

    @SubscribeEvent
    public void onBowFOV(FOVUpdateEvent event) {
        ItemStack stack = event.entity.getItemInUse();
        if (EnchantmentHelper.getEnchantmentLevel(BaseEnchantment.bowCharge, stack) > 0) {
            int i = event.entity.getItemInUseDuration();
            float f1 = (float)i / 20.0f;
            f1 = f1 > 1.0f ? 1.0f : (f1 *= f1);
            event.newfov /= 1.0f - f1 * 0.15f;
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void replacePickBlock(MouseEvent event) {
        if (event.buttonstate) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer != null && event.button - 100 == mc.gameSettings.keyBindPickBlock.getKeyCode()) {
                event.setCanceled(true);
                if (!((IBattlePlayer)mc.thePlayer).isBattlemode()) {
                    boolean isCreative = mc.thePlayer.capabilities.isCreativeMode;
                    ItemStack stack = BattlegearClientEvents.getItemFromPointedAt(mc.objectMouseOver, (EntityPlayer)mc.thePlayer);
                    if (stack != null) {
                        int k = -1;
                        for (int slot = 0; slot < MAIN_INV; ++slot) {
                            ItemStack temp = mc.thePlayer.inventory.getStackInSlot(slot);
                            if (temp == null || !stack.isItemEqual(temp) || !ItemStack.areItemStackTagsEqual((ItemStack)stack, (ItemStack)temp)) continue;
                            k = slot;
                            break;
                        }
                        if (isCreative && k == -1 && ((k = mc.thePlayer.inventory.getFirstEmptyStack()) < 0 || k >= MAIN_INV)) {
                            k = mc.thePlayer.inventory.currentItem;
                        }
                        if (k >= 0 && k < MAIN_INV) {
                            mc.thePlayer.inventory.currentItem = k;
                            Battlegear.packetHandler.sendPacketToServer(new PickBlockPacket(stack, k).generatePacket());
                        }
                    }
                }
            }
        }
    }

    private static ItemStack getItemFromPointedAt(MovingObjectPosition target, EntityPlayer player) {
        if (target != null) {
            if (target.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                BlockPos pos = target.getBlockPos();
                World world = player.getEntityWorld();
                Block block = world.getBlockState(pos).getBlock();
                if (!block.isAir((IBlockAccess)world, pos)) {
                    TileEntity te;
                    ItemStack temp = block.getPickBlock(target, world, pos, player);
                    if (temp != null && player.capabilities.isCreativeMode && GuiScreen.isCtrlKeyDown() && (te = world.getTileEntity(pos)) != null) {
                        NBTTagCompound nbt = new NBTTagCompound();
                        te.writeToNBT(nbt);
                        temp.setTagInfo("BlockEntityTag", (NBTBase)nbt);
                        NBTTagList lore = new NBTTagList();
                        lore.appendTag((NBTBase)new NBTTagString("(+NBT)"));
                        NBTTagCompound display = new NBTTagCompound();
                        display.setTag("Lore", (NBTBase)lore);
                        temp.setTagInfo("display", (NBTBase)display);
                    }
                    return temp;
                }
            } else if (target.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && target.entityHit != null && player.capabilities.isCreativeMode) {
                return target.entityHit.getPickedResult(target);
            }
        }
        return null;
    }

    public float interpolateRotation(float par1, float par2, float par3) {
        float f3;
        for (f3 = par2 - par1; f3 < -180.0f; f3 += 360.0f) {
        }
        while (f3 >= 180.0f) {
            f3 -= 360.0f;
        }
        return par1 + par3 * f3;
    }

    @SubscribeEvent
    public void preStitch(TextureStitchEvent.Pre event) {
        ClientProxy.backgroundIcon = new TextureAtlasSprite[]{event.map.registerSprite(new ResourceLocation("battlegear2:items/slots/mainhand")), event.map.registerSprite(new ResourceLocation("battlegear2:items/slots/offhand"))};
    }

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        for (String txt : event.toolTip) {
            if (!txt.startsWith(EnumChatFormatting.BLUE.toString())) continue;
            if (txt.contains(this.attributeNames[0]) || txt.contains(this.attributeNames[2])) {
                event.toolTip.set(event.toolTip.indexOf(txt), EnumChatFormatting.DARK_GREEN + EnumChatFormatting.getTextWithoutFormattingCodes((String)txt));
                continue;
            }
            if (txt.contains(this.attributeNames[3])) {
                event.toolTip.set(event.toolTip.indexOf(txt), EnumChatFormatting.DARK_GREEN + this.reformat(txt, 3));
                continue;
            }
            if (!txt.contains(this.attributeNames[1])) continue;
            event.toolTip.set(event.toolTip.indexOf(txt), EnumChatFormatting.GOLD + this.reformat(txt, 1));
        }
        if (event.itemStack.getItem() instanceof IBackStabbable) {
            event.toolTip.add(EnumChatFormatting.GOLD + StatCollector.translateToLocal((String)"attribute.name.weapon.backstab"));
        }
    }

    private String reformat(String txt, int type) {
        String result = EnumChatFormatting.getTextWithoutFormattingCodes((String)txt);
        Matcher matcher = FLOAT.matcher(result);
        if (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();
            String temp = result.substring(start, end).replace(",", ".");
            try {
                float value = Float.valueOf(temp).floatValue() * 100.0f;
                temp = ".plus.1";
                if (start > 0 && result.charAt(start - 1) == '-') {
                    temp = ".take.1";
                }
                return StatCollector.translateToLocalFormatted((String)("attribute.modifier" + temp), (Object[])new Object[]{ItemStack.DECIMALFORMAT.format(value), this.attributeNames[type]});
            }
            catch (NumberFormatException notNumber) {
                notNumber.printStackTrace();
            }
        }
        return result;
    }

    private String toLocal(BaseAttribute attribute) {
        return StatCollector.translateToLocal((String)("attribute.name." + attribute.getAttributeUnlocalizedName()));
    }

    public void onResourceManagerReload(IResourceManager resourceManager) {
        this.attributeNames = new String[]{this.toLocal((BaseAttribute)Attributes.armourPenetrate), this.toLocal((BaseAttribute)Attributes.daze), this.toLocal((BaseAttribute)Attributes.extendedReach), this.toLocal((BaseAttribute)Attributes.attackSpeed)};
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public void postInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (Battlegear.battlegearEnabled && event.gui instanceof InventoryEffectRenderer && (!ClientProxy.tconstructEnabled || Minecraft.getMinecraft().thePlayer.capabilities.isCreativeMode)) {
            BattlegearClientEvents.onOpenGui(event.buttonList, ((InventoryEffectRenderer)event.gui).guiLeft - 30, ((InventoryEffectRenderer)event.gui).guiTop);
        }
    }

    public static void onOpenGui(List<GuiButton> buttons, int guiLeft, int guiTop) {
        if (BattlegearConfig.enableGuiButtons) {
            int count = 0;
            for (GuiPlaceableButton tab : tabsList) {
                GuiPlaceableButton button = tab.copy();
                button.place(count, guiLeft, guiTop);
                button.id = buttons.size() + 2;
                ++count;
                buttons.add(button);
            }
        }
    }
}

