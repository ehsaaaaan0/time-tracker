package dev.timetracker;

import android.app.Application;
import android.content.res.Configuration;

import java.util.Locale;

public class App extends Application
{
    public void onCreate(){
        super.onCreate();
        // get user preferred language set locale accordingly new locale(language,country)
        LocaleUtils.initLocales(getBaseContext(), this);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        LocaleUtils.updateConfig(this, newConfig);
    }
}