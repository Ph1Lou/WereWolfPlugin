package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.UniversalEnchantment;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.UpdatePlayerNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.utils.EnchantmentEvent;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Furnace;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.Zombie;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.basekeys.ScenarioBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Scénarios, regroupés par sujet pour limiter le nombre de parties.
 * Les joueurs flottent en l'air : les blocs se posent à côté d'eux sans dépendre du relief.
 */
public class ScenariosTest {

    private static final ItemStack PIOCHE = new ItemStack(Material.IRON_PICKAXE);

    /* ---------- Blocs ---------- */

    @WereWolfTest(joueurs = 3)
    public void minage(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest mineur) {
        activer(partie, CUT_CLEAN, DIAMOND_LIMIT, NO_EXTRA_STONES, VANILLA_PLUS, XP_BOOST);
        List<Material> butin = suivreLesObjets(partie);
        partie.faire(() -> {
            verifierMinage(mineur, butin, new ItemStack(Material.IRON_ORE), Material.IRON_INGOT);
            verifierMinage(mineur, butin, new ItemStack(Material.GOLD_ORE), Material.GOLD_INGOT);
            verifierMinage(mineur, butin, new ItemStack(Material.COAL_ORE), Material.TORCH);
            verifierMinage(mineur, butin, UniversalMaterial.GRANITE.getStack(), Material.COBBLESTONE);

            butin.clear();
            Block fer = poser(mineur, new ItemStack(Material.IRON_ORE));
            casser(mineur, fer, new ItemStack(Material.STICK));
            verifier(butin.isEmpty() && fer.getType() == Material.IRON_ORE, "Le fer est cuit sans la bonne pioche : " + butin);
            fer.setType(Material.AIR);

            partie.jeu().getConfig().setValue(IntValueBase.DIAMOND_LIMIT, 2);
            for (int i = 1; i <= 2; i++) {
                butin.clear();
                Block diamant = poser(mineur, new ItemStack(Material.DIAMOND_ORE));
                casser(mineur, diamant, PIOCHE);
                verifier(butin.isEmpty() && diamant.getType() == Material.DIAMOND_ORE, "Le diamant n°" + i + " est refusé");
                diamant.setType(Material.AIR);
            }
            verifierMinage(mineur, butin, new ItemStack(Material.DIAMOND_ORE), Material.GOLD_INGOT);

            partie.jeu().getConfig().setValue(IntValueBase.FLINT_RATE, 100);
            verifierMinage(mineur, butin, new ItemStack(Material.GRAVEL), Material.FLINT);
            partie.jeu().getConfig().setValue(IntValueBase.FLINT_RATE, 0);
            verifierMinage(mineur, butin, new ItemStack(Material.GRAVEL), Material.GRAVEL);

            partie.jeu().getConfig().setValue(IntValueBase.APPLE_RATE, 100);
            butin.clear();
            Bukkit.getPluginManager().callEvent(new LeavesDecayEvent(poser(mineur, UniversalMaterial.OAK_LEAVES.getStack())));
            verifier(butin.equals(Collections.singletonList(Material.APPLE)), "Butin des feuilles : " + butin);

            partie.jeu().getConfig().setValue(IntValueBase.XP_BOOST, 500);
            Block terre = poser(mineur, new ItemStack(Material.DIRT));
            int experience = casser(mineur, terre, PIOCHE).getExpToDrop();
            verifier(experience == 50, "Expérience : " + experience + " au lieu de 5 fois 10");
            terre.setType(Material.AIR);
        });
    }

