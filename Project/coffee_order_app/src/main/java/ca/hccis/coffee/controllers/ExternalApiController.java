package ca.hccis.coffee.controllers;

import ca.hccis.coffee.bo.OpenFoodFactsBO;
import ca.hccis.coffee.entity.CoffeeProductSearch;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CIS-2232 | Coffee Order Application Project | Controller for the external web service
 * Sprint 4 Requirement - access an external api from a main menu item
 *
 * Calls the Open Food Facts web service to look up coffee products and shows
 * the results on externalapi/coffeeProducts.html (and prints them to the console).
 *
 * @author LRML
 * @since 12/07/2026
 */
@Controller
@RequestMapping("/coffeeproducts")
public class ExternalApiController {

    private static final String VIEW = "externalapi/coffeeProducts";

    /**
     * Show the search form (main menu item: Coffee Products).
     */
    @GetMapping("")
    public String home(Model model) {
        model.addAttribute("coffeeProductSearch", new CoffeeProductSearch());
        return VIEW;
    }

    /**
     * Call the web service with the user's inputs and show the results.
     *
     * @param search brand filter and page number from the form
     */
    @PostMapping("/search")
    public String search(Model model, @ModelAttribute("coffeeProductSearch") CoffeeProductSearch search) {
        OpenFoodFactsBO.search(search);
        OpenFoodFactsBO.printToConsole(search);

        model.addAttribute("coffeeProductSearch", search);
        return VIEW;
    }
}
