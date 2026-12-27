package com.internmanager.model;

public enum EtatStage {
    PROPOSE("Proposé", "warning"),
    AFFECTE("Affecté", "primary"),
    TERMINE("Terminé", "success");

    private final String label;
    private final String color;

    EtatStage(String label, String color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() { return label; }
    public String getColor() { return color; }
}
