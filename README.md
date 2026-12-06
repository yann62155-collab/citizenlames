# Citizen Lames (citizenlames)

Mod NeoForge 21.1.215 / Minecraft 1.21.1 / Java 21 pour le serveur Citizen.

## Les 4 lames (aucune recette, /give uniquement)
| Commande | Coup spécial (clic droit) |
|---|---|
| `/give <joueur> citizenlames:epee_hematomancie` | Lame de sang en croissant, 15 PV |
| `/give <joueur> citizenlames:epee_pyromancie` | Lame de feu en croissant, 15 PV + enflamme 4 s |
| `/give <joueur> citizenlames:epee_luminomancie` | Rayon de lumière instantané (24 blocs), 15 PV + surbrillance 3 s |
| `/give <joueur> citizenlames:epee_citizen` | Bloc de roche lancé, 15 PV + recul |

- 15 PV = 7,5 cœurs, **l'armure ne réduit pas** ces dégâts. Touche aussi les joueurs (si le PvP est activé).
- Recharge 5 s, coût 5 de durabilité par coup spécial.
- Dégâts au corps à corps = épée en netherite (8). 2500 de durabilité, résiste à la lave, enchantable.
- Les lames **ne cassent jamais** : à 1 de durabilité elles sont « émoussées » (coup spécial bloqué).

## Entretien par les forgerons
Enclume + `citizenlames:pierre_entretien` (25 % de durabilité par pierre).
Recette de la pierre (2 pierres) : pierre lisse / lingot de fer / pierre lisse, puis pierre lisse / cuir / pierre lisse.
→ Ajouter `citizenlames:pierre_entretien` à la liste Forgeron de citizenmetiers pour que seuls les forgerons puissent la fabriquer.

## Réglages
`config/citizenlames-common.toml` : degats, recharge_secondes, cout_durabilite, portee_rayon.

## Compilation
Pousser sur GitHub : le workflow `.github/workflows/build.yml` compile et publie le .jar dans une Release.
