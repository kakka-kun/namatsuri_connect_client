package com.namatsuri.visualclient.mixin;

import com.namatsuri.visualclient.visual.CyberChestUiHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 対象イベントチェストUIのプレイヤーインベントリ非表示・ホバースロット拡大描画を行う Mixin。
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow
    protected Slot hoveredSlot;

    @Inject(method = "renderSlot", at = @At("HEAD"), cancellable = true)
    private void namatsuri$onRenderSlotHead(GuiGraphics g, Slot slot, CallbackInfo ci) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        CyberChestUiHelper.CyberUiType type = CyberChestUiHelper.classify(self);
        if (type == CyberChestUiHelper.CyberUiType.NONE) {
            return;
        }
        // プレイヤーインベントリ側のスロットは完全に非表示にする
        if (slot.container instanceof Inventory) {
            ci.cancel();
            return;
        }
        if (slot == this.hoveredSlot && slot.hasItem()) {
            CyberChestUiHelper.renderHoveredSlotHighlight(g, slot, type);
            g.pose().pushPose();
            float cx = slot.x + 8.0f;
            float cy = slot.y + 8.0f;
            g.pose().translate(cx, cy, 0.0f);
            g.pose().scale(1.25f, 1.25f, 1.0f);
            g.pose().translate(-cx, -cy, 0.0f);
        }
    }

    @Inject(method = "renderSlot", at = @At("RETURN"))
    private void namatsuri$onRenderSlotReturn(GuiGraphics g, Slot slot, CallbackInfo ci) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        CyberChestUiHelper.CyberUiType type = CyberChestUiHelper.classify(self);
        if (type != CyberChestUiHelper.CyberUiType.NONE
                && !(slot.container instanceof Inventory)
                && slot == this.hoveredSlot
                && slot.hasItem()) {
            g.pose().popPose();
        }
    }

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true)
    private void namatsuri$onRenderLabels(GuiGraphics g, int mouseX, int mouseY, CallbackInfo ci) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        CyberChestUiHelper.CyberUiType type = CyberChestUiHelper.classify(self);
        if (type != CyberChestUiHelper.CyberUiType.NONE) {
            CyberChestUiHelper.renderCyberLabels(g, self.getMinecraft().font, self.getTitle(), type);
            ci.cancel();
        }
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void namatsuri$onSlotClicked(Slot slot, int slotId, int mouseButton, ClickType type, CallbackInfo ci) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        if (CyberChestUiHelper.classify(self) != CyberChestUiHelper.CyberUiType.NONE
                && slot != null
                && slot.container instanceof Inventory) {
            ci.cancel();
        }
    }

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void namatsuri$onHasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton, CallbackInfoReturnable<Boolean> cir) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        if (self instanceof ContainerScreen cs && CyberChestUiHelper.classify(self) != CyberChestUiHelper.CyberUiType.NONE) {
            int rows = cs.getMenu().getRowCount();
            int panelH = 17 + rows * 18 + 14;
            boolean outside = mouseX < (guiLeft - 4)
                    || mouseY < (guiTop - 4)
                    || mouseX >= (guiLeft + 176 + 4)
                    || mouseY >= (guiTop + panelH);
            cir.setReturnValue(outside);
        }
    }
}
