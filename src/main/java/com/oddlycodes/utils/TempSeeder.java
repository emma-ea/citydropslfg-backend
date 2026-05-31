/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.utils;

import com.oddlycodes.entity.CityDrop;
import com.oddlycodes.entity.CityDropChat;
import com.oddlycodes.entity.Location;
import com.oddlycodes.entity.Player;
import com.oddlycodes.entity.enums.PlayFormat;
import com.oddlycodes.entity.enums.PlayLevel;
import com.oddlycodes.entity.enums.PlayStatus;
import com.oddlycodes.entity.enums.PlayerStatus;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.ejb.TransactionManagement;
import jakarta.ejb.TransactionManagementType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.UserTransaction;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 *
 * @author root
 */
@Singleton
@Startup
@TransactionManagement(TransactionManagementType.BEAN)
public class TempSeeder {

    private static final Logger LOGGER = Logger.getLogger(TempSeeder.class.getName());

    private static final String ACTOR = "seeder";

    private static final String[][] CITIES = {
        // city, iso, lat, lon
        {"Lagos", "NG", "6.5244", "3.3792"},
        {"Accra", "GH", "5.6037", "-0.1870"},
        {"Nairobi", "KE", "-1.2921", "36.8219"},
        {"New York", "US", "40.7128", "-74.0060"},
        {"London", "GB", "51.5074", "-0.1278"},
        {"Tokyo", "JP", "35.6762", "139.6503"}
    };

    private static final String[] HANDLES = {
        "ALPHA", "BRAVO", "CIPHER", "DELTA", "ECHO", "FALCON",
        "GHOST", "HYDRA", "IRIS", "JET", "KILO", "LYNX", "MAKO",
        "NOVA", "ONYX", "PULSE", "QUILL", "RAVEN", "SIGMA", "TALON"
    };

    private static final String[] DROP_TITLES = {
        "Friday Night Funk", "Sunday Cyphers", "Underground Drop",
        "Block Party Drop", "Midnight Run", "Cypher Royale",
        "Showdown XII", "Rooftop Session", "Sneaker Pop-up", "Echo Quarter"
    };

    private static final String[] DROP_DESCRIPTIONS = {
        "Bring your A-game.",
        "Casual meetup, no stakes.",
        "Ranked drop, top recruits only.",
        "First-timers welcome.",
        "Limited spots — RSVP required.",
        "After-party at the usual spot."
    };

    private static final String[] CHAT_COMMENTS = {
        "yo when does this start?",
        "I'm bringing two recruits",
        "down for it",
        "fire",
        "any space left?",
        "wagwan",
        "let's gooo",
        "wait you crazy",
        "see y'all there",
        "what's the dress code?",
        "running late, save me a spot",
        "first one"
    };

    @PersistenceContext(unitName = "citydropPU")
    private EntityManager em;

    @Resource
    private UserTransaction utx;

    @Inject
    private EntityUtils entityUtils;

    @Inject
    @ConfigProperty(name = "seed.enabled", defaultValue = "true")
    private boolean enabled;

    @PostConstruct
    public void seed() {
        if (!enabled) {
            LOGGER.info("TempSeeder disabled via seed.enabled=false");
            return;
        }
        try {
            utx.begin();
            doSeed();
            utx.commit();
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Seeder failed", ex);
            try {
                utx.rollback();
            } catch (Exception rollbackEx) {
                LOGGER.log(Level.WARNING, "Rollback failed", rollbackEx);
            }
        }
    }

    private void doSeed() {
        Long existing = em.createQuery("SELECT COUNT(p) FROM Player p", Long.class)
                .getSingleResult();
        if (existing != null && existing > 0) {
            LOGGER.log(Level.INFO, "Seed skipped — Player table already has {0} rows", existing);
            return;
        }

        Random rnd = new Random(42);

        List<Location> locations = seedLocations();
        List<Player> players = seedPlayers(locations, rnd);
        List<CityDrop> drops = seedDrops(players, rnd);
        seedChats(drops, players, rnd);

        LOGGER.log(Level.INFO,
                "Seed complete: {0} locations, {1} players, {2} drops, ~20 chats",
                new Object[]{locations.size(), players.size(), drops.size()});
    }

