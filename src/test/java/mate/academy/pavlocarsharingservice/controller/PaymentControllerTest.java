package mate.academy.pavlocarsharingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import mate.academy.pavlocarsharingservice.config.TestcontainersConfig;
import mate.academy.pavlocarsharingservice.dto.PaymentDto;
import mate.academy.pavlocarsharingservice.dto.PaymentRequestDto;
import mate.academy.pavlocarsharingservice.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@SuppressWarnings("removal")
public class PaymentControllerTest extends TestcontainersConfig {
    private static final String BASE_URL = "/payments";

    @MockitoBean
    private PaymentService paymentService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createPayment_validRequest_returnsCreatedPaymentDto() throws Exception {
        PaymentRequestDto requestDto = new PaymentRequestDto();
        requestDto.setRentalId(1L);

        PaymentDto paymentDto = new PaymentDto();
        paymentDto.setId(1L);
        paymentDto.setStatus("PENDING");
        paymentDto.setType("PAYMENT");
        paymentDto.setRentalId(1L);
        paymentDto.setAmount(new BigDecimal("100.00"));
        paymentDto.setSessionUrl("https://checkout.stripe.com/test");
        paymentDto.setSessionId("sess_123");
        paymentDto.setCreatedAt(Instant.parse("2026-01-17T12:00:00Z"));

        when(paymentService.createPayment(any(PaymentRequestDto.class))).thenReturn(paymentDto);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto))
                        .with(user("test@test.com").roles("CUSTOMER")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.rentalId").value(1L))
                .andExpect(jsonPath("$.sessionId").value("sess_123"));
    }

    @Test
    void getAllPayments_validPageable_returnsPageOfPaymentDto() throws Exception {
        PaymentDto paymentDto1 = new PaymentDto();
        paymentDto1.setId(1L);
        paymentDto1.setRentalId(1L);
        paymentDto1.setStatus("PENDING");
        paymentDto1.setSessionId("sess_1");

        PaymentDto paymentDto2 = new PaymentDto();
        paymentDto2.setId(2L);
        paymentDto2.setRentalId(2L);
        paymentDto2.setStatus("PAID");
        paymentDto2.setSessionId("sess_2");

        Page<PaymentDto> page = new PageImpl<>(
                List.of(paymentDto1, paymentDto2),
                PageRequest.of(0, 10),
                2
        );

        when(paymentService.getAll(any())).thenReturn(page);

        mockMvc.perform(get(BASE_URL)
                        .param("page", "0")
                        .param("size", "10")
                        .with(user("test@test.com").roles("MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[1].id").value(2L));
    }

    @Test
    void getPaymentById_validId_returnsPaymentDto() throws Exception {
        Long paymentId = 1L;

        PaymentDto paymentDto = new PaymentDto();
        paymentDto.setId(paymentId);
        paymentDto.setRentalId(1L);
        paymentDto.setStatus("PENDING");
        paymentDto.setSessionId("sess_123");

        when(paymentService.getById(paymentId)).thenReturn(paymentDto);

        mockMvc.perform(get(BASE_URL + "/" + paymentId)
                        .with(user("test@test.com").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.rentalId").value(1L))
                .andExpect(jsonPath("$.sessionId").value("sess_123"));
    }

    @Test
    void paymentSuccess_validSessionId_returnsPaymentDto() throws Exception {
        String sessionId = "sess_success";

        PaymentDto paymentDto = new PaymentDto();
        paymentDto.setId(1L);
        paymentDto.setStatus("PAID");
        paymentDto.setSessionId(sessionId);

        when(paymentService.markSuccessBySessionId(sessionId)).thenReturn(paymentDto);

        mockMvc.perform(get(BASE_URL + "/success")
                        .param("session_id", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.sessionId").value(sessionId));
    }

    @Test
    void paymentCancel_validSessionId_returnsPaymentDto() throws Exception {
        String sessionId = "sess_cancel";

        PaymentDto paymentDto = new PaymentDto();
        paymentDto.setId(1L);
        paymentDto.setStatus("CANCELED");
        paymentDto.setSessionId(sessionId);

        when(paymentService.markCancelBySessionId(sessionId)).thenReturn(paymentDto);

        mockMvc.perform(get(BASE_URL + "/cancel")
                        .param("session_id", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"))
                .andExpect(jsonPath("$.sessionId").value(sessionId));
    }
}
