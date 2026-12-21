/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.ai.attributes.RangedAttribute
 */
package mods.battlegear2.api.weapons;

import java.util.UUID;
import net.minecraft.entity.ai.attributes.RangedAttribute;

public interface Attributes {
    public static final UUID penetrateArmourUUID = UUID.fromString("db3f55d3-645c-4f38-a497-9c13a33db5cf");
    public static final RangedAttribute armourPenetrate = new RangedAttribute(null, "weapon.penetrateArmor", 0.0, 0.0, Double.MAX_VALUE);
    public static final UUID dazeUUID = UUID.fromString("927f0df6-946e-4e78-a479-c2c13034edb5");
    public static final RangedAttribute daze = new RangedAttribute(null, "weapon.daze", 0.0, 0.0, 1.0);
    public static final UUID extendReachUUID = UUID.fromString("fb557a05-866e-4017-990b-aab8450bf41b");
    public static final RangedAttribute extendedReach = (RangedAttribute)new RangedAttribute(null, "weapon.extendedReach", 0.0, -5.0, Double.MAX_VALUE).setShouldWatch(true);
    public static final UUID attackSpeedUUID = UUID.fromString("4833af8b-40f2-44c5-8405-735f7003b1be");
    public static final RangedAttribute attackSpeed = new RangedAttribute(null, "weapon.attackSpeed", 0.0, -10.0, 10.0);
    public static final UUID mountedBonusUUID = UUID.fromString("fd234540-d099-4a05-a4ac-0ad7c11a8b65");
    public static final RangedAttribute mountedBonus = new RangedAttribute(null, "weapon.mountedBonus", 0.0, 0.0, Double.MAX_VALUE);
}

