package dev.timetracker.Activities.Timer;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import dev.timetracker.LocaleUtils;
import dev.timetracker.R;

public class StopTimerActivity extends AppCompatActivity
{

    ChipGroup group;

    public StopTimerActivity()
    {
        LocaleUtils.updateConfig(this);

    }

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stop_timer);

        group = findViewById(R.id.chip_group);
        findViewById(R.id.add_tag_btn).setOnClickListener(new View.OnClickListener()
        {
            @SuppressLint ("SetTextI18n")
            @Override
            public void onClick(View v)
            {
                Chip chip
                        = (Chip) getLayoutInflater().inflate(R.layout.chip_item_layout, null, false);
                chip.setText("Mr.MM");
                chip.setOnCloseIconClickListener(new View.OnClickListener()
                {
                    @Override
                    public void onClick(View v)
                    {
                        group.removeView(v);
                    }
                });
                group.addView(chip);
            }
        });

    }
}