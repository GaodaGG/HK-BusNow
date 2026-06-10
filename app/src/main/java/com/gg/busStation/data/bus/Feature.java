package com.gg.busStation.data.bus;

import java.util.Locale;

@lombok.Getter
public final class Feature {
    private final int routeId;
    private final String routeNameC;
    private final String routeNameS;
    private final String routeNameE;
    private final int routeType;
    private final String serviceMode;
    private final int specialType;
    private final String companyCode;
    private final int journeyTime;
    private final String locStartNameC;
    private final String locStartNameS;
    private final String locStartNameE;
    private final String locEndNameC;
    private final String locEndNameS;
    private final String locEndNameE;
    private final double fullFare;

    private static final Locale LOCALE_EN = new Locale("en");

    public Feature(int routeId, String routeNameC, String routeNameS, String routeNameE,
                   int routeType, String serviceMode, int specialType, String companyCode,
                   int journeyTime, String locStartNameC, String locStartNameS, String locStartNameE,
                   String locEndNameC, String locEndNameS, String locEndNameE, double fullFare) {
        this.routeId = routeId;
        this.routeNameC = routeNameC;
        this.routeNameS = routeNameS;
        this.routeNameE = routeNameE;
        this.routeType = routeType;
        this.serviceMode = serviceMode;
        this.specialType = specialType;
        this.companyCode = companyCode;
        this.journeyTime = journeyTime;
        this.locStartNameC = locStartNameC;
        this.locStartNameS = locStartNameS;
        this.locStartNameE = locStartNameE;
        this.locEndNameC = locEndNameC;
        this.locEndNameS = locEndNameS;
        this.locEndNameE = locEndNameE;
        this.fullFare = fullFare;
    }

    public String getRouteName(String language) {
        if (isEnglish(language)) {
            return getRouteNameE();
        }

        if (isTraditionalChinese(language)) {
            return getRouteNameC();
        }

        if (isChinese(language)) {
            return getRouteNameS();
        }

        return getRouteNameE();
    }

    public String getStartName(String language) {
        if (isEnglish(language)) {
            return getLocStartNameE();
        }

        if (isTraditionalChinese(language)) {
            return getLocStartNameC();
        }

        if (isChinese(language)) {
            return getLocStartNameS();
        }

        return getLocStartNameE();
    }

    public String getEndName(String language) {
        if (isEnglish(language)) {
            return getLocEndNameE();
        }

        if (isTraditionalChinese(language)) {
            return getLocEndNameC();
        }

        if (isChinese(language)) {
            return getLocEndNameS();
        }

        return getLocEndNameE();
    }

    private static boolean isEnglish(String languageTag) {
        return languageTag != null && LOCALE_EN.getLanguage().equals(Locale.forLanguageTag(languageTag).getLanguage());
    }

    private static boolean isChinese(String languageTag) {
        return languageTag != null && "zh".equals(Locale.forLanguageTag(languageTag).getLanguage());
    }

    private static boolean isTraditionalChinese(String languageTag) {
        if (languageTag == null) {
            return false;
        }

        Locale locale = Locale.forLanguageTag(languageTag);
        if (!"zh".equals(locale.getLanguage())) {
            return false;
        }

        String script = locale.getScript();
        String region = locale.getCountry();
        return "Hant".equalsIgnoreCase(script)
                || "HK".equalsIgnoreCase(region)
                || "TW".equalsIgnoreCase(region)
                || "MO".equalsIgnoreCase(region);
    }
}
