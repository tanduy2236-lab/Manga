package com.example.manga;


import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.manga.fragment.HomeFragment;
import com.example.manga.fragment.CategoryFragment;
import com.example.manga.fragment.FavoriteFragment;
import com.example.manga.fragment.ProfileFragment;
import com.example.manga.remote.AuthManager;
import com.example.manga.model.ThemeManager;
import com.example.manga.repository.MangaRepository;
import com.example.manga.repository.RepositoryProvider;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    AuthManager auth;
    MangaRepository repo;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applyTheme(this);

        super.onCreate(savedInstanceState);

        auth = new AuthManager();


        if(auth.getCurrentUser()==null){

            Intent intent =
                    new Intent(this,
                            LoginActivity.class);

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);

            finish();

            return;
        }

        setContentView(R.layout.activity_main);
        bottomNav = findViewById(R.id.bottomNav);

        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (v, insets) -> {

            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(
                    0,
                    0,
                    0,
                    systemBars.bottom
            );

            return insets;
        });
        repo = RepositoryProvider.get(this);
        repo.init(this);
        repo.createUserIfNotExists();
        repo.init(this);
        repo.loadFavoriteCloud(ids -> {

        });
        if(getSupportActionBar()!=null){
            getSupportActionBar().hide();
        }

        MaterialToolbar toolbar =
                findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);


        bottomNav = findViewById(R.id.bottomNav);


        loadFragment(new HomeFragment());
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {

            Fragment selected = null;

            if (item.getItemId() == R.id.nav_home) {
                selected = new HomeFragment();
            }
            else if (item.getItemId() == R.id.nav_category) {
                selected = new CategoryFragment();
            }
            else if (item.getItemId() == R.id.nav_favorite) {
                selected = new FavoriteFragment();
            }
            else if (item.getItemId() == R.id.nav_profile) {
                selected = new ProfileFragment();
            }



            if (selected != null)
                loadFragment(selected);

            return true;
        });

    }
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu){

        getMenuInflater().inflate(
                R.menu.theme_menu,
                menu
        );

        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item){

        if(item.getItemId()==R.id.action_theme){

            toggleTheme();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    private void toggleTheme(){

        int nightMode =
                getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK;

        if(nightMode ==
                Configuration.UI_MODE_NIGHT_YES){

            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO);

            ThemeManager.saveTheme(
                    this,
                    AppCompatDelegate.MODE_NIGHT_NO);

        }
        else{

            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES);

            ThemeManager.saveTheme(
                    this,
                    AppCompatDelegate.MODE_NIGHT_YES);
        }
    }


}