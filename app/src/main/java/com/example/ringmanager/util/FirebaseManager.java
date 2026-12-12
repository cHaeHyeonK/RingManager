package com.example.ringmanager.util;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;

public class FirebaseManager {

    private static final String DB_URL =
            "https://ringmanager-default-rtdb.asia-southeast1.firebasedatabase.app";

    private static final FirebaseDatabase database =
            FirebaseDatabase.getInstance(DB_URL);

    public static FirebaseAuth getAuth(){
        return FirebaseAuth.getInstance();
    }
    public static FirebaseDatabase getDatabase(){
        return database;
    }
    public static DatabaseReference getUsers(){
        return database.getReference("users");
    }
    public static DatabaseReference getComments(String newId){
        return database.getReference("comments").child(newId);
    }


}