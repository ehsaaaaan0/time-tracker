package dev.timetracker.Activities.Timer;

import static dev.timetracker.Helpers.StaticConfig.durationsMap;
import static dev.timetracker.Helpers.StaticConfig.getProjectByID;
import static dev.timetracker.Helpers.Utils.getChips;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.nikhilpanju.recyclerviewenhanced.RecyclerTouchListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

import dev.timetracker.Adapters.DurationsAdapter;
import dev.timetracker.Helpers.Chronometer;
import dev.timetracker.Helpers.StaticConfig;
import dev.timetracker.Helpers.Utils;
import dev.timetracker.LocaleUtils;
import dev.timetracker.Models.Duration;
import dev.timetracker.Models.Project;
import dev.timetracker.R;
import dev.timetracker.databinding.ActivityProjectDurationsBinding;
import dev.timetracker.interfaces.DurationsListener;

public class ProjectsDurationsActivity extends AppCompatActivity implements DurationsListener
{
    String check =  null;
    String check2 = null;
    String check3 = null;
    RecyclerView recyclerView;
    String project_id;
    ActivityProjectDurationsBinding binding;
    Project project;
    private Chronometer chronometer;
    private long pauseOffset;
    private boolean running;
    private long startTimestamp;
    private long endTimestamp;
    private long startDate;
    private long endDate;
    private ArrayList<Duration> durationArrayList;
    public static DurationsAdapter adapter;
    private RecyclerTouchListener onTouchListener;
    private Dialog tagsDialog;

    public ProjectsDurationsActivity()
    {
        LocaleUtils.updateConfig(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        binding = ActivityProjectDurationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        recyclerView = findViewById(R.id.start_rv);
        project_id = getIntent().getStringExtra("project_id");
        chronometer = binding.chronometer;

        chronometer.setOnChronometerTickListener(new Chronometer.OnChronometerTickListener()
        {
            @Override
            public void onChronometerTick(Chronometer chronometer)
            {
                long elapsedMillis = SystemClock.elapsedRealtime() - chronometer.getBase();
                Log.d("TAG", "onChronometerTick: " + elapsedMillis);

            }
        });

        binding.backBtn.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                exitTimer();
            }
        });

        binding.chronometer.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                if (running)
                {
                    resetChronometer();
                }
            }
        });

        binding.startTimeBtn.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                if (!running)
                {
                    startTimestamp = System.currentTimeMillis();
                    startDate = System.currentTimeMillis();
                    startChronometer();
                    return;
                }
                endTimestamp = System.currentTimeMillis();
                endDate = System.currentTimeMillis();
                Duration duration = new Duration(startTimestamp +
                                                 "", project_id, startTimestamp, endTimestamp, startDate, endDate, null, false, "", "","","","","","","");
                durationArrayList.add(duration);

                StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);

                startTimestamp = endTimestamp;
            }
        });


        onTouchListener = new RecyclerTouchListener(ProjectsDurationsActivity.this, recyclerView);
        onTouchListener.setSwipeOptionViews(R.id.delete, R.id.tags, R.id.more)
