# WereWolfPlugin / LG UHC

[![Crowdin](https://badges.crowdin.net/plugin-werewolf-uhc/localized.svg)](https://crowdin.com/project/plugin-werewolf-uhc)

This project is a minecraft spigot plugin to play UHC Werewolf.

# Versions de Minecraft

Un seul jar pour Spigot 1.8.8 et toutes les versions suivantes, numérotage 26.x compris. Tout ce qui change d'une
version à l'autre passe par l'API (`VersionUtils`, `UniversalMaterial`, `UniversalParticle`, `Sound`…) : ne pas
utiliser directement une constante ou une méthode Bukkit absente de la 1.8.8.

## Relief : forêts à la place des océans et des montagnes

- Jusqu'à la 1.17, les biomes sont remplacés au démarrage (BiomeMapping).
- À partir de la 1.18, le relief ne dépend plus du biome : le plugin le modifie en mémoire pendant la création de la
  carte (`ForestTerrain`). Rien à installer ni à redémarrer, et les autres mondes du serveur ne sont pas touchés.
- Une carte déjà générée avant la mise à jour du plugin garde son ancien relief : arrêter la partie ou recharger la
  carte en crée une nouvelle.
- En 1.18 et 1.18.1, les rivières restent.
- Si une version n'est pas reconnue, un avertissement s'affiche et la carte garde le relief normal.

Limites connues :

- avant la 1.14, le feu de camp est remplacé par un feu sur de la netherrack ;
- si l'enclume de saisie (AnvilGUI) ne gère pas encore une version, la sauvegarde reçoit un nom daté.

# Publier les parties sur un site

À la fin d'une partie, son récapitulatif est toujours enregistré dans `plugins/WereWolfPlugin/statistics/`. Le plugin peut
aussi le déposer dans un dépôt GitHub qui héberge le site des parties. C'est désactivé par défaut. Pour l'activer :

1. Sur GitHub, créer une clé d'accès (*fine-grained personal access token*) limitée au dépôt du site, avec la seule
   permission **Contents : Read and write**.
2. Compléter `plugins/WereWolfPlugin/config.yml`, puis redémarrer le serveur :

```yaml
publication:
  github_token: 'la clé'
  github_repository: 'compte/depot'
  site_url: 'https://adresse-du-site'
  minimum_players: 17
  minimum_duration: 3600 # secondes
```

La clé permet d'écrire dans le dépôt : ne pas partager ce fichier une fois rempli. Si l'envoi échoue, la console dit
pourquoi et la partie reste disponible en local.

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
