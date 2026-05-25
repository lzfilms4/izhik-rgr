package com.example.izhik_rgr;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class CreateRequestActivity extends AppCompatActivity {
    private static final int REQUEST_PICK_POINT = 100;
    private static final String STATE_HAS_SELECTED_POINT = "has_selected_point";
    private static final String STATE_LATITUDE = "selected_latitude";
    private static final String STATE_LONGITUDE = "selected_longitude";

    private EditText titleInput;
    private EditText siteInput;
    private EditText emailInput;
    private EditText descriptionInput;
    private TextView selectedPointText;
    private Button choosePointButton;
    private Spinner categorySpinner;
    private Spinner problemSpinner;
    private Spinner prioritySpinner;
    private DatabaseHelper databaseHelper;
    private boolean hasSelectedPoint;
    private double selectedLatitude;
    private double selectedLongitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_request);

        databaseHelper = new DatabaseHelper(this);
        setupToolbar();
        bindViews();
        restoreSelectedPoint(savedInstanceState);
        updateSelectedPointText();

        Button saveButton = findViewById(R.id.save_button);
        saveButton.setOnClickListener(v -> saveRequest());

        choosePointButton.setOnClickListener(v -> openMapPicker());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_HAS_SELECTED_POINT, hasSelectedPoint);
        outState.putDouble(STATE_LATITUDE, selectedLatitude);
        outState.putDouble(STATE_LONGITUDE, selectedLongitude);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_POINT && resultCode == RESULT_OK && data != null) {
            selectedLatitude = data.getDoubleExtra(MapPickerActivity.EXTRA_LATITUDE, 0.0d);
            selectedLongitude = data.getDoubleExtra(MapPickerActivity.EXTRA_LONGITUDE, 0.0d);
            hasSelectedPoint = true;
            updateSelectedPointText();
        }
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        titleInput = findViewById(R.id.title_input);
        siteInput = findViewById(R.id.site_input);
        emailInput = findViewById(R.id.email_input);
        descriptionInput = findViewById(R.id.description_input);
        selectedPointText = findViewById(R.id.selected_point_text);
        choosePointButton = findViewById(R.id.choose_point_button);
        categorySpinner = findViewById(R.id.category_spinner);
        problemSpinner = findViewById(R.id.problem_spinner);
        prioritySpinner = findViewById(R.id.priority_spinner);

        setupSpinner(categorySpinner, R.array.user_categories);
        setupSpinner(problemSpinner, R.array.problem_types);
        setupSpinner(prioritySpinner, R.array.priorities);
    }

    private void setupSpinner(Spinner spinner, int arrayResId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                arrayResId,
                R.layout.spinner_item
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void restoreSelectedPoint(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            return;
        }
        hasSelectedPoint = savedInstanceState.getBoolean(STATE_HAS_SELECTED_POINT, false);
        selectedLatitude = savedInstanceState.getDouble(STATE_LATITUDE, 0.0d);
        selectedLongitude = savedInstanceState.getDouble(STATE_LONGITUDE, 0.0d);
    }

    private void openMapPicker() {
        Intent intent = new Intent(this, MapPickerActivity.class);
        if (hasSelectedPoint) {
            intent.putExtra(MapPickerActivity.EXTRA_LATITUDE, selectedLatitude);
            intent.putExtra(MapPickerActivity.EXTRA_LONGITUDE, selectedLongitude);
        }
        startActivityForResult(intent, REQUEST_PICK_POINT);
    }

    private void updateSelectedPointText() {
        if (hasSelectedPoint) {
            selectedPointText.setText(getString(
                    R.string.selected_point_format,
                    selectedLatitude,
                    selectedLongitude
            ));
            choosePointButton.setText(R.string.change_point_on_map);
        } else {
            selectedPointText.setText(R.string.point_not_selected);
            choosePointButton.setText(R.string.choose_point_on_map);
        }
    }

    private void saveRequest() {
        String title = textOf(titleInput);
        String description = textOf(descriptionInput);
        String email = textOf(emailInput);

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, R.string.required_fields_error, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!hasSelectedPoint) {
            Toast.makeText(this, R.string.point_required_error, Toast.LENGTH_SHORT).show();
            return;
        }

        AdaptationRequest request = new AdaptationRequest(
                0,
                title,
                categorySpinner.getSelectedItem().toString(),
                problemSpinner.getSelectedItem().toString(),
                description,
                textOf(siteInput),
                email,
                AdaptationRequest.STATUS_NEW,
                prioritySpinner.getSelectedItem().toString(),
                selectedLatitude,
                selectedLongitude,
                DatabaseHelper.now()
        );

        databaseHelper.insertRequest(request);
        Toast.makeText(this, R.string.request_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    private String textOf(EditText editText) {
        return editText.getText().toString().trim();
    }
}
