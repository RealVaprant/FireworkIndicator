package net.vaprant.firework_indicator.boost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public final class BoostClientEntrypoint implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BoostHudRenderer renderer = new BoostHudRenderer();
        HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> renderer.onRender(guiGraphics));
    }
}
