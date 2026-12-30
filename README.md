# WereWolfPlugin / LG UHC

[![Crowdin](https://badges.crowdin.net/plugin-werewolf-uhc/localized.svg)](https://crowdin.com/project/plugin-werewolf-uhc)

This project is a minecraft spigot plugin to play UHC Werewolf.

# Versions de Minecraft

Un seul jar pour Spigot 1.8.8 et toutes les versions suivantes, numérotage 26.x compris. Tout ce qui change d'une
version à l'autre passe par l'API (`VersionUtils`, `UniversalMaterial`, `UniversalParticle`, `Sound`…) : ne pas
utiliser directement une constante ou une méthode Bukkit absente de la 1.8.8.

## Relief : forêts à la place des océans et des montagnes

- Jusqu'à la 1.17, les biomes sont remplacés au démarrage (BiomeMapping).
- À partir de la 1.18, le plugin installe un datapack dans `world/datapacks/werewolf-terrain`. **Au premier lancement,
  il faut redémarrer le serveur une fois** : la carte est ensuite recréée avec le nouveau relief. Le datapack agit sur
  tous les mondes normaux du serveur ; pour s'en passer, `/datapack disable "file/werewolf-terrain"`.
- En 1.18 et 1.18.1, les rivières restent.
- En 26.x, le datapack n'a pas été essayé : il ne s'installe que si `force_terrain` vaut `true` dans `config.yml`.
- Avant de passer un serveur de la 1.18-1.20.1 à la 26.3 ou plus, supprimer ce dossier.

Limites connues :

- avant la 1.14, le feu de camp est remplacé par un feu sur de la netherrack ;
- 26.x : adapté d'après la documentation de Spigot, pas encore essayé sur un vrai serveur ;
- si l'enclume de saisie (AnvilGUI) ne gère pas encore une version, la sauvegarde reçoit un nom daté.

# Découvrez l'API du plugin ici

<https://github.com/Ph1Lou/WereWolfAPI>

# Librairies used

<https://github.com/MrMicky-FR/FastBoard>  
<https://github.com/MinusKube/SmartInvs>  
<https://github.com/WesJD/AnvilGUI>  
<https://www.spigotmc.org/>  
<https://github.com/Mezy/BiomeMapping>  

## License

This project is licensed under the GNU Affero General Public License v3.0 - see the [LICENSE](LICENSE) file for details
