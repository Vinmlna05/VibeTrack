package com.vibetrack.app.ui.quicklog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.vibetrack.app.R;
import com.vibetrack.app.data.model.DailyLog;

import java.util.ArrayList;
import java.util.List;
public class QuickLogFragment extends Fragment {
    private static final String[] EMOJIS = {
            "\uD83D\uDE04", "\uD83D\uDE0A", "\uD83D\uDE0C",
            "\uD83D\uDE10", "\uD83D\uDE30", "\uD83D\uDE22",
            "\uD83D\uDE21", "\uD83D\uDE34", "\uD83E\uDD29",
            "\uD83E\uDD71", "\uD83E\uDD12", "\uD83D\uDE2D"
    };
    private static final String[] EMOJI_LABELS = {
            "Gembira", "Senang", "Tenang",
            "Biasa", "Cemas", "Sedih",
            "Marah", "Ngantuk", "Semangat",
            "Lelah", "Sakit", "Menangis"
    };
    private QuickLogViewModel viewModel;
    private LinearLayout emojiGrid;
    private SeekBar energySeekBar;
    private TextView tvEnergyValue;
    private ChipGroup chipGroup;
    private TextInputEditText etNotes;
    private MaterialButton btnSave;
    private View selectedEmojiView;
    private String selectedEmoji = "";
    private final List<View> emojiViews = new ArrayList<>();
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_quicklog, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(QuickLogViewModel.class);
        emojiGrid = view.findViewById(R.id.emojiGrid);
        energySeekBar = view.findViewById(R.id.energySeekBar);
        tvEnergyValue = view.findViewById(R.id.tvEnergyValue);
        chipGroup = view.findViewById(R.id.chipGroup);
        etNotes = view.findViewById(R.id.etNotes);
        btnSave = view.findViewById(R.id.btnSave);
        buildEmojiGrid();
        setupEnergySlider();
        setupSaveButton();
        observeViewModel();
        viewModel.loadTodayLog();
    }
    private void buildEmojiGrid() {
        emojiGrid.removeAllViews();
        emojiViews.clear();
        int cols = 3;
        int index = 0;
        while (index < EMOJIS.length) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setWeightSum(cols);
            for (int c = 0; c < cols && index < EMOJIS.length; c++, index++) {
                final int pos = index;
                View item = createEmojiItem(EMOJIS[pos], EMOJI_LABELS[pos]);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                params.setMargins(dp(4), dp(4), dp(4), dp(4));
                item.setLayoutParams(params);
                row.addView(item);
                emojiViews.add(item);
                item.setOnClickListener(v -> selectEmoji(item, EMOJIS[pos]));
            }
            emojiGrid.addView(row);
        }
    }
    private View createEmojiItem(String emoji, String label) {
        LinearLayout item = new LinearLayout(requireContext());
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setClickable(true);
        item.setFocusable(true);
        item.setBackgroundResource(R.drawable.emoji_bg);
        item.setPadding(dp(8), dp(10), dp(8), dp(10));
        TextView tvEmoji = new TextView(requireContext());
        tvEmoji.setText(emoji);
        tvEmoji.setTextSize(28);
        tvEmoji.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        TextView tvLabel = new TextView(requireContext());
        tvLabel.setText(label);
        tvLabel.setTextSize(10);
        tvLabel.setTextColor(getResources().getColor(R.color.text_secondary, null));
        tvLabel.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        tvLabel.setPadding(0, dp(4), 0, 0);
        item.addView(tvEmoji);
        item.addView(tvLabel);
        return item;
    }
    private void selectEmoji(View item, String emoji) {
        if (selectedEmojiView != null) {
            selectedEmojiView.setActivated(false);
        }
        item.setActivated(true);
        selectedEmojiView = item;
        selectedEmoji = emoji;
    }
    private void setupEnergySlider() {
        energySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvEnergyValue.setText(String.valueOf(progress + 1));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        energySeekBar.setProgress(4);
    }
    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> saveLog());
    }
    private void observeViewModel() {
        viewModel.getTodayLog().observe(getViewLifecycleOwner(), log -> {
            if (log != null) {
                fillForm(log);
            }
        });
        viewModel.getSaveResult().observe(getViewLifecycleOwner(), success -> {
            if (success == null) return;
            if (success) {
                Toast.makeText(requireContext(), R.string.ql_saved, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), R.string.ql_save_failed, Toast.LENGTH_SHORT).show();
            }
            viewModel.resetSaveResult();
        });
    }
    private void fillForm(@NonNull DailyLog log) {
        selectedEmoji = log.getMoodEmoji();
        for (int i = 0; i < EMOJIS.length; i++) {
            if (EMOJIS[i].equals(selectedEmoji) && i < emojiViews.size()) {
                View item = emojiViews.get(i);
                item.setActivated(true);
                selectedEmojiView = item;
                break;
            }
        }
        int energy = log.getEnergyLevel();
        if (energy >= 1 && energy <= 10) {
            energySeekBar.setProgress(energy - 1);
            tvEnergyValue.setText(String.valueOf(energy));
        }
        if (log.getTags() != null) {
            for (String tag : log.getTags()) {
                setChipChecked(tag, true);
            }
        }
        if (log.getNotes() != null) {
            etNotes.setText(log.getNotes());
            etNotes.setSelection(log.getNotes().length());
        }
    }
    private void setChipChecked(String label, boolean checked) {
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            View child = chipGroup.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (chip.getText().toString().equals(label)) {
                    chip.setChecked(checked);
                    return;
                }
            }
        }
    }
    private void saveLog() {
        if (selectedEmoji.isEmpty()) {
            Toast.makeText(requireContext(), R.string.ql_select_mood, Toast.LENGTH_SHORT).show();
            return;
        }
        DailyLog existing = viewModel.getTodayLog().getValue();
        DailyLog log = existing != null ? existing : new DailyLog();
        log.setMoodEmoji(selectedEmoji);
        log.setEnergyLevel(energySeekBar.getProgress() + 1);
        log.setTags(getSelectedTags());
        log.setNotes(etNotes.getText().toString().trim());
        viewModel.saveLog(log);
    }
    private List<String> getSelectedTags() {
        List<String> tags = new ArrayList<>();
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            View child = chipGroup.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (chip.isChecked()) {
                    tags.add(chip.getText().toString());
                }
            }
        }
        return tags;
    }
    private int dp(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density);
    }
}
