package com.rabpitz.classskilltree.registry;

import com.rabpitz.classskilltree.ClassSkillTree;
import com.rabpitz.classskilltree.server.entity.MirrorSelfEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ClassSkillTree.MOD_ID);

    public static final RegistryObject<EntityType<MirrorSelfEntity>> MIRROR_SELF = ENTITY_TYPES.register("mirror_self",
            () -> EntityType.Builder.of(MirrorSelfEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build(ClassSkillTree.MOD_ID + ":mirror_self"));

    private ModEntityTypes() {}

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(MIRROR_SELF.get(), MirrorSelfEntity.createAttributes().build());
    }
}
