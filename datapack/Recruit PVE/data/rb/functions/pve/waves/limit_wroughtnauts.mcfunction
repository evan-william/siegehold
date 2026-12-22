# Ferrous Wroughtnaut is a heavy/boss-style threat; keep no more than three alive at once.
tag @e[type=mowziesmobs:ferrous_wroughtnaut,tag=PVEEnemy] remove PVEWroughtKeep
tag @e[type=mowziesmobs:ferrous_wroughtnaut,tag=PVEEnemy,sort=random,limit=3] add PVEWroughtKeep
kill @e[type=mowziesmobs:ferrous_wroughtnaut,tag=PVEEnemy,tag=!PVEWroughtKeep]
tag @e[type=mowziesmobs:ferrous_wroughtnaut,tag=PVEEnemy] remove PVEWroughtKeep
