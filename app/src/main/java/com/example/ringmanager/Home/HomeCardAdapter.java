package com.example.ringmanager.Home;

import android.content.Intent;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.*;

public class HomeCardAdapter extends RecyclerView.Adapter<HomeCardAdapter.Holder> {
    public static class Item {
        public final String title, secondary, extra, image, url;
        public Item(String title, String secondary, String extra, String image, String url) {
            this.title=title; this.secondary=secondary; this.extra=extra; this.image=image; this.url=url;
        }
    }
    private final List<Item> items = new ArrayList<>();
    private final int layout, titleId, secondaryId, extraId, imageId;
    public HomeCardAdapter(int layout, int titleId, int secondaryId, int extraId, int imageId) {
        this.layout=layout; this.titleId=titleId; this.secondaryId=secondaryId; this.extraId=extraId; this.imageId=imageId;
    }
    public void setItems(List<Item> values) { items.clear(); if(values!=null) items.addAll(values); notifyDataSetChanged(); }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent,int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(layout,parent,false));
    }
    private void text(View v,int id,String value) { if(id!=0) { TextView t=v.findViewById(id); if(t!=null)t.setText(value); } }
    @Override public void onBindViewHolder(@NonNull Holder holder,int position) {
        Item item=items.get(position); View v=holder.itemView;

        text(v,titleId,item.title); text(v,secondaryId,item.secondary); text(v,extraId,item.extra);

        if(imageId!=0) { ImageView img=v.findViewById(imageId); if(img!=null) Glide.with(img).load(item.image).placeholder(android.R.drawable.ic_menu_gallery).error(android.R.drawable.ic_menu_gallery).into(img); }

        v.setOnClickListener(null);

        if(item.url!=null && (item.url.startsWith("https://") || item.url.startsWith("http://"))) v.setOnClickListener(w -> { try {
            w.getContext().startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(item.url)));
        } catch(android.content.ActivityNotFoundException e) { Toast.makeText(w.getContext(),"기사를 열 수 없습니다",Toast.LENGTH_SHORT).show(); } });
    }
    @Override public int getItemCount(){return items.size();}
    public static class Holder extends RecyclerView.ViewHolder { public Holder(@NonNull View view){super(view);} }
}
