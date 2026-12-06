package fr.citizen.lames.item;

import net.minecraft.ChatFormatting;

/** Les quatre pouvoirs des lames. */
public enum Mancie {
    HEMATOMANCIE("hematomancie", ChatFormatting.DARK_RED),
    PYROMANCIE("pyromancie", ChatFormatting.GOLD),
    LUMINOMANCIE("luminomancie", ChatFormatting.YELLOW),
    CITIZEN("citizen", ChatFormatting.GRAY);

    public final String id;
    public final ChatFormatting couleur;

    Mancie(String id, ChatFormatting couleur) {
        this.id = id;
        this.couleur = couleur;
    }

    public static Mancie parIndex(int i) {
        Mancie[] v = values();
        return (i >= 0 && i < v.length) ? v[i] : HEMATOMANCIE;
    }
}
