# WereWolfPlugin / LG UHC

[![Crowdin](https://badges.crowdin.net/plugin-werewolf-uhc/localized.svg)](https://crowdin.com/project/plugin-werewolf-uhc)

This project is a minecraft spigot plugin to play UHC Werewolf.

# Versions de Minecraft

Un seul jar pour Spigot 1.8.8 et toutes les versions suivantes, numérotage 26.x compris. Tout ce qui change d'une
version à l'autre passe par l'API (`VersionUtils`, `UniversalMaterial`, `UniversalParticle`, `Sound`…) : ne pas
utiliser directement une constante ou une méthode Bukkit absente de la 1.8.8.

Limites connues :

- le remplacement des océans et montagnes par des forêts (BiomeMapping) s'arrête à la 1.19.4 ;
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
