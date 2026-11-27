package org.icannt.netherendingores.common.entity;

import java.util.EnumSet;

import org.icannt.netherendingores.Registration;
import org.icannt.netherendingores.common.block.InfestedNetherrackBlock;
import org.icannt.netherendingores.config.NeoConfig;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.EventHooks;

/**
 * Fire-immune Nether relative of the Silverfish. Spawns from mined Nether ores
 * and Infested Netherrack, briefly sets targets on fire on melee hit, wakes
 * nearby Infested Netherrack when hurt, and can burrow back into Netherrack.
 */
public class NetherfishEntity extends Monster {

    @Nullable
    private NetherfishWakeUpFriendsGoal friendsGoal;

    public NetherfishEntity(EntityType<? extends NetherfishEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    @Override
    protected void registerGoals() {
        this.friendsGoal = new NetherfishWakeUpFriendsGoal(this);
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ClimbOnTopOfPowderSnowGoal(this, this.level()));
        this.goalSelector.addGoal(3, this.friendsGoal);
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new NetherfishMergeWithNetherrackGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt) {
            int igniteSeconds = NeoConfig.NETHERFISH_IGNITE_SECONDS.get();
            if (igniteSeconds > 0) {
                target.igniteForTicks(igniteSeconds * 20);
            }
        }
        return hurt;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SILVERFISH_STEP, 0.15F, 0.9F);
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.85F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if ((source.getEntity() != null || source.is(DamageTypeTags.ALWAYS_TRIGGERS_SILVERFISH))
                && this.friendsGoal != null) {
            this.friendsGoal.notifyHurt();
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        this.yBodyRot = this.getYRot();
        super.tick();
    }

    @Override
    public void setYBodyRot(float yBodyRot) {
        this.setYRot(yBodyRot);
        super.setYBodyRot(yBodyRot);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        if (below.is(Blocks.NETHERRACK) || below.is(Registration.INFESTED_NETHERRACK.get())) {
            return 10.0F;
        }
        return super.getWalkTargetValue(pos, level);
    }

    private static final class NetherfishMergeWithNetherrackGoal extends RandomStrollGoal {

        @Nullable
        private Direction selectedDirection;
        private boolean doMerge;

        private NetherfishMergeWithNetherrackGoal(NetherfishEntity netherfish) {
            super(netherfish, 1.0D, 10);
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.mob.getTarget() != null) {
                return false;
            }
            if (!this.mob.getNavigation().isDone()) {
                return false;
            }
            RandomSource random = this.mob.getRandom();
            if (EventHooks.canEntityGrief(this.mob.level(), this.mob)
                    && random.nextInt(reducedTickDelay(10)) == 0) {
                this.selectedDirection = Direction.getRandom(random);
                BlockPos targetPos = BlockPos.containing(this.mob.getX(), this.mob.getY() + 0.5D, this.mob.getZ())
                        .relative(this.selectedDirection);
                if (this.mob.level().getBlockState(targetPos).is(Blocks.NETHERRACK)) {
                    this.doMerge = true;
                    return true;
                }
            }
            this.doMerge = false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.doMerge && super.canContinueToUse();
        }

        @Override
        public void start() {
            if (!this.doMerge) {
                super.start();
                return;
            }
            if (this.selectedDirection == null) {
                return;
            }
            LevelAccessor level = this.mob.level();
            BlockPos targetPos = BlockPos.containing(this.mob.getX(), this.mob.getY() + 0.5D, this.mob.getZ())
                    .relative(this.selectedDirection);
            if (level.getBlockState(targetPos).is(Blocks.NETHERRACK)) {
                level.setBlock(targetPos, Registration.INFESTED_NETHERRACK.get().defaultBlockState(), 3);
                this.mob.spawnAnim();
                this.mob.discard();
            }
        }
    }

    private static final class NetherfishWakeUpFriendsGoal extends Goal {

        private final NetherfishEntity netherfish;
        private int lookForFriends;

        private NetherfishWakeUpFriendsGoal(NetherfishEntity netherfish) {
            this.netherfish = netherfish;
        }

        private void notifyHurt() {
            if (this.lookForFriends == 0) {
                this.lookForFriends = this.adjustedTickDelay(20);
            }
        }

        @Override
        public boolean canUse() {
            return this.lookForFriends > 0;
        }

        @Override
        public void tick() {
            this.lookForFriends--;
            if (this.lookForFriends > 0) {
                return;
            }

            Level level = this.netherfish.level();
            RandomSource random = this.netherfish.getRandom();
            BlockPos origin = this.netherfish.blockPosition();

            for (int y = 0; y <= 5 && y >= -5; y = (y <= 0 ? 1 : 0) - y) {
                for (int x = 0; x <= 10 && x >= -10; x = (x <= 0 ? 1 : 0) - x) {
                    for (int z = 0; z <= 10 && z >= -10; z = (z <= 0 ? 1 : 0) - z) {
                        BlockPos pos = origin.offset(x, y, z);
                        BlockState state = level.getBlockState(pos);
                        if (state.getBlock() instanceof InfestedNetherrackBlock) {
                            if (EventHooks.canEntityGrief(level, this.netherfish)) {
                                level.destroyBlock(pos, true, this.netherfish);
                            } else {
                                level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), 3);
                            }

                            if (random.nextBoolean()) {
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
}
