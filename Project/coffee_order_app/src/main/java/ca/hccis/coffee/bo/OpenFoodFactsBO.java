package ca.hccis.coffee.bo;

import ca.hccis.coffee.entity.CoffeeIngredient;
import ca.hccis.coffee.entity.CoffeeNutrition;
import ca.hccis.coffee.entity.CoffeeProduct;
import ca.hccis.coffee.entity.CoffeeProductSearch;
import ca.hccis.coffee.util.CisUtilityNetwork;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * CIS-2232 | Coffee Order Application Project | External web service logic
 * Sprint 4 Requirement
 *
 * Calls the Open Food Facts search API (https://world.openfoodfacts.org) for products in the
 * "coffees" category, optionally filtered by brand, and converts the JSON response into
 * CoffeeProduct objects.
 *
 * Shape of the JSON that is processed (only the parts we use):
 * {
 *   "count": 1234, "page": 1, "page_size": 10, "skip": 0, "page_count": 10,
 *   "products": [
 *     {
 *       "code": "...", "product_name": "...", "brands": "...", "quantity": "340 g",
 *       "nutriscore_grade": "a", "nova_group": 1, "image_front_small_url": "https://...",
 *       "labels_tags":    ["en:organic", "en:fair-trade"],
 *       "countries_tags": ["en:canada"],
 *       "nutriments": { "energy-kcal_100g": 2, "fat_100g": 0.1, ... },
 *       "ingredients": [
 *         { "id": "en:arabica-coffee", "text": "Arabica coffee", "percent_estimate": 100,
 *           "ingredients": [ ...sub-ingredients, same shape... ] }
 *       ]
 *     }
 *   ]
 * }
 *
 * Open Food Facts is crowd-sourced, so ANY field can be missing or null. Every read below uses
 * the opt... methods of org.json, which return a default instead of throwing an exception.
 *
 * @author LRML
 * @since 12/07/2026
 */
public class OpenFoodFactsBO {

    public static final String BASE_URL = "https://world.openfoodfacts.org/api/v2/search";
    public static final String CATEGORY = "coffees";
    public static final int PAGE_SIZE = 10;
    /** Most-scanned products first. Remove the sort_by part of the url if the API rejects it. */
    public static final String SORT_BY = "unique_scans_n";
    /** Only request the fields we use - keeps the response small and fast. */
    public static final String FIELDS = "code,product_name,brands,quantity,nutriscore_grade,nova_group,"
            + "image_front_small_url,labels_tags,countries_tags,nutriments,ingredients";
    /** Open Food Facts asks every app to identify itself with a custom User-Agent. */
    public static final String USER_AGENT = "TridentRoastery/1.0 (CIS-2232 student project)";

    /**
     * Build the search url for the given brand and page.
     *
     * @param brand optional brand name, e.g. "Tim Hortons" (null/blank = all brands)
     * @param page  page number, starting at 1
     * @return the full url with url-encoded query parameters
     */
    public static String buildSearchUrl(String brand, int page) {
        StringBuilder url = new StringBuilder(BASE_URL);
        url.append("?categories_tags_en=").append(encode(CATEGORY));

        String brandTag = toTag(brand);
        if (!brandTag.isEmpty()) {
            url.append("&brands_tags=").append(encode(brandTag));
        }

        url.append("&fields=").append(encode(FIELDS));
        url.append("&sort_by=").append(encode(SORT_BY));
        url.append("&page_size=").append(PAGE_SIZE);
        url.append("&page=").append(page);
        return url.toString();
    }

    /**
     * Call the web service and fill the search object with the results (or an error message).
     *
     * @param search the form inputs; results are written into the same object
     */
    public static void search(CoffeeProductSearch search) {
        if (search.getPage() == null || search.getPage() < 1) {
            search.setPage(1);
        }
        search.setSearched(true);
        search.setErrorMessage(null);
        search.setProducts(new ArrayList<>());

        String url = buildSearchUrl(search.getBrand(), search.getPage());
        search.setRequestUrl(url);

        String json = CisUtilityNetwork.connectToApi(url, Map.of("User-Agent", USER_AGENT));
        if (json == null) {
            search.setErrorMessage("Open Food Facts did not respond. The search service is sometimes busy "
                    + "(it allows about 10 searches per minute) - please wait a moment and try again.");
            return;
        }

        try {
            parseSearchResponse(json, search);
        } catch (JSONException e) {
            search.setErrorMessage("The response from Open Food Facts could not be read: " + e.getMessage());
            return;
        }

        if (search.getCount() == 0) {
            search.setErrorMessage("No coffee products were found"
                    + (toTag(search.getBrand()).isEmpty() ? "." : " for brand \"" + search.getBrand() + "\"."));
        } else if (search.getProducts().isEmpty()) {
            search.setErrorMessage("Page " + search.getPage() + " is past the last page ("
                    + search.getTotalPages() + ").");
        }
    }

    /**
     * Parse the top level of the search response: paging details and the products array.
     *
     * @param json   the raw JSON text returned by the API
     * @param search object that receives the parsed values
     */
    public static void parseSearchResponse(String json, CoffeeProductSearch search) {
        JSONObject root = new JSONObject(json);

        search.setCount(root.optInt("count", 0));
        search.setPageSize(root.optInt("page_size", PAGE_SIZE));
        search.setPage(root.optInt("page", search.getPage() == null ? 1 : search.getPage()));

        // "page_count" in this API is the number of products on THIS page, not the number of pages,
        // so the total number of pages is calculated (formula from the Open Food Facts docs).
        int pageSize = search.getPageSize() > 0 ? search.getPageSize() : PAGE_SIZE;
        int totalPages = search.getCount() == 0 ? 0 : (search.getCount() - 1) / pageSize + 1;
        search.setTotalPages(totalPages);

        List<CoffeeProduct> products = new ArrayList<>();
        JSONArray productArray = root.optJSONArray("products");
        if (productArray != null) {
            for (int i = 0; i < productArray.length(); i++) {
                JSONObject productJson = productArray.optJSONObject(i);
                if (productJson != null) {
                    products.add(parseProduct(productJson));
                }
            }
        }
        search.setProducts(products);
    }

    /**
     * Parse one element of the "products" array.
     */
    public static CoffeeProduct parseProduct(JSONObject p) {
        CoffeeProduct product = new CoffeeProduct();
        product.setCode(p.optString("code", ""));
        product.setProductName(p.optString("product_name", "").isBlank()
                ? "(no name provided)" : p.optString("product_name"));
        product.setBrands(p.optString("brands", ""));
        product.setQuantity(p.optString("quantity", ""));
        product.setNutriScoreGrade(p.optString("nutriscore_grade", "unknown"));
        product.setNovaGroup(p.optInt("nova_group", 0));
        product.setImageUrl(p.optString("image_front_small_url", ""));

        // Nested object
        product.setNutrition(parseNutrition(p.optJSONObject("nutriments")));

        // Nested arrays
        product.setIngredients(parseIngredients(p.optJSONArray("ingredients")));
        product.setLabels(parseTags(p.optJSONArray("labels_tags")));
        product.setCountries(parseTags(p.optJSONArray("countries_tags")));
        return product;
    }

    /**
     * Parse the nested "nutriments" object. Some keys contain hyphens (e.g. "energy-kcal_100g"),
     * which is why they are read by name here rather than mapped straight onto Java fields.
     *
     * @param n the nutriments object, may be null
     */
    public static CoffeeNutrition parseNutrition(JSONObject n) {
        CoffeeNutrition nutrition = new CoffeeNutrition();
        if (n == null) {
            return nutrition;
        }
        nutrition.setEnergyKcal100g(optNullableDouble(n, "energy-kcal_100g"));
        nutrition.setFat100g(optNullableDouble(n, "fat_100g"));
        nutrition.setSaturatedFat100g(optNullableDouble(n, "saturated-fat_100g"));
        nutrition.setCarbohydrates100g(optNullableDouble(n, "carbohydrates_100g"));
        nutrition.setSugars100g(optNullableDouble(n, "sugars_100g"));
        nutrition.setProteins100g(optNullableDouble(n, "proteins_100g"));
        nutrition.setSalt100g(optNullableDouble(n, "salt_100g"));
        nutrition.setCaffeine100g(optNullableDouble(n, "caffeine_100g"));
        return nutrition;
    }

    /**
     * Parse an "ingredients" array. Each ingredient can contain its own "ingredients" array,
     * so this method calls itself to handle any depth of nesting (recursion).
     *
     * @param array the ingredients array, may be null
     */
    public static List<CoffeeIngredient> parseIngredients(JSONArray array) {
        List<CoffeeIngredient> ingredients = new ArrayList<>();
        if (array == null) {
            return ingredients;
        }
        for (int i = 0; i < array.length(); i++) {
            JSONObject ingredientJson = array.optJSONObject(i);
            if (ingredientJson == null) {
                continue;
            }
            CoffeeIngredient ingredient = new CoffeeIngredient();
            ingredient.setId(ingredientJson.optString("id", ""));
            ingredient.setText(ingredientJson.optString("text", ""));
            ingredient.setPercentEstimate(optNullableDouble(ingredientJson, "percent_estimate"));
            ingredient.setSubIngredients(parseIngredients(ingredientJson.optJSONArray("ingredients")));
            ingredients.add(ingredient);
        }
        return ingredients;
    }

    /**
     * Parse an array of taxonomy tags into readable text, e.g. ["en:fair-trade"] -> ["Fair trade"].
     */
    public static List<String> parseTags(JSONArray array) {
        List<String> tags = new ArrayList<>();
        if (array == null) {
            return tags;
        }
        for (int i = 0; i < array.length(); i++) {
            String tag = array.optString(i, "");
            if (!tag.isBlank()) {
                tags.add(formatTag(tag));
            }
        }
        return tags;
    }

    /**
     * Turn a taxonomy tag into readable text: drop the language prefix ("en:"),
     * replace hyphens with spaces and capitalize the first letter.
     */
    public static String formatTag(String tag) {
        String text = tag.contains(":") ? tag.substring(tag.indexOf(':') + 1) : tag;
        text = text.replace('-', ' ').trim();
        if (text.isEmpty()) {
            return text;
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    /**
     * Convert a brand typed by the user into Open Food Facts' tag format,
     * e.g. "Tim Hortons" -> "tim-hortons".
     */
    public static String toTag(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().toLowerCase().replaceAll("\\s+", "-");
    }

    /**
     * Read a number that may be missing, null, or stored as text ("0.5").
     *
     * @return the value, or null when there is no usable number
     */
    public static Double optNullableDouble(JSONObject json, String key) {
        double value = json.optDouble(key, Double.NaN);
        return Double.isNaN(value) ? null : value;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    // ---------------------------------------------------------------------------------------
    // Console output (rubric: all attributes displayed to the console from the web service call)
    // ---------------------------------------------------------------------------------------

    /**
     * Print every attribute of the search results to the console.
     */
    public static void printToConsole(CoffeeProductSearch search) {
        System.out.println("=== OPEN FOOD FACTS - COFFEE PRODUCT SEARCH ===");
        System.out.println("Request URL: " + search.getRequestUrl());
        System.out.println("Brand filter: " + (toTag(search.getBrand()).isEmpty() ? "(all)" : search.getBrand()));

        if (search.getErrorMessage() != null) {
            System.out.println("Message: " + search.getErrorMessage());
        }
        System.out.println("Total products: " + search.getCount()
                + " | Page " + search.getPage() + " of " + search.getTotalPages()
                + " | Page size: " + search.getPageSize());

        int number = 1;
        for (CoffeeProduct p : search.getProducts()) {
            System.out.println("-----------------------------------------------");
            System.out.println("#" + number++ + " " + p.getProductName());
            System.out.println("  Barcode: " + p.getCode());
            System.out.println("  Brands: " + p.getBrands());
            System.out.println("  Quantity: " + p.getQuantity());
            System.out.println("  Nutri-Score: " + p.getNutriScoreDisplay()
                    + " (raw: " + p.getNutriScoreGrade() + ")");
            System.out.println("  NOVA group: " + p.getNovaGroupDisplay());
            System.out.println("  Image URL: " + p.getImageUrl());
            System.out.println("  Labels: " + (p.getLabels().isEmpty() ? "none" : String.join(", ", p.getLabels())));
            System.out.println("  Countries: " + (p.getCountries().isEmpty() ? "none" : String.join(", ", p.getCountries())));

            CoffeeNutrition n = p.getNutrition();
            System.out.println("  Nutrition per 100 g:");
            System.out.println("    Energy: " + n.getEnergyDisplay());
            System.out.println("    Fat: " + n.getFatDisplay());
            System.out.println("    Saturated fat: " + n.getSaturatedFatDisplay());
            System.out.println("    Carbohydrates: " + n.getCarbohydratesDisplay());
            System.out.println("    Sugars: " + n.getSugarsDisplay());
            System.out.println("    Proteins: " + n.getProteinsDisplay());
            System.out.println("    Salt: " + n.getSaltDisplay());
            System.out.println("    Caffeine: " + n.getCaffeineDisplay());

            System.out.println("  Ingredients:" + (p.getIngredients().isEmpty() ? " none listed" : ""));
            printIngredients(p.getIngredients(), "    ");
        }
        System.out.println("===============================================");
    }

    /**
     * Print ingredients with indentation that grows with each level of nesting.
     */
    private static void printIngredients(List<CoffeeIngredient> ingredients, String indent) {
        for (CoffeeIngredient ingredient : ingredients) {
            String percent = ingredient.getPercentEstimate() == null
                    ? "" : String.format(" (%.1f%%)", ingredient.getPercentEstimate());
            System.out.println(indent + "- " + ingredient.getText() + percent + " [id: " + ingredient.getId() + "]");
            printIngredients(ingredient.getSubIngredients(), indent + "    ");
        }
    }
}
