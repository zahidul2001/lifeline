package com.example.bloodbankbd;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView ivBack, ivProfileImage;
    private TextView tvName, tvMobile, tvEmail, tvBloodGroup, tvLocation, tvDonationCount;
    private MaterialButton btnEditProfile, btnLogout;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private StorageReference storageRef;
    private FirebaseUser currentUser;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();
        storageRef = FirebaseStorage.getInstance().getReference();

        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            // Not logged in, go to login
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        userId = currentUser.getUid();

        initViews();
        loadProfileData();
        setupClickListeners();
        setupBottomNavigation();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        ivProfileImage = findViewById(R.id.ivProfileImage);
        tvName = findViewById(R.id.tvName);
        tvMobile = findViewById(R.id.tvMobile);
        tvEmail = findViewById(R.id.tvEmail);
        tvBloodGroup = findViewById(R.id.tvBloodGroup);
        tvLocation = findViewById(R.id.tvLocation);
        tvDonationCount = findViewById(R.id.tvDonationCount);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadProfileData() {
        databaseRef.child("users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("fullName").getValue(String.class);
                    String mobile = snapshot.child("mobile").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String bloodGroup = snapshot.child("bloodGroup").getValue(String.class);
                    String location = snapshot.child("location").getValue(String.class);
                    Long donationCount = snapshot.child("donationCount").getValue(Long.class);

                    tvName.setText(name != null ? name : "Not set");
                    tvMobile.setText(mobile != null ? mobile : "Not set");
                    tvEmail.setText(email != null ? email : "Not set");
                    tvBloodGroup.setText(bloodGroup != null ? bloodGroup : "Not set");
                    tvLocation.setText(location != null ? location : "Not set");
                    tvDonationCount.setText((donationCount != null ? donationCount : 0) + " times");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this, "Error loading profile: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        loadProfileImage();
    }

    private void loadProfileImage() {
        storageRef.child("profile_images/" + userId).getDownloadUrl()
                .addOnSuccessListener(uri -> {
                    Glide.with(this).load(uri).circleCrop().into(ivProfileImage);
                })
                .addOnFailureListener(e -> {
                    // No image found, use default
                    ivProfileImage.setImageResource(R.drawable.ic_person);
                });
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());

        ivProfileImage.setOnClickListener(v -> openGallery());

        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        mAuth.signOut();
                        Intent intent = new Intent(ProfileActivity.this, AuthActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        builder.setView(dialogView);
        builder.setTitle("Edit Profile");

        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etMobile = dialogView.findViewById(R.id.etMobile);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etLocation = dialogView.findViewById(R.id.etLocation);
        ChipGroup chipGroupBloodGroup = dialogView.findViewById(R.id.chipGroupBloodGroup);

        etName.setText(tvName.getText().toString());
        etMobile.setText(tvMobile.getText().toString());
        etEmail.setText(tvEmail.getText().toString());
        etLocation.setText(tvLocation.getText().toString());

        final String[] selectedBloodGroup = {tvBloodGroup.getText().toString()};

        for (int i = 0; i < chipGroupBloodGroup.getChildCount(); i++) {
            View child = chipGroupBloodGroup.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (chip.getText().toString().equals(selectedBloodGroup[0])) {
                    chip.setChecked(true);
                    break;
                }
            }
        }

        chipGroupBloodGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    selectedBloodGroup[0] = chip.getText().toString();
                }
            }
        });

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = etName.getText().toString().trim();
            String newMobile = etMobile.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();
            String newLocation = etLocation.getText().toString().trim();

            if (newName.isEmpty() || newMobile.isEmpty() || newEmail.isEmpty() || newLocation.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            updateProfileInFirebase(newName, newMobile, newEmail, newLocation, selectedBloodGroup[0]);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void updateProfileInFirebase(String name, String mobile, String email, String location, String bloodGroup) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", name);
        updates.put("mobile", mobile);
        updates.put("email", email);
        updates.put("location", location);
        updates.put("bloodGroup", bloodGroup);

        databaseRef.child("users").child(userId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    // Also update donors list
                    Map<String, Object> donorUpdates = new HashMap<>();
                    donorUpdates.put("name", name);
                    donorUpdates.put("phone", mobile);
                    donorUpdates.put("bloodGroup", bloodGroup);
                    donorUpdates.put("location", location);
                    databaseRef.child("donors").child(userId).updateChildren(donorUpdates);

                    // Update UI
                    tvName.setText(name);
                    tvMobile.setText(mobile);
                    tvEmail.setText(email);
                    tvLocation.setText(location);
                    tvBloodGroup.setText(bloodGroup);

                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(Intent.createChooser(intent, "Select Profile Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            uploadProfileImage(imageUri);
        }
    }

    private void uploadProfileImage(Uri imageUri) {
        StorageReference fileRef = storageRef.child("profile_images/" + userId);

        fileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    Toast.makeText(this, "Profile picture uploaded!", Toast.LENGTH_SHORT).show();
                    loadProfileImage();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setupBottomNavigation() {
        LinearLayout navHome = findViewById(R.id.nav_home);
        LinearLayout navDonors = findViewById(R.id.nav_donors);
        LinearLayout navUrgent = findViewById(R.id.nav_urgent);
        LinearLayout navPharma = findViewById(R.id.nav_pharma);
        LinearLayout navChat = findViewById(R.id.nav_chat);

        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, HomeActivity.class));
                finish();
            });
        }
        if (navDonors != null) {
            navDonors.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, DonorsActivity.class));
                finish();
            });
        }
        if (navUrgent != null) {
            navUrgent.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, UrgentActivity.class));
                finish();
            });
        }
        if (navPharma != null) {
            navPharma.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, PharmaActivity.class));
                finish();
            });
        }
        if (navChat != null) {
            navChat.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, ChatActivity.class));
            });
        }
    }
}