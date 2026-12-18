package com.jade;

/** How hard the game plays, on any level. */
public enum Difficulty {
    EASY("Easy", 60, 0.7f), NORMAL("Normal", 45, 1f), HARD("Hard", 30, 1.4f);

    public final String label;
    /** Seconds a full lantern lasts. */
    public final float burnTime;
    /** Multiplies how fast enemies walk. */
    public final float enemySpeed;

    Difficulty(String label, float burnTime, float enemySpeed) {
        this.label = label;
        this.burnTime = burnTime;
        this.enemySpeed = enemySpeed;
    }
}
