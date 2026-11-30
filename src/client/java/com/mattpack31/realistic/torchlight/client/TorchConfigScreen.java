package com.mattpack31.realistic.torchlight.client;

import com.mattpack31.realistic.torchlight.TorchConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TorchConfigScreen extends Screen {
    private enum Tab {
        GENERAL("General"),
        RENDER("Iluminacion"),
        PERFORMANCE("Rendimiento");

        final String label;
        Tab(String label) { this.label = label; }
    }

    private final Screen parent;
    private final TorchConfig cfg;
    private Tab activeTab = Tab.GENERAL;

    public TorchConfigScreen(Screen parent) {
        super(Component.literal("Realistic Torchlight - Configuracion"));
        this.parent = parent;
        this.cfg = TorchConfig.get();
    }

    @Override
    protected void init() {
        clearWidgets();

        int tabWidth = 90;
        int totalTabsWidth = tabWidth * 3 + 12;
        int tabStartX = (this.width - totalTabsWidth) / 2;

        for (int i = 0; i < Tab.values().length; i++) {
            Tab tab = Tab.values()[i];
            int x = tabStartX + i * (tabWidth + 6);
            Button tabBtn = Button.builder(Component.literal(tab.label), btn -> {
                activeTab = tab;
                init();
            }).bounds(x, 26, tabWidth, 20).build();
            tabBtn.active = (activeTab != tab);
            addRenderableWidget(tabBtn);
        }

        rebuildOptions();

        int bottomY = this.height - 28;
        int btnW = 100;
        addRenderableWidget(Button.builder(Component.literal("Restablecer"), btn -> {
            TorchConfig defaults = new TorchConfig();
            cfg.quality = defaults.quality;
            cfg.intensity = defaults.intensity;
            cfg.maxRadius = defaults.maxRadius;
            cfg.flickerEnabled = defaults.flickerEnabled;
            cfg.trueDarknessBoost = defaults.trueDarknessBoost;
            cfg.autoLowerQuality = defaults.autoLowerQuality;
            cfg.debugOverlay = defaults.debugOverlay;
            cfg.autoLowerFps = defaults.autoLowerFps;
            init();
        }).bounds(this.width / 2 - btnW - 4, bottomY, btnW, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Guardar y salir"), btn -> {
            cfg.save();
            onClose();
        }).bounds(this.width / 2 + 4, bottomY, btnW, 20).build());
    }

    private void rebuildOptions() {
        int rowWidth = Math.min(340, this.width - 32);
        int x = (this.width - rowWidth) / 2;
        int y = 58;
        int step = 24;

        if (activeTab == Tab.GENERAL) {
            addRenderableWidget(Button.builder(Component.literal("Calidad: " + cfg.quality.displayName), btn -> {
                cfg.quality = cfg.quality.next();
                btn.setMessage(Component.literal("Calidad: " + cfg.quality.displayName));
            }).bounds(x, y, rowWidth, 20).build());
            y += step;

            addRenderableWidget(Button.builder(boolText("Parpadeo de luz", cfg.flickerEnabled), btn -> {
                cfg.flickerEnabled = !cfg.flickerEnabled;
                btn.setMessage(boolText("Parpadeo de luz", cfg.flickerEnabled));
            }).bounds(x, y, rowWidth, 20).build());
            y += step;

            addRenderableWidget(Button.builder(boolText("Overlay de depuracion", cfg.debugOverlay), btn -> {
                cfg.debugOverlay = !cfg.debugOverlay;
                btn.setMessage(boolText("Overlay de depuracion", cfg.debugOverlay));
            }).bounds(x, y, rowWidth, 20).build());
        } else if (activeTab == Tab.RENDER) {
            double intensityNorm = (cfg.intensity - 0.1f) / 2.9f;
            addRenderableWidget(new AbstractSliderButton(x, y, rowWidth, 20, intensityText(), intensityNorm) {
                @Override
                protected void updateMessage() {
                    setMessage(intensityText());
                }

                @Override
                protected void applyValue() {
                    cfg.intensity = 0.1f + (float) (this.value * 2.9f);
                }
            });
            y += step;

            double radiusNorm = (cfg.maxRadius - 4.0f) / 20.0f;
            addRenderableWidget(new AbstractSliderButton(x, y, rowWidth, 20, radiusText(), radiusNorm) {
                @Override
                protected void updateMessage() {
                    setMessage(radiusText());
                }

                @Override
                protected void applyValue() {
                    cfg.maxRadius = 4.0f + (float) (this.value * 20.0f);
                }
            });
            y += step;

            addRenderableWidget(Button.builder(boolText("Refuerzo de oscuridad real", cfg.trueDarknessBoost), btn -> {
                cfg.trueDarknessBoost = !cfg.trueDarknessBoost;
                btn.setMessage(boolText("Refuerzo de oscuridad real", cfg.trueDarknessBoost));
            }).bounds(x, y, rowWidth, 20).build());
        } else if (activeTab == Tab.PERFORMANCE) {
            addRenderableWidget(Button.builder(boolText("Bajar calidad automatica", cfg.autoLowerQuality), btn -> {
                cfg.autoLowerQuality = !cfg.autoLowerQuality;
                btn.setMessage(boolText("Bajar calidad automatica", cfg.autoLowerQuality));
            }).bounds(x, y, rowWidth, 20).build());
            y += step;

            double fpsNorm = (cfg.autoLowerFps - 10) / 110.0;
            addRenderableWidget(new AbstractSliderButton(x, y, rowWidth, 20, fpsText(), fpsNorm) {
                @Override
                protected void updateMessage() {
                    setMessage(fpsText());
                }

                @Override
                protected void applyValue() {
                    cfg.autoLowerFps = 10 + (int) Math.round(this.value * 110.0);
                }
            });
        }
    }

    private Component boolText(String label, boolean value) {
        return Component.literal(label + ": " + (value ? "Activado" : "Desactivado"));
    }

    private Component intensityText() {
        return Component.literal(String.format("Intensidad: %.2fx", cfg.intensity));
    }

    private Component radiusText() {
        return Component.literal(String.format("Radio maximo: %.1f bloques", cfg.maxRadius));
    }

    private Component fpsText() {
        return Component.literal("FPS minimos auto-calidad: " + cfg.autoLowerFps);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
