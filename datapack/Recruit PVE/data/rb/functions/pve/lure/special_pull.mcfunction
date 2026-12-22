# Direct steering for blaze/enderman-style mobs that ignore or suffer from snowball lure.
execute if entity @s[tag=PVESideEnemy,tag=!PVESideGateReached] if entity @e[tag=PVESideGateLure] unless entity @e[tag=PVESideGateLure,distance=..5] facing entity @e[tag=PVESideGateLure,sort=nearest,limit=1] feet run tp @s ^ ^ ^0.35
execute if entity @s[tag=PVESideEnemy,tag=PVESideGateReached] unless entity @e[tag=PVESideGate] if entity @e[tag=PVEKing] facing entity @e[tag=PVEKing,sort=nearest,limit=1] feet run tp @s ^ ^ ^0.35
execute if entity @s[tag=PVESideEnemy,tag=PVESideGateReached] unless entity @e[tag=PVESideGateLure] if entity @e[tag=PVEKing] facing entity @e[tag=PVEKing,sort=nearest,limit=1] feet run tp @s ^ ^ ^0.35
execute unless entity @s[tag=PVESideEnemy] unless score #GateBreached PVE matches 1.. unless entity @s[tag=PVEFlankerExtraEnemy] if entity @e[tag=PVEGateLure,limit=1] unless entity @e[tag=PVEGateLure,distance=..12,limit=1] facing entity @e[tag=PVEGateLure,sort=nearest,limit=1] feet run tp @s ^ ^ ^0.35
execute unless entity @s[tag=PVESideEnemy] if score #GateBreached PVE matches 1.. unless entity @s[tag=PVEFlankerExtraEnemy] unless entity @s[tag=PVEMainGateRelayed] if entity @e[tag=PVEGateLure,limit=1] unless entity @e[tag=PVEGateLure,distance=..12,limit=1] facing entity @e[tag=PVEGateLure,sort=nearest,limit=1] feet run tp @s ^ ^ ^0.35
execute unless entity @s[tag=PVESideEnemy] if entity @s[tag=PVEMainGateRelayed] if entity @e[tag=PVEKing] facing entity @e[tag=PVEKing,sort=nearest,limit=1] feet run tp @s ^ ^ ^0.35
execute unless entity @s[tag=PVESideEnemy] if entity @s[tag=PVEFlankerExtraEnemy] if entity @e[tag=PVEKing] facing entity @e[tag=PVEKing,sort=nearest,limit=1] feet run tp @s ^ ^ ^0.35
data merge entity @s {Fire:0s}
tag @s add PVESpecialDirectLure
tag @s add PVELured
