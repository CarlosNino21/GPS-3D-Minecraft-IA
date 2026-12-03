package com.gps3d.client.ai;

public class RecommendationFilter {

    public static String clean(
        String response,
        String fallback
    ) {

        if (response == null ||
            response.isBlank()) {

            return fallback;
        }

        String clean = response
            .replaceAll("\\s+", " ")
            .strip();

        String[] words = clean.split(" ");

        if (words.length > 20 ||
            clean.length() > 160) {

            return fallback;
        }

        return clean;
    }
}
