package com.example.bloodbankbd;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;
import androidx.annotation.NonNull;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

public class FirebaseAuthManager {

    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private Activity activity;

    public FirebaseAuthManager(Activity activity) {
        this.activity = activity;
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();
    }

    // Check if user is already logged in
    public boolean isUserLoggedIn() {
        return mAuth.getCurrentUser() != null;
    }

    // Get current user
    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }

    // Register new user with email and password
    public void registerUser(String email, String password, String fullName, String mobile, String bloodGroup, String location) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(activity, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Registration success
                            FirebaseUser user = mAuth.getCurrentUser();
                            String userId = user.getUid();

                            // Save user data to Realtime Database
                            saveUserToDatabase(userId, email, fullName, mobile, bloodGroup, location);

                            Toast.makeText(activity, "Account created successfully!", Toast.LENGTH_SHORT).show();

                            // Navigate to HomeActivity
                            Intent intent = new Intent(activity, HomeActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            activity.startActivity(intent);
                            activity.finish();

                        } else {
                            // Registration failed
                            Toast.makeText(activity, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    // Save user data to Realtime Database
    private void saveUserToDatabase(String userId, String email, String fullName, String mobile, String bloodGroup, String location) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("userId", userId);
        userData.put("email", email);
        userData.put("fullName", fullName);
        userData.put("mobile", mobile);
        userData.put("bloodGroup", bloodGroup);
        userData.put("location", location);
        userData.put("donationCount", 0);
        userData.put("isDonor", true);
        userData.put("registrationDate", System.currentTimeMillis());

        databaseRef.child("users").child(userId).setValue(userData);

        // Also add to donors list
        addToDonorsList(userId, fullName, mobile, bloodGroup, location);
    }

    // Add user to donors list
    private void addToDonorsList(String userId, String name, String phone, String bloodGroup, String location) {
        Map<String, Object> donorData = new HashMap<>();
        donorData.put("donorId", userId);
        donorData.put("name", name);
        donorData.put("phone", phone);
        donorData.put("bloodGroup", bloodGroup);
        donorData.put("location", location);
        donorData.put("livesSaved", 0);
        donorData.put("status", "Ready to Donate");
        donorData.put("isVerified", true);
        donorData.put("registrationDate", System.currentTimeMillis());

        databaseRef.child("donors").child(userId).setValue(donorData);
    }

    // Login user
    public void loginUser(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(activity, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(activity, "Login successful! Welcome to LifeLine", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(activity, HomeActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            activity.startActivity(intent);
                            activity.finish();

                        } else {
                            Toast.makeText(activity, "Login failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    // Logout user
    public void logoutUser() {
        mAuth.signOut();
        Toast.makeText(activity, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(activity, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}