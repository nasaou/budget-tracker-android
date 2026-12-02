package com.example.aura;

import android.app.Application;

import com.example.aura.di.AppContainer;

public class AuraApplication extends Application {
    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        appContainer = new AppContainer(this);
    }

    public AppContainer getAppContainer() {
        return appContainer;
    }
}
