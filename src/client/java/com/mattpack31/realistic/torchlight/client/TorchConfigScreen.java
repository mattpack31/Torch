package com.mattpack31.realistic.torchlight.client;

import com.mattpack31.realistic.torchlight.TorchConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TorchConfigScreen extends Screen {
    private final Screen parent;
    private final TorchConfig cfg;

    public TorchConfigScreen(Screen parent) {
        super(Component.literal("Realistic Torchlight - Configuracion"));
        this.parent = parent;
        this.cfg = TorchConfig.get();
    }

    @Override
    protected void init() {
        int rowWidth = Math.min(320, this.width - 32);
        int x = (this.width - rowWidth) / 2;
        int y = 40;
        int step = 24;

        addRenderableWidget(Button.builder(
            Component.literal("Calidad: " + cfg.quality.displayName),
            btn -> {
                cfg.quality = cfg.quality.next();
                btn.setMessage(Component.literal("Calidad: " + cfg.quality.displayName));
            }
        ).bounds(x, y, rowWidth, 20).build());
        y += step;

        addRenderableWidget(Button.builder(
            Component.literal("Parpadeo: " + (cfg.flickerEnabled ? "Si" : "No")),
            btn -> {
                cfg.flickerEnabled = !cfg.flickerEnabled;
                btn.setMessage(Component.literal("Parpadeo: " + (cfg.flickerEnabled ? "Si" : "No")));
            }
        ).bounds(x, y, rowWidth, 20).build());
        y += step;

        addRenderableWidget(Button.builder(
            Component.literal("Oscuridad real: " + (cfg.trueDarknessBoost ? "Si" : "No")),
            btn -> {
                cfg.trueDarknessBoost = !cfg.trueDarknessBoost;
                btn.setMessage(Component.literal("Oscuridad real: " + (cfg.trueDarknessBoost ? "Si" : "No")));
            }
        ).bounds(x, y, rowWidth, 20).build());
        y += step;

        addRenderableWidget(Button.builder(
            Component.literal("Auto-calidad: " + (cfg.autoLowerQuality ? "Si" : "No")),
            btn -> {
                cfg.autoLowerQuality = !cfg.autoLowerQuality;
                btn.setMessage(Component.literal("Auto-calidad: " + (cfg.autoLowerQuality ? "Si" : "No")));
            }
        ).bounds(x, y, rowWidth, 20).build());
        y += step;

        addRenderableWidget(Button.builder(
            Component.literal("Debug overlay: " + (cfg.debugOverlay ? "Si" : "No")),
            btn -> {
                cfg.debugOverlay = !cfg.debugOverlay;
                btn.setMessage(Component.literal("Debug overlay: " + (cfg.debugOverlay ? "Si" : "No")));
            }
        ).bounds(x, y, rowWidth, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal("Guardar y cerrar"),
            btn -> {
                cfg.save();
                if (minecraft != null) {
                    minecraft.setScreen(parent);
                }
            }
        ).bounds(this.width / 2 - 75, this.height - 28, 150, 20).build());
    }
}
