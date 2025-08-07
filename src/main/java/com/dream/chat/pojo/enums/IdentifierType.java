package com.dream.chat.pojo.enums;

public enum IdentifierType {
    EMAIL,
    PHONE_NUMBER;

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
