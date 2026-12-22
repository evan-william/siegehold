package com.rabpitz.classskilltree.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Pseudo
@Mixin(targets = "com.talhanation.recruits.util.DelayedExecutor", remap = false)
public abstract class RecruitDelayedExecutorMixin {
    @Redirect(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Ljava/util/concurrent/Executors;newSingleThreadScheduledExecutor()Ljava/util/concurrent/ScheduledExecutorService;"), remap = false)
    private static ScheduledExecutorService classskilltree$makeRecruitSchedulerDaemon() {
        var factory = Executors.defaultThreadFactory();
        return Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = factory.newThread(task);
            thread.setName("Recruits-Delayed-" + thread.getName());
            thread.setDaemon(true);
            return thread;
        });
    }
}
