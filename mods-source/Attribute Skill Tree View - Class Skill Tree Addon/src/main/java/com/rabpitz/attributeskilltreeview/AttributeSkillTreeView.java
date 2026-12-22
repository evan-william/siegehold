package com.rabpitz.attributeskilltreeview;

import com.rabpitz.attributeskilltreeview.client.AttributeViewClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

@Mod(AttributeSkillTreeView.MOD_ID)
public final class AttributeSkillTreeView {
    public static final String MOD_ID = "attributeskilltreeview";

    public AttributeSkillTreeView() {
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> AttributeViewClient::init);
    }
}
