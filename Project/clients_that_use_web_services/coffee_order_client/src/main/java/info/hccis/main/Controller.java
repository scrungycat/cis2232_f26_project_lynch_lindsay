package info.hccis.main;

import com.google.gson.Gson;
import info.hccis.model.CoffeeOrder;
import info.hccis.student.util.CisUtility;
import info.hccis.student.util.UtilityRest;
import org.json.JSONArray;

/**
 * Console client used to test the Coffee Order REST services (Sprint 4).
 * Run this while coffee_order_app is running on port 8080.
 *
 * Author: LRML
 * Due: Dec 4, 2026
 */
public class Controller {

    final public static String MENU = "\nMain Menu\n"
            + "A) Add\n"
            + "V) View all\n"
            + "G) Get one by id\n"
            + "D) Delete\n"
            + "X) eXit";

    private static final String URL_STRING = "http://localhost:8080/api/CoffeeOrderService/v1/coffeeOrders";

    public static void main(String[] args) {
        boolean endProgram = false;
        do {
            String choice = CisUtility.getInputString(MENU);
            switch (choice.toUpperCase()) {
                case "A":
                    CoffeeOrder newOrder = new CoffeeOrder();
                    newOrder.getInformation();
                    System.out.println("Url=" + URL_STRING);
                    CoffeeOrder added = (CoffeeOrder) UtilityRest.addUsingRest(URL_STRING, newOrder);
                    if (added != null) {
                        System.out.println("Added new entity: " + added);
                    }
                    break;
                case "V":
                    view();
                    break;
                case "G":
                    int idToGet = CisUtility.getInputInt("Enter id to view");
                    try {
                        String json = UtilityRest.getJsonFromRest(URL_STRING + "/" + idToGet);
                        System.out.println(new Gson().fromJson(json, CoffeeOrder.class));
                    } catch (RuntimeException e) {
                        System.out.println("No order found with id " + idToGet + " (" + e.getMessage() + ")");
                    }
                    break;
                case "D":
                    int idToDelete = CisUtility.getInputInt("Enter id to delete");
                    UtilityRest.deleteUsingRest(URL_STRING, idToDelete);
                    break;
                case "X":
                    endProgram = true;
                    break;
                default:
                    System.out.println("INVALID OPTION");
            }
        } while (!endProgram);
    }

    /**
     * Calls the get-all service and prints each order.
     */
    public static void view() {
        String jsonReturned = UtilityRest.getJsonFromRest(URL_STRING);
        if (jsonReturned != null && !jsonReturned.isEmpty()) {
            JSONArray jsonArray = new JSONArray(jsonReturned);
            Gson gson = new Gson();
            System.out.println("Here are the orders");
            for (int i = 0; i < jsonArray.length(); i++) {
                CoffeeOrder current = gson.fromJson(jsonArray.getJSONObject(i).toString(), CoffeeOrder.class);
                System.out.println(current);
            }
        }
    }
}