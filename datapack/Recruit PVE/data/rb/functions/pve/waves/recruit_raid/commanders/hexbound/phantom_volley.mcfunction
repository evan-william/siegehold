execute if score #HexboundPhantomStep PVE matches 1.. at @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,limit=1] run particle minecraft:sonic_boom ~ ~1.6 ~ 0.25 0.25 0.25 0.02 2 force @a
execute if score #HexboundPhantomStep PVE matches 1.. as @a at @s run function rb:pve/waves/recruit_raid/commanders/hexbound/phantom_fire_player
execute if score #HexboundPhantomStep PVE matches 1.. run scoreboard players remove #HexboundPhantomStep PVE 1
execute if score #HexboundPhantomStep PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/hexbound/phantom_volley 5t replace
