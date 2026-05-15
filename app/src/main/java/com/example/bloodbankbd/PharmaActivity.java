package com.example.bloodbankbd;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PharmaActivity extends AppCompatActivity {

    private RecyclerView pharmaciesRecyclerView;
    private RecyclerView medicinesRecyclerView;
    private PharmacyAdapter pharmacyAdapter;
    private MedicineAdapter medicineAdapter;
    private List<Pharmacy> pharmacyList;
    private List<Medicine> medicineList;
    private List<Medicine> originalMedicineList;
    private AutoCompleteTextView etSearchMedicine;
    private ChipGroup chipGroupCompany;
    private TabLayout tabLayout;
    private LinearLayout pharmaciesContainer;
    private LinearLayout medicinesContainer;
    private String currentCompanyFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharma);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText("Pharmacy & Medicine");

        tabLayout = findViewById(R.id.tabLayout);
        pharmaciesContainer = findViewById(R.id.pharmaciesContainer);
        medicinesContainer = findViewById(R.id.medicinesContainer);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    pharmaciesContainer.setVisibility(View.VISIBLE);
                    medicinesContainer.setVisibility(View.GONE);
                } else {
                    pharmaciesContainer.setVisibility(View.GONE);
                    medicinesContainer.setVisibility(View.VISIBLE);
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        pharmaciesRecyclerView = findViewById(R.id.pharmaciesRecyclerView);
        pharmacyList = new ArrayList<>();
        loadSamplePharmacies();
        pharmacyAdapter = new PharmacyAdapter(pharmacyList);
        pharmaciesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        pharmaciesRecyclerView.setAdapter(pharmacyAdapter);

        medicinesRecyclerView = findViewById(R.id.medicinesRecyclerView);
        medicineList = new ArrayList<>();
        originalMedicineList = new ArrayList<>();
        loadSampleMedicines();

        medicineAdapter = new MedicineAdapter(medicineList, medicine -> {});
        medicinesRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        medicinesRecyclerView.setAdapter(medicineAdapter);

        etSearchMedicine = findViewById(R.id.etSearchMedicine);
        chipGroupCompany = findViewById(R.id.chipGroupCompany);

        FloatingActionButton fabSellMedicine = findViewById(R.id.fabSellMedicine);
        fabSellMedicine.setOnClickListener(v -> {
            Toast.makeText(this, "Sell Medicine - Coming Soon", Toast.LENGTH_SHORT).show();
        });

        setupBottomNavigation();
    }

    private void loadSamplePharmacies() {
        pharmacyList.add(new Pharmacy("Apollo Pharmacy", "Dhaka, Banani", "Open 24/7", "4.5", "01712345678", "https://maps.google.com/?q=23.7925,90.4042"));
        pharmacyList.add(new Pharmacy("Square Pharmaceuticals Ltd.", "Dhaka, Mohakhali", "8:00 AM - 10:00 PM", "4.8", "01876543210", "https://maps.google.com/?q=23.7775,90.4050"));
        pharmacyList.add(new Pharmacy("Incepta Pharmacy", "Dhaka, Dhanmondi", "9:00 AM - 9:00 PM", "4.3", "01911223344", "https://maps.google.com/?q=23.7450,90.3750"));
        pharmacyList.add(new Pharmacy("Beximco Pharma", "Dhaka, Gulshan", "10:00 AM - 8:00 PM", "4.6", "01698765432", "https://maps.google.com/?q=23.7900,90.4100"));
        pharmacyList.add(new Pharmacy("Oshudhi Pharmacy", "Chittagong, Agrabad", "9:00 AM - 11:00 PM", "4.2", "01512345678", "https://maps.google.com/?q=22.3350,91.8300"));
    }

    private void loadSampleMedicines() {
        originalMedicineList.add(new Medicine("Napa Extra", "Square Pharmaceuticals", "Paracetamol 500mg", "15", "In Stock", R.drawable.napa_extra));
        originalMedicineList.add(new Medicine("Napa 500mg", "Beximco Pharma", "Paracetamol", "25", "In Stock", R.drawable.napa_500mg));
        originalMedicineList.add(new Medicine("Seclo 20mg", "Square Pharmaceuticals", "Omeprazole", "12", "In Stock", R.drawable.seclo_20mg));
        originalMedicineList.add(new Medicine("Fexo 120mg", "Incepta Pharmaceuticals", "Fexofenadine", "8", "Limited Stock", R.drawable.fexo_120mg));
        originalMedicineList.add(new Medicine("Ace 2.5mg", "Incepta Pharmaceuticals", "Ramipril", "10", "In Stock", R.drawable.ace_25mg));
        originalMedicineList.add(new Medicine("Cef-3 200mg", "Beximco Pharma", "Cefixime", "6", "In Stock", R.drawable.cef_3_200mg));
        originalMedicineList.add(new Medicine("Maxpro 20mg", "Healthcare Pharmaceuticals", "Omeprazole", "14", "In Stock", R.drawable.maxpro_20mg));
        originalMedicineList.add(new Medicine("Monas 10mg", "Healthcare Pharmaceuticals", "Montelukast", "9", "Limited Stock", R.drawable.monas_10mg));
        originalMedicineList.add(new Medicine("Rivotril 0.5mg", "Roche Bangladesh", "Clonazepam", "5", "Prescription Required", R.drawable.rivotril_05mg));
        originalMedicineList.add(new Medicine("Insulin Mixtard", "Novo Nordisk", "Human Insulin", "3", "Prescription Required", R.drawable.insulin_mixtard));
        medicineList.addAll(originalMedicineList);
    }

    private void setupBottomNavigation() {
        LinearLayout navHome = findViewById(R.id.nav_home);
        LinearLayout navDonors = findViewById(R.id.nav_donors);
        LinearLayout navUrgent = findViewById(R.id.nav_urgent);
        LinearLayout navPharma = findViewById(R.id.nav_pharma);
        LinearLayout navChat = findViewById(R.id.nav_chat);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(PharmaActivity.this, HomeActivity.class));
            finish();
        });
        navDonors.setOnClickListener(v -> {
            startActivity(new Intent(PharmaActivity.this, DonorsActivity.class));
            finish();
        });
        navUrgent.setOnClickListener(v -> {
            startActivity(new Intent(PharmaActivity.this, UrgentActivity.class));
            finish();
        });
        navPharma.setOnClickListener(v -> {
            Toast.makeText(this, "Already on Pharma page", Toast.LENGTH_SHORT).show();
        });

        // ✅ Chat Button Fixed - Opens ChatActivity
        navChat.setOnClickListener(v -> {
            startActivity(new Intent(PharmaActivity.this, ChatActivity.class));
        });
    }

    private static class Pharmacy {
        String name, location, hours, rating, phone, mapLink;
        Pharmacy(String name, String location, String hours, String rating, String phone, String mapLink) {
            this.name = name; this.location = location; this.hours = hours; this.rating = rating; this.phone = phone; this.mapLink = mapLink;
        }
    }

    private class PharmacyAdapter extends RecyclerView.Adapter<PharmacyAdapter.ViewHolder> {
        private List<Pharmacy> pharmacies;
        PharmacyAdapter(List<Pharmacy> pharmacies) { this.pharmacies = pharmacies; }
        @Override public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.item_pharmacy, parent, false);
            return new ViewHolder(view);
        }
        @Override public void onBindViewHolder(ViewHolder holder, int position) {
            Pharmacy pharmacy = pharmacies.get(position);
            holder.tvName.setText(pharmacy.name);
            holder.tvLocation.setText(pharmacy.location);
            holder.tvHours.setText(pharmacy.hours);
            holder.tvRating.setText(pharmacy.rating);
            holder.tvPhone.setText(pharmacy.phone);
            holder.btnCall.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + pharmacy.phone));
                startActivity(intent);
            });
            holder.btnLocation.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(pharmacy.mapLink));
                startActivity(intent);
            });
        }
        @Override public int getItemCount() { return pharmacies.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvLocation, tvHours, tvRating, tvPhone;
            MaterialButton btnCall, btnLocation;
            ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvPharmacyName);
                tvLocation = itemView.findViewById(R.id.tvLocation);
                tvHours = itemView.findViewById(R.id.tvHours);
                tvRating = itemView.findViewById(R.id.tvRating);
                tvPhone = itemView.findViewById(R.id.tvPhone);
                btnCall = itemView.findViewById(R.id.btnCall);
                btnLocation = itemView.findViewById(R.id.btnLocation);
            }
        }
    }
}