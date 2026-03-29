package Stadnina.rest;

import Stadnina.controller.StableController;
import Stadnina.entity.Horse;
import Stadnina.entity.Rating;
import Stadnina.entity.Stable;
import Stadnina.rest.dto.HorseRequest;
import Stadnina.rest.dto.RatingRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/horse")
public class HorseRestController {
    private final StableController stableController;

    public HorseRestController(StableController stableController) {
        this.stableController = stableController;
    }

    //POST /api/horse - dodaje konia do stadniny
    @PostMapping
    public ResponseEntity<?> addHorse(@RequestBody HorseRequest request) {
        try {
            if (request.stableId == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Brak stableId"));
            }

            Stable stable = stableController.getStable(request.stableId);
            if (stable == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Stadnina o id=" + request.stableId + " nie istnieje"));
            }

            if (stable.getHorseList().size() >= stable.getMaxCapacity()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Stadnina osiągnęła maksymalną pojemność"));
            }

            Horse horse = new Horse(
                    request.name,
                    request.breed,
                    request.type,
                    request.status,
                    request.age,
                    request.price,
                    request.weight,
                    request.condition
            );

            stableController.addHorseToStable(request.stableId, horse);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Koń dodany pomyślnie"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    //DELETE /api/horse/{id}  - usuwa konia ze stadniny (listy)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteHorse(@PathVariable Long id) {
        try {
            Horse horse = stableController.getHorse(id);
            if (horse == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Koń o id=" + id + " nie istnieje"));
            }

            stableController.removeHorse(id);
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    //GET /api/horse/rating/{id} - zwraca średnią ocenę konia
    @GetMapping("/rating/{id}")
    public ResponseEntity<?> getAverageRating(@PathVariable Long id) {
        try {
            Horse horse = stableController.getHorse(id);
            if (horse == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Koń o id=" + id + " nie istnieje"));
            }

            List<Rating> ratings = stableController.getRatingsForHorse(id);
            double avg = ratings.isEmpty() ? 0.0 :
                    ratings.stream().mapToInt(Rating::getScore).average().orElse(0.0);

            return ResponseEntity.ok(Map.of(
                    "horseId", id,
                    "average", avg
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    //POST /api/horse/rating - dodaje ocenę do konia
    @PostMapping("/rating")
    public ResponseEntity<?> addRating(@RequestBody RatingRequest request) {
        try {
            Horse horse = stableController.getHorse(request.horseId);
            if (horse == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Koń o id=" + request.horseId + " nie istnieje"));
            }

            if (request.score < 0 || request.score > 5) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Ocena musi być w zakresie 0–5"));
            }

            stableController.addRatingToHorse(
                    request.horseId,
                    request.score,
                    request.description
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Ocena dodana pomyślnie"));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    //-----------------------------------------------------------------------------------------------------------------

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateHorseStatus(@PathVariable Long id,
                                               @RequestParam Horse.HorseStatus status) {
        try {
            stableController.updateHorseStatus(id, status);

            return ResponseEntity.ok(Map.of(
                    "horseId", id,
                    "newStatus", status
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }
}
