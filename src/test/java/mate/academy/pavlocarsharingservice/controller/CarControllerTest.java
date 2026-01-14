package mate.academy.pavlocarsharingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import mate.academy.pavlocarsharingservice.dto.CarDto;
import mate.academy.pavlocarsharingservice.dto.CarRequestDto;
import mate.academy.pavlocarsharingservice.model.CarTypeName;
import mate.academy.pavlocarsharingservice.repository.CarRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.shaded.org.apache.commons.lang3.builder.EqualsBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(scripts = "classpath:sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class CarControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CarRepository carRepository;

    @Test
    @WithMockUser(username = "admin", roles = {"MANAGER"})
    @DisplayName("Given MANAGER and valid request, when create car called, then car is created and returned")
    void createCar_whenManagerRole_thenCreated() throws Exception {
        CarRequestDto requestDto = new CarRequestDto()
                .setBrand("BMW")
                .setModel("X5")
                .setType(CarTypeName.SUV)
                .setInventory(5)
                .setDailyFee(BigDecimal.valueOf(100));

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        MvcResult result = mockMvc.perform(post("/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andReturn();

        CarDto actual = objectMapper.readValue(result.getResponse().getContentAsString(), CarDto.class);

        CarDto expected = new CarDto()
                .setBrand(requestDto.getBrand())
                .setModel(requestDto.getModel())
                .setType(requestDto.getType())
                .setInventory(requestDto.getInventory())
                .setDailyFee(requestDto.getDailyFee());

        assertTrue(EqualsBuilder.reflectionEquals(expected, actual, "id"));
    }

    @Test
    @WithMockUser(username = "user", roles = {"CUSTOMER"})
    @DisplayName("Given CUSTOMER and valid request, when create car called, then forbidden")
    void createCar_whenCustomerRole_thenForbidden() throws Exception {
        CarRequestDto requestDto = new CarRequestDto()
                .setBrand("BMW")
                .setModel("X5")
                .setType(CarTypeName.SUV)
                .setInventory(5)
                .setDailyFee(BigDecimal.valueOf(100));

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        mockMvc.perform(post("/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", roles = {"CUSTOMER"})
    @DisplayName("Given CUSTOMER role, when get all cars called, then ok")
    void getAllCars_whenCustomerRole_thenOk() throws Exception {
        mockMvc.perform(get("/cars"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"MANAGER"})
    @DisplayName("Given MANAGER role, when get all cars called, then ok")
    void getAllCars_whenManagerRole_thenOk() throws Exception {
        mockMvc.perform(get("/cars"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"MANAGER"})
    @DisplayName("Given existing car, when get car by id called, then ok and car returned")
    void getCarById_whenExists_thenOk() throws Exception {
        CarRequestDto requestDto = new CarRequestDto()
                .setBrand("Toyota")
                .setModel("Camry")
                .setType(CarTypeName.SEDAN)
                .setInventory(3)
                .setDailyFee(BigDecimal.valueOf(44));

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        MvcResult created = mockMvc.perform(post("/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andReturn();

        CarDto createdDto = objectMapper.readValue(created.getResponse().getContentAsString(), CarDto.class);

        MvcResult result = mockMvc.perform(get("/cars/" + createdDto.getId()))
                .andExpect(status().isOk())
                .andReturn();

        CarDto actual = objectMapper.readValue(result.getResponse().getContentAsString(), CarDto.class);

        assertEquals(createdDto.getId(), actual.getId());
        assertEquals("Toyota", actual.getBrand());
        assertEquals("Camry", actual.getModel());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"MANAGER"})
    @DisplayName("Given non-existing car id, when get car by id called, then not found")
    void getCarById_whenNotExists_thenNotFound() throws Exception {
        mockMvc.perform(get("/cars/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"MANAGER"})
    @DisplayName("Given existing car, when update car called, then ok and updated car returned")
    void updateCar_whenManagerRole_thenOk() throws Exception {
        CarRequestDto requestDto = new CarRequestDto()
                .setBrand("Audi")
                .setModel("A4")
                .setType(CarTypeName.SEDAN)
                .setInventory(2)
                .setDailyFee(BigDecimal.valueOf(80));

        String createJson = objectMapper.writeValueAsString(requestDto);

        MvcResult created = mockMvc.perform(post("/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andReturn();

        CarDto createdDto = objectMapper.readValue(created.getResponse().getContentAsString(), CarDto.class);

        CarRequestDto updateDto = new CarRequestDto()
                .setBrand("Audi")
                .setModel("A6")
                .setType(CarTypeName.SEDAN)
                .setInventory(10)
                .setDailyFee(BigDecimal.valueOf(120));

        String updateJson = objectMapper.writeValueAsString(updateDto);

        MvcResult updated = mockMvc.perform(put("/cars/" + createdDto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andReturn();

        CarDto actual = objectMapper.readValue(updated.getResponse().getContentAsString(), CarDto.class);

        assertEquals(createdDto.getId(), actual.getId());
        assertEquals("A6", actual.getModel());
        assertEquals(10, actual.getInventory());
        assertEquals(BigDecimal.valueOf(120), actual.getDailyFee());
    }

    @Test
    @WithMockUser(username = "user", roles = {"CUSTOMER"})
    @DisplayName("Given CUSTOMER role, when update car called, then forbidden")
    void updateCar_whenCustomerRole_thenForbidden() throws Exception {
        CarRequestDto updateDto = new CarRequestDto()
                .setBrand("Audi")
                .setModel("A6")
                .setType(CarTypeName.SEDAN)
                .setInventory(10)
                .setDailyFee(BigDecimal.valueOf(120));

        String updateJson = objectMapper.writeValueAsString(updateDto);

        mockMvc.perform(put("/cars/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"MANAGER"})
    @DisplayName("Given existing car, when delete car called, then no content")
    void deleteCar_whenManagerRole_thenNoContent() throws Exception {
        CarRequestDto requestDto = new CarRequestDto()
                .setBrand("Nissan")
                .setModel("Juke")
                .setType(CarTypeName.SUV)
                .setInventory(1)
                .setDailyFee(BigDecimal.valueOf(55));

        String jsonRequest = objectMapper.writeValueAsString(requestDto);

        MvcResult created = mockMvc.perform(post("/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andReturn();

        CarDto createdDto = objectMapper.readValue(created.getResponse().getContentAsString(), CarDto.class);

        mockMvc.perform(delete("/cars/" + createdDto.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "user", roles = {"CUSTOMER"})
    @DisplayName("Given CUSTOMER role, when delete car called, then forbidden")
    void deleteCar_whenCustomerRole_thenForbidden() throws Exception {
        mockMvc.perform(delete("/cars/1"))
                .andExpect(status().isForbidden());
    }
}
