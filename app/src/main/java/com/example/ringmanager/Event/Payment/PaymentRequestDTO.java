package com.example.ringmanager.Event.Payment;

import com.google.gson.annotations.SerializedName;

//retrofit2로 통신할 때 각각의 데이터가 아니라, 하나의 객체로 보내는 용도
public class PaymentRequestDTO {
    //상품명
    @SerializedName("item_name")
    String itemName;
    //상품 수량
    int quantity;
    //상품 총액
    @SerializedName("total_amount")
    int totalAmount;
    //상품 비과세 금액
    @SerializedName("tax_free_amount")
    int taxFreeAmount;

    public PaymentRequestDTO(String itemName, int quantity, int totalAmount, int taxFreeAmount) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.taxFreeAmount = taxFreeAmount;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public int getTaxFreeAmount() {
        return taxFreeAmount;
    }
}
