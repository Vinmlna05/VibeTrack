package com.vibetrack.app.ui.quicklog;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vibetrack.app.data.model.DailyLog;
import com.vibetrack.app.utils.DateFormatter;
import com.vibetrack.app.utils.FirebaseConstants;
public class QuickLogViewModel extends ViewModel {
    private final FirebaseFirestore firestore;
    private final FirebaseAuth auth;
    private final MutableLiveData<DailyLog> todayLog = new MutableLiveData<>();
    private final MutableLiveData<Boolean> hasExistingLog = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> saveResult = new MutableLiveData<>(null);
    public QuickLogViewModel() {
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }
    public LiveData<DailyLog> getTodayLog() {
        return todayLog;
    }
    public LiveData<Boolean> hasExistingLog() {
        return hasExistingLog;
    }
    public LiveData<Boolean> getSaveResult() {
        return saveResult;
    }
    public void loadTodayLog() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        String userId = user.getUid();
        String todayString = DateFormatter.toDateString();
        firestore.collection(FirebaseConstants.COLLECTION_DAILY_LOGS)
                .whereEqualTo(FirebaseConstants.FIELD_USER_ID, userId)
                .whereEqualTo(FirebaseConstants.FIELD_DATE_STRING, todayString)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot != null && !querySnapshot.isEmpty()) {
                        DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                        DailyLog log = doc.toObject(DailyLog.class);
                        if (log != null) {
                            log.setId(doc.getId());
                            todayLog.setValue(log);
                            hasExistingLog.setValue(true);
                        }
                    } else {
                        hasExistingLog.setValue(false);
                    }
                })
                .addOnFailureListener(e -> hasExistingLog.setValue(false));
    }
    public void saveLog(@NonNull DailyLog log) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        log.setUserId(user.getUid());
        log.setDateString(DateFormatter.toDateString());
        log.setTimestamp(System.currentTimeMillis());
        Task<Void> saveTask;
        if (log.getId() != null && !log.getId().isEmpty()) {
            saveTask = firestore.collection(FirebaseConstants.COLLECTION_DAILY_LOGS)
                    .document(log.getId())
                    .set(log);
        } else {
            saveTask = firestore.collection(FirebaseConstants.COLLECTION_DAILY_LOGS)
                    .add(log)
                    .continueWith(task -> null);
        }
        saveTask.addOnSuccessListener(aVoid -> {
                    saveResult.setValue(true);
                    hasExistingLog.setValue(true);
                })
                .addOnFailureListener(e -> saveResult.setValue(false));
    }
    public void resetSaveResult() {
        saveResult.setValue(null);
    }
}
