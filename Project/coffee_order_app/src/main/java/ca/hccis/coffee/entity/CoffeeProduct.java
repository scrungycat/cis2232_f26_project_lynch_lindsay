package ca.hccis.coffee.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * CIS-2232 | Coffee Order Application Project | External API product
 * Sprint 4 Requirement
 *
 * One coffee product from the Open Food Facts "products" array.
 * Contains nested objects (nutrition) and nested lists (ingredients, labels, countries).
 *
 * @author LRML
 * @since 12/07/2026
 */
public class CoffeeProduct {

    private String code;               // barcode
    private String productName;
    private String brands;
    private String quantity;           // e.g. "340 g"
    private String nutriScoreGrade;    // a-e, or "unknown"/"not-applicable"
    private int novaGroup;             // 1-4, 0 when not provided
    private String imageUrl;
    private CoffeeNutrition nutrition = new CoffeeNutrition();
    private List<CoffeeIngredient> ingredients = new ArrayList<>();
    private List<String> labels = new ArrayList<>();
    private List<String> countries = new ArrayList<>();

    /**
     * @return single uppercase letter A-E, or "N/A" when Open Food Facts has no score
     */
    public String getNutriScoreDisplay() {
        if (nutriScoreGrade != null && nutriScoreGrade.matches("[a-eA-E]")) {
            return nutriScoreGrade.toUpperCase();
        }
        return "N/A";
    }

    public String getNovaGroupDisplay() {
        return novaGroup >= 1 && novaGroup <= 4 ? String.valueOf(novaGroup) : "N/A";
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBrands() {
        return brands;
    }

    public void setBrands(String brands) {
        this.brands = brands;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getNutriScoreGrade() {
        return nutriScoreGrade;
    }

    public void setNutriScoreGrade(String nutriScoreGrade) {
        this.nutriScoreGrade = nutriScoreGrade;
    }

    public int getNovaGroup() {
        return novaGroup;
    }

    public void setNovaGroup(int novaGroup) {
        this.novaGroup = novaGroup;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public CoffeeNutrition getNutrition() {
        return nutrition;
    }

    public void setNutrition(CoffeeNutrition nutrition) {
        this.nutrition = nutrition;
    }

    public List<CoffeeIngredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<CoffeeIngredient> ingredients) {
        this.ingredients = ingredients;
    }

    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    public List<String> getCountries() {
        return countries;
    }

    public void setCountries(List<String> countries) {
        this.countries = countries;
    }
}
