package com.rabpitz.classskilltree;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import com.rabpitz.classskilltree.registry.ModEntityTypes;
import com.rabpitz.classskilltree.registry.CombatSounds;
import com.rabpitz.classskilltree.data.CombatVisualOptions;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;

@Mod(ClassSkillTree.MOD_ID)
public class ClassSkillTree {
    public static final String MOD_ID = "classskilltree";

    public ClassSkillTree() {
        CombatAbilityCatalog.validate();
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntityTypes.ENTITY_TYPES.register(modBus);
        CombatSounds.EVENTS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT,CombatVisualOptions.SPEC);
        com.rabpitz.classskilltree.server.CreatureConfig.register();
        modBus.addListener(ModEntityTypes::registerAttributes);
        SkillTreeNetwork.register();
    }
}
