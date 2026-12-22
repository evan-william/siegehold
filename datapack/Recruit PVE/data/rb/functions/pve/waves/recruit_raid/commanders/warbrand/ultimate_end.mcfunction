kill @e[type=irons_spellbooks:earthquake_aoe,tag=PVEWarbrandQuake]
kill @e[type=arrow,tag=PVEWarbrandQuakeArrow]
kill @e[type=armor_stand,tag=PVEWarbrandQuakeZone]
scoreboard players set #WarbrandUltActive PVE 0
playsound minecraft:block.beacon.deactivate master @a ~ ~ ~ 10000 0.75
