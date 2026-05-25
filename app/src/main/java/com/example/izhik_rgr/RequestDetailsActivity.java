package com.example.izhik_rgr;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class RequestDetailsActivity extends AppCompatActivity {
    public static final String EXTRA_REQUEST_ID = "request_id";

    private DatabaseHelper databaseHelper;
    private AdaptationRequest request;
    private Spinner statusSpinner;
    private TextView titleText;
    private TextView metaText;
    private TextView siteText;
    private TextView emailText;
    private TextView descriptionText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_details);

        databaseHelper = new DatabaseHelper(this);
        setupToolbar();
        bindViews();

        long requestId = getIntent().getLongExtra(EXTRA_REQUEST_ID, -1);
        request = databaseHelper.getRequest(requestId);
        if (request == null) {
            finish();
            return;
        }

        showRequest();
        findViewById(R.id.save_status_button).setOnClickListener(v -> saveStatus());
        findViewById(R.id.open_site_button).setOnClickListener(v -> openSite());
        findViewById(R.id.email_button).setOnClickListener(v -> writeEmail());
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        statusSpinner = findViewById(R.id.status_spinner);
        titleText = findViewById(R.id.title_text);
        metaText = findViewById(R.id.meta_text);
        siteText = findViewById(R.id.site_text);
        emailText = findViewById(R.id.email_text);
        descriptionText = findViewById(R.id.description_text);

        setupSpinner(statusSpinner, R.array.request_statuses);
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

    private void showRequest() {
        titleText.setText(request.getTitle());
        metaText.setText(
                request.getUserCategory() + "\n" +
                        request.getProblemType() + " · " + request.getPriority() + "\n" +
                        "Создана: " + request.getCreatedAt() + "\n" +
                        "Координаты: " + request.getLatitude() + ", " + request.getLongitude()
        );
        siteText.setText(request.getSiteUrl());
        emailText.setText(getString(R.string.field_email) + ": " + request.getResponsibleEmail());
        descriptionText.setText(request.getDescription());
        statusSpinner.setSelection(statusPosition(request.getStatus()));
    }

    private int statusPosition(String status) {
        if (AdaptationRequest.STATUS_IN_PROGRESS.equals(status)) {
            return 1;
        }
        if (AdaptationRequest.STATUS_RESOLVED.equals(status)) {
            return 2;
        }
        return 0;
    }

    private void saveStatus() {
        String status = statusSpinner.getSelectedItem().toString();
        databaseHelper.updateStatus(request.getId(), status);
        request = databaseHelper.getRequest(request.getId());
        Toast.makeText(this, R.string.status_saved, Toast.LENGTH_SHORT).show();
        showRequest();
    }

    private void openSite() {
        String siteUrl = request.getSiteUrl();
        if (TextUtils.isEmpty(siteUrl)) {
            return;
        }
        if (!siteUrl.startsWith("http://") && !siteUrl.startsWith("https://")) {
            siteUrl = "https://" + siteUrl;
        }
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(siteUrl)));
    }

    private void writeEmail() {
        String responsibleEmail = request.getResponsibleEmail();
        if (TextUtils.isEmpty(responsibleEmail)) {
            responsibleEmail = getString(R.string.admin_email);
        }

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.fromParts("mailto", responsibleEmail, null));
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject));
        intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.email_body));

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.email_error, Toast.LENGTH_SHORT).show();
        }
    }
}
