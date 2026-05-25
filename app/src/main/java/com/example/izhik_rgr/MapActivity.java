package com.example.izhik_rgr;

import android.content.Intent;
import android.graphics.PointF;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.yandex.mapkit.Animation;
import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.IconStyle;
import com.yandex.mapkit.map.MapObject;
import com.yandex.mapkit.map.MapObjectTapListener;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.runtime.image.ImageProvider;

import java.util.List;

public class MapActivity extends AppCompatActivity {
    private static final Point NOVOSIBIRSK_CENTER = new Point(55.030199, 82.920430);
    private static final float NOVOSIBIRSK_ZOOM = 11.0f;
    private static final float MARKER_SCALE = 0.6f;

    private MapView mapView;
    private DatabaseHelper databaseHelper;

    private final MapObjectTapListener requestTapListener = new MapObjectTapListener() {
        @Override
        public boolean onMapObjectTap(MapObject mapObject, Point point) {
            Object userData = mapObject.getUserData();
            if (userData instanceof Long) {
                Intent intent = new Intent(MapActivity.this, RequestDetailsActivity.class);
                intent.putExtra(RequestDetailsActivity.EXTRA_REQUEST_ID, (Long) userData);
                startActivity(intent);
                return true;
            }
            return false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (TextUtils.isEmpty(BuildConfig.MAPKIT_API_KEY)) {
            setContentView(R.layout.activity_map_missing_key);
            setupToolbar();
            Toast.makeText(this, R.string.mapkit_key_missing_title, Toast.LENGTH_LONG).show();
            return;
        }

        MapKitInitializer.initialize(this);

        setContentView(R.layout.activity_map);
        setupToolbar();

        databaseHelper = new DatabaseHelper(this);
        mapView = findViewById(R.id.mapview);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mapView != null) {
            MapKitFactory.getInstance().onStart();
            mapView.onStart();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshRequestsOnMap();
    }

    @Override
    protected void onStop() {
        if (mapView != null) {
            mapView.onStop();
            MapKitFactory.getInstance().onStop();
        }
        super.onStop();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void refreshRequestsOnMap() {
        if (mapView == null || databaseHelper == null) {
            return;
        }
        mapView.getMapWindow().getMap().getMapObjects().clear();
        showRequestsOnMap();
    }

    private void showRequestsOnMap() {
        List<AdaptationRequest> requests = databaseHelper.getRequests(null);
        ImageProvider defaultMarker = ImageProvider.fromResource(this, R.drawable.map);
        ImageProvider resolvedMarker = ImageProvider.fromResource(this, R.drawable.map_ok);
        IconStyle defaultMarkerStyle = new IconStyle()
                .setScale(MARKER_SCALE)
                .setAnchor(new PointF(0.5f, 1.0f));
        IconStyle resolvedMarkerStyle = new IconStyle()
                .setScale(MARKER_SCALE)
                .setAnchor(new PointF(0.5f, 1.0f));
        AdaptationRequest firstWithCoordinates = null;

        for (AdaptationRequest request : requests) {
            if (!request.hasCoordinates()) {
                continue;
            }
            if (firstWithCoordinates == null) {
                firstWithCoordinates = request;
            }

            PlacemarkMapObject placemark = mapView.getMapWindow()
                    .getMap()
                    .getMapObjects()
                    .addPlacemark();
            placemark.setGeometry(new Point(request.getLatitude(), request.getLongitude()));
            placemark.setIcon(
                    markerForStatus(request, defaultMarker, resolvedMarker),
                    markerStyleForStatus(request, defaultMarkerStyle, resolvedMarkerStyle)
            );
            placemark.setUserData(request.getId());
            placemark.addTapListener(requestTapListener);
        }

        if (firstWithCoordinates == null) {
            Toast.makeText(this, R.string.map_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        mapView.getMapWindow().getMap().move(
                new CameraPosition(NOVOSIBIRSK_CENTER, NOVOSIBIRSK_ZOOM, 0.0f, 0.0f),
                new Animation(Animation.Type.SMOOTH, 0.4f),
                null
        );
    }

    private ImageProvider markerForStatus(
            AdaptationRequest request,
            ImageProvider defaultMarker,
            ImageProvider resolvedMarker
    ) {
        if (AdaptationRequest.STATUS_RESOLVED.equals(request.getStatus())) {
            return resolvedMarker;
        }
        return defaultMarker;
    }

    private IconStyle markerStyleForStatus(
            AdaptationRequest request,
            IconStyle defaultMarkerStyle,
            IconStyle resolvedMarkerStyle
    ) {
        if (AdaptationRequest.STATUS_RESOLVED.equals(request.getStatus())) {
            return resolvedMarkerStyle;
        }
        return defaultMarkerStyle;
    }
}
