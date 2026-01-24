package net.waterrp11451.farmingirrigationnotes.items;

import net.minecraft.world.item.Item;
// 铁喷壶：最大水量7，浇水范围1（3×3）
public class IronWateringCan extends WateringCan{
    // 构造器：传入专属参数 + 物品属性
    public IronWateringCan(Item.Properties settings) {
        super(settings, 7, 1);
    }
}
