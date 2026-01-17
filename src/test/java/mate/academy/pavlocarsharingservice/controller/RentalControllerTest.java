package mate.academy.pavlocarsharingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.config.TestcontainersConfig;
import mate.academy.pavlocarsharingservice.dto.RentalDto;
import mate.academy.pavlocarsharingservice.dto.RentalRequestDto;
import mate.academy.pavlocarsharingservice.service.RentalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@RequiredArgsConstructor
@ActiveProfiles("test")
@SuppressWarnings("removal")
public class RentalControllerTest extends TestcontainersConfig {

    private static final String BASE_URL = "/rentals";

    @MockitoBean
    private RentalService rentalService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_validRequest_returnsCreatedRentalDto() throws Exception {

        String email = "test@test.com";

        RentalRequestDto rentalRequestDto = new RentalRequestDto()
                .setRentalDate(LocalDate.of(2026, 1, 10))
                .setReturnDate(LocalDate.of(2026, 1, 15))
                .setCarId(1L);

        RentalDto rentalDto = new RentalDto();
        rentalDto.setId(1L);
        rentalDto.setRentalDate(LocalDate.of(2026, 1, 10));
        rentalDto.setReturnDate(LocalDate.of(2026, 1, 15));
        rentalDto.setCarId(1L);
        rentalDto.setUserId(5L);
        rentalDto.setUserEmail(email);


        when(rentalService.createRental(rentalRequestDto)).thenReturn(rentalDto);

        mockMvc.perform(post(BASE_URL) .with(user(email).roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rentalRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userEmail").value("test@test.com"));

    }

    @Test
    void getById_validId_returnsRentalDto() throws Exception {
        Long rentalId = 1L;

        RentalDto rentalDto = new RentalDto();
        rentalDto.setId(rentalId);
        rentalDto.setRentalDate(LocalDate.of(2026, 1, 10));
        rentalDto.setReturnDate(LocalDate.of(2026, 1, 15));
        rentalDto.setActualReturnDate(null);
        rentalDto.setCarId(1L);
        rentalDto.setCarBrand("BMW");
        rentalDto.setCarModel("X5");
        rentalDto.setUserId(5L);
        rentalDto.setUserEmail("test@test.com");

        when(rentalService.getRentalById(rentalId)).thenReturn(rentalDto);

        mockMvc.perform(get(BASE_URL + "/" + rentalId)
                        .with(user("test@test.com").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(rentalId))
                .andExpect(jsonPath("$.carId").value(1L))
                .andExpect(jsonPath("$.carBrand").value("BMW"))
                .andExpect(jsonPath("$.carModel").value("X5"))
                .andExpect(jsonPath("$.userId").value(5L))
                .andExpect(jsonPath("$.userEmail").value("test@test.com"));
    }

    @Test
    void getAll_validParams_returnsListOfRentalDto() throws Exception {
        Long userId = 5L;
        Boolean isActive = true;

        RentalDto rentalDto1 = new RentalDto();
        rentalDto1.setId(1L);
        rentalDto1.setRentalDate(LocalDate.of(2026, 1, 10));
        rentalDto1.setReturnDate(LocalDate.of(2026, 1, 15));
        rentalDto1.setCarId(1L);
        rentalDto1.setUserId(userId);
        rentalDto1.setUserEmail("test@test.com");

        RentalDto rentalDto2 = new RentalDto();
        rentalDto2.setId(2L);
        rentalDto2.setRentalDate(LocalDate.of(2026, 1, 11));
        rentalDto2.setReturnDate(LocalDate.of(2026, 1, 16));
        rentalDto2.setCarId(2L);
        rentalDto2.setUserId(userId);
        rentalDto2.setUserEmail("test@test.com");

        List<RentalDto> rentals = List.of(rentalDto1, rentalDto2);

        when(rentalService.getRentals(userId, isActive)).thenReturn(rentals);

        mockMvc.perform(get(BASE_URL)
                        .param("user_id", String.valueOf(userId))
                        .param("is_active", String.valueOf(isActive))
                        .with(user("test@test.com").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[0].userId").value(userId))
                .andExpect(jsonPath("$[0].userEmail").value("test@test.com"));
    }
    @Test
    void returnRental_validId_returnsReturnedRentalDto() throws Exception {
        Long rentalId = 1L;

        RentalDto returnedDto = new RentalDto();
        returnedDto.setId(rentalId);
        returnedDto.setRentalDate(LocalDate.of(2026, 1, 10));
        returnedDto.setReturnDate(LocalDate.of(2026, 1, 15));
        returnedDto.setActualReturnDate(LocalDate.of(2026, 1, 12));
        returnedDto.setCarId(1L);
        returnedDto.setUserId(5L);
        returnedDto.setUserEmail("test@test.com");

        when(rentalService.returnRental(rentalId)).thenReturn(returnedDto);

        mockMvc.perform(post(BASE_URL + "/" + rentalId + "/return")
                        .with(user("test@test.com").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.actualReturnDate").value("2026-01-12"));
    }
    @Test
    void create_withoutAuth_returnsForbidden() throws Exception {
        RentalRequestDto rentalRequestDto = new RentalRequestDto();
        rentalRequestDto.setRentalDate(LocalDate.of(2026, 1, 10));
        rentalRequestDto.setReturnDate(LocalDate.of(2026, 1, 15));
        rentalRequestDto.setCarId(1L);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rentalRequestDto)))
                .andExpect(status().isForbidden());
    }

}
