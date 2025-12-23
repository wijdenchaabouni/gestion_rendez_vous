package com.example.gestion_rendez_vous;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView welcomeTextView;
    private View newAppointmentCard;
    private View profileCard;
    private Button logoutButton;

    private String userName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("USER_EMAIL")) {
            String email = intent.getStringExtra("USER_EMAIL");

            if (email.contains("@")) {
                this.userName = email.substring(0, email.indexOf('@'));
            } else {
                this.userName = email;
            }
        }

        updateWelcomeMessage();
        setupClickListeners();
    }


    private void initializeViews() {

        welcomeTextView = findViewById(R.id.text_view_welcome);
        newAppointmentCard = findViewById(R.id.card_view_new_appointment);
        profileCard = findViewById(R.id.card_view_profile);
        logoutButton = findViewById(R.id.button_logout);
    }
    private void updateWelcomeMessage() {
        String welcomeText = getString(R.string.welcome_message, userName);
        welcomeTextView.setText(welcomeText);
    }
    private void setupClickListeners() {
        newAppointmentCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, priseActivity.class);
                startActivity(intent);
            }
        });

        profileCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, activity_edit_profile.class);
                startActivity(intent);
            }
        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Déconnexion...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}