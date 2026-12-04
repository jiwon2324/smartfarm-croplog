package com.example.croplog.crop.entity;

/**
 * 재배 작물 종류.
 * 작물마다 적정 온도·습도 범위를 함께 가지고 있어서,
 * 기록된 환경 값이 적정 범위 안인지 판단할 수 있다.
 */
public enum CropType {

    LETTUCE("상추", 15, 25, 60, 80),
    STRAWBERRY("딸기", 17, 23, 60, 75),
    TOMATO("토마토", 20, 27, 60, 80),
    PAPRIKA("파프리카", 21, 27, 65, 85),
    BASIL("바질", 20, 28, 50, 70);

    private final String label;
    private final double minTemp;
    private final double maxTemp;
    private final int minHumidity;
    private final int maxHumidity;

    CropType(String label, double minTemp, double maxTemp, int minHumidity, int maxHumidity) {
        this.label = label;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.minHumidity = minHumidity;
        this.maxHumidity = maxHumidity;
    }

    public String getLabel() {
        return label;
    }

    public double getMinTemp() {
        return minTemp;
    }

    public double getMaxTemp() {
        return maxTemp;
    }

    public int getMinHumidity() {
        return minHumidity;
    }

    public int getMaxHumidity() {
        return maxHumidity;
    }

    public boolean isTempOk(double temp) {
        return temp >= minTemp && temp <= maxTemp;
    }

    public boolean isHumidityOk(int humidity) {
        return humidity >= minHumidity && humidity <= maxHumidity;
    }
}
