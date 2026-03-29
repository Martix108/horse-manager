package Stadnina;

import Stadnina.entity.Horse;
import Stadnina.entity.Horse.HorseStatus;
import Stadnina.entity.Horse.HorseType;
import Stadnina.entity.Stable;
import Stadnina.rest.HorseRestController;
import Stadnina.rest.StableRestController;
import Stadnina.rest.dto.HorseRequest;
import Stadnina.rest.dto.RatingRequest;
import Stadnina.rest.dto.StableRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({HorseRestController.class, StableRestController.class})
public class HorseStableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private Stadnina.controller.StableController stableController; // serwis

    private Horse horse;
    private Stable stable;

    @BeforeEach
    void setup() {
        horse = new Horse("Burek", "Arabian", HorseType.ZIMNOKRWISTY, HorseStatus.AKTYWNY, 5, 1000.0, 500.0, HorseCondition.ZDROWY);
        horse.setId(1L);

        stable = new Stable("Test Stable", 5);
        stable.addHorse(horse);

        // mocki
        when(stableController.getHorse(1L)).thenReturn(horse);
        when(stableController.getStable(1L)).thenReturn(stable);
        doNothing().when(stableController).removeHorse(1L);
        doNothing().when(stableController).addHorseToStable(eq(1L), any(Horse.class));
    }

    @Test
    void testDeleteHorse() throws Exception {
        mockMvc.perform(delete("/api/horse/1"))
                .andExpect(status().isNoContent());

        verify(stableController, times(1)).removeHorse(1L);
    }

    @Test
    void testAddHorse() throws Exception {
        HorseRequest request = new HorseRequest();
        request.stableId = 1L;
        request.name = "Burek";
        request.breed = "Arabian";
        request.type = HorseType.ZIMNOKRWISTY;
        request.status = HorseStatus.AKTYWNY;
        request.age = 5;
        request.price = 1000;
        request.weight = 500;
        request.condition = HorseCondition.ZDROWY;

        mockMvc.perform(post("/api/horse")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(stableController, times(1)).addHorseToStable(eq(1L), any(Horse.class));
    }

    @Test
    void testGetAverageRating() throws Exception {
        when(stableController.getRatingsForHorse(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/horse/rating/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horseId").value(1))
                .andExpect(jsonPath("$.average").value(0.0));
    }

    @Test
    void testAddRating() throws Exception {
        RatingRequest request = new RatingRequest();
        request.horseId = 1L;
        request.score = 5;
        request.description = "Super koń";

        mockMvc.perform(post("/api/horse/rating")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(stableController, times(1)).addRatingToHorse(1L, 5, "Super koń");
    }

    @Test
    void testGetAllStables() throws Exception {
        when(stableController.getStables()).thenReturn(List.of(stable));

        mockMvc.perform(get("/api/stable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stableName").value("Test Stable"))
                .andExpect(jsonPath("$[0].maxCapacity").value(5));
    }

    @Test
    void testGetHorsesForStable() throws Exception {
        mockMvc.perform(get("/api/stable/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Burek"))
                .andExpect(jsonPath("$[0].breed").value("Arabian"));
    }

    @Test
    void testAddStable() throws Exception {
        StableRequest request = new StableRequest();
        request.stableName = "Nowa";
        request.maxCapacity = 5;

        mockMvc.perform(post("/api/stable")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(stableController, times(1)).addStable(any());
    }

    @Test
    void testDeleteStable() throws Exception {
        mockMvc.perform(delete("/api/stable/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Stadnina o id=1 została usunięta"));

        verify(stableController, times(1)).deleteStable(1L);
    }

    @Test
    void testGetStableFill() throws Exception {
        mockMvc.perform(get("/api/stable/1/fill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stableId").value(1))
                .andExpect(jsonPath("$.horseCount").value(1))
                .andExpect(jsonPath("$.maxCapacity").value(5))
                .andExpect(jsonPath("$.fillPercent").value(20.0));
    }
}
