scoreboard players add #BuildingMaintenance PVE_Timer 1
execute if score #BuildingMaintenance PVE_Timer matches 20.. run function rb:pve/buildings/maintenance
execute if score #BuildingMaintenance PVE_Timer matches 20.. run scoreboard players set #BuildingMaintenance PVE_Timer 0
execute as @e[tag=PVEArcherTower,tag=!PVERuntimeBuilding] at @s run function rb:pve/buildings/archer_tower_tick
execute as @e[tag=PVEMortar,tag=!PVERuntimeBuilding] at @s run function rb:pve/buildings/mortar_tick
execute as @e[tag=PVEMortarShell] at @s run function rb:pve/buildings/mortar_shell_tick
execute as @e[tag=PVEWizardTower,tag=!PVERuntimeBuilding] at @s run function rb:pve/buildings/wizard_tower_tick
execute as @e[tag=PVEHymnSpire,tag=!PVERuntimeBuilding] at @s run function rb:pve/buildings/hymn_spire_tick
execute as @e[tag=PVEXbow,tag=!PVERuntimeBuilding] at @s run function rb:pve/buildings/xbow_tick
execute as @e[tag=PVEXbowBolt] at @s run function rb:pve/buildings/xbow_bolt_tick
execute as @e[tag=PVECampHitbox,tag=!PVERuntimeBuilding] at @s run function rb:pve/buildings/camp_tick
execute as @e[tag=PVEBarricade] at @s run function rb:pve/buildings/barricade_tick
execute as @e[tag=PVEBombTrap,tag=!PVERuntimeTrap] at @s run function rb:pve/buildings/bomb_trap_tick
execute as @e[tag=PVEAirRepeller,tag=!PVERuntimeBuilding] at @s run function rb:pve/buildings/air_repeller_tick
execute as @e[tag=PVEItemCollector,tag=!PVERuntimeBuilding] at @s run function rb:pve/buildings/item_collector_tick
execute as @e[tag=PVEEmeraldGenerator,tag=!PVERuntimeBuilding,type=!armor_stand] at @s run function rb:pve/buildings/emerald_generator_migrate
execute as @e[tag=PVEEmeraldGenerator,tag=!PVERuntimeBuilding] at @s run function rb:pve/buildings/emerald_generator_tick
execute as @e[tag=PVEBattleStandard] at @s run function rb:pve/buildings/battle_standard_tick
