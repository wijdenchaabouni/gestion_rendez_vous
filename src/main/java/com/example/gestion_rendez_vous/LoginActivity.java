package com.example.gestion_rendez_vous;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText editTextEmail, editTextPassword;
    private TextInputLayout layoutEmail, layoutPassword;
    private Button buttonLogin;
    private TextView textViewSignUpLink, textViewAdminLink;
    private DatabaseHelper dbHelper;

    // Constantes synchronisées avec activity_edit_profile
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "userId"; // Utilisation de la clé simple 'userId'

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        editTextEmail = findViewById(R.id.edit_text_email);
        editTextPassword = findViewById(R.id.edit_text_password);
        layoutEmail = findViewById(R.id.text_input_layout_email);
        layoutPassword = findViewById(R.id.text_input_layout_password);
        buttonLogin = findViewById(R.id.button_login);
        textViewSignUpLink = findViewById(R.id.text_view_signup_link);
        textViewAdminLink = findViewById(R.id.text_view_admin_link);

        setupAdditionalViews();

        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        // Configuration des listeners pour les liens (s'ils existent dans le XML)
        if (textViewSignUpLink != null) {
            textViewSignUpLink.setOnClickListener(this::onSignUpClick);
        }
        if (textViewAdminLink != null) {
            textViewAdminLink.setOnClickListener(this::onAdminLoginClick);
        }
    }

    private void setupAdditionalViews() {
        // Logique de configuration des vues supplémentaires
    }

    private void attemptLogin() {
        layoutEmail.setError(null);
        layoutPassword.setError(null);

        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString();
        boolean isValid = true;

        if (TextUtils.isEmpty(email)) {
            layoutEmail.setError("L'email est requis.");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("Entrez un email valide.");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            layoutPassword.setError("Le mot de passe est requis.");
            isValid = false;
        }

        if (isValid) {
            performLogin(email, password);
        }
    }

    private void performLogin(String email, String password) {

        // 1. Récupérer l'utilisateur par email (c'est plus efficace que checkUser puis getUserByEmail)
        User user = dbHelper.getUserByEmail(email);

        if (user != null && user.getPassword().equals(password)) {
            // Utilisateur trouvé et mot de passe correspondant

            if ("admin".equals(user.getUserType())) {
                Toast.makeText(this, "Veuillez utiliser la connexion administrateur.", Toast.LENGTH_LONG).show();
                return;
            }

            // ----------------------------------------------------
            // 🚨 CORRECTION CLÉ : Enregistrement de l'ID utilisateur
            // ----------------------------------------------------
            SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();

            // On enregistre l'ID avec la clé "userId", utilisée par EditProfileActivity
            editor.putInt(KEY_USER_ID, user.getId());

            // Vous pouvez garder les autres pour la clarté, mais "userId" est la clé
            editor.putString("current_user_email", user.getEmail());
            editor.putString("current_user_name", user.getName());
            editor.putString("current_user_type", user.getUserType());

            editor.apply();

            Toast.makeText(this, "Connexion réussie. Bienvenue " + user.getName() + "!", Toast.LENGTH_LONG).show();

            // Redirection vers MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("USER_EMAIL", user.getEmail());
            startActivity(intent);
            finish();

        } else {
            // 2. Échec de la connexion (Gérer l'ancienne logique de migration/compatibilité si nécessaire)

            // --- Logique de migration ancienne (peut être supprimée si la migration est finie) ---
            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            String storedPassword = sharedPreferences.getString(email + "_password", null);

            if (storedPassword != null && storedPassword.equals(password)) {
                // Migration : créer l'utilisateur dans la base de données
                String userName = "Utilisateur";
                dbHelper.addUser(userName, email, password);

                Toast.makeText(this, "Connexion réussie (Migrée).", Toast.LENGTH_LONG).show();

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
                return;
            }
            // ---------------------------------------------------------------------------------

            Toast.makeText(this, "Identifiants invalides. Veuillez vous inscrire.", Toast.LENGTH_LONG).show();
        }
    }

    public void onSignUpClick(View view) {
        Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
        startActivity(intent);
    }

    public void onAdminLoginClick(View view) {
        Intent intent = new Intent(LoginActivity.this, AdminLogin.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}