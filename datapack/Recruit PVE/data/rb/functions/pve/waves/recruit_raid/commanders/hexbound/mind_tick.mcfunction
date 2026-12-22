execute unless score #HexboundMindActive PVE matches 1 run function rb:pve/waves/recruit_raid/commanders/hexbound/mind_end
execute unless entity @a[tag=PVEHexboundMindTarget] run function rb:pve/waves/recruit_raid/commanders/hexbound/mind_end
execute at @a[tag=PVEHexboundMindTarget,limit=1] unless entity @e[tag=PVEHexboundMindFocus,distance=..64,limit=1] run tag @a[team=Defender,tag=!PVEHexboundMindTarget,distance=..56,sort=nearest,limit=1] add PVEHexboundMindFocus
execute at @a[tag=PVEHexboundMindTarget,limit=1] unless entity @e[tag=PVEHexboundMindFocus,distance=..64,limit=1] run tag @e[team=Defender,tag=!PVEHexboundMindTarget,distance=..56,sort=nearest,limit=1] add PVEHexboundMindFocus
scoreboard players remove #HexboundMindStep PVE 1
execute as @a[tag=PVEHexboundMindTarget] at @s if entity @e[tag=PVEHexboundMindFocus,distance=..64,limit=1] facing entity @e[tag=PVEHexboundMindFocus,distance=..64,limit=1,sort=nearest] eyes run tp @s ~ ~ ~ ~ ~
execute as @a[tag=PVEHexboundMindTarget] at @s if entity @e[tag=PVEHexboundMindFocus,distance=3..64,limit=1] facing entity @e[tag=PVEHexboundMindFocus,distance=..64,limit=1,sort=nearest] eyes run tp @s ^ ^ ^1.05
execute as @a[tag=PVEHexboundMindTarget] at @s unless entity @e[tag=PVEHexboundMindFocus,distance=..64,limit=1] if entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,limit=1,sort=nearest] run tp @s ~ ~ ~ facing entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,limit=1,sort=nearest] eyes
effect give @a[tag=PVEHexboundMindTarget] minecraft:slowness 1 1 true
effect give @a[tag=PVEHexboundMindTarget] minecraft:nausea 1 0 true
execute as @a[tag=PVEHexboundMindTarget] at @s run particle minecraft:reverse_portal ~ ~1 ~ 0.75 0.7 0.75 0.08 50 force @a
execute as @a[tag=PVEHexboundMindTarget] at @s run particle minecraft:witch ~ ~1 ~ 0.55 0.4 0.55 0.04 24 force @a
function rb:pve/waves/recruit_raid/commanders/hexbound/mind_title_pulse
execute as @a[tag=PVEHexboundMindTarget] at @s if entity @e[tag=PVEHexboundMindFocus,distance=..3.4,limit=1] run playsound minecraft:entity.player.attack.sweep master @a ~ ~ ~ 8 0.8 0.75
execute as @a[tag=PVEHexboundMindTarget] at @s run damage @e[tag=PVEHexboundMindFocus,distance=..3.4,limit=1,sort=nearest] 2 minecraft:magic
execute if score #HexboundMindStep PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/hexbound/mind_tick 10t replace
execute if score #HexboundMindStep PVE matches ..0 run function rb:pve/waves/recruit_raid/commanders/hexbound/mind_end
