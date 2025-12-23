package com.example.gestion_rendez_vous;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class AdminPagerAdapter extends FragmentStateAdapter {
    private static final int NUM_TABS = 3; // RV, Patients, Stats
    public AdminPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new AppointmentsFragment();
            case 1:
                return new PatientsFragment();
            case 2:
                return new StatisticsFragment();
            default:
                return new AppointmentsFragment();
        }
    }
    @Override
    public int getItemCount() {
        return NUM_TABS;
    }
}