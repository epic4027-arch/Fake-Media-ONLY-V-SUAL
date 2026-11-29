package com.yajobs.mediarank.mixin;

import com.yajobs.mediarank.MediaRankMod;
import com.yajobs.mediarank.MediaRankState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {

    @Inject(
            method = "renderLatencyIcon",
            at = @At("HEAD")
    )
    private void mediarank$renderMediaBadge(
            DrawContext context,
            int width,
            int x,
            int y,
            PlayerListEntry entry,
            CallbackInfo ci
    ) {
        if (entry == null || entry.getProfile() == null) return;
        UUID targetUuid = entry.getProfile().getId();
        UUID selfUuid = MinecraftClient.getInstance().player != null
                ? MinecraftClient.getInstance().player.getUuid()
                : null;

        if (MediaRankState.hasMediaRank(targetUuid, selfUuid)) {
            int iconSize = 9;
            int iconX = x + width - 22;
            context.drawTexture(
                    MediaRankMod.MEDIA_ICON,
                    iconX,
                    y,
                    0.0F,
                    0.0F,
                    iconSize,
                    iconSize,
                    iconSize,
                    iconSize
            );
        }
    }
}
