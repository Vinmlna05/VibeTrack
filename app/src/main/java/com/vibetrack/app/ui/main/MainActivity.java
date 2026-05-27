package com.vibetrack.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vibetrack.app.R;
import com.vibetrack.app.ui.auth.LoginActivity;
import com.vibetrack.app.ui.home.HomeFragment;
import com.vibetrack.app.ui.insights.InsightsFragment;
import com.vibetrack.app.ui.profil.ProfilFragment;
import com.vibetrack.app.ui.quicklog.QuickLogFragment;
import com.vibetrack.app.ui.riwayat.RiwayatFragment;
import com.vibetrack.app.utils.DateFormatter;
import com.vibetrack.app.utils.FirebaseConstants;
public class MainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;
    private FragmentManager fragmentManager;
    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        View rootView = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        fragmentManager = getSupportFragmentManager();
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(this::onNavItemSelected);

        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
        checkTodayLog();
    }
    @Override
    protected void onStart() {
        super.onStart();
        // Memastikan pengguna masih terautentikasi saat aplikasi dibuka kembali
        if (mAuth.getCurrentUser() == null) {
            navigateToLogin();
        }
    }
    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
    private void checkTodayLog() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;
        firestore.collection(FirebaseConstants.COLLECTION_DAILY_LOGS)
                .whereEqualTo(FirebaseConstants.FIELD_USER_ID, currentUser.getUid())
                .whereEqualTo(FirebaseConstants.FIELD_DATE_STRING, DateFormatter.toDateString())
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) return;
                    boolean hasLog = snapshot != null && !snapshot.isEmpty();
                    updateQuickLogIcon(hasLog);
                });
    }
    private void updateQuickLogIcon(boolean hasLog) {
        Menu menu = bottomNavigationView.getMenu();
        MenuItem quickLogItem = menu.findItem(R.id.nav_quick_log);
        if (quickLogItem != null) {
            quickLogItem.setIcon(hasLog ? R.drawable.ic_edit : R.drawable.ic_add);
        }
    }
    private boolean onNavItemSelected(MenuItem item) {
        Fragment fragment = null;
        int itemId = item.getItemId();

        if (itemId == R.id.nav_home) {
            fragment = new HomeFragment();
        } else if (itemId == R.id.nav_insights) {
            fragment = new InsightsFragment();
        } else if (itemId == R.id.nav_quick_log) {
            fragment = new QuickLogFragment();
        } else if (itemId == R.id.nav_riwayat) {
            fragment = new RiwayatFragment();
        } else if (itemId == R.id.nav_profil) {
            fragment = new ProfilFragment();
        }
        if (fragment != null) {
            fragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}
