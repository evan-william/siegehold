scoreboard players operation #HexboundGuaranteeLeft PVE = #RecruitRaidCap PVE
scoreboard players operation #HexboundGuaranteeLeft PVE /= #Two PVE
execute if score #RecruitRaidCap PVE matches 7.. run scoreboard players set #HexboundGuaranteeLeft PVE 7
execute if score #HexboundGuaranteeLeft PVE matches ..0 run scoreboard players set #HexboundGuaranteeLeft PVE 1
execute unless score #RecruitRaidCount PVE matches 1.. run scoreboard players set #HexboundGuaranteeLeft PVE 0
scoreboard players set #HexboundGuaranteeVariant RNG 1
execute if predicate rb:chance_50 run scoreboard players set #HexboundGuaranteeVariant RNG 2
execute if score #HexboundGuaranteeVariant RNG matches 1 run function rb:pve/waves/recruit_raid/hexbound/guarantee_variant_a
execute if score #HexboundGuaranteeVariant RNG matches 2 run function rb:pve/waves/recruit_raid/hexbound/guarantee_variant_b
