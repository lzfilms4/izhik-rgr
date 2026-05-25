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
import com.yandex.mapkit.map.InputListener;
import com.yandex.mapkit.map.Map;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.runtime.image.ImageProvider;

public class MapPickerActivity extends AppCompatActivity {
    public static final String EXTRA_LATITUDE = "latitude";
    public static final String EXTRA_LONGITUDE = "longitude";

    private static final String STATE_HAS_SELECTED_POINT = "has_selected_point";
    private static final String STATE_LATITUDE = "selected_latitude";
    private static final String STATE_LONGITUDE = "selected_longitude";
    private static final Point NOVOSIBIRSK_CENTER = new Point(55.030199, 82.920430);
    private static final float DEFAULT_ZOOM = 12.0f;
    private static final float MARKER_SCALE = 0.6f;

    private MapView mapView;
    private PlacemarkMapObject selectedPlacemark;
    private boolean hasSelectedPoint;
    private double selectedLatitude;
    private double selectedLongitude;

    private final InputListener inputListener = new InputListener() {
        @Override
        public void onMapTap(Map map, Point point) {
            selectPoint(point);
        }

        @Override
        public void onMapLongTap(Map map, Point point) {
            selectPoint(point);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (TextUtils.isEmpty(BuildConfig.MAPKIT_API_KEY)) {
            setContentView(R.layout.activity_map_picker_missing_key);
            setupToolbar();
            Toast.makeText(this, R.string.mapkit_key_missing_title, Toast.LENGTH_LONG).show();
            return;
        }

        MapKitInitializer.initialize(this);

        setContentView(R.layout.activity_map_picker);
        setupToolbar();
        mapView = findViewById(R.id.mapview);
        mapView.getMapWindow().getMap().addInputListener(inputListener);

        restoreSelectedPoint(savedInstanceState);
        showInitialCameraAndPoint();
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
    protected void onStop() {
        if (mapView != null) {
            mapView.onStop();
            MapKitFactory.getInstance().onStop();
        }
        super.onStop();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_HAS_SELECTED_POINT, hasSelectedPoint);
        outState.putDouble(STATE_LATITUDE, selectedLatitude);
        outState.putDouble(STATE_LONGITUDE, selectedLongitude);
    }

    @Override
    public void onBackPressed() {
        finishWithSelectedPoint();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finishWithSelectedPoint());
    }

    private void restoreSelectedPoint(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            hasSelectedPoint = savedInstanceState.getBoolean(STATE_HAS_SELECTED_POINT, false);
            selectedLatitude = savedInstanceState.getDouble(STATE_LATITUDE, 0.0d);
            selectedLongitude = savedInstanceState.getDouble(STATE_LONGITUDE, 0.0d);
            return;
        }

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_LATITUDE) && intent.hasExtra(EXTRA_LONGITUDE)) {
            selectedLatitude = intent.getDoubleExtra(EXTRA_LATITUDE, 0.0d);
            selectedLongitude = intent.getDoubleExtra(EXTRA_LONGITUDE, 0.0d);
            hasSelectedPoint = true;
        }
    }

    private void showInitialCameraAndPoint() {
        Point target = hasSelectedPoint
                ? new Point(selectedLatitude, selectedLongitude)
                : NOVOSIBIRSK_CENTER;

        mapView.getMapWindow().getMap().move(
                new CameraPosition(target, DEFAULT_ZOOM, 0.0f, 0.0f),
                new Animation(Animation.Type.SMOOTH, 0.3f),
                null
        );

        if (hasSelectedPoint) {
            showSelectedMarker(target);
        }
    }

    private void selectPoint(Point point) {
        selectedLatitude = point.getLatitude();
        selectedLongitude = point.getLongitude();
        hasSelectedPoint = true;
        showSelectedMarker(point);
    }

    private void showSelectedMarker(Point point) {
        if (selectedPlacemark == null) {
            selectedPlacemark = mapView.getMapWindow().getMap().getMapObjects().addPlacemark();
            selectedPlacemark.setIcon(
                    ImageProvider.fromResource(this, R.drawable.map),
                    new IconStyle()
                            .setScale(MARKER_SCALE)
                            .setAnchor(new PointF(0.5f, 1.0f))
            );
        }
        selectedPlacemark.setGeometry(point);
    }

    private void finishWithSelectedPoint() {
        if (hasSelectedPoint) {
            Intent result = new Intent();
            result.putExtra(EXTRA_LATITUDE, selectedLatitude);
            result.putExtra(EXTRA_LONGITUDE, selectedLongitude);
            setResult(RESULT_OK, result);
        } else {
            setResult(RESULT_CANCELED);
        }
        finish();
    }
}
