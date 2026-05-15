package com.example.bloodbankbd;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_new);

        try {
            // Profile Button
            ImageView btnProfile = findViewById(R.id.btnProfile);
            if (btnProfile != null) {
                btnProfile.setOnClickListener(v -> {
                    Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
                    startActivity(intent);
                });
            }

            // Ribbon Donors Button
            LinearLayout ribbonDonorsButton = findViewById(R.id.ribbonDonorsButton);
            if (ribbonDonorsButton != null) {
                ribbonDonorsButton.setOnClickListener(v -> {
                    Intent intent = new Intent(HomeActivity.this, DonorsActivity.class);
                    startActivity(intent);
                });
            }

            // Setup Blood Group Buttons
            setupBloodGroupButtons();

            // Setup Bottom Navigation
            setupBottomNavigation();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupBloodGroupButtons() {
        MaterialButton btnAPos = findViewById(R.id.btnAPos);
        MaterialButton btnANeg = findViewById(R.id.btnANeg);
        MaterialButton btnBPos = findViewById(R.id.btnBPos);
        MaterialButton btnBNeg = findViewById(R.id.btnBNeg);
        MaterialButton btnOPos = findViewById(R.id.btnOPos);
        MaterialButton btnONeg = findViewById(R.id.btnONeg);
        MaterialButton btnABPos = findViewById(R.id.btnABPos);
        MaterialButton btnABNeg = findViewById(R.id.btnABNeg);

        View.OnClickListener bloodGroupListener = v -> {
            MaterialButton button = (MaterialButton) v;
            String bloodGroup = button.getText().toString();

            Intent intent = new Intent(HomeActivity.this, DonorsActivity.class);
            intent.putExtra("filter_blood_group", bloodGroup);
            startActivity(intent);
        };

        if (btnAPos != null) btnAPos.setOnClickListener(bloodGroupListener);
        if (btnANeg != null) btnANeg.setOnClickListener(bloodGroupListener);
        if (btnBPos != null) btnBPos.setOnClickListener(bloodGroupListener);
        if (btnBNeg != null) btnBNeg.setOnClickListener(bloodGroupListener);
        if (btnOPos != null) btnOPos.setOnClickListener(bloodGroupListener);
        if (btnONeg != null) btnONeg.setOnClickListener(bloodGroupListener);
        if (btnABPos != null) btnABPos.setOnClickListener(bloodGroupListener);
        if (btnABNeg != null) btnABNeg.setOnClickListener(bloodGroupListener);
    }

    private void setupBottomNavigation() {
        View navHome = findViewById(R.id.nav_home);
        View navDonors = findViewById(R.id.nav_donors);
        View navUrgent = findViewById(R.id.nav_urgent);
        View navPharma = findViewById(R.id.nav_pharma);
        View navChat = findViewById(R.id.nav_chat);

        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                Toast.makeText(this, "Home", Toast.LENGTH_SHORT).show();
                highlightNavItem(v);
            });
        }

        if (navDonors != null) {
            navDonors.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, DonorsActivity.class);
                startActivity(intent);
                highlightNavItem(v);
            });
        }

        if (navUrgent != null) {
            navUrgent.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, UrgentActivity.class);
                startActivity(intent);
                highlightNavItem(v);
            });
        }

        if (navPharma != null) {
            navPharma.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, PharmaActivity.class);
                startActivity(intent);
                highlightNavItem(v);
            });
        }

        // ✅ Chat Button Fixed - Opens ChatActivity
        if (navChat != null) {
            navChat.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
                startActivity(intent);
                highlightNavItem(v);
            });
        }

        if (navHome != null) highlightNavItem(navHome);
    }

    private void highlightNavItem(View selectedItem) {
        View[] navItems = {
                findViewById(R.id.nav_home), findViewById(R.id.nav_donors),
                findViewById(R.id.nav_urgent), findViewById(R.id.nav_pharma), findViewById(R.id.nav_chat)
        };

        for (View navItem : navItems) {
            if (navItem != null && navItem instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) navItem;
                if (group.getChildCount() > 1 && group.getChildAt(1) instanceof TextView) {
                    ((TextView) group.getChildAt(1)).setTextColor(getColor(R.color.textSecondary));
                }
            }
        }

        if (selectedItem != null && selectedItem instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) selectedItem;
            if (group.getChildCount() > 1 && group.getChildAt(1) instanceof TextView) {
                ((TextView) group.getChildAt(1)).setTextColor(getColor(R.color.primaryColor));
            }
        }
    }
}