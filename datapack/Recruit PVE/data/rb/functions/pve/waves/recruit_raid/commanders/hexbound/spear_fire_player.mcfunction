execute at @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,sort=nearest,limit=1] facing entity @s eyes run function rb:pve/waves/recruit_raid/commanders/hexbound/lockon_purple
execute at @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,sort=nearest,limit=1] facing entity @s eyes run playsound minecraft:item.trident.throw master @a ~ ~ ~ 12 0.75 0.85
execute at @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander,sort=nearest,limit=1] facing entity @s eyes run summon cataclysm:lightning_spear ^ ^1.7 ^2 {Tags:["PVEHexboundLightningSpear"],NoGravity:1b,Silent:1b}
