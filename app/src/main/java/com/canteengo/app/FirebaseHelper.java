
package com.canteengo.app;

import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;

public class FirebaseHelper {

    private static final String DATABASE_URL =
            "https://canteengo-301sti-default-rtdb.asia-southeast1.firebasedatabase.app/";

    public static DatabaseReference getDatabaseReference() {
        return FirebaseDatabase
                .getInstance(DATABASE_URL)
                .getReference();
    }

    public static DatabaseReference getUsersReference() {
        return getDatabaseReference().child("users");
    }

    public static DatabaseReference getSchoolsReference() {
        return getDatabaseReference().child("schools");
    }

    public static DatabaseReference getMenuReference() {
        return getDatabaseReference().child("menu");
    }

    public static DatabaseReference getOrdersReference() {
        return getDatabaseReference().child("orders");
    }

    public static DatabaseReference getTransactionsReference() {
        return getDatabaseReference().child("transactions");
    }
}
