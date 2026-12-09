package com.example.ringmanager.Event;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ringmanager.R;

public class SelectSeatActivity extends AppCompatActivity {


    ToggleButton seatBtn1, seatBtn2, seatBtn3;
    Button selectBtn, cancelBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_select_seat);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        seatBtn1 = findViewById(R.id.seatBtn1);
        seatBtn2 = findViewById(R.id.seatBtn2);
        seatBtn3 = findViewById(R.id.seatBtn3);

        selectBtn = findViewById(R.id.selectBtn);
        cancelBtn = findViewById(R.id.cancelBtn);

        seatBtn1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
                if(isChecked) {
                    seatBtn2.setEnabled(false);
                    seatBtn3.setEnabled(false);
                } else {
                    cancelSeatSelect();
                }
            }
        });

        seatBtn2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
                if(isChecked) {
                    seatBtn1.setEnabled(false);
                    seatBtn3.setEnabled(false);
                } else {
                    cancelSeatSelect();
                }
            }
        });

        seatBtn3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
                if(isChecked) {
                    seatBtn1.setEnabled(false);
                    seatBtn2.setEnabled(false);
                } else {
                    cancelSeatSelect();
                }
            }
        });

        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            //갱신이 안 됨ㅜㅜ
            public void onClick(View v) {
                cancelSeatSelect();
            }
        });

        selectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getApplicationContext(), "보내기", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void cancelSeatSelect() {
        seatBtn1.setEnabled(true);
        seatBtn2.setEnabled(true);
        seatBtn3.setEnabled(true);
    }
}