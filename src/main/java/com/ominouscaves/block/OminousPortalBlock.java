package com.ominouscaves.block;

import com.ominouscaves.OminousCavesMod;
import com.ominouscaves.registry.ModAttachments;
import com.ominouscaves.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class OminousPortalBlock extends Block implements Portal {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    protected static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
    protected static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

    public OminousPortalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState,
                                     LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        Direction.Axis axis = facing.getAxis();
        Direction.Axis portalAxis = state.getValue(AXIS);
        boolean isHorizontal = portalAxis != axis && axis.isHorizontal();
        if (!isHorizontal && !facingState.is(this) && !facingState.is(Blocks.OBSIDIAN)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.canUsePortal(false)) {
            entity.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public Transition getLocalTransition() {
        return Transition.CONFUSION;
    }

    @Nullable
    @Override
    public DimensionTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
        boolean returningToOverworld = level.dimension() == OminousCavesMod.OMINOUS_CAVES_KEY;
        ResourceKey<Level> targetKey = returningToOverworld ? Level.OVERWORLD : OminousCavesMod.OMINOUS_CAVES_KEY;
        ServerLevel targetLevel = level.getServer().getLevel(targetKey);
        if (targetLevel == null) {
            return null;
        }

        BlockPos targetPos;
        if (returningToOverworld) {
            BlockPos saved = entity.getData(ModAttachments.RETURN_POS);
            if (!saved.equals(BlockPos.ZERO)) {
                targetPos = saved;
            } else {
                int groundY = targetLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
                targetPos = new BlockPos(pos.getX(), groundY, pos.getZ());
            }
        } else {
            entity.setData(ModAttachments.RETURN_POS, pos);
            targetPos = findOrCreateCaveSpawn(targetLevel, pos);
        }

        return new DimensionTransition(
                targetLevel,
                Vec3.atBottomCenterOf(targetPos),
                entity.getDeltaMovement(),
                entity.getYRot(),
                entity.getXRot(),
                DimensionTransition.DO_NOTHING
        );
    }

    private BlockPos findOrCreateCaveSpawn(ServerLevel level, BlockPos origin) {
        int clampedY = Math.clamp(origin.getY(), -400, 400);
        BlockPos searchCenter = new BlockPos(origin.getX(), clampedY, origin.getZ());

        BlockPos foundFloor = null;
        outer:
        for (int r = 0; r <= 20; r += 2) {
            for (int dx = -r; dx <= r; dx += 2) {
                for (int dz = -r; dz <= r; dz += 2) {
                    for (int dy = -60; dy <= 60; dy++) {
                        BlockPos candidate = searchCenter.offset(dx, dy, dz);
                        if (level.getBlockState(candidate.below()).blocksMotion()
                                && level.getBlockState(candidate).isAir()
                                && level.getBlockState(candidate.above()).isAir()
                                && level.getBlockState(candidate.above(2)).isAir()) {
                            foundFloor = candidate;
                            break outer;
                        }
                    }
                }
            }
        }

        BlockPos center = foundFloor != null ? foundFloor : searchCenter;

        for (BlockPos p : BlockPos.betweenClosed(center.offset(-4, -2, -4), center.offset(4, 3, 4))) {
            if (level.getBlockState(p).is(ModBlocks.OMINOUS_PORTAL.get())) {
                return center;
            }
        }

        for (int dx = -2; dx <= 3; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                level.setBlockAndUpdate(center.offset(dx, -1, dz), Blocks.OBSIDIAN.defaultBlockState());
                for (int yDown = 2; yDown <= 24; yDown++) {
                    BlockPos support = center.offset(dx, -yDown, dz);
                    if (level.getBlockState(support).blocksMotion()) break;
                    level.setBlockAndUpdate(support, Blocks.DEEPSLATE.defaultBlockState());
                }
                for (int dy = 0; dy <= 4; dy++) {
                    level.setBlockAndUpdate(center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }

        BlockPos frameBase = center.offset(2, -1, -1);
        for (int dy = 0; dy < 5; dy++) {
            for (int dz = 0; dz < 4; dz++) {
                BlockPos p = frameBase.offset(0, dy, dz);
                boolean isFrame = (dy == 0 || dy == 4 || dz == 0 || dz == 3);
                if (isFrame) {
                    level.setBlock(p, Blocks.OBSIDIAN.defaultBlockState(), Block.UPDATE_CLIENTS);
                } else {
                    level.setBlock(p, ModBlocks.OMINOUS_PORTAL.get().defaultBlockState()
                            .setValue(AXIS, Direction.Axis.Z), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
        return center;
    }
}