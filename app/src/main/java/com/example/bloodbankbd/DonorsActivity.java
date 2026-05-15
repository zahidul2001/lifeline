package com.example.bloodbankbd;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class DonorsActivity extends AppCompatActivity {

    private RecyclerView rvDonors;
    private DonorListAdapter adapter;
    private List<Donor> allDonors;
    private List<Donor> filteredDonors;
    private ChipGroup chipGroupBloodGroup;
    private EditText etSearchLocation;
    private TextView tvDonorCount;
    private String currentBloodGroupFilter = "All";
    private String currentLocationFilter = "";

    private DatabaseReference databaseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donors);

        TextView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        rvDonors = findViewById(R.id.rvDonors);
        chipGroupBloodGroup = findViewById(R.id.chipGroupBloodGroup);
        etSearchLocation = findViewById(R.id.etSearchLocation);
        tvDonorCount = findViewById(R.id.tvDonorCount);

        // Initialize Firebase
        databaseRef = FirebaseDatabase.getInstance().getReference();

        allDonors = new ArrayList<>();
        filteredDonors = new ArrayList<>();

        adapter = new DonorListAdapter(filteredDonors);
        rvDonors.setLayoutManager(new LinearLayoutManager(this));
        rvDonors.setAdapter(adapter);

        setupBloodGroupFilter();
        setupLocationSearch();
        loadDonorsFromFirebase();

        String filterBloodGroup = getIntent().getStringExtra("filter_blood_group");
        if (filterBloodGroup != null && !filterBloodGroup.isEmpty()) {
            applyBloodGroupFilter(filterBloodGroup);
        }

        setupBottomNavigation();
    }

    private void loadDonorsFromFirebase() {
        databaseRef.child("donors").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allDonors.clear();
                for (DataSnapshot donorSnapshot : snapshot.getChildren()) {
                    String name = donorSnapshot.child("name").getValue(String.class);
                    String phone = donorSnapshot.child("phone").getValue(String.class);
                    String bloodGroup = donorSnapshot.child("bloodGroup").getValue(String.class);
                    String location = donorSnapshot.child("location").getValue(String.class);
                    Long livesSaved = donorSnapshot.child("livesSaved").getValue(Long.class);
                    String status = donorSnapshot.child("status").getValue(String.class);
                    Boolean isVerified = donorSnapshot.child("isVerified").getValue(Boolean.class);

                    Donor donor = new Donor(
                            name != null ? name : "Unknown",
                            phone != null ? phone : "N/A",
                            bloodGroup != null ? bloodGroup : "Unknown",
                            location != null ? location : "Unknown",
                            livesSaved != null ? livesSaved.intValue() : 0,
                            status != null ? status : "Ready to Donate",
                            isVerified != null ? isVerified : true
                    );
                    allDonors.add(donor);
                }
                applyFilters();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DonorsActivity.this, "Error loading donors: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBloodGroupFilter() {
        chipGroupBloodGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                currentBloodGroupFilter = "All";
                applyFilters();
            } else {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    currentBloodGroupFilter = chip.getText().toString();
                    applyFilters();
                }
            }
        });
    }

    private void setupLocationSearch() {
        etSearchLocation.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentLocationFilter = s.toString().trim();
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void applyBloodGroupFilter(String bloodGroup) {
        currentBloodGroupFilter = bloodGroup;
        for (int i = 0; i < chipGroupBloodGroup.getChildCount(); i++) {
            View child = chipGroupBloodGroup.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (chip.getText().toString().equals(bloodGroup)) {
                    chip.setChecked(true);
                    break;
                }
            }
        }
        applyFilters();
    }

    private void applyFilters() {
        filteredDonors.clear();

        for (Donor donor : allDonors) {
            boolean matchesBloodGroup = currentBloodGroupFilter.equals("All") ||
                    donor.bloodGroup.equals(currentBloodGroupFilter);
            boolean matchesLocation = currentLocationFilter.isEmpty() ||
                    donor.location.toLowerCase().contains(currentLocationFilter.toLowerCase());

            if (matchesBloodGroup && matchesLocation) {
                filteredDonors.add(donor);
            }
        }

        adapter.notifyDataSetChanged();
        tvDonorCount.setText(filteredDonors.size() + " donors");

        if (filteredDonors.isEmpty()) {
            Toast.makeText(this, "No donors found matching criteria", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNavigation() {
        View navHome = findViewById(R.id.nav_home);
        View navDonors = findViewById(R.id.nav_donors);
        View navUrgent = findViewById(R.id.nav_urgent);
        View navPharma = findViewById(R.id.nav_pharma);
        View navChat = findViewById(R.id.nav_chat);

        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                startActivity(new Intent(DonorsActivity.this, HomeActivity.class));
                finish();
            });
        }
        if (navDonors != null) {
            navDonors.setOnClickListener(v -> Toast.makeText(this, "Already on Donors page", Toast.LENGTH_SHORT).show());
        }
        if (navUrgent != null) {
            navUrgent.setOnClickListener(v -> {
                startActivity(new Intent(DonorsActivity.this, UrgentActivity.class));
                finish();
            });
        }
        if (navPharma != null) {
            navPharma.setOnClickListener(v -> {
                startActivity(new Intent(DonorsActivity.this, PharmaActivity.class));
                finish();
            });
        }
        if (navChat != null) {
            navChat.setOnClickListener(v -> {
                startActivity(new Intent(DonorsActivity.this, ChatActivity.class));
            });
        }
    }

    // Donor Model
    static class Donor {
        String name, phone, bloodGroup, location, status;
        int livesSaved;
        boolean isVerified;
        Donor(String name, String phone, String bloodGroup, String location, int livesSaved, String status, boolean isVerified) {
            this.name = name; this.phone = phone; this.bloodGroup = bloodGroup;
            this.location = location; this.livesSaved = livesSaved; this.status = status; this.isVerified = isVerified;
        }
    }

    // Donor Adapter
    class DonorListAdapter extends RecyclerView.Adapter<DonorListAdapter.ViewHolder> {
        private List<Donor> donors;
        DonorListAdapter(List<Donor> donors) { this.donors = donors; }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.item_donor_list, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Donor donor = donors.get(position);
            holder.tvName.setText(donor.name);
            holder.tvPhone.setText(donor.phone);
            holder.tvBloodGroup.setText(donor.bloodGroup);
            holder.tvLocation.setText("📍 " + donor.location);
            holder.tvLivesSaved.setText(donor.livesSaved + " LIVES SAVED");
            holder.tvStatus.setText(donor.status);

            if (donor.status.contains("Ready")) {
                holder.tvStatus.setTextColor(getColor(R.color.success));
            } else {
                holder.tvStatus.setTextColor(getColor(R.color.accent));
            }

            holder.btnCall.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + donor.phone));
                startActivity(intent);
            });

            holder.btnSms.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("sms:" + donor.phone));
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return donors.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvPhone, tvBloodGroup, tvLocation, tvLivesSaved, tvStatus;
            MaterialButton btnCall, btnSms;
            ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvDonorName);
                tvPhone = itemView.findViewById(R.id.tvPhone);
                tvBloodGroup = itemView.findViewById(R.id.tvBloodGroup);
                tvLocation = itemView.findViewById(R.id.tvLocation);
                tvLivesSaved = itemView.findViewById(R.id.tvLivesSaved);
                tvStatus = itemView.findViewById(R.id.tvStatus);
                btnCall = itemView.findViewById(R.id.btnCall);
                btnSms = itemView.findViewById(R.id.btnSms);
            }
        }
    }
}