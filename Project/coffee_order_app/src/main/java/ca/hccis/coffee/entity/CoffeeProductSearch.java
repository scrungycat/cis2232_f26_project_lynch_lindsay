package ca.hccis.coffee.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * CIS-2232 | Coffee Order Application Project | External API search
 * Sprint 4 Requirement
 *
 * Holds the user's inputs (brand filter, page number) for the Open Food Facts search
 * and the results that come back (paging details and the list of products).
 * This object is bound to the form on externalapi/coffeeProducts.html.
 *
 * @author LRML
 * @since 12/07/2026
 */
public class CoffeeProductSearch {

    // ---- Inputs from the form ----
    private String brand;
    private Integer page = 1;

    // ---- Outputs from the web service ----
    private boolean searched;          // true once a search has been attempted
    private String requestUrl;         // the url that was called (shown for transparency)
    private int count;                 // total matching products (all pages)
    private int pageSize;              // products per page
    private int totalPages;            // calculated from count and pageSize
    private List<CoffeeProduct> products = new ArrayList<>();
    private String errorMessage;

    public boolean hasPreviousPage() {
        return page != null && page > 1;
    }

    public boolean hasNextPage() {
        return page != null && page < totalPages;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public boolean isSearched() {
        return searched;
    }

    public void setSearched(boolean searched) {
        this.searched = searched;
    }

    public String getRequestUrl() {
        return requestUrl;
    }

    public void setRequestUrl(String requestUrl) {
        this.requestUrl = requestUrl;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public List<CoffeeProduct> getProducts() {
        return products;
    }

    public void setProducts(List<CoffeeProduct> products) {
        this.products = products;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
