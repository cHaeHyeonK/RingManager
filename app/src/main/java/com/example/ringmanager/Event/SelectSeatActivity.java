package com.example.ringmanager.Event;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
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

import com.example.ringmanager.Event.Payment.ApiService;
import com.example.ringmanager.Event.Payment.KakaoReadyResponseDTO;
import com.example.ringmanager.Event.Payment.PaySuccessActivity;
import com.example.ringmanager.Event.Payment.PaymentRequestDTO;
import com.example.ringmanager.Event.Payment.PaymentResponseDTO;
import com.example.ringmanager.Event.Payment.RetrofitClient;
import com.example.ringmanager.R;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SelectSeatActivity extends AppCompatActivity {


    ToggleButton seatBtn1, seatBtn2, seatBtn3;
    Button selectBtn, cancelBtn;

    private ApiService apiService;

    SharedPreferences prefs;

    boolean isPaymentWindowOpened = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_select_seat);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.seat_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("payment", MODE_PRIVATE);
        prefs.edit().putBoolean("payment", false).apply();

        //apiService의 객체 생성해줌 (readyPayment 구현할 필요 x)
        apiService = RetrofitClient.getRetrofit().create(ApiService.class);

        seatBtn1 = findViewById(R.id.seatBtn1);
        seatBtn2 = findViewById(R.id.seatBtn2);
        seatBtn3 = findViewById(R.id.seatBtn3);

        selectBtn = findViewById(R.id.selectBtn);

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


        selectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getApplicationContext(), "보내기", Toast.LENGTH_SHORT).show();
                requestPayment();
            }
        });
    }

    public void cancelSeatSelect() {
        seatBtn1.setEnabled(true);
        seatBtn2.setEnabled(true);
        seatBtn3.setEnabled(true);
    }

    private void requestPayment() {
        PaymentRequestDTO request = new PaymentRequestDTO(
                "좌석1",
                2,
                20000,
                0
        );

        Call<KakaoReadyResponseDTO> call = apiService.readyPayment(request);

        //비동기 통신 (서버 응답 기다리는 동안 화면 안 멈춤)
        call.enqueue(new Callback<KakaoReadyResponseDTO>() {
            @Override
            public void onResponse(Call<KakaoReadyResponseDTO> call, Response<KakaoReadyResponseDTO> response) {
                if(response.isSuccessful()) {
                    Log.d("PAYMENT", "서버 응답 성공!");
                    String url = response.body().getNext_redirect_app_url();

                    isPaymentWindowOpened = true;
                    Log.d("PAYMENT", "결제창 실행");

                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                }

                else {
                    Log.e("PAYMENT", "서버 응답 실패");

                    try {
                        Log.e("PAYMENT", response.errorBody().string());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }


            }

            @Override
            public void onFailure(Call<KakaoReadyResponseDTO> call, Throwable throwable) {
                Log.e("PAYMENT", "통신오류 : " + throwable.getMessage());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (isPaymentWindowOpened) {
            Log.d("PAYMENT", String.valueOf(isPaymentWindowOpened));
            isPaymentWindowOpened = false;

            Intent intent = new Intent(
                    SelectSeatActivity.this,
                    PaySuccessActivity.class
            );

            startActivity(intent);
            finish();
        }
    }
}