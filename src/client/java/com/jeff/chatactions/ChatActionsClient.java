package com.jeff.chatactions;

import com.mojang.blaze3d.platform.InputConstants;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import javax.swing.*;

import java.util.ArrayList;

import static com.jeff.chatactions.ChatActions.MOD_ID;

public class ChatActionsClient implements ClientModInitializer {
    public static ChatConfig CONFIG;
    int minumum;
	@Override
	public void onInitializeClient() {
        AutoConfig.register(ChatConfig.class, GsonConfigSerializer::new);
        CONFIG = AutoConfig.getConfigHolder(ChatConfig.class).getConfig();

        if (CONFIG.CHAT_ACTIONS == null) {
            CONFIG.CHAT_ACTIONS = new ArrayList<>();
        } if (CONFIG.CHAT_WATCHER == null) {
            CONFIG.CHAT_WATCHER = new ArrayList<>();
        }

        minumum = Math.min(CONFIG.CHAT_ACTIONS.size(), CONFIG.CHAT_WATCHER.size());

        final KeyMapping keyMapping;
        final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "configscreen"));

        keyMapping = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Open Chat Actions Screen",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_I,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register((client) -> {
            if (keyMapping.consumeClick()) {
                Minecraft.getInstance().setScreen(new ChatConfigScreen().createBuilder());
            }
            minumum = Math.min(CONFIG.CHAT_ACTIONS.size(), CONFIG.CHAT_WATCHER.size());
        });

        ClientReceiveMessageEvents.CHAT.register((component, listener, player, bound, instant) -> {
            activateResponse(listener.signedContent());
        });
        ClientReceiveMessageEvents.GAME.register((component, bool) -> {
            activateResponse(component.getString());
        });
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
	}


    private void activateResponse(String packetContent) {

        boolean isMatch = CONFIG.CHAT_WATCHER.stream().anyMatch(packetContent::equals);

        if (isMatch) {
            String string = CONFIG.CHAT_WATCHER.stream().filter(packetContent::equals).findFirst().orElse("");

            int pos = CONFIG.CHAT_WATCHER.indexOf(string);

            if (CONFIG.CHAT_ACTIONS.get(pos).startsWith("/")) {
                String commandString = CONFIG.CHAT_ACTIONS.get(pos).replace("/", "");
                Minecraft.getInstance().player.connection.sendCommand(commandString);
            } else {
                Minecraft.getInstance().player.connection.sendChat(CONFIG.CHAT_ACTIONS.get(pos));
            }
        }
    }
}