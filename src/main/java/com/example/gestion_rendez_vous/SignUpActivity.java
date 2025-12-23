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
import android.widget.TextView;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText editTextName, editTextEmail, editTextPassword, editTextConfirmPassword;
    private TextInputLayout layoutEmail, layoutPassword, layoutConfirmPassword;
    private Button buttonSignUp;
    private TextView textViewLoginLink;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // Initialisation de DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // Initialisation des vues
        editTextName = findViewById(R.id.edit_text_name);
        editTextEmail = findViewById(R.id.edit_text_email_signup);
        editTextPassword = findViewById(R.id.edit_text_password_signup);
        editTextConfirmPassword = findViewById(R.id.edit_text_confirm_password);
        layoutEmail = findViewById(R.id.text_input_layout_email_signup);
        layoutPassword = findViewById(R.id.text_input_layout_password_signup);
        layoutConfirmPassword = findViewById(R.id.text_input_layout_confirm_password);
        buttonSignUp = findViewById(R.id.button_signup);
        textViewLoginLink = findViewById(R.id.text_view_login_link);

        // Listener pour le bouton S'inscrire
        buttonSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptSignUp();
            }
        });

        // Listener pour le lien "Déjà un compte ? Connectez-vous"
        textViewLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Redirection vers LoginActivity
                startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    private void attemptSignUp() {
        // Nettoyer les erreurs précédentes
        editTextName.setError(null);
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutConfirmPassword.setError(null);

        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString();
        String confirmPassword = editTextConfirmPassword.getText().toString();
        boolean isValid = true;

        // Validation des champs
        if (TextUtils.isEmpty(name)) {
            editTextName.setError("Le nom est requis.");
            isValid = false;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("Entrez un email valide.");
            isValid = false;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            layoutPassword.setError("Le mot de passe doit contenir au moins 6 caractères.");
            isValid = false;
        }

        if (!password.equals(confirmPassword)) {
            layoutConfirmPassword.setError("Les mots de passe ne correspondent pas.");
            isValid = false;
        }

        if (isValid) {
            performSignUp(name, email, password);
        }
    }

    private void performSignUp(String name, String email, String password) {
        // Vérifier si l'email existe déjà dans la base de données
        if (dbHelper.isEmailExists(email)) {
            layoutEmail.setError("Cet email est déjà utilisé. Veuillez en choisir un autre.");
            return;
        }

        // Ajouter l'utilisateur à la base de données
        boolean isInserted = dbHelper.addUser(name, email, password);

        if (isInserted) {
            Toast.makeText(this, "Compte créé avec succès pour " + name + "!", Toast.LENGTH_LONG).show();

            // Optionnel : Sauvegarder aussi dans SharedPreferences pour compatibilité
            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(email + "_password", password);
            editor.putString("current_user_email", email);
            editor.putString("current_user_name", name);
            editor.apply();

            // Récupérer l'utilisateur pour passer les informations
            User user = dbHelper.getUserByEmail(email);
            if (user != null) {
                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                intent.putExtra("USER_ID", user.getId());
                intent.putExtra("USER_NAME", user.getName());
                intent.putExtra("USER_EMAIL", user.getEmail());
                startActivity(intent);
                finish();
            } else {
                // Fallback si la récupération échoue
                startActivity(new Intent(SignUpActivity.this, MainActivity.class));
                finish();
            }
        } else {
            Toast.makeText(this, "Erreur lors de la création du compte. Veuillez réessayer.", Toast.LENGTH_SHORT).show();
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