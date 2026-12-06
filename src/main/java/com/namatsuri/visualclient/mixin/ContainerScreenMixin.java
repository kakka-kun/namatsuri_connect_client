package com.namatsuri.visualclient.mixin;

import com.namatsuri.visualclient.visual.CyberChestUiHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 対象イベントチェストUIの背景をサイバーデザインに置き換える Mixin。
 */
@Mixin(ContainerScreen.class)
public abstract class ContainerScreenMixin extends AbstractContainerScreen<ChestMenu> {

    protected ContainerScreenMixin(ChestMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void namatsuri$onRenderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        CyberChestUiHelper.CyberUiType type = CyberChestUiHelper.classify(this);
        if (type != CyberChestUiHelper.CyberUiType.NONE) {
            CyberChestUiHelper.renderCyberChestBg(g, (ContainerScreen) (Object) this, type, this.leftPos, this.topPos, this.imageWidth);
            ci.cancel();
        }
    }
}
