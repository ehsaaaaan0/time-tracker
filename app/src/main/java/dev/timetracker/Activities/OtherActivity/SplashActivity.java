package dev.timetracker.Activities.OtherActivity;

import static dev.timetracker.Helpers.StaticConfig.allRegisteredUsersIds;
import static dev.timetracker.Helpers.StaticConfig.getAllUsersIds;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import java.util.ArrayList;

import dev.timetracker.Activities.Registration.LogInActivity;
import dev.timetracker.LocaleUtils;
import dev.timetracker.R;

public class SplashActivity extends Activity
{

    public SplashActivity()
    {
        LocaleUtils.updateConfig(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);



        allRegisteredUsersIds = new ArrayList<>();
        getAllUsersIds();

        new Handler().postDelayed(new Runnable()
        {
            @Override
            public void run()
            {
                startActivity(new Intent(SplashActivity.this, LogInActivity.class));
                finish();
            }
        }, 2000);
    }
}