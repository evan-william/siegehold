function rb:pve/waves/recruit_raid/select_spawn_abc
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit ~ ~ ~ {Tags:["PVEEnemy","PVEHexboundArchon","PVERecruitEnemy","PVESiege","PVERare","PVERanged"],CustomName:'{"text":"Hexbound Archon","color":"dark_purple","bold":true}',CustomNameVisible:1b,Team:"Attacker",PersistenceRequired:1b,CanPickUpLoot:0b,Health:104f,HandItems:[{id:"traveloptics:wand_of_final_light",Count:1b,tag:{Enchantments:[{id:"minecraft:unbreaking",lvl:3s}]}},{}],ArmorItems:[{id:"traveloptics:cursed_wraithguard_boots",Count:1b,tag:{Enchantments:[{id:"minecraft:protection",lvl:2s}]}},{id:"cataclysm_spellbooks:abyssal_warlock_leggings",Count:1b,tag:{Enchantments:[{id:"minecraft:protection",lvl:2s}]}},{id:"traveloptics:abyssal_hide_armor_robe",Count:1b,tag:{Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"cataclysm_spellbooks:abyssal_warlock_mask",Count:1b,tag:{Enchantments:[{id:"minecraft:protection",lvl:2s}]}}],Attributes:[{Name:"generic.max_health",Base:104d},{Name:"generic.attack_damage",Base:7d},{Name:"generic.movement_speed",Base:0.25d},{Name:"generic.knockback_resistance",Base:0.38d},{Name:"generic.follow_range",Base:128d},{Name:"irons_spellbooks:max_mana",Base:2400d},{Name:"irons_spellbooks:spell_power",Base:1.52d},{Name:"irons_spellbooks:ender_spell_power",Base:1.42d}]}
function rb:pve/waves/recruit_raid/restore_spawn_c
scoreboard players set #HexboundScatterCD PVE 0
scoreboard players set #HexboundSpearCD PVE 0
scoreboard players set #HexboundCoralCD PVE 0
scoreboard players set #HexboundPhantomCD PVE 0
scoreboard players set #HexboundMindCD PVE 0
scoreboard players set #HexboundMindActive PVE 0
scoreboard players set #HexboundMindStep PVE 0
scoreboard players set #HexboundCoralWave PVE 0
scoreboard players set #HexboundPhantomStep PVE 0
scoreboard players set #HexboundSkillLock PVE 80
scoreboard players set #HexboundNextSkill PVE 1
scoreboard players set #HexboundSequenceLock PVE 0
tellraw @a [{"text":"[Hexbound Archon] ","color":"dark_purple","bold":true},{"text":"Circle the crown with violet fire. Let their own hands answer us.","color":"light_purple"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.hexbound.spawn_01 master @s ~ ~ ~ 10000 1
playsound minecraft:block.end_portal.spawn master @a ~ ~ ~ 10000 0.5 0.75
execute at @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,sort=nearest,limit=1] run particle minecraft:dragon_breath ~ ~1.5 ~ 2 1 2 0.08 120 force @a
schedule function rb:pve/waves/recruit_raid/commanders/hexbound/sequence_tick 80t replace
