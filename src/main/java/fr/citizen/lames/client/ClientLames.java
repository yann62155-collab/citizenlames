package fr.citizen.lames.client;

import fr.citizen.lames.CitizenLames;
import fr.citizen.lames.Registres;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = CitizenLames.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientLames {

    @SubscribeEvent
    public static void rendus(EntityRenderersEvent.RegisterRenderers event) {
        // Les lames de sang et de feu sont dessinées uniquement avec des particules.
        event.registerEntityRenderer(Registres.LAME.get(), NoopRenderer::new);
        // La roche s'affiche comme un gros bloc de pierre.
        event.registerEntityRenderer(Registres.ROCHE.get(), ctx -> new ThrownItemRenderer<>(ctx, 2.5F, false));
    }

    private ClientLames() {}
}
