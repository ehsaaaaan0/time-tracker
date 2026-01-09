package dev.timetracker;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.view.ContextThemeWrapper;

import java.util.Locale;

import dev.timetracker.Activities.OtherActivity.HomeActivity;

public class LocaleUtils
{

    private static Locale mLocale;

    public static void setLocale(Locale locale)
    {
        mLocale = locale;
        if (mLocale != null)
        {
            Locale.setDefault(mLocale);
        }
    }

    public static void updateConfig(ContextThemeWrapper wrapper)
    {
        if (mLocale != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1)
        {
            Configuration configuration = new Configuration();
            configuration.setLocale(mLocale);
            wrapper.applyOverrideConfiguration(configuration);
        }
    }

    public static void updateConfig(Application app, Configuration configuration)
    {
        if (mLocale != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR1)
        {
            //Wrapping the configuration to avoid Activity endless loop
            Configuration config = new Configuration(configuration);
            config.locale = mLocale;
            Resources res = app.getBaseContext()
                               .getResources();
            res.updateConfiguration(config, res.getDisplayMetrics());
        }
    }


    public static void initLocales(Context context, Application app)
    {
        SharedPreferences pref = context.getSharedPreferences("locale", MODE_PRIVATE);
        String locale = pref.getString("language", "en");
        LocaleUtils.setLocale(new Locale(locale));
        LocaleUtils.updateConfig(app, context.getResources()
                                             .getConfiguration());
    }

    public static void changeLocales(Context context, String locales){
        SharedPreferences pref = context.getSharedPreferences("locale", MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putString("language", locales);
        editor.apply();

        LocaleUtils.setLocale(new Locale(locales));
        context.startActivity(new Intent(context, HomeActivity.class));
        ((Activity)context).finishAffinity();
    }

}