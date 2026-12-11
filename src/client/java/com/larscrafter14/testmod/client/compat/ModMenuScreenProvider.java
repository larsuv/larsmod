package com.larscrafter14.testmod.client.compat;

import com.larscrafter14.testmod.client.LarsModClientMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.net.URI;

public class ModMenuScreenProvider extends OptionsSubScreen {
    public ModMenuScreenProvider(Screen prev) {
        super(prev, Minecraft.getInstance().options, Component.translatable("config.category.larsmod.general"));
    }

    @Override
    protected void addOptions() {
        if (this.list != null) {
            this.list.addHeader(Component.translatable("config.category.playerhighlighter"));
            this.list.addSmall(
                    new OptionInstance<>(
                            Component.translatable("config.playerhighlighter.toggle").toString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientMod.CONFIG.keepHighlighted,
                            newValue -> {LarsModClientMod.CONFIG.keepHighlighted = newValue; LarsModClientMod.CONFIG.save();}),
                    new OptionInstance<>(
                            Component.translatable("config.playerhighlighter.dir").toString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientMod.CONFIG.showDirections,
                            newValue -> {LarsModClientMod.CONFIG.showDirections = newValue; LarsModClientMod.CONFIG.save();}),
                    new OptionInstance<>(
                            Component.translatable("config.playerhighlighter.icon").toString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientMod.CONFIG.showIcon,
                            newValue -> {LarsModClientMod.CONFIG.showIcon = newValue; LarsModClientMod.CONFIG.save();})
            );
            this.list.addHeader(Component.translatable("config.category.autogreet.self"));
            this.list.addBig(
                    new OptionInstance<>(
                            Component.translatable("config.category.autogreet.self").toString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientMod.CONFIG.selfEnabled,
                            newValue -> {LarsModClientMod.CONFIG.selfEnabled = newValue; LarsModClientMod.CONFIG.save();})
            );
            this.list.addHeader(Component.translatable("config.category.autogreet.other"));
            this.list.addBig(
                    new OptionInstance<>(
                            Component.translatable("config.category.autogreet.other").toString(),
                            OptionInstance.noTooltip(),
                            (_, value) -> value ? Component.translatable("on") : Component.translatable("off"),
                            OptionInstance.BOOLEAN_VALUES,
                            LarsModClientMod.CONFIG.otherEnabled,
                            newValue -> {LarsModClientMod.CONFIG.otherEnabled = newValue; LarsModClientMod.CONFIG.save();})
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
