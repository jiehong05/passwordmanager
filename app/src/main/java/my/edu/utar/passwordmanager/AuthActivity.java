package my.edu.utar.passwordmanager;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AuthActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "vault_prefs";
    public static final String KEY_MASTER_PIN = "master_pin";
    public static final String KEY_SECURITY_QUESTION = "security_question";
    public static final String KEY_SECURITY_ANSWER = "security_answer";

    private TextView tvAuthTitle;
    private TextView tvAuthSubtitle;
    private TextView tvForgotPin;
    private EditText etPin;
    private EditText etConfirmPin;
    private EditText etSecurityQuestion;
    private EditText etSecurityAnswer;
    private Button btnAuthAction;

    private SharedPreferences preferences;
    private boolean isSetupMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        tvAuthTitle = findViewById(R.id.tvAuthTitle);
        tvAuthSubtitle = findViewById(R.id.tvAuthSubtitle);
        tvForgotPin = findViewById(R.id.tvForgotPin);
        etPin = findViewById(R.id.etPin);
        etConfirmPin = findViewById(R.id.etConfirmPin);
        etSecurityQuestion = findViewById(R.id.etSecurityQuestion);
        etSecurityAnswer = findViewById(R.id.etSecurityAnswer);
        btnAuthAction = findViewById(R.id.btnAuthAction);

        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedPin = preferences.getString(KEY_MASTER_PIN, "");

        isSetupMode = savedPin.isEmpty();
        setupScreen();

        btnAuthAction.setOnClickListener(v -> {
            if (isSetupMode) {
                setupNewPinAndRecovery();
            } else {
                unlockApp();
            }
        });

        tvForgotPin.setOnClickListener(v -> {
            if (!isSetupMode) {
                showForgotPinDialog();
            }
        });
    }

    private void setupScreen() {
        etPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        etConfirmPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);

        if (isSetupMode) {
            tvAuthTitle.setText("Set Master PIN");
            tvAuthSubtitle.setText("Create a PIN and recovery question to protect your vault");
            etConfirmPin.setVisibility(EditText.VISIBLE);
            etSecurityQuestion.setVisibility(EditText.VISIBLE);
            etSecurityAnswer.setVisibility(EditText.VISIBLE);
            tvForgotPin.setVisibility(TextView.GONE);
            btnAuthAction.setText("Save PIN");
        } else {
            tvAuthTitle.setText("Unlock VaultKey");
            tvAuthSubtitle.setText("Enter your PIN to access your passwords");
            etConfirmPin.setVisibility(EditText.GONE);
            etSecurityQuestion.setVisibility(EditText.GONE);
            etSecurityAnswer.setVisibility(EditText.GONE);
            tvForgotPin.setVisibility(TextView.VISIBLE);
            btnAuthAction.setText("Unlock");
        }
    }

    private void setupNewPinAndRecovery() {
        String pin = etPin.getText().toString().trim();
        String confirmPin = etConfirmPin.getText().toString().trim();
        String question = etSecurityQuestion.getText().toString().trim();
        String answer = etSecurityAnswer.getText().toString().trim();

        if (pin.length() < 4) {
            etPin.setError("PIN must be at least 4 digits");
            return;
        }

        if (!pin.equals(confirmPin)) {
            etConfirmPin.setError("PIN does not match");
            return;

        }

        if (question.isEmpty()) {
            etSecurityQuestion.setError("Security question is required");
            return;
        }

        if (answer.isEmpty()) {
            etSecurityAnswer.setError("Security answer is required");
            return;
        }

        preferences.edit()
                .putString(KEY_MASTER_PIN, pin)
                .putString(KEY_SECURITY_QUESTION, question)
                .putString(KEY_SECURITY_ANSWER, answer.toLowerCase())
                .apply();

        Toast.makeText(this, "Master PIN and recovery question saved", Toast.LENGTH_SHORT).show();
        openMainActivity();
    }

    private void unlockApp() {
        String pin = etPin.getText().toString().trim();
        String savedPin = preferences.getString(KEY_MASTER_PIN, "");

        if (pin.equals(savedPin)) {
            openMainActivity();
        } else {
            Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
        }
    }

    private void showForgotPinDialog() {
        String savedQuestion = preferences.getString(KEY_SECURITY_QUESTION, "");

        if (savedQuestion.isEmpty()) {
            Toast.makeText(this, "No recovery question found", Toast.LENGTH_SHORT).show();
            return;
        }

        final EditText etAnswerInput = new EditText(this);
        etAnswerInput.setHint("Enter your answer");
        etAnswerInput.setPadding(40, 30, 40, 30);

        new AlertDialog.Builder(this)
                .setTitle("Recover PIN")
                .setMessage(savedQuestion)
                .setView(etAnswerInput)
                .setPositiveButton("Submit", (dialog, which) -> {
                    String enteredAnswer = etAnswerInput.getText().toString().trim().toLowerCase();
                    String savedAnswer = preferences.getString(KEY_SECURITY_ANSWER, "");

                    if (enteredAnswer.equals(savedAnswer)) {
                        showResetPinDialog();
                    } else {
                        Toast.makeText(AuthActivity.this, "Wrong answer", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showResetPinDialog() {
        final EditText etNewPin = new EditText(this);
        etNewPin.setHint("Enter new PIN");
        etNewPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        etNewPin.setPadding(40, 20, 40, 20);

        final EditText etConfirmNewPin = new EditText(this);
        etConfirmNewPin.setHint("Confirm new PIN");
        etConfirmNewPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        etConfirmNewPin.setPadding(40, 20, 40, 20);

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);
        layout.addView(etNewPin);
        layout.addView(etConfirmNewPin);

        new AlertDialog.Builder(this)
                .setTitle("Set New PIN")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newPin = etNewPin.getText().toString().trim();
                    String confirmNewPin = etConfirmNewPin.getText().toString().trim();

                    if (newPin.length() < 4) {
                        Toast.makeText(AuthActivity.this, "PIN must be at least 4 digits", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!newPin.equals(confirmNewPin)) {
                        Toast.makeText(AuthActivity.this, "PIN does not match", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    preferences.edit().putString(KEY_MASTER_PIN, newPin).apply();
                    Toast.makeText(AuthActivity.this, "PIN reset successful", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openMainActivity() {
        startActivity(new Intent(AuthActivity.this, MainActivity.class));
        finish();
    }
}