    @WereWolfTest(joueurs = 3)
    public void arbresFoursEtBlocsPoses(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest joueur) {
        activer(partie, TIMBER, FAST_SMELTING, AUTO_BREAK);
        List<Block> tronc = partie.surServeur(() -> {
            Block bas = bloc(joueur);
            List<Block> blocs = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                Block bois = bas.getLocation().add(0, i, 0).getBlock();
                bois.setType(UniversalMaterial.OAK_LOG.getType());
                blocs.add(bois);
            }
            return blocs;
        });
        partie.faire(() -> casser(joueur, tronc.get(0), PIOCHE));
        partie.laisserPasser(1);
        verifier(partie.surServeur(() -> tronc.stream().allMatch(bois -> UniversalMaterial.isLog(bois.getType()))), "L'arbre tombe une fois le PvP activé");
        partie.faire(() -> {
            partie.jeu().getConfig().setTimerValue(TimerBase.PVP, 600);
            casser(joueur, tronc.get(0), PIOCHE);
        });
        partie.attendre("la chute de l'arbre", () -> tronc.stream().allMatch(bois -> bois.getType() == Material.AIR));

        Block pose = partie.surServeur(() -> {
            Block bloc = poser(joueur, new ItemStack(Material.COBBLESTONE));
            declarerPose(joueur, bloc);
            return bloc;
        });
        partie.faire(() -> {
            Block four = pose.getLocation().add(0, 0, -2).getBlock();
            four.setType(UniversalMaterial.FURNACE.getType());
            declarerPose(joueur, four);
            String attendu = Material.getMaterial("BLAST_FURNACE") == null ? "FURNACE" : "BLAST_FURNACE";
            verifier(four.getType().name().equals(attendu), "Four posé : " + four.getType());
            four.setType(Material.AIR);
        });

        Block four = partie.surServeur(() -> bloc(joueur).getLocation().add(0, 0, 2).getBlock());
        partie.faire(() -> {
            four.setType(UniversalMaterial.FURNACE.getType());
            FurnaceInventory contenu = ((Furnace) four.getState()).getInventory();
            contenu.setFuel(new ItemStack(Material.COAL, 8));
            contenu.setSmelting(new ItemStack(Material.IRON_ORE, 3));
        });
        // 10 secondes par lingot sans le scénario.
        partie.attendre("3 lingots en moins de 20 secondes", 20, () -> {
            ItemStack resultat = ((Furnace) four.getState()).getInventory().getResult();
            return resultat != null && resultat.getAmount() == 3;
        });
        partie.faire(() -> {
            ((Furnace) four.getState()).getInventory().clear();
            four.setType(Material.AIR);
        });

