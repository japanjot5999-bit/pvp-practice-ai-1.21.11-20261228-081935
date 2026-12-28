package dev.pvppractice;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Random;
import java.util.UUID;

/** A deliberately imperfect sparring controller: delayed decisions, noisy aim, variable footwork and real whiffs. */
public final class BotBrain {
    public record Tuning(int reactionTicks, double missChance, double aimNoise, double movementSpeed,
                         double strafeStrength, double feintChance, double jumpChance,
                         double blockChance, double latencyJitter, float damage) {}

    private final ServerLevel world;
    private final FakePlayer bot;
    private final UUID owner;
    private final Tuning tuning;
    private final String kitId;
    private final Random random;
    private int ticks;
    private int nextAttack;
    private int pauseTicks;
    private int jumpTicks;
    private int reacquireTicks;
    private double jumpBaseY;
    private double orbit = 1.0;
    private double velocityX;
    private double velocityZ;
    private double confidence = 0.55;
    private float previousHealth;
    private Vec3 observedTarget;
    private ServerPlayer target;

    public BotBrain(ServerLevel world, FakePlayer bot, UUID owner, Tuning tuning, String kitId) {
        this.world = world;
        this.bot = bot;
        this.owner = owner;
        this.tuning = tuning;
        this.kitId = kitId;
        this.random = new Random(bot.getUUID().getMostSignificantBits() ^ bot.getUUID().getLeastSignificantBits());
        this.nextAttack = 10 + random.nextInt(10);
        this.previousHealth = bot.getHealth();
        this.jumpBaseY = bot.getY();
    }

    public ServerLevel world() { return world; }
    public FakePlayer bot() { return bot; }
    public UUID owner() { return owner; }

    public void tick() {
        ticks++;
        updateTarget();
        if (target == null) return;

        if (bot.getHealth() < previousHealth - 0.01F) {
            // Getting hit causes a short flinch and an evasive direction change.
            pauseTicks = Math.max(pauseTicks, 2 + random.nextInt(4));
            orbit *= -1.0;
            confidence = Math.max(0.12, confidence - 0.08);
        } else {
            confidence = Math.min(0.9, confidence + 0.0015);
        }
        previousHealth = bot.getHealth();

        Vec3 targetPosition = getObservedPosition();
        double dx = targetPosition.x - bot.getX();
        double dz = targetPosition.z - bot.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);

        double latency = tuning.latencyJitter() + BotFeatureCatalog.groupPower("simulation");
        int reaction = Math.max(3, (int) (tuning.reactionTicks() * (1.0 + latency)
            + BotFeatureCatalog.groupPower("tactics") * 18.0));
        boolean decisionFrame = ticks % reaction == 0 || pauseTicks > 0;
        if (!decisionFrame && random.nextDouble() < 0.72) {
            move(target, distance, dx, dz);
            return;
        }

        updateAim(target, dx, dz, distance);
        if (pauseTicks > 0) {
            pauseTicks--;
            move(target, distance, dx, dz);
            return;
        }

        updateShield(distance);
        move(target, distance, dx, dz);

