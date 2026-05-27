package com.vibetrack.app.ui.riwayat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.vibetrack.app.data.model.DailyLog;
import com.vibetrack.app.utils.FirebaseConstants;

import java.util.ArrayList;
import java.util.List;
public class RiwayatViewModel extends ViewModel {
    private final FirebaseFirestore firestore;
    private final FirebaseAuth auth;
    private final MutableLiveData<List<DailyLog>> logs = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public RiwayatViewModel() {
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }
    public LiveData<List<DailyLog>> getLogs() { return logs; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public void loadLogs() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        isLoading.setValue(true);
        firestore.collection(FirebaseConstants.COLLECTION_DAILY_LOGS)
                .whereEqualTo(FirebaseConstants.FIELD_USER_ID, user.getUid())
                .orderBy(FirebaseConstants.FIELD_TIMESTAMP, Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    isLoading.setValue(false);
                    if (e != null || snapshot == null) return;
                    List<DailyLog> result = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        DailyLog log = doc.toObject(DailyLog.class);
                        if (log != null) {
                            log.setId(doc.getId());
                            result.add(log);
                        }
                    }
                    logs.setValue(result);
                });
    }
}
