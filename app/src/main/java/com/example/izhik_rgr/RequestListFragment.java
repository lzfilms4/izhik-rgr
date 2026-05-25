package com.example.izhik_rgr;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class RequestListFragment extends Fragment {
    private DatabaseHelper databaseHelper;
    private RequestAdapter adapter;
    private String statusFilter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_request_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        databaseHelper = new DatabaseHelper(requireContext());
        adapter = new RequestAdapter(requireContext());

        ListView listView = view.findViewById(R.id.request_list);
        TextView emptyView = view.findViewById(R.id.empty_view);
        listView.setAdapter(adapter);
        listView.setEmptyView(emptyView);
        listView.setOnItemClickListener((parent, itemView, position, id) -> {
            Intent intent = new Intent(requireContext(), RequestDetailsActivity.class);
            intent.putExtra(RequestDetailsActivity.EXTRA_REQUEST_ID, id);
            startActivity(intent);
        });

        reload();
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    public void setStatusFilter(String statusFilter) {
        this.statusFilter = statusFilter;
        reload();
    }

    public void reload() {
        if (adapter != null && databaseHelper != null) {
            adapter.submitList(databaseHelper.getRequests(statusFilter));
        }
    }
}
