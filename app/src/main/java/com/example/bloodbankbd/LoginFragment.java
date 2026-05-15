package com.example.bloodbankbd;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginFragment extends Fragment {

    private TextInputEditText etMobile, etPassword;
    private MaterialButton btnLogin, btnJoinNow;
    private FirebaseAuthManager authManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        authManager = new FirebaseAuthManager(requireActivity());

        etMobile = view.findViewById(R.id.etMobile);
        etPassword = view.findViewById(R.id.etPassword);
        btnLogin = view.findViewById(R.id.btnLogin);
        btnJoinNow = view.findViewById(R.id.btnJoinNow);

        btnLogin.setOnClickListener(v -> {
            String emailOrMobile = etMobile.getText() != null ? etMobile.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (emailOrMobile.isEmpty()) {
                Toast.makeText(getActivity(), "Please enter email", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.isEmpty()) {
                Toast.makeText(getActivity(), "Please enter password", Toast.LENGTH_SHORT).show();
                return;
            }

            // For Firebase, we need email format
            String email = emailOrMobile;
            if (!emailOrMobile.contains("@")) {
                email = emailOrMobile + "@lifeline.com"; // Convert mobile to email format
            }

            authManager.loginUser(email, password);
        });

        btnJoinNow.setOnClickListener(v -> {
            if (getActivity() instanceof AuthActivity) {
                ((AuthActivity) getActivity()).switchToTab(1);
            }
        });

        return view;
    }
}