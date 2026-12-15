package com.example.ringmanager.Event;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.media.metrics.Event;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.R;
import com.naver.maps.geometry.LatLng;
import com.naver.maps.map.CameraUpdate;
import com.naver.maps.map.MapFragment;
import com.naver.maps.map.MapView;
import com.naver.maps.map.NaverMap;
import com.naver.maps.map.OnMapReadyCallback;
import com.naver.maps.map.overlay.Marker;

import java.util.ArrayList;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    //    저장 객체 : ViewHolder -> adapter의 inner class로 들어감
    //    리스트 표시 요소 : Adapter (필수 오버라이딩 메서드 : getItemCount, onCreateViewHolder, onBindViewHolder)
    //    레이아웃 : LayoutManager (수평, 수직)

    private ArrayList<EventListItem> eventList;

    private MapView mapView;
    private NaverMap naverMap;
    private Context context;


    public EventAdapter(ArrayList<EventListItem> eventList) {
        this.eventList = eventList;
    }

    public EventAdapter(ArrayList<EventListItem> eventList, Context context) {
        this.eventList = eventList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new ViewHolder(view, context);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        //position에 맞는 데이터 채우기
        holder.onBind(eventList.get(position), position);

        //팝업 정의
        Dialog dialog = new Dialog(holder.itemView.getContext());
        dialog.setContentView(R.layout.item_event_map);

        //팝업 내부 요소들
        TextView showName = dialog.findViewById(R.id.showName);
        TextView eventDate = dialog.findViewById(R.id.eventDate);
        TextView eventLocation = dialog.findViewById(R.id.eventLocation);
        Button bookBtn = dialog.findViewById(R.id.bookBtn);

        //이후 팝업 열기
        holder.itemView.setOnClickListener(new View.OnClickListener() {

            int currentPosition = holder.getAdapterPosition();
            @Override
            public void onClick(View v) {

                //기본 지도 세팅
                mapView = dialog.findViewById(R.id.mapView);
                mapView.onCreate(null);
                mapView.onStart();
                mapView.onResume();

                EventListItem item = eventList.get(currentPosition);

                showName.setText(item.getShowName());
                eventDate.setText(item.getDate() + " " + item.getTime());
                eventLocation.setText(item.getLocation());

                //팝업 띄우기
                dialog.show();

                mapView.getMapAsync(new OnMapReadyCallback() {
                    @Override
                    public void onMapReady(@NonNull NaverMap naverMap) {
                        EventAdapter.this.naverMap = naverMap;
                        double latitude = item.getLatitude();
                        double longitude = item.getLongitude();

                        onLocation(latitude, longitude);
                    }
                });

            }
        });

        bookBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //팝업 닫고
                dialog.dismiss();

                Activity activity = getActivity(v.getContext());

                Intent intent = new Intent(activity, SelectSeatActivity.class);
                activity.startActivity(intent);

                activity.finish();
            }
        });
    }

    private Activity getActivity(Context context) {

        while (context instanceof ContextWrapper) {

            if (context instanceof Activity) {
                return (Activity) context;
            }

            context = ((ContextWrapper) context).getBaseContext();
        }

        return null;
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    //View를 보관해서 findViewById 참조 줄임
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView event_image;
        TextView brand, eventDateCount, showName, eventDate, eventLocation;

        Context context;

        ArrayList<String> eventListName = setEventName();
        public ViewHolder(@NonNull View itemView, Context context) {
            super(itemView);

            event_image = itemView.findViewById(R.id.event_image);
            brand = itemView.findViewById(R.id.brand);
            eventDateCount = itemView.findViewById(R.id.eventDateCount);
            showName = itemView.findViewById(R.id.showName);
            eventDate = itemView.findViewById(R.id.eventDate);
            eventLocation = itemView.findViewById(R.id.eventLocation);

            this.context = context;
        }

        void onBind(EventListItem item, int position) {

            int i = position % eventListName.size();
            int id = 0; //리소스

            id = context.getResources().getIdentifier(eventListName.get(i), "drawable", context.getOpPackageName());
            i++;

            

            event_image.setImageResource(id);
            brand.setText(item.getBrand());
            eventDateCount.setText(item.getDate()); //이후 수정
            showName.setText(item.getShowName());
            eventDate.setText(item.getDate());
            eventLocation.setText(item.getLocation());

            if (item.getBrand() == null) {
                brand.setText("Live Event");
            }
        }

        public ArrayList<String> setEventName() {
            ArrayList<String> eventListName = new ArrayList<>();
            eventListName.add("e001");
            eventListName.add("e002");
            eventListName.add("e003");
            eventListName.add("e004");
            eventListName.add("e005");
            eventListName.add("e006");
            eventListName.add("e007");
            eventListName.add("e005");
            eventListName.add("e009");
            eventListName.add("e005");
            eventListName.add("e005");
            eventListName.add("e009");
            eventListName.add("e007");
            eventListName.add("e005");
            eventListName.add("e005");

            return eventListName;
        }
    }

    //위치 이동 함수
    public void onLocation(double latitude, double longitude) {
        LatLng coord = new LatLng(latitude, longitude);

        CameraUpdate cameraUpdate = CameraUpdate.scrollTo(coord);
        naverMap.moveCamera(cameraUpdate);

        Marker marker = new Marker();
        marker.setPosition(coord);
        marker.setCaptionText("경기장");
        marker.setMap(naverMap);
    }
}
