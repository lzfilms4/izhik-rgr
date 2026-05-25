package com.example.izhik_rgr;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class RequestAdapter extends BaseAdapter {
    private final LayoutInflater inflater;
    private final Context context;
    private final List<AdaptationRequest> requests = new ArrayList<>();

    public RequestAdapter(Context context) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    public void submitList(List<AdaptationRequest> nextRequests) {
        requests.clear();
        requests.addAll(nextRequests);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return requests.size();
    }

    @Override
    public AdaptationRequest getItem(int position) {
        return requests.get(position);
    }

    @Override
    public long getItemId(int position) {
        return requests.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        ViewHolder holder;

        if (view == null) {
            view = inflater.inflate(R.layout.item_request, parent, false);
            holder = new ViewHolder(view);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        AdaptationRequest request = getItem(position);
        holder.title.setText(request.getTitle());
        holder.status.setText(request.getStatus());
        holder.category.setText(request.getUserCategory());
        holder.problem.setText(request.getProblemType() + " · " + request.getPriority());
        holder.status.setTextColor(statusTextColor(request.getStatus()));
        holder.status.setBackground(statusBackground(request.getStatus()));

        return view;
    }

    private int statusTextColor(String status) {
        if (AdaptationRequest.STATUS_RESOLVED.equals(status)) {
            return ContextCompat.getColor(context, R.color.status_done);
        }
        if (AdaptationRequest.STATUS_IN_PROGRESS.equals(status)) {
            return Color.rgb(128, 83, 0);
        }
        return ContextCompat.getColor(context, R.color.status_new);
    }

    private GradientDrawable statusBackground(String status) {
        int color;
        if (AdaptationRequest.STATUS_RESOLVED.equals(status)) {
            color = ContextCompat.getColor(context, R.color.status_done_soft);
        } else if (AdaptationRequest.STATUS_IN_PROGRESS.equals(status)) {
            color = ContextCompat.getColor(context, R.color.status_work_soft);
        } else {
            color = ContextCompat.getColor(context, R.color.status_new_soft);
        }
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(24);
        return drawable;
    }

    private static class ViewHolder {
        final TextView title;
        final TextView status;
        final TextView category;
        final TextView problem;

        ViewHolder(View view) {
            title = view.findViewById(R.id.title_text);
            status = view.findViewById(R.id.status_text);
            category = view.findViewById(R.id.category_text);
            problem = view.findViewById(R.id.problem_text);
        }
    }
}
