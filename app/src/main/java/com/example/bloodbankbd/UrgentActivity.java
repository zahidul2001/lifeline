package com.example.bloodbankbd;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UrgentActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private RecyclerView urgentRequestsRecyclerView;
    private UrgentRequestAdapter adapter;
    private List<UrgentRequest> requestList;
    private View emptyStateView;
    private TabLayout tabLayout;
    private LinearLayout sosContainer, ambulanceContainer, addRequestContainer;
    private MaterialButton btnAddRequest;
    private TextView tvRequestCount, tvLocationStatus;
    private MaterialCardView cardAmbulance, cardHospital, cardBloodCenter, cardEmergencyContact;
    private MaterialButton btnRefreshLocation;
    private RecyclerView rvNearbyServices, rvAmbulanceList;

    private FusedLocationProviderClient fusedLocationClient;
    private String currentLocation = "Sylhet, Bangladesh";
    private String currentAddress = "Getting location...";
    private List<NearbyService> nearbyServices;
    private List<AmbulanceService> ambulanceServices;

    private SharedPreferences requestPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_urgent);

        try {
            requestPrefs = getSharedPreferences("BloodRequests", MODE_PRIVATE);
            initViews();
            setupTabLayout();
            loadSavedRequests();
            setupLocationServices();
            setupSOSButtons();
            setupAmbulanceList();
            setupAddRequestButton();
            setupBottomNavigation();
            updateEmptyState();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tabLayout = findViewById(R.id.tabLayout);
        sosContainer = findViewById(R.id.sosContainer);
        ambulanceContainer = findViewById(R.id.ambulanceContainer);
        addRequestContainer = findViewById(R.id.addRequestContainer);

        urgentRequestsRecyclerView = findViewById(R.id.urgentRequestsRecyclerView);
        emptyStateView = findViewById(R.id.emptyStateView);
        tvRequestCount = findViewById(R.id.tvRequestCount);
        btnAddRequest = findViewById(R.id.btnAddRequest);

        tvLocationStatus = findViewById(R.id.tvLocationStatus);
        btnRefreshLocation = findViewById(R.id.btnRefreshLocation);
        cardAmbulance = findViewById(R.id.cardAmbulance);
        cardHospital = findViewById(R.id.cardHospital);
        cardBloodCenter = findViewById(R.id.cardBloodCenter);
        cardEmergencyContact = findViewById(R.id.cardEmergencyContact);
        rvNearbyServices = findViewById(R.id.rvNearbyServices);
        rvAmbulanceList = findViewById(R.id.rvAmbulanceList);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        nearbyServices = new ArrayList<>();
        ambulanceServices = new ArrayList<>();
        requestList = new ArrayList<>();
    }

    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                sosContainer.setVisibility(View.GONE);
                ambulanceContainer.setVisibility(View.GONE);
                addRequestContainer.setVisibility(View.GONE);

                if (tab.getPosition() == 0) {
                    addRequestContainer.setVisibility(View.VISIBLE);
                    loadSavedRequests();
                } else if (tab.getPosition() == 1) {
                    sosContainer.setVisibility(View.VISIBLE);
                    loadNearbyServices();
                } else {
                    ambulanceContainer.setVisibility(View.VISIBLE);
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupLocationServices() {
        btnRefreshLocation.setOnClickListener(v -> checkLocationPermissionAndGetLocation());
        checkLocationPermissionAndGetLocation();
    }

    private void checkLocationPermissionAndGetLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        tvLocationStatus.setText("Getting location...");

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            getAddressFromLocation(location);
                        } else {
                            tvLocationStatus.setText("📍 Location unavailable");
                            currentLocation = "Sylhet, Bangladesh";
                            loadNearbyServices();
                        }
                    }
                });
    }

    private void getAddressFromLocation(Location location) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                String city = addresses.get(0).getLocality();
                String area = addresses.get(0).getSubLocality();

                if (city != null) {
                    currentLocation = city + ", Bangladesh";
                    currentAddress = area != null ? area + ", " + city : city;
                    tvLocationStatus.setText("📍 " + currentAddress);
                } else {
                    currentLocation = "Sylhet, Bangladesh";
                    tvLocationStatus.setText("📍 Sylhet, Bangladesh");
                }
            } else {
                currentLocation = "Sylhet, Bangladesh";
                tvLocationStatus.setText("📍 Sylhet, Bangladesh");
            }
            loadNearbyServices();
        } catch (IOException e) {
            e.printStackTrace();
            currentLocation = "Sylhet, Bangladesh";
            tvLocationStatus.setText("📍 Sylhet, Bangladesh");
            loadNearbyServices();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                tvLocationStatus.setText("📍 Location permission denied");
                currentLocation = "Sylhet, Bangladesh";
                loadNearbyServices();
            }
        }
    }

    private void loadNearbyServices() {
        nearbyServices.clear();

        if (currentLocation.contains("Sylhet")) {
            nearbyServices.add(new NearbyService("🏥 Mount Adora Hospital", "Sylhet", "01712345678", 1.2));
            nearbyServices.add(new NearbyService("🏥 Shahjalal Hospital", "Sylhet", "01812345678", 2.5));
            nearbyServices.add(new NearbyService("🩸 Sylhet Blood Center", "Sylhet", "01912345678", 1.8));
            nearbyServices.add(new NearbyService("🚑 Red Crescent", "Sylhet", "01777777777", 3.0));
        } else if (currentLocation.contains("Dhaka")) {
            nearbyServices.add(new NearbyService("🏥 Square Hospital", "Dhaka", "01712345678", 1.5));
            nearbyServices.add(new NearbyService("🏥 Apollo Hospital", "Dhaka", "01812345678", 3.2));
            nearbyServices.add(new NearbyService("🩸 Blood Bank BD", "Dhaka", "01912345678", 2.0));
        } else {
            nearbyServices.add(new NearbyService("🏥 Central Hospital", "Sylhet", "01712345678", 1.5));
            nearbyServices.add(new NearbyService("🩸 Blood Bank", "Sylhet", "01812345678", 2.0));
        }

        setupNearbyServicesRecycler();
    }

    private void setupNearbyServicesRecycler() {
        NearbyServiceAdapter serviceAdapter = new NearbyServiceAdapter(nearbyServices);
        rvNearbyServices.setLayoutManager(new LinearLayoutManager(this));
        rvNearbyServices.setAdapter(serviceAdapter);
    }

    private void setupSOSButtons() {
        cardAmbulance.setOnClickListener(v -> showAmbulanceDialog());
        cardHospital.setOnClickListener(v -> callNumber("999"));
        cardBloodCenter.setOnClickListener(v -> callNumber("01712345678"));
        cardEmergencyContact.setOnClickListener(v -> showEmergencyContactsDialog());
    }

    private void setupAmbulanceList() {
        ambulanceServices.add(new AmbulanceService("🚑 Central Ambulance (24/7)", "999", true));
        ambulanceServices.add(new AmbulanceService("🚑 Red Crescent Ambulance", "01777777777", true));
        ambulanceServices.add(new AmbulanceService("🚑 Mount Adora Hospital", "01712345678", true));
        ambulanceServices.add(new AmbulanceService("🚑 Shahjalal Hospital", "01812345678", true));
        ambulanceServices.add(new AmbulanceService("🚑 Life Line Ambulance", "01911223344", true));
        ambulanceServices.add(new AmbulanceService("🚑 Emergency Rescue Service", "01698765432", true));
        ambulanceServices.add(new AmbulanceService("🚑 Sylhet Ambulance Service", "01512345678", false));
        ambulanceServices.add(new AmbulanceService("🚑 Quick Response Ambulance", "01876543210", true));
        ambulanceServices.add(new AmbulanceService("🚑 Police Control Room", "100", true));
        ambulanceServices.add(new AmbulanceService("🚑 Fire Service", "101", true));

        setupAmbulanceRecycler();
    }

    private void setupAmbulanceRecycler() {
        AmbulanceAdapter ambulanceAdapter = new AmbulanceAdapter(ambulanceServices);
        rvAmbulanceList.setLayoutManager(new LinearLayoutManager(this));
        rvAmbulanceList.setAdapter(ambulanceAdapter);
    }

    private void showAmbulanceDialog() {
        String[] ambulanceNumbers = {
                "🚑 Central Ambulance (24/7) - 999",
                "🚑 Red Crescent - 01777777777",
                "🚑 Mount Adora Hospital - 01712345678",
                "🚑 Shahjalal Hospital - 01812345678",
                "🚑 Life Line Ambulance - 01911223344"
        };

        new AlertDialog.Builder(this)
                .setTitle("🚨 Emergency Ambulance")
                .setItems(ambulanceNumbers, (dialog, which) -> {
                    String number = "";
                    switch (which) {
                        case 0: number = "999"; break;
                        case 1: number = "01777777777"; break;
                        case 2: number = "01712345678"; break;
                        case 3: number = "01812345678"; break;
                        case 4: number = "01911223344"; break;
                    }
                    callNumber(number);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEmergencyContactsDialog() {
        String[] contacts = {
                "📞 National Emergency - 999",
                "📞 Police - 100",
                "📞 Fire Service - 101",
                "📞 Ambulance - 102",
                "📞 Blood Bank Helpline - 01712345678"
        };

        new AlertDialog.Builder(this)
                .setTitle("📞 Emergency Contacts")
                .setItems(contacts, (dialog, which) -> {
                    String number = "";
                    switch (which) {
                        case 0: number = "999"; break;
                        case 1: number = "100"; break;
                        case 2: number = "101"; break;
                        case 3: number = "102"; break;
                        case 4: number = "01712345678"; break;
                    }
                    callNumber(number);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void callNumber(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
        Toast.makeText(this, "📞 Calling " + phoneNumber, Toast.LENGTH_SHORT).show();
    }

    private void setupAddRequestButton() {
        btnAddRequest.setOnClickListener(v -> showAddRequestDialog());
    }

    private void showAddRequestDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_blood_request, null);
        builder.setView(dialogView);

        TextInputEditText etHospitalName = dialogView.findViewById(R.id.etHospitalName);
        TextInputEditText etLocation = dialogView.findViewById(R.id.etLocation);
        TextInputEditText etQuantity = dialogView.findViewById(R.id.etQuantity);
        TextInputEditText etContactNumber = dialogView.findViewById(R.id.etContactNumber);
        TextInputEditText etAdditionalInfo = dialogView.findViewById(R.id.etAdditionalInfo);
        ChipGroup chipGroupBloodGroup = dialogView.findViewById(R.id.chipGroupBloodGroup);
        MaterialButton btnSubmit = dialogView.findViewById(R.id.btnSubmitRequest);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancel);

        etLocation.setText(currentAddress);

        final String[] selectedBloodGroup = {"A+"};

        chipGroupBloodGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.size() > 0) {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    selectedBloodGroup[0] = chip.getText().toString();
                }
            }
        });

        AlertDialog dialog = builder.create();

        btnSubmit.setOnClickListener(v -> {
            String hospitalName = etHospitalName.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String quantity = etQuantity.getText().toString().trim();
            String contactNumber = etContactNumber.getText().toString().trim();
            String additionalInfo = etAdditionalInfo.getText().toString().trim();

            if (hospitalName.isEmpty()) {
                etHospitalName.setError("Hospital name required");
                return;
            }
            if (location.isEmpty()) {
                etLocation.setError("Location required");
                return;
            }
            if (quantity.isEmpty()) {
                etQuantity.setError("Quantity required");
                return;
            }
            if (contactNumber.isEmpty()) {
                etContactNumber.setError("Contact number required");
                return;
            }

            String description = quantity + " bags needed - " + additionalInfo;
            if (additionalInfo.isEmpty()) {
                description = quantity + " bags needed urgently";
            }

            UrgentRequest newRequest = new UrgentRequest(
                    hospitalName, location, selectedBloodGroup[0],
                    description, "Just now", contactNumber, true
            );

            saveRequestToPreferences(newRequest);
            requestList.add(0, newRequest);

            if (adapter != null) {
                adapter.notifyItemInserted(0);
                urgentRequestsRecyclerView.scrollToPosition(0);
            } else {
                adapter = new UrgentRequestAdapter(requestList);
                urgentRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
                urgentRequestsRecyclerView.setAdapter(adapter);
            }

            updateEmptyState();
            Toast.makeText(this, "✅ Blood request posted successfully!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void saveRequestToPreferences(UrgentRequest request) {
        String existingRequests = requestPrefs.getString("requests_list", "");
        String newRequest = request.hospitalName + "||" + request.location + "||" + request.bloodGroup +
                "||" + request.description + "||" + request.timeAgo + "||" + request.contactNumber + "||" + request.isVerified;

        if (existingRequests.isEmpty()) {
            requestPrefs.edit().putString("requests_list", newRequest).apply();
        } else {
            requestPrefs.edit().putString("requests_list", newRequest + ";;" + existingRequests).apply();
        }
    }

    private void loadSavedRequests() {
        requestList.clear();
        String savedRequests = requestPrefs.getString("requests_list", "");

        if (!savedRequests.isEmpty()) {
            String[] requests = savedRequests.split(";;");
            for (String req : requests) {
                String[] parts = req.split("\\|\\|");
                if (parts.length >= 7) {
                    UrgentRequest ur = new UrgentRequest(
                            parts[0], parts[1], parts[2], parts[3], parts[4], parts[5],
                            Boolean.parseBoolean(parts[6])
                    );
                    requestList.add(ur);
                }
            }
        }

        if (requestList.isEmpty()) {
            requestList.add(new UrgentRequest("City Hospital", "Dhaka", "A+", "2 bags needed", "2 hours ago", "01712345678", true));
            requestList.add(new UrgentRequest("Square Hospital", "Dhaka", "O-", "Emergency surgery", "30 min ago", "01876543210", true));
            requestList.add(new UrgentRequest("Mount Adora Hospital", "Sylhet", "B+", "Accident victim", "1 hour ago", "01911223344", true));
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        } else {
            adapter = new UrgentRequestAdapter(requestList);
            urgentRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            urgentRequestsRecyclerView.setAdapter(adapter);
        }

        updateEmptyState();
    }

    private void updateEmptyState() {
        if (requestList.isEmpty()) {
            urgentRequestsRecyclerView.setVisibility(View.GONE);
            if (emptyStateView != null) emptyStateView.setVisibility(View.VISIBLE);
            if (tvRequestCount != null) tvRequestCount.setText("0 requests");
        } else {
            urgentRequestsRecyclerView.setVisibility(View.VISIBLE);
            if (emptyStateView != null) emptyStateView.setVisibility(View.GONE);
            if (tvRequestCount != null) tvRequestCount.setText(requestList.size() + " requests");
        }
    }

    // ✅ Bottom Navigation with Chat Button Fixed
    private void setupBottomNavigation() {
        findViewById(R.id.nav_home).setOnClickListener(v -> {
            startActivity(new Intent(UrgentActivity.this, HomeActivity.class));
            finish();
        });
        findViewById(R.id.nav_donors).setOnClickListener(v -> {
            startActivity(new Intent(UrgentActivity.this, DonorsActivity.class));
            finish();
        });
        findViewById(R.id.nav_urgent).setOnClickListener(v -> Toast.makeText(this, "Already on Urgent page", Toast.LENGTH_SHORT).show());
        findViewById(R.id.nav_pharma).setOnClickListener(v -> {
            startActivity(new Intent(UrgentActivity.this, PharmaActivity.class));
            finish();
        });

        // ✅ Chat Button - Opens ChatActivity
        findViewById(R.id.nav_chat).setOnClickListener(v -> {
            startActivity(new Intent(UrgentActivity.this, ChatActivity.class));
        });
    }

    // Model Classes
    private static class UrgentRequest {
        String hospitalName, location, bloodGroup, description, timeAgo, contactNumber;
        boolean isVerified;
        UrgentRequest(String hn, String loc, String bg, String desc, String time, String contact, boolean ver) {
            hospitalName = hn; location = loc; bloodGroup = bg; description = desc;
            timeAgo = time; contactNumber = contact; isVerified = ver;
        }
    }

    private static class NearbyService {
        String name, location, phone;
        double distance;
        NearbyService(String n, String loc, String p, double d) {
            name = n; location = loc; phone = p; distance = d;
        }
    }

    private static class AmbulanceService {
        String name, phone;
        boolean isAvailable;
        AmbulanceService(String n, String p, boolean avail) {
            name = n; phone = p; isAvailable = avail;
        }
    }

    // Urgent Request Adapter
    private class UrgentRequestAdapter extends RecyclerView.Adapter<UrgentRequestAdapter.ViewHolder> {
        private List<UrgentRequest> requests;
        UrgentRequestAdapter(List<UrgentRequest> r) { requests = r; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.item_urgent_request, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            UrgentRequest r = requests.get(position);
            holder.tvHospitalName.setText(r.hospitalName);
            holder.tvLocation.setText("📍 " + r.location);
            holder.tvBloodGroup.setText(r.bloodGroup);
            holder.tvDescription.setText(r.description);
            holder.tvTimeAgo.setText("🕐 " + r.timeAgo);
            holder.btnCall.setOnClickListener(v -> callNumber(r.contactNumber));
        }

        @Override
        public int getItemCount() { return requests.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvHospitalName, tvLocation, tvBloodGroup, tvDescription, tvTimeAgo;
            MaterialButton btnCall;
            ViewHolder(View v) {
                super(v);
                tvHospitalName = v.findViewById(R.id.tvHospitalName);
                tvLocation = v.findViewById(R.id.tvLocation);
                tvBloodGroup = v.findViewById(R.id.tvBloodGroup);
                tvDescription = v.findViewById(R.id.tvDescription);
                tvTimeAgo = v.findViewById(R.id.tvTimeAgo);
                btnCall = v.findViewById(R.id.btnCall);
            }
        }
    }

    // Nearby Service Adapter
    private class NearbyServiceAdapter extends RecyclerView.Adapter<NearbyServiceAdapter.ViewHolder> {
        private List<NearbyService> services;
        NearbyServiceAdapter(List<NearbyService> s) { services = s; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = getLayoutInflater().inflate(R.layout.item_nearby_service, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            NearbyService s = services.get(position);
            holder.tvName.setText(s.name);
            holder.tvDistance.setText("📍 " + s.distance + " km away");
            holder.btnCall.setOnClickListener(v -> callNumber(s.phone));
        }

        @Override
        public int getItemCount() { return services.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvDistance;
            MaterialButton btnCall;
            ViewHolder(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvServiceName);
                tvDistance = v.findViewById(R.id.tvDistance);
                btnCall = v.findViewById(R.id.btnCall);
            }
        }
    }

    // Ambulance Adapter
    private class AmbulanceAdapter extends RecyclerView.Adapter<AmbulanceAdapter.ViewHolder> {
        private List<AmbulanceService> services;
        AmbulanceAdapter(List<AmbulanceService> s) { services = s; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = getLayoutInflater().inflate(R.layout.item_ambulance, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            AmbulanceService s = services.get(position);
            holder.tvName.setText(s.name);
            holder.tvPhone.setText(s.phone);
            if (s.isAvailable) {
                holder.tvStatus.setText("✓ Available");
                holder.tvStatus.setTextColor(getColor(R.color.success));
            } else {
                holder.tvStatus.setText("⚠ Busy");
                holder.tvStatus.setTextColor(getColor(R.color.error));
            }
            holder.btnCall.setOnClickListener(v -> callNumber(s.phone));
        }

        @Override
        public int getItemCount() { return services.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvPhone, tvStatus;
            MaterialButton btnCall;
            ViewHolder(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvAmbulanceName);
                tvPhone = v.findViewById(R.id.tvAmbulancePhone);
                tvStatus = v.findViewById(R.id.tvAmbulanceStatus);
                btnCall = v.findViewById(R.id.btnCallAmbulance);
            }
        }
    }
}