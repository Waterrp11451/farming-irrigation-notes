package net.waterrp11451.farmingirrigationnotes;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;

public class ModComponents {
    protected static void initialize() {
        FarmingIrrigationNotes.LOGGER.info("Registering {} components", FarmingIrrigationNotes.MOD_ID);
        // Technically this method can stay empty, but some developers like to notify
        // the console, that certain parts of the mod have been successfully initialized
    }
    public static final DataComponentType<Integer> CURRENT_WATER_AMOUNT = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(FarmingIrrigationNotes.MOD_ID, "current_water_amount"),
            DataComponentType.<Integer>builder().persistent(Codec.INT).build()
    );
}
