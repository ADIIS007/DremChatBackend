package com.dream.chat.pojo.enums;

public enum UserNetworkStatus {
    ONLINE,
    AWAY,
    UNAVAILABLE;

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
