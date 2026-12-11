package ca.hccis.coffee.rest;

import ca.hccis.coffee.jpa.entity.CoffeeOrder;
import ca.hccis.coffee.repository.CoffeeOrderRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Secured REST service (Sprint 4 – OAuth requirement).
 * Any URL under /apisecure/** requires a valid Google-issued JWT (rule in SecurityConfig).
 * {@code @PreAuthorize} adds the email check from SecurityHelper (403 if not allowed).
 *
 * Author: LRML
 * Due: Dec 4, 2026
 */
@RestController
@RequestMapping("/apisecure/CoffeeOrderService/v1/coffeeOrders")
public class CoffeeOrderSecureRestController {

    private final CoffeeOrderRepository repository;

    public CoffeeOrderSecureRestController(CoffeeOrderRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "Get all coffee orders (requires valid Google JWT)")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")
    @GetMapping
    public List<CoffeeOrder> getAllSecure() {
        List<CoffeeOrder> orders = repository.findAll();
        orders.forEach(CoffeeOrderService::calculateTotals);
        return orders;
    }
}