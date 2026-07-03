package com.jeff.chatactions;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import static com.jeff.chatactions.ChatActionsClient.CONFIG;

public class ChatConfigScreen {


    public Screen createBuilder() {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(Minecraft.getInstance().gui.screen())
                .setTitle(Component.literal("Chat Actions"))
                .setSavingRunnable(() -> {
                    for (int i = 0; i < Math.min(CONFIG.CHAT_ACTIONS.size(), CONFIG.CHAT_WATCHER.size()); i++) {
                        if (CONFIG.CHAT_WATCHER.get(i).isEmpty() || CONFIG.CHAT_ACTIONS.get(i).isEmpty()) {
                            CONFIG.CHAT_WATCHER.remove(i);
                            CONFIG.CHAT_ACTIONS.remove(i);
                        }
                    }
                    AutoConfig.getConfigHolder(ChatConfig.class).save();
                });

    ConfigEntryBuilder b = builder.entryBuilder();

    ConfigCategory general = builder.getOrCreateCategory(Component.literal("Modify Triggers"));

    int minumum = Math.min(CONFIG.CHAT_ACTIONS.size(), CONFIG.CHAT_WATCHER.size());

    for (int i = 0; i < minumum; i++) {

        final int placement = i;

        general
                .addEntry(b.startStrField(Component.literal("Trigger #" + (i+1)), CONFIG.CHAT_WATCHER.get(i))
                        .setDefaultValue(CONFIG.CHAT_WATCHER.get(i))
                        .setTooltip(Component.literal("The trigger for your action."))
                        .setSaveConsumer(newVal -> {
                            if (!CONFIG.CHAT_WATCHER.contains(newVal)) {
                                CONFIG.CHAT_WATCHER.set(placement, newVal);
                            }
                        })
                        .build())
                .addEntry(b.startStrField(Component.literal("Action #" + (i+1)), CONFIG.CHAT_ACTIONS.get(i))
                        .setDefaultValue(CONFIG.CHAT_ACTIONS.get(i))
                        .setTooltip(Component.literal("The action that is performed when the trigger is fired."))
                        .setSaveConsumer(newVal -> {
                            if (!CONFIG.CHAT_ACTIONS.contains(newVal)) {
                                CONFIG.CHAT_ACTIONS.set(placement, newVal);
                            }
                        })
                        .build());
        general.setBackground(Identifier.withDefaultNamespace("textures/misc/forcefield.png"));
    }
    general.addEntry(b.startStrField(Component.literal("Trigger #" + (minumum + 1)), "")
                    .setDefaultValue("")
                    .setTooltip(Component.literal("The trigger for your action."))
                    .setSaveConsumer(newVal -> {
                        if (CONFIG.CHAT_WATCHER != null && !CONFIG.CHAT_WATCHER.contains(newVal)) {
                            CONFIG.CHAT_WATCHER.add(newVal);
                        }
                    })
                    .build())
            .addEntry(b.startStrField(Component.literal("Action #" + (minumum + 1)), "")
                    .setDefaultValue("")
                    .setTooltip(Component.literal("The action that is performed when the trigger is fired."))
                    .setSaveConsumer(newVal -> {
                        if (CONFIG.CHAT_ACTIONS != null && !CONFIG.CHAT_ACTIONS.contains(newVal)) {
                            CONFIG.CHAT_ACTIONS.add(newVal);
                        }
                    })
                    .build());

    return builder.build();

}

    public ChatConfigScreen() {

    }
}
