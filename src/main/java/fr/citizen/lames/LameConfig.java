package fr.citizen.lames;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Fichier config/citizenlames-common.toml */
public final class LameConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue DEGATS;
    public static final ModConfigSpec.IntValue RECHARGE_SECONDES;
    public static final ModConfigSpec.IntValue COUT_DURABILITE;
    public static final ModConfigSpec.IntValue PORTEE_RAYON;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("coup_special");
        DEGATS = b.comment("PV retirés par un coup spécial (15 = 7,5 cœurs). Ignore l'armure.")
                .defineInRange("degats", 15.0D, 1.0D, 1000.0D);
        RECHARGE_SECONDES = b.comment("Temps de recharge du coup spécial, en secondes.")
                .defineInRange("recharge_secondes", 5, 0, 600);
        COUT_DURABILITE = b.comment("Durabilité perdue à chaque coup spécial.")
                .defineInRange("cout_durabilite", 5, 0, 1000);
        PORTEE_RAYON = b.comment("Portée (en blocs) du rayon de lumière de l'épée de Luminomancie.")
                .defineInRange("portee_rayon", 24, 4, 64);
        b.pop();
        SPEC = b.build();
    }

    private LameConfig() {}
}
