package com.example;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class ParasiteBlock extends Block {
	public ParasiteBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!Invasion.spreading) return;

		for (int i = 0; i < 4; i++) {
			BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
			if (canInfect(level, target)) {
				level.setBlockAndUpdate(target, defaultBlockState());
				break;
			}
		}

		// Ab und zu schlüpft ein Wesen (höchstens 6 in der Nähe)
		if (random.nextInt(60) == 0 && level.getBlockState(pos.above()).isAir() && level.getBlockState(pos.above(2)).isAir()) {
			int near = level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(24), Parasites::isParasite).size();
			if (near < 6) {
				var type = random.nextBoolean() ? ModContent.HOST : ModContent.CRAWLER;
				type.spawn(level, pos.above(), net.minecraft.world.entity.EntitySpawnReason.EVENT);
			}
		}
	}

	/** Nur feste Blöcke an der Luft; keine Truhen, kein Bedrock, kein Wasser. */
	private boolean canInfect(ServerLevel level, BlockPos pos) {
		if (!level.isLoaded(pos)) return false;
		BlockState s = level.getBlockState(pos);
		if (s.isAir() || s.is(this) || s.is(Blocks.BEDROCK) || s.hasBlockEntity() || !s.getFluidState().isEmpty()) return false;
		if (s.getDestroySpeed(level, pos) < 0 || !s.isCollisionShapeFullBlock(level, pos)) return false;
		for (Direction d : Direction.values()) {
			if (!level.getBlockState(pos.relative(d)).isCollisionShapeFullBlock(level, pos.relative(d))) return true;
		}
		return false;
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (!level.isClientSide() && entity instanceof LivingEntity living) {
			Parasites.infect(living);
		}
		super.stepOn(level, pos, state, entity);
	}
}
