package ca.hccis.coffee.bo;

import ca.hccis.coffee.jpa.entity.CoffeeOrder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CoffeeOrderBOTest {
    @Test
    void subtotal_largeOatTwoShots_qty2() {
        CoffeeOrder o = new CoffeeOrder();
        o.setDrinkSize("Large"); o.setMilkType("Oat"); o.setExtraShots(2); o.setQuantity(2);
        assertEquals(13.50, CoffeeOrderBO.calculateSubtotal(o), 0.001);   // (4.00+0.75+2.00)*2
    }

    @Test
    void grandTotal_smallNoExtras_includes15PercentTax() {
        CoffeeOrder o = new CoffeeOrder();
        o.setDrinkSize("Small"); o.setMilkType("None"); o.setExtraShots(0); o.setQuantity(1);
        CoffeeOrderBO.calculateSubtotal(o);
        CoffeeOrderBO.calculateTax(o);
        assertEquals(2.30, CoffeeOrderBO.calculateGrandTotal(o), 0.001);
    }
}