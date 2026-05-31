/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import com.oddlycodes.entity.CityDrop;
import com.oddlycodes.entity.Player;
import com.oddlycodes.entity.enums.PlayStatus;
import com.oddlycodes.exception.AppException;
import com.oddlycodes.model.CityDropRequest;
import com.oddlycodes.model.JoinDropRequest;
import com.oddlycodes.utils.EntityUtils;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import java.util.logging.Logger;

/**
 *
 * @author root
 */
@Stateless
public class CityDropService {

    @Inject
    private DatabaseService dbService;

    @Inject
    private EntityUtils entityUtils;

    @Inject
    private Logger logger;

    public List<CityDrop> fetchDrops() {
        return dbService.fetch(CityDrop.class);
    }

    public CityDrop joinDrop(JoinDropRequest data, String actor) {
        CityDrop cd = findDrop(data.dropId());

        if (cd.getPlayFormat() == null) {
            throw new AppException("CityDrop has no play format set");
        }

        if (cd.getCellLeader() != null && actor.equals(cd.getCellLeader().getId())) {
            throw new AppException("Cell leader cannot join their own drop");
        }

        int joined = cd.getRecruits() == null ? 0 : cd.getRecruits().size();
        if (joined >= cd.getPlayFormat().getCount()) {
            throw new AppException("CityDrop is full");
        }

        boolean alreadyJoined = cd.getRecruits().stream()
                .anyMatch(p -> actor.equals(p.getId()));
        if (alreadyJoined) {
            throw new AppException("Player has already joined this drop");
        }

        Player player = dbService.getEm().find(Player.class, actor);
        if (player == null || Boolean.TRUE.equals(player.getDeleted())) {
            throw new AppException("Player not found: " + actor);
        }

        cd.getRecruits().add(player);
        entityUtils.idGenerator(cd, actor);
        return dbService.getEm().merge(cd);
    }

    public CityDrop findDrop(String id) {
        CityDrop cd = dbService.getEm().find(CityDrop.class, id);
        if (cd == null || Boolean.TRUE.equals(cd.getDeleted())) {
            throw new AppException("CityDrop not found: " + id);
        }
        return cd;
    }

    public CityDrop saveDrop(CityDropRequest data, String actor) {
        CityDrop cd = new CityDrop();
        cd.setTitle(data.title());
        cd.setDescription(data.description());
        cd.setDateTime(data.dateTime());
        cd.setActionStatus(PlayStatus.PENDING);
        cd.setPlayFormat(data.format());
        cd.setPlayLevel(data.level());

        entityUtils.idGenerator(cd, actor);
        dbService.getEm().persist(cd);
        return cd;
    }

    public CityDrop updateDrop(String id, CityDropRequest data, String actor) {
        CityDrop cd = findDrop(id);
        cd.setTitle(data.title());
        cd.setDescription(data.description());
        cd.setDateTime(data.dateTime());
        cd.setPlayFormat(data.format());
        cd.setPlayLevel(data.level());

        entityUtils.idGenerator(cd, actor);
        return dbService.getEm().merge(cd);
    }

    public void deleteDrop(String id, String actor) {
        CityDrop cd = findDrop(id);
        entityUtils.deleteEntity(cd, actor);
        dbService.getEm().merge(cd);
    }

}
