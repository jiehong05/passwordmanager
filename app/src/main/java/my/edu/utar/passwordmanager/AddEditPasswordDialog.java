package my.edu.utar.passwordmanager;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

public class AddEditPasswordDialog {

    public interface OnSaveListener {
        void onSave(PasswordEntry entry);
    }

    public static void show(Context context, PasswordEntry existingEntry, OnSaveListener listener) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_edit_password, null);

        TextView tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
        EditText etSiteName = view.findViewById(R.id.etSiteName);
        EditText etUsername = view.findViewById(R.id.etUsername);
        EditText etPassword = view.findViewById(R.id.etPassword);
        EditText etConfirmPassword = view.findViewById(R.id.etConfirmPassword);
        EditText etNote = view.findViewById(R.id.etNote);
        CheckBox cbFavorite = view.findViewById(R.id.cbFavorite);
        ImageButton btnTogglePassword = view.findViewById(R.id.btnTogglePassword);
        ImageButton btnGeneratePassword = view.findViewById(R.id.btnGeneratePassword);

        boolean[] isVisible = {false};

        if (existingEntry != null) {
            tvDialogTitle.setText("Edit Password Entry");
            etSiteName.setText(existingEntry.getSiteName());
            etUsername.setText(existingEntry.getUsername());
            etPassword.setText(existingEntry.getPassword());
            etConfirmPassword.setText(existingEntry.getPassword());
            etNote.setText(existingEntry.getNote());
            cbFavorite.setChecked(existingEntry.getFavorite() == 1);
        } else {
            tvDialogTitle.setText("Add New Password");
        }

        btnTogglePassword.setOnClickListener(v -> {
            if (isVisible[0]) {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            } else {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            }
            etPassword.setSelection(etPassword.getText().length());
            etConfirmPassword.setSelection(etConfirmPassword.getText().length());
            isVisible[0] = !isVisible[0];
        });

        btnGeneratePassword.setOnClickListener(v -> {
            String generated = generateSimplePassword();
            etPassword.setText(generated);
            etConfirmPassword.setText(generated);
            Toast.makeText(context, "Password generated", Toast.LENGTH_SHORT).show();
        });

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String site = etSiteName.getText().toString().trim();
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();
            String note = etNote.getText().toString().trim();
            int favorite = cbFavorite.isChecked() ? 1 : 0;

            if (site.isEmpty()) {
                etSiteName.setError("Site name is required");
                return;
            }

            if (username.isEmpty()) {
                etUsername.setError("Username is required");
                return;
            }

            if (password.isEmpty()) {
                etPassword.setError("Password is required");
                return;
            }

            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                return;
            }

            PasswordEntry entry;
            if (existingEntry != null) {
                entry = new PasswordEntry(existingEntry.getId(), site, username, password, note, favorite);
            } else {
                entry = new PasswordEntry(site, username, password, note, favorite);
            }

            listener.onSave(entry);
            dialog.dismiss();
        }));

        dialog.show();
    }

    private static String generateSimplePassword() {
        return "Safe@" + (1000 + (int)(Math.random() * 9000));
    }
}