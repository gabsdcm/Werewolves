package de.teamlapen.werewolves.entities.player.werewolf;

import de.teamlapen.vampirism.api.entity.player.skills.ISkill;
import de.teamlapen.werewolves.config.WerewolvesConfig;
import de.teamlapen.werewolves.core.ModSkills;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Skills that can be upgraded after they were unlocked. Level 1 is the skill as unlocked.
 */
public enum SkillUpgrade {
    DIGGER(ModSkills.DIGGER::get, 2, () -> WerewolvesConfig.BALANCE.SKILLS.digger_upgrade_cost.get(),
            level -> level >= 2 ? vanillaItemTexture("diamond_pickaxe") : null);

    private final Supplier<? extends ISkill<?>> skill;
    private final int maxLevel;
    private final IntSupplier pointCostPerLevel;
    private final IntFunction<ResourceLocation> levelIcon;

    SkillUpgrade(Supplier<? extends ISkill<?>> skill, int maxLevel, IntSupplier pointCostPerLevel, IntFunction<ResourceLocation> levelIcon) {
        this.skill = skill;
        this.maxLevel = maxLevel;
        this.pointCostPerLevel = pointCostPerLevel;
        this.levelIcon = levelIcon;
    }

    private static ResourceLocation vanillaItemTexture(String item) {
        return ResourceLocation.withDefaultNamespace("textures/item/" + item + ".png");
    }

    public static Optional<SkillUpgrade> of(ISkill<?> skill) {
        for (SkillUpgrade upgrade : values()) {
            if (upgrade.skill.get() == skill) {
                return Optional.of(upgrade);
            }
        }
        return Optional.empty();
    }

    public ISkill<?> getSkill() {
        return this.skill.get();
    }

    public int getMaxLevel() {
        return this.maxLevel;
    }

    public int getPointCostPerLevel() {
        return this.pointCostPerLevel.getAsInt();
    }

    /**
     * Describes what the given level adds, e.g. {@code skill.werewolves.digger.upgrade.2}.
     */
    public Component getLevelEffect(int level) {
        return Component.translatable(this.skill.get().getTranslationKey() + ".upgrade." + level);
    }

    /**
     * Title of the given level, e.g. {@code skill.werewolves.digger.upgrade.2.title}.
     */
    public Component getLevelTitle(int level) {
        return Component.translatable(this.skill.get().getTranslationKey() + ".upgrade." + level + ".title");
    }

    /**
     * @return the texture that replaces the skill icon at the given level, or null if the level keeps the skill icon
     */
    @Nullable
    public ResourceLocation getLevelIcon(int level) {
        return this.levelIcon.apply(level);
    }
}
