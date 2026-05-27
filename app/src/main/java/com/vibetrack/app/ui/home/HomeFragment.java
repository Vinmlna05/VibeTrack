package com.vibetrack.app.ui.home;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.vibetrack.app.R;
import com.vibetrack.app.data.model.DailyLog;

import java.util.List;
public class HomeFragment extends Fragment {
    private HomeViewModel viewModel;
    private TextView tvGreeting, tvTodayDate;
    private LinearLayout layoutLogged, layoutEmpty;
    private TextView tvTodayEmoji, tvMotivationalMessage;
    private TextView tvStreakCount, tvStreakLabel;
    private MaterialButton btnQuickLog;
    private MoodTrendView moodTrendView;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvTodayDate = view.findViewById(R.id.tvTodayDate);
        layoutLogged = view.findViewById(R.id.layoutLogged);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        tvTodayEmoji = view.findViewById(R.id.tvTodayEmoji);
        tvMotivationalMessage = view.findViewById(R.id.tvMotivationalMessage);
        tvStreakCount = view.findViewById(R.id.tvStreakCount);
        tvStreakLabel = view.findViewById(R.id.tvStreakLabel);
        btnQuickLog = view.findViewById(R.id.btnQuickLog);
        moodTrendView = view.findViewById(R.id.moodTrendView);
        btnQuickLog.setOnClickListener(v -> {
            if (getActivity() != null) {
                com.google.android.material.bottomnavigation.BottomNavigationView nav =
                        getActivity().findViewById(R.id.bottom_navigation);
                if (nav != null) {
                    nav.setSelectedItemId(R.id.nav_quick_log);
                }
            }
        });
        observeViewModel();
        viewModel.loadData();
    }
    private void observeViewModel() {
        viewModel.getTodayLog().observe(getViewLifecycleOwner(), log -> {
            if (log != null) {
                layoutEmpty.setVisibility(View.GONE);
                layoutLogged.setVisibility(View.VISIBLE);
                tvTodayEmoji.setText(log.getMoodEmoji());
            } else {
                layoutLogged.setVisibility(View.GONE);
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
        viewModel.getUserName().observe(getViewLifecycleOwner(), name -> {
            tvGreeting.setText("Halo, " + name);
        });

        viewModel.getTodayDateDisplay().observe(getViewLifecycleOwner(), date -> {
            tvTodayDate.setText(date);
        });

        viewModel.getMotivationalMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) {
                tvMotivationalMessage.setText(msg);
            }
        });
        viewModel.getStreakCount().observe(getViewLifecycleOwner(), streak -> {
            tvStreakCount.setText(String.valueOf(streak));
            if (streak == 0) {
                tvStreakLabel.setText(R.string.home_streak_zero);
            } else {
                tvStreakLabel.setText(R.string.home_streak_days);
            }
        });
        viewModel.getWeekEnergy().observe(getViewLifecycleOwner(), energies -> {
            updateChart();
        });

        viewModel.getWeekLabels().observe(getViewLifecycleOwner(), labels -> {
            updateChart();
        });
    }
    private void updateChart() {
        List<Integer> energies = viewModel.getWeekEnergy().getValue();
        List<String> labels = viewModel.getWeekLabels().getValue();
        if (energies != null && labels != null && !energies.isEmpty()) {
            moodTrendView.setData(energies, labels);
        }
    }
}
