package com.astralrpg.skill;

public enum SkillConstellation {
    NAGA(0xFF7A45),
    SERIGALA(0xC7D2E8),
    PAUS(0x3FB8FF);

    private final int colorRgb;

    SkillConstellation(int colorRgb) {
        this.colorRgb = colorRgb;
    }

    public int getColorRgb() {
        return colorRgb;
    }
}