        verifier(partie.surServeur(() -> pose.getType() == Material.COBBLESTONE), "Le bloc posé disparaît trop tôt");
        partie.attendre("la disparition du bloc posé", () -> pose.getType() == Material.AIR);
    }

    /* ---------- Objets ---------- */

    @WereWolfTest(joueurs = 3)
    public void recettesEtEnchantements(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest artisan) {
        activer(partie, HASTEY_BOYS, ROD_LESS, NO_FIRE_WEAPONS);
        verifierOutil(partie, artisan, 3, 2);
        desactiver(partie, HASTEY_BOYS);
        activer(partie, HASTEY_BABIES);
        verifierOutil(partie, artisan, 1, 3);
        desactiver(partie, HASTEY_BABIES);
        verifierOutil(partie, artisan, 0, 0);

        ItemStack canne = fabriquer(partie, artisan, Material.FISHING_ROD);
        verifier(canne == null || canne.getType() == Material.AIR, "La canne à pêche peut être fabriquée");

        Map<UniversalEnchantment, Integer> enchantements = new HashMap<>();
        enchantements.put(UniversalEnchantment.FLAME, 1);
        enchantements.put(UniversalEnchantment.FIRE_ASPECT, 2);
        enchantements.put(UniversalEnchantment.SHARPNESS, 3);
        partie.declencher(new EnchantmentEvent(artisan.joueurWW(), new ItemStack(Material.IRON_SWORD), new HashMap<>(enchantements), enchantements));
        verifier(enchantements.equals(Collections.singletonMap(UniversalEnchantment.SHARPNESS, 3)), "Enchantements gardés : " + enchantements);
    }

    private static void verifierOutil(PartieTest partie, JoueurTest artisan, int efficacite, int solidite) {
        ItemStack pioche = fabriquer(partie, artisan, Material.IRON_PICKAXE);
        int[] niveaux = partie.surServeur(() -> new int[]{pioche.getEnchantmentLevel(UniversalEnchantment.EFFICIENCY.getEnchantment()),
                pioche.getEnchantmentLevel(UniversalEnchantment.UNBREAKING.getEnchantment())});
        verifier(niveaux[0] == efficacite && niveaux[1] == solidite, "Efficacité et Solidité : " + Arrays.toString(niveaux));
    }

    /**
     * Ce que propose l'établi quand une recette donne cet objet.
     */
    private static ItemStack fabriquer(PartieTest partie, JoueurTest artisan, Material objet) {
        return partie.surServeur(() -> {
            InventoryView vue = joueur(artisan).openWorkbench(null, true);
            // InventoryView est une classe en 1.8 et une interface en 1.21 : on passe par la réflexion.
            CraftingInventory etabli = (CraftingInventory) InventoryView.class.getMethod("getTopInventory").invoke(vue);
            etabli.setResult(new ItemStack(objet));
            Bukkit.getPluginManager().callEvent(new PrepareItemCraftEvent(etabli, vue, false));
            ItemStack resultat = etabli.getResult();
            etabli.setResult(null);
            joueur(artisan).closeInventory();
            return resultat;
        });
    }

    /* ---------- Dégâts ---------- */

    @WereWolfTest(joueurs = 3)
    public void degatsEvites(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest joueur) {
        desactiver(partie, FIRE_LESS, NO_POISON);
        partie.faire(() -> {
            for (DamageCause cause : new DamageCause[]{DamageCause.FIRE, DamageCause.FIRE_TICK, DamageCause.LAVA, DamageCause.POISON, DamageCause.FALL}) {
                verifier(!degatAnnule(joueur, cause), cause + " est annulé sans scénario");
            }
        });
        activer(partie, FIRE_LESS, NO_POISON);
        partie.faire(() -> {
            for (DamageCause cause : new DamageCause[]{DamageCause.FIRE, DamageCause.FIRE_TICK, DamageCause.LAVA, DamageCause.POISON}) {
                verifier(degatAnnule(joueur, cause), cause + " blesse encore");
            }
            verifier(!degatAnnule(joueur, DamageCause.FALL), "FireLess ou NoPoison annule les chutes");
        });

        activer(partie, NO_FALL);
        partie.faire(() -> verifier(degatAnnule(joueur, DamageCause.FALL), "La chute blesse encore"));
        desactiver(partie, NO_FALL);

        activer(partie, DOUBLE_JUMP);
        partie.faire(() -> {
            verifier(!degatAnnule(joueur, DamageCause.FALL), "La chute est annulée sans double saut");
            verifier(annule(new PlayerToggleFlightEvent(joueur(joueur), true)), "Le double saut fait voler le joueur");
            verifier(degatAnnule(joueur, DamageCause.FALL), "La chute blesse après un double saut");
        });
        desactiver(partie, DOUBLE_JUMP);

        activer(partie, SAFE_MINER);
        partie.faire(() -> {
            verifier(!degatAnnule(joueur, DamageCause.FALL), "SafeMiner protège en surface");
            Location surface = joueur(joueur).getLocation();
            Location mine = surface.clone();
            mine.setY(20);
            joueur(joueur).teleport(mine);
            boolean chute = degatAnnule(joueur, DamageCause.FALL);
            boolean coup = degatAnnule(joueur, DamageCause.ENTITY_ATTACK);
            partie.jeu().getConfig().setTimerValue(TimerBase.DIGGING, 0);
            boolean apresLeMinage = degatAnnule(joueur, DamageCause.FALL);
            joueur(joueur).teleport(surface);
            verifier(chute, "La chute blesse un mineur");
            verifier(!coup, "SafeMiner protège des coups");
            verifier(!apresLeMinage, "SafeMiner protège après la fin du minage");
        });
    }

    private static boolean degatAnnule(JoueurTest joueur, DamageCause cause) {
        // Cet effet, donné pendant les téléportations, protège aussi des chutes.
        joueur(joueur).removePotionEffect(WITHER.getPotionEffectType());
        return annule(new EntityDamageEvent(joueur(joueur), cause, 1));
    }

    /* ---------- Déplacements, projectiles et vue ---------- */

    @WereWolfTest(joueurs = 3)
    public void portailsMonturesEtProjectiles(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest joueur) {
        desactiver(partie, NO_NETHER, NO_END, NO_EGG_SNOWBALL, HORSE_LESS);
        partie.surServeur(() -> {
            verifierBlocages(joueur, false);
            return null;
        });
        activer(partie, NO_NETHER, NO_END, NO_EGG_SNOWBALL, HORSE_LESS);
        partie.surServeur(() -> {
            verifierBlocages(joueur, true);
            return null;
        });

        activer(partie, SLOW_BOW);
        partie.faire(() -> {
            Arrow fleche = joueur(loup).launchProjectile(Arrow.class);
            Bukkit.getPluginManager().callEvent(new EntityDamageByEntityEvent(fleche, joueur(joueur), DamageCause.PROJECTILE, 1));
            fleche.remove();
        });
        loup.recoit(SPEED);
        joueur.recoit(SLOWNESS);

        activer(partie, CAT_EYES);
        joueur.recoit(NIGHT_VISION);
        desactiver(partie, CAT_EYES);
        joueur.perd(NIGHT_VISION);

        List<UpdatePlayerNameTagEvent> pseudos = partie.surServeur(() -> {
            int avant = partie.recus(UpdatePlayerNameTagEvent.class).size();
            activer(partie, NO_NAME_TAG);
            List<UpdatePlayerNameTagEvent> recus = partie.recus(UpdatePlayerNameTagEvent.class);
            return recus.subList(avant, recus.size());
        });
        verifier(!pseudos.isEmpty() && pseudos.stream().noneMatch(UpdatePlayerNameTagEvent::isVisibility), "Un pseudo est encore visible");
    }

    private static void verifierBlocages(JoueurTest joueur, boolean bloque) throws ReflectiveOperationException {
        Player player = joueur(joueur);
        Location ici = player.getLocation();
        for (TeleportCause portail : new TeleportCause[]{TeleportCause.NETHER_PORTAL, TeleportCause.END_PORTAL}) {
            verifier(annule(new PlayerTeleportEvent(player, ici, ici, portail)) == bloque, portail + " : blocage de la téléportation, attendu " + bloque);
            verifier(annule(portail(player, ici, portail)) == bloque, portail + " : blocage du portail, attendu " + bloque);
        }
        verifier(!annule(new PlayerTeleportEvent(player, ici, ici, TeleportCause.PLUGIN)), "Une téléportation du plugin est bloquée");

        Snowball boule = player.launchProjectile(Snowball.class);
        verifier(annule(new ProjectileLaunchEvent(boule)) == bloque, "Blocage de la boule de neige, attendu " + bloque);
        boule.remove();

        Horse cheval = player.getWorld().spawn(ici, Horse.class);
        verifier(annule(monture(player, cheval)) == bloque, "Blocage du cheval, attendu " + bloque);
        cheval.remove();
    }

    /**
     * Les anciennes versions demandent un TravelAgent en plus.
     */
    private static Event portail(Player player, Location lieu, TeleportCause cause) throws ReflectiveOperationException {
        for (Constructor<?> constructeur : PlayerPortalEvent.class.getConstructors()) {
            List<Class<?>> types = Arrays.asList(constructeur.getParameterTypes());
            if (types.contains(TeleportCause.class) && types.size() <= 5) {
                return (Event) constructeur.newInstance(types.stream()
                        .map(type -> type == Player.class ? player : type == Location.class ? lieu : type == TeleportCause.class ? cause : null)
                        .toArray());
            }
        }
        throw new AssertionError("Constructeur de PlayerPortalEvent introuvable");
    }

    /**
     * L'événement a changé de paquet en 1.20.3.
     */
    private static Event monture(Player player, Horse cheval) throws ReflectiveOperationException {
        Class<?> type;
        try {
            type = Class.forName("org.bukkit.event.entity.EntityMountEvent");
        } catch (ClassNotFoundException e) {
            type = Class.forName("org.spigotmc.event.entity.EntityMountEvent");
        }
        return (Event) type.getConstructor(Entity.class, Entity.class).newInstance(player, cheval);
    }

    /* ---------- Morts ---------- */

    @WereWolfTest(joueurs = 4)
    public void boussolesEtMorts(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        verifier(partie.surServeur(() -> memeEndroit(joueur(loup).getCompassTarget(), partie.jeu().getMapManager().getWorld().getSpawnLocation())),
                "La boussole ne pointe pas vers le centre");
        desactiver(partie, COMPASS_MIDDLE);
        activer(partie, COMPASS_TARGET_LAST_DEATH, NO_CLEAN_UP);
        loup.fixerVie(8);
        loup.frappe(victime);
        verifier(loup.vie() == 12, "Vie du tueur : " + loup.vie() + " au lieu de 8 + 4");
        verifier(partie.surServeur(() -> memeEndroit(joueur(loup).getCompassTarget(), victime.joueurWW().getDeathLocation())),
                "La boussole ne pointe pas vers le dernier mort");

        // À la même priorité, le premier inscrit passe en premier : les scénarios s'activent après.
        desactiver(partie, CUT_CLEAN, VANILLA_PLUS);
        partie.modifier(EntityDeathEvent.class, mort -> {
            if (mort.getEntity() instanceof Zombie) {
                mort.getDrops().clear();
                mort.getDrops().add(new ItemStack(Material.ROTTEN_FLESH, 2));
                mort.getDrops().add(UniversalMaterial.RAW_BEEF.getStack());
            } else if (mort.getEntity() instanceof Enderman) {
                mort.getDrops().clear();
            }
        });
        activer(partie, CUT_CLEAN, BETA_ZOMBIES, VANILLA_PLUS);
        List<Material> butin = suivreLesObjets(partie);
        partie.faire(() -> {
            abattre(loup, EntityType.ZOMBIE);
            verifier(butin.contains(UniversalMaterial.FEATHER.getType()) && !butin.contains(Material.ROTTEN_FLESH), "Butin du zombie sans plume : " + butin);
            verifier(butin.contains(UniversalMaterial.COOKED_BEEF.getType()) && !butin.contains(UniversalMaterial.RAW_BEEF.getType()), "La viande n'est pas cuite : " + butin);

            butin.clear();
            partie.jeu().getConfig().setValue(IntValueBase.PEARL_RATE, 100);
            abattre(loup, EntityType.ENDERMAN);
            verifier(butin.contains(Material.ENDER_PEARL), "Pas de perle à 100 % : " + butin);
            butin.clear();
            partie.jeu().getConfig().setValue(IntValueBase.PEARL_RATE, 0);
            abattre(loup, EntityType.ENDERMAN);
            verifier(!butin.contains(Material.ENDER_PEARL), "Une perle à 0 %");
        });
    }

    private static void abattre(JoueurTest joueur, EntityType type) {
        Location lieu = bloc(joueur).getLocation();
        lieu.getWorld().setDifficulty(Difficulty.EASY); // la partie de test est en paisible, sans monstres
        LivingEntity monstre = (LivingEntity) lieu.getWorld().spawnEntity(lieu, type);
        monstre.damage(1000);
        lieu.getWorld().setDifficulty(Difficulty.PEACEFUL);
    }

    @WereWolfTest(joueurs = 3, demarrer = false)
    public void toutLeMondeEstSoigneALAnnonceDesRoles(PartieTest partie) {
        AtomicInteger blesses = new AtomicInteger();
        partie.composition(WEREWOLF, 1);
        // Le jour 1 tombe deux secondes avant l'annonce des rôles.
        partie.modifier(DayEvent.class, jour -> Bukkit.getOnlinePlayers().forEach(player -> {
            player.setHealth(6);
            blesses.incrementAndGet();
        }));
        partie.demarrer();
        verifier(blesses.get() == 3, blesses.get() + " joueurs blessés avant l'annonce au lieu de 3");
        for (JoueurTest joueur : partie.joueurs()) {
            verifier(joueur.vie() == 20, "Vie après l'annonce des rôles : " + joueur.vie());
        }
    }

    /* ---------- Outils ---------- */

    private static void activer(PartieTest partie, String... scenarios) {
        regler(partie, true, scenarios);
    }

    private static void desactiver(PartieTest partie, String... scenarios) {
        regler(partie, false, scenarios);
    }

    /**
     * Une fois la partie lancée, ce choix n'est pas enregistré pour les suivantes.
     */
    private static void regler(PartieTest partie, boolean actif, String... scenarios) {
        partie.faire(() -> {
            for (String scenario : scenarios) {
                partie.jeu().getConfig().setScenario(scenario, actif);
                partie.jeu().getListenersManager().getScenario(scenario)
                        .orElseThrow(() -> new AssertionError("Scénario inconnu : " + scenario))
                        .register(actif);
            }
        });
    }

    /**
     * La liste se remplit dès qu'un objet tombe au sol.
     */
    private static List<Material> suivreLesObjets(PartieTest partie) {
        List<Material> butin = new ArrayList<>();
        partie.modifier(ItemSpawnEvent.class, objet -> butin.add(objet.getEntity().getItemStack().getType()));
        return butin;
    }

    private static void verifierMinage(JoueurTest mineur, List<Material> butin, ItemStack minerai, Material attendu) {
        butin.clear();
        Block bloc = poser(mineur, minerai);
        casser(mineur, bloc, PIOCHE);
        verifier(butin.equals(Collections.singletonList(attendu)) && bloc.getType() == Material.AIR,
                "Butin de " + minerai.getType() + " : " + butin.stream().map(Material::name).collect(Collectors.joining(", ")) + " au lieu de " + attendu);
    }

    private static BlockBreakEvent casser(JoueurTest joueur, Block bloc, ItemStack outil) {
        Player player = joueur(joueur);
        player.getInventory().setItem(player.getInventory().getHeldItemSlot(), outil.clone());
        BlockBreakEvent event = new BlockBreakEvent(bloc, player);
        event.setExpToDrop(10);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }

    private static void declarerPose(JoueurTest joueur, Block bloc) {
        Bukkit.getPluginManager().callEvent(new BlockPlaceEvent(bloc, bloc.getState(), bloc, new ItemStack(bloc.getType()), joueur(joueur), true));
    }

    /**
     * Avant la 1.13, le granite est une pierre avec une donnée en plus.
     */
    private static Block poser(JoueurTest joueur, ItemStack materiau) {
        Block bloc = bloc(joueur);
        bloc.setType(materiau.getType());
        if (materiau.getDurability() != 0) {
            try {
                Block.class.getMethod("setData", byte.class).invoke(bloc, (byte) materiau.getDurability());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        return bloc;
    }

    private static Block bloc(JoueurTest joueur) {
        return joueur(joueur).getLocation().add(3, 0, 0).getBlock();
    }

    private static boolean annule(Event event) {
        Bukkit.getPluginManager().callEvent(event);
        return ((Cancellable) event).isCancelled();
    }

    private static boolean memeEndroit(Location premier, Location second) {
        World monde = premier.getWorld();
        return monde != null && monde.equals(second.getWorld()) && premier.distance(second) < 2;
    }

    private static Player joueur(JoueurTest joueur) {
        return Bukkit.getPlayer(joueur.joueurWW().getUUID());
    }
}
