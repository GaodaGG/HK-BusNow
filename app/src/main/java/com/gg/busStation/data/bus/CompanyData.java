package com.gg.busStation.data.bus;

public record CompanyData(String code, String nameC, String nameS, String nameE) {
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
