package ca.hccis.coffee.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * CIS-2232 | Coffee Order Application Project | External API ingredient
 * Sprint 4 Requirement
 *
 * One entry from a product's "ingredients" array. Open Food Facts can nest ingredients
 * inside ingredients (e.g. "flavouring" -> "vanilla", "caramel"), so this class holds a
 * list of itself and the parser fills it recursively.
 *
 * @author LRML
 * @since 12/07/2026
 */
public class CoffeeIngredient {

    private String id;                 // taxonomy id, e.g. "en:arabica-coffee"
    private String text;               // ingredient as written on the package
    private Double percentEstimate;    // Open Food Facts' estimated percentage (may be null)
    private List<CoffeeIngredient> subIngredients = new ArrayList<>();

    /**
     * Text for display, including the percentage and any sub-ingredients.
     * Example: "Flavouring (2.0%) [vanilla, caramel]"
     */
    public String getDisplayText() {
        StringBuilder sb = new StringBuilder(text == null || text.isBlank() ? id : text);
        if (percentEstimate != null) {
            sb.append(String.format(Locale.ROOT, " (%.1f%%)", percentEstimate));
        }
        if (!subIngredients.isEmpty()) {
            sb.append(" [");
            for (int i = 0; i < subIngredients.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(subIngredients.get(i).getDisplayText());
            }
            sb.append("]");
        }
        return sb.toString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Double getPercentEstimate() {
        return percentEstimate;
    }

    public void setPercentEstimate(Double percentEstimate) {
        this.percentEstimate = percentEstimate;
    }

    public List<CoffeeIngredient> getSubIngredients() {
        return subIngredients;
    }

    public void setSubIngredients(List<CoffeeIngredient> subIngredients) {
        this.subIngredients = subIngredients;
    }
}
