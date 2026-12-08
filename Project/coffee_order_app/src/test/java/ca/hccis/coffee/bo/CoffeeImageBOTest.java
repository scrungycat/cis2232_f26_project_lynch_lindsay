package ca.hccis.coffee.bo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the parsing and validation of the random coffee image web service response.
 *
 * @author LRML
 * @since 12/07/2026
 */
class CoffeeImageBOTest {

    @Test
    void parseImageUrl_validResponse_returnsUrl() {
        String json = "{\"file\": \"https://coffee.alexflipnote.dev/Ab12Cd_coffee.jpg\"}";
        assertEquals("https://coffee.alexflipnote.dev/Ab12Cd_coffee.jpg", CoffeeImageBO.parseImageUrl(json));
    }

    @Test
    void parseImageUrl_missingFile_returnsNull() {
        assertNull(CoffeeImageBO.parseImageUrl("{}"));
    }

    @Test
    void parseImageUrl_notJson_returnsNull() {
        assertNull(CoffeeImageBO.parseImageUrl("<html>Service unavailable</html>"));
    }

    @Test
    void parseImageUrl_unsafeCharacters_rejected() {
        // Would break out of the CSS url(...) if it were inserted into the page
        String json = "{\"file\": \"https://evil.example/x.jpg); background: red; (\"}";
        assertNull(CoffeeImageBO.parseImageUrl(json));
    }

    @Test
    void parseImageUrl_notAnImage_rejected() {
        assertNull(CoffeeImageBO.parseImageUrl("{\"file\": \"https://coffee.alexflipnote.dev/page.html\"}"));
    }
}
