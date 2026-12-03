package com.iitrack.model;

import java.time.LocalDate;

public class Item {
    public enum Status {
        OPEN("Open"), CLAIMED("Claimed"), RETURNED("Returned");
        public final String label;
        Status(String label) { this.label = label; }
    }

    public long id;
    public String keptAt;   // "Where is it now?" (e.g. Security Office)
    public String contact;  // contact preference
    public String title, type, category, location, description, owner;
    public LocalDate date;
    public Status status = Status.OPEN;
    public int claimLine;
    public String photoUri; // file URI of an uploaded photo, "res:name.png" for a bundled picture, or null

    /** URL the UI can load, or null if there is no picture. */
    public String imageUrl() {
        if (photoUri == null) return null;
        if (photoUri.startsWith("res:")) {
            var url = Item.class.getResource("/iitrack/images/" + photoUri.substring(4));
            return url == null ? null : url.toExternalForm();
        }
        return photoUri;
    }

    public Item(String title, String type, String category, String location,
                LocalDate date, String description, String owner) {
        this.title = title;
        this.type = type;
        this.category = category;
        this.location = location;
        this.date = date;
        this.description = description;
        this.owner = owner;
    }
}
