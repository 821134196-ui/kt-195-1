package com.lab.chem.common.enums;

public enum TempZone {

    ROOM_TEMP("常温", 15, 25),
    COOL("冷藏", 2, 8),
    FREEZE("冷冻", -20, -10),
    ULTRA_LOW("超低温", -80, -60);

    private final String label;
    private final int minTemp;
    private final int maxTemp;

    TempZone(String label, int minTemp, int maxTemp) {
        this.label = label;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
    }

    public String getLabel() {
        return label;
    }

    public int getMinTemp() {
        return minTemp;
    }

    public int getMaxTemp() {
        return maxTemp;
    }

    public boolean isInRange(double temperature) {
        return temperature >= minTemp && temperature <= maxTemp;
    }
}
