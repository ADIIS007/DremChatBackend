package com.dream.chat.config.websocket;

import java.security.Principal;

public class StompPrincipal implements Principal {
    private final String name;

    public StompPrincipal(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        System.out.println("👤 StompPrincipal.getName() called: " + name);
        return name;
    }

    // Optional: for identity check (Spring may use this)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StompPrincipal)) return false;
        StompPrincipal that = (StompPrincipal) o;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
