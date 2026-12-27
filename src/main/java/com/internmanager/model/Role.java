package com.internmanager.model;

public enum Role {
    ADMIN("Administrateur"),
    RESPONSABLE("Responsable des stages");

    private final String label;
    Role(String label) { this.label = label; }
    public String getLabel() { return label; }
}
