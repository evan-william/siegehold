execute at @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,sort=nearest,limit=1] facing entity @s eyes run function rb:pve/waves/recruit_raid/commanders/hexbound/lockon_purple
execute at @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,sort=nearest,limit=1] facing entity @s eyes run playsound minecraft:entity.shulker.shoot master @a ~ ~ ~ 12 0.75 0.8
execute at @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,sort=nearest,limit=1] facing entity @s eyes run summon cataclysm:void_scatter_arrow ^ ^1.4 ^2 {Tags:["PVEHexboundScatterShot"],NoGravity:1b,Silent:1b}
