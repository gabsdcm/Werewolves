package de.teamlapen.werewolves.entities.player.werewolf.skill;

import de.teamlapen.werewolves.api.entities.player.IWerewolfPlayer;
import de.teamlapen.werewolves.config.WerewolvesConfig;
import de.teamlapen.werewolves.core.ModSkills;
import de.teamlapen.werewolves.entities.player.werewolf.WerewolfPlayer;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;

import java.util.Optional;

public class DiggerSkill extends SimpleWerewolfSkill {

    /** Claw tier per digger level, starting at level 1. */
    private static final Tier[] TIER_BY_LEVEL = {Tiers.WOOD, Tiers.STONE};
    private static final float BASE_DIGGING_SPEED = 1f;

    public DiggerSkill() {
        this.defaultDescWithFormRequirement(ModSkills.BEAST_FORM::get, ModSkills.SURVIVAL_FORM::get, ModSkills.HUMAN_FORM::get);
    }

    /**
     * @param level digger level, 0 when the skill is not active
     */
    public static Optional<Tier> getTier(int level) {
        return level < 1 ? Optional.empty() : Optional.of(TIER_BY_LEVEL[Math.min(level, TIER_BY_LEVEL.length) - 1]);
    }

    public static float getSpeed(int level) {
        return BASE_DIGGING_SPEED + level * WerewolvesConfig.BALANCE.SKILLS.digger_speed_per_level.get().floatValue();
    }

    @Override
    protected void onDisabled(IWerewolfPlayer player) {
        super.onDisabled(player);
        ((WerewolfPlayer) player).checkToolDamage(player.asEntity().getMainHandItem(), player.asEntity().getMainHandItem(), true);
    }
}
