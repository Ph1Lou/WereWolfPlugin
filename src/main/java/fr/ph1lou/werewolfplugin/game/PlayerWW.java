package fr.ph1lou.werewolfplugin.game;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.enums.Sound;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.honor.HonorChangeEvent;
import fr.ph1lou.werewolfapi.lovers.ILover;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import fr.ph1lou.werewolfplugin.roles.villagers.Villager;
import fr.ph1lou.werewolfplugin.utils.MessageAction;
import io.papermc.lib.PaperLib;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;


public class PlayerWW implements IPlayerWW {

    private static final float DEFAULT_WALK_SPEED = 0.2f;

    private final List<ILover> lovers = new ArrayList<>();
    private final Map<PotionModifier, Integer> potionModifiers = new HashMap<>();

    private final Map<IPlayerWW, ChatColor> colors = new HashMap<>();
    private final Map<IPlayerWW, ChatColor> pastilles = new HashMap<>();
    private final List<MessageAction> disconnectedMessages = new ArrayList<>();
    private final List<ItemStack> decoItems = new ArrayList<>();
    private final List<IPlayerWW> killer = new ArrayList<>();
    private final UUID uuid;
    private final List<ItemStack> itemsDeath = new ArrayList<>();
    private final GameManager game;
    private final List<IPlayerWW> playersKilled = new ArrayList<>();
    private final List<IPlayerWW> lastMinutesDamagedPlayer = new ArrayList<>();
    private final List<String> deathRoles = new ArrayList<>();
    private StatePlayer state = StatePlayer.ALIVE;
    private double maxHealth = 20;
    private Location disconnectedLocation = null;
    private double disconnectedChangeHealth = 0;
    @Nullable
    private UUID mojangUUID = null;
    private IRole role;
    private int disconnectedChangeMaxHealth = 0;
    private transient Location spawn;
    private int deathTime = 0;
    private int disconnectedTime = 0;
    private boolean tpWhenDisconnected = false;
    private String name;
    @Nullable
    private String lastWish;
    @Nullable
    private Location deathLocation;
    private final Set<IPlayerWW> metPlayers = new HashSet<>();
    private int honor = 0;
    // Vitesse de marche voulue par le rôle, et celle donnée au joueur une fois son taux de Vitesse appliqué.
    private float walkSpeed = DEFAULT_WALK_SPEED;
    private float appliedWalkSpeed = DEFAULT_WALK_SPEED;

