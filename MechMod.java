package com.example.mechmod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(MechMod.MODID)
public class MechMod {
    public static final String MODID = "mechmod";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final RegistryObject<EntityType<MechEntity>> MECH = ENTITIES.register("mech",
            () -> EntityType.Builder.of(MechEntity::new, MobCategory.MISC)
                    .sized(3.0F, 10.0F)
                    .clientTrackingRange(10)
                    .build("mech"));

    public static final RegistryObject<Item> MECH_ITEM = ITEMS.register("mech",
            () -> new MechItem(new Item.Properties().stacksTo(1)));

    public static final SimpleChannel NETWORK = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MODID, "main"), () -> "1", "1"::equals, "1"::equals);

    public MechMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::creativeTab);
        NETWORK.registerMessage(0, PunchPacket.class,
                PunchPacket::encode, PunchPacket::decode, PunchPacket::handle);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(MECH.get(), MechEntity.createAttributes().build());
    }

    private void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(MECH_ITEM);
        }
    }
}
