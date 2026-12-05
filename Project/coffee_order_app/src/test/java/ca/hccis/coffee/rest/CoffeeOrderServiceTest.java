package ca.hccis.coffee.rest;

import ca.hccis.coffee.jpa.entity.CoffeeOrder;
import ca.hccis.coffee.repository.CoffeeOrderRepository;
import ca.hccis.coffee.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CoffeeOrderService.class)
@Import(SecurityConfig.class)     // otherwise Boot's default security returns 401/403 for everything
public class CoffeeOrderServiceTest {

    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    CoffeeOrderRepository repository;

    @Test
    void getAll_returns200WithOrders() throws Exception {
        CoffeeOrder o = new CoffeeOrder();
        o.setId(1); o.setCustomerName("Test"); o.setDrinkSize("Small"); o.setQuantity(1);
        when(repository.findAll()).thenReturn(List.of(o));

        mockMvc.perform(get(CoffeeOrderService.BASE_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerName").value("Test"));
    }

    @Test
    void post_invalidData_returns400AndDoesNotSave() throws Exception {
        String body = """
            {"customerName":"","drinkType":"Latte","drinkSize":"Small",
             "quantity":0,"extraShots":0,"orderStatus":"Pending","orderDate":"2026-12-01"}
            """;
        mockMvc.perform(post(CoffeeOrderService.BASE_PATH)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        verify(repository, never()).save(any());
    }
}