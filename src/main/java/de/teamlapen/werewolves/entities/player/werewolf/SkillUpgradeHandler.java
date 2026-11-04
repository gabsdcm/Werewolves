package de.teamlapen.werewolves.entities.player.werewolf;

import de.teamlapen.lib.lib.storage.ISyncableSaveData;
import de.teamlapen.vampirism.api.entity.player.skills.ISkillHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

/**
 * Upgrade level of every upgradable skill. Only upgraded skills are stored, everything else is level 1.
 */
public class SkillUpgradeHandler implements ISyncableSaveData {

    private static final String KEY_SKILL_UPGRADES = "skill_upgrades";
    private static final int BASE_LEVEL = 1;

    private final Map<SkillUpgrade, Integer> levels = new EnumMap<>(SkillUpgrade.class);

    public int getLevel(SkillUpgrade upgrade) {
        return this.levels.getOrDefault(upgrade, BASE_LEVEL);
    }

    /**
     * Shared by client (hold gating) and server (validation): the skill is active, below max level and affordable.
     */
    public boolean canUpgrade(SkillUpgrade upgrade, ISkillHandler<?> skillHandler) {
        return skillHandler.isSkillEnabled(upgrade.getSkill())
                && this.getLevel(upgrade) < upgrade.getMaxLevel()
                && skillHandler.getLeftSkillPoints() >= upgrade.getPointCostPerLevel();
    }

    public void upgrade(SkillUpgrade upgrade) {
        this.levels.put(upgrade, Math.min(this.getLevel(upgrade) + 1, upgrade.getMaxLevel()));
    }

    public void setLevel(SkillUpgrade upgrade, int level) {
        this.levels.put(upgrade, Mth.clamp(level, BASE_LEVEL, upgrade.getMaxLevel()));
    }

    public void reset(SkillUpgrade upgrade) {
        this.levels.remove(upgrade);
    }

    /**
     * Skill points already paid for upgrades; subtracted from the points the skill handler reports as left.
     */
    public int getSpentPoints() {
        int spent = 0;
        for (Map.Entry<SkillUpgrade, Integer> entry : this.levels.entrySet()) {
            spent += (entry.getValue() - BASE_LEVEL) * entry.getKey().getPointCostPerLevel();
        }
        return spent;
    }

    @Override
    public @NotNull CompoundTag serializeNBT(HolderLookup.@NotNull Provider provider) {
        CompoundTag nbt = new CompoundTag();
        this.levels.forEach((upgrade, level) -> nbt.putInt(upgrade.name(), level));
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.@NotNull Provider provider, @NotNull CompoundTag nbt) {
        this.levels.clear();
        for (SkillUpgrade upgrade : SkillUpgrade.values()) {
            if (nbt.contains(upgrade.name())) {
                this.setLevel(upgrade, nbt.getInt(upgrade.name()));
            }
        }
    }

    @Override
    public void deserializeUpdateNBT(HolderLookup.@NotNull Provider provider, @NotNull CompoundTag nbt) {
        this.deserializeNBT(provider, nbt);
    }

    @Override
    public @NotNull CompoundTag serializeUpdateNBT(HolderLookup.@NotNull Provider provider) {
        return this.serializeNBT(provider);
    }

    @Override
    public String nbtKey() {
        return KEY_SKILL_UPGRADES;
    }
}