    private List<Location> seedLocations() {
        List<Location> locations = new ArrayList<>();
        for (String[] city : CITIES) {
            Location loc = new Location();
            loc.setCity(city[0]);
            loc.setCountryIso(city[1]);
            loc.setLatitude(Double.parseDouble(city[2]));
            loc.setLongitude(Double.parseDouble(city[3]));
            loc.setRadius(10);
            entityUtils.idGenerator(loc, ACTOR);
            em.persist(loc);
            locations.add(loc);
        }
        return locations;
    }

    private List<Player> seedPlayers(List<Location> locations, Random rnd) {
        List<Player> players = new ArrayList<>(HANDLES.length);
        for (int i = 0; i < HANDLES.length; i++) {
            String handle = HANDLES[i];
            Player p = new Player();
            p.setPlayerHandle(handle);
            p.setUsername(handle.toLowerCase() + (i + 1));
            p.setEmail(handle.toLowerCase() + "@example.com");
            p.setLocation(locations.get(rnd.nextInt(locations.size())));
            p.setLastLoginDate(LocalDateTime.now().minusHours(rnd.nextInt(72)));
            p.setEmailVerified(rnd.nextBoolean());
            p.setStatus(PlayerStatus.ACTIVE);
            entityUtils.idGenerator(p, ACTOR);
            em.persist(p);
            players.add(p);
        }
        return players;
    }

    private List<CityDrop> seedDrops(List<Player> players, Random rnd) {
        PlayFormat[] formats = PlayFormat.values();
        PlayLevel[] levels = PlayLevel.values();
        PlayStatus[] statuses = {PlayStatus.PENDING, PlayStatus.ONGOING, PlayStatus.DRAFT};

        List<CityDrop> drops = new ArrayList<>(DROP_TITLES.length);
        for (int i = 0; i < DROP_TITLES.length; i++) {
            CityDrop cd = new CityDrop();
            cd.setTitle(DROP_TITLES[i]);
            cd.setDescription(DROP_DESCRIPTIONS[rnd.nextInt(DROP_DESCRIPTIONS.length)]);
            cd.setDateTime(LocalDateTime.now().plusDays(1 + rnd.nextInt(30)));

            Player leader = players.get(rnd.nextInt(players.size()));
            cd.setCellLeader(leader);

            PlayFormat format = formats[rnd.nextInt(formats.length)];
            cd.setPlayFormat(format);
            cd.setPlayLevel(levels[rnd.nextInt(levels.length)]);
            cd.setActionStatus(statuses[rnd.nextInt(statuses.length)]);

            Set<Player> recruits = new HashSet<>();
            int slots = Math.max(0, format.getCount() - 1);
            int wanted = rnd.nextInt(slots + 1);
            while (recruits.size() < wanted) {
                Player candidate = players.get(rnd.nextInt(players.size()));
                if (!candidate.getId().equals(leader.getId())) {
                    recruits.add(candidate);
                }
            }
            cd.setRecruits(recruits);

            entityUtils.idGenerator(cd, ACTOR);
            em.persist(cd);
            drops.add(cd);
        }
        return drops;
    }

    private void seedChats(List<CityDrop> drops, List<Player> players, Random rnd) {
        for (int i = 0; i < 20; i++) {
            CityDropChat chat = new CityDropChat();
            chat.setComment(CHAT_COMMENTS[rnd.nextInt(CHAT_COMMENTS.length)]);
            chat.setCityDrop(drops.get(rnd.nextInt(drops.size())));

            String author = players.get(rnd.nextInt(players.size())).getId();
            entityUtils.idGenerator(chat, author);
            em.persist(chat);
        }
    }

}
