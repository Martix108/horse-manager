package Stadnina.rest;

import Stadnina.HorseCondition;
import Stadnina.controller.StableController;
import Stadnina.entity.Horse;
import Stadnina.entity.Stable;
import Stadnina.rest.dto.StableRequest;
import Stadnina.util.CsvUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stable")
public class StableRestController {
    private final StableController stableController;

    public StableRestController(StableController stableController) {
        this.stableController = stableController;
    }

    // GET /api/stable - zwraca wszystkie stadniny
    @GetMapping
    public ResponseEntity<?> getAllStables() {
        try {
            List<Map<String, Object>> response = stableController.getStables().stream()
                    .map(s -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", s.getId());
                        map.put("stableName", s.getStableName());
                        map.put("maxCapacity", s.getMaxCapacity());
                        map.put("horseCount", s.getHorseList().size());
                        return map;
                    }).toList();

            return ResponseEntity.ok(response);
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    // GET /api/stable/{id} - zwraca wszystkie konie w podanej stadninie
    @GetMapping("/{id}")
    public ResponseEntity<?> getHorsesForStable(@PathVariable Long id) {
        try {
            Stable stable = stableController.getStable(id);
            if (stable == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Stadnina o id=" + id + " nie istnieje"));
            }

            List<Map<String, Object>> horses = stable.getHorseList().stream()
                    .map(h -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", h.getId());
                        map.put("name", h.getName());
                        map.put("breed", h.getBreed());
                        map.put("type", h.getType());
                        map.put("status", h.getStatus());
                        map.put("age", h.getAge());
                        map.put("price", h.getPrice());
                        map.put("weight", h.getWeight());
                        map.put("condition", h.getCondition());
                        return map;
                    }).toList();

            return ResponseEntity.ok(horses);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    // GET /api/stable/{id}/csv - zwraca wszystkie konie w formie pliku CSV
    @GetMapping("/{id}/csv")
    public ResponseEntity<?> getHorsesCsv(@PathVariable Long id) {
        Stable stable = stableController.getStable(id);
        if (stable == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Stadnina o id=" + id + " nie istnieje"));
        }

        try {
            String tempFileName = "stable_" + id + ".csv";
            CsvUtil.exportStableToCsv(id, tempFileName);

            File csvFile = new File(tempFileName);
            byte[] csvBytes;
            try (FileInputStream fis = new FileInputStream(csvFile)) {
                csvBytes = fis.readAllBytes();
            }

            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=stable_" + id + ".csv")
                    .header("Content-Type", "text/csv")
                    .body(csvBytes);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd podczas generowania CSV: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    // POST /api/stable - dodaje nową stadninę
    @PostMapping
    public ResponseEntity<?> addStable(@RequestBody StableRequest request) {
        try {
            if (request.stableName == null || request.stableName.isBlank() || request.maxCapacity <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Nieprawidłowe dane stadniny"));
            }

            Stable stable = new Stable(request.stableName, request.maxCapacity);
            stableController.addStable(stable);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Stadnina dodana pomyślnie"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    // DELETE /api/stable/{id} - usuwa stadninę
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStable(@PathVariable Long id) {
        try {
            Stable stable = stableController.getStable(id);
            if (stable == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Stadnina o id=" + id + " nie istnieje"));
            }

            stableController.deleteStable(id);
            return ResponseEntity.ok(Map.of("message", "Stadnina o id=" + id + " została usunięta"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    // GET /api/stable/{id}/fill - zwraca zapełnienie stadniny
    @GetMapping("/{id}/fill")
    public ResponseEntity<?> getStableFill(@PathVariable Long id) {
        try {
            Stable stable = stableController.getStable(id);
            if (stable == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Stadnina o id=" + id + " nie istnieje"));
            }

            int horseCount = stable.getHorseList().size();
            int maxCapacity = stable.getMaxCapacity();
            double fillPercent = maxCapacity > 0 ? ((double) horseCount / maxCapacity) * 100 : 0;

            return ResponseEntity.ok(Map.of(
                    "stableId", id,
                    "horseCount", horseCount,
                    "maxCapacity", maxCapacity,
                    "fillPercent", fillPercent
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }

    //-----------------------------------------------------------------------------------------------------------------

    @GetMapping("/{id}/search")
    public ResponseEntity<?> searchHorses(
            @PathVariable Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) HorseCondition condition) {
        try {
            Stable stable = stableController.getStable(id);
            if (stable == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Stadnina o id=" + id + " nie istnieje"));
            }

            List<Horse> horses = stableController.searchHorses(id, name != null ? name : "", condition);

            List<Map<String, Object>> response = horses.stream()
                    .map(h -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", h.getId());
                        map.put("name", h.getName());
                        map.put("breed", h.getBreed());
                        map.put("type", h.getType());
                        map.put("status", h.getStatus());
                        map.put("age", h.getAge());
                        map.put("price", h.getPrice());
                        map.put("weight", h.getWeight());
                        map.put("condition", h.getCondition());
                        return map;
                    })
                    .toList();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd serwera: " + e.getMessage()));
        }
    }
}
