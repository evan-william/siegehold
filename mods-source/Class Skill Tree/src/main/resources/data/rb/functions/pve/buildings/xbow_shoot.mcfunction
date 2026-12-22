scoreboard players set @s Cooldown 0
playsound minecraft:item.crossbow.shoot master @a[distance=..70] ~ ~ ~ 1.7 1.25
execute unless entity @s[tag=PVEXbowFire] unless entity @s[tag=PVEXbowIce] at @e[tag=PVEXbowVisual,distance=..10,limit=1,sort=nearest] facing entity @e[tag=PVEXbowTarget,distance=..58,limit=1,sort=nearest] eyes run summon minecraft:arrow ^ ^0.2 ^1.6 {Tags:["PVEXbowBolt"],pickup:0b,damage:9.0d,crit:1b,NoGravity:1b}
execute if entity @s[tag=PVEXbowFire] at @e[tag=PVEXbowVisual,distance=..10,limit=1,sort=nearest] facing entity @e[tag=PVEXbowTarget,distance=..58,limit=1,sort=nearest] eyes run summon archers_paradox:blaze_arrow ^ ^0.2 ^1.6 {Tags:["PVEXbowBolt","PVEXbowFireBolt"],pickup:0b,damage:12.0d,crit:1b,NoGravity:1b}
execute if entity @s[tag=PVEXbowIce] at @e[tag=PVEXbowVisual,distance=..10,limit=1,sort=nearest] facing entity @e[tag=PVEXbowTarget,distance=..58,limit=1,sort=nearest] eyes run summon archers_paradox:frost_arrow ^ ^0.2 ^1.6 {Tags:["PVEXbowBolt","PVEXbowIceBolt"],pickup:0b,damage:12.0d,crit:1b,NoGravity:1b}
execute at @e[tag=PVEXbowTarget,distance=..51,limit=1,sort=nearest] run particle minecraft:crit ~ ~1 ~ 0.35 0.35 0.35 0.08 18 normal
