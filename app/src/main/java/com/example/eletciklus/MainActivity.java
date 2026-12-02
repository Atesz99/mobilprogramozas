package com.example.eletciklus;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Eletciklus";
    private static final String KULCS_NAPLO = "naplo";

    private SzamlaloViewModel viewModel;
    private TextView tvSzamlalo;
    private TextView tvNaplo;
    private final StringBuilder naplo = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvSzamlalo = findViewById(R.id.tvSzamlalo);
        tvNaplo = findViewById(R.id.tvNaplo);
        Button btnNovel = findViewById(R.id.btnNovel);

        viewModel = new ViewModelProvider(this).get(SzamlaloViewModel.class);

        if (savedInstanceState != null) {
            naplo.append(savedInstanceState.getString(KULCS_NAPLO, ""));
        }

        btnNovel.setOnClickListener(v -> {
            viewModel.noveles();
            frissitSzamlalo();
        });

        frissitSzamlalo();
        naplozas("onCreate (ViewModel értéke: " + viewModel.getSzamlalo() + ")");
    }

    @Override
    protected void onStart() {
        super.onStart();
        naplozas("onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        naplozas("onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        naplozas("onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        naplozas("onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        naplozas("onRestart");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        naplozas("onSaveInstanceState");
        outState.putString(KULCS_NAPLO, naplo.toString());
    }

    private void frissitSzamlalo() {
        tvSzamlalo.setText("Számláló: " + viewModel.getSzamlalo());
    }

    private void naplozas(String esemeny) {
        Log.d(TAG, esemeny);
        naplo.append(esemeny).append("\n");
        tvNaplo.setText(naplo.toString());
    }
}