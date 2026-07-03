package com.jeff.chatactions;

import com.mojang.blaze3d.platform.InputConstants;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

        keyMapping = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "Open Chat Actions Screen",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_I,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register((_) -> {
            if (keyMapping.consumeClick()) {
                Minecraft.getInstance().gui.setScreen(new ChatConfigScreen().createBuilder());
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

        String finalContent = packetContent
                .replaceAll("&0", "")
                .replaceAll("&1", "")
                .replaceAll("&2", "")
                .replaceAll("&3", "")
                .replaceAll("&4", "")
                .replaceAll("&5", "")
                .replaceAll("&6", "")
                .replaceAll("&7", "")
                .replaceAll("&8", "")
                .replaceAll("&9", "")
                .replaceAll("&a", "")
                .replaceAll("&b", "")
                .replaceAll("&c", "")
                .replaceAll("&d", "")
                .replaceAll("&e", "")
                .replaceAll("&f", "")
                .replaceAll("&g", "")
                .replaceAll("§0", "")
                .replaceAll("§1", "")
                .replaceAll("§2", "")
                .replaceAll("§3", "")
                .replaceAll("§4", "")
                .replaceAll("§5", "")
                .replaceAll("§6", "")
                .replaceAll("§7", "")
                .replaceAll("§8", "")
                .replaceAll("§9", "")
                .replaceAll("§1", "")
                .replaceAll("§a", "")
                .replaceAll("§b", "")
                .replaceAll("§c", "")
                .replaceAll("§d", "")
                .replaceAll("§e", "")
                .replaceAll("§f", "")
                .replaceAll("§g", "");

        boolean isMatch = CONFIG.CHAT_WATCHER.stream().anyMatch(finalContent::equals);

        if (isMatch) {
            String trigger = CONFIG.CHAT_WATCHER.stream().filter(finalContent::equals).findFirst().orElse("");

            int pos = CONFIG.CHAT_WATCHER.indexOf(trigger);

            LocalPlayer player = Minecraft.getInstance().player;
            ClientPacketListener connection = Minecraft.getInstance().getConnection();

            if (CONFIG.CHAT_ACTIONS.get(pos).startsWith("/")) {
                String commandString = CONFIG.CHAT_ACTIONS.get(pos).replace("/", "");
                player.connection.sendCommand(commandString);
            } else if (CONFIG.CHAT_ACTIONS.get(pos).startsWith("displayClientMessage:")) {
                String messageString = CONFIG.CHAT_ACTIONS.get(pos).replace("displayClientMessage:", "");
                player.sendSystemMessage(Component.literal(messageString));
            } else if (CONFIG.CHAT_ACTIONS.get(pos).startsWith("displayTitle:")) {
                String titleString = CONFIG.CHAT_ACTIONS.get(pos).replace("displayTitle:", "");
                connection.setSubtitleText(new ClientboundSetSubtitleTextPacket(Component.literal("")));
                connection.setTitleText(new ClientboundSetTitleTextPacket(Component.literal(titleString)));
            } else if (CONFIG.CHAT_ACTIONS.get(pos).startsWith("displaySubtitle:")) {
                String subtitleString = CONFIG.CHAT_ACTIONS.get(pos).replace("displaySubtitle:", "");
                connection.setTitleText(new ClientboundSetTitleTextPacket(Component.literal("")));
                connection.setSubtitleText(new ClientboundSetSubtitleTextPacket(Component.literal(subtitleString)));
            } else if (CONFIG.CHAT_ACTIONS.get(pos).startsWith("playSound:")) {
                List<String> soundStrings = List.of(CONFIG.CHAT_ACTIONS.get(pos)
                                .replaceAll(" ", "")
                                .replaceAll("::", "")
                                .replace("playSound:", "")
                        .split(":"));
                String namespace = soundStrings.getFirst();
                String path = soundStrings.getLast();
                Minecraft.getInstance().level.playLocalSound(player, SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(namespace, path)), SoundSource.AMBIENT, 1.0f, 1.0f);
            } else {
                player.connection.sendChat(CONFIG.CHAT_ACTIONS.get(pos));
            }
        }
    }
}