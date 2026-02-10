package net.waterrp11451.farmingirrigationnotes;


import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.waterrp11451.farmingirrigationnotes.items.reaphook.*;
import net.waterrp11451.farmingirrigationnotes.items.watering_can.*;

import java.util.function.Function;

public class ModItems {
    //注册物品
    public static <GenericItem extends Item> GenericItem register(String name, Function<Item.Properties, GenericItem> itemFactory, Item.Properties settings) {
        // Create the item key.
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(FarmingIrrigationNotes.MOD_ID, name));

        // Create the item instance.
        GenericItem item = itemFactory.apply(settings.setId(itemKey));

        // Register the item.
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }
    //注册创造模式物品栏
    public static final ResourceKey<CreativeModeTab> CUSTOM_CREATIVE_TAB_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.fromNamespaceAndPath(FarmingIrrigationNotes.MOD_ID, "creative_tab"));
    public static final CreativeModeTab CUSTOM_CREATIVE_TAB = FabricItemGroup.builder()
            .icon(() -> new ItemStack(ModItems.COPPER_WATERING_CAN))
            .title(Component.translatable("itemGroup.farming-irrigation-notes"))
            .displayItems((params, output) -> {
               output.accept(ModItems.COPPER_WATERING_CAN);
               output.accept(ModItems.IRON_WATERING_CAN);
               output.accept(ModItems.DIAMOND_WATERING_CAN);
               output.accept(ModItems.NETHERITE_WATERING_CAN);
               output.accept(ModItems.GOLDEN_WATERING_CAN);
               output.accept(ModItems.IRON_REAPHOOK);
               output.accept(ModItems.COPPER_REAPHOOK);
               output.accept(ModItems.DIAMOND_REAPHOOK);
               output.accept(ModItems.NETHERITE_REAPHOOK);
               output.accept(ModItems.GOLDEN_REAPHOOK);



            })
            .build();
    //注册所有物品
    public static final Item COPPER_WATERING_CAN = register("copper_watering_can", CopperWateringCan::new, new Item.Properties().durability(190).enchantable(1).component(ModComponents.CURRENT_WATER_AMOUNT, 0));
    public static final Item IRON_WATERING_CAN = register("iron_watering_can", IronWateringCan::new, new Item.Properties().durability(250).enchantable(1).component(ModComponents.CURRENT_WATER_AMOUNT, 0));
    public static final Item DIAMOND_WATERING_CAN = register("diamond_watering_can", DiamondWateringCan::new, new Item.Properties().durability(1561).enchantable(1).component(ModComponents.CURRENT_WATER_AMOUNT, 0));
    public static final Item NETHERITE_WATERING_CAN = register("netherite_watering_can", NetheriteWateringCan::new, new Item.Properties().durability(2031).enchantable(1).component(ModComponents.CURRENT_WATER_AMOUNT, 0));
    public static final Item GOLDEN_WATERING_CAN = register("golden_watering_can", GoldenWateringCan::new, new Item.Properties().durability(32).enchantable(1).component(ModComponents.CURRENT_WATER_AMOUNT, 0));
    public static final Item IRON_REAPHOOK = register("iron_reaphook", IronReapHook::new,new Item.Properties().durability(250).enchantable(1));
    public static final Item COPPER_REAPHOOK = register("copper_reaphook", CopperReapHook::new,new Item.Properties().durability(190).enchantable(1));
    public static final Item DIAMOND_REAPHOOK = register("diamond_reaphook", DiamondReapHook::new,new Item.Properties().durability(1561).enchantable(1));
    public static final Item NETHERITE_REAPHOOK = register("netherite_reaphook", NetheriteReapHook::new,new Item.Properties().durability(2031).enchantable(1));
    public static final Item GOLDEN_REAPHOOK = register("golden_reaphook", GoldenReapHook::new,new Item.Properties().durability(32).enchantable(1));
    public static void initialize() {
        // Get the event for modifying entries in the ingredients group.
        // And register an event handler that adds our suspicious item to the ingredients group.
//        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
//                .register((itemGroup) -> itemGroup.accept(ModItems.WATERING_CAN));
        // Register the group.
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CUSTOM_CREATIVE_TAB_KEY, CUSTOM_CREATIVE_TAB);
    }


}