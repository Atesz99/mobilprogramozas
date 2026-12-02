package com.example.eletciklus;

import android.util.Log;

import androidx.lifecycle.ViewModel;

public class SzamlaloViewModel extends ViewModel {

    private int szamlalo = 0;

    public int getSzamlalo() {
        return szamlalo;
    }

    public void noveles() {
        szamlalo++;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Log.d("Eletciklus", "ViewModel onCleared");
    }
}