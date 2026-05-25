package com.example.izhik_rgr;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {
    private String statusFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        FloatingActionButton fab = findViewById(R.id.add_request_fab);
        fab.setOnClickListener(v -> startActivity(new Intent(this, CreateRequestActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshFragments();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_filter_all) {
            applyFilter(null, getString(R.string.filter_all));
            return true;
        } else if (id == R.id.action_filter_new) {
            applyFilter(AdaptationRequest.STATUS_NEW, getString(R.string.filter_new));
            return true;
        } else if (id == R.id.action_filter_in_progress) {
            applyFilter(AdaptationRequest.STATUS_IN_PROGRESS, getString(R.string.filter_in_progress));
            return true;
        } else if (id == R.id.action_filter_resolved) {
            applyFilter(AdaptationRequest.STATUS_RESOLVED, getString(R.string.filter_resolved));
            return true;
        } else if (id == R.id.action_map) {
            startActivity(new Intent(this, MapActivity.class));
            return true;
        } else if (id == R.id.action_help) {
            startActivity(new Intent(this, HelpActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void applyFilter(String status, String label) {
        statusFilter = status;
        refreshFragments();
        Snackbar.make(findViewById(R.id.main), label, Snackbar.LENGTH_SHORT).show();
    }

    private void refreshFragments() {
        Fragment list = getSupportFragmentManager().findFragmentById(R.id.request_list_fragment);
        if (list instanceof RequestListFragment) {
            ((RequestListFragment) list).setStatusFilter(statusFilter);
        }

        Fragment progress = getSupportFragmentManager().findFragmentById(R.id.progress_fragment);
        if (progress instanceof ProgressFragment) {
            ((ProgressFragment) progress).refresh();
        }
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_app)
                .setMessage(R.string.about_text)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
