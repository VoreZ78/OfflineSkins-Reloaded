package vorez.mods.skins.impl;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class ConfigButton {

    private static final ResourceLocation OSR_ICON = ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "config-button");
    private static final ResourceLocation OSR_ICON_2 = ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "config-button2");
    private ConfigButton() {
    }

    public static void registerOnTitleScreen() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                int x = screen.width / 2 - 124;
                int y = screen.height / 4 + 84;

                Component multiplayer = Component.translatable("menu.multiplayer");

                for (AbstractWidget widget : Screens.getButtons(screen)) {
                    if (widget.getMessage().equals(multiplayer)) {
                        x = widget.getX() - 24;
                        y = widget.getY();
                        break;
                    }
                }

                SpriteIconButton button = SpriteIconButton.builder(
                        Component.translatable("offlineskins-reloaded.narrator.for.config.button"),
                                btn -> client.setScreen(YaclSettings.createConfigScreen(screen)),
                                true)
                        .width(20)
                        .sprite(OSR_ICON_2, 16, 16)
                        .build();

                button.setPosition(x, y);
                Screens.getButtons(screen).add(button);
            }
        });
    }

    public static void registerOnPauseScreen() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof PauseScreen) {
                int x = screen.width / 2 - 124;
                int y = screen.height / 4 + 84;

                Component advancements = Component.translatable("gui.advancements");

                for (AbstractWidget widget : Screens.getButtons(screen)) {
                    if (widget.getMessage().equals(advancements)) {
                        x = widget.getX() - 24;
                        y = widget.getY();
                        break;
                    }
                }

               SpriteIconButton button = SpriteIconButton.builder(
                       Component.translatable("offlineskins-reloaded.narrator.for.config.button"),
                       btn -> client.setScreen(YaclSettings.createConfigScreen(screen)),
                       true)
                       .width(20)
                       .sprite(OSR_ICON_2, 16, 16)
                       .build();

               button.setPosition(x, y);
               Screens.getButtons(screen).add(button);
           }
        });
    }

    public static void registerButton() {
        registerOnTitleScreen();
        registerOnPauseScreen();
    }
}
