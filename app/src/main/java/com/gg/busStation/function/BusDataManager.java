package com.gg.busStation.function;

import android.content.Context;

import androidx.annotation.NonNull;

import com.gg.busStation.R;
import com.gg.busStation.data.bus.Feature;
import com.gg.busStation.data.bus.Route;
import com.gg.busStation.data.layout.ListItemData;
import com.gg.busStation.function.database.DataBaseHelper;
import com.gg.busStation.function.database.dao.FeatureDAO;
import com.gg.busStation.function.database.dao.RouteDAO;
import com.gg.busStation.function.feature.CompanyManager;
import com.gg.busStation.function.feature.FareManager;
import com.gg.busStation.function.feature.FeatureManager;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import lombok.SneakyThrows;

public class BusDataManager {
    private BusDataManager() {
    }

    public static void initData(Context context, OnDataInitListener onDataInitListener, boolean updateNow) {
        //判断是否需要更新数据
        SettingsManager settingsManager = SettingsManager.getInstance(context);
        if (!updateNow) {
            long lastUpdateTime = settingsManager.getLastUpdateTime();
            long updateDataCycleTime = settingsManager.getUpdateDataCycleTime();

            if (settingsManager.isInit() && System.currentTimeMillis() <= lastUpdateTime + updateDataCycleTime) {
                return;
            }
        }

        onDataInitListener.start();

        initData(context, onDataInitListener);

        onDataInitListener.finish(true);
    }

    @SneakyThrows
    private static void initData(Context context, OnDataInitListener listener) {
        DataBaseHelper dataBaseHelper = DataBaseHelper.getInstance(context);

        CompanyManager companyManager = new CompanyManager(dataBaseHelper.getDatabase());
        FeatureManager featureManager = new FeatureManager(dataBaseHelper.getDatabase());
        FareManager fareManager = new FareManager(dataBaseHelper.getDatabase());

        int max = 2;
        dataBaseHelper.executeTransaction(db -> companyManager.saveCompanys());

        listener.progress(0, max, context.getString(R.string.data_init_fetching_bus_data));
        featureManager.syncFeatures(dataBaseHelper);

        listener.progress(1, max, context.getString(R.string.data_init_fetching_fare_data));
        dataBaseHelper.executeTransaction(db -> fareManager.saveFares());

        listener.progress(max, max, context.getString(R.string.data_init_done));

    }

    public static long getMinutesRemaining(Date targetDate) {
        Date now = new Date();
        long currentTimeMillis = now.getTime();
        long targetTimeMillis = targetDate.getTime();
        long timeDifferenceMillis = targetTimeMillis - currentTimeMillis;

        long minutesRemaining = TimeUnit.MILLISECONDS.toMinutes(timeDifferenceMillis);
        long remainderMillis = timeDifferenceMillis % TimeUnit.MINUTES.toMillis(1);

        // 四舍五入
        if (remainderMillis >= 1000 * 30) {
            minutesRemaining++;
        }

        return minutesRemaining;
    }

    public static List<ListItemData> featuresToListItemData(Context context, List<Feature> features, RouteDAO routeDAO) {
        String language = LanguageManager.getDataLanguageTag(context);

        List<Integer> routeIds = new ArrayList<>();
        for (Feature feature : features) {
            routeIds.add(feature.getRouteId());
        }
        Map<Integer, List<Integer>> routeSeqMap = routeDAO.getRouteSeqs(routeIds);

        List<ListItemData> data = new ArrayList<>();
        for (Feature feature : features) {
            List<Integer> seqs = routeSeqMap.get(feature.getRouteId());
            if (seqs != null) {
                for (int seq : seqs) {
                    data.add(createListItemData(feature, seq, language));
                }
            }
        }

        return data;
    }

    @NonNull
    private static ListItemData createListItemData(Feature feature, int bound, String language) {
        StringBuilder headline = new StringBuilder();
        headline.append(bound == FeatureManager.outbound ? feature.getStartName(language) : feature.getEndName(language))
                .append(headline.length() > 20 ? " ->\n" : " -> ")
                .append(bound == FeatureManager.outbound ? feature.getEndName(language) : feature.getStartName(language));

        String companyCode = getCompanyCode(feature);
        CompanyManager.CompanyEnum companyEnum = CompanyManager.CompanyEnum.valueOf(companyCode);

        return new ListItemData(feature.getRouteId(),
                feature.getCompanyCode(),
                feature.getRouteName(language),
                headline.toString(),
                "",
                bound,
                feature.getServiceMode(),
                companyEnum.getName(language));
    }

    private static String getCompanyCode(Feature feature) {
        String companyCode = feature.getCompanyCode();
        if (companyCode.equals(CompanyManager.CompanyEnum.KMB_CTB.getCode())) {
            companyCode = CompanyManager.CompanyEnum.KMB_CTB.name();
        } else if (companyCode.equals(CompanyManager.CompanyEnum.LWB_CTB.getCode())) {
            companyCode = CompanyManager.CompanyEnum.LWB_CTB.name();
        } else if (companyCode.equals(CompanyManager.CompanyEnum.KMB_NWFB.getCode())) {
            companyCode = CompanyManager.CompanyEnum.KMB_NWFB.name();
        }
        return companyCode;
    }

    public static List<ListItemData> routesToListItemData(Context context, List<Route> routes, FeatureDAO featureDAO) {
        String language = LanguageManager.getDataLanguageTag(context);
        List<ListItemData> data = new ArrayList<>();

        if (routes == null || routes.isEmpty()) {
            return data;
        }

        List<Integer> routeIds = new ArrayList<>();
        for (Route route : routes) {
            routeIds.add(route.id());
        }
        List<Feature> features = featureDAO.getFeatures(routeIds);

        Map<Integer, Feature> featureMap = new HashMap<>();
        for (Feature feature : features) {
            featureMap.put(feature.getRouteId(), feature);
        }

        for (Route route : routes) {
            Feature feature = featureMap.get(route.id());
            if (feature != null) {
                ListItemData listItemData = createListItemData(feature, route.routeSeq(), language);
                data.add(listItemData);
            }
        }

        return data;
    }


    public interface OnDataInitListener {
        void start();

        void progress(int now, int max, String tip);

        void finish(boolean status);
    }
}
