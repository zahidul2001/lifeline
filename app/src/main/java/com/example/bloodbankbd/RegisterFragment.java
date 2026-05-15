package com.example.bloodbankbd;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterFragment extends Fragment {

    private TextInputEditText etFullName, etMobile, etEmail, etPassword;
    private MaterialButton btnCreateAccount, btnAPositive, btnANegative, btnBPositive, btnBNegative;
    private MaterialButton btnOPositive, btnONegative, btnABPositive, btnABNegative;
    private TextView tvAlreadyMember;
    private String selectedBloodGroup = "";
    private FirebaseAuthManager authManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_register, container, false);

        authManager = new FirebaseAuthManager(getActivity());

        initViews(view);
        setupBloodGroupButtons();
        setupCreateAccountButton();
        setupAlreadyMemberButton();

        return view;
    }

    private void initViews(View view) {
        etFullName = view.findViewById(R.id.etFullName);
        etMobile = view.findViewById(R.id.etMobile);
        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        btnCreateAccount = view.findViewById(R.id.btnCreateAccount);
        tvAlreadyMember = view.findViewById(R.id.tvAlreadyMember);

        btnAPositive = view.findViewById(R.id.btnAPositive);
        btnANegative = view.findViewById(R.id.btnANegative);
        btnBPositive = view.findViewById(R.id.btnBPositive);
        btnBNegative = view.findViewById(R.id.btnBNegative);
        btnOPositive = view.findViewById(R.id.btnOPositive);
        btnONegative = view.findViewById(R.id.btnONegative);
        btnABPositive = view.findViewById(R.id.btnABPositive);
        btnABNegative = view.findViewById(R.id.btnABNegative);
    }

    private void setupBloodGroupButtons() {
        View.OnClickListener listener = v -> {
            resetBloodGroupButtons();
            MaterialButton selected = (MaterialButton) v;
            selected.setBackgroundTintList(getResources().getColorStateList(R.color.primaryColor));
            selected.setTextColor(getResources().getColor(R.color.white));
            selectedBloodGroup = selected.getText().toString();
        };

        btnAPositive.setOnClickListener(listener);
        btnANegative.setOnClickListener(listener);
        btnBPositive.setOnClickListener(listener);
        btnBNegative.setOnClickListener(listener);
        btnOPositive.setOnClickListener(listener);
        btnONegative.setOnClickListener(listener);
        btnABPositive.setOnClickListener(listener);
        btnABNegative.setOnClickListener(listener);
    }

    private void setupCreateAccountButton() {
        btnCreateAccount.setOnClickListener(v -> {
            String fullName = etFullName.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String location = "Dhaka, Bangladesh"; // Default location

            if (fullName.isEmpty() || mobile.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(getActivity(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedBloodGroup.isEmpty()) {
                Toast.makeText(getActivity(), "Please select blood group", Toast.LENGTH_SHORT).show();
                return;
            }

            if (mobile.length() != 11) {
                Toast.makeText(getActivity(), "Mobile number must be 11 digits", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(getActivity(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            // Register with Firebase
            authManager.registerUser(email, password, fullName, mobile, selectedBloodGroup, location);
        });
    }

    private void setupAlreadyMemberButton() {
        tvAlreadyMember.setOnClickListener(v -> {
            if (getActivity() instanceof AuthActivity) {
                ((AuthActivity) getActivity()).switchToTab(0);
            }
        });
    }

    private void resetBloodGroupButtons() {
        MaterialButton[] buttons = {btnAPositive, btnANegative, btnBPositive, btnBNegative,
                btnOPositive, btnONegative, btnABPositive, btnABNegative};

        for (MaterialButton button : buttons) {
            if (button != null) {
                button.setBackgroundTintList(getResources().getColorStateList(R.color.blood_group_default));
                button.setTextColor(getResources().getColor(R.color.white));
            }
        }
    }
}