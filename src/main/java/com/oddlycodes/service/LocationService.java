/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import com.oddlycodes.entity.Location;
import com.oddlycodes.entity.Player;
import com.oddlycodes.exception.AppException;
import com.oddlycodes.model.LocationRequest;
import com.oddlycodes.utils.EntityUtils;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.logging.Logger;
import org.apache.commons.lang3.StringUtils;

/**
 *
 * @author root
 */
@Stateless
public class LocationService {

    @Inject
    private DatabaseService dbService;

    @Inject
    private EntityUtils entityUtils;

    @Inject
    private Logger logger;

    public Location saveLocation(LocationRequest data, String actor) {
        Player p = dbService.getEm().find(Player.class, actor);
        if (p == null || Boolean.TRUE.equals(p.getDeleted())) {
            throw new AppException("Player not found: " + actor);
        }

        Location loc = new Location();
        loc.setLatitude(data.getLatitude());
        loc.setLongitude(data.getLongitude());
        loc.setCity(data.getCity());
        loc.setRadius((int) data.getRadius());

        entityUtils.idGenerator(loc, actor);
        dbService.getEm().persist(loc);

        p.setLocation(loc);
        entityUtils.idGenerator(p, actor);
        dbService.getEm().merge(p);

        return loc;
    }

    public int playersInLocatioin(String city) {
        if (StringUtils.isBlank(city)) {
            return 0;
        }
        Long count = dbService.getEm()
                .createQuery(
                        "SELECT COUNT(p) FROM Player p "
                        + "WHERE p.location.city = :city "
                        + "AND (p.deleted = FALSE OR p.deleted IS NULL)",
                        Long.class)
                .setParameter("city", city)
                .getSingleResult();
        return count == null ? 0 : count.intValue();
    }

}
