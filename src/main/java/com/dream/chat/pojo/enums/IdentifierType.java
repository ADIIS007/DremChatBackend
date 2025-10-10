package com.dream.chat.pojo.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum IdentifierType {
    EMAIL,
    PHONE_NUMBER;

    @JsonValue
    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
