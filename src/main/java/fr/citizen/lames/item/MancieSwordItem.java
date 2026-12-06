package fr.citizen.lames.item;

import fr.citizen.lames.LameConfig;
import fr.citizen.lames.Registres;
import fr.citizen.lames.entite.LameProjectile;
import fr.citizen.lames.entite.RocheProjectile;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.function.Consumer;

/**
 * Épée légendaire : clic droit = coup spécial (15 PV par défaut, ignore l'armure).
 * Ne casse jamais : à 1 point de durabilité elle devient « émoussée » et doit être
 * entretenue à l'enclume par un forgeron avec une pierre d'entretien.
 */
public class MancieSwordItem extends SwordItem {
    private final Mancie mancie;

    public MancieSwordItem(Mancie mancie, Item.Properties props) {
        super(Registres.TIER_LEGENDAIRE, props);
        this.mancie = mancie;
    }

    public Mancie getMancie() {
        return mancie;
    }

    public static boolean estEmoussee(ItemStack stack) {
        return stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }

    // ---------------------------------------------------------------- Coup spécial
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (estEmoussee(stack)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.citizenlames.emoussee")
                        .withStyle(ChatFormatting.RED), true);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serveur) {
            switch (mancie) {
                case HEMATOMANCIE -> lancerLame(serveur, player, LameProjectile.SANG);
                case PYROMANCIE -> lancerLame(serveur, player, LameProjectile.FEU);
                case LUMINOMANCIE -> rayonDeLumiere(serveur, player);
                case CITIZEN -> lancerRoche(serveur, player);
            }
            int cout = LameConfig.COUT_DURABILITE.get();
            if (cout > 0 && !player.getAbilities().instabuild) {
                stack.hurtAndBreak(cout, player, LivingEntity.getSlotForHand(hand));
            }
        }

        int recharge = LameConfig.RECHARGE_SECONDES.get() * 20;
        if (recharge > 0) {
            player.getCooldowns().addCooldown(this, recharge);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static void lancerLame(ServerLevel level, Player player, byte type) {
        LameProjectile lame = new LameProjectile(Registres.LAME.get(), level);
        lame.setOwner(player);
        lame.setTypeLame(type);
        lame.setPos(player.getX(), player.getEyeY() - 0.35D, player.getZ());
        lame.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.6F, 0.0F);
        level.addFreshEntity(lame);

        if (type == LameProjectile.FEU) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.9F);
        } else {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 0.6F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.HONEY_BLOCK_BREAK, SoundSource.PLAYERS, 1.0F, 0.5F);
        }
    }

    private static void lancerRoche(ServerLevel level, Player player) {
        RocheProjectile roche = new RocheProjectile(level, player);
        roche.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 0.0F);
        level.addFreshEntity(roche);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.2F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.5F);
    }

    /** Rayon instantané : touche la première créature visée, s'arrête sur les blocs. */
    private static void rayonDeLumiere(ServerLevel level, Player player) {
        double portee = LameConfig.PORTEE_RAYON.get();
        Vec3 depart = player.getEyePosition();
        Vec3 regard = player.getLookAngle();
        Vec3 fin = depart.add(regard.scale(portee));

        BlockHitResult bloc = level.clip(new ClipContext(depart, fin,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (bloc.getType() != HitResult.Type.MISS) {
            fin = bloc.getLocation();
        }

        AABB zone = player.getBoundingBox().expandTowards(fin.subtract(depart)).inflate(1.0D);
        EntityHitResult touche = ProjectileUtil.getEntityHitResult(level, player, depart, fin, zone,
                e -> !e.isSpectator() && e.isPickable() && e != player);
        if (touche != null) {
            fin = touche.getLocation();
        }

        // Tracé du rayon
        Vec3 trajet = fin.subtract(depart);
        double longueur = trajet.length();
        Vec3 pas = trajet.normalize().scale(0.35D);
        Vec3 p = depart.add(regard.scale(0.8D)).subtract(0, 0.2D, 0);
        DustParticleOptions or = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.45F), 1.3F);
        for (double d = 0.8D; d < longueur; d += 0.35D) {
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
            level.sendParticles(or, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
            p = p.add(pas);
        }
        level.sendParticles(ParticleTypes.FLASH, fin.x, fin.y, fin.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.END_ROD, fin.x, fin.y, fin.z, 25, 0.3, 0.3, 0.3, 0.15);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 1.0F, 1.6F);
        level.playSound(null, fin.x, fin.y, fin.z,
                SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.5F, 1.4F);

        if (touche != null) {
            Entity cible = touche.getEntity();
            float degats = LameConfig.DEGATS.get().floatValue();
            if (cible.hurt(level.damageSources().indirectMagic(player, player), degats)
                    && cible instanceof LivingEntity vivant) {
                vivant.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
            }
        }
    }

    // ---------------------------------------------------------------- Ne casse jamais
    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        int restant = stack.getMaxDamage() - 1 - stack.getDamageValue();
        return Math.max(0, Math.min(amount, restant));
    }

    // ---------------------------------------------------------------- Infobulle
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.citizenlames." + mancie.id).withStyle(mancie.couleur));
        tooltip.add(Component.translatable("tooltip.citizenlames.coup_special",
                formatDegats(degatsConfig()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.citizenlames.legendaire").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        if (estEmoussee(stack)) {
            tooltip.add(Component.translatable("tooltip.citizenlames.emoussee").withStyle(ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("tooltip.citizenlames.entretien").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static double degatsConfig() {
        try {
            return LameConfig.DEGATS.get();
        } catch (IllegalStateException pasEncoreCharge) {
            return 15.0D;
        }
    }

    private static String formatDegats(double d) {
        return d == Math.floor(d) ? String.valueOf((int) d) : String.valueOf(d);
    }
}
