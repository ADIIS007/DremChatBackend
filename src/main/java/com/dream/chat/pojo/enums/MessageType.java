package com.dream.chat.pojo.enums;

public enum MessageType {
    CHAT,
    ACKNOWLEDGEMENT,
    FILE,
    IMAGE,
    VIDEO,
    AUDIO;

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}