package com.vibetrack.app.ui.insights;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vibetrack.app.data.model.DailyLog;
import com.vibetrack.app.utils.FirebaseConstants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
public class InsightsViewModel extends ViewModel {
    private final FirebaseFirestore firestore;
    private final FirebaseAuth auth;
    private final MutableLiveData<Float> avgEnergy = new MutableLiveData<>(0f);
    private final MutableLiveData<String> bestDayName = new MutableLiveData<>("-");
    private final MutableLiveData<Float> bestDayScore = new MutableLiveData<>(0f);
    private final MutableLiveData<List<TagFrequency>> positiveTags = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> hasData = new MutableLiveData<>(false);
    private static final String[] DAY_NAMES = {"", "Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
    private static final Map<String, Integer> EMOJI_SCORE = new HashMap<>();
    private static final Set<String> POSITIVE_MOODS = new HashSet<>();
    static {
        EMOJI_SCORE.put("\uD83D\uDE04", 10);
        EMOJI_SCORE.put("\uD83E\uDD29", 9);
        EMOJI_SCORE.put("\uD83D\uDE0A", 8);
        EMOJI_SCORE.put("\uD83D\uDE0C", 7);
        EMOJI_SCORE.put("\uD83D\uDE10", 6);
        EMOJI_SCORE.put("\uD83D\uDE34", 5);
        EMOJI_SCORE.put("\uD83D\uDE30", 4);
        EMOJI_SCORE.put("\uD83E\uDD71", 4);
        EMOJI_SCORE.put("\uD83D\uDE22", 3);
        EMOJI_SCORE.put("\uD83D\uDE21", 2);
        EMOJI_SCORE.put("\uD83E\uDD12", 2);
        EMOJI_SCORE.put("\uD83D\uDE2D", 1);
        POSITIVE_MOODS.add("\uD83D\uDE04");
        POSITIVE_MOODS.add("\uD83D\uDE0A");
        POSITIVE_MOODS.add("\uD83D\uDE0C");
        POSITIVE_MOODS.add("\uD83E\uDD29");
    }
    public InsightsViewModel() {
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }
    public LiveData<Float> getAvgEnergy() { return avgEnergy; }
    public LiveData<String> getBestDayName() { return bestDayName; }
    public LiveData<Float> getBestDayScore() { return bestDayScore; }
    public LiveData<List<TagFrequency>> getPositiveTags() { return positiveTags; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getHasData() { return hasData; }
    public void loadData() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        isLoading.setValue(true);
        firestore.collection(FirebaseConstants.COLLECTION_DAILY_LOGS)
                .whereEqualTo(FirebaseConstants.FIELD_USER_ID, user.getUid())
                .orderBy(FirebaseConstants.FIELD_DATE_STRING, com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(90)
                .get()
                .addOnSuccessListener(snapshot -> {
                    isLoading.setValue(false);
                    if (snapshot == null || snapshot.isEmpty()) {
                        hasData.setValue(false);
                        return;
                    }
                    List<DailyLog> allLogs = new ArrayList<>();
                    for (int i = 0; i < snapshot.size(); i++) {
                        DailyLog log = snapshot.getDocuments().get(i).toObject(DailyLog.class);
                        if (log != null) {
                            log.setId(snapshot.getDocuments().get(i).getId());
                            allLogs.add(log);
                        }
                    }
                    hasData.setValue(true);
                    analyze(allLogs);
                })
                .addOnFailureListener(e -> isLoading.setValue(false));
    }
    private void analyze(List<DailyLog> allLogs) {
        computeWeeklyEnergy(allLogs);
        computeBestMoodDay(allLogs);
        computePositiveTags(allLogs);
    }
    private void computeWeeklyEnergy(List<DailyLog> allLogs) {
        String today = getTodayString();
        List<Integer> weekEnergies = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            String targetDate = decrementDate(today, i);
            int energy = findEnergyForDate(allLogs, targetDate);
            if (energy > 0) {
                weekEnergies.add(energy);
            }
        }
        if (weekEnergies.isEmpty()) {
            avgEnergy.setValue(0f);
            return;
        }
        int sum = 0;
        for (int e : weekEnergies) sum += e;
        float avg = (float) sum / weekEnergies.size();
        avgEnergy.setValue(Math.round(avg * 10f) / 10f);
    }
    private void computeBestMoodDay(List<DailyLog> allLogs) {
        Map<Integer, List<Integer>> dayScores = new HashMap<>();
        for (int d = 1; d <= 7; d++) dayScores.put(d, new ArrayList<>());
        for (DailyLog log : allLogs) {
            Integer score = EMOJI_SCORE.get(log.getMoodEmoji());
            if (score == null) continue;
            int dayOfWeek = getDayOfWeek(log.getDateString());
            if (dayOfWeek >= 1 && dayOfWeek <= 7) {
                dayScores.get(dayOfWeek).add(score);
            }
        }
        float bestAvg = 0;
        int bestDay = 1;
        for (Map.Entry<Integer, List<Integer>> entry : dayScores.entrySet()) {
            List<Integer> scores = entry.getValue();
            if (scores.isEmpty()) continue;
            int sum = 0;
            for (int s : scores) sum += s;
            float avg = (float) sum / scores.size();
            if (avg > bestAvg) {
                bestAvg = avg;
                bestDay = entry.getKey();
            }
        }
        bestDayName.setValue(DAY_NAMES[bestDay]);
        bestDayScore.setValue(Math.round(bestAvg * 10f) / 10f);
    }
    private void computePositiveTags(List<DailyLog> allLogs) {
        Map<String, Integer> tagCount = new HashMap<>();
        for (DailyLog log : allLogs) {
            if (POSITIVE_MOODS.contains(log.getMoodEmoji()) && log.getTags() != null) {
                for (String tag : log.getTags()) {
                    tagCount.put(tag, tagCount.getOrDefault(tag, 0) + 1);
                }
            }
        }
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(tagCount.entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        int maxCount = sorted.isEmpty() ? 1 : sorted.get(0).getValue();
        List<TagFrequency> result = new ArrayList<>();
        for (int i = 0; i < Math.min(sorted.size(), 5); i++) {
            Map.Entry<String, Integer> entry = sorted.get(i);
            float fraction = maxCount > 0 ? (float) entry.getValue() / maxCount : 0;
            result.add(new TagFrequency(entry.getKey(), entry.getValue(), fraction));
        }
        positiveTags.setValue(result);
    }
    private int findEnergyForDate(List<DailyLog> logs, String dateString) {
        for (DailyLog log : logs) {
            if (log.getDateString().equals(dateString)) {
                return log.getEnergyLevel();
            }
        }
        return 0;
    }
    private int getDayOfWeek(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(dateString);
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            return cal.get(Calendar.DAY_OF_WEEK);
        } catch (Exception e) {
            return 1;
        }
    }
    private String getTodayString() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
    private String decrementDate(String dateString, int days) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(dateString);
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.add(Calendar.DAY_OF_YEAR, -days);
            return sdf.format(cal.getTime());
        } catch (Exception e) {
            return dateString;
        }
    }
    public static class TagFrequency {
        private final String tag;
        private final int count;
        private final float fraction;
        public TagFrequency(String tag, int count, float fraction) {
            this.tag = tag;
            this.count = count;
            this.fraction = fraction;
        }
        public String getTag() { return tag; }
        public int getCount() { return count; }
        public float getFraction() { return fraction; }
    }
}
