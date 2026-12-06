package fr.citizen.lames;

import fr.citizen.lames.entite.LameProjectile;
import fr.citizen.lames.entite.RocheProjectile;
import fr.citizen.lames.item.Mancie;
import fr.citizen.lames.item.MancieSwordItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Registres {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CitizenLames.MODID);
    public static final DeferredRegister<EntityType<?>> ENTITES =
            DeferredRegister.create(Registries.ENTITY_TYPE, CitizenLames.MODID);
    public static final DeferredRegister<CreativeModeTab> ONGLETS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CitizenLames.MODID);

    // ---- Objet de forgeron (seul objet craftable du mod) ----
    public static final DeferredItem<Item> PIERRE_ENTRETIEN =
            ITEMS.registerSimpleItem("pierre_entretien", new Item.Properties().stacksTo(16));

    /** Matériau légendaire : 2500 de durabilité, dégâts type netherite, réparation = pierre d'entretien. */
    public static final Tier TIER_LEGENDAIRE = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2500, 9.0F, 4.0F, 15,
            () -> Ingredient.of(PIERRE_ENTRETIEN.get()));

    // ---- Les 4 lames (aucune recette : /give uniquement) ----
    public static final DeferredItem<MancieSwordItem> EPEE_HEMATOMANCIE =
            ITEMS.register("epee_hematomancie", () -> new MancieSwordItem(Mancie.HEMATOMANCIE, proprietes()));
    public static final DeferredItem<MancieSwordItem> EPEE_PYROMANCIE =
            ITEMS.register("epee_pyromancie", () -> new MancieSwordItem(Mancie.PYROMANCIE, proprietes()));
    public static final DeferredItem<MancieSwordItem> EPEE_LUMINOMANCIE =
            ITEMS.register("epee_luminomancie", () -> new MancieSwordItem(Mancie.LUMINOMANCIE, proprietes()));
    public static final DeferredItem<MancieSwordItem> EPEE_CITIZEN =
            ITEMS.register("epee_citizen", () -> new MancieSwordItem(Mancie.CITIZEN, proprietes()));

    private static Item.Properties proprietes() {
        return new Item.Properties()
                .attributes(SwordItem.createAttributes(TIER_LEGENDAIRE, 3, -2.4F))
                .rarity(Rarity.EPIC)
                .fireResistant();
    }

    // ---- Projectiles ----
    public static final DeferredHolder<EntityType<?>, EntityType<LameProjectile>> LAME =
            ENTITES.register("lame_mancie", () -> EntityType.Builder
                    .<LameProjectile>of(LameProjectile::new, MobCategory.MISC)
                    .sized(0.8F, 0.5F)
                    .clientTrackingRange(6)
                    .updateInterval(5)
                    .build("lame_mancie"));

    public static final DeferredHolder<EntityType<?>, EntityType<RocheProjectile>> ROCHE =
            ENTITES.register("roche_citizen", () -> EntityType.Builder
                    .<RocheProjectile>of(RocheProjectile::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F)
                    .clientTrackingRange(6)
                    .updateInterval(5)
                    .build("roche_citizen"));

    // ---- Onglet créatif (visible par les admins en créatif) ----
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ONGLET =
            ONGLETS.register("lames", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.citizenlames"))
                    .icon(() -> new ItemStack(EPEE_CITIZEN.get()))
                    .displayItems((params, out) -> {
                        out.accept(EPEE_HEMATOMANCIE);
                        out.accept(EPEE_PYROMANCIE);
                        out.accept(EPEE_LUMINOMANCIE);
                        out.accept(EPEE_CITIZEN);
                        out.accept(PIERRE_ENTRETIEN);
                    })
                    .build());

    private Registres() {}
}
