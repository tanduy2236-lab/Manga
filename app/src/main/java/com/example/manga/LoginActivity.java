package com.example.manga;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.manga.remote.AuthCallback;
import com.example.manga.remote.AuthManager;
import com.example.manga.repository.MangaRepository;
import com.example.manga.repository.RepositoryProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {
    EditText etEmail;
    EditText etPassword;

    Button btnLogin;
    Button btnRegister;

    AuthManager auth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        auth = new AuthManager();
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> {

            String email =
                    etEmail.getText().toString().trim();

            String pass =
                    etPassword.getText().toString().trim();

            if(email.isEmpty() || pass.isEmpty()){

                Toast.makeText(
                        LoginActivity.this,
                        "Nhập email và password",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }


            auth.login(email, pass, new AuthCallback() {

                @Override
                public void onSuccess() {

                    FirebaseUser user =
                            auth.getCurrentUser();

                    if(user==null) return;

                    String userId =
                            user.getUid();

                    MangaRepository repo =
                            RepositoryProvider.get(LoginActivity.this);
                    repo.init(LoginActivity.this);
                    repo.createUserIfNotExists();
                    repo.syncFavoritesFromCloud(() -> {

                        runOnUiThread(() -> {

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Login success",
                                    Toast.LENGTH_SHORT
                            ).show();

                            startMain();

                        });

                    });

                }

                @Override
                public void onError(String error) {

                    Toast.makeText(
                            LoginActivity.this,
                            error,
                            Toast.LENGTH_LONG
                    ).show();

                }

            });

        });

        btnRegister.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if(email.isEmpty() || pass.isEmpty()){
                Toast.makeText(
                        LoginActivity.this,
                        "Nhập email và password",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if(pass.length() < 6){
                Toast.makeText(
                        LoginActivity.this,
                        "Password phải >= 6 ký tự",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            auth.register(email, pass, new AuthCallback() {

                        @Override
                        public void onSuccess() {

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Register success",
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent =
                                    new Intent(
                                            LoginActivity.this,
                                            MainActivity.class
                                    );

                            intent.setFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK |
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            startActivity(intent);

                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    LoginActivity.this,
                                    error,
                                    Toast.LENGTH_LONG
                            ).show();

                        }

                    });

        });
    }
    @Override
    protected void onStart(){

        super.onStart();

        FirebaseUser user =
                FirebaseAuth
                        .getInstance()
                        .getCurrentUser();

        if(user!=null){

            String userId =
                    user.getUid();

            MangaRepository repo =
                    RepositoryProvider.get(this);
            repo.init(LoginActivity.this);
            repo.createUserIfNotExists();
            repo.syncFavoritesFromCloud(() -> {

                runOnUiThread(() -> {

                    startActivity(
                            new Intent(
                                    LoginActivity.this,
                                    MainActivity.class
                            )
                    );

                    finish();

                });

            });

        }

    }
    private void startMain(){

        Intent intent =
                new Intent(
                        LoginActivity.this,
                        MainActivity.class
                );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();

    }
}
