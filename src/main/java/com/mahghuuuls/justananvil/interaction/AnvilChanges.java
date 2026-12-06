package com.mahghuuuls.justananvil.interaction;

import com.mahghuuuls.justananvil.Tags;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldEventListener;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AnvilChanges implements IWorldEventListener {
    private static final Map<World, Map<BlockPos, Set<RepairContainer>>> windows = new HashMap<>();

    static void opened(World world, BlockPos pos, RepairContainer window) {
        windows.computeIfAbsent(world, key -> new HashMap<>())
                .computeIfAbsent(pos, key -> new HashSet<>()).add(window);
    }

    static void closed(World world, BlockPos pos, RepairContainer window) {
        Map<BlockPos, Set<RepairContainer>> positions = windows.get(world);
        if (positions == null) return;
        Set<RepairContainer> sessions = positions.get(pos);
        if (sessions == null) return;
        sessions.remove(window);
        if (sessions.isEmpty()) positions.remove(pos);
        if (positions.isEmpty()) windows.remove(world);
    }

    @SubscribeEvent public static void unload(WorldEvent.Unload event) {
        if (!event.getWorld().isRemote) windows.remove(event.getWorld());
    }
    @SubscribeEvent public static void load(WorldEvent.Load event) {
        if (!event.getWorld().isRemote) event.getWorld().addEventListener(new AnvilChanges());
    }

    @Override public void notifyBlockUpdate(World world, BlockPos pos, IBlockState before, IBlockState after, int flags) {
        if ((before.getBlock() == Blocks.ANVIL) == (after.getBlock() == Blocks.ANVIL)) return;
        invalidate(world, pos);
    }

    @SubscribeEvent(receiveCanceled = true) public static void neighbors(net.minecraftforge.event.world.BlockEvent.NeighborNotifyEvent event) {
        if (!event.getWorld().isRemote && event.getState().getBlock() != Blocks.ANVIL) {
            invalidate(event.getWorld(), event.getPos());
        }
    }

    private static void invalidate(World world, BlockPos pos) {
        Map<BlockPos, Set<RepairContainer>> positions = windows.get(world);
        if (positions == null) return;
        Set<RepairContainer> sessions = positions.get(pos);
        if (sessions != null) sessions.forEach(RepairContainer::invalidate);
    }
    public void notifyLightSet(BlockPos pos) {}
    public void markBlockRangeForRenderUpdate(int x,int y,int z,int x2,int y2,int z2) {}
    public void playSoundToAllNearExcept(EntityPlayer p,SoundEvent sound,SoundCategory category,double x,double y,double z,float volume,float pitch) {}
    public void playRecord(SoundEvent sound,BlockPos pos) {}
    public void spawnParticle(int id,boolean ignore,double x,double y,double z,double vx,double vy,double vz,int... args) {}
    public void spawnParticle(int id,boolean ignore,boolean minimum,double x,double y,double z,double vx,double vy,double vz,int... args) {}
    public void onEntityAdded(Entity entity) {}
    public void onEntityRemoved(Entity entity) {}
    public void broadcastSound(int id,BlockPos pos,int data) {}
    public void playEvent(EntityPlayer player,int type,BlockPos pos,int data) {}
    public void sendBlockBreakProgress(int id,BlockPos pos,int progress) {}
}
