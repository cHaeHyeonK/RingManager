package com.example.ringmanager.Home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.R;

import java.util.ArrayList;
import java.util.List;

public class HomeEventAdapter extends
        RecyclerView.Adapter<HomeEventAdapter.EventViewHolder> {

    private final List<EventItem> eventList = new ArrayList<>();

    public static class EventItem {

        public String name;
        public String date;
        public String location;

        public EventItem(String name, String date,
                         String location) {

            this.name = name;
            this.date = date;
            this.location = location;
        }
    }

    public void setItems(List<EventItem> items) {

        eventList.clear();

        if (items != null) {
            eventList.addAll(items);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_home_event,
                        parent, false);

        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull EventViewHolder holder, int position) {

        EventItem event = eventList.get(position);

        holder.txtName.setText(event.name);
        holder.txtDate.setText(event.date);
        holder.txtLocation.setText(event.location);
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class EventViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtName;
        TextView txtDate;
        TextView txtLocation;

        public EventViewHolder(@NonNull View itemView) {

            super(itemView);

            txtName = itemView.findViewById(
                    R.id.txt_home_event_name);

            txtDate = itemView.findViewById(
                    R.id.txt_home_event_date);

            txtLocation = itemView.findViewById(
                    R.id.txt_home_event_location);
        }
    }
}