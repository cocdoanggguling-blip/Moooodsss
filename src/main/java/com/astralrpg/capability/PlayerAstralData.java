package com.astralrpg.capability;

import com.astralrpg.Balance;
import net.minecraft.nbt.CompoundTag;

public class PlayerAstralData {
    private int level = Balance.MIN_LEVEL;
    private long xp = 0L;
    private int statPoints = 0;
    private int skillPoints = 0;

    private int strength = Balance.BASE_STAT;
    private int agility = Balance.BASE_STAT;
    private int vitality = Balance.BASE_STAT;
    private int arcana = Balance.BASE_STAT;
    private int luck = Balance.BASE_STAT;

    private double mana = Balance.BASE_MANA;
    private double lastSyncedMana = Balance.BASE_MANA;
    private long lastManaSyncGameTime = -100L;

    private int highestDifficultyStage = 1;
    private boolean receivedStarterBook = false;

    private CompoundTag unlockedSkills = new CompoundTag();
    private String[] equippedSkills = new String[Balance.ACTIVE_SKILL_SLOTS];
    private int[] skillCooldownTicks = new int[Balance.ACTIVE_SKILL_SLOTS];

    public PlayerAstralData() {
        for (int i = 0; i < Balance.ACTIVE_SKILL_SLOTS; i++) {
            equippedSkills[i] = "";
            skillCooldownTicks[i] = 0;
        }
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(Balance.MIN_LEVEL, Math.min(Balance.MAX_LEVEL, level));
    }

    public long getXp() {
        return xp;
    }

    public void setXp(long xp) {
        this.xp = Math.max(0L, xp);
    }

    public int getStatPoints() {
        return statPoints;
    }

    public void setStatPoints(int statPoints) {
        this.statPoints = Math.max(0, statPoints);
    }

    public void addStatPoints(int delta) {
        this.statPoints = Math.max(0, this.statPoints + delta);
    }

    public int getSkillPoints() {
        return skillPoints;
    }

    public void setSkillPoints(int skillPoints) {
        this.skillPoints = Math.max(0, skillPoints);
    }

    public void addSkillPoints(int delta) {
        this.skillPoints = Math.max(0, this.skillPoints + delta);
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = clampStat(strength);
    }

    public int getAgility() {
        return agility;
    }

    public void setAgility(int agility) {
        this.agility = clampStat(agility);
    }

    public int getVitality() {
        return vitality;
    }

    public void setVitality(int vitality) {
        this.vitality = clampStat(vitality);
    }

    public int getArcana() {
        return arcana;
    }

    public void setArcana(int arcana) {
        this.arcana = clampStat(arcana);
    }

    public int getLuck() {
        return luck;
    }

    public void setLuck(int luck) {
        this.luck = clampStat(luck);
    }

    private int clampStat(int value) {
        return Math.max(Balance.MIN_STAT_POINTS, Math.min(Balance.MAX_STAT_POINTS, value));
    }

    public double getMaxMana() {
        return Balance.BASE_MANA + (this.arcana * Balance.MANA_PER_ARCANA);
    }

    public double getMana() {
        return mana;
    }

    public void setMana(double mana) {
        double max = getMaxMana();
        this.mana = Math.max(0.0, Math.min(max, mana));
    }

    public void addMana(double delta) {
        setMana(this.mana + delta);
    }

    public boolean shouldSyncMana(long gameTime) {
        boolean thresholdMet = Math.abs(this.mana - this.lastSyncedMana) >= 0.5;
        boolean intervalMet = (gameTime - this.lastManaSyncGameTime) >= Balance.MANA_SYNC_INTERVAL_TICKS
            && Math.abs(this.mana - this.lastSyncedMana) > 0.001;
        return thresholdMet || intervalMet;
    }

    public void markManaSynced(long gameTime) {
        this.lastSyncedMana = this.mana;
        this.lastManaSyncGameTime = gameTime;
    }

    public int getHighestDifficultyStage() {
        return highestDifficultyStage;
    }

    public void setHighestDifficultyStage(int stage) {
        this.highestDifficultyStage = Math.max(1, stage);
    }

    public boolean hasReceivedStarterBook() {
        return receivedStarterBook;
    }

    public void setReceivedStarterBook(boolean receivedStarterBook) {
        this.receivedStarterBook = receivedStarterBook;
    }

    public CompoundTag getUnlockedSkills() {
        return unlockedSkills;
    }

    public void setUnlockedSkills(CompoundTag unlockedSkills) {
        this.unlockedSkills = unlockedSkills != null ? unlockedSkills.copy() : new CompoundTag();
    }

