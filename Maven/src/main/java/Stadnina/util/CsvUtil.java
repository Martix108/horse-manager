package Stadnina.util;

import Stadnina.dao.HorseDao;
import Stadnina.dao.StableDao;
import Stadnina.entity.Horse;
import Stadnina.entity.Rating;
import Stadnina.entity.Stable;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CsvUtil {
    public static void exportStableToCsv(long stableId, String filename) throws IOException {
        StableDao stableDao = new StableDao();
        HorseDao horseDao = new HorseDao();

        Stable stable = stableDao.getStableWithHorses(stableId);
        if (stable == null) {
            throw new IOException("Stajnia nie istnieje w bazie.");
        }

        List<Horse> horses = horseDao.getAllForStableWithRatings(stableId);

        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {

            // Stable
            pw.println("# Stable");
            pw.println("id,nazwa,maxCapacity");
            pw.println(stable.getId() + "," + stable.getStableName() + "," + stable.getMaxCapacity());

            // Horses
            pw.println();
            pw.println("# Horses");
            pw.println("id,name,breed,type,status,age,price,weight,condition");

            for (Horse h : horses) {
                pw.println(
                        h.getId() + "," +
                                h.getName() + "," +
                                h.getBreed() + "," +
                                h.getType() + "," +
                                h.getStatus() + "," +
                                h.getAge() + "," +
                                h.getPrice() + "," +
                                h.getWeight() + "," +
                                h.getCondition()
                );
            }

            // Ratings na samym dole
            pw.println();
            pw.println("# Ratings");
            pw.println("horseId,score,description,date");

            for (Horse h : horses) {
                if (h.getRatings() != null && !h.getRatings().isEmpty()) {
                    for (Rating r : h.getRatings()) {
                        pw.println(
                                h.getId() + "," +
                                        r.getScore() + "," +
                                        r.getDescription() + "," +
                                        r.getDate()
                        );
                    }
                }
            }
        }
    }

    public static Stable importStableFromCsv(String filename) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            Stable stable = null;
            List<Horse> horses = new ArrayList<>();
            boolean readingHorses = false;
            boolean readingRatings = false;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split(",");

                if (!readingHorses) {
                    if (parts[0].equals("id")) continue;
                    String name = parts[1];
                    int maxCap = Integer.parseInt(parts[2]);
                    stable = new Stable(name, maxCap);
                    stable.getHorseList().clear();
                    readingHorses = true;
                } else if (parts[0].equals("horseId") || parts[0].equals("id")) {
                    // nagłówek Ratings lub Horses, pomijamy
                    if (parts[0].equals("horseId")) readingRatings = true;
                    continue;
                } else if (!readingRatings) {
                    // wczytujemy konie
                    Horse h = new Horse(
                            parts[1], // name
                            parts[2], // breed
                            Horse.HorseType.valueOf(parts[3]),
                            Horse.HorseStatus.valueOf(parts[4]),
                            Integer.parseInt(parts[5]), // age
                            Double.parseDouble(parts[6]), // price
                            Double.parseDouble(parts[7]), // weight
                            Enum.valueOf(Stadnina.HorseCondition.class, parts[8])
                    );
                    stable.addHorse(h);
                    horses.add(h);
                } else {
                    // wczytujemy oceny
                    String horseName = parts[0]; // w CSV zapisaliśmy name zamiast ID
                    int score = Integer.parseInt(parts[1]);
                    String description = parts[2];
                    java.time.LocalDate date = parts.length > 3 ? java.time.LocalDate.parse(parts[3]) : java.time.LocalDate.now();

                    Horse horse = horses.stream()
                            .filter(h -> h.getName().equals(horseName))
                            .findFirst()
                            .orElse(null);

                    if (horse != null) {
                        if (horse.getRatings() == null) horse.setRatings(new ArrayList<>());
                        Rating r = new Rating(score, horse, description);
                        r.setDate(date);
                        horse.getRatings().add(r);
                    }
                }
            }

            return stable;
        }
    }
}
