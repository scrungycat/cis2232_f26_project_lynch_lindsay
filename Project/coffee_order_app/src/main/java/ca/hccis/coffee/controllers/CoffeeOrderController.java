package ca.hccis.coffee.controllers;

import ca.hccis.coffee.bo.CoffeeOrderBO;
import ca.hccis.coffee.jpa.entity.CoffeeOrder;
import ca.hccis.coffee.repository.CoffeeOrderRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Order Controller with hookups for creating new orders in-browser
 * Connects to db to add new orders too!
 *
 * @author LRML
 * @since 10/16/2026
 * @updated: 12/07/2026 adjusted RequestMapping for tax consistency
 */

@Controller
@RequestMapping("/coffeeorder")
public class CoffeeOrderController {

    private final CoffeeOrderRepository _cor;

    public CoffeeOrderController(CoffeeOrderRepository cor) {
        _cor = cor;
    }

    /**
     * Lists all orders, filling subtotal/tax/grand total from CoffeeOrderBO.
     * @param model holds the "orders" list for the template
     * @return coffeeorder/list view
     */
    // S4 Update: adjusted for tax consistency
    @RequestMapping("")
    public String home(Model model) {
        Iterable<CoffeeOrder> orders = _cor.findAll();

        // Fill the @Transient subtotal/tax/grandTotal fields with the BO, the same as the report pages,
        // so the template displays the BO's result instead of repeating the formula
        for (CoffeeOrder order : orders) {
            CoffeeOrderBO.calculateSubtotal(order);
            CoffeeOrderBO.calculateTax(order);
            CoffeeOrderBO.calculateGrandTotal(order);
        }

        model.addAttribute("orders", orders);
        return "coffeeorder/list";
    }

    /**
     * Shows a blank add form.
     * @param model holds an empty CoffeeOrder bound to the form
     * @return coffeeorder/add view
     */
    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("coffeeOrder", new CoffeeOrder());
        return "coffeeorder/add"; // Resolves to templates/coffeeorder/add.html
    }

    /**
     * Loads an existing order into the add form for editing.
     * @param id order id from the URL
     * @param model holds the order bound to the form
     * @return coffeeorder/add view, or redirect to the list if the id is not found
     */
    @GetMapping("/edit/{id}")
    public String editOrder(@PathVariable("id") int id, Model model) {
        CoffeeOrder order = _cor.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/coffeeorder";
        }
        model.addAttribute("coffeeOrder", order);
        return "coffeeorder/add";
    }

    /**
     * Deletes an order and flashes a confirmation message.
     * @param id order id from the URL
     * @param redirectAttributes carries the success message to the list page
     * @return redirect to the list
     */
    //added confirmation message here for deleting a line in the db
    @PostMapping("/delete/{id}")
    public String deleteOrder(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
        _cor.deleteById(id);
        redirectAttributes.addFlashAttribute("messageSuccess", "Order #" + id + " was deleted.");
        return "redirect:/coffeeorder";
    }

    /**
     * Validates (bean + business rules), calculates totals, and saves an add or edit.
     * @param coffeeOrder bound form data
     * @param bindingResult validation errors
     * @param redirectAttributes carries the success message
     * @return add view with errors, or redirect to the list on success
     */
    @PostMapping("/submit")
    public String submitOrder(@Valid @ModelAttribute("coffeeOrder") CoffeeOrder coffeeOrder, BindingResult bindingResult, RedirectAttributes redirectAttributes) {

        // Sprint 5: business rules (beyond bean validation)
        CoffeeOrderBO.validateBusinessRules(coffeeOrder)
                .forEach((field, message) -> bindingResult.rejectValue(field, "business.rule", message));

        if (bindingResult.hasErrors()) {
            return "coffeeorder/add";
        }

        CoffeeOrderBO.calculateSubtotal(coffeeOrder);
        CoffeeOrderBO.calculateTax(coffeeOrder);
        CoffeeOrderBO.calculateGrandTotal(coffeeOrder);

        _cor.save(coffeeOrder);

        redirectAttributes.addFlashAttribute("messageSuccess",
                "Successfully saved order for " + coffeeOrder.getCustomerName() + "!");

        return "redirect:/coffeeorder";
    }
}