package net.waterrp11451.farmingirrigationnotes.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ParticleUtils;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.waterrp11451.farmingirrigationnotes.ModComponents;

import java.util.function.Consumer;

// 喷壶基类
public abstract class WateringCan extends Item {
    private Fluid content = Fluids.EMPTY;

    // 成员变量
    protected final int waterAmountMax; // 最大水量
    protected final int wateringRange;  // 浇水范围

    // 基类构造器
    public WateringCan(Properties settings, int waterAmountMax, int wateringRange) {
        super(settings);
        this.waterAmountMax = waterAmountMax;
        this.wateringRange = wateringRange;
    }

    // 完全使用了骨粉的逻辑
    @Override
    public InteractionResult useOn(UseOnContext useOnContext) {
        Level level = useOnContext.getLevel();
        Player player = useOnContext.getPlayer();
        BlockPos blockPos = useOnContext.getClickedPos();

        ItemStack itemStack = useOnContext.getItemInHand();
        int current_water_amount = itemStack.get(ModComponents.CURRENT_WATER_AMOUNT);

        // 浇水：调用growCrop时传入当前实例的wateringRange（子类专属范围）
        if (WateringCan.growCrop(itemStack, level, blockPos, this.wateringRange)) {
            if (!level.isClientSide()) {
                if (current_water_amount > 0) {
                    itemStack.causeUseVibration(useOnContext.getPlayer(), GameEvent.ITEM_INTERACT_FINISH);
                    itemStack.hurtAndBreak(1, (LivingEntity)player, useOnContext.getHand().asEquipmentSlot());
                    level.levelEvent(1505, blockPos, 15);
                    current_water_amount -= 1;
                    itemStack.set(ModComponents.CURRENT_WATER_AMOUNT, current_water_amount);
                }
            }
            return InteractionResult.SUCCESS;
        }

        // 接水：使用当前实例的waterAmountMax（子类专属最大水量）
        BlockHitResult blockHitResult = BucketItem.getPlayerPOVHitResult(level, player, this.content == Fluids.EMPTY ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE);
        if (blockHitResult.getType() == HitResult.Type.MISS) {
            return InteractionResult.PASS;
        }
        if (blockHitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos2 = blockHitResult.getBlockPos();
            Direction direction = blockHitResult.getDirection();
            BlockPos blockPos3 = blockPos2.relative(direction);
            if (!level.mayInteract(player, blockPos) || !player.mayUseItemAt(blockPos3, direction, itemStack)) {
                return InteractionResult.FAIL;
            }
            if (this.content == Fluids.EMPTY) {
                BlockState blockState = level.getBlockState(blockPos2);
                Block block = blockState.getBlock();
                FluidState fluidState = blockState.getFluidState();
                if (fluidState.is(FluidTags.WATER) && fluidState.isSource()){
                    //判断接到的液体是否为水
                    if (block instanceof BucketPickup) {
                        if (!level.isClientSide()) {
                            // 接水时重置为当前实例的最大水量
                            itemStack.set(ModComponents.CURRENT_WATER_AMOUNT, this.waterAmountMax);
                            itemStack.hurtAndBreak(1, (LivingEntity)player, useOnContext.getHand().asEquipmentSlot());
                            return InteractionResult.SUCCESS;

                        }
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    // 促进作物生长代码（保持不变，仅接收外部传入的range）
    public static boolean growCrop(ItemStack itemStack, Level level, BlockPos blockPos, int watering_range) {
        boolean hasGrownAnyCrop = false;
        int current_water_amount = itemStack.get(ModComponents.CURRENT_WATER_AMOUNT);

        for (int xOffset = -watering_range; xOffset <= watering_range; xOffset++) {
            for (int zOffset = -watering_range; zOffset <= watering_range; zOffset++) {
                if (current_water_amount <= 0) {
                    break;
                }

                BlockPos targetPos = blockPos.offset(xOffset, 0, zOffset);
                BlockState targetState = level.getBlockState(targetPos);
                Block targetBlock = targetState.getBlock();

                if (targetBlock instanceof BonemealableBlock bonemealableBlock) {
                    if (bonemealableBlock.isValidBonemealTarget(level, targetPos, targetState)) {
                        if (level instanceof ServerLevel serverLevel) {
                            if (current_water_amount > 0 && bonemealableBlock.isBonemealSuccess(serverLevel, serverLevel.random, targetPos, targetState)) {
                                bonemealableBlock.performBonemeal(serverLevel, serverLevel.random, targetPos, targetState);
                                current_water_amount -= 1;
                                itemStack.set(ModComponents.CURRENT_WATER_AMOUNT, current_water_amount);
                                hasGrownAnyCrop = true;
                            }
                        }
                    }
                }
            }
            if (current_water_amount <= 0) {
                break;
            }
        }
        return hasGrownAnyCrop;
    }

    // tooltip显示：显示当前水量/当前实例的最大水量
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay displayComponent, Consumer<Component> textConsumer, TooltipFlag type) {
        int current_water_amount = stack.get(ModComponents.CURRENT_WATER_AMOUNT);
        // 显示格式：当前水量/最大水量（子类专属最大值）
        textConsumer.accept(Component.translatable(
                "item.farming-irrigation-notes.watering_can.current_water_amount.info",
                current_water_amount, this.waterAmountMax
        ).withStyle(ChatFormatting.GOLD));
    }
}