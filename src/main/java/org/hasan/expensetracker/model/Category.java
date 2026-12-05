package org.hasan.expensetracker.model;

public enum Category {
    FOOD("Food"),
    TRANSPORT("Transport"),
    HOUSING("Housing"),
    UTILITIES("Utilities"),
    HEALTH("Health"),
    ENTERTAINMENT("Entertainment"),
    SHOPPING("Shopping"),
    OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
