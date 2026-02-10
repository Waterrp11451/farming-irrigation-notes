package net.waterrp11451.farmingirrigationnotes.items.watering_can;


import net.minecraft.world.item.Item;
import net.waterrp11451.farmingirrigationnotes.items.WateringCan;

// 铜喷壶：最大水量5，浇水范围1（3×3）
public class CopperWateringCan extends WateringCan {
    // 构造器：传入专属参数 + 物品属性
    public CopperWateringCan(Item.Properties settings) {
        super(settings, 5, 1); // waterAmountMax=20, wateringRange=1
    }
}