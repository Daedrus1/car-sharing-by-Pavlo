package mate.academy.pavlocarsharingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import mate.academy.pavlocarsharingservice.dto.CarDto;
import mate.academy.pavlocarsharingservice.dto.CarRequestDto;
import mate.academy.pavlocarsharingservice.model.CarTypeName;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
public class CarControllerTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("carsharing_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void dataSourceProps(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        r.add("spring.datasource.username", POSTGRES::getUsername);
        r.add("spring.datasource.password", POSTGRES::getPassword);
        r.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        r.add("spring.liquibase.enabled", () -> true);

    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @Test
    @DisplayName("POST /cars (MANAGER) -> 201")
    void createValidCar() throws Exception {

        String uniqueModel = "X5-" + System.nanoTime();

        CarRequestDto requestDto = new CarRequestDto()
                .setBrand("BMW")
                .setModel(uniqueModel)
                .setType(CarTypeName.SUV)
                .setDailyFee(BigDecimal.valueOf(100))
                .setInventory(3);

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        MvcResult result = mockMvc.perform(post("/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest)
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        CarDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), CarDto.class);

        Assertions.assertNotNull(actual.getId());
        Assertions.assertTrue(actual.getId() > 0);
        Assertions.assertAll(
                () -> Assertions.assertEquals("BMW", actual.getBrand()),
                () -> Assertions.assertEquals(uniqueModel, actual.getModel()),
                () -> Assertions.assertEquals(CarTypeName.SUV, actual.getType()),
                () -> Assertions.assertEquals(3, actual.getInventory()),
                () -> Assertions.assertEquals(0, actual.getDailyFee().compareTo(BigDecimal.valueOf(100)))
        );
    }

    @Test
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @Sql(scripts = "classpath:database.cars/add-two-cars.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database.cars/clean-cars.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getAllCars_whenCarsExist_returnsListOfCars() throws Exception {

        MvcResult result = mockMvc.perform(get("/cars")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();

        CarDto[] cars = objectMapper.readValue(json, CarDto[].class);

        assertEquals(2, cars.length);
    }

    @Test
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @Sql(scripts = "classpath:database.cars/add-two-cars.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database.cars/clean-cars.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getCarById_whenCarExists_returnsCarDto() throws Exception {

        Long carId = 1L;

        MvcResult result = mockMvc.perform(get("/cars/{id}", carId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();

        CarDto actual = objectMapper.readValue(json, CarDto.class);

        assertEquals(carId, actual.getId());
        assertEquals("Toyota", actual.getBrand());
        assertEquals("Camry", actual.getModel());
        assertEquals(CarTypeName.SEDAN, actual.getType());
    }


    @Test
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @Sql(scripts = "classpath:database.cars/clean-cars.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void getCarById_whenCarNotExists_returnsNotFound() throws Exception {
        long missingId = 999L;

        mockMvc.perform(get("/cars/{id}", missingId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    @Sql(scripts = "classpath:database.cars/add-two-cars.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database.cars/clean-cars.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void deleteCar_whenCarExists_deletesCar() throws Exception {

        mockMvc.perform(delete("/cars/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/cars/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }


}
