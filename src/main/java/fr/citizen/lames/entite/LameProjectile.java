package fr.citizen.lames.entite;

import fr.citizen.lames.LameConfig;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Lame d'énergie en forme de croissant (sang ou feu). Vole en ligne droite, sans gravité,
 * pendant 1,5 s maximum. Retire {@link LameConfig#DEGATS} PV à la première créature touchée.
 */
public class LameProjectile extends Projectile {
    public static final byte SANG = 0;
    public static final byte FEU = 1;

    private static final EntityDataAccessor<Byte> TYPE =
            SynchedEntityData.defineId(LameProjectile.class, EntityDataSerializers.BYTE);
    private static final int DUREE_MAX = 30;

    private static final DustParticleOptions SANG_FONCE = new DustParticleOptions(new Vector3f(0.45F, 0.0F, 0.03F), 1.8F);
    private static final DustParticleOptions SANG_VIF = new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.08F), 1.4F);

    public LameProjectile(EntityType<? extends LameProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TYPE, SANG);
    }

    public void setTypeLame(byte type) {
        this.entityData.set(TYPE, type);
    }

    public byte getTypeLame() {
        return this.entityData.get(TYPE);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide && this.tickCount > DUREE_MAX) {
            this.discard();
            return;
        }

        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            this.onHit(hit);
            if (this.isRemoved()) return;
        }

        Vec3 mv = this.getDeltaMovement();
        this.setPos(this.getX() + mv.x, this.getY() + mv.y, this.getZ() + mv.z);
        ProjectileUtil.rotateTowardsMovement(this, 0.5F);

        if (level().isClientSide) {
            dessinerCroissant(mv);
        }
    }

    /** Particules en arc de cercle perpendiculaire à la trajectoire. */
    private void dessinerCroissant(Vec3 mv) {
        if (mv.lengthSqr() < 1.0E-6) return;
        Vec3 dir = mv.normalize();
        Vec3 cote = dir.cross(new Vec3(0, 1, 0));
        if (cote.lengthSqr() < 1.0E-4) cote = new Vec3(1, 0, 0);
        cote = cote.normalize();

        boolean feu = getTypeLame() == FEU;
        for (int i = -5; i <= 5; i++) {
            double t = i / 5.0D;
            Vec3 p = this.position()
                    .add(cote.scale(t * 0.9D))
                    .subtract(dir.scale(t * t * 0.45D))
                    .add(0, this.getBbHeight() / 2.0D, 0);
            ParticleOptions part;
            if (feu) {
                part = (Math.abs(i) <= 2) ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME;
            } else {
                part = (Math.abs(i) <= 2) ? SANG_VIF : SANG_FONCE;
            }
            level().addParticle(part, p.x, p.y, p.z, 0, 0, 0);
        }
        if (feu && random.nextInt(3) == 0) {
            level().addParticle(ParticleTypes.LAVA, getX(), getY(), getZ(), 0, 0, 0);
        }
        if (!feu && random.nextInt(2) == 0) {
            level().addParticle(SANG_FONCE, getX(), getY() - 0.1, getZ(), 0, -0.05, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) return;
        Entity cible = result.getEntity();
        Entity tireur = this.getOwner();
        float degats = LameConfig.DEGATS.get().floatValue();
        cible.hurt(this.damageSources().indirectMagic(this, tireur), degats);
        if (getTypeLame() == FEU) {
            cible.igniteForSeconds(4.0F);
        }
        impact(result.getLocation());
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (level().isClientSide) return;
        impact(result.getLocation());
        this.discard();
    }

    private void impact(Vec3 pos) {
        if (!(level() instanceof ServerLevel serveur)) return;
        if (getTypeLame() == FEU) {
            serveur.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 30, 0.4, 0.4, 0.4, 0.08);
            serveur.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, 8, 0.3, 0.3, 0.3, 0.02);
            serveur.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        } else {
            serveur.sendParticles(SANG_VIF, pos.x, pos.y, pos.z, 30, 0.4, 0.4, 0.4, 0.0);
            serveur.sendParticles(SANG_FONCE, pos.x, pos.y, pos.z, 20, 0.5, 0.2, 0.5, 0.0);
            serveur.playSound(null, pos.x, pos.y, pos.z, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.PLAYERS, 1.2F, 0.5F);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("TypeLame", getTypeLame());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setTypeLame(tag.getByte("TypeLame"));
    }
}
