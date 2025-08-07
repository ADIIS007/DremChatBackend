package com.dream.chat.pojo.enums;

public enum MessageType {
    CHAT,
    JOIN,
    LEAVE,
    FILE,
    IMAGE,
    VIDEO,
    AUDIO,
    NOTIFICATION;

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}