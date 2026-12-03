package com.nirocca.ornithoalert;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;

import org.apache.commons.io.IOUtils;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.core5.http.io.entity.EntityUtils;

public class OrnithoPageReader {

    // injectable cookie header source (e.g. my-ornitho app login); null = read from cookies.txt
    private static volatile Supplier<String> cookieSupplier;

    public static void setCookieSupplier(Supplier<String> supplier) {
        cookieSupplier = supplier;
    }

    public static Supplier<String> getCookieSupplier() {
        return cookieSupplier;
    }

    private final HttpClient client;

    public OrnithoPageReader() {
        client = HttpClientBuilder.create().build();
    }

    public String getPageContent(String ornithoUrl) throws IOException {

        final HttpGet request = new HttpGet(ornithoUrl);
        String cookies = resolveCookies(); // from chrome devtools (network, export request as curl)
        request.setHeader("Cookie", cookies);

        return client.execute(request, response -> EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8));
    }

    private static String resolveCookies() {
        Supplier<String> supplier = cookieSupplier;
        if (supplier != null) {
            return supplier.get();
        }
        try {
            return IOUtils.toString(OrnithoPageReader.class.getResourceAsStream("/cookies.txt"),
                    StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
