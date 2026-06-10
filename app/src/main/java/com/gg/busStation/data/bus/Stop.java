package com.gg.busStation.data.bus;

public record Stop(int id, String nameE, String nameC, String nameS, double lat, double lon) {
    public String getName(String language) {
        if (language == null) {
            return nameE;
        }

        if (language.equalsIgnoreCase("en")) {
            return nameE;
        }

        if (language.equalsIgnoreCase("zh-HK")) {
            return nameC;
        }

        if (language.toLowerCase(java.util.Locale.ROOT).startsWith("zh")) {
            return nameS;
        }

        return nameE;
    }
}
