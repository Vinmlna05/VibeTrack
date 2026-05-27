package com.vibetrack.app.ui.home;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.vibetrack.app.data.model.DailyLog;
import com.vibetrack.app.utils.DateFormatter;
import com.vibetrack.app.utils.FirebaseConstants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
public class HomeViewModel extends ViewModel {
    private final FirebaseFirestore firestore;
    private final FirebaseAuth auth;
    private final MutableLiveData<DailyLog> todayLog = new MutableLiveData<>();
    private final MutableLiveData<Integer> streakCount = new MutableLiveData<>(0);
    private final MutableLiveData<List<Integer>> weekEnergy = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<String>> weekLabels = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> motivationalMessage = new MutableLiveData<>();
    private final MutableLiveData<String> userName = new MutableLiveData<>("");
    private final MutableLiveData<String> todayDateDisplay = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private static final String[] MOTIVATIONS = {
            "Kamu hebat! Terus jaga konsistensimu!",
            "Setiap hari adalah kesempatan baru untuk menjadi lebih baik",
            "Perasaanmu valid. Terima kasih sudah mencatat",
            "Mood hari ini bagian dari perjalanan. Tetap semangat!",
            "Mencatat mood adalah langkah kecil menuju hidup yang lebih mindful"
    };
    private static final String[] DAY_NAMES = {"", "Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
    public HomeViewModel() {
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }
    public LiveData<DailyLog> getTodayLog() { return todayLog; }
    public LiveData<Integer> getStreakCount() { return streakCount; }
    public LiveData<List<Integer>> getWeekEnergy() { return weekEnergy; }
    public LiveData<List<String>> getWeekLabels() { return weekLabels; }
    public LiveData<String> getMotivationalMessage() { return motivationalMessage; }
    public LiveData<String> getUserName() { return userName; }
    public LiveData<String> getTodayDateDisplay() { return todayDateDisplay; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public void loadData() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        isLoading.setValue(true);
        String userId = user.getUid();
        String todayString = DateFormatter.toDateString();
        String displayName = user.getDisplayName();
        userName.setValue(displayName != null && !displayName.isEmpty() ? displayName : "Pengguna");
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"));
        todayDateDisplay.setValue(dateFormat.format(new Date()));
        pickRandomMotivation();
        firestore.collection(FirebaseConstants.COLLECTION_DAILY_LOGS)
                .whereEqualTo(FirebaseConstants.FIELD_USER_ID, userId)
                .whereEqualTo(FirebaseConstants.FIELD_DATE_STRING, todayString)
                .limit(1)
                .addSnapshotListener((snapshot, e) -> {
                    if (snapshot != null && !snapshot.isEmpty()) {
                        DailyLog log = snapshot.getDocuments().get(0).toObject(DailyLog.class);
                        if (log != null) {
                            log.setId(snapshot.getDocuments().get(0).getId());
                            todayLog.setValue(log);
                        }
                    } else {
                        todayLog.setValue(null);
                    }
                });
        firestore.collection(FirebaseConstants.COLLECTION_DAILY_LOGS)
                .whereEqualTo(FirebaseConstants.FIELD_USER_ID, userId)
                .orderBy(FirebaseConstants.FIELD_DATE_STRING, Query.Direction.DESCENDING)
                .limit(30)
                .addSnapshotListener((snapshot, e) -> {
                    isLoading.setValue(false);
                    if (snapshot == null) return;
                    List<DailyLog> allLogs = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        DailyLog log = doc.toObject(DailyLog.class);
                        if (log != null) {
                            log.setId(doc.getId());
                            allLogs.add(log);
                        }
                    }
                    updateStreakAndChart(allLogs, todayString);
                });
    }
    private void updateStreakAndChart(List<DailyLog> allLogs, String todayString) {
        Set<String> logDates = new HashSet<>();
        for (DailyLog log : allLogs) {
            logDates.add(log.getDateString());
        }

        int streak = 0;
        String checkDate = todayString;
        while (logDates.contains(checkDate)) {
            streak++;
            checkDate = decrementDate(checkDate, 1);
        }
        streakCount.setValue(streak);

        List<Integer> energies = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            String d = decrementDate(todayString, i);
            labels.add(getDayLabel(d));
            DailyLog match = findLogForDate(allLogs, d);
            energies.add(match != null ? match.getEnergyLevel() : 0);
        }
        weekEnergy.setValue(energies);
        weekLabels.setValue(labels);
    }

    private void pickRandomMotivation() {
        int index = new Random().nextInt(MOTIVATIONS.length);
        motivationalMessage.setValue(MOTIVATIONS[index]);
    }

    private String getDayLabel(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(dateString);
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            return DAY_NAMES[cal.get(Calendar.DAY_OF_WEEK)];
        } catch (Exception e) {
            return "";
        }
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
    private DailyLog findLogForDate(List<DailyLog> logs, String dateString) {
        for (DailyLog log : logs) {
            if (log.getDateString().equals(dateString)) {
                return log;
            }
        }
        return null;
    }
}
