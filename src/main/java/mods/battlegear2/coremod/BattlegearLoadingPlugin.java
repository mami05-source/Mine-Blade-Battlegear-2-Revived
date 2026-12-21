/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.fml.relauncher.IFMLLoadingPlugin
 *  net.minecraftforge.fml.relauncher.IFMLLoadingPlugin$Name
 *  net.minecraftforge.fml.relauncher.IFMLLoadingPlugin$SortingIndex
 *  net.minecraftforge.fml.relauncher.IFMLLoadingPlugin$TransformerExclusions
 */
package mods.battlegear2.coremod;

import java.io.File;
import java.util.Map;
import mods.battlegear2.api.core.BattlegearTranslator;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

@IFMLLoadingPlugin.TransformerExclusions(value={"mods.battlegear2.coremod"})
@IFMLLoadingPlugin.Name(value="Mine and Blade: Battlegear2")
@IFMLLoadingPlugin.SortingIndex(value=1500)
public final class BattlegearLoadingPlugin
implements IFMLLoadingPlugin {
    private static final String AccessTransformer = "mods.battlegear2.coremod.transformers.BattlegearAccessTransformer";
    private static final String[] transformers = new String[]{"mods.battlegear2.coremod.transformers.EntityPlayerTransformer", "mods.battlegear2.coremod.transformers.ModelBipedTransformer", "mods.battlegear2.coremod.transformers.NetClientHandlerTransformer", "mods.battlegear2.coremod.transformers.NetServerHandlerTransformer", "mods.battlegear2.coremod.transformers.PlayerControllerMPTransformer", "mods.battlegear2.coremod.transformers.ItemRendererTransformer", "mods.battlegear2.coremod.transformers.RenderItemTransformer", "mods.battlegear2.coremod.transformers.MinecraftTransformer", "mods.battlegear2.coremod.transformers.ItemStackTransformer", "mods.battlegear2.coremod.transformers.ItemInWorldTransformer", "mods.battlegear2.coremod.transformers.EntityAIControlledByPlayerTransformer", "mods.battlegear2.coremod.transformers.EntityOtherPlayerMPTransformer"};
    public static File debugOutputLocation;

    public String[] getASMTransformerClass() {
        return transformers;
    }

    public String getAccessTransformerClass() {
        return AccessTransformer;
    }

    public String getModContainerClass() {
        return null;
    }

    public String getSetupClass() {
        return null;
    }

    public void injectData(Map<String, Object> data) {
        debugOutputLocation = new File(data.get("mcLocation").toString(), "bg edited classes");
        BattlegearTranslator.obfuscatedEnv = (Boolean)Boolean.class.cast(data.get("runtimeDeobfuscationEnabled"));
    }
}

