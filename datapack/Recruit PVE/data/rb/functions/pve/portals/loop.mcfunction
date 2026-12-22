scoreboard players remove @e[tag=PVEPortalCooldown] PVE_PortalCD 1
tag @e[tag=PVEPortalCooldown,scores={PVE_PortalCD=..0}] remove PVEPortalCooldown
execute at @e[type=armor_stand,tag=PVEPortalAStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalAEnd] run function rb:pve/portals/use_a
execute at @e[type=armor_stand,tag=PVEPortalBStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalBEnd] run function rb:pve/portals/use_b
execute at @e[type=armor_stand,tag=PVEPortalCStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalCEnd] run function rb:pve/portals/use_c
execute at @e[type=armor_stand,tag=PVEPortalDStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalDEnd] run function rb:pve/portals/use_d
execute at @e[type=armor_stand,tag=PVEPortalEStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalEEnd] run function rb:pve/portals/use_e
execute at @e[type=armor_stand,tag=PVEPortalFStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalFEnd] run function rb:pve/portals/use_f
execute at @e[type=armor_stand,tag=PVEPortalGStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalGEnd] run function rb:pve/portals/use_g
execute at @e[type=armor_stand,tag=PVEPortalHStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalHEnd] run function rb:pve/portals/use_h
execute at @e[type=armor_stand,tag=PVEPortalIStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalIEnd] run function rb:pve/portals/use_i
execute at @e[type=armor_stand,tag=PVEPortalJStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalJEnd] run function rb:pve/portals/use_j
execute at @e[type=armor_stand,tag=PVEPortalKStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalKEnd] run function rb:pve/portals/use_k
execute at @e[type=armor_stand,tag=PVEPortalLStart] as @e[tag=PVEEnemy,tag=!PVEPortalCooldown,distance=..4] if entity @e[type=armor_stand,tag=PVEPortalLEnd] run function rb:pve/portals/use_l
