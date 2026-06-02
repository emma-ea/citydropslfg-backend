/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import com.oddlycodes.config.JwtProvider;
import com.oddlycodes.entity.Player;
import com.oddlycodes.entity.enums.PlayerStatus;
import com.oddlycodes.exception.AppException;
import com.oddlycodes.model.EpicTokenResponse;
import com.oddlycodes.model.EpicUserInfo;
import com.oddlycodes.utils.EntityUtils;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;
import org.apache.commons.lang3.StringUtils;

/**
 * Orchestrates the post-callback half of the Epic OAuth flow:
 * code exchange → userinfo lookup → Player upsert → JWT mint → WS push.
 *
 * @author root
 */
@Stateless
public class AuthService {

    @Inject
    private EpicOAuthClient epicClient;

    @Inject
    private DatabaseService dbService;

    @Inject
    private EntityUtils entityUtils;

    @Inject
    private JwtProvider jwtProvider;

    @Inject
    private AuthSessionRegistry registry;
    
    @Inject
    private Logger logger;

    public void completeEpicAuth(String sessionId, String code) {
        if (registry.findSerial(sessionId).isEmpty()) {
            throw new AppException("Unknown or expired auth session");
        }

        logger.info("completeEpicAuth >>>>>>>>>>> 1");
        EpicTokenResponse token = epicClient.exchangeCode(code);
        logger.info("completeEpicAuth >>>>>>>>>>> 2");
        EpicUserInfo info = epicClient.fetchUserInfo(token.accessToken());
        logger.info("completeEpicAuth >>>>>>>>>>> 3");

        Player player = upsertPlayer(info);
        String jwt = jwtProvider.issue(player.getId(), player.getUsername(), player.getPlayerHandle());
        logger.info("completeEpicAuth >>>>>>>>>>> 4");
        registry.deliverJwt(sessionId, jwt);
    }

    private Player upsertPlayer(EpicUserInfo info) {
        String epicId = StringUtils.firstNonBlank(info.accountId(), info.sub());
        if (StringUtils.isBlank(epicId)) {
            throw new AppException("Epic userinfo missing account identifier");
        }

        List<Player> matches = dbService.getEm()
                .createQuery("SELECT p FROM Player p WHERE p.epicAccountId = :id", Player.class)
                .setParameter("id", epicId)
                .getResultList();

        if (!matches.isEmpty()) {
            Player p = matches.get(0);
            p.setLastLoginDate(LocalDateTime.now());
            entityUtils.idGenerator(p, p.getId());
            return dbService.getEm().merge(p);
        }

        Player p = new Player();
        p.setEpicAccountId(epicId);
        p.setUsername("epic-" + epicId);
        p.setPlayerHandle(buildHandle(info, epicId));
        p.setEmail(StringUtils.isBlank(info.email()) ? null : info.email());
        p.setLastLoginDate(LocalDateTime.now());
        p.setStatus(PlayerStatus.ACTIVE);
        p.setEmailVerified(Boolean.FALSE);

        entityUtils.idGenerator(p, "epic-oauth");
        dbService.getEm().persist(p);
        return p;
    }

    private String buildHandle(EpicUserInfo info, String epicId) {
        String suffix = epicId.length() >= 4 ? epicId.substring(0, 4) : epicId;
        if (StringUtils.isNotBlank(info.displayName())) {
            return info.displayName() + "#" + suffix;
        }
        return "player#" + suffix;
    }
    
    public Player setupPlayerPin(String userId, String pin) {
        List<Player> players = dbService.fetchById(Player.class, userId);
        if (players.isEmpty()) return null;
        
        Player player = players.get(0);
        
        String encodedPin = pin;
        
        player.setLoginPin(encodedPin);
        entityUtils.idGenerator(player, "player");
        dbService.getEm().merge(player);
        return player;
    }
    
    public Player verifyPlayerPin(String userId, String pin) {
        List<Player> players = dbService.fetchById(Player.class, userId);
        if (players.isEmpty()) return null;
        
        Player player = players.get(0);
        
        String encodedPin = player.getLoginPin();
        
        if (encodedPin.equals(pin) == false) {
            return null;
        }
        
        player.setLastLoginDate(LocalDateTime.now());
        dbService.getEm().merge(player);
        return player;
    }

    public Player retrievePlayer(String id) {
        List<Player> players = dbService.fetchById(Player.class, id);
        if (players.isEmpty()) {
            throw new AppException("No player with id provided");
        }
        return players.get(0);
    }

}