    public String[] getEquippedSkills() {
        return equippedSkills;
    }

    public void setEquippedSkills(String[] slots) {
        for (int i = 0; i < Balance.ACTIVE_SKILL_SLOTS; i++) {
            this.equippedSkills[i] = (slots != null && i < slots.length && slots[i] != null) ? slots[i] : "";
        }
    }

    public int[] getSkillCooldownTicks() {
        return skillCooldownTicks;
    }

    public void setSkillCooldownTicks(int[] cooldowns) {
        for (int i = 0; i < Balance.ACTIVE_SKILL_SLOTS; i++) {
            this.skillCooldownTicks[i] = (cooldowns != null && i < cooldowns.length) ? Math.max(0, cooldowns[i]) : 0;
        }
    }

    public void resetProgress() {
        this.level = Balance.MIN_LEVEL;
        this.xp = 0L;
        this.statPoints = 0;
        this.skillPoints = 0;
        this.strength = Balance.BASE_STAT;
        this.agility = Balance.BASE_STAT;
        this.vitality = Balance.BASE_STAT;
        this.arcana = Balance.BASE_STAT;
        this.luck = Balance.BASE_STAT;
        this.mana = getMaxMana();
        this.lastSyncedMana = this.mana;
        this.highestDifficultyStage = 1;
        this.unlockedSkills = new CompoundTag();
        for (int i = 0; i < Balance.ACTIVE_SKILL_SLOTS; i++) {
            this.equippedSkills[i] = "";
            this.skillCooldownTicks[i] = 0;
        }
    }

    public CompoundTag saveNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Level", level);
        tag.putLong("Xp", xp);
        tag.putInt("StatPoints", statPoints);
        tag.putInt("SkillPoints", skillPoints);
        tag.putInt("Strength", strength);
        tag.putInt("Agility", agility);
        tag.putInt("Vitality", vitality);
        tag.putInt("Arcana", arcana);
        tag.putInt("Luck", luck);
        tag.putDouble("Mana", mana);
        tag.putInt("HighestDifficultyStage", highestDifficultyStage);
        tag.putBoolean("ReceivedStarterBook", receivedStarterBook);
        tag.put("UnlockedSkills", unlockedSkills.copy());

        CompoundTag slotsTag = new CompoundTag();
        for (int i = 0; i < Balance.ACTIVE_SKILL_SLOTS; i++) {
            slotsTag.putString("Slot" + i, equippedSkills[i] != null ? equippedSkills[i] : "");
            slotsTag.putInt("Cd" + i, Math.max(0, skillCooldownTicks[i]));
        }
        tag.put("SkillSlots", slotsTag);
        return tag;
    }

    public void loadNBT(CompoundTag tag) {
        if (tag == null) {
            return;
        }
        setLevel(tag.contains("Level") ? tag.getInt("Level") : Balance.MIN_LEVEL);
        setXp(tag.getLong("Xp"));
        setStatPoints(tag.getInt("StatPoints"));
        setSkillPoints(tag.getInt("SkillPoints"));
        setStrength(tag.contains("Strength") ? tag.getInt("Strength") : Balance.BASE_STAT);
        setAgility(tag.contains("Agility") ? tag.getInt("Agility") : Balance.BASE_STAT);
        setVitality(tag.contains("Vitality") ? tag.getInt("Vitality") : Balance.BASE_STAT);
        setArcana(tag.contains("Arcana") ? tag.getInt("Arcana") : Balance.BASE_STAT);
        setLuck(tag.contains("Luck") ? tag.getInt("Luck") : Balance.BASE_STAT);
        setMana(tag.contains("Mana") ? tag.getDouble("Mana") : getMaxMana());
        this.lastSyncedMana = this.mana;
        this.highestDifficultyStage = Math.max(1, tag.getInt("HighestDifficultyStage"));
        this.receivedStarterBook = tag.getBoolean("ReceivedStarterBook");
        this.unlockedSkills = tag.contains("UnlockedSkills") ? tag.getCompound("UnlockedSkills").copy() : new CompoundTag();

        if (tag.contains("SkillSlots")) {
            CompoundTag slotsTag = tag.getCompound("SkillSlots");
            for (int i = 0; i < Balance.ACTIVE_SKILL_SLOTS; i++) {
                equippedSkills[i] = slotsTag.getString("Slot" + i);
                skillCooldownTicks[i] = Math.max(0, slotsTag.getInt("Cd" + i));
            }
        }
    }
}
