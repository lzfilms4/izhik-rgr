package com.example.izhik_rgr;

import android.content.Context;

import com.yandex.mapkit.MapKitFactory;

final class MapKitInitializer {
    private static boolean configured;

    private MapKitInitializer() {
    }

    static void initialize(Context context) {
        if (!configured) {
            MapKitFactory.setApiKey(BuildConfig.MAPKIT_API_KEY);
            configured = true;
        }
        MapKitFactory.initialize(context);
    }
}
