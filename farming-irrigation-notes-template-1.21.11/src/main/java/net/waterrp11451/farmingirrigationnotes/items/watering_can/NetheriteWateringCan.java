package net.waterrp11451.farmingirrigationnotes.items.watering_can;

import net.minecraft.world.item.Item;
import net.waterrp11451.farmingirrigationnotes.items.WateringCan;

// 下界合金喷壶：最大水量20，浇水范围3（7×7）
public class NetheriteWateringCan extends WateringCan {
    // 构造器：传入专属参数 + 物品属性
    public NetheriteWateringCan(Item.Properties settings) {
        super(settings, 20, 3); // waterAmountMax=20, wateringRange=1
    }
}