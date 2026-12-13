package com.larscrafter14.larsmod.compat;

import com.larscrafter14.larsmod.LarsModClientConfig;
import com.larscrafter14.larsmod.LarsModClientMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;

import java.net.URI;

public class MenuScreenProvider extends OptionsSubScreen {
    public MenuScreenProvider(final ModContainer mod, Screen prev) {
        super(prev, Minecraft.getInstance().options, Component.translatable("config.category.larsmod.general"));
    }

    @Override
    protected void addOptions() {
        if (this.list != null) {
            this.list.addHeader(Component.translatable("config.category.playerhighlighter"));
            this.list.addSmall(
                    new OptionInstance<>(
                            Component.translatable("config.playerhighlighter.toggle").getString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientConfig.keepHighlighted.getAsBoolean(),
                            newValue -> {LarsModClientConfig.keepHighlighted.set(newValue); LarsModClientConfig.keepHighlighted.save();}),
                    new OptionInstance<>(
                            Component.translatable("config.playerhighlighter.dir").getString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientConfig.showDirections.getAsBoolean(),
                            newValue -> {LarsModClientConfig.showDirections.set(newValue); LarsModClientConfig.showDirections.save();}),
                    new OptionInstance<>(
                            Component.translatable("config.playerhighlighter.icon").getString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientConfig.showIcon.getAsBoolean(),
                            newValue -> {LarsModClientConfig.showIcon.set(newValue); LarsModClientConfig.showIcon.save();})
            );
            this.list.addHeader(Component.translatable("config.category.autogreet.self"));
            this.list.addBig(
                    new OptionInstance<>(
                            Component.translatable("config.category.autogreet.self").getString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientConfig.selfEnabled.getAsBoolean(),
                            newValue -> {LarsModClientConfig.selfEnabled.set(newValue); LarsModClientConfig.selfEnabled.save();})
            );
            this.list.addHeader(Component.translatable("config.category.autogreet.other"));
            this.list.addBig(
                    new OptionInstance<>(
                            Component.translatable("config.category.autogreet.other").getString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientConfig.otherEnabled.getAsBoolean(),
                            newValue -> {LarsModClientConfig.otherEnabled.set(newValue); LarsModClientConfig.otherEnabled.save();})
            );

        }
    }
    @Override
    protected void addFooter(){
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.translatable("config.cloth"), ConfirmLinkScreen.confirmLink(this, URI.create("https://modrinth.com/mod/cloth-config"))).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, (_) -> this.onClose()).build());
    }
}