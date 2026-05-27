package com.vibetrack.app.ui.profil;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.vibetrack.app.data.model.User;
import com.vibetrack.app.utils.FirebaseConstants;

import java.util.HashMap;
import java.util.Map;
public class ProfilViewModel extends ViewModel {
    private final FirebaseFirestore firestore;
    private final FirebaseAuth auth;
    private final FirebaseStorage storage;
    private final MutableLiveData<User> userData = new MutableLiveData<>();
    private final MutableLiveData<String> userEmail = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> saveResult = new MutableLiveData<>(null);
    public ProfilViewModel() {
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        storage = FirebaseStorage.getInstance();
    }
    public LiveData<User> getUserData() { return userData; }
    public LiveData<String> getUserEmail() { return userEmail; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getSaveResult() { return saveResult; }
    public void loadProfile() {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) return;
        userEmail.setValue(firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "");
        isLoading.setValue(true);
        firestore.collection(FirebaseConstants.COLLECTION_USERS)
                .document(firebaseUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    isLoading.setValue(false);
                    User user;
                    if (documentSnapshot.exists()) {
                        user = documentSnapshot.toObject(User.class);
                        if (user == null) {
                            user = createDefaultUser(firebaseUser);
                        } else {
                            user.setUid(firebaseUser.getUid());
                        }
                    } else {
                        user = createDefaultUser(firebaseUser);
                        firestore.collection(FirebaseConstants.COLLECTION_USERS)
                                .document(firebaseUser.getUid())
                                .set(user);
                    }
                    userData.setValue(user);
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    userData.setValue(createDefaultUser(firebaseUser));
                });
    }
    public void uploadAndSaveProfile(@NonNull String name, @NonNull Uri imageUri, @NonNull String bio) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) return;
        isLoading.setValue(true);
        String uid = firebaseUser.getUid();
        StorageReference storageRef = storage.getReference().child("avatars/" + uid + ".jpg");
        storageRef.putFile(imageUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful()) {
                        throw task.getException();
                    }
                    return storageRef.getDownloadUrl();
                })
                .addOnSuccessListener(downloadUri -> {
                    saveProfile(name, downloadUri.toString(), bio);
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    saveResult.setValue(false);
                });
    }
    public void saveProfile(@NonNull String name, String photoUrl, @NonNull String bio) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) return;
        String uid = firebaseUser.getUid();
        isLoading.setValue(true);
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name.trim());
        updates.put("photoUrl", photoUrl != null ? photoUrl.trim() : "");
        updates.put("bio", bio.trim());
        User currentUser = userData.getValue();
        long createdAt = (currentUser != null && currentUser.getCreatedAt() > 0) 
                ? currentUser.getCreatedAt() : System.currentTimeMillis();
        updates.put("createdAt", createdAt);
        firestore.collection(FirebaseConstants.COLLECTION_USERS)
                .document(uid)
                .set(updates)
                .addOnSuccessListener(aVoid -> {
                    isLoading.setValue(false);
                    User updated = new User(uid, name.trim(), (String) updates.get("photoUrl"),
                            bio.trim(), createdAt);
                    userData.setValue(updated);
                    saveResult.setValue(true);
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    saveResult.setValue(false);
                });
    }
    public void resetSaveResult() {
        saveResult.setValue(null);
    }
    public void logout() {
        auth.signOut();
    }
    private User createDefaultUser(FirebaseUser firebaseUser) {
        String name = firebaseUser.getDisplayName() != null ? firebaseUser.getDisplayName() : "Pengguna";
        String photo = firebaseUser.getPhotoUrl() != null ? firebaseUser.getPhotoUrl().toString() : "";
        return new User(firebaseUser.getUid(), name, photo, "", System.currentTimeMillis());
    }
}
