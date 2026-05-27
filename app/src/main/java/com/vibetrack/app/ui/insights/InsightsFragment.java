package com.vibetrack.app.ui.insights;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.vibetrack.app.R;

import java.util.List;
import java.util.Locale;
public class InsightsFragment extends Fragment {
    private InsightsViewModel viewModel;
    private CircularProgressView energyProgress;
    private TextView tvBestDayName, tvBestDayScore;
    private LinearLayout tagsContainer;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_insights, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(InsightsViewModel.class);
        energyProgress = view.findViewById(R.id.energyProgress);
        tvBestDayName = view.findViewById(R.id.tvBestDayName);
        tvBestDayScore = view.findViewById(R.id.tvBestDayScore);
        tagsContainer = view.findViewById(R.id.tagsContainer);
        observeViewModel();
        viewModel.loadData();
    }
    private void observeViewModel() {
        viewModel.getAvgEnergy().observe(getViewLifecycleOwner(), avg -> {
            energyProgress.setProgress(avg, 10f,
                    String.format(Locale.getDefault(), "%.1f", avg),
                    getString(R.string.insights_energy_of));
        });
        viewModel.getBestDayName().observe(getViewLifecycleOwner(), name -> {
            tvBestDayName.setText(name);
        });
        viewModel.getBestDayScore().observe(getViewLifecycleOwner(), score -> {
            tvBestDayScore.setText(String.format(Locale.getDefault(),
                    "Skor rata-rata: %.1f", score));
        });
        viewModel.getPositiveTags().observe(getViewLifecycleOwner(), tags -> {
            buildTagBars(tags);
        });
        viewModel.getHasData().observe(getViewLifecycleOwner(), has -> {
            if (!has && Boolean.TRUE.equals(viewModel.getIsLoading().getValue() == null || !viewModel.getIsLoading().getValue())) {
                showEmptyState();
            }
        });
    }
    private void buildTagBars(List<InsightsViewModel.TagFrequency> tags) {
        tagsContainer.removeAllViews();
        if (tags.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText(R.string.insights_no_data);
            empty.setTextColor(getResources().getColor(R.color.text_secondary, null));
            empty.setTextSize(13);
            empty.setPadding(0, dp(8), 0, dp(8));
            tagsContainer.addView(empty);
            return;
        }
        for (InsightsViewModel.TagFrequency tf : tags) {
            LinearLayout itemLayout = new LinearLayout(requireContext());
            itemLayout.setOrientation(LinearLayout.VERTICAL);
            itemLayout.setPadding(0, dp(6), 0, dp(6));
            LinearLayout topRow = new LinearLayout(requireContext());
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setWeightSum(1);
            TextView tvTag = new TextView(requireContext());
            tvTag.setText(tf.getTag());
            tvTag.setTextColor(getResources().getColor(R.color.text_primary, null));
            tvTag.setTextSize(14);
            LinearLayout.LayoutParams tagParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.6f);
            tvTag.setLayoutParams(tagParams);
            TextView tvCount = new TextView(requireContext());
            tvCount.setText(String.valueOf(tf.getCount()) + "x");
            tvCount.setTextColor(getResources().getColor(R.color.text_hint, null));
            tvCount.setTextSize(12);
            LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.4f);
            tvCount.setLayoutParams(countParams);
            tvCount.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END);
            topRow.addView(tvTag);
            topRow.addView(tvCount);
            ProgressBar bar = new ProgressBar(requireContext(), null,
                    android.R.attr.progressBarStyleHorizontal);
            bar.setMax(100);
            bar.setProgress((int) (tf.getFraction() * 100 * 2));
            bar.setProgressDrawable(getResources().getDrawable(R.drawable.progress_tag_bar, null));
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(6));
            barParams.setMargins(0, dp(4), 0, 0);
            bar.setLayoutParams(barParams);
            itemLayout.addView(topRow);
            itemLayout.addView(bar);
            tagsContainer.addView(itemLayout);
        }
    }
    private void showEmptyState() {
        energyProgress.setProgress(0, 10f, "0", getString(R.string.insights_energy_of));
        tvBestDayName.setText("-");
        tvBestDayScore.setText(R.string.insights_no_data);
        tagsContainer.removeAllViews();
        TextView empty = new TextView(requireContext());
        empty.setText(R.string.insights_no_data);
        empty.setTextColor(getResources().getColor(R.color.text_secondary, null));
        empty.setTextSize(13);
        empty.setPadding(0, dp(8), 0, dp(8));
        tagsContainer.addView(empty);
    }
    private int dp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
