package com.example.gestion_rendez_vous;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class AdminViewDataActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private AdminPagerAdapter pagerAdapter;

    // Titres des onglets (doit correspondre à l'ordre dans AdminPagerAdapter)
    private final String[] tabTitles = new String[]{"Rendez-vous", "Patients", "Statistiques"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Assurez-vous que ce layout existe et contient un TabLayout et un ViewPager2
        setContentView(R.layout.activity_admin_view_data);

        tabLayout = findViewById(R.id.admin_tab_layout);
        viewPager = findViewById(R.id.admin_view_pager);

        // Initialisation de l'adaptateur
        pagerAdapter = new AdminPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        // Lier le TabLayout au ViewPager2 en utilisant les titres
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(tabTitles[position])
        ).attach();
    }
}