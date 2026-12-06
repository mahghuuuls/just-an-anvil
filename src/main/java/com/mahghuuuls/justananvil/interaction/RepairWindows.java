package com.mahghuuuls.justananvil.interaction;

import com.mahghuuuls.justananvil.config.AnvilPolicy;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class RepairWindows implements IGuiHandler {
    public static AnvilPolicy policy;
    public void tagReply(long token, TagEditors.State action, int slot) {}

    public static boolean enabled() {
        return policy != null && policy.mode() == AnvilPolicy.Mode.REPAIR_ALL;
    }

    @Override public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return id == 0 && enabled() ? new RepairContainer(player, new BlockPos(x,y,z)) : null;
    }

    @Override public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
