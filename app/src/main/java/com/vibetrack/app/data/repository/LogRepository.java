package com.vibetrack.app.data.repository;
import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.vibetrack.app.data.model.DailyLog;
import com.vibetrack.app.utils.FirebaseConstants;
public class LogRepository {
    private final CollectionReference dailyLogsRef;
    public LogRepository() {
        dailyLogsRef = FirebaseFirestore.getInstance()
                .collection(FirebaseConstants.COLLECTION_DAILY_LOGS);
    }
    public Task<DocumentSnapshot> getTodayLog(String userId, String dateString) {
        return dailyLogsRef
                .whereEqualTo(FirebaseConstants.FIELD_USER_ID, userId)
                .whereEqualTo(FirebaseConstants.FIELD_DATE_STRING, dateString)
                .limit(1)
                .get()
                .continueWith(task -> {
                    if (task.isSuccessful() && task.getResult() != null
                            && !task.getResult().isEmpty()) {
                        return task.getResult().getDocuments().get(0);
                    }
                    return null;
                });
    }
    public Query getLogsQuery(String userId) {
        return dailyLogsRef
                .whereEqualTo(FirebaseConstants.FIELD_USER_ID, userId)
                .orderBy(FirebaseConstants.FIELD_TIMESTAMP, Query.Direction.DESCENDING);
    }
    public Task<QuerySnapshot> getRecentLogs(String userId, int limit) {
        return getLogsQuery(userId).limit(limit).get();
    }
    public Task<Void> saveLog(@NonNull DailyLog log) {
        if (log.getId() != null && !log.getId().isEmpty()) {
            return dailyLogsRef.document(log.getId()).set(log);
        }
        return dailyLogsRef.add(log).continueWith(task -> null);
    }
    public Task<Void> updateLog(@NonNull DailyLog log) {
        return dailyLogsRef.document(log.getId()).set(log);
    }
}
