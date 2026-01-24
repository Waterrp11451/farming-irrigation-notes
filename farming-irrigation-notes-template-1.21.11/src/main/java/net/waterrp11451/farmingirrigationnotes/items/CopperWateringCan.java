package net.waterrp11451.farmingirrigationnotes.items;


import net.minecraft.world.item.Item;

// 铜喷壶：最大水量20，浇水范围1（3×3）
public class CopperWateringCan extends WateringCan {
    // 构造器：传入专属参数 + 物品属性
    public CopperWateringCan(Item.Properties settings) {
        super(settings, 5, 1); // waterAmountMax=20, wateringRange=1
    }
}