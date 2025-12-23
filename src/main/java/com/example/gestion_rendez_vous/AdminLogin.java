package com.example.gestion_rendez_vous;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AdminLogin extends AppCompatActivity {

    private TextInputEditText editTextAdminEmail, editTextAdminPassword;
    private TextInputLayout layoutAdminEmail, layoutAdminPassword;
    private Button buttonAdminLogin, buttonBackToUser;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        // Initialisation de DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // Initialisation des vues
        editTextAdminEmail = findViewById(R.id.edit_text_admin_email);
        editTextAdminPassword = findViewById(R.id.edit_text_admin_password);
        layoutAdminEmail = findViewById(R.id.text_input_layout_admin_email);
        layoutAdminPassword = findViewById(R.id.text_input_layout_admin_password);
        buttonAdminLogin = findViewById(R.id.button_admin_login);
        buttonBackToUser = findViewById(R.id.button_back_to_user);

        // Listener pour le bouton de connexion admin
        buttonAdminLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptAdminLogin();
            }
        });

        // Listener pour le bouton "Retour utilisateur"
        buttonBackToUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminLogin.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void attemptAdminLogin() {
        layoutAdminEmail.setError(null);
        layoutAdminPassword.setError(null);

        String email = editTextAdminEmail.getText().toString().trim();
        String password = editTextAdminPassword.getText().toString();
        boolean isValid = true;

        // Validation des champs
        if (TextUtils.isEmpty(email)) {
            layoutAdminEmail.setError("L'email administrateur est requis.");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutAdminEmail.setError("Entrez un email valide.");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            layoutAdminPassword.setError("Le mot de passe est requis.");
            isValid = false;
        }

        if (isValid) {
            performAdminLogin(email, password);
        }
    }

    private void performAdminLogin(String email, String password) {
        // Vérifier dans la base de données si c'est un administrateur
        if (dbHelper.checkAdmin(email, password)) {
            // Récupérer les informations administrateur
            User admin = dbHelper.getUserByEmail(email);

            if (admin != null) {
                Toast.makeText(this, "Connexion administrateur réussie.", Toast.LENGTH_LONG).show();

                // Sauvegarder les infos admin dans SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("current_user_email", admin.getEmail());
                editor.putString("current_user_name", admin.getName());
                editor.putInt("current_user_id", admin.getId());
                editor.putString("current_user_type", "admin");
                editor.apply();

                // Redirection vers le dashboard admin
                Intent intent = new Intent(AdminLogin.this, AdminDashboardActivity.class);
                intent.putExtra("USER_ID", admin.getId());
                intent.putExtra("USER_NAME", admin.getName());
                intent.putExtra("USER_EMAIL", admin.getEmail());
                startActivity(intent);
                finish();
            }
        } else {
            // Vérifier les identifiants admin par défaut (pour compatibilité)
            if ("admin@psychiatre.com".equals(email) && "admin123".equals(password)) {
                Toast.makeText(this, "Connexion administrateur réussie.", Toast.LENGTH_LONG).show();

                // Sauvegarder dans SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("current_user_email", email);
                editor.putString("current_user_name", "Administrateur");
                editor.putString("current_user_type", "admin");
                editor.apply();

                // Redirection vers le dashboard admin
                Intent intent = new Intent(AdminLogin.this, AdminDashboardActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Identifiants administrateur invalides.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Fermer la connexion à la base de données
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}