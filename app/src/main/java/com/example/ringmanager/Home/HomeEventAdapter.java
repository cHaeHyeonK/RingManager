package com.example.ringmanager.Home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.ringmanager.R;
import java.util.ArrayList;
import java.util.List;

public class HomeEventAdapter extends RecyclerView.Adapter<HomeEventAdapter.Holder> {
    public static class Event {
        public final String name, date, location, brand, image, dday, sortDate;
        public Event(String name, String date, String location, String brand, String image, String dday, String sortDate) {
            this.name = name; this.date = date; this.location = location;
            this.brand = brand; this.image = image; this.dday = dday; this.sortDate = sortDate;
        }
    }
    private final List<Event> events = new ArrayList<>();
    private final Runnable onClick;
    public HomeEventAdapter(Runnable onClick) { this.onClick = onClick; }
    public void setEvents(List<Event> values) {
        events.clear(); events.addAll(values); notifyDataSetChanged();
    }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_event, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder h, int position) {
        Event e = events.get(position);
        h.name.setText(e.name); h.date.setText(e.date); h.location.setText(e.location);
        h.brand.setText(e.brand + "  " + e.dday);
        Glide.with(h.image).load(e.image).placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery).into(h.image);
        h.itemView.setOnClickListener(v -> onClick.run());
    }
    @Override public int getItemCount() { return events.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        final TextView name, date, location, brand;
        final ImageView image;
        Holder(View v) {
            super(v);
            name = v.findViewById(R.id.txt_home_event_name);
            date = v.findViewById(R.id.txt_home_event_date);
            location = v.findViewById(R.id.txt_home_event_location);
            brand = v.findViewById(R.id.txt_home_event_brand);
            image = v.findViewById(R.id.img_home_event);
        }
    }
}