    public PlayerWW(GameManager api, Player player) {
        this.spawn = player.getWorld().getSpawnLocation();
        this.uuid = player.getUniqueId();
        this.name = player.getName();
        this.role = new Villager(api, this);
        this.game = api;
        this.honor = game.getRandom().nextInt(3) - 1;
        if (this.uuid.version() == 4) {
            this.mojangUUID = this.uuid;
        } else {
            // Never perform HTTP requests on Bukkit's main thread during player joins.
            final Main plugin = JavaPlugin.getPlugin(Main.class);
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                final UUID resolved;
                try {
                    resolved = fetchMojangUUID(name);
                } catch (IOException | RuntimeException exception) {
                    // Profil Mojang introuvable : les stats utiliseront l'UUID du serveur.
                    return;
                }

                if (plugin.isEnabled()) {
                    Bukkit.getScheduler().runTask(plugin, () -> this.mojangUUID = resolved);
                }
            });
        }
        this.clearPlayer();
    }

    private UUID fetchMojangUUID(String name) throws IOException {
        URLConnection connection = new URL("https://api.mojang.com/users/profiles/minecraft/" + name).openConnection();
        connection.setConnectTimeout(3000);
        connection.setReadTimeout(3000);
        try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            JsonObject profile = new JsonParser().parse(in).getAsJsonObject();
            String uuid = profile.get("id").getAsString();
            uuid = uuid.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");
            return UUID.fromString(uuid);
        }
    }

    @Override
    public void clearPlayer() {

        Player player = Bukkit.getPlayer(this.uuid);

        if (player == null) {
            return;
        }

        this.setWalkSpeed(DEFAULT_WALK_SPEED);

        PlayerInventory inventory = player.getInventory();
        VersionUtils.getVersionUtils().setPlayerMaxHealth(player, 20);
        player.setHealth(20);
        player.setExp(0);
        player.setLevel(0);
        inventory.clear();
        inventory.setHelmet(null);
        inventory.setChestplate(null);
        inventory.setLeggings(null);
        inventory.setBoots(null);

        for (PotionEffect po : player.getActivePotionEffects()) {
            player.removePotionEffect(po.getType());
        }
    }

    @Override
    public void setWalkSpeed(float walkSpeed) {
        this.walkSpeed = walkSpeed;
        this.applyWalkSpeed(PlayerEffects.walkSpeed(this.game, this, walkSpeed));
    }

    /**
     * La vitesse voulue par le rôle, sans le taux de Vitesse du joueur.
     */
    public float getWalkSpeed() {
        return this.walkSpeed;
    }

    /**
     * À appeler quand le taux de Vitesse ou les potions changent. Hors ligne, la vitesse sera donnée au retour du joueur.
     */
    public void updateWalkSpeed() {
        float speed = PlayerEffects.walkSpeed(this.game, this, this.walkSpeed);
        if (speed != this.appliedWalkSpeed) {
            this.applyWalkSpeed(speed);
        }
    }

    private void applyWalkSpeed(float speed) {
        Player player = Bukkit.getPlayer(this.uuid);
        if (player != null) {
            player.setWalkSpeed(speed);
            this.appliedWalkSpeed = speed;
        }
    }

    @Override
    public void addPlayerHealth(double health) {

        Player player = Bukkit.getPlayer(this.uuid);

        if (player != null) {
            player.setHealth(Math.min(player.getHealth() + health, VersionUtils.getVersionUtils().getPlayerMaxHealth(player)));
            return;
        }

        this.disconnectedChangeHealth += health;
    }

    @Override
    public void addPlayerAbsorptionHealth(double health) {

        Player player = Bukkit.getPlayer(this.uuid);

        if (player != null) {
            VersionUtils.getVersionUtils().addPlayerAbsorptionHealth(player, health);
        }
    }

    @Override
    public void removePlayerHealth(double health) {

        Player player = Bukkit.getPlayer(this.uuid);

        if (player != null) {
            player.setHealth(Math.max(0.01, player.getHealth() - health));
            return;
        }

        this.disconnectedChangeHealth -= health;

    }

    @Override
    public void addPlayerMaxHealth(double health) {

        Player player = Bukkit.getPlayer(uuid);

        this.maxHealth += health;

        if (player != null) {
            VersionUtils.getVersionUtils().addPlayerMaxHealth(player, health);
            return;
        }

        this.disconnectedChangeMaxHealth += health;
    }

    @Override
    public void removePlayerMaxHealth(double health) {

        Player player = Bukkit.getPlayer(uuid);

        this.maxHealth -= health;

        if (player != null) {
            VersionUtils.getVersionUtils().removePlayerMaxHealth(player, health);

            if (player.getHealth() > VersionUtils.getVersionUtils().getPlayerMaxHealth(player)) {
                player.setHealth(VersionUtils.getVersionUtils().getPlayerMaxHealth(player));
            }
            return;
        }

        this.disconnectedChangeMaxHealth -= health;
    }

    @Override
    public void sendMessageWithKey(@NotNull String key, Formatter... formatters) {
        this.sendMessageWithKey("", key, formatters);
    }

    @Override
    public void sendMessageWithKey(@NotNull String prefixKey, @NotNull String key, Formatter... formatters) {
        String message = this.game.translate(prefixKey, key, formatters);

        Player player = Bukkit.getPlayer(this.uuid);

        if (player != null) {
            player.sendMessage(message);
            return;
        }

        this.disconnectedMessages.add(new MessageAction(message));
    }

    @Override
    public void sendMessage(@NotNull TextComponent textComponent) {
        Player player = Bukkit.getPlayer(uuid);

        if (player != null) {
            player.spigot().sendMessage(textComponent);
            return;
        }

        this.disconnectedMessages.add(new MessageAction(textComponent));
    }

    @Override
    public void sendSound(@NotNull Sound sound) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            sound.play(player);
        }
    }

    @Override
    public void addPotionModifier(PotionModifier potionModifier) {
        this.updatePotionModifiers(potionModifier);
        if (potionModifier.getPotionEffectType() == UniversalPotionEffectType.SPEED) {
            this.updateWalkSpeed();
        }
    }

    private void updatePotionModifiers(PotionModifier potionModifier) {

        Player player = Bukkit.getPlayer(this.uuid);

        if (!potionModifier.isAdd()) {
            new ArrayList<>(this.potionModifiers.keySet())
                    .stream()
                    .filter(potionModifier1 -> potionModifier1.getIdentifier()
                            .equals(potionModifier.getIdentifier()))
                    .filter(potionModifier1 -> potionModifier1.getPotionEffectType()
                            .equals(potionModifier.getPotionEffectType()))
                    .filter(potionModifier1 -> potionModifier1.getAmplifier() == potionModifier.getAmplifier())
                    .forEach(potionModifier1 -> {
                        int id = this.potionModifiers.remove(potionModifier1);

                        if (id != -1) {
                            Bukkit.getScheduler().cancelTask(id);
                        }

                        if (player != null) {
                            player.removePotionEffect(potionModifier1.getPotionEffectType().getPotionEffectType());

                            int maxAmplifier = this.potionModifiers.keySet().stream()
                                    .filter(potionModifier2 -> potionModifier2.getPotionEffectType().equals(potionModifier1.getPotionEffectType()))
                                    .max(Comparator.comparing(PotionModifier::getAmplifier))
                                    .map(PotionModifier::getAmplifier)
                                    .orElse(-1);

                            this.potionModifiers.keySet().stream()
                                    .filter(potionModifier2 -> potionModifier2.getPotionEffectType().equals(potionModifier1.getPotionEffectType()))
                                    .filter(potionModifier2 -> potionModifier2.getAmplifier() == maxAmplifier)
                                    .max(Comparator.comparing(potionModifier2 -> 20 * (potionModifier2.getTimer() - game.getTimer()) + potionModifier2.getDuration()))
                                    .ifPresent(potionModifier2 -> player.addPotionEffect(
                                            new PotionEffect(
                                                    potionModifier2.getPotionEffectType().getPotionEffectType(),
                                                    20 * (potionModifier2.getTimer() - game.getTimer()) + potionModifier2.getDuration(),
                                                    potionModifier2.getAmplifier(),
                                                    false,
                                                    false)));
                        }
                    });

            return;
        }
        AtomicBoolean find = new AtomicBoolean(false);

        new ArrayList<>(this.potionModifiers.keySet())
                .stream()
                .filter(potionModifier1 -> potionModifier1.getPotionEffectType()
                        .equals(potionModifier.getPotionEffectType()))
                .forEach(potionModifier1 -> {
                    if ((20 * (potionModifier1.getTimer() - game.getTimer()) +
                         potionModifier1.getDuration() < potionModifier.getDuration() &&
                         potionModifier1.getAmplifier() == potionModifier.getAmplifier()) ||
                        potionModifier1.getAmplifier() < potionModifier.getAmplifier()) {

                        if (potionModifier1.getIdentifier().equals(potionModifier.getIdentifier()) &&
                            potionModifier1.getAmplifier() == potionModifier.getAmplifier()) {
                            int id = this.potionModifiers.remove(potionModifier1);
                            if (id != -1) {
                                Bukkit.getScheduler().cancelTask(id);
                            }
                        }

                        if (player != null) {
                            player.removePotionEffect(potionModifier1.getPotionEffectType().getPotionEffectType());
                        }
                    } else if (potionModifier1.getIdentifier().equals(potionModifier.getIdentifier())) {
                        find.set(true);
                    }
                });

        if (find.get()) {
            return;
        }

        if (potionModifier.getDuration() < 1000000000) {
            potionModifier.setTimer(game.getTimer());
            this.potionModifiers.put(potionModifier, BukkitUtils.scheduleSyncDelayedTask(game, () -> this.addPotionModifier(PotionModifier.remove(potionModifier.getPotionEffectType(),
                    potionModifier.getIdentifier(),
                    potionModifier.getAmplifier())), potionModifier.getDuration()));
        } else {
            this.potionModifiers.put(potionModifier, -1);
        }

        if (player != null) {
            VersionUtils.getVersionUtils().addPotionEffect(player,
                    potionModifier.getPotionEffectType().getPotionEffectType(),
                    potionModifier.getDuration(),
                    potionModifier.getAmplifier(),
                    false,
                    false,
                    false);
        }

    }

    @Override
    public void clearPotionEffects() {
        // Cancel expiration callbacks before replacing role effects (e.g. Troll mode).
        this.potionModifiers.values().stream()
                .filter(id -> id != -1)
                .forEach(Bukkit.getScheduler()::cancelTask);
        this.potionModifiers.clear();
        this.updateWalkSpeed();

        Player player = Bukkit.getPlayer(this.uuid);

        if (player != null) {
            player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));
        }
    }

    @Override
    public void clearPotionEffects(String key) {
        new ArrayList<>(this.potionModifiers.keySet())
                .stream()
                .filter(potionModifier -> potionModifier.getIdentifier().equals(key))
                .forEach(potionModifier -> this.addPotionModifier(PotionModifier.remove(potionModifier.getPotionEffectType(),
                        potionModifier.getIdentifier(),
                        potionModifier.getAmplifier())));
    }

    @Override
    public Set<? extends PotionModifier> getPotionModifiers() {
        return this.potionModifiers.keySet();
    }

    @Override
    public void teleport(Location location) {

        Player player = Bukkit.getPlayer(uuid);

        if (player != null) {
            PaperLib.teleportAsync(player, location);
            return;
        }
        this.tpWhenDisconnected = true;
        disconnectedLocation = location.clone();

    }

    @Override
    public List<ItemStack> getItemDeath() {
        return this.itemsDeath;
    }

    @Override
    public void setItemDeath(List<ItemStack> itemStacks) {
        itemsDeath.clear();
        itemsDeath.addAll(itemStacks);
    }

    @Override
    public void clearItemDeath() {
        this.itemsDeath.clear();
    }

    @Override
    public boolean isState(StatePlayer state) {
        return (this.state == state);
    }

    @Override
    public void addOneKill(IPlayerWW playerWW) {
        this.playersKilled.add(playerWW);
    }

    @Override
    public List<? extends IPlayerWW> getPlayersKills() {
        return this.playersKilled;
    }

    @Override
    public Optional<UUID> getMojangUUID() {
        return Optional.ofNullable(this.mojangUUID);
    }

    @Override
    public UUID getReviewUUID() {
        return this.getMojangUUID().isPresent() ? this.getMojangUUID().get() : this.getUUID();
    }

    @Override
    public IRole getRole() {
        return (this.role);
    }

    @Override
    public void setRole(IRole role) {
        this.role = role;
        this.role.setPlayerWW(this);
        Bukkit.getPluginManager().callEvent(new UpdateNameTagEvent(this));
    }

    @Override
    public Location getSpawn() {
        return (this.spawn);
    }

    @Override
    public void setSpawn(Location spawn) {
        this.spawn = spawn;
    }

    @Override
    public List<ILover> getLovers() {
        return (this.lovers);
    }

    @Override
    public void addLover(ILover lover) {
        this.lovers.add(lover);
    }

    @Override
    public void removeLover(ILover lover) {
        this.lovers.remove(lover);
    }

    @Override
    public void clearLover() {
        this.lovers.clear();
    }

    @Override
    public void addKiller(IPlayerWW killerUUID) {
        this.killer.add(killerUUID);
    }

    @Override
    public List<? extends IPlayerWW> getKillers() {
        return (this.killer);
    }

    @Override
    public int getDeathTime() {
        return this.deathTime;
    }

    public void setDeathTime(int deathTime) {
        this.deathTime = deathTime;
    }

    @Nullable
    @Override
    public Optional<IPlayerWW> getLastKiller() {
        return this.killer.isEmpty() ?
                Optional.empty() :
                this.killer.get(this.killer.size() - 1) == null ?
                        Optional.empty() :
                        Optional.of(this.killer.get(this.killer.size() - 1));
    }

    @Override
    public List<IPlayerWW> getLastMinutesDamagedPlayer() {
        return this.lastMinutesDamagedPlayer;
    }

    public void addLastMinutesDamagedPlayer(IPlayerWW playerWW) {
        this.lastMinutesDamagedPlayer.add(playerWW);
    }

    public void removeLastMinutesDamagedPlayer(IPlayerWW playerWW) {
        this.lastMinutesDamagedPlayer.remove(playerWW);
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public @NotNull StatePlayer getState() {
        return state;
    }

    @Override
    public void setState(StatePlayer state) {
        this.state = state;
    }

    @Override
    public int getDisconnectedTime() {
        return disconnectedTime;
    }

    public void setDisconnectedTime(int disconnectedTime) {
        this.disconnectedTime = disconnectedTime;
    }

    @Override
    public @NotNull UUID getUUID() {
        return uuid;
    }

    public void updateAfterReconnect(Player player) {

        this.decoItems.forEach(this::addItem);

        // this.maxHealth tient déjà compte des changements faits hors ligne : seul le joueur est à mettre à jour.
        double newMaxHealth = Math.max(2, VersionUtils.getVersionUtils().getPlayerMaxHealth(player) + this.disconnectedChangeMaxHealth);
        VersionUtils.getVersionUtils().setPlayerMaxHealth(player, newMaxHealth);
        if (player.getHealth() > 0) {
            player.setHealth(Math.max(0.01, Math.min(newMaxHealth, player.getHealth() + this.disconnectedChangeHealth)));
        }

        this.updatePotionEffects(player);

        this.disconnectedMessages.forEach(messageAction -> {
            if (messageAction.isMessageComponent()) {
                player.spigot().sendMessage(messageAction.getMessageComponent());
            } else {
                player.sendMessage(messageAction.getMessageString());
            }

        });
        if (this.tpWhenDisconnected) {
            this.tpWhenDisconnected = false;
            this.addPotionModifier(PotionModifier.add(UniversalPotionEffectType.WITHER, 400, 0, MapManager.NO_FALL));
        }
        player.teleport(this.disconnectedLocation);

        this.disconnectedChangeHealth = 0;
        this.disconnectedChangeMaxHealth = 0;
        this.disconnectedMessages.clear();
        this.decoItems.clear();
    }

    public void updatePotionEffects(Player player) {
        player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));

        this.potionModifiers.keySet()
                .stream()
                .filter(PotionModifier::isAdd)
                .forEach(potionModifier -> {
                    int duration = potionModifier.getDuration();
                    if (duration < 1000000000) {
                        duration -= (this.game.getTimer() - potionModifier.getTimer()) * 20;
                    }
                    player.addPotionEffect(
                            new PotionEffect(
                                    potionModifier.getPotionEffectType().getPotionEffectType(),
                                    duration,
                                    potionModifier.getAmplifier(),
                                    false,
                                    false));
                });
    }

    public void setDisconnectedLocation(Location location) {
        this.disconnectedLocation = location;
    }

    @Override
    public void addItem(ItemStack itemStack) {

        if (itemStack == null) return;

        Player player = Bukkit.getPlayer(uuid);

        if (player != null) {
            if (player.getInventory().firstEmpty() == -1) {
                player.getWorld().dropItem(player.getLocation(), itemStack);
            } else {
                player.getInventory().addItem(itemStack);
                player.updateInventory();
            }
            return;
        }

        decoItems.add(itemStack);
    }

    @Override
    public double getMaxHealth() {
        return maxHealth;
    }

    @Override
    public double getHealth() {

        Player player = Bukkit.getPlayer(uuid);

        if (player != null) {
            return player.getHealth();
        }
        return 20d;
    }

    @Override
    public @NotNull Location getLocation() {

        Player player = Bukkit.getPlayer(uuid);

        if (player == null) return disconnectedLocation;

        return player.getLocation().clone();
    }

    @Override
    public @NotNull Location getEyeLocation() {
        Location loc = this.getLocation();
        loc.setY(loc.getY() + 1.8);
        return loc;
    }

    @Override
    public Optional<String> getWish() {
        return Optional.ofNullable(lastWish);
    }

    @Override
    public void setWish(String wish) {
        this.lastWish = wish;
    }

    @Override
    public Location getDeathLocation() {
        if (this.deathLocation != null) {
            return this.deathLocation;
        }
        return this.getLocation();
    }

    @Override
    public void setDeathLocation(@Nullable Location location) {
        this.deathLocation = location;
    }

    @Override
    public List<? extends String> getDeathRoles() {
        List<String> deathRolesTemp = new ArrayList<>(this.deathRoles);
        deathRolesTemp.add(this.getRole().getKey());
        return deathRolesTemp;
    }

    @Override
    public void addDeathRole(String role) {
        this.deathRoles.add(role);
    }

    @Override
    public void removeDeathRole(String role) {
        this.deathRoles.remove(role);
    }

    @Override
    public String getDeathRole() {
        if (this.deathRoles.isEmpty()) {
            return this.role.getKey();
        }
        return this.deathRoles.get(0);
    }

    @Override
    public ChatColor getColor(IPlayerWW iPlayerWW) {

        if (this.colors.containsKey(iPlayerWW)) {
            return this.colors.get(iPlayerWW);
        }
        return ChatColor.WHITE;
    }

    @Override
    public void setColor(IPlayerWW iPlayerWW, ChatColor chatColor) {
        this.colors.put(iPlayerWW, chatColor);
    }

    @Override
    public boolean hasColor(IPlayerWW iPlayerWW) {
        return this.colors.containsKey(iPlayerWW);
    }

    @Override
    public ChatColor getPastilleColor(IPlayerWW iPlayerWW) {
        return this.pastilles.get(iPlayerWW);
    }

    @Override
    public void setPastilleColor(IPlayerWW iPlayerWW, ChatColor chatColor) {
        this.pastilles.put(iPlayerWW, chatColor);
    }

    @Override
    public void removePastille(IPlayerWW iPlayerWW) {
        this.pastilles.remove(iPlayerWW);
    }

    @Override
    public Set<IPlayerWW> getPlayersMet() {
        return this.metPlayers;
    }

    @Override
    public void addMetPlayer(IPlayerWW iPlayerWW) {
        this.metPlayers.add(iPlayerWW);
    }

    @Override
    public void removeMetPlayer(IPlayerWW iPlayerWW) {
        this.metPlayers.remove(iPlayerWW);
    }

    @Override
    public void second() {
        // Appelé chaque seconde pour chaque paire de joueurs : ne lire sa position et la distance qu'une fois.
        Location location = this.getLocation();
        int distance = game.getConfig().getValue(IntValueBase.VOTE_DISTANCE);

        for (IPlayerWW playerWW1 : game.getAlivePlayersWW()) {
            if (playerWW1.equals(this) || this.getPlayersMet().contains(playerWW1)) continue;
            Location location1 = playerWW1.getLocation();
            if (location1.getWorld() == location.getWorld() && location1.distance(location) < distance) {
                this.addMetPlayer(playerWW1);
            }
        }
    }

    @Override
    public double distance(IPlayerWW playerWW) {
        if (Objects.equals(this.getLocation().getWorld(), playerWW.getLocation().getWorld())) {
            return this.getLocation().distance(playerWW.getLocation());
        }
        return Integer.MAX_VALUE;
    }

    @Override
    public int getHonor() {
        return this.honor;
    }

    @Override
    public void modifyHonor(int honorModifier) {

        int oldHonor = this.honor;

        this.honor += honorModifier;

        if (this.honor > 3) {
            this.honor = 3;
        } else if (this.honor < -3) {
            this.honor = -3;
        }

        if (oldHonor != this.honor) {
            HonorChangeEvent event = new HonorChangeEvent(this, oldHonor);
            Bukkit.getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                this.honor = oldHonor;
            }
        }
    }

    @Override
    public void modifyHonorTowardZero() {
        modifyHonor(-Integer.signum(this.honor));
    }

    @Override
    public void modifyHonorAwayFromZero() {
        int sign = Integer.signum(this.honor);
        if (sign == 0) {
            sign = game.getRandom().nextBoolean() ? 1 : -1;
        }
        modifyHonor(sign);
    }
}

