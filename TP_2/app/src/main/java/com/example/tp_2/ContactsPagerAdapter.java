package com.example.tp_2;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import java.util.List;

public class ContactsPagerAdapter extends FragmentStateAdapter {

    private List<Contact> contacts;

    public ContactsPagerAdapter(@NonNull FragmentActivity fragmentActivity, List<Contact> contacts) {
        super(fragmentActivity);
        this.contacts = contacts;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return new ContactFragment(contacts.get(position));
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }
}
