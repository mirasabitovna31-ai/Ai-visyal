package dev.aivisyals.client;

public record Feature(String id, String name, String description, Category category, int metric) {
    public enum Category { PVP, VISUAL, BOOST }
}
