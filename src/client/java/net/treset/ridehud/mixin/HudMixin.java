package net.treset.ridehud.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.treset.ridehud.VehicleHudRenderer;
import net.treset.ridehud.config.Config;
import net.treset.ridehud.entity_stats.VehicleStats;
import net.treset.ridehud.entity_stats.VehicleStatsType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    public void onRender(GuiGraphicsExtractor graphics, CallbackInfo info) {
        VehicleHudRenderer.render(graphics);
    }

    @ModifyVariable(method = "extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At(value = "STORE"), name = "y")
    private int injectedInt(int y) {
        return y - getTooltipBarOffset(true);
    }

    @ModifyConstant(method = "extractOverlayMessage", constant = @Constant(intValue = 68))
    private int injectedArg(int k) {
        return k + getTooltipBarOffset(false);
    }

    @Unique
    private static int getTooltipBarOffset(boolean fixCreativeModeOffset) {
        if(!VehicleStats.hasInstance() || !(VehicleStats.getInstance().has(VehicleStatsType.SPEED) || VehicleStats.getInstance().has(VehicleStatsType.SPEED))) {
            return 0;
        }

        int offset = 8 + Config.barOffset.getInteger() + VehicleHudRenderer.getPlayerHealthOffset();
        if(Config.displayText.getBoolean()) {
            offset += 10;
        }

        // Fix creative mode item tooltip inconsistency
        if(Minecraft.getInstance().gameMode == null || !fixCreativeModeOffset) return offset;
        if (!Minecraft.getInstance().gameMode.canHurtPlayer()) {
            offset += 14;
        }
        return offset;
    }
}