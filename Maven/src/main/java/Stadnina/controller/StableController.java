package Stadnina.controller;

import Stadnina.HorseCondition;
import Stadnina.dao.HorseDao;
import Stadnina.dao.RatingDao;
import Stadnina.dao.StableDao;
import Stadnina.entity.Horse;
import Stadnina.entity.Rating;
import Stadnina.entity.Stable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class StableController {
    private final StableDao stableDao = new StableDao();
    private final HorseDao horseDao = new HorseDao();
    private final RatingDao ratingRepo = new RatingDao();

    public void addStable(Stable stable) {
        stableDao.save(stable);
    }

    public void deleteStable(long stableId) {
        Stable s = stableDao.get(stableId);
        if (s != null) {
            stableDao.delete(s);
        }
    }

    public void addHorseToStable(long stableId, Horse horse) {
        Stable stable = stableDao.get(stableId);

        if (stable != null && stable.getHorseList().size() < stable.getMaxCapacity()) {
            stable.getHorseList().add(horse);
            horse.setStable(stable);

            horseDao.save(horse);
            stableDao.update(stable);
        }
    }

    public void removeHorse(long horseId) {
        Horse h = horseDao.get(horseId);
        horseDao.delete(h);
    }


    public List<Stable> getStables() {
        return stableDao.getAll();
    }

    public Stable getStable(long stableId) {
        return stableDao.get(stableId);
    }

    public List<Horse> getHorses() {
        return horseDao.getAll();
    }

    public Horse getHorse(Long id) {
        return horseDao.get(id);
    }

    public List<Stable> sortStablesByHorseCountDesc() {
        return stableDao.getAllSortedByHorseCountDesc();
    }

    public List<Horse> searchHorses(Long stableId, String fragment, HorseCondition cond) {
        Stable stable = stableDao.get(stableId);
        if (stable == null) return List.of();

        return horseDao.search(stableId, fragment, cond);
    }

    public void addRatingToHorse(Long horseId, int value, String description) {
        Horse horse = getHorse(horseId);
        if (horse == null) throw new RuntimeException("Koń nie istnieje");

        Rating r = new Rating(value, horse, description);
        ratingRepo.save(r);
    }

    public List<Rating> getRatingsForHorse(Long horseId) {
        return ratingRepo.getAllForHorse(horseId);
    }

    public List<Horse> getHorsesForStable(long stableId) {
        return horseDao.getAllForStable(stableId);
    }

    public Map<Long, Object[]> getRatingStatsMap(long stableId) {
        Map<Long, Object[]> map = new HashMap<>();
        for (Object[] row : horseDao.getRatingStatsForStable(stableId)) {
            Long horseId = (Long) row[0];
            Long count = (Long) row[2];
            Double avg = (Double) row[3];
            map.put(horseId, new Object[]{count, avg});
        }
        return map;
    }

    public void updateHorseStatus(Long horseId, Horse.HorseStatus status) {
        Horse horse = horseDao.get(horseId);
        if (horse == null) {
            throw new RuntimeException("Koń nie istnieje");
        }
        horse.setStatus(status);
        horseDao.update(horse);
    }
}
