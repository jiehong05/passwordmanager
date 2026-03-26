package my.edu.utar.passwordmanager;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements PasswordAdapter.OnItemActionListener {

    private RecyclerView recyclerView;
    private SearchView searchView;
    private Button btnAddPassword;
    private TextView tvEmptyState;
    private TextView tvEntryCount;

    private DatabaseHelper databaseHelper;
    private PasswordAdapter adapter;
    private ArrayList<PasswordEntry> passwordList;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences(AuthActivity.PREFS_NAME, MODE_PRIVATE);
        String savedPin = preferences.getString(AuthActivity.KEY_MASTER_PIN, "");

        if (savedPin.isEmpty()) {
            startActivity(new Intent(MainActivity.this, AuthActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerViewPasswords);
        searchView = findViewById(R.id.searchView);
        btnAddPassword = findViewById(R.id.btnAddPassword);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        tvEntryCount = findViewById(R.id.tvEntryCount);

        databaseHelper = new DatabaseHelper(this);
        databaseHelper.preloadSampleDataIfEmpty();

        passwordList = new ArrayList<>();
        adapter = new PasswordAdapter(passwordList, this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadEntries("");

        btnAddPassword.setOnClickListener(v ->
                AddEditPasswordDialog.show(MainActivity.this, null, entry -> {
                    long result = databaseHelper.insertEntry(entry);
                    if (result != -1) {
                        Toast.makeText(MainActivity.this, "Entry saved", Toast.LENGTH_SHORT).show();
                        loadEntries(searchView.getQuery().toString());
                    } else {
                        Toast.makeText(MainActivity.this, "Failed to save entry", Toast.LENGTH_SHORT).show();
                    }
                })
        );

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadEntries(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadEntries(newText);
                return true;
            }
        });
    }

    private void loadEntries(String keyword) {
        passwordList = databaseHelper.getAllEntries(keyword);
        adapter.setList(passwordList);

        if (passwordList.isEmpty()) {
            tvEmptyState.setVisibility(TextView.VISIBLE);
            tvEmptyState.setText("No password entries found");
        } else {
            tvEmptyState.setVisibility(TextView.GONE);
        }

        tvEntryCount.setText("Total entries: " + passwordList.size());
        adapter.hideRevealedPassword();
    }

    private void authenticateUser(Runnable onSuccess) {
        EditText etPin = new EditText(this);
        etPin.setHint("Enter your master PIN");
        etPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        etPin.setPadding(40, 30, 40, 30);

        new AlertDialog.Builder(this)
                .setTitle("Authentication Required")
                .setMessage("Please enter your PIN to continue.")
                .setView(etPin)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    String enteredPin = etPin.getText().toString().trim();
                    String savedPin = preferences.getString(AuthActivity.KEY_MASTER_PIN, "");

                    if (enteredPin.equals(savedPin)) {
                        onSuccess.run();
                    } else {
                        Toast.makeText(MainActivity.this, "Wrong PIN", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onRevealClick(PasswordEntry entry) {
        authenticateUser(() -> adapter.setRevealedEntryId(entry.getId()));
    }

    @Override
    public void onCopyClick(PasswordEntry entry) {
        authenticateUser(() -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("password", entry.getPassword());

            if (clipboard != null) {
                clipboard.setPrimaryClip(clip);
                Toast.makeText(MainActivity.this, "Password copied", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Clipboard not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEditClick(PasswordEntry entry) {
        authenticateUser(() -> {
            AddEditPasswordDialog.show(this, entry, updatedEntry -> {
                int result = databaseHelper.updateEntry(updatedEntry);
                if (result > 0) {
                    Toast.makeText(MainActivity.this, "Entry updated", Toast.LENGTH_SHORT).show();
                    loadEntries(searchView.getQuery().toString());
                } else {
                    Toast.makeText(MainActivity.this, "Failed to update entry", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    public void onDeleteClick(PasswordEntry entry) {
        authenticateUser(() -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Entry")
                    .setMessage("Are you sure you want to delete " + entry.getSiteName() + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        int result = databaseHelper.deleteEntry(entry.getId());
                        if (result > 0) {
                            Toast.makeText(MainActivity.this, "Entry deleted", Toast.LENGTH_SHORT).show();
                            loadEntries(searchView.getQuery().toString());
                        } else {
                            Toast.makeText(MainActivity.this, "Failed to delete entry", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_lock) {
            startActivity(new Intent(MainActivity.this, AuthActivity.class));
            finish();
            return true;
        } else if (id == R.id.menu_change_pin) {
            showChangePinDialog();
            return true;
        } else if (id == R.id.menu_about) {
            showAboutDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showChangePinDialog() {
        final EditText etNewPin = new EditText(this);
        etNewPin.setHint("Enter new PIN");
        etNewPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        etNewPin.setPadding(40, 30, 40, 30);

        new AlertDialog.Builder(this)
                .setTitle("Change Master PIN")
                .setView(etNewPin)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newPin = etNewPin.getText().toString().trim();
                    if (newPin.length() < 4) {
                        Toast.makeText(this, "PIN must be at least 4 digits", Toast.LENGTH_SHORT).show();
                    } else {
                        preferences.edit().putString(AuthActivity.KEY_MASTER_PIN, newPin).apply();
                        Toast.makeText(this, "PIN updated", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("About VaultKey")
                .setMessage("VaultKey is a simple password manager app developed for UCCD3223 Mobile Applications Development.\n\nFeatures:\n- Add/Edit/Delete passwords\n- Search entries\n- PIN authentication\n- Persistent storage with SQLite")
                .setPositiveButton("OK", null)
                .show();
    }
}