package com.example.nursestimer.ui;

import android.os.Build;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;

import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nursestimer.R;
import com.example.nursestimer.adapter.ActiveTimerAdapter;
import com.example.nursestimer.viewmodel.TimerViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private TimerViewModel timerViewModel;
    private ActiveTimerAdapter activeTimerAdapter;
    private DrawerLayout drawerLayout;
    private Toolbar toolbar;
    private RecyclerView recyclerView;
    private FloatingActionButton addTemplateButton;
    private ScrollView infoContentScroll;
    private TextView infoDescriptionText;
    private TextView infoHighlightText;
    private static final int REQUEST_NOTIFICATIONS = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            Log.d(TAG, "MainActivity iniciada");
            setContentView(R.layout.activity_main);

            timerViewModel = new ViewModelProvider(this).get(TimerViewModel.class);
            toolbar = findViewById(R.id.toolbar);
            recyclerView = findViewById(R.id.recyclerView_active_timers);
            addTemplateButton = findViewById(R.id.fab_add_timer);
            infoContentScroll = findViewById(R.id.scroll_info_content);
            infoDescriptionText = findViewById(R.id.text_info_description);
            infoHighlightText = findViewById(R.id.text_info_highlight);
            infoDescriptionText.setLinksClickable(true);
            infoDescriptionText.setMovementMethod(LinkMovementMethod.getInstance());
            infoHighlightText.setLinksClickable(true);
            infoHighlightText.setMovementMethod(LinkMovementMethod.getInstance());

            setupDrawerMenu();
            requestNotificationPermissionIfNeeded();

            setupActiveTimerRecyclerView();
            addTemplateButton.setOnClickListener(v -> showAddTemplateDialog());

            timerViewModel.getActiveTimers().observe(this, activeTimers -> {
                activeTimerAdapter.setActiveTimers(activeTimers);
            });
        } catch (Exception e) {
            Log.e(TAG, "Erro no onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Erro ao iniciar a aplicação", Toast.LENGTH_LONG).show();
        }
    }

    private void setupDrawerMenu() {
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);

        setSupportActionBar(toolbar);

        ActionBarDrawerToggle drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.menu_inicio,
                R.string.menu_inicio
        );

        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            handleDrawerItemClick(item);
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void handleDrawerItemClick(MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_inicio) {
            showMainTimers();
        } else if (itemId == R.id.nav_quem_somos) {
            showInfoScreen(
                    getString(R.string.menu_quem_somos),
                    getString(R.string.quem_somos_title),
                    getString(R.string.quem_somos_content)
            );
        } else if (itemId == R.id.nav_converse_conosco) {
            showInfoScreen(
                    getString(R.string.menu_converse_conosco),
                    getString(R.string.contact_description),
                    getString(R.string.contact_email)
            );
        } else if (itemId == R.id.nav_termo_privacidade) {
            showSecurityInfoScreen();
        } else if (itemId == R.id.nav_mais_informacoes) {
            showInfoScreen(
                    getString(R.string.menu_mais_informacoes),
                    getString(R.string.more_info_content),
                    getString(R.string.more_info_license)
            );
        }
    }

    private void showMainTimers() {
        toolbar.setTitle(R.string.app_title);
        recyclerView.setVisibility(View.VISIBLE);
        addTemplateButton.setVisibility(View.VISIBLE);
        infoContentScroll.setVisibility(View.GONE);
    }

    private void showInfoScreen(String title, String description, String highlight) {
        toolbar.setTitle(title);
        recyclerView.setVisibility(View.GONE);
        addTemplateButton.setVisibility(View.GONE);
        infoContentScroll.setVisibility(View.VISIBLE);
        infoHighlightText.setVisibility(View.VISIBLE);
        infoDescriptionText.setBackground(null);
        infoDescriptionText.setPadding(0, 0, 0, 0);
        infoDescriptionText.setText(description);
        
        // Compatibilidade com diferentes versões do Android
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            infoHighlightText.setText(Html.fromHtml(highlight, Html.FROM_HTML_MODE_LEGACY));
        } else {
            infoHighlightText.setText(Html.fromHtml(highlight));
        }
    }

    private void showSecurityInfoScreen() {
        toolbar.setTitle(R.string.menu_termo_privacidade);
        recyclerView.setVisibility(View.GONE);
        addTemplateButton.setVisibility(View.GONE);
        infoContentScroll.setVisibility(View.VISIBLE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            infoDescriptionText.setText(Html.fromHtml(getString(R.string.security_description_with_link), Html.FROM_HTML_MODE_LEGACY));
        } else {
            infoDescriptionText.setText(Html.fromHtml(getString(R.string.security_description_with_link)));
        }

        infoDescriptionText.setBackground(null);
        infoDescriptionText.setPadding(0, 0, 0, 0);
        infoHighlightText.setVisibility(View.GONE);
        infoHighlightText.setText("");
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        );
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackPressedDispatcher().onBackPressed();
        } else {
            super.onBackPressed();
        }
    }

    private void setupActiveTimerRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView_active_timers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        activeTimerAdapter = new ActiveTimerAdapter(this,
                (activeTimer, position) -> timerViewModel.removeActiveTimer(activeTimer, position));
        recyclerView.setAdapter(activeTimerAdapter);
    }

    private void showAddTemplateDialog() {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_template, null);
            builder.setView(view);

            EditText patientNameEditText = view.findViewById(R.id.editText_test_name);
            EditText durationEditText = view.findViewById(R.id.editText_duration);
            Button startTestButton = view.findViewById(R.id.button_start_test);
            ChipGroup chipGroup = view.findViewById(R.id.chip_group);
            Chip hivChip = view.findViewById(R.id.chip_hiv);
                Chip hepatiteBChip = view.findViewById(R.id.chip_hepatite_b);
                Chip hepatiteCChip = view.findViewById(R.id.chip_hepatite_c);
            Chip sifilisChip = view.findViewById(R.id.chip_sifilis);

            if (patientNameEditText == null || durationEditText == null || startTestButton == null || chipGroup == null
                    || hivChip == null || hepatiteBChip == null || hepatiteCChip == null || sifilisChip == null) {
                Toast.makeText(this, "Erro ao abrir formulário", Toast.LENGTH_SHORT).show();
                return;
            }

            configureSelectableChip(hivChip);
                configureSelectableChip(hepatiteBChip);
                configureSelectableChip(hepatiteCChip);
            configureSelectableChip(sifilisChip);

            AlertDialog dialog = builder.show();

            startTestButton.setOnClickListener(v -> {
                String patientName = patientNameEditText.getText().toString().trim();
                String duration = durationEditText.getText().toString().trim();

                java.util.List<Integer> selectedChipIds = chipGroup.getCheckedChipIds();

                if (patientName.isEmpty() || duration.isEmpty() || selectedChipIds.isEmpty()) {
                    Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    int durationInMinutes = Integer.parseInt(duration);

                    for (Integer chipId : selectedChipIds) {
                        Chip selectedChip = view.findViewById(chipId);
                        if (selectedChip != null) {
                            String testType = selectedChip.getText().toString();
                            timerViewModel.startNewTimer(patientName, testType, durationInMinutes);
                        }
                    }
                    dialog.dismiss();
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Tempo inválido", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Erro ao abrir diálogo de novo teste", e);
            Toast.makeText(this, "Não foi possível abrir o formulário", Toast.LENGTH_SHORT).show();
        }
    }

    private void configureSelectableChip(Chip chip) {
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setChecked(false);
        chip.setElevation(2f);

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            chip.setElevation(isChecked ? 10f : 2f);
            chip.setAlpha(isChecked ? 1.0f : 0.92f);
        });
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_NOTIFICATIONS
        );
    }
}
