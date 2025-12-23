package com.example.gestion_rendez_vous;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class activity_edit_profile extends AppCompatActivity {

    private TextInputEditText editName, editEmail;
    private TextInputEditText editAge, editHealthStatus;
    private TextInputEditText editNewPassword, editConfirmPassword;

    private MaterialButton buttonUpdateProfile;
    private MaterialButton buttonUpdateHealth;
    private MaterialButton buttonChangePassword;

    private DatabaseHelper dbHelper;
    private int currentUserId;
    private User loadedUser; // <<< NOUVEAU : Stocker l'objet utilisateur chargé

    // Constante pour les SharedPreferences
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "userId";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        dbHelper = new DatabaseHelper(this);
        currentUserId = getCurrentUserId();

        if (currentUserId == -1) {
            Toast.makeText(this, "Erreur: Utilisateur non connecté.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initViews();
        loadUserProfile();
        setupListeners();
    }

    private void initViews() {
        // Section 1 : Profil de base
        editName = findViewById(R.id.edit_name);
        editEmail = findViewById(R.id.edit_email);
        buttonUpdateProfile = findViewById(R.id.button_update_profile);

        // Section 2 : Santé
        editAge = findViewById(R.id.edit_age);
        editHealthStatus = findViewById(R.id.edit_health_status);
        buttonUpdateHealth = findViewById(R.id.button_update_health);

        // Section 3 : Mot de passe
        editNewPassword = findViewById(R.id.edit_new_password);
        editConfirmPassword = findViewById(R.id.edit_confirm_password);
        buttonChangePassword = findViewById(R.id.button_change_password);
    }

    private int getCurrentUserId() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt(KEY_USER_ID, -1);
    }

    private void loadUserProfile() {
        loadedUser = dbHelper.getUserById(currentUserId); // Charger dans la variable de classe

        if (loadedUser != null) {
            editName.setText(loadedUser.getName());
            editEmail.setText(loadedUser.getEmail());

            // Charger les infos de santé
            if (loadedUser.getAge() > 0) {
                editAge.setText(String.valueOf(loadedUser.getAge()));
            }
            editHealthStatus.setText(loadedUser.getHealthStatus());

        } else {
            Toast.makeText(this, "Erreur: Profil introuvable.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupListeners() {
        buttonUpdateProfile.setOnClickListener(v -> updateProfile());
        buttonUpdateHealth.setOnClickListener(v -> updateHealthInfo());
        buttonChangePassword.setOnClickListener(v -> changePassword());
    }

    // Gère la mise à jour du Nom et de l'Email SEULEMENT
    private void updateProfile() {
        if (loadedUser == null) return;

        String newName = editName.getText().toString().trim();
        String newEmail = editEmail.getText().toString().trim();

        if (TextUtils.isEmpty(newName) || TextUtils.isEmpty(newEmail)) {
            Toast.makeText(this, "Le nom et l'email sont requis.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Appel à la méthode updateUser, en passant les infos de santé stockées
        boolean success = dbHelper.updateUser(
                currentUserId,
                newName,
                newEmail,
                loadedUser.getAge(),
                loadedUser.getHealthStatus()
        );

        if (success) {
            // Mettre à jour  pour les prochaines mises à jour
            loadedUser.setName(newName);
            loadedUser.setEmail(newEmail);

            Toast.makeText(this, "✅ Coordonnées mises à jour avec succès!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "❌ Erreur de mise à jour. L'email est peut-être déjà utilisé.", Toast.LENGTH_LONG).show();
        }
    }

    // Gère la mise à jour de l'Âge et de l'État de Santé SEULEMENT
    private void updateHealthInfo() {
        if (loadedUser == null) return;

        String ageText = editAge.getText().toString().trim();
        String healthStatus = editHealthStatus.getText().toString().trim();

        int newAge = 0;
        if (!ageText.isEmpty()) {
            try {
                newAge = Integer.parseInt(ageText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Veuillez entrer un âge valide.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Appel à la méthode updateUser, en passant le Nom et l'Email stockés
        boolean success = dbHelper.updateUser(
                currentUserId,
                loadedUser.getName(),
                loadedUser.getEmail(),
                newAge,
                healthStatus
        );

        if (success) {
            loadedUser.setAge(newAge);
            loadedUser.setHealthStatus(healthStatus);

            Toast.makeText(this, "✅ Informations de santé mises à jour!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "❌ Erreur de mise à jour des informations de santé.", Toast.LENGTH_LONG).show();
        }
    }


    // Gestion du changement de mot de passe (Reste inchangé)
    private void changePassword() {
        String newPassword = editNewPassword.getText().toString();
        String confirmPassword = editConfirmPassword.getText().toString();

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir les deux champs de mot de passe.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Les mots de passe ne correspondent pas.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPassword.length() < 6) {
            Toast.makeText(this, "Le mot de passe doit contenir au moins 6 caractères.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.updatePassword(currentUserId, newPassword);

        if (success) {
            Toast.makeText(this, "✅ Mot de passe changé avec succès!", Toast.LENGTH_LONG).show();
            editNewPassword.setText("");
            editConfirmPassword.setText("");
        } else {
            Toast.makeText(this, "❌ Échec du changement de mot de passe.", Toast.LENGTH_SHORT).show();
        }
    }
}