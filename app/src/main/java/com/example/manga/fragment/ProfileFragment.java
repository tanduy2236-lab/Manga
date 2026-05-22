package com.example.manga.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.manga.LoginActivity;
import com.example.manga.R;
import com.example.manga.model.User;
import com.example.manga.repository.MangaRepository;
import com.example.manga.repository.RepositoryProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileFragment extends Fragment {

    private TextView tvEmail;
    private Button btnLogout;

    private FirebaseAuth auth;
    private TextView tvUsername;
    private Button btnEditProfile;
    private MangaRepository repo;

    public ProfileFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_profile,
                container,
                false);
        repo = RepositoryProvider.get(requireContext());
        repo.init(requireContext());

        tvUsername = view.findViewById(R.id.tvUsername);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);

        tvEmail = view.findViewById(R.id.tvEmail);
        btnLogout = view.findViewById(R.id.btnLogout);

        auth = FirebaseAuth.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        if(user!=null){
            tvEmail.setText(user.getEmail());
        }
        loadUser();
        btnLogout.setOnClickListener(v->{

            new AlertDialog.Builder(getContext())
                    .setTitle("Đăng xuất")
                    .setMessage("Bạn có chắc muốn đăng xuất?")
                    .setPositiveButton("Có",(d,w)->{

                        auth.signOut();

                        Intent intent =
                                new Intent(getActivity(),
                                        LoginActivity.class);

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(intent);

                    })
                    .setNegativeButton("Không",null)
                    .show();

        });
        btnEditProfile.setOnClickListener(v -> {

            EditText input = new EditText(getContext());
            input.setHint("Nhập tên mới");

            new AlertDialog.Builder(requireContext())
                    .setTitle("Đổi tên")
                    .setView(input)

                    .setPositiveButton("Lưu", (dialog, which) -> {

                        String newName = input.getText().toString().trim();

                        if(!newName.isEmpty()){
                            updateUsername(newName);
                        }

                    })

                    .setNegativeButton("Hủy", null)
                    .show();
        });

        return view;
    }
    private void loadUser(){

        FirebaseUser firebaseUser = auth.getCurrentUser();
        if(firebaseUser == null) return;

        String uid = firebaseUser.getUid();

        new Thread(() -> {

            User user = repo.getUser(uid);

            requireActivity().runOnUiThread(() -> {
                if(user != null){
                    tvUsername.setText(user.username);
                }
            });

        }).start();
    }
    private void updateUsername(String newName){

        new Thread(() -> {

            FirebaseUser firebaseUser = auth.getCurrentUser();
            if(firebaseUser == null) return;

            String uid = firebaseUser.getUid();

            User user = repo.getUser(uid);

            if(user != null){
                user.username = newName;
                repo.updateUser(user);
            }

            requireActivity().runOnUiThread(() -> {
                tvUsername.setText(newName);
            });

        }).start();

    }
    @Override
    public void onResume() {
        super.onResume();
        loadUser();
    }
}
