package com.my.mytodo.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.my.mytodo.R;

public class ProfileFragment extends Fragment {

    private static final String PREFS_NAME = "mytodo_prefs";
    private static final String KEY_USER_NAME = "user_name";

    private TextView tvUserName;
    private TextView tvUserInitial;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserInitial = view.findViewById(R.id.tvUserInitial);

        SharedPreferences prefs = requireActivity().getSharedPreferences(PREFS_NAME, getActivity().MODE_PRIVATE);
        String userName = prefs.getString(KEY_USER_NAME, "User");

        // Set greeting text
        tvUserName.setText(userName);

        // Set initial in circular avatar
        if (userName.length() > 0) {
            tvUserInitial.setText(userName.substring(0, 1).toUpperCase());
        } else {
            tvUserInitial.setText("U"); // Default initial
        }

        return view;
    }
}
