package com.vibetrack.app.data.repository;
import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
public class AuthRepository {
    private final FirebaseAuth firebaseAuth;
    public AuthRepository() {
        firebaseAuth = FirebaseAuth.getInstance();
    }
    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }
    public Task<AuthResult> login(String email, String password) {
        return firebaseAuth.signInWithEmailAndPassword(email, password);
    }
    public Task<AuthResult> register(String email, String password) {
        return firebaseAuth.createUserWithEmailAndPassword(email, password);
    }
    public void updateDisplayName(@NonNull String displayName) {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null) {
            com.google.firebase.auth.UserProfileChangeRequest profileUpdates =
                    new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                            .setDisplayName(displayName)
                            .build();
            user.updateProfile(profileUpdates);
        }
    }
    public void logout() {
        firebaseAuth.signOut();
    }
}
