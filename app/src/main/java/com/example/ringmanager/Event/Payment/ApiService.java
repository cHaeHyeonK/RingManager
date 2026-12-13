package com.example.ringmanager.Event.Payment;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {

    //POST - > POST 방식으로 요청 (서버에 요청할 주소까지)
    //Body 요청 본문에 데이터 담음
    @POST("/payment/ready")
    Call<KakaoReadyResponseDTO> readyPayment(@Body PaymentRequestDTO request);

    @POST("test")
    Call<PaymentResponseDTO> testServer(@Body PaymentRequestDTO request);


}
