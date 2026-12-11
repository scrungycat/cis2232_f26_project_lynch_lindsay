package ca.hccis.coffee.rest;

import ca.hccis.coffee.bo.CoffeeOrderBO;
import ca.hccis.coffee.jpa.entity.CoffeeOrder;
import ca.hccis.coffee.repository.CoffeeOrderRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Public REST service for coffee orders (Sprint 4).
 * Path follows class standard: /api/{Entity}Service/v1/{entities}
 * <p>
 * Author: LRML
 * Due: Dec 4, 2026
 */
@RestController
@OpenAPIDefinition(info = @Info(title = "Coffee Order Service", version = "1",
        description = "Services to work with coffee order data"))
@RequestMapping(CoffeeOrderService.BASE_PATH)
public class CoffeeOrderService {

    public static final String BASE_PATH = "/api/CoffeeOrderService/v1/coffeeOrders";

    private final CoffeeOrderRepository repository;

    public CoffeeOrderService(CoffeeOrderRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "Get all coffee orders")
    @GetMapping                                               // 200, or 204 if none (class standard)
    public ResponseEntity<List<CoffeeOrder>> getAll() {
        List<CoffeeOrder> orders = repository.findAll();
        if (orders.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        orders.forEach(CoffeeOrderService::calculateTotals);
        return ResponseEntity.ok(orders);
    }

    @Operation(summary = "Get one coffee order by id")
    @GetMapping("/{id}")                                      // 200 / 404
    public ResponseEntity<CoffeeOrder> getOne(@PathVariable("id") Integer id) {
        return repository.findById(id)
                .map(o -> {
                    calculateTotals(o);
                    return ResponseEntity.ok(o);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete a coffee order by id")
    @DeleteMapping("/{id}")                                   // 200 / 404 (class client expects 200)
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Add a coffee order (400 if invalid)")
    @PostMapping                                              // 201 / 400
    public ResponseEntity<?> add(@Valid @RequestBody CoffeeOrder order, BindingResult result) {
        Map<String, String> errors = collectErrors(order, result);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }
        order.setId(null);
        calculateTotals(order);
        CoffeeOrder saved = repository.save(order);
        return ResponseEntity.created(URI.create(BASE_PATH + "/" + saved.getId())).body(saved);
    }

    @Operation(summary = "Update a coffee order by id (400 if invalid, 404 if not found)")
    @PutMapping("/{id}")                                      // 200 / 400 / 404
    public ResponseEntity<?> update(@PathVariable("id") Integer id,
                                    @Valid @RequestBody CoffeeOrder order, BindingResult result) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Map<String, String> errors = collectErrors(order, result);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }
        order.setId(id);   // the id in the URL wins over any id in the body
        calculateTotals(order);
        return ResponseEntity.ok(repository.save(order));
    }

    /**
     * Combines bean validation errors with CoffeeOrderBO business rules.
     *
     * @param order  the order from the request body
     * @param result bean validation results
     * @return field name -> error message (empty if valid)
     */
    private static Map<String, String> collectErrors(CoffeeOrder order, BindingResult result) {
        Map<String, String> errors = new LinkedHashMap<>();
        result.getFieldErrors().forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        CoffeeOrderBO.validateBusinessRules(order).forEach(errors::putIfAbsent);
        return errors;
    }

    /**
     * Fills the @Transient subtotal, tax and grand total using CoffeeOrderBO.
     * Package-private so CoffeeOrderSecureRestController can reuse it.
     *
     * @param o the order to calculate
     */
    static void calculateTotals(CoffeeOrder o) {
        CoffeeOrderBO.calculateSubtotal(o);
        CoffeeOrderBO.calculateTax(o);
        CoffeeOrderBO.calculateGrandTotal(o);
    }
}