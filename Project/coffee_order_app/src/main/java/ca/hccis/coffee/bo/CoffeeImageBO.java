package ca.hccis.coffee.bo;

import ca.hccis.coffee.util.CisUtilityNetwork;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * CIS-2232 | Coffee Order Application Project | Random coffee image web service
 * Sprint 4 - home page hero background
 *
 * Calls https://coffee.alexflipnote.dev/random.json, which returns one random coffee photo:
 * { "file": "https://coffee.alexflipnote.dev/<name>_coffee.<ext>" }
 *
 * The returned url is checked before use because it is inserted into the page's CSS
 * (background-image). Only a plain http(s) image url is accepted, so unexpected text from the
 * API cannot break out of the style attribute.
 *
 * @author LRML
 * @since 12/07/2026
 */
public class CoffeeImageBO {

    public static final String RANDOM_IMAGE_URL = "https://coffee.alexflipnote.dev/random.json";

    /** Short timeouts: this call happens while the home page loads. */
    private static final int CONNECT_TIMEOUT_MS = 2_000;
    private static final int READ_TIMEOUT_MS = 3_000;

    /** http(s) url made of safe characters, ending in a common image extension. */
    private static final String SAFE_IMAGE_URL = "^https?://[A-Za-z0-9._~/%-]+\\.(jpg|jpeg|png|gif|webp)$";

    /**
     * Get a random coffee image url from the web service.
     *
     * @return the image url, or null if the service is unavailable or returned something unexpected
     */
    public static String getRandomImageUrl() {
        String json = CisUtilityNetwork.connectToApi(RANDOM_IMAGE_URL, null, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
        if (json == null) {
            System.out.println("Coffee image API: no response, home page uses the plain hero.");
            return null;
        }
        String imageUrl = parseImageUrl(json);
        System.out.println("Coffee image API: file = " + (imageUrl == null ? "(rejected/missing)" : imageUrl));
        return imageUrl;
    }

    /**
     * Read the "file" attribute and validate it.
     *
     * @param json response body from the web service
     * @return a safe image url, or null
     */
    public static String parseImageUrl(String json) {
        try {
            String file = new JSONObject(json).optString("file", "").trim();
            return file.matches(SAFE_IMAGE_URL) ? file : null;
        } catch (JSONException e) {
            return null;
        }
    }
}
