execute as @e[type=armor_stand,tag=PVEArcherTower_Item] at @s run function rb:pve/buildings/archer_tower_place
execute as @e[type=armor_stand,tag=PVEArcherTowerLv2_Item] at @s run function rb:pve/buildings/archer_tower_lvl2_place
execute as @e[type=armor_stand,tag=PVEArcherTowerLv3_Item] at @s run function rb:pve/buildings/archer_tower_lvl3_place
execute as @e[type=armor_stand,tag=PVEMortar_Item] at @s run function rb:pve/buildings/mortar_place
execute as @e[type=armor_stand,tag=PVEMortarLv2_Item] at @s run function rb:pve/buildings/mortar_lvl2_place
execute as @e[type=armor_stand,tag=PVEMortarLv3_Item] at @s run function rb:pve/buildings/mortar_lvl3_place
execute as @e[type=armor_stand,tag=PVEWizardTower_Item] at @s run function rb:pve/buildings/wizard_tower_place
execute as @e[type=armor_stand,tag=PVEWizardTowerLv2_Item] at @s run function rb:pve/buildings/wizard_tower_lvl2_place
execute as @e[type=armor_stand,tag=PVEWizardTowerLv3_Item] at @s run function rb:pve/buildings/wizard_tower_lvl3_place
execute as @e[type=armor_stand,tag=PVEHymnSpire_Item] at @s run function rb:pve/buildings/hymn_spire_place
execute as @e[type=armor_stand,tag=PVEHymnSpireLv2_Item] at @s run function rb:pve/buildings/hymn_spire_lvl2_place
execute as @e[type=armor_stand,tag=PVEHymnSpireLv3_Item] at @s run function rb:pve/buildings/hymn_spire_lvl3_place
execute as @e[type=armor_stand,tag=PVEGiantXbow_Item] at @s run function rb:pve/buildings/xbow_place
execute as @e[type=armor_stand,tag=PVEFireXbow_Item] at @s run function rb:pve/buildings/fire_xbow_place
execute as @e[type=armor_stand,tag=PVEIceXbow_Item] at @s run function rb:pve/buildings/ice_xbow_place
execute as @e[type=armor_stand,tag=PVEAirRepeller_Item] at @s run function rb:pve/buildings/air_repeller_place
execute as @e[type=armor_stand,tag=PVEItemCollector_Item] at @s run function rb:pve/buildings/item_collector_place
execute as @e[type=armor_stand,tag=PVEEmeraldGeneratorLv1_Item] at @s run function rb:pve/buildings/emerald_generator_lv1_place
execute as @e[type=armor_stand,tag=PVEEmeraldGeneratorLv2_Item] at @s run function rb:pve/buildings/emerald_generator_lv2_place
execute as @e[type=armor_stand,tag=PVEEmeraldGeneratorLv3_Item] at @s run function rb:pve/buildings/emerald_generator_lv3_place

execute as @e[type=armor_stand,tag=PVEBattleStandardResistance_Item] at @s run function rb:pve/buildings/battle_standard_resistance_place
execute as @e[type=armor_stand,tag=PVEBattleStandardSpeed_Item] at @s run function rb:pve/buildings/battle_standard_speed_place
execute as @e[type=armor_stand,tag=PVEBattleStandardRegen_Item] at @s run function rb:pve/buildings/battle_standard_regen_place

execute as @e[tag=PVEAirRepellerCore] at @s unless entity @e[tag=PVEAirRepellerAnchor,distance=..8,limit=1] run kill @s
execute as @e[tag=PVEWizardTowerAnchor] at @s unless entity @e[tag=PVEWizardTower,distance=..8,limit=1] run function rb:pve/buildings/wizard_tower_destroy
execute as @e[tag=PVEHymnSpireAnchor] at @s unless entity @e[tag=PVEHymnSpire,distance=..8,limit=1] run function rb:pve/buildings/hymn_spire_destroy
execute as @e[tag=PVECampAnchor] at @s unless entity @e[tag=PVECampHitbox,distance=..3,limit=1] run function rb:pve/buildings/camp_destroy
execute as @e[tag=PVEArcherTowerAnchor] at @s unless entity @e[tag=PVEArcherTower,distance=..8,limit=1] run function rb:pve/buildings/archer_tower_destroy
execute as @e[tag=PVEMortarAnchor] at @s unless entity @e[tag=PVEMortar,distance=..8,limit=1] run function rb:pve/buildings/mortar_destroy
execute as @e[tag=PVEXbowAnchor] at @s unless entity @e[tag=PVEXbow,distance=..10,limit=1] run function rb:pve/buildings/xbow_destroy
execute as @e[tag=PVEBarricadeAnchor] at @s unless entity @e[tag=PVEBarricade,distance=..3,limit=1] run function rb:pve/buildings/barricade_destroy
execute as @e[tag=PVEAirRepellerAnchor] at @s unless entity @e[tag=PVEAirRepeller,distance=..7,limit=1] run function rb:pve/buildings/air_repeller_destroy
execute as @e[tag=PVEItemCollectorAnchor] at @s unless entity @e[tag=PVEItemCollector,distance=..7,limit=1] run function rb:pve/buildings/item_collector_destroy
execute as @e[tag=PVEEmeraldGeneratorAnchor] at @s unless entity @e[tag=PVEEmeraldGenerator,distance=..7,limit=1] run function rb:pve/buildings/emerald_generator_destroy
execute as @e[tag=PVEBattleStandardAnchor] at @s unless entity @e[tag=PVEBattleStandard,distance=..7,limit=1] run function rb:pve/buildings/battle_standard_destroy
execute as @e[tag=PVEGatewrightWorkshopAnchor] at @s unless entity @e[tag=PVEGatewrightWorkshop,distance=..7,limit=1] run function rb:pve/buildings/gatewright_destroy
execute as @e[tag=PVESiegeObservatoryAnchor] at @s unless entity @e[tag=PVESiegeObservatory,distance=..7,limit=1] run function rb:pve/buildings/siege_observatory_destroy
execute as @e[tag=PVEArcaneBatteryAnchor] at @s unless entity @e[tag=PVEArcaneBattery,distance=..7,limit=1] run function rb:pve/buildings/arcane_battery_destroy
execute as @e[tag=PVEFieldHospitalAnchor] at @s unless entity @e[tag=PVEFieldHospital,distance=..7,limit=1] run function rb:pve/buildings/field_hospital_destroy
