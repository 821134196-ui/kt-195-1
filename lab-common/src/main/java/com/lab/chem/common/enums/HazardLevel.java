package com.lab.chem.common.enums;

public enum HazardLevel {

    NONE(0, "无"),
    LOW(1, "低"),
    MEDIUM(2, "中"),
    HIGH(3, "高"),
    EXTREMELY_HAZARDOUS(4, "极高");

    private final int level;
    private final String label;

    HazardLevel(int level, String label) {
        this.level = level;
        this.label = label;
    }

    public int getLevel() {
        return level;
    }

    public String getLabel() {
        return label;
    }

    public boolean requiresDualPerson() {
        return this == HIGH || this == EXTREMELY_HAZARDOUS;
    }
}
