package com.mahghuuuls.justananvil.interaction;

import com.mahghuuuls.justananvil.Tags;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AnvilInteraction {
    private AnvilInteraction() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRightClickBlock(RightClickBlock event) {
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        if (world.getBlockState(pos).getBlock() != Blocks.ANVIL || event.getUseBlock() == Result.DENY) {
            return;
        }
        EntityPlayer player = event.getEntityPlayer();
        // Forge normally bypasses block activation on a sneak-use with either hand occupied.
        if (player.isSneaking() && event.getUseBlock() != Result.ALLOW
                && !(player.getHeldItemMainhand().doesSneakBypassUse(world, pos, player)
                && player.getHeldItemOffhand().doesSneakBypassUse(world, pos, player))) {
            return;
        }
        // Both anvil modes replace vanilla activation. SUCCESS also consumes the client's use gesture.
        if (!world.isRemote && RepairWindows.enabled()) {
            player.openGui(com.mahghuuuls.justananvil.JustAnAnvilMod.instance, 0, world, pos.getX(), pos.getY(), pos.getZ());
        }
        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
    }
}
