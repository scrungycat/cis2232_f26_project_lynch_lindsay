package ca.hccis.coffee.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * CIS-2232 | Coffee Order Application Project | Network utility
 * Sprint 4 Requirement - call an external web service
 *
 * Based on the class example (CisUtilityNetwork, BJM 20241104) with these changes:
 * - The response body is read from conn.getInputStream(). The class example read it with
 *   url.openStream(), which opens a SECOND connection that does not carry the request
 *   headers (API key / User-Agent) set on the first one.
 * - Any number of request headers can be passed in (Open Food Facts asks for a custom User-Agent).
 * - Connect/read timeouts so a slow API cannot hang the page forever.
 * - The body is read as UTF-8 so accented product names display correctly.
 *
 * @author LRML
 * @since 12/07/2026
 */
public class CisUtilityNetwork {

    private static final Logger logger = LoggerFactory.getLogger(CisUtilityNetwork.class);

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 20_000;

    /**
     * Send a GET request and return the response body.
     *
     * @param urlString full url including the query string (values must already be url encoded)
     * @param headers   request headers to send (may be null)
     * @return the response body (JSON text), or null if the call failed
     */
    public static String connectToApi(String urlString, Map<String, String> headers) {
        return connectToApi(urlString, headers, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
    }

    /**
     * Send a GET request with custom timeouts. Use short timeouts for calls made while a page
     * is loading (e.g. the home page hero image) so a slow API cannot delay the page for long.
     *
     * @param urlString        full url including the query string
     * @param headers          request headers to send (may be null)
     * @param connectTimeoutMs max time to open the connection, in milliseconds
     * @param readTimeoutMs    max time to wait for data, in milliseconds
     * @return the response body (JSON text), or null if the call failed or timed out
     */
    public static String connectToApi(String urlString, Map<String, String> headers,
                                      int connectTimeoutMs, int readTimeoutMs) {
        HttpURLConnection conn = null;
        try {
            logger.info("Attempting to connect to: ***" + urlString + "***");

            // new URL(String) is deprecated since Java 20, URI.toURL() is the replacement
            URL url = URI.create(urlString).toURL();
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(connectTimeoutMs);
            conn.setReadTimeout(readTimeoutMs);
            conn.setRequestProperty("Accept", "application/json");

            if (headers != null) {
                headers.forEach(conn::setRequestProperty);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                logger.error("HttpResponseCode: " + responseCode + " from " + urlString);
                return null;
            }

            // Read from THIS connection so the headers above apply to the data we receive
            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line).append('\n');
                }
            }
            return body.toString();

        } catch (IOException | IllegalArgumentException e) {
            logger.error("Exception connecting to url: " + e.getMessage());
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
