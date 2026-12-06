package fr.citizen.lames.entite;

import fr.citizen.lames.LameConfig;
import fr.citizen.lames.Registres;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Bloc de roche lancé par l'épée de Citizen : 15 PV + recul. Ne casse aucun bloc. */
public class RocheProjectile extends ThrowableItemProjectile {

    public RocheProjectile(EntityType<? extends RocheProjectile> type, Level level) {
        super(type, level);
    }

    public RocheProjectile(Level level, LivingEntity tireur) {
        super(Registres.ROCHE.get(), tireur, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.COBBLESTONE;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.015D;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && this.tickCount % 2 == 0) {
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                    getX(), getY(), getZ(), 0, 0, 0);
        }
        if (!level().isClientSide && this.tickCount > 80) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) return;
        Entity cible = result.getEntity();
        float degats = LameConfig.DEGATS.get().floatValue();
        boolean touche = cible.hurt(this.damageSources().indirectMagic(this, this.getOwner()), degats);
        if (touche && cible instanceof LivingEntity vivant) {
            Vec3 d = this.getDeltaMovement().normalize();
            vivant.knockback(0.9D, -d.x, -d.z);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) return;
        if (level() instanceof ServerLevel serveur) {
            Vec3 p = result.getLocation();
            serveur.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                    p.x, p.y, p.z, 40, 0.4, 0.4, 0.4, 0.15);
            serveur.sendParticles(ParticleTypes.POOF, p.x, p.y, p.z, 6, 0.3, 0.3, 0.3, 0.02);
            serveur.playSound(null, p.x, p.y, p.z, SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.5F, 0.6F);
            serveur.playSound(null, p.x, p.y, p.z, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.PLAYERS, 0.7F, 0.5F);
        }
        this.discard();
    }
}
