package net.waterrp11451.farmingirrigationnotes.items;

import net.minecraft.advancements.criterion.ItemDurabilityTrigger;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

// 镰刀基类：抽象化，子类仅需指定收集半径和耐久
public abstract class ReapHook extends Item {
    // 核心成员变量：收割半径
    protected final int harvestRadius;

    // 构造器：传入收割半径、物品属性
    public ReapHook(int harvestRadius, Item.Properties properties) {
        super(properties);
        this.harvestRadius = harvestRadius;
    }

    // 右键交互方法
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos clickPos = context.getClickedPos();
        ItemStack itemStack = context.getItemInHand();

        if (level.isClientSide() || player == null) {
            return InteractionResult.SUCCESS;
        }

        boolean hasHarvestedAny = harvestCropsInRange((ServerLevel) level, player, itemStack);

        // 收割成功时消耗耐久
        if (hasHarvestedAny) {

                itemStack.hurtAndBreak(1, (LivingEntity)player, context.getHand().asEquipmentSlot());
            // 播放收割音效（原版作物破坏音效）
            level.playSound(null, clickPos, SoundEvents.CROP_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
            // 触发游戏事件
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, clickPos);
        }

        return hasHarvestedAny ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    private boolean harvestCropsInRange(ServerLevel level, Player player, ItemStack itemStack) {
        boolean hasHarvested = false;

        // 获取玩家的朝向和起始位置（玩家脚下+1格，避免收割自己脚下的作物）
        Vec3 playerEyePos = player.getEyePosition(1.0F); // 玩家眼睛位置（仅保留，可用于扩展射线检测）
        Direction playerFacing = player.getDirection(); // 玩家正前方朝向（北/南/东/西）
        BlockPos startPos = player.blockPosition().above(1); // 玩家站立位置上方1格（范围起始点）

        // 遍历玩家前方 harvestRadius × harvestRadius 的正方形区域
        // 外层：向正前方推进的距离（0 ~ harvestRadius-1）
        for (int forward = 0; forward < harvestRadius; forward++) {
            // 内层：左右偏移（-harvestRadius/2 ~ +harvestRadius/2，保证正方形居中）
            for (int offset = -(harvestRadius / 2); offset <= (harvestRadius / 2); offset++) {
                BlockPos targetPos = switch (playerFacing) {
                    case NORTH -> // 朝北：前方=Z轴负方向，左右=X轴（东/西）
                            startPos.north(forward).east(offset);
                    case SOUTH -> // 朝南：前方=Z轴正方向，左右=X轴（东/西）
                            startPos.south(forward).east(offset);
                    case EAST -> // 朝东：前方=X轴正方向，左右=Z轴（北/南）
                            startPos.east(forward).north(offset);
                    case WEST -> // 朝西：前方=X轴负方向，左右=Z轴（北/南）
                            startPos.west(forward).north(offset);
                    default -> // 其他朝向（上下）：默认朝北处理
                            startPos.north(forward).east(offset);
                };
                // 根据玩家朝向，计算左右偏移的坐标

                // 3. 判定并收割成熟作物
                BlockState targetState = level.getBlockState(targetPos);
                Block targetBlock = targetState.getBlock();
                if (targetBlock instanceof CropBlock cropBlock) {
                    if (cropBlock.isMaxAge(targetState)) {
                        // 掉落作物产物
                        Block.dropResources(targetState, level, targetPos, null, player, itemStack);
                        // 补种：在原位置放置初始阶段的作物
                        level.setBlock(targetPos, cropBlock.getStateForAge(0), 11);
                        // 标记收割成功
                        hasHarvested = true;
                    }
                }
            }
        }

        return hasHarvested;
    }

    // Tooltip显示：收割半径+耐久
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay displayComponent, Consumer<Component> textConsumer, TooltipFlag type) {
        // 显示收割半径
        textConsumer.accept(Component.translatable(
                "item.farming-irrigation-notes.reaphook.harvest_radius",
                this.harvestRadius
        ).withStyle(ChatFormatting.GREEN));
        // 显示耐久（原版工具样式）
        textConsumer.accept(Component.translatable(
                "item.farming-irrigation-notes.reaphook.durability",
                stack.getMaxDamage() - stack.getDamageValue(),
                stack.getMaxDamage()
        ).withStyle(ChatFormatting.GRAY));
    }
}