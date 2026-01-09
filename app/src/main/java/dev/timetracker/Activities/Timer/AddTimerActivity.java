package dev.timetracker.Activities.Timer;

import static dev.timetracker.Helpers.StaticConfig.durationsMap;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Task;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import dev.timetracker.Helpers.StaticConfig;
import dev.timetracker.LocaleUtils;
import dev.timetracker.Models.Duration;
import dev.timetracker.R;
import dev.timetracker.interfaces.DurationsListener;

public class AddTimerActivity extends AppCompatActivity
{

    EditText start_timestamp, end_timestamp, end_date, start_date;
    long startTimestamp = 0;
    long endTimestamp = 0;
    long endDate = 0;
    long startDate = 0;
    String project_id;

    public AddTimerActivity()
    {
        LocaleUtils.updateConfig(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_timer);
        start_timestamp = findViewById(R.id.start_timestamp);
        end_timestamp = findViewById(R.id.end_timestamp);
        start_date = findViewById(R.id.start_date);
        end_date = findViewById(R.id.end_date);

        project_id = getIntent().getStringExtra("project_id");
        if (project_id == null || project_id.isEmpty())
        {
            finish();
            Toast.makeText(this, "Something went wrong!", Toast.LENGTH_SHORT)
                 .show();
            return;
        }

        start_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Calendar currentDate = Calendar.getInstance();
                DatePickerDialog  StartTime = new DatePickerDialog(AddTimerActivity.this, new DatePickerDialog.OnDateSetListener() {
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        Calendar newDate = Calendar.getInstance();
                        int newMonth = monthOfYear+1;
                        newDate.set(year, monthOfYear, dayOfMonth);
                        start_date.setText(dayOfMonth+"/"+newMonth+"/"+year);
                            startDate = newDate.getTimeInMillis();
                        Log.d("TAG", "onDateSet: "+startDate);
                    }

                }, currentDate.get(Calendar.YEAR), currentDate.get(Calendar.MONTH), currentDate.get(Calendar.DAY_OF_MONTH));
                StartTime.show();
            }
        });

        start_timestamp.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                Calendar mcurrentTime = Calendar.getInstance();
                int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                int minute = mcurrentTime.get(Calendar.MINUTE);
                TimePickerDialog mTimePicker;
                mTimePicker
                        = new TimePickerDialog(AddTimerActivity.this, new TimePickerDialog.OnTimeSetListener()
                {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int selectedHour,
                                          int selectedMinute)
                    {
                        String select;
                        String min;
                        if (selectedHour<=9){
                            select = "0"+selectedHour;
                        }else{
                            select = selectedHour+"";
                        }
                        if (selectedMinute<=9){
                            min = "0"+selectedMinute;
                        }else{
                            min = selectedMinute+"";
                        }
                        start_timestamp.setText(select + ":" + min);
                        mcurrentTime.set(Calendar.HOUR_OF_DAY, Integer.parseInt(select));
                        mcurrentTime.set(Calendar.MINUTE, Integer.parseInt(min));

                        startTimestamp = mcurrentTime.getTimeInMillis();
                    }
                }, hour, minute, true);//Yes 24 hour time
                mTimePicker.setTitle("Select Time");
                mTimePicker.show();
            }
        });

        end_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Calendar currentDate = Calendar.getInstance();
                DatePickerDialog  StartTime = new DatePickerDialog(AddTimerActivity.this, new DatePickerDialog.OnDateSetListener() {
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        Calendar newDate = Calendar.getInstance();
                        int newMonth = monthOfYear+1;
                        newDate.set(year, monthOfYear, dayOfMonth);
                        end_date.setText(dayOfMonth+"/"+newMonth+"/"+year);
                        endDate = newDate.getTimeInMillis();
                    }

                }, currentDate.get(Calendar.YEAR), currentDate.get(Calendar.MONTH), currentDate.get(Calendar.DAY_OF_MONTH));
                StartTime.show();
            }
        });

        end_timestamp.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                Calendar mcurrentTime = Calendar.getInstance();
                int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                int minute = mcurrentTime.get(Calendar.MINUTE);
                TimePickerDialog mTimePicker;
                mTimePicker
                        = new TimePickerDialog(AddTimerActivity.this, new TimePickerDialog.OnTimeSetListener()
                {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int selectedHour,
                                          int selectedMinute)
                    {
                        String select;
                        String min;
                        if (selectedHour<=9){
                            select = "0"+selectedHour;
                        }else{
                            select = selectedHour+"";
                        }
                        if (selectedMinute<=9){
                            min = "0"+selectedMinute;
                        }else{
                            min = selectedMinute+"";
                        }
                        end_timestamp.setText(select + ":" + min);
                        mcurrentTime.set(Calendar.HOUR_OF_DAY, Integer.parseInt(select));
                        mcurrentTime.set(Calendar.MINUTE, Integer.parseInt(min));
                        endTimestamp = mcurrentTime.getTimeInMillis();
                    }
                }, hour, minute, true);//Yes 24 hour time
                mTimePicker.setTitle("Select Time");
                mTimePicker.show();
            }
        });
    }

    public void back(View view)
    {
        finish();
    }

    public void addTimer(View view)
    {
        long id = System.currentTimeMillis();

        if (startTimestamp == 0 || endTimestamp == 0){
            Toast.makeText(this, "Both start and end timestamps are required", Toast.LENGTH_SHORT)
                 .show();
            return;
        }else if (startDate == 0|| endDate ==0){
            Toast.makeText(this, "Both start and end dates are required", Toast.LENGTH_SHORT)
                    .show();
            return;
        }else if (startDate>endDate){
            Toast.makeText(this, "Invalid dates", Toast.LENGTH_SHORT)
                    .show();
            return;
        }else{
            Duration duration = new Duration(
                    id + "", project_id, startTimestamp, endTimestamp, startDate, endDate, new ArrayList<>(), false, "", "","","","","","","");

            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Adding new duration");
            progressDialog.setCancelable(false);
            progressDialog.show();

            ArrayList<Duration> durationArrayList = durationsMap.get(project_id);
            if (durationArrayList ==null){
                durationArrayList = new ArrayList<>();
            }

            durationArrayList.add(duration);
            durationsMap.put(project_id,durationArrayList);
            StaticConfig.addDurations(new DurationsListener()
            {
                @Override
                public void onDurationAddCompleted(Task<Void> task)
                {
                    progressDialog.cancel();
                    Toast.makeText(AddTimerActivity.this, "Duration added successfully",
                                    Toast.LENGTH_SHORT)
                            .show();
                    finish();
                }
            }, project_id, durationArrayList);
        }

    }
}