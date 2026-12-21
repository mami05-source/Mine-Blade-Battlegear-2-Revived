/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.client.resources.IResourceManager
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ChatAllowedCharacters
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.util.StatCollector
 *  org.lwjgl.input.Cursor
 *  org.lwjgl.input.Keyboard
 *  org.lwjgl.input.Mouse
 */
package mods.battlegear2.client.gui;

import java.awt.Component;
import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.nio.IntBuffer;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import mods.battlegear2.Battlegear;
import mods.battlegear2.api.heraldry.IHeraldryItem;
import mods.battlegear2.api.heraldry.ITool;
import mods.battlegear2.client.gui.controls.GuiColourPicker;
import mods.battlegear2.client.gui.controls.GuiSliderAlt;
import mods.battlegear2.client.gui.controls.GuiTextFieldAlt;
import mods.battlegear2.client.gui.controls.GuiToggeableButton;
import mods.battlegear2.client.gui.controls.IControlListener;
import mods.battlegear2.client.heraldry.tools.CircleTool;
import mods.battlegear2.client.heraldry.tools.EyeDropperTool;
import mods.battlegear2.client.heraldry.tools.FloodFillTool;
import mods.battlegear2.client.heraldry.tools.PenTool;
import mods.battlegear2.client.heraldry.tools.RectangleTool;
import mods.battlegear2.client.heraldry.tools.TextTool;
import mods.battlegear2.client.utils.ImageData;
import mods.battlegear2.client.utils.ImageFileViewer;
import mods.battlegear2.client.utils.ImageFilter;
import mods.battlegear2.client.utils.ImagePreviewPanel;
import mods.battlegear2.client.utils.ImageSplitDialog;
import mods.battlegear2.packet.BattlegearChangeHeraldryPacket;
import mods.battlegear2.utils.FileExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class GuiFlagDesigner
extends GuiScreen {
    public static boolean FcLoadImages = true;
    public static int BUFFER_SIZE = 10;
    private GuiColourPicker colourPicker;
    private GuiToggeableButton[] toggleButtons;
    private ITool[] tools;
    private ITool selectedTool;
    private GuiSliderAlt slider;
    private static final ResourceLocation map_background = new ResourceLocation("textures/map/map_background.png");
    private static final ResourceLocation background = new ResourceLocation("battlegear2:textures/gui.designer.png");
    private static final int ID_SAVE = 0;
    private static final int ID_LOAD = 1;
    private static final int ID_OK = 2;
    private static final int ID_LOAD_SECTION = 3;
    private static final int ID_COLOUR_PICKER = 4;
    private static final int SLIDER = 5;
    private int guiLeft;
    private int guiTop;
    private int xSize;
    private int ySize;
    private static final int canvusMult = 5;
    private static final int canvusSize = 160;
    private static final DynamicTexture canvus_back = new DynamicTexture(2, 2);
    private static final DynamicTexture overlay = new DynamicTexture(32, 32);
    private GuiTextFieldAlt colourTextField;
    private JFileChooser fc;
    private EntityPlayer player;
    private int[][] imageBuffer = new int[BUFFER_SIZE][];
    private int bufferPointer = 0;
    private Cursor[] cursors;
    int x_lpanel_width = 30;
    int panel_space = 10;
    int canvus_pad = 16;
    int x_rpanel_width = 92;
    int x_tpanel_width;
    int x_tpanel_start;
    int x_lpanel_start;
    int x_canvus_start;
    int x_rpanel_start;
    int y_tpanel_height = 30;
    int y_panel_space = 10;
    int y_rpanel_height = 160;
    int y_lpanel_height = 160;
    int y_tpanel_start;
    int y_lpanel_start;
    int y_canvus_start;
    int y_rpanel_start;
    long last_refresh = System.currentTimeMillis() - 500L;
    private int toolIndex = 0;

    public GuiFlagDesigner(EntityPlayer player) {
        this.player = player;
        this.fc = new JFileChooser(){

            @Override
            protected JDialog createDialog(Component parent) throws HeadlessException {
                JDialog dialog = super.createDialog(parent);
                dialog.setModal(true);
                dialog.setAlwaysOnTop(true);
                return dialog;
            }
        };
        this.fc.setFileFilter(new ImageFilter(ImageFilter.DEFAULT));
        this.fc.setAcceptAllFileFilterUsed(false);
        if (FcLoadImages) {
            this.fc.setFileView(new ImageFileViewer());
            ImagePreviewPanel preview = new ImagePreviewPanel();
            this.fc.setAccessory(preview);
            this.fc.addPropertyChangeListener(preview);
        }
        this.imageBuffer = new int[BUFFER_SIZE][];
        this.imageBuffer[this.bufferPointer] = new int[1024];
        ItemStack item = player.getHeldItem();
        if (item != null && item.getItem() instanceof IHeraldryItem) {
            if (((IHeraldryItem)item.getItem()).hasHeraldry(item)) {
                ImageData image = new ImageData(((IHeraldryItem)item.getItem()).getHeraldry(item));
                image.setTexture(this.imageBuffer[this.bufferPointer]);
            } else {
                ImageData.defaultImage.setTexture(this.imageBuffer[this.bufferPointer]);
            }
        } else {
            ImageData.defaultImage.setTexture(this.imageBuffer[this.bufferPointer]);
        }
    }

    protected void keyTyped(char par1, int par2) throws IOException {
        super.keyTyped(par1, par2);
        int x = (Mouse.getEventX() * this.width / this.mc.displayWidth - 90 - this.guiLeft) / 5;
        int y = (this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1 - 25 - this.guiTop) / 5;
        if (this.colourTextField.textboxKeyTyped(par1, par2)) {
            if (this.colourTextField.getText().length() == 4) {
                this.colourPicker.selectColour(this.colourTextField.parseText());
            }
        } else if (Keyboard.isKeyDown((int)29) || Keyboard.isKeyDown((int)157)) {
            if (par2 == 44) {
                int prev = (this.bufferPointer + BUFFER_SIZE - 1) % BUFFER_SIZE;
                if (this.imageBuffer[prev] == null) {
                    Toolkit.getDefaultToolkit().beep();
                } else {
                    this.bufferPointer = prev;
                    this.selectedTool.drawOverlay(x, y, this.imageBuffer[this.bufferPointer], overlay, ImageData.roundColour(this.colourPicker.getRGB()), Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
                }
            } else if (par2 == 21) {
                int next = (this.bufferPointer + 1) % BUFFER_SIZE;
                if (this.imageBuffer[next] == null) {
                    Toolkit.getDefaultToolkit().beep();
                } else {
                    this.bufferPointer = next;
                    this.selectedTool.drawOverlay(x, y, this.imageBuffer[this.bufferPointer], overlay, ImageData.roundColour(this.colourPicker.getRGB()), Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
                }
            }
        } else if (this.selectedTool instanceof TextTool) {
            if (par1 == '\b') {
                if (((TextTool)this.selectedTool).text.length() > 0) {
                    ((TextTool)this.selectedTool).text = ((TextTool)this.selectedTool).text.substring(0, ((TextTool)this.selectedTool).text.length() - 1);
                }
            } else if (par1 == '\n' || par1 == '\r') {
                int next = (this.bufferPointer + 1) % BUFFER_SIZE;
                this.imageBuffer[next] = Arrays.copyOf(this.imageBuffer[this.bufferPointer], 1024);
                this.bufferPointer = next;
                this.imageBuffer[(this.bufferPointer + 1) % GuiFlagDesigner.BUFFER_SIZE] = null;
                ((TextTool)this.selectedTool).pressEnter(this.imageBuffer[this.bufferPointer], ImageData.roundColour(this.colourPicker.getRGB()));
            } else if (ChatAllowedCharacters.isAllowedCharacter((char)par1)) {
                ((TextTool)this.selectedTool).text = ((TextTool)this.selectedTool).text + Character.toString(par1);
            }
            this.selectedTool.drawOverlay(x, y, this.imageBuffer[this.bufferPointer], overlay, ImageData.roundColour(this.colourPicker.getRGB()), Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
        }
    }

    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        this.xSize = this.x_lpanel_width + this.panel_space + this.canvus_pad + 160 + this.canvus_pad + this.panel_space + this.x_rpanel_width;
        this.ySize = this.y_tpanel_height + this.panel_space + this.canvus_pad + 160 + this.canvus_pad;
        this.guiLeft = (this.width - this.xSize) / 2;
        this.guiTop = (this.height - this.ySize) / 2;
        this.x_lpanel_start = this.guiLeft;
        this.x_canvus_start = this.x_lpanel_start + this.panel_space + this.canvus_pad + this.x_lpanel_width;
        this.x_rpanel_start = this.x_canvus_start + 160 + this.canvus_pad + this.panel_space;
        this.x_tpanel_start = this.guiLeft;
        this.x_tpanel_width = this.xSize;
        this.y_tpanel_start = this.guiTop;
        this.y_canvus_start = this.y_lpanel_start = this.y_tpanel_start + this.y_tpanel_height + this.panel_space + this.canvus_pad;
        this.y_rpanel_start = this.y_lpanel_start;
        this.buttonList.add(new GuiButton(2, 6 + this.x_rpanel_start, this.y_rpanel_start + this.y_rpanel_height - 25, 80, 20, StatCollector.translateToLocal((String)"gui.done")));
        this.buttonList.add(new GuiButton(0, this.guiLeft + 5, this.guiTop + 5, 100, 20, StatCollector.translateToLocal((String)"flag.design.save")));
        this.buttonList.add(new GuiButton(1, this.guiLeft + 5 + 100 + 11, this.guiTop + 5, 100, 20, StatCollector.translateToLocal((String)"flag.design.load")));
        this.buttonList.add(new GuiButton(3, this.guiLeft + 5 + 200 + 22, this.guiTop + 5, 100, 20, StatCollector.translateToLocal((String)"flag.design.load.sections")));
        this.colourPicker = new GuiColourPicker(4, this.x_rpanel_start + 6, this.y_rpanel_start + 5, -16777216, 7);
        this.colourPicker.addListener(new IControlListener(){

            @Override
            public void actionPreformed(GuiButton button) {
                int rgb = GuiFlagDesigner.this.colourPicker.getRGB();
                StringBuffer sb = new StringBuffer();
                sb.append(Integer.toHexString(rgb >> 28 & 0xF));
                sb.append(Integer.toHexString(rgb >> 20 & 0xF));
                sb.append(Integer.toHexString(rgb >> 12 & 0xF));
                sb.append(Integer.toHexString(rgb >> 4 & 0xF));
                GuiFlagDesigner.this.colourTextField.setText(sb.toString());
            }
        });
        this.buttonList.add(this.colourPicker);
        this.tools = new ITool[6];
        this.toggleButtons = new GuiToggeableButton[this.tools.length];
        this.tools[0] = new PenTool();
        this.tools[1] = new RectangleTool();
        this.tools[2] = new CircleTool();
        this.tools[3] = new FloodFillTool();
        this.tools[4] = new TextTool();
        this.tools[5] = new EyeDropperTool();
        this.cursors = new Cursor[this.tools.length + 1];
        this.cursors[0] = Mouse.getNativeCursor();
        for (int i = 0; i < this.toggleButtons.length; ++i) {
            this.toggleButtons[i] = new GuiToggeableButton(10 + i, this.x_lpanel_start + 5, this.y_lpanel_start + i * 26 + 5, 20, 20, StatCollector.translateToLocal((String)this.tools[i].getToolName()), i == 0, this.tools[i].getToolImage());
            this.buttonList.add(this.toggleButtons[i]);
            try {
                int[] rgbs = TextureUtil.readImageData((IResourceManager)Minecraft.getMinecraft().getResourceManager(), (ResourceLocation)this.tools[i].getToolImage());
                IntBuffer buffer = IntBuffer.wrap(rgbs);
                int res = (int)Math.sqrt(buffer.array().length);
                this.cursors[i + 1] = new Cursor(res, res, i == 1 || i == 2 ? res / 2 : 0, i == 1 || i == 2 ? res / 2 : 0, 1, buffer, null);
                continue;
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.selectedTool = this.tools[0];
        this.slider = new GuiSliderAlt(5, this.guiLeft, this.guiTop + 25 + 110, 80, StatCollector.translateToLocal((String)"gui.threshold"), 0.0f, 0, 64);
        this.slider.enabled = false;
        this.slider.visible = false;
        this.colourTextField = new GuiTextFieldAlt(this.fontRendererObj, this.x_rpanel_start + 10, this.y_rpanel_start + 91, 75, 20);
        this.colourTextField.setText("F000");
        this.colourTextField.setMaxStringLength(4);
        this.colourTextField.setEnableBackgroundDrawing(false);
    }

    public void updateScreen() {
        int x = (Mouse.getEventX() * this.width / this.mc.displayWidth - this.x_canvus_start) / 5;
        int y = (this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1 - this.y_canvus_start) / 5;
        try {
            if (x >= 0 && x < 32 && y >= 0 && y < 32) {
                Mouse.setNativeCursor((Cursor)this.cursors[this.toolIndex + 1]);
            } else {
                Mouse.setNativeCursor((Cursor)this.cursors[0]);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        if (this.selectedTool instanceof TextTool && this.last_refresh + 500L < System.currentTimeMillis()) {
            this.last_refresh = System.currentTimeMillis();
            this.selectedTool.drawOverlay(x, y, this.imageBuffer[this.bufferPointer], overlay, ImageData.roundColour(this.colourPicker.getRGB()), Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
        }
        super.updateScreen();
    }

    protected void mouseClicked(int par1, int par2, int par3) throws IOException {
        int x = (Mouse.getEventX() * this.width / this.mc.displayWidth - this.x_canvus_start) / 5;
        int y = (this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1 - this.y_canvus_start) / 5;
        if (x >= 0 && x < 32 && y >= 0 && y < 32) {
            if (this.selectedTool instanceof EyeDropperTool) {
                this.colourPicker.selectColour(this.imageBuffer[this.bufferPointer][x + 32 * y]);
            } else if (this.selectedTool instanceof RectangleTool) {
                ((RectangleTool)this.selectedTool).last_x = x;
                ((RectangleTool)this.selectedTool).last_y = y;
            } else if (this.selectedTool instanceof TextTool) {
                this.selectedTool.draw(x, y, this.imageBuffer[this.bufferPointer], ImageData.roundColour(this.colourPicker.getRGB()), Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
            } else {
                int next = (this.bufferPointer + 1) % BUFFER_SIZE;
                this.imageBuffer[next] = Arrays.copyOf(this.imageBuffer[this.bufferPointer], 1024);
                this.bufferPointer = next;
                this.imageBuffer[(this.bufferPointer + 1) % GuiFlagDesigner.BUFFER_SIZE] = null;
                this.selectedTool.draw(x, y, this.imageBuffer[this.bufferPointer], ImageData.roundColour(this.colourPicker.getRGB()), Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
            }
        } else if (this.selectedTool instanceof RectangleTool) {
            ((RectangleTool)this.selectedTool).last_x = -1000;
            ((RectangleTool)this.selectedTool).last_y = -1000;
        }
        super.mouseClicked(par1, par2, par3);
        this.colourTextField.mouseClicked(par1, par2, par3);
    }

    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int x = (Mouse.getEventX() * this.width / this.mc.displayWidth - this.x_canvus_start) / 5;
        int y = (this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1 - this.y_canvus_start) / 5;
        if (!Mouse.getEventButtonState() && Mouse.getEventButton() == 0 && this.selectedTool instanceof RectangleTool) {
            int next = (this.bufferPointer + 1) % BUFFER_SIZE;
            this.imageBuffer[next] = Arrays.copyOf(this.imageBuffer[this.bufferPointer], 1024);
            this.bufferPointer = next;
            this.imageBuffer[(this.bufferPointer + 1) % GuiFlagDesigner.BUFFER_SIZE] = null;
            this.selectedTool.draw(x, y, this.imageBuffer[this.bufferPointer], ImageData.roundColour(this.colourPicker.getRGB()), Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
        }
        this.selectedTool.drawOverlay(x, y, this.imageBuffer[this.bufferPointer], overlay, ImageData.roundColour(this.colourPicker.getRGB()), Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
    }

    protected void mouseClickMove(int par1, int par2, int par3, long par4) {
        super.mouseClickMove(par1, par2, par3, par4);
        int x = (Mouse.getEventX() * this.width / this.mc.displayWidth - this.x_canvus_start) / 5;
        int y = (this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1 - this.y_canvus_start) / 5;
        if (Mouse.isButtonDown((int)0)) {
            if (this.selectedTool instanceof EyeDropperTool) {
                if (x > -1 && x < 32 && y > -1 && y < 32) {
                    this.colourPicker.selectColour(this.imageBuffer[this.bufferPointer][x + 32 * y]);
                }
            } else {
                this.selectedTool.draw(x, y, this.imageBuffer[this.bufferPointer], ImageData.roundColour(this.colourPicker.getRGB()), Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
            }
        }
    }

    public void onGuiClosed() {
        super.onGuiClosed();
        int[] overPixels = overlay.getTextureData();
        for (int i = 0; i < overPixels.length; ++i) {
            overPixels[i] = 0;
        }
        try {
            Mouse.setNativeCursor((Cursor)this.cursors[0]);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void drawScreen(int par1, int par2, float par3) {
        this.drawDefaultBackground();
        this.mc.renderEngine.bindTexture(map_background);
        this.drawTexturedModalRect(this.x_canvus_start - this.canvus_pad, this.y_canvus_start - this.canvus_pad, 160 + 2 * this.canvus_pad, 160 + 2 * this.canvus_pad, 0, 0, 1, 1);
        this.mc.renderEngine.bindTexture(background);
        this.drawTexturedModalRect(this.x_tpanel_start, this.y_tpanel_start, 0, 0, this.x_tpanel_width / 2, this.y_tpanel_height);
        this.drawTexturedModalRect(this.x_tpanel_start + this.x_tpanel_width / 2, this.y_tpanel_start, 0, 30, this.x_tpanel_width / 2, this.y_tpanel_height);
        this.drawTexturedModalRect(this.x_lpanel_start, this.y_lpanel_start, 0, 60, this.x_lpanel_width, this.y_lpanel_height);
        this.drawTexturedModalRect(this.x_rpanel_start, this.y_rpanel_start, 30, 60, this.x_rpanel_width, this.y_rpanel_height);
        this.colourTextField.drawTextBox();
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
        canvus_back.updateDynamicTexture();
        this.drawTexturedModalRect(this.x_canvus_start, this.y_canvus_start, 160, 160, 0, 0, 32, 32);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((int)770, (int)771);
        overlay.updateDynamicTexture();
        this.drawTexturedModalRect(this.x_canvus_start, this.y_canvus_start, 160, 160, 0, 0, 1, 1);
        GlStateManager.disableBlend();
        super.drawScreen(par1, par2, par3);
    }

    protected void actionPerformed(GuiButton par1GuiButton) throws IOException {
        super.actionPerformed(par1GuiButton);
        if (par1GuiButton.id >= 10 && par1GuiButton.id < 10 + this.toggleButtons.length) {
            for (int i = 0; i < this.toggleButtons.length; ++i) {
                this.toggleButtons[i].setToggle(i + 10 == par1GuiButton.id);
            }
            this.selectedTool = this.tools[par1GuiButton.id - 10];
            this.toolIndex = par1GuiButton.id - 10;
            this.slider.enabled = this.selectedTool instanceof FloodFillTool;
            this.slider.visible = this.selectedTool instanceof FloodFillTool;
            if (this.selectedTool instanceof TextTool) {
                ((TextTool)this.selectedTool).text = "";
                ((TextTool)this.selectedTool).click_x = -1000;
                ((TextTool)this.selectedTool).click_y = -1000;
            }
        }
        switch (par1GuiButton.id) {
            case 2: {
                ItemStack stack = this.player.getCurrentEquippedItem();
                if (stack == null || !(stack.getItem() instanceof IHeraldryItem)) break;
                ((IHeraldryItem)stack.getItem()).setHeraldry(stack, new ImageData(this.imageBuffer[this.bufferPointer], 32, 32).getByteArray());
                Battlegear.packetHandler.sendPacketToServer(new BattlegearChangeHeraldryPacket(((IHeraldryItem)stack.getItem()).getHeraldry(stack)).generatePacket());
                this.keyTyped('c', 1);
                break;
            }
            case 0: {
                if (this.fc.showSaveDialog(null) != 0) break;
                BufferedImage image = new BufferedImage(32, 32, 6);
                int[] pixels = this.imageBuffer[this.bufferPointer];
                for (int x = 0; x < image.getWidth(); ++x) {
                    for (int y = 0; y < image.getHeight(); ++y) {
                        image.setRGB(x, y, pixels[x + 32 * y]);
                    }
                }
                try {
                    File f = this.fc.getSelectedFile();
                    if (new FileExtension(f.getName()).get() == null) {
                        f = new File(f.getParentFile(), f.getName() + ".png");
                    }
                    f.createNewFile();
                    ImageIO.write((RenderedImage)image, "png", f);
                }
                catch (Throwable e) {
                    e.printStackTrace();
                }
                break;
            }
            case 1: {
                if (this.fc.showOpenDialog(null) != 0) break;
                try {
                    ImageData image = new ImageData(ImageIO.read(this.fc.getSelectedFile()), 32, 32);
                    image.setTexture(this.imageBuffer[this.bufferPointer]);
                    int next = (this.bufferPointer + 1) % BUFFER_SIZE;
                    this.imageBuffer[next] = Arrays.copyOf(this.imageBuffer[this.bufferPointer], 1024);
                    this.bufferPointer = next;
                    this.imageBuffer[(this.bufferPointer + 1) % GuiFlagDesigner.BUFFER_SIZE] = null;
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            }
            case 3: {
                if (this.fc.showOpenDialog(null) != 0) break;
                try {
                    BufferedImage original = ImageIO.read(this.fc.getSelectedFile());
                    ImageSplitDialog dialog = new ImageSplitDialog(original);
                    dialog.setLocationRelativeTo(null);
                    dialog.setVisible(true);
                    if (dialog.imageSection != null) {
                        ImageData image = new ImageData(dialog.imageSection, 32, 32);
                        image.setTexture(this.imageBuffer[this.bufferPointer]);
                        int next = (this.bufferPointer + 1) % BUFFER_SIZE;
                        this.imageBuffer[next] = Arrays.copyOf(this.imageBuffer[this.bufferPointer], 1024);
                        this.bufferPointer = next;
                        this.imageBuffer[(this.bufferPointer + 1) % GuiFlagDesigner.BUFFER_SIZE] = null;
                    }
                    dialog.dispose();
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            }
            case 5: {
                ((FloodFillTool)this.tools[1]).threshold = this.slider.getValue();
            }
        }
    }

    public void drawTexturedModalRect(int x, int y, int width, int height, int tex_x, int tex_y, int tex_width, int tex_height) {
        Tessellator tessellator = Tessellator.getInstance();
        tessellator.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
        tessellator.getWorldRenderer().pos((double)(x + 0), (double)(y + height), (double)this.zLevel).tex((double)(tex_x + 0), (double)(tex_y + tex_height)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)(y + height), (double)this.zLevel).tex((double)(tex_x + tex_width), (double)(tex_y + tex_height)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)(y + 0), (double)this.zLevel).tex((double)(tex_x + tex_width), (double)(tex_y + 0)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + 0), (double)(y + 0), (double)this.zLevel).tex((double)(tex_x + 0), (double)(tex_y + 0)).endVertex();
        tessellator.draw();
    }

    static {
        int[] pixels = canvus_back.getTextureData();
        pixels[0] = -10066330;
        pixels[1] = -6710887;
        pixels[2] = -6710887;
        pixels[3] = -10066330;
    }
}

