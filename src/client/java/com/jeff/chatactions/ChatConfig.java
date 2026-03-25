package com.jeff.chatactions;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

import java.util.Arrays;
import java.util.List;

@Config(name = "chatactionsconfig")
public class ChatConfig implements ConfigData {
    public List<String> CHAT_WATCHER;
    public List<String> CHAT_ACTIONS;
}
