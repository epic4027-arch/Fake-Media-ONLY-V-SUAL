package com.yajobs.mediarank.mixin;

import com.yajobs.mediarank.MediaRankMod;
import com.yajobs.mediarank.MediaRankState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class GameMenuScreenMixin extends Screen {
    protected GameMenuScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "initWidgets", at = @At("TAIL"))
    private void mediarank$addToggleButton(CallbackInfo ci) {
        this.addDrawableChild(ButtonWidget.builder(getMediaButtonText(), button -> {
            MediaRankState.toggle();
            button.setMessage(getMediaButtonText());
            MediaRankMod.syncCurrentState(MinecraftClient.getInstance());
        }).dimensions(10, 10, 140, 20).build());
    }

    private Text getMediaButtonText() {
        return Text.literal("Media Rank: " + (MediaRankState.isMediaRankEnabled() ? "ON" : "OFF"));
    }
}
