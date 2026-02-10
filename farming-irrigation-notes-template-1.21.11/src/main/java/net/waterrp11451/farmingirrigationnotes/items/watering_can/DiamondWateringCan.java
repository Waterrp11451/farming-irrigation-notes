package net.waterrp11451.farmingirrigationnotes.items.watering_can;

import net.minecraft.world.item.Item;
import net.waterrp11451.farmingirrigationnotes.items.WateringCan;

// 钻石喷壶：最大水量10，浇水范围2（5×5）
public class DiamondWateringCan extends WateringCan {
    // 构造器：传入专属参数 + 物品属性
    public DiamondWateringCan(Item.Properties settings) {
        super(settings, 10, 2);
    }
}

