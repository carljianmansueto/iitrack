package com.iitrack.model;

import java.util.ArrayList;
import java.util.List;

public class Conversation {
    public record Message(boolean mine, String text) {}

    public final long id;
    public final String title;
    public final String with;
    public final List<Message> messages = new ArrayList<>();

    public Conversation(long id, String title, String with) {
        this.id = id;
        this.title = title;
        this.with = with;
    }
}
