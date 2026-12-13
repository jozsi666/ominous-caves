package com.ominouscaves.event;

import com.ominouscaves.OminousCavesMod;
import com.ominouscaves.block.OminousPortalBlock;
import com.ominouscaves.registry.ModAttachments;
import com.ominouscaves.registry.ModBlocks;
import com.ominouscaves.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

@EventBusSubscriber(modid = OminousCavesMod.MODID)
public class ModEvents {

    private static final int LAYER_HALF_HEIGHT = 480;
    private static final int LAYER_STEP_Y = LAYER_HALF_HEIGHT * 2;
    private static final int MAX_DEPTH_LAYER = 521;
    private static final double LAYER_SHIFT_X = 50_000.0;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.level().dimension().equals(OminousCavesMod.OMINOUS_CAVES_KEY)) return;

        int layer = player.getData(ModAttachments.DEPTH_LAYER);
        double y = player.getY();

        if (y < -LAYER_HALF_HEIGHT && layer < MAX_DEPTH_LAYER) {
            player.setData(ModAttachments.DEPTH_LAYER, layer + 1);
            shiftLayer(player, LAYER_SHIFT_X, LAYER_HALF_HEIGHT - 2.0);
        } else if (y > LAYER_HALF_HEIGHT && layer > 0) {
            player.setData(ModAttachments.DEPTH_LAYER, layer - 1);
            shiftLayer(player, -LAYER_SHIFT_X, -LAYER_HALF_HEIGHT + 2.0);
        }

        if (player.tickCount % 10 == 0) {
            long realY = (long) player.getY() - ((long) player.getData(ModAttachments.DEPTH_LAYER) * LAYER_STEP_Y);
            player.displayClientMessage(Component.translatable("hud.ominouscaves.depth", realY), true);
        }
    }

    private static void shiftLayer(ServerPlayer player, double deltaX, double targetY) {
        ServerLevel level = player.serverLevel();
        Vec3 motion = player.getDeltaMovement();
        double targetX = player.getX() + deltaX;
        double targetZ = player.getZ();

        BlockPos landing = BlockPos.containing(targetX, targetY, targetZ);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos p = landing.offset(dx, dy, dz);
                    if (!level.getBlockState(p).is(Blocks.BEDROCK)) {
                        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        player.teleportTo(level, targetX, targetY, targetZ, player.getYRot(), player.getXRot());
        player.setDeltaMovement(motion);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!event.getTo().equals(OminousCavesMod.OMINOUS_CAVES_KEY)) {
            event.getEntity().setData(ModAttachments.DEPTH_LAYER, 0);
        }
    }

    @SubscribeEvent
    public static void onFurnaceFuelBurnTime(FurnaceFuelBurnTimeEvent event) {
        if (event.getItemStack().is(ModItems.OMINOUS_CRYSTAL.get())) {
            event.setBurnTime(Integer.MAX_VALUE);
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity itemEntity)) return;
        if (itemEntity.level().isClientSide) return;
        if (!itemEntity.getItem().is(ModItems.OMINOUS_CRYSTAL.get())) return;

        BlockPos pos = itemEntity.blockPosition();
        ServerLevel level = (ServerLevel) itemEntity.level();
        if (level.getBlockState(pos).is(Blocks.NETHER_PORTAL)) {
            itemEntity.getItem().shrink(1);
            convertPortal(level, pos);
            level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0F, 0.7F);
            level.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 25, 0.5, 0.5, 0.5, 0.1);
        }
    }

    private static void convertPortal(ServerLevel level, BlockPos start) {
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        List<BlockPos> toConvert = new ArrayList<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty() && visited.size() < 512) {
            BlockPos current = queue.poll();
            BlockState currentState = level.getBlockState(current);
            if (!currentState.is(Blocks.NETHER_PORTAL)) continue;

            toConvert.add(current);

            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (visited.add(next) && level.getBlockState(next).is(Blocks.NETHER_PORTAL)) {
                    queue.add(next);
                }
            }
        }

        for (BlockPos pos : toConvert) {
            BlockState currentState = level.getBlockState(pos);
            if (currentState.is(Blocks.NETHER_PORTAL)) {
                Direction.Axis axis = currentState.getValue(NetherPortalBlock.AXIS);
                level.setBlock(pos, ModBlocks.OMINOUS_PORTAL.get().defaultBlockState()
                        .setValue(OminousPortalBlock.AXIS, axis), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }
}