        if (distance <= 3.25 && ticks >= nextAttack) {
            bot.swing(InteractionHand.MAIN_HAND);
            double miss = tuning.missChance()
                + BotFeatureCatalog.groupPower("aim") * 0.75
                + BotFeatureCatalog.groupPower("attack") * 0.45;
            if (BotFeatureCatalog.enabled("crosshair_miss")) miss += 0.06;
            if (BotFeatureCatalog.enabled("target_movement_miss")
                && target.getDeltaMovement().horizontalDistanceSqr() > 0.025) miss += 0.08;
            if (target.getDeltaMovement().horizontalDistanceSqr() > 0.06) miss += 0.05;
            miss = Mth.clamp(miss + random.nextDouble() * 0.10, 0.025, 0.78);

            float trueYaw = (float) (Math.toDegrees(Math.atan2(target.getZ() - bot.getZ(), target.getX() - bot.getX())) - 90.0);
            float yawError = Math.abs(Mth.wrapDegrees(trueYaw - bot.getYRot()));
            boolean cleanLine = yawError < (float) (22.0 + random.nextDouble() * 9.0);
            boolean inReach = distance < 3.05;
            boolean hit = random.nextDouble() > miss && cleanLine && inReach;

            if (hit) {
                float damage = (float) (tuning.damage() * (0.82 + random.nextDouble() * 0.34));
                target.hurt(world.damageSources().playerAttack(bot), damage);
                confidence = Math.min(1.0, confidence + 0.055);
            } else {
                // The visible swing remains a true whiff: no hidden damage is applied.
                pauseTicks = 2 + random.nextInt(5);
                confidence = Math.max(0.1, confidence - 0.025);
            }

            int jitter = (int) Math.round(random.nextGaussian() * 2.4 + BotFeatureCatalog.groupPower("simulation") * 8.0);
            nextAttack = ticks + Math.max(7, 10 + random.nextInt(10) + jitter);
            if (random.nextDouble() < tuning.feintChance() + BotFeatureCatalog.groupPower("tactics")) {
                pauseTicks += 2 + random.nextInt(4);
            }
            if (random.nextDouble() < BotFeatureCatalog.groupPower("defense") * 1.2) orbit *= -1.0;
        }
    }

    private void updateTarget() {
        if (ticks % 4 == 0 || target == null || !target.isAlive()) {
            target = world.players().stream()
                .filter(player -> player != bot && player.isAlive() && player.getUUID().equals(owner))
                .min(Comparator.comparingDouble(player -> player.distanceToSqr(bot)))
                .orElse(null);
            if (target == null) {
                reacquireTicks = 6 + random.nextInt(12);
                observedTarget = null;
            }
        }
        if (reacquireTicks > 0) reacquireTicks--;
    }

    private Vec3 getObservedPosition() {
        Vec3 actual = target.position().add(0, 0.85, 0);
        if (observedTarget == null) observedTarget = actual;
        int delay = 1 + (int) Math.round(BotFeatureCatalog.groupPower("simulation") * 10.0);
        if (ticks % delay == 0 && reacquireTicks == 0) {
            double follow = 0.34 + random.nextDouble() * 0.28;
            observedTarget = observedTarget.add(actual.subtract(observedTarget).scale(follow));
            if (random.nextDouble() < BotFeatureCatalog.groupPower("aim") * 0.25) {
                observedTarget = observedTarget.add((random.nextDouble() - 0.5) * 0.25, 0,
                    (random.nextDouble() - 0.5) * 0.25);
            }
        }
        return observedTarget;
    }

    private void updateAim(ServerPlayer target, double dx, double dz, double distance) {
        double aimNoise = tuning.aimNoise() + BotFeatureCatalog.groupPower("aim") * 0.55;
        double horizontalNoise = random.nextGaussian() * aimNoise * (distance < 2.0 ? 16.0 : 24.0);
        double verticalNoise = random.nextGaussian() * aimNoise * 9.0;
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0 + horizontalNoise);
        double verticalDelta = (target.getY() + target.getBbHeight() * 0.82) - (bot.getY() + 1.5) + verticalNoise * 0.02;
        float desiredPitch = (float) (-Math.toDegrees(Math.atan2(verticalDelta, Math.max(0.1, distance))));
        float yawDelta = Mth.wrapDegrees(desiredYaw - bot.getYRot());
        float turnLimit = (float) (2.5 + random.nextDouble() * 7.5 + BotFeatureCatalog.groupPower("simulation") * 22.0);
        bot.setYRot(bot.getYRot() + Mth.clamp(yawDelta, -turnLimit, turnLimit));
        bot.setYHeadRot(bot.getYRot());
        float pitchDelta = Mth.clamp(desiredPitch - bot.getXRot(), -5.5F, 5.5F);
        bot.setXRot(bot.getXRot() + pitchDelta);
    }

    private void updateShield(double distance) {
        boolean hasShield = bot.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND).is(Items.SHIELD);
        if (!hasShield) {
            bot.stopUsingItem();
            return;
        }
        double block = tuning.blockChance() + BotFeatureCatalog.groupPower("defense");
        if (distance < 3.5 && random.nextDouble() < block * 0.22) bot.startUsingItem(InteractionHand.OFF_HAND);
        else if (random.nextDouble() < 0.35) bot.stopUsingItem();
    }

    private void move(ServerPlayer target, double distance, double dx, double dz) {
        double length = Math.max(0.001, Math.sqrt(dx * dx + dz * dz));
        double nx = dx / length;
        double nz = dz / length;
        double forward = distance > 4.0 ? 1.0 : distance < 2.1 ? -0.38 : 0.10;

        if (random.nextDouble() < tuning.feintChance() * 0.32 + BotFeatureCatalog.groupPower("movement") * 0.15) {
            forward = -0.30;
        }
        if (BotFeatureCatalog.enabled("approach_stutter") && random.nextDouble() < 0.035) forward = 0;
        if (BotFeatureCatalog.enabled("distance_feint") && random.nextDouble() < 0.025) forward = -0.55;
        if (BotFeatureCatalog.enabled("micro_idle") && random.nextDouble() < 0.008) {
            velocityX *= 0.2;
            velocityZ *= 0.2;
            return;
        }
        if (random.nextDouble() < 0.028 + BotFeatureCatalog.groupPower("movement") * 0.06) orbit *= -1.0;

        double strafe = (random.nextDouble() * 2.0 - 1.0) * tuning.strafeStrength() * orbit;
        if (random.nextDouble() < BotFeatureCatalog.groupPower("movement") * 0.18) strafe *= 1.8;
        if (target.getHealth() < 7.0F && BotFeatureCatalog.enabled("retreat_low_health")) forward = -0.75;

        double speed = tuning.movementSpeed() * (0.68 + random.nextDouble() * 0.62);
        double desiredX = (nx * forward - nz * strafe) * speed;
        double desiredZ = (nz * forward + nx * strafe) * speed;
        velocityX = velocityX * 0.58 + desiredX * 0.42;
        velocityZ = velocityZ * 0.58 + desiredZ * 0.42;

        double y = bot.getY();
        if (jumpTicks <= 0 && random.nextDouble() < tuning.jumpChance() * 0.13 + BotFeatureCatalog.groupPower("movement") * 0.04) {
            jumpTicks = 9;
            jumpBaseY = bot.getY();
        }
        if (jumpTicks > 0) {
            double progress = (9.0 - jumpTicks) / 8.0;
            y = jumpBaseY + 1.05 * 4.0 * progress * (1.0 - progress);
            jumpTicks--;
        }
        if (target.getY() > y + 1.25) y = Math.min(target.getY(), y + 0.06);
        else if (target.getY() < y - 1.25) y = Math.max(target.getY(), y - 0.06);

        // A smoothed sub-block step avoids instant position snapping; the jump arc is visible.
        bot.setPos(bot.getX() + velocityX, y, bot.getZ() + velocityZ);
        if (random.nextDouble() < 0.012) {
            velocityX *= 0.25;
            velocityZ *= 0.25;
        }
    }
}
