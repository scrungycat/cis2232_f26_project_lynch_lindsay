package ca.hccis.coffee.entity;

import java.util.Locale;

/**
 * CIS-2232 | Coffee Order Application Project | External API nutrition
 * Sprint 4 Requirement
 *
 * Values from a product's nested "nutriments" object, per 100 g of product as sold.
 * Wrapper Double is used (not double) so a value Open Food Facts does not have stays null
 * instead of being shown as a misleading 0.
 *
 * @author LRML
 * @since 12/07/2026
 */
public class CoffeeNutrition {

    private Double energyKcal100g;
    private Double fat100g;
    private Double saturatedFat100g;
    private Double carbohydrates100g;
    private Double sugars100g;
    private Double proteins100g;
    private Double salt100g;
    private Double caffeine100g;

    /**
     * Format a value for display, or "n/a" when it was not provided.
     */
    public static String format(Double value, String unit) {
        if (value == null) {
            return "n/a";
        }
        return String.format(Locale.ROOT, "kcal".equals(unit) ? "%.0f %s" : "%.2f %s", value, unit);
    }

    public boolean hasAnyValue() {
        return energyKcal100g != null || fat100g != null || saturatedFat100g != null
                || carbohydrates100g != null || sugars100g != null || proteins100g != null
                || salt100g != null || caffeine100g != null;
    }

    // ---- Display getters used by the Thymeleaf page ----
    public String getEnergyDisplay() { return format(energyKcal100g, "kcal"); }
    public String getFatDisplay() { return format(fat100g, "g"); }
    public String getSaturatedFatDisplay() { return format(saturatedFat100g, "g"); }
    public String getCarbohydratesDisplay() { return format(carbohydrates100g, "g"); }
    public String getSugarsDisplay() { return format(sugars100g, "g"); }
    public String getProteinsDisplay() { return format(proteins100g, "g"); }
    public String getSaltDisplay() { return format(salt100g, "g"); }
    public String getCaffeineDisplay() { return format(caffeine100g, "g"); }

    // ---- Standard getters / setters ----
    public Double getEnergyKcal100g() {
        return energyKcal100g;
    }

    public void setEnergyKcal100g(Double energyKcal100g) {
        this.energyKcal100g = energyKcal100g;
    }

    public Double getFat100g() {
        return fat100g;
    }

    public void setFat100g(Double fat100g) {
        this.fat100g = fat100g;
    }

    public Double getSaturatedFat100g() {
        return saturatedFat100g;
    }

    public void setSaturatedFat100g(Double saturatedFat100g) {
        this.saturatedFat100g = saturatedFat100g;
    }

    public Double getCarbohydrates100g() {
        return carbohydrates100g;
    }

    public void setCarbohydrates100g(Double carbohydrates100g) {
        this.carbohydrates100g = carbohydrates100g;
    }

    public Double getSugars100g() {
        return sugars100g;
    }

    public void setSugars100g(Double sugars100g) {
        this.sugars100g = sugars100g;
    }

    public Double getProteins100g() {
        return proteins100g;
    }

    public void setProteins100g(Double proteins100g) {
        this.proteins100g = proteins100g;
    }

    public Double getSalt100g() {
        return salt100g;
    }

    public void setSalt100g(Double salt100g) {
        this.salt100g = salt100g;
    }

    public Double getCaffeine100g() {
        return caffeine100g;
    }

    public void setCaffeine100g(Double caffeine100g) {
        this.caffeine100g = caffeine100g;
    }
}
