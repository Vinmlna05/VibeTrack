package com.vibetrack.app.ui.profil;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.vibetrack.app.R;
import com.vibetrack.app.data.model.User;
import com.vibetrack.app.ui.auth.LoginActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
public class ProfilFragment extends Fragment {
    private ProfilViewModel viewModel;
    private MaterialCardView civAvatarContainer;
    private ImageView ivAvatar;
    private TextView tvProfilName, tvProfilEmail, tvProfilBio, tvMemberSince;
    private MaterialButton btnEditProfil, btnLogout;
    private Uri selectedImageUri;
    private ImageView ivEditPreview;
    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    if (ivEditPreview != null) {
                        ivEditPreview.setImageURI(uri);
                        ivEditPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    }
                }
            }
    );
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profil, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProfilViewModel.class);
        civAvatarContainer = view.findViewById(R.id.civAvatarContainer);
        ivAvatar = view.findViewById(R.id.ivAvatar);
        tvProfilName = view.findViewById(R.id.tvProfilName);
        tvProfilEmail = view.findViewById(R.id.tvProfilEmail);
        tvProfilBio = view.findViewById(R.id.tvProfilBio);
        tvMemberSince = view.findViewById(R.id.tvMemberSince);
        btnEditProfil = view.findViewById(R.id.btnEditProfil);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnEditProfil.setOnClickListener(v -> showEditDialog());
        btnLogout.setOnClickListener(v -> confirmLogout());
        observeViewModel();
        viewModel.loadProfile();
    }
    private void observeViewModel() {
        viewModel.getUserData().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;
            tvProfilName.setText(user.getName() != null ? user.getName() : "Pengguna");
            tvProfilBio.setText(user.getBio() != null && !user.getBio().isEmpty()
                    ? user.getBio() : getString(R.string.profil_no_bio));
            if (user.getPhotoUrl() != null && !user.getPhotoUrl().isEmpty()) {
                loadPhotoUrl(user.getPhotoUrl());
            } else {
                ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
                ivAvatar.setPadding(dp(16), dp(16), dp(16), dp(16));
                ivAvatar.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                civAvatarContainer.setCardBackgroundColor(
                        getResources().getColor(R.color.primary, null));
            }
            if (user.getCreatedAt() > 0) {
                SimpleDateFormat sdf = new SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID"));
                tvMemberSince.setText(sdf.format(new Date(user.getCreatedAt())));
            }
        });
        viewModel.getUserEmail().observe(getViewLifecycleOwner(), email -> {
            tvProfilEmail.setText(email);
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            btnEditProfil.setEnabled(!loading);
        });
        viewModel.getSaveResult().observe(getViewLifecycleOwner(), success -> {
            if (success == null) return;
            if (success) {
                Toast.makeText(requireContext(), R.string.profil_saved, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), R.string.profil_save_failed, Toast.LENGTH_SHORT).show();
            }
            viewModel.resetSaveResult();
        });
    }
    private void showEditDialog() {
        User currentUser = viewModel.getUserData().getValue();
        if (currentUser == null) return;

        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_edit_profil);
        // Make dialog wider
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        TextInputEditText etName = dialog.findViewById(R.id.etEditName);
        TextInputEditText etBio = dialog.findViewById(R.id.etEditBio);
        ivEditPreview = dialog.findViewById(R.id.ivEditAvatarPreview);
        MaterialButton btnSelectPhoto = dialog.findViewById(R.id.btnSelectPhoto);
        MaterialButton btnSave = dialog.findViewById(R.id.btnSaveProfil);
        etName.setText(currentUser.getName());
        etBio.setText(currentUser.getBio());
        selectedImageUri = null; // Reset selection
        if (currentUser.getPhotoUrl() != null && !currentUser.getPhotoUrl().isEmpty()) {
            Glide.with(this)
                    .load(currentUser.getPhotoUrl())
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.ic_avatar_placeholder)
                            .error(R.drawable.ic_avatar_placeholder)
                            .circleCrop())
                    .into(ivEditPreview);
            ivEditPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        }
        btnSelectPhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String bio = etBio.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError(getString(R.string.error_empty_name));
                return;
            }
            if (selectedImageUri != null) {
                viewModel.uploadAndSaveProfile(name, selectedImageUri, bio);
            } else {
                viewModel.saveProfile(name, currentUser.getPhotoUrl(), bio);
            }
            dialog.dismiss();
        });
        dialog.show();
    }
    private void confirmLogout() {
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.profil_logout_confirm))
                .setPositiveButton(getString(R.string.profil_logout_yes), (d, w) -> {
                    viewModel.logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .setNegativeButton(getString(R.string.profil_logout_cancel), null)
                .show();
    }
    private void loadPhotoUrl(String url) {
        try {
            Glide.with(this)
                    .load(url)
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.ic_avatar_placeholder)
                            .error(R.drawable.ic_avatar_placeholder)
                            .circleCrop())
                    .into(ivAvatar);
            ivAvatar.setPadding(0, 0, 0, 0);
            civAvatarContainer.setCardBackgroundColor(
                    getResources().getColor(R.color.card, null));
        } catch (Exception e) {
            ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
            ivAvatar.setPadding(dp(16), dp(16), dp(16), dp(16));
            ivAvatar.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            civAvatarContainer.setCardBackgroundColor(
                    getResources().getColor(R.color.primary, null));
        }
    }
    private int dp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
