package fr.ph1lou.werewolfplugin.configs;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.events.DamageCause;
import fr.ph1lou.werewolfapi.platform.events.PlayerDamageEvent;
import fr.ph1lou.werewolfapi.platform.events.PlayerKilledEvent;
import fr.ph1lou.werewolfplugin.utils.GroupUtils;
import fr.ph1lou.werewolfplugin.utils.DeathTimings;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.UpdatePlayerNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.NightEvent;
import fr.ph1lou.werewolfapi.events.game.game_cycle.UpdateCompositionEvent;
import fr.ph1lou.werewolfapi.events.game.honor.HonorChangeEvent;
import fr.ph1lou.werewolfapi.events.game.honor.OversizedGroupEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FirstDeathEvent;
import fr.ph1lou.werewolfapi.events.game.spy.SpyInfoEvent;
import fr.ph1lou.werewolfapi.events.game.vote.AbsentionistListVoteEvent;
import fr.ph1lou.werewolfapi.events.game.vote.VoteBeginEvent;
import fr.ph1lou.werewolfapi.events.game.vote.VoteEvent;
import fr.ph1lou.werewolfapi.events.game.vote.VoteResultEvent;
import fr.ph1lou.werewolfapi.events.lovers.AnnouncementLoverDeathEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestStrengthRateEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.vote.IVoteManager;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class Honor extends ListenerWerewolf {

    private final Set<IPlayerWW> playerWithExtraHeart = new HashSet<>();
    private final Set<IPlayerWW> playerWithFewerHeart = new HashSet<>();


    public Honor(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST, ignoreCancelled = true)
    public void onFinalDeathEvent(FinalDeathEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();
        playerWW.getLastKiller()
                .ifPresent(killerWW -> {
                    switch (playerWW.getRole().getCamp()) {
                        case WEREWOLF:
                            killerWW.modifyHonor(1);
                            break;
                        case NEUTRAL:
                            if (killerWW.getRole().isCamp(Camp.VILLAGER)) {
                                killerWW.modifyHonor(2);
                            } else {
                                killerWW.modifyHonorTowardZero();
                            }
                            break;
                        case VILLAGER:
                            killerWW.modifyHonor(-1);
                            break;
                    }
                });
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST, ignoreCancelled = true)
    public void onVoteResult(VoteResultEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();
        playerWW.modifyHonor(-2);
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST, ignoreCancelled = true)
    public void onVoteResult(VoteEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();
        playerWW.modifyHonor(1);
    }

    @GameEventHandler(ignoreCancelled = true, priority = HandlerPriority.HIGHEST)
    public void onAbstentionistList(AbsentionistListVoteEvent event) {

        event.getAbstentionistList()
                .stream()
                .filter(playerWW -> playerWW.getRole().isCamp(Camp.VILLAGER))
                .forEach(playerWW -> playerWW.modifyHonor(-1));
    }

    @GameEventHandler(ignoreCancelled = true, priority = HandlerPriority.HIGHEST)
    public void onVoteEvent(VoteEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();

        if (!playerWW.getRole().isCamp(Camp.VILLAGER)) return;

        // Spec : +3 vote doublé ; +2 doublé à 50 % ; +1 doublé à 20 % ; 0 et moins jamais.
        boolean doubled;
        switch (playerWW.getHonor()) {
            case 3:
                doubled = true;
                break;
            case 2:
                doubled = getGame().getRandom().nextBoolean();
                break;
            case 1:
                doubled = getGame().getRandom().nextInt(5) == 0;
                break;
            default:
                doubled = false;
                break;
        }
        if (!doubled) {
            return;
        }
        IVoteManager voteManager = getGame().getVoteManager();
        voteManager.setVotes(event.getTargetWW(), 1 + voteManager.getVotes(event.getTargetWW()));
    }

    @GameEventHandler(ignoreCancelled = true, priority = HandlerPriority.HIGHEST)
    public void onCompositionUpdate(UpdateCompositionEvent event) {
        event.setCancelled(true);
    }

    @GameEventHandler(ignoreCancelled = true, priority = HandlerPriority.HIGH)
    public void onAnnouncementDeathEvent(AnnouncementDeathEvent event) {

        IPlayerWW targetPlayer = event.getTargetPlayer();

        if (targetPlayer.getRole().isNeutral() && !targetPlayer.getRole().isWereWolf()) {
            if (getGame().getRandom().nextFloat() > 0.95) {
                event.setRole("werewolf.configurations.hidden_roles.magic");
            }
            return;
        }

        boolean priestressIsDead = getGame().getPlayersWW().stream()
                .filter(playerWW -> playerWW.getRole().isKey(RoleBase.PRIESTESS))
                .anyMatch(playerWW -> playerWW.isState(StatePlayer.DEATH));

        if (priestressIsDead) {
            if (getGame().getRandom().nextFloat() > 0.5 - targetPlayer.getHonor() * 0.1) {
                event.setRole("werewolf.configurations.hidden_roles.magic");
            }
        } else {
            if (getGame().getRandom().nextFloat() > 0.5 + targetPlayer.getHonor() * 0.1) {
                event.setRole("werewolf.configurations.hidden_roles.magic");
            }
        }
    }

    @GameEventHandler(ignoreCancelled = true, priority = HandlerPriority.HIGH)
    public void onAnnouncementDeathEvent2(AnnouncementDeathEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();

        if (!playerWW.getRole().isCamp(Camp.VILLAGER)) {
            return;
        }

        // Spec : -1 → nom brouillé à 25 % ; -2 → nom brouillé à 50 % ; -3 → mort invisible.
        if (playerWW.getHonor() == -1) {
            if (getGame().getRandom().nextInt(4) == 0) {
                event.setPlayerName(getGame().translate("werewolf.configurations.hidden_roles.magic"));
            }
            return;
        }

        if (playerWW.getHonor() == -2) {
            if (getGame().getRandom().nextBoolean()) {
                event.setPlayerName(getGame().translate("werewolf.configurations.hidden_roles.magic"));
            }
            return;
        }

        if (playerWW.getHonor() == -3) {
            event.setCancelled(true);
        }

    }

    @GameEventHandler(ignoreCancelled = true)
    public void onVote(VoteEvent event) {
        if (event.getPlayerWW().getHonor() == -3) {
            event.setCancelled(true);
        }
    }

    @GameEventHandler
    public void onLoverDeathMessage(AnnouncementLoverDeathEvent event) {

        if (!event.getPlayerWW().getRole().isCamp(Camp.VILLAGER)) {
            return;
        }
        if (event.getPlayerWW().getHonor() == -3) {
            event.setCancelled(true);
        }
    }

    @GameEventHandler(priority = HandlerPriority.HIGH)
    public void onUpdate(UpdatePlayerNameTagEvent event) {

        IPlayerWW playerWW = getGame().getPlayerWW(event.getPlayerUUID()).orElse(null);

        if (playerWW == null) {
            return;
        }

        if (!playerWW.getRole().isCamp(Camp.VILLAGER)) {
            return;
        }

        if (!playerWW.isState(StatePlayer.DEATH)) {
            return;
        }

        if (playerWW.getHonor() == -3) {
            event.setTabVisibility(false);
        }

    }

    @GameEventHandler(ignoreCancelled = true, priority = HandlerPriority.LOWEST)
    public void onFirstDeath(FirstDeathEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();

        if (!playerWW.getRole().isCamp(Camp.VILLAGER)) {
            return;
        }

        // Spec : seul un villageois à -3 d'Honneur ne peut pas être ressuscité.
        // On saute alors Second/ThirdDeathEvent (Garde, Ancien, Sorcière, Infect...).
        if (playerWW.getHonor() != -3) {
            return;
        }

        event.setCancelled(true);
        BukkitUtils.scheduleSyncDelayedTask(getGame(), () -> {
            if (playerWW.isState(StatePlayer.JUDGEMENT)) {
                getGame().death(playerWW);
            }
        }, (DeathTimings.FINAL - DeathTimings.FIRST) * 20L);
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onVoteBegin(VoteBeginEvent event) {

        getGame().getAlivePlayersWW()
                .stream()
                .filter(playerWW -> playerWW.getRole().isCamp(Camp.VILLAGER))
                .filter(playerWW -> playerWW.getHonor() < -1)
                .forEach(playerWW -> getGame().getVoteManager().setVotes(playerWW, getGame().getVoteManager().getVotes(playerWW) + 1));
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onHonorChange(HonorChangeEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();

        if (!playerWW.getRole().isCamp(Camp.VILLAGER)) {
            return;
        }

        if (playerWW.getHonor() == -3 && !playerWithFewerHeart.contains(playerWW)) {
            playerWithFewerHeart.add(playerWW);
            playerWW.removePlayerMaxHealth(2);
        }

        if (playerWW.getHonor() == 3 && !playerWithExtraHeart.contains(playerWW)) {
            playerWithExtraHeart.add(playerWW);
            playerWW.addPlayerMaxHealth(2);
        }
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onHonorChangeNeutral(HonorChangeEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();

        IRole role = playerWW.getRole();

        if (!isSolitary(role)) {
            return;
        }

        if (event.getOldHonor() == 3) {
            role.setDisplayRole(null);
            role.setDisplayCamp(null);
            return;
        }

        if (playerWW.getHonor() == 3) {
            role.setDisplayRole(this.getGame().getAlivePlayersWW()
                    .stream()
                    .map(IPlayerWW::getRole)
                    .filter(roles -> roles.isCamp(Camp.VILLAGER))
                    .map(IRole::getKey)
                    .findFirst()
                    .orElse(RoleBase.VILLAGER));
            role.setDisplayCamp(Camp.VILLAGER.getKey());
        }
    }

    @GameEventHandler(ignoreCancelled = true)
    private void onPatchPotion(RequestStrengthRateEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();

        if (!playerWW.getRole().isWereWolf()) {
            return;
        }

        switch (playerWW.getHonor()) {
            case 1:
                event.setStrengthRate(event.getStrengthRate() * 11 / 12);
                break;
            case 2:
                event.setStrengthRate(event.getStrengthRate() * 5 / 6);
                break;
            case 3:
                event.setStrengthRate(event.getStrengthRate() * 3 / 4);
                break;
        }
    }

    @GameEventHandler(ignoreCancelled = true)
    private void onNight(NightEvent event) {

        getGame().getAlivePlayersWW()
                .stream()
                .filter(playerWW -> playerWW.getRole().isWereWolf())
                .forEach(playerWW -> {
                    switch (playerWW.getHonor()) {
                        case -2:
                        case -3:
                            playerWW.addPlayerHealth(2);
                            break;
                        case 3:
                            String playerNearWWList = getGame().getPlayersWW()
                                    .stream()
                                    .filter(playerWW1 -> playerWW1.isState(StatePlayer.ALIVE))
                                    .filter(playerWW1 -> playerWW1.distance(playerWW) < 80)
                                    .map(IPlayerWW::getName)
                                    .collect(Collectors.joining(", "));
                            playerWW.sendMessageWithKey(Prefix.ORANGE, "werewolf.configurations.honor.list_near_player", Formatter.format("&list&", playerNearWWList));
                            break;
                    }
                });
    }

    @GameEventHandler(ignoreCancelled = true)
    private void onDay(DayEvent event) {

        // Un épisode commence un jour impair
        if (event.getNumber() % 2 == 1) {
            sendCampCountToNeutrals();
            punishOversizedGroups();
        }

        getGame().getPlayersWW()
                .stream()
                .filter(playerWW -> playerWW.isState(StatePlayer.ALIVE))
                .filter(playerWW -> isSolitary(playerWW.getRole()))
                .forEach(playerWW -> {
                    switch (playerWW.getHonor()) {
                        case -2:
                        case -3:
                            playerWW.addPlayerHealth(2);
                            break;
                        case 3:
                            String playerNearWWList = getGame().getAlivePlayersWW()
                                    .stream()
                                    .filter(playerWW1 -> playerWW1.distance(playerWW) < 80)
                                    .map(IPlayerWW::getName)
                                    .collect(Collectors.joining(", "));
                            playerWW.sendMessageWithKey(Prefix.ORANGE, "werewolf.configurations.honor.list_near_player", Formatter.format("&list&", playerNearWWList));
                            break;
                    }
                });
    }

    /**
     * Spec : le Loup-Garou Blanc, et tout loup solitaire, suit le tableau des Loups-Garous
     * et n'a donc pas les effets réservés aux rôles solitaires.
     */
    private static boolean isSolitary(IRole role) {
        return role.isNeutral() && !role.isWereWolf();
    }

    /**
     * Spec : ne pas respecter les groupes coûte 1 d'Honneur au Village et rapproche les autres de 0.
     * Le Ronin a son propre tableau et s'en charge lui-même.
     */
    private void punishOversizedGroups() {
        Set<IPlayerWW> playersWW = getGame().getAlivePlayersWW()
                .stream()
                .filter(playerWW -> !playerWW.getRole().isKey(RoleBase.RONIN))
                .filter(playerWW -> GroupUtils.isInOversizedGroup(getGame(), playerWW))
                .collect(Collectors.toSet());

        if (playersWW.isEmpty()) return;

        OversizedGroupEvent event = new OversizedGroupEvent(playersWW);
        GameEvents.call(event);

        if (event.isCancelled()) return;

        event.getPlayersWW()
                .forEach(playerWW -> {
                    if (playerWW.getRole().isCamp(Camp.VILLAGER)) {
                        playerWW.modifyHonor(-1);
                    } else {
                        playerWW.modifyHonorTowardZero();
                    }
                });
    }

    /**
     * Spec (Honneur, rôles solitaires) : nombre de Villageois à +2 et +3, de Loups-Garous à -2 et -3.
     */
    private void sendCampCountToNeutrals() {
        getGame().getAlivePlayersWW()
                .stream()
                .filter(playerWW -> isSolitary(playerWW.getRole()))
                .filter(playerWW -> Math.abs(playerWW.getHonor()) >= 2)
                .forEach(playerWW -> {
                    Camp camp = playerWW.getHonor() > 0 ? Camp.VILLAGER : Camp.WEREWOLF;
                    int count = (int) getGame().getAlivePlayersWW().stream()
                            .filter(playerWW1 -> playerWW1.getRole().isCamp(camp))
                            .count();
                    playerWW.sendMessageWithKey(Prefix.ORANGE, camp == Camp.VILLAGER
                                    ? "werewolf.configurations.honor.villager_count"
                                    : "werewolf.configurations.honor.werewolf_count",
                            Formatter.number(count));
                });
    }

    @GameEventHandler(ignoreCancelled = true)
    private void onPlayerDamage(PlayerDamageEvent event) {


        OnlinePlayer player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        IPlayerWW playerWW = getGame().getPlayerWW(uuid).orElse(null);

        if (playerWW == null) return;

        if (playerWW.getRole().isCamp(Camp.VILLAGER)) return;

        if (event.getCause() != DamageCause.FALL) return;

        if (playerWW.getHonor() != -3) {
            return;
        }

        event.setCancelled(true);
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onPlayerDeathBySolo(PlayerKilledEvent event) {

        if (event.getKiller() == null) return;

        OnlinePlayer killer = event.getKiller();

        IPlayerWW playerWW = getGame().getPlayerWW(killer.getUniqueId()).orElse(null);

        if (playerWW == null) {
            return;
        }

        if (!isSolitary(playerWW.getRole())) {
            return;
        }

        switch (playerWW.getHonor()) {
            case -1:
                playerWW.addPotionModifier(PotionModifier.add(UniversalPotionEffectType.SPEED, 30 * 20, 0, playerWW.getRole().getKey()));
                playerWW.addPlayerAbsorptionHealth(2);
                break;
            case -2:
                playerWW.addPotionModifier(PotionModifier.add(UniversalPotionEffectType.SPEED, 30 * 20, 0, playerWW.getRole().getKey()));
                playerWW.addPotionModifier(PotionModifier.add(UniversalPotionEffectType.ABSORPTION, 30 * 20, 0, playerWW.getRole().getKey()));
                break;
            case -3:
                playerWW.addPotionModifier(PotionModifier.add(UniversalPotionEffectType.SPEED, 60 * 20, 0, playerWW.getRole().getKey()));
                playerWW.addPotionModifier(PotionModifier.add(UniversalPotionEffectType.ABSORPTION, 60 * 20, 0, playerWW.getRole().getKey()));
                break;

        }
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onSpyInfo(SpyInfoEvent event) {

        IPlayerWW target = event.getTargetWW();

        if (!isSolitary(target.getRole())) {
            return;
        }

        if (target.getHonor() < 1) {
            return;
        }

        if (target.getHonor() >= 2) {
            target.sendMessageWithKey(Prefix.RED, "werewolf.configurations.honor.spy_info_role",
                    Formatter.role(getGame().translate(event.getPlayerWW().getRole().getKey())));
            return;
        }

        target.sendMessageWithKey(Prefix.RED, "werewolf.configurations.honor.spy_info");
    }

}
