package com.mahghuuuls.justananvil.client;

import com.mahghuuuls.justananvil.interaction.RepairContainer;
import com.mahghuuuls.justananvil.interaction.RepairWindows;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ClientWindows extends RepairWindows {
    @Override public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return id == 0 ? new RepairScreen(new RepairContainer(player,new BlockPos(x,y,z))) : null;
    }
}
