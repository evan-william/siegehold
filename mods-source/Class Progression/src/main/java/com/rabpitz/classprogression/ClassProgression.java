package com.rabpitz.classprogression;

import com.rabpitz.classprogression.network.ClassProgressionNetwork;
import net.minecraftforge.fml.common.Mod;

@Mod(ClassProgression.MOD_ID)
public class ClassProgression {
    public static final String MOD_ID = "classprogression";

    public ClassProgression() {
        ClassProgressionNetwork.register();
    }
}
