package com.vibetrack.app.ui.riwayat;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.vibetrack.app.R;
import com.vibetrack.app.data.model.DailyLog;
import com.vibetrack.app.utils.DateFormatter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class RiwayatFragment extends Fragment {
    private RiwayatViewModel viewModel;
    private RiwayatAdapter adapter;
    private RecyclerView rvRiwayat;
    private TextView tvEmpty;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_riwayat, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(RiwayatViewModel.class);
        rvRiwayat = view.findViewById(R.id.rvRiwayat);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        rvRiwayat.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRiwayat.setHasFixedSize(true);
        adapter = new RiwayatAdapter(this::showLogDetail);
        rvRiwayat.setAdapter(adapter);
        observeViewModel();
        viewModel.loadLogs();
    }
    private void observeViewModel() {
        viewModel.getLogs().observe(getViewLifecycleOwner(), logs -> {
            adapter.setData(logs);
            boolean empty = logs == null || logs.isEmpty();
            rvRiwayat.setVisibility(empty ? View.GONE : View.VISIBLE);
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
    }
    private void showLogDetail(DailyLog log) {
        String todayString = DateFormatter.toDateString();
        boolean isToday = log.getDateString() != null && log.getDateString().equals(todayString);
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_log_detail);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        TextView tvEmoji = dialog.findViewById(R.id.dialogTvEmoji);
        TextView tvDate = dialog.findViewById(R.id.dialogTvDate);
        TextView tvEnergy = dialog.findViewById(R.id.dialogTvEnergy);
        TextView tvTags = dialog.findViewById(R.id.dialogTvTags);
        TextView tvNotes = dialog.findViewById(R.id.dialogTvNotes);
        MaterialButton btnAction = dialog.findViewById(R.id.dialogBtnAction);
        tvEmoji.setText(log.getMoodEmoji());
        tvDate.setText(formatDetailDate(log.getDateString()));
        tvEnergy.setText(getString(R.string.riwayat_energy_label) + ": " + log.getEnergyLevel() + "/10");
        if (log.getTags() != null && !log.getTags().isEmpty()) {
            tvTags.setText(String.join(", ", log.getTags()));
        } else {
            tvTags.setText("-");
        }
        if (log.getNotes() != null && !log.getNotes().isEmpty()) {
            tvNotes.setText(log.getNotes());
        } else {
            tvNotes.setText(R.string.riwayat_no_notes);
        }
        if (isToday) {
            btnAction.setText(R.string.riwayat_edit);
            btnAction.setVisibility(View.VISIBLE);
            btnAction.setOnClickListener(v -> {
                dialog.dismiss();
                navigateToQuickLog();
            });
        } else {
            btnAction.setVisibility(View.GONE);
        }

        dialog.show();
    }
    private void navigateToQuickLog() {
        if (getActivity() != null) {
            com.google.android.material.bottomnavigation.BottomNavigationView nav =
                    getActivity().findViewById(R.id.bottom_navigation);
            if (nav != null) {
                nav.setSelectedItemId(R.id.nav_quick_log);
            }
        }
    }
    private String formatDetailDate(String dateString) {
        if (dateString == null) return "";
        try {
            if (dateString.equals(DateFormatter.toDateString())) {
                return getString(R.string.riwayat_today);
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(dateString);
            SimpleDateFormat display = new SimpleDateFormat("EEEE, d MMM yyyy", Locale.forLanguageTag("id-ID"));
            return display.format(date);
        } catch (Exception e) {
            return dateString;
        }
    }
}