//                       .setSwipeable(true)
                       .setSwipeable(R.id.rowFG, R.id.rowBG, new RecyclerTouchListener.OnSwipeOptionsClickListener()
                       {
                           @RequiresApi (api = Build.VERSION_CODES.N)
                           @Override
                           public void onSwipeOptionClicked(int viewID, int position)
                           {
                               EditText tags_et;
                               if (viewID == R.id.delete)
                               {
                                   Utils.showAlertDialogWithButtons(ProjectsDurationsActivity.this, "Delete Duration",
                                                                    "Are you sure to delete this duration from project '" +
                                                                    project.getName() +
                                                                    "'", 0, "Yes", new DialogInterface.OnClickListener()
                                           {
                                               @Override
                                               public void onClick(DialogInterface dialogInterface,
                                                                   int i)
                                               {
                                                   durationArrayList.remove(position);
                                                   StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);
                                               }
                                           }, "No", new DialogInterface.OnClickListener()
                                           {
                                               @Override
                                               public void onClick(DialogInterface dialogInterface,
                                                                   int i)
                                               {
                                                   dialogInterface.cancel();
                                               }
                                           });
                               }
                               else if (viewID == R.id.more)
                               {

                                   Duration duration = durationArrayList.get(position);
                                   tagsDialog = new Dialog(ProjectsDurationsActivity.this);
                                   tagsDialog.setContentView(R.layout.dialog_add_more_details);
                                   tagsDialog.setCancelable(true);
                                   tagsDialog.getWindow()
                                             .setBackgroundDrawable(new ColorDrawable((Color.TRANSPARENT)));
                                   tagsDialog.getWindow()
                                             .getAttributes().windowAnimations
                                           = R.style.DialogAnimation;
                                   tagsDialog.show();
                                   Window window = tagsDialog.getWindow();
                                   window.setLayout(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
                                   EditText location_et = tagsDialog.findViewById(R.id.location_et);
                                   EditText description_et
                                           = tagsDialog.findViewById(R.id.description_et);

                                   Button update_info_btn
                                           = tagsDialog.findViewById(R.id.update_info_btn);
                                   MaterialButton addMore = tagsDialog.findViewById(R.id.add_field);
                                   LinearLayout show_layout = tagsDialog.findViewById(R.id.show_layout);
                                   LinearLayout show_2layout = tagsDialog.findViewById(R.id.show_2layout);
                                   LinearLayout show_3layout = tagsDialog.findViewById(R.id.show_3layout);
                                   LinearLayout liear1 = tagsDialog.findViewById(R.id.liear1);
                                   LinearLayout linear2 = tagsDialog.findViewById(R.id.linear2);
                                   LinearLayout moreBg= tagsDialog.findViewById(R.id.addMoreField_bg);
                                   Spinner more = tagsDialog.findViewById(R.id.addMoreField);
                                   LinearLayout more2Bg = tagsDialog.findViewById(R.id.addMoreField_bg2);
                                   Spinner more2 = tagsDialog.findViewById(R.id.add2MoreFieldSpiner);
                                   Spinner more3 = tagsDialog.findViewById(R.id.add3MoreFieldSpiner);
                                   LinearLayout select3Type = tagsDialog.findViewById(R.id.select3Type);
                                   LinearLayout bool3_bg = tagsDialog.findViewById(R.id.bool3_bg);
                                   LinearLayout bool3_bg_true = tagsDialog.findViewById(R.id.bool3_bg_true);
                                   TextInputEditText more2Details = tagsDialog.findViewById(R.id.file2Name);
                                   TextInputEditText filed2Details = tagsDialog.findViewById(R.id.filed2Details);
                                   TextInputLayout show2Edit = tagsDialog.findViewById(R.id.show2Edit);
                                   Spinner bool2Get = tagsDialog.findViewById(R.id.bool2Get);
                                   LinearLayout bool2get_bg = tagsDialog.findViewById(R.id.bool2_bg);
                                   TextInputEditText more3Details = tagsDialog.findViewById(R.id.file3Name);
                                   TextInputEditText filed3Details = tagsDialog.findViewById(R.id.filed3Details);
                                   TextInputLayout show3Edit = tagsDialog.findViewById(R.id.show3Edit);
                                   Spinner bool3Get = tagsDialog.findViewById(R.id.bool3Get);
                                   Spinner boolGet = tagsDialog.findViewById(R.id.boolGet);
                                   LinearLayout boolGetBg = tagsDialog.findViewById(R.id.boolGetBg);
                                   TextInputLayout showEdit = tagsDialog.findViewById(R.id.showEdit);
                                   TextInputEditText moreDetails = tagsDialog.findViewById(R.id.fileName);
                                   TextInputEditText filedDetails = tagsDialog.findViewById(R.id.filedDetails);
                                   MaterialButton twoMore = tagsDialog.findViewById(R.id.add2MoreField);
                                   MaterialButton threeMore = tagsDialog.findViewById(R.id.add3MoreField);




                                   twoMore.setOnClickListener(new View.OnClickListener() {
                                       @Override
                                       public void onClick(View view) {
                                           check2 = "null";
                                           show_2layout.setVisibility(View.VISIBLE);
                                           twoMore.setVisibility(View.GONE);
                                           more2Bg.setVisibility(View.VISIBLE);
                                       }
                                   });
                                   threeMore.setOnClickListener(new View.OnClickListener() {
                                       @Override
                                       public void onClick(View view) {
                                           show_3layout.setVisibility(View.VISIBLE);
                                           threeMore.setVisibility(View.GONE);
                                           bool3_bg.setVisibility(View.VISIBLE);
                                       }
                                   });
                                   addMore.setOnClickListener(new View.OnClickListener() {
                                       @Override
                                       public void onClick(View view) {
                                           check = "null";
                                           addMore.setVisibility(View.GONE);
                                           show_layout.setVisibility(View.VISIBLE);
                                           more.setVisibility(View.VISIBLE);
                                           moreBg.setVisibility(View.VISIBLE);

                                       }
                                   });

                                   location_et.setText(duration.getLocation());
                                   description_et.setText(duration.getText());
                                   if (!duration.getName().isEmpty()){
                                       liear1.setVisibility(View.VISIBLE);
                                       twoMore.setVisibility(View.VISIBLE);
                                       addMore.setVisibility(View.GONE);
                                       twoMore.setVisibility(View.VISIBLE);
                                       moreBg.setVisibility(View.GONE);
                                       show_layout.setVisibility(View.VISIBLE);
                                       moreDetails.setText(duration.getName());
                                       if (Objects.equals(duration.getDetails(), "True") || Objects.equals(duration.getDetails(), "False")){
                                           showEdit.setVisibility(View.GONE);
                                           boolGetBg.setVisibility(View.VISIBLE);

                                       }else{
                                           boolGetBg.setVisibility(View.GONE);
                                           filedDetails.setText(duration.getDetails());
                                       }
                                   }
                                   if (!duration.getName2().isEmpty()){
                                       twoMore.setVisibility(View.GONE);
                                       threeMore.setVisibility(View.VISIBLE);
                                       show_2layout.setVisibility(View.VISIBLE);
                                       more2Bg.setVisibility(View.GONE);
                                       linear2.setVisibility(View.VISIBLE);
                                       more2Details.setText(duration.getName2());
                                       if (Objects.equals(duration.getDetails2(),"True")||Objects.equals(duration.getDetails2(),"False")){
                                           show2Edit.setVisibility(View.GONE);
                                           bool2get_bg.setVisibility(View.VISIBLE);
                                       }else{
                                           bool2get_bg.setVisibility(View.GONE);
                                           show2Edit.setVisibility(View.VISIBLE);
                                           filed2Details.setText(duration.getDetails2());
                                       }
                                   }
                                   if (!duration.getName3().isEmpty()){
                                       threeMore.setVisibility(View.GONE);
                                       show_3layout.setVisibility(View.VISIBLE);
                                       bool3_bg.setVisibility(View.GONE);
                                       select3Type.setVisibility(View.VISIBLE);
                                       more3Details.setText(duration.getName3());
                                       if (Objects.equals(duration.getDetails3(),"True")||Objects.equals(duration.getDetails3(),"False")){
                                           show3Edit.setVisibility(View.GONE);
                                           bool3_bg_true.setVisibility(View.VISIBLE);
                                       }else{
                                           show3Edit.setVisibility(View.VISIBLE);
                                           bool3_bg_true.setVisibility(View.GONE);
                                           filed3Details.setText(duration.getDetails3());

                                       }
                                   }

                                   update_info_btn.setOnClickListener(new View.OnClickListener()
                                   {
                                       @Override
                                       public void onClick(View view) {
                                           if (check == null) {
                                               duration.setText(description_et.getText()
                                                       .toString());
                                               duration.setLocation(location_et.getText()
                                                       .toString());
                                               update_info_btn.setEnabled(false);
                                               StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);
                                           }else if (Objects.equals(check, "bool") && !Objects.equals(check2, "bool") && !Objects.equals(check2, "bool")){
                                               duration.setText(description_et.getText().toString());
                                               duration.setLocation(location_et.getText().toString());
                                               duration.setName(moreDetails.getText().toString());
                                               duration.setDetails(boolGet.getSelectedItem().toString());
                                               duration.setName2(more2Details.getText().toString());
                                               duration.setDetails2(filed2Details.getText().toString());
                                               duration.setName3(more3Details.getText().toString());
                                               duration.setDetails3(filed3Details.getText().toString());
                                               update_info_btn.setEnabled(true);
                                               StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);
                                           }else if (Objects.equals(check, "bool") && Objects.equals(check2, "bool") && !Objects.equals(check2, "bool")){
                                               duration.setText(description_et.getText().toString());
                                               duration.setLocation(location_et.getText().toString());
                                               duration.setName(moreDetails.getText().toString());
                                               duration.setDetails(boolGet.getSelectedItem().toString());
                                               duration.setName2(more2Details.getText().toString());
                                               duration.setDetails2(bool2Get.getSelectedItem().toString());
                                               duration.setName3(more3Details.getText().toString());
                                               duration.setDetails3(filed3Details.getText().toString());
                                               update_info_btn.setEnabled(true);
                                               StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);
                                           }else if (Objects.equals(check, "bool") && !Objects.equals(check2, "bool") && Objects.equals(check2, "bool")){
                                               duration.setText(description_et.getText().toString());
                                               duration.setLocation(location_et.getText().toString());
                                               duration.setName(moreDetails.getText().toString());
                                               duration.setDetails(boolGet.getSelectedItem().toString());
                                               duration.setName2(more2Details.getText().toString());
                                               duration.setDetails2(filed2Details.getText().toString());
                                               duration.setName3(more3Details.getText().toString());
                                               duration.setDetails3(bool3Get.getSelectedItem().toString());
                                               update_info_btn.setEnabled(true);
                                               StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);
                                           }else if (!Objects.equals(check, "bool") && Objects.equals(check2, "bool") && Objects.equals(check2, "bool")){
                                               duration.setText(description_et.getText().toString());
                                               duration.setLocation(location_et.getText().toString());
                                               duration.setName(moreDetails.getText().toString());
                                               duration.setDetails(filedDetails.getText().toString());
                                               duration.setName2(more2Details.getText().toString());
                                               duration.setDetails2(bool2Get.getSelectedItem().toString());
                                               duration.setName3(more3Details.getText().toString());
                                               duration.setDetails3(bool3Get.getSelectedItem().toString());
                                               update_info_btn.setEnabled(true);
                                               StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);
                                           }else if (Objects.equals(check, "bool") && Objects.equals(check2, "bool") && Objects.equals(check2, "bool")){
                                               duration.setText(description_et.getText().toString());
                                               duration.setLocation(location_et.getText().toString());
                                               duration.setName(moreDetails.getText().toString());
                                               duration.setDetails(boolGet.getSelectedItem().toString());
                                               duration.setName2(more2Details.getText().toString());
                                               duration.setDetails2(bool3Get.getSelectedItem().toString());
                                               duration.setName3(more3Details.getText().toString());
                                               duration.setDetails3(bool3Get.getSelectedItem().toString());
                                               update_info_btn.setEnabled(true);
                                               StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);
                                           }else{
                                               duration.setText(description_et.getText().toString());
                                               duration.setLocation(location_et.getText().toString());
                                               duration.setName(moreDetails.getText().toString());
                                               duration.setDetails(filedDetails.getText().toString());
                                               duration.setName2(more2Details.getText().toString());
                                               duration.setDetails2(filed2Details.getText().toString());
                                               duration.setName3(more3Details.getText().toString());
                                               duration.setDetails3(filed3Details.getText().toString());
                                               update_info_btn.setEnabled(true);
                                               StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);
                                           }
                                       }
                                   });


                                   more3.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                       @Override
                                       public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                           if (adapterView.getItemAtPosition(i).toString().equals("String")) {
                                               show3Edit.setVisibility(View.VISIBLE);
                                               bool3_bg_true.setVisibility(View.GONE);
                                               check3 = "String";
                                               filed3Details.setInputType(InputType.TYPE_CLASS_TEXT);
                                               bool3_bg.setVisibility(View.GONE);
                                               select3Type.setVisibility(View.VISIBLE);
                                           }else if (adapterView.getItemAtPosition(i).toString().equals("Integer")){
                                               show3Edit.setVisibility(View.VISIBLE);
                                               bool3_bg_true.setVisibility(View.GONE);
                                               check3 = "Integer";
                                               select3Type.setVisibility(View.VISIBLE);
                                               bool3_bg.setVisibility(View.GONE);
                                               filed3Details.setInputType(InputType.TYPE_CLASS_NUMBER);
                                           }else if(adapterView.getItemAtPosition(i).toString().equals("Float")){
                                               show3Edit.setVisibility(View.VISIBLE);
                                               bool3_bg_true.setVisibility(View.GONE);
                                               check3 = "Float";
                                               select3Type.setVisibility(View.VISIBLE);
                                               bool3_bg.setVisibility(View.GONE);
                                               filed3Details.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
                                           }else if (adapterView.getItemAtPosition(i).toString().equals("Boolean")){
                                               check3 = "bool";
                                               select3Type.setVisibility(View.VISIBLE);
                                               show3Edit.setVisibility(View.GONE);
                                               bool3_bg_true.setVisibility(View.VISIBLE);
                                               bool3_bg.setVisibility(View.GONE);
                                           }
                                       }

                                       @Override
                                       public void onNothingSelected(AdapterView<?> adapterView) {

                                       }
                                   });

                                   more2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                       @Override
                                       public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                           if (adapterView.getItemAtPosition(i).toString().equals("String")) {
                                               show2Edit.setVisibility(View.VISIBLE);
                                               bool2get_bg.setVisibility(View.GONE);
                                               check2 = "String";
                                               linear2.setVisibility(View.VISIBLE);
                                               filed2Details.setInputType(InputType.TYPE_CLASS_TEXT);
                                               threeMore.setVisibility(View.VISIBLE);
                                               more2.setVisibility(View.GONE);
                                               more2Bg.setVisibility(View.GONE);
                                           }else if (adapterView.getItemAtPosition(i).toString().equals("Integer")){
                                               show2Edit.setVisibility(View.VISIBLE);
                                               bool2get_bg.setVisibility(View.GONE);
                                               linear2.setVisibility(View.VISIBLE);
                                               check2 = "Integer";
                                               more2Bg.setVisibility(View.GONE);
                                               more2.setVisibility(View.GONE);
                                               filed2Details.setInputType(InputType.TYPE_CLASS_NUMBER);
                                               threeMore.setVisibility(View.VISIBLE);
                                           }else if(adapterView.getItemAtPosition(i).toString().equals("Float")){
                                               show2Edit.setVisibility(View.VISIBLE);
                                               bool2get_bg.setVisibility(View.GONE);
                                               check2 = "Float";
                                               more2.setVisibility(View.GONE);
                                               linear2.setVisibility(View.VISIBLE);
                                               more2Bg.setVisibility(View.GONE);
                                               threeMore.setVisibility(View.VISIBLE);
                                               filed2Details.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
                                           }else if (adapterView.getItemAtPosition(i).toString().equals("Boolean")){
                                               check2 = "bool";
                                               show2Edit.setVisibility(View.GONE);
                                               more2Bg.setVisibility(View.GONE);
                                               bool2get_bg.setVisibility(View.VISIBLE);
                                               linear2.setVisibility(View.VISIBLE);
                                               more2.setVisibility(View.GONE);
                                               threeMore.setVisibility(View.VISIBLE);
                                           }
                                       }
                                       @Override
                                       public void onNothingSelected(AdapterView<?> adapterView) {

                                       }
                                   });


                                   more.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                       @Override
                                       public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                           if (adapterView.getItemAtPosition(i).toString().equals("String")) {
                                               showEdit.setVisibility(View.VISIBLE);
                                               boolGet.setVisibility(View.GONE);
                                               boolGetBg.setVisibility(View.GONE);
                                               liear1.setVisibility(View.VISIBLE);
                                               twoMore.setVisibility(View.VISIBLE);
                                               check = "String";
                                               filedDetails.setInputType(InputType.TYPE_CLASS_TEXT);
                                               more.setVisibility(View.GONE);
                                               moreBg.setVisibility(View.GONE);
                                           }else if (adapterView.getItemAtPosition(i).toString().equals("Integer")){
                                               showEdit.setVisibility(View.VISIBLE);
                                               boolGet.setVisibility(View.GONE);
                                               boolGetBg.setVisibility(View.GONE);
                                               check = "Integer";
                                               liear1.setVisibility(View.VISIBLE);
                                               twoMore.setVisibility(View.VISIBLE);
                                               filedDetails.setInputType(InputType.TYPE_CLASS_NUMBER);
                                               more.setVisibility(View.GONE);
                                               moreBg.setVisibility(View.GONE);
                                           }else if(adapterView.getItemAtPosition(i).toString().equals("Float")){
                                               showEdit.setVisibility(View.VISIBLE);
                                               boolGet.setVisibility(View.GONE);
                                               boolGetBg.setVisibility(View.GONE);
                                               check = "Float";
                                               liear1.setVisibility(View.VISIBLE);
                                               twoMore.setVisibility(View.VISIBLE);
                                               filedDetails.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
                                               more.setVisibility(View.GONE);
                                               moreBg.setVisibility(View.GONE);
                                           }else if (adapterView.getItemAtPosition(i).toString().equals("Boolean")){
                                               check = "bool";
                                               liear1.setVisibility(View.VISIBLE);
                                               showEdit.setVisibility(View.GONE);
                                               boolGetBg.setVisibility(View.VISIBLE);
                                               boolGet.setVisibility(View.VISIBLE);
                                               twoMore.setVisibility(View.VISIBLE);
                                               more.setVisibility(View.GONE);
                                               moreBg.setVisibility(View.GONE);
                                           }
                                       }

                                       @Override
                                       public void onNothingSelected(AdapterView<?> adapterView) {

                                       }
                                   });

                               }
                               else if (viewID == R.id.tags)
                               {
                                   Duration duration = durationArrayList.get(position);
                                   tagsDialog = new Dialog(ProjectsDurationsActivity.this);
                                   tagsDialog.setContentView(R.layout.dialog_add_tags);
                                   tagsDialog.setCancelable(true);
                                   tagsDialog.getWindow()
                                             .setBackgroundDrawable(new ColorDrawable((Color.TRANSPARENT)));
                                   tagsDialog.getWindow()
                                             .getAttributes().windowAnimations
                                           = R.style.DialogAnimation;
                                   tagsDialog.show();
                                   Window window = tagsDialog.getWindow();
                                   window.setLayout(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);


                                   ChipGroup chipGroup
                                           = tagsDialog.findViewById(R.id.tags_chip_group);
                                   tags_et = tagsDialog.findViewById(R.id.tags_et);
                                   Button update_btn
                                           = tagsDialog.findViewById(R.id.update_tags_btn);

                                   if (duration.getTags() != null)
                                   {
                                       List<String> list = duration.getTags();
                                       StringJoiner sj = new StringJoiner(",");
                                       for (String s : list)
                                       {
                                           sj.add(s.trim());
                                       }
                                       tags_et.setText(sj.toString());
                                   }


                                   tags_et.addTextChangedListener(new TextWatcher()
                                   {
                                       @Override
                                       public void beforeTextChanged(CharSequence charSequence,
                                                                     int i, int i1, int i2)
                                       {

                                       }

                                       @Override
                                       public void onTextChanged(CharSequence charSequence, int i,
                                                                 int i1, int i2)
                                       {
                                           String value = charSequence.toString()
                                                                      .trim();
                                           List<String> tags = new ArrayList<>();
                                           if (value.isEmpty())
                                           {
                                               chipGroup.removeAllViews();
                                           }

                                           if (!value.isEmpty())
                                           {
                                               tags
                                                       = new ArrayList<String>(Arrays.asList(value.split(",")));
                                               chipGroup.removeAllViews();
                                               for (Chip chip : getChips(ProjectsDurationsActivity.this, tags))
                                               {
                                                   chipGroup.addView(chip);
                                               }
                                           }


                                           duration.setTags(new ArrayList<>(tags));
                                       }

                                       @Override
                                       public void afterTextChanged(Editable editable)
                                       {

                                       }
                                   });

                                   update_btn.setOnClickListener(new View.OnClickListener()
                                   {
                                       @Override
                                       public void onClick(View view)
                                       {
                                           update_btn.setEnabled(false);
                                           StaticConfig.addDurations(ProjectsDurationsActivity.this, project_id, durationArrayList);
                                       }
                                   });

                               }
                           }
                       });

    }


    public void startChronometer()
    {
        chronometer.setBase(SystemClock.elapsedRealtime() - pauseOffset);
        chronometer.start();
        running = true;
        binding.startTimeBtn.setText("New Duration");
        binding.chronometer.setVisibility(View.VISIBLE);

        chronometer.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_stop, 0);
    }

    public void pauseChronometer()
    {
        if (running)
        {
            chronometer.stop();
            pauseOffset = SystemClock.elapsedRealtime() - chronometer.getBase();
            running = false;
            binding.startTimeBtn.setText("Start Timer");
            chronometer.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
        }
    }

    public void resetChronometer()
    {
        running = false;
        chronometer.stop();
        chronometer.setBase(SystemClock.elapsedRealtime());
        pauseOffset = 0;
        binding.startTimeBtn.setText("Start Timer");
        chronometer.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
    }


    @Override
    public void onResume()
    {
        recyclerView.addOnItemTouchListener(onTouchListener);
        super.onResume();
        addToList();
    }

    @Override
    public void onPause()
    {
        recyclerView.removeOnItemTouchListener(onTouchListener);
        super.onPause();
    }

    @Override
    public void onDurationAddCompleted(Task<Void> task)
    {
        if (tagsDialog != null && tagsDialog.isShowing())
        {
            tagsDialog.cancel();
        }
        if (!task.isSuccessful())
        {
            Toast.makeText(ProjectsDurationsActivity.this, task.getException()
                                                               .getMessage(), Toast.LENGTH_SHORT)
                 .show();
        }
    }

    @Override
    public void onBackPressed()
    {
        exitTimer();
    }


    private void exitTimer()
    {
        if (running)
        {
            AlertDialog.Builder builder = new AlertDialog.Builder(ProjectsDurationsActivity.this);
            builder.setTitle("Confirm Exit");
            builder.setMessage("Stopwatch is currently running. You will loose all new progress until you made a last duration. Do you want to exit");
            builder.setPositiveButton("Yes", new DialogInterface.OnClickListener()
                   {
                       @Override
                       public void onClick(DialogInterface dialogInterface, int i)
                       {
                           finish();
                       }
                   })
                   .setNegativeButton("No", new DialogInterface.OnClickListener()
                   {
                       @Override
                       public void onClick(DialogInterface dialogInterface, int i)
                       {
                           dialogInterface.cancel();
                       }
                   })
                   .show();
        }
        else
        {
            super.onBackPressed();
        }
    }

    public void addNewTimer(View view)
    {
        startActivity(new Intent(this, AddTimerActivity.class).putExtra("project_id", project_id));
    }

    private void addToList(){
        durationArrayList = durationsMap.get(project_id);


        if (durationArrayList == null)
        {
            durationArrayList = new ArrayList<>();
            chronometer.setVisibility(View.GONE);
        }
        else
        {
            if (durationArrayList.size()!=0) {
                Duration lastDuration = durationArrayList.get(durationArrayList.size() - 1);
                chronometer.setVisibility(View.VISIBLE);
                String secondsStr
                        = Utils.secondsBetweenTimestampsString(lastDuration.getStart_time(), lastDuration.getEnd_time(), "#.#");

                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
                try {
                    Date mDate = sdf.parse(secondsStr);
                    long timeInMilliseconds = mDate.getTime();
                    long seconds = (long) timeInMilliseconds;
//            long elapsedRealtimeOffset = System.currentTimeMillis() - SystemClock.elapsedRealtime();
                    chronometer.setBase(SystemClock.elapsedRealtime() - seconds);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }

        if (project_id == null || project_id.isEmpty())
        {
            Toast.makeText(this, "Something went wrong!", Toast.LENGTH_SHORT)
                    .show();
            return;
        }
        project = getProjectByID(project_id);

        binding.titleTv.setText(project.getName());
        binding.content.setText(project.getDescription());
        String date = Utils.getDateByTimestamp(Long.parseLong(project.getId()), "yyyy-MM-dd");
        String time = Utils.getDateByTimestamp(Long.parseLong(project.getId()), "hh:mm:ss");
        binding.creationDate.setText("Created on " + date + " at " + time);

        adapter = new DurationsAdapter(this, project_id);
        LinearLayoutManager linearLayoutManager
                = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, true);
        linearLayoutManager.setStackFromEnd(true);
        linearLayoutManager.setAutoMeasureEnabled(true);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(adapter);

    }
}