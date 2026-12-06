package fr.citizen.lames;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * Citizen Lames : quatre épées légendaires (Hématomancie, Pyromancie, Luminomancie, Citizen).
 * Aucune recette : obtenues uniquement par /give. Réparées à l'enclume avec la pierre d'entretien du forgeron.
 */
@Mod(CitizenLames.MODID)
public class CitizenLames {
    public static final String MODID = "citizenlames";

    public CitizenLames(IEventBus modBus, ModContainer container) {
        Registres.ITEMS.register(modBus);
        Registres.ENTITES.register(modBus);
        Registres.ONGLETS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, LameConfig.SPEC);
    }
}
