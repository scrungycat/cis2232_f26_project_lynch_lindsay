package ca.hccis.coffee.bo;

import ca.hccis.coffee.entity.CoffeeIngredient;
import ca.hccis.coffee.entity.CoffeeProduct;
import ca.hccis.coffee.entity.CoffeeProductSearch;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the JSON processing in OpenFoodFactsBO with a fixed sample response,
 * so the parsing can be checked without calling the live web service.
 *
 * @author LRML
 * @since 12/07/2026
 */
class OpenFoodFactsBOTest {

    // Sample in the same shape as the Open Food Facts v2 search response.
    // Product 2 is deliberately incomplete (missing/null fields) like real crowd-sourced data.
    private static final String SAMPLE_JSON = """
            {
              "count": 23,
              "page": 2,
              "page_size": 10,
              "page_count": 2,
              "skip": 10,
              "products": [
                {
                  "code": "0123456789012",
                  "product_name": "Dark Roast Whole Bean",
                  "brands": "Trident Test Roasters",
                  "quantity": "340 g",
                  "nutriscore_grade": "not-applicable",
                  "nova_group": 1,
                  "image_front_small_url": "https://images.example.org/front.200.jpg",
                  "labels_tags": ["en:organic", "en:fair-trade"],
                  "countries_tags": ["en:canada", "en:united-states"],
                  "nutriments": {
                    "energy-kcal_100g": 2,
                    "fat_100g": "0.5",
                    "salt_100g": 0.01
                  },
                  "ingredients": [
                    { "id": "en:arabica-coffee", "text": "Arabica coffee", "percent_estimate": 95 },
                    { "id": "en:flavouring", "text": "Flavouring", "percent_estimate": 5,
                      "ingredients": [
                        { "id": "en:vanilla", "text": "vanilla" },
                        { "id": "en:caramel", "text": "caramel" }
                      ]
                    }
                  ]
                },
                {
                  "code": "9999999999999",
                  "product_name": null,
                  "nutriments": {}
                }
              ]
            }
            """;

    @Test
    void parse_pagingDetails_totalPagesCalculatedFromCount() {
        CoffeeProductSearch search = new CoffeeProductSearch();
        OpenFoodFactsBO.parseSearchResponse(SAMPLE_JSON, search);

        assertEquals(23, search.getCount());
        assertEquals(2, search.getPage());
        assertEquals(10, search.getPageSize());
        assertEquals(3, search.getTotalPages());   // 23 products / 10 per page -> 3 pages
        assertEquals(2, search.getProducts().size());
        assertTrue(search.hasPreviousPage());
        assertTrue(search.hasNextPage());
    }

    @Test
    void parse_completeProduct_nestedObjectsAndArrays() {
        CoffeeProductSearch search = new CoffeeProductSearch();
        OpenFoodFactsBO.parseSearchResponse(SAMPLE_JSON, search);
        CoffeeProduct p = search.getProducts().get(0);

        assertEquals("Dark Roast Whole Bean", p.getProductName());
        assertEquals("N/A", p.getNutriScoreDisplay());
        assertEquals(1, p.getNovaGroup());
        assertEquals(2, p.getLabels().size());
        assertEquals("Fair trade", p.getLabels().get(1));
        assertEquals("United states", p.getCountries().get(1));

        assertEquals(2.0, p.getNutrition().getEnergyKcal100g(), 0.001);
        assertEquals(0.5, p.getNutrition().getFat100g(), 0.001);       // number sent as text
        assertNull(p.getNutrition().getSugars100g());                  // missing -> null, not 0

        CoffeeIngredient flavouring = p.getIngredients().get(1);
        assertEquals(2, flavouring.getSubIngredients().size());        // recursion worked
        assertEquals("Flavouring (5.0%) [vanilla, caramel]", flavouring.getDisplayText());
    }

    @Test
    void parse_incompleteProduct_usesSafeDefaults() {
        CoffeeProductSearch search = new CoffeeProductSearch();
        OpenFoodFactsBO.parseSearchResponse(SAMPLE_JSON, search);
        CoffeeProduct p = search.getProducts().get(1);

        assertEquals("(no name provided)", p.getProductName());
        assertEquals("", p.getBrands());
        assertEquals("N/A", p.getNovaGroupDisplay());
        assertTrue(p.getIngredients().isEmpty());
        assertTrue(p.getLabels().isEmpty());
        assertFalse(p.getNutrition().hasAnyValue());
    }

    @Test
    void buildSearchUrl_brandConvertedToTagAndEncoded() {
        String url = OpenFoodFactsBO.buildSearchUrl("Tim Hortons", 3);

        assertTrue(url.startsWith("https://world.openfoodfacts.org/api/v2/search?categories_tags_en=coffees"));
        assertTrue(url.contains("&brands_tags=tim-hortons"));
        assertTrue(url.contains("&page=3"));
    }

    @Test
    void buildSearchUrl_blankBrand_noBrandFilter() {
        assertFalse(OpenFoodFactsBO.buildSearchUrl("   ", 1).contains("brands_tags"));
    }
}
