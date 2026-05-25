package com.example.izhik_rgr;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Map;

public class ProgressFragment extends Fragment {
    private DatabaseHelper databaseHelper;
    private RequestProgressView progressView;
    private TextView summaryText;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_progress, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        databaseHelper = new DatabaseHelper(requireContext());
        progressView = view.findViewById(R.id.progress_view);
        summaryText = view.findViewById(R.id.progress_summary);
        refresh();
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    public void refresh() {
        if (databaseHelper == null || progressView == null || summaryText == null) {
            return;
        }

        Map<String, Integer> counts = databaseHelper.getStatusCounts();
        int newCount = safeCount(counts, AdaptationRequest.STATUS_NEW);
        int inProgress = safeCount(counts, AdaptationRequest.STATUS_IN_PROGRESS);
        int resolved = safeCount(counts, AdaptationRequest.STATUS_RESOLVED);
        int total = newCount + inProgress + resolved;

        progressView.setCounts(newCount, inProgress, resolved);
        if (total == 0) {
            summaryText.setText(R.string.progress_empty);
        } else {
            summaryText.setText("Новые: " + newCount + " · В работе: " + inProgress + " · Решены: " + resolved);
        }
    }

    private int safeCount(Map<String, Integer> counts, String status) {
        Integer count = counts.get(status);
        return count == null ? 0 : count;
    }
}
