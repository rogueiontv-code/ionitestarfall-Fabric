package com.rogueion.ionitestarfall.starfall;

import java.util.EnumSet;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.rogueion.ionitestarfall.IoniteStarfall;

public class StarfallSentinel extends Monster {
	private static final byte ATTACK_EVENT = 4;
	public static final int ATTACK_TICKS = 12;
	private static final int SLAM_COOLDOWN_TICKS = 160; // 8 seconds
	private static final double SLAM_RADIUS = 4.0;
	private static final float SLAM_DAMAGE = 10.0F;

	private static final int ENRAGED_SLAM_COOLDOWN_TICKS = 80;
	private static final int XP_REWARD = 100;
	public static final int RISE_TICKS = 60;
	public static final int DEATH_TICKS = 60;

	private static final EntityDataAccessor<Integer> RISING =
			SynchedEntityData.defineId(StarfallSentinel.class, EntityDataSerializers.INT);

	private final ServerBossEvent bossBar;
	private boolean enraged;
	private int attackTicks;

	private static final byte LEAP_EVENT = 100;
	private static final byte IMPACT_EVENT = 101;

	// Server: ticks until the next leap. Client: what the arms are doing.
	private int slamCooldown = 100;
	private int raisedTicks;
	private int impactTicks;

	public StarfallSentinel(EntityType<? extends StarfallSentinel> type, Level level) {
		super(type, level);
		this.bossBar = new ServerBossEvent(
				Mth.createInsecureUUID(level.getRandom()),
				Component.translatable("entity.ionitestarfall.starfall_sentinel"),
				BossEvent.BossBarColor.GREEN,
				BossEvent.BossBarOverlay.PROGRESS);
		setPersistenceRequired();
		this.xpReward = XP_REWARD;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 100.0)
				.add(Attributes.ATTACK_DAMAGE, 8.0)
				.add(Attributes.ATTACK_KNOCKBACK, 1.5)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
				.add(Attributes.MOVEMENT_SPEED, 0.23)
				.add(Attributes.FOLLOW_RANGE, 32.0)
				.add(Attributes.STEP_HEIGHT, 1.0)
				.add(Attributes.FALL_DAMAGE_MULTIPLIER, 0.0); // its own leaps don't hurt it
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(RISING, 0);
	}

	/** Climb out of the ground. It can't move or be hurt until it is up. */
	public void startRising() {
		entityData.set(RISING, RISE_TICKS);
	}

	public int getRiseTicks() {
		return entityData.get(RISING);
	}

	public boolean isEnraged() {
		return getHealth() <= getMaxHealth() / 2.0F;
	}

	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || getRiseTicks() > 0;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		// Commands like /kill still work while it is rising.
		if (getRiseTicks() > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}

		return super.hurtServer(level, source, amount);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new LeapSlamGoal());
		goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
		goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0F));
		goalSelector.addGoal(5, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		level.broadcastEntityEvent(this, ATTACK_EVENT);
		return super.doHurtTarget(level, target);
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == ATTACK_EVENT) {
			attackTicks = ATTACK_TICKS;
		} else if (id == LEAP_EVENT) {
			raisedTicks = 40;
		} else if (id == IMPACT_EVENT) {
			raisedTicks = 0;
			impactTicks = 10;
		} else {
			super.handleEntityEvent(id);
		}
	}

	public int getAttackTicks() {
		return attackTicks;
	}

	public boolean armsRaised() {
		return raisedTicks > 0;
	}

	public boolean armsSlammed() {
		return impactTicks > 0;
	}

	@Override
	public void aiStep() {
		super.aiStep();

		if (attackTicks > 0) {
			attackTicks--;
		}

		if (slamCooldown > 0) {
			slamCooldown--;
		}

		if (raisedTicks > 0) {
			raisedTicks--;
		}

		if (impactTicks > 0) {
			impactTicks--;
		}

		if (level() instanceof ServerLevel serverLevel && isAlive()) {
			tickRising(serverLevel);
			tickEnrage(serverLevel);
		}
	}

	private void tickRising(ServerLevel level) {
		int rising = getRiseTicks();

		if (rising <= 0) {
			return;
		}

		entityData.set(RISING, rising - 1);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(blockPosition().below())),
				getX(), getY() + 0.1, getZ(), 12, 0.8, 0.1, 0.8, 0.1);

		if (rising == 1) {
			level.playSound(null, blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.0F, 1.0F);
		}
	}

	private void tickEnrage(ServerLevel level) {
		if (enraged || !isEnraged()) {
			return;
		}

		enraged = true;
		slamCooldown = Math.min(slamCooldown, ENRAGED_SLAM_COOLDOWN_TICKS);
		bossBar.setColor(BossEvent.BossBarColor.PURPLE);

		AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);

		if (speed != null) {
			speed.addOrUpdateTransientModifier(new AttributeModifier(
					IoniteStarfall.id("enraged"), 0.35, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}

		level.playSound(null, blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.5F, 1.3F);
		level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.4, getZ(), 50, 0.6, 0.8, 0.6, 0.2);
	}

	/** Stay around long enough to kneel and sink, then burst apart. */
	@Override
	protected void tickDeath() {
		deathTime++;

		if (!(level() instanceof ServerLevel level) || isRemoved()) {
			return;
		}

		bossBar.setProgress(0.0F);

		if (deathTime == 1) {
			level.playSound(null, blockPosition(), SoundEvents.WARDEN_DEATH, SoundSource.HOSTILE, 1.5F, 0.8F);
		}

		if (deathTime % 4 == 0) {
			level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0, getZ(), 8, 0.6, 0.6, 0.6, 0.08);
		}

		if (deathTime >= DEATH_TICKS) {
			level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.5, getZ(), 6, 0.8, 0.4, 0.8, 0.0);
			remove(RemovalReason.KILLED);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		bossBar.setProgress(getHealth() / getMaxHealth());
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossBar.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossBar.removePlayer(player);
	}

	private void slam(ServerLevel level) {
		level.broadcastEntityEvent(this, IMPACT_EVENT);
		level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5F, 0.5F);
		level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.2, getZ(), 8, 1.8, 0.1, 1.8, 0.0);
		level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.2, getZ(), 60, 2.5, 0.1, 2.5, 0.15);

		for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(SLAM_RADIUS, 2.0, SLAM_RADIUS))) {
			if (player.isCreative() || player.isSpectator()) {
				continue;
			}

			// Throw them up and away. hurtServer sends the new motion to the player.
			Vec3 away = player.position().subtract(position()).multiply(1.0, 0.0, 1.0).normalize();
			player.push(away.x * 0.8, 0.6, away.z * 0.8);
			player.hurtServer(level, damageSources().mobAttack(this), SLAM_DAMAGE);
		}
	}

	/** Every few seconds, jump at the target and hit the ground where it lands. */
	private class LeapSlamGoal extends Goal {
		private int ticks;
		private boolean landed;

		LeapSlamGoal() {
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = getTarget();

			if (slamCooldown > 0 || target == null || !target.isAlive() || !onGround()) {
				return false;
			}

			double distance = distanceTo(target);
			return distance >= 3.0 && distance <= 12.0;
		}

		@Override
		public boolean canContinueToUse() {
			return !landed;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			ticks = 0;
			landed = false;
			getNavigation().stop();

			Vec3 gap = getTarget().position().subtract(position()).multiply(1.0, 0.0, 1.0);
			// The jump lasts about a second, which carries roughly nine times the starting speed.
			Vec3 push = gap.scale(1.0 / 9.0);

			if (push.length() > 1.2) {
				push = push.normalize().scale(1.2);
			}

			setDeltaMovement(push.x, 0.8, push.z);
			level().broadcastEntityEvent(StarfallSentinel.this, LEAP_EVENT);
		}

		@Override
		public void tick() {
			ticks++;

			// Give it a few ticks to leave the ground. The time limit covers water and ledges.
			if (ticks > 5 && (onGround() || ticks > 40) && level() instanceof ServerLevel serverLevel) {
				slam(serverLevel);
				landed = true;
			}
		}

		@Override
		public void stop() {
			slamCooldown = isEnraged() ? ENRAGED_SLAM_COOLDOWN_TICKS : SLAM_COOLDOWN_TICKS;
		}
	}
}
