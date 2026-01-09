package dev.timetracker.Activities.OtherActivity;

import static dev.timetracker.Helpers.StaticConfig.allProjectsList;
import static dev.timetracker.Helpers.StaticConfig.archivedProjectsList;
import static dev.timetracker.Helpers.StaticConfig.durationsMap;
import static dev.timetracker.Helpers.StaticConfig.mUser;
import static dev.timetracker.Helpers.StaticConfig.myID;
import static dev.timetracker.Helpers.StaticConfig.projectsList;
import static dev.timetracker.Helpers.StaticConfig.usersRef;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.etebarian.meowbottomnavigation.MeowBottomNavigation;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

import dev.timetracker.Activities.Timer.ArchivedProjectsActivity;
import dev.timetracker.Activities.Timer.ProjectsDurationsActivity;
import dev.timetracker.Fragmentes.HomeFragment;
import dev.timetracker.Fragmentes.ProfileFragment;
import dev.timetracker.LocaleUtils;
import dev.timetracker.Models.Duration;
import dev.timetracker.Models.Project;
import dev.timetracker.Models.User;
import dev.timetracker.R;
import dev.timetracker.interfaces.ResultListener;

public class HomeActivity extends AppCompatActivity implements ResultListener
{
    //  Create Instance object:
    Fragment fragment = null;
    FrameLayout layout;
    int previous = 1;
    private FirebaseAuth mAuth;
    private ProjectsChangedListener listener;
    FloatingActionButton add_btn;
    BottomNavigationView bottomNavigation;
    String check = null;
    String check2 = null;
    String check3 = null;

    public HomeActivity()
    {
        LocaleUtils.updateConfig(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);


        mAuth = FirebaseAuth.getInstance();
        projectsList = new ArrayList<>();
        allProjectsList = new ArrayList<>();
        archivedProjectsList = new ArrayList<>();
        durationsMap = new HashMap<>();
        myID = FirebaseAuth.getInstance()
                           .getCurrentUser()
                           .getUid();
        add_btn = findViewById(R.id.add_project_btn);


        bottomNavigation = ((BottomNavigationView) findViewById(R.id.bottom_navigation));
        layout = findViewById(R.id.frame_layout_home);
        getMyProfileData();

        getSupportFragmentManager().beginTransaction()
                                   .replace(R.id.frame_layout_home, new HomeFragment())
                                   .commit();

        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener()
        {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item)
            {
                switch (item.getItemId())
                {
                    case R.id.home_menu:
                        fragment = new HomeFragment();
                        add_btn.setVisibility(View.VISIBLE);
                        break;
                    case R.id.profile_menu:
                        fragment = new ProfileFragment(HomeActivity.this);
                        add_btn.setVisibility(View.GONE);
                        break;

                }

                getSupportFragmentManager().beginTransaction()
                                           .replace(R.id.frame_layout_home, fragment)
                                           .commit();

                return true;
            }
        });

        add_btn.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                Dialog dialog = new Dialog(HomeActivity.this);
                dialog.setContentView(R.layout.dialog_new_project);
                dialog.setCancelable(true);
                dialog.getWindow()
                      .setBackgroundDrawable(new ColorDrawable((Color.TRANSPARENT)));
                dialog.getWindow()
                      .getAttributes().windowAnimations = R.style.DialogAnimation;

                dialog.show();
                Window window = dialog.getWindow();
                window.setLayout(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);


                EditText project_name = dialog.findViewById(R.id.project_name);
                EditText description = dialog.findViewById(R.id.description);
                MaterialButton add_btn = dialog.findViewById(R.id.add_project_btn);
                MaterialButton add_field1 = dialog.findViewById(R.id.add_field1);
                MaterialButton add_field2 = dialog.findViewById(R.id.add_field2);
                MaterialButton add_field3 = dialog.findViewById(R.id.add_field3);
                LinearLayout show_layout1 = dialog.findViewById(R.id.show_layout1);
                LinearLayout show_layout2 = dialog.findViewById(R.id.show_layout2);
                LinearLayout show_layout3 = dialog.findViewById(R.id.show_layout3);
                Spinner addMoreField1 = dialog.findViewById(R.id.addMoreField1);
                LinearLayout addMoreField_bg1 = dialog.findViewById(R.id.addMoreField_bg1);
                LinearLayout liear1 = dialog.findViewById(R.id.liear1);
                TextInputLayout showEdit1 = dialog.findViewById(R.id.showEdit1);
                LinearLayout boolGetBg1 = dialog.findViewById(R.id.boolGetBg1);
                Spinner boolGet1 = dialog.findViewById(R.id.boolGet1);
                TextInputEditText fileName1 = dialog.findViewById(R.id.fileName1);
                TextInputEditText filedDetails1 = dialog.findViewById(R.id.filedDetails1);
                Spinner addMoreField2 = dialog.findViewById(R.id.addMoreField2);
                LinearLayout addMoreField_bg2 = dialog.findViewById(R.id.addMoreField_bg2);
                LinearLayout liear2 = dialog.findViewById(R.id.liear2);
                TextInputLayout showEdit2 = dialog.findViewById(R.id.showEdit2);
                LinearLayout boolGetBg2 = dialog.findViewById(R.id.boolGetBg2);
                Spinner boolGet2 = dialog.findViewById(R.id.boolGet2);
                TextInputEditText fileName2 = dialog.findViewById(R.id.fileName2);
                TextInputEditText filedDetails2 = dialog.findViewById(R.id.filedDetails2);
                Spinner addMoreField3 = dialog.findViewById(R.id.addMoreField3);
                LinearLayout addMoreField_bg3 = dialog.findViewById(R.id.addMoreField_bg3);
                LinearLayout liear3 = dialog.findViewById(R.id.liear3);
                TextInputLayout showEdit3 = dialog.findViewById(R.id.showEdit3);
                LinearLayout boolGetBg3 = dialog.findViewById(R.id.boolGetBg3);
                Spinner boolGet3 = dialog.findViewById(R.id.boolGet3);
                TextInputEditText fileName3 = dialog.findViewById(R.id.fileName3);
                TextInputEditText filedDetails3 = dialog.findViewById(R.id.filedDetails3);


                add_field3.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        check3 = null;
                        add_field3.setVisibility(View.GONE);

                        show_layout3.setVisibility(View.VISIBLE);
                        addMoreField_bg3.setVisibility(View.VISIBLE);
                    }
                });
                add_field2.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        check2 = null;
                        add_field2.setVisibility(View.GONE);
                        show_layout2.setVisibility(View.VISIBLE);
                        addMoreField_bg2.setVisibility(View.VISIBLE);
                    }
                });
                add_field1.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        check = null;
                        add_field1.setVisibility(View.GONE);
                        show_layout1.setVisibility(View.VISIBLE);
                        addMoreField_bg1.setVisibility(View.VISIBLE);
                    }
                });


                addMoreField3.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        if (adapterView.getItemAtPosition(i).toString().equals("String")) {
                            check3="String";
                            addMoreField_bg3.setVisibility(View.GONE);
                            liear3.setVisibility(View.VISIBLE);
                            showEdit3.setVisibility(View.VISIBLE);
                            boolGetBg3.setVisibility(View.GONE);
                            filedDetails3.setInputType(InputType.TYPE_CLASS_TEXT);
                        }else if (adapterView.getItemAtPosition(i).toString().equals("Integer")){
                            check3 = "Integer";
                            addMoreField_bg3.setVisibility(View.GONE);
                            liear3.setVisibility(View.VISIBLE);
                            showEdit3.setVisibility(View.VISIBLE);
                            boolGetBg3.setVisibility(View.GONE);
                            filedDetails3.setInputType(InputType.TYPE_CLASS_NUMBER);
                        }else if(adapterView.getItemAtPosition(i).toString().equals("Float")){
                            check3 = "Float";
                            addMoreField_bg3.setVisibility(View.GONE);
                            liear3.setVisibility(View.VISIBLE);
                            showEdit3.setVisibility(View.VISIBLE);
                            boolGetBg3.setVisibility(View.GONE);
                            filedDetails3.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
                        }else if (adapterView.getItemAtPosition(i).toString().equals("Boolean")){
                            check3 = "bool";
                            liear3.setVisibility(View.VISIBLE);
                            showEdit3.setVisibility(View.GONE);
                            boolGetBg3.setVisibility(View.VISIBLE);
                            addMoreField_bg3.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });

                addMoreField2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        if (adapterView.getItemAtPosition(i).toString().equals("String")) {
                            check2="String";
                            addMoreField_bg2.setVisibility(View.GONE);
                            liear2.setVisibility(View.VISIBLE);
                            showEdit2.setVisibility(View.VISIBLE);
                            boolGetBg2.setVisibility(View.GONE);
                            add_field3.setVisibility(View.VISIBLE);
                            filedDetails2.setInputType(InputType.TYPE_CLASS_TEXT);
                        }else if (adapterView.getItemAtPosition(i).toString().equals("Integer")){
                            check2 = "Integer";
                            addMoreField_bg2.setVisibility(View.GONE);
                            liear2.setVisibility(View.VISIBLE);
                            showEdit2.setVisibility(View.VISIBLE);
                            add_field3.setVisibility(View.VISIBLE);
                            boolGetBg2.setVisibility(View.GONE);
                            filedDetails2.setInputType(InputType.TYPE_CLASS_NUMBER);
                        }else if(adapterView.getItemAtPosition(i).toString().equals("Float")){
                            check2 = "Float";
                            addMoreField_bg2.setVisibility(View.GONE);
                            liear2.setVisibility(View.VISIBLE);
                            showEdit2.setVisibility(View.VISIBLE);
                            add_field3.setVisibility(View.VISIBLE);
                            boolGetBg2.setVisibility(View.GONE);
                            filedDetails2.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
                        }else if (adapterView.getItemAtPosition(i).toString().equals("Boolean")){
                            check2 = "bool";
                            liear2.setVisibility(View.VISIBLE);
                            showEdit2.setVisibility(View.GONE);
                            boolGetBg2.setVisibility(View.VISIBLE);
                            addMoreField_bg2.setVisibility(View.GONE);
                            add_field3.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });

                addMoreField1.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        if (adapterView.getItemAtPosition(i).toString().equals("String")) {
                            check="String";
                            addMoreField_bg1.setVisibility(View.GONE);
                            liear1.setVisibility(View.VISIBLE);
                            showEdit1.setVisibility(View.VISIBLE);
                            boolGetBg1.setVisibility(View.GONE);
                            add_field2.setVisibility(View.VISIBLE);
                            filedDetails1.setInputType(InputType.TYPE_CLASS_TEXT);
                        }else if (adapterView.getItemAtPosition(i).toString().equals("Integer")){
                            check = "Integer";
                            addMoreField_bg1.setVisibility(View.GONE);
                            liear1.setVisibility(View.VISIBLE);
                            showEdit1.setVisibility(View.VISIBLE);
                            add_field2.setVisibility(View.VISIBLE);
                            boolGetBg1.setVisibility(View.GONE);
                            filedDetails1.setInputType(InputType.TYPE_CLASS_NUMBER);
                        }else if(adapterView.getItemAtPosition(i).toString().equals("Float")){
                           check = "Float";
                            addMoreField_bg1.setVisibility(View.GONE);
                            liear1.setVisibility(View.VISIBLE);
                            showEdit1.setVisibility(View.VISIBLE);
                            add_field2.setVisibility(View.VISIBLE);
                            boolGetBg1.setVisibility(View.GONE);
                            filedDetails1.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
                        }else if (adapterView.getItemAtPosition(i).toString().equals("Boolean")){
                            check = "bool";
                            liear1.setVisibility(View.VISIBLE);
                            showEdit1.setVisibility(View.GONE);
                            boolGetBg1.setVisibility(View.VISIBLE);
                            addMoreField_bg1.setVisibility(View.GONE);
                            add_field2.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });

                add_btn.setOnClickListener(new View.OnClickListener()
                {
                    @Override
                    public void onClick(View view) {
                        String name = project_name.getText()
                                .toString();
                        String des = description.getText()
                                .toString();
                        String pur = "";
                        if (name.isEmpty() || des.isEmpty()) {
                            Toast.makeText(HomeActivity.this, "All Fields are Required", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (check == null && check2 ==null && check3 ==null) {

                            add_btn.setEnabled(false);
                            String id = System.currentTimeMillis() + "";
                            Project project = new Project(id, name, des, pur, false, null,"","","","","","");
                            usersRef.child(mUser.getUid())
                                    .child("projects")
                                    .child(id)
                                    .child("info")
                                    .setValue(project)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            dialog.dismiss();
                                            if (!task.isSuccessful()) {
                                                Toast.makeText(HomeActivity.this, task.getException()
                                                                .getMessage(), Toast.LENGTH_SHORT)
                                                        .show();
                                            }
                                        }
                                    });
                        }else if (Objects.equals(check, "bool") && Objects.equals(check2, "bool") && Objects.equals(check3, "bool")){
                            add_btn.setEnabled(false);
                            String id = System.currentTimeMillis()+"";
                            Project project = new Project(id, name, des, pur,false, null,fileName1.getText().toString(), boolGet1.getSelectedItem().toString(),fileName2.getText().toString(), boolGet2.getSelectedItem().toString(), fileName3.getText().toString(), boolGet3.getSelectedItem().toString());
                            usersRef.child(mUser.getUid())
                                    .child("projects")
                                    .child(id)
                                    .child("info")
                                    .setValue(project)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            dialog.dismiss();
                                            if (!task.isSuccessful()) {
                                                Toast.makeText(HomeActivity.this, task.getException()
                                                                .getMessage(), Toast.LENGTH_SHORT)
                                                        .show();
                                            }
                                        }
                                    });
                        }else if (Objects.equals(check, "bool") && !Objects.equals(check2, "bool") && !Objects.equals(check2, "bool")){
                            add_btn.setEnabled(false);
                            String id = System.currentTimeMillis()+"";
                            Project project = new Project(id, name, des, pur,false, null,fileName1.getText().toString(), boolGet1.getSelectedItem().toString(),fileName2.getText().toString(), filedDetails2.getText().toString(), fileName3.getText().toString(), filedDetails3.getText().toString());
                            usersRef.child(mUser.getUid())
                                    .child("projects")
                                    .child(id)
                                    .child("info")
                                    .setValue(project)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            dialog.dismiss();
                                            if (!task.isSuccessful()) {
                                                Toast.makeText(HomeActivity.this, task.getException()
                                                                .getMessage(), Toast.LENGTH_SHORT)
                                                        .show();
                                            }
                                        }
                                    });
                        }else if (Objects.equals(check, "bool") && Objects.equals(check2, "bool") && !Objects.equals(check2, "bool")){
                            add_btn.setEnabled(false);
                            String id = System.currentTimeMillis()+"";
                            Project project = new Project(id, name, des, pur,false, null,fileName1.getText().toString(), boolGet1.getSelectedItem().toString(),fileName2.getText().toString(), boolGet2.getSelectedItem().toString(), fileName3.getText().toString(), filedDetails3.getText().toString());
                            usersRef.child(mUser.getUid())
                                    .child("projects")
                                    .child(id)
                                    .child("info")
                                    .setValue(project)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            dialog.dismiss();
                                            if (!task.isSuccessful()) {
                                                Toast.makeText(HomeActivity.this, task.getException()
                                                                .getMessage(), Toast.LENGTH_SHORT)
                                                        .show();
                                            }
                                        }
                                    });
                        }else if (Objects.equals(check, "bool") && !Objects.equals(check2, "bool") && Objects.equals(check2, "bool")){
                            add_btn.setEnabled(false);
                            String id = System.currentTimeMillis()+"";
                            Project project = new Project(id, name, des, pur,false, null,fileName1.getText().toString(), boolGet1.getSelectedItem().toString(),fileName2.getText().toString(), filedDetails2.getText().toString(), fileName3.getText().toString(), boolGet3.getSelectedItem().toString());
                            usersRef.child(mUser.getUid())
                                    .child("projects")
                                    .child(id)
                                    .child("info")
                                    .setValue(project)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            dialog.dismiss();
                                            if (!task.isSuccessful()) {
                                                Toast.makeText(HomeActivity.this, task.getException()
                                                                .getMessage(), Toast.LENGTH_SHORT)
                                                        .show();
                                            }
                                        }
                                    });
                        }else if (!Objects.equals(check, "bool") && Objects.equals(check2, "bool") && Objects.equals(check2, "bool")){
                            add_btn.setEnabled(false);
                            String id = System.currentTimeMillis()+"";
                            Project project = new Project(id, name, des, pur,false, null,fileName1.getText().toString(), filedDetails1.getText().toString(),fileName2.getText().toString(), filedDetails2.getText().toString(), fileName3.getText().toString(), boolGet3.getSelectedItem().toString());
                            usersRef.child(mUser.getUid())
                                    .child("projects")
                                    .child(id)
                                    .child("info")
                                    .setValue(project)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            dialog.cancel();
                                            if (!task.isSuccessful()) {
                                                Toast.makeText(HomeActivity.this, task.getException()
                                                                .getMessage(), Toast.LENGTH_SHORT)
                                                        .show();
                                            }
                                        }
                                    });
                        }else{
                            add_btn.setEnabled(false);
                            String id = System.currentTimeMillis()+"";
                            Project project = new Project(id, name, des, pur,false, null,fileName1.getText().toString(), filedDetails1.getText().toString(),fileName2.getText().toString(), filedDetails2.getText().toString(), fileName3.getText().toString(), filedDetails3.getText().toString());
                            usersRef.child(mUser.getUid())
                                    .child("projects")
                                    .child(id)
                                    .child("info")
                                    .setValue(project)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            dialog.cancel();
                                            if (!task.isSuccessful()) {
                                                Toast.makeText(HomeActivity.this, task.getException()
                                                                .getMessage(), Toast.LENGTH_SHORT)
                                                        .show();
                                            }
                                        }
                                    });
                        }
                    }
                });
            }
        });



    }


    private void getMyProfileData()
    {
        String uid = FirebaseAuth.getInstance()
                                 .getCurrentUser()
                                 .getUid();
        usersRef.child(uid)
                .child("info")
                .addValueEventListener(new ValueEventListener()
                {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot)
                    {
                        mUser = snapshot.getValue(User.class);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error)
                    {

                    }
                });
    }


    public void getAllProjects()
    {
        usersRef.child(mAuth.getCurrentUser()
                            .getUid())
                .child("projects")
                .addValueEventListener(new ValueEventListener()
                {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot)
                    {
                        projectsList.clear();
                        allProjectsList.clear();
                        archivedProjectsList.clear();
                        for (DataSnapshot dataSnapshot : snapshot.getChildren())
                        {
                            Project project = dataSnapshot.child("info")
                                                          .getValue(Project.class);
                            allProjectsList.add(project);
                            if (!project.isArchived())
                            {
                                projectsList.add(project);
                            }
                            else
                            {
                                archivedProjectsList.add(project);
                            }

                            if (dataSnapshot.child("durations")
                                            .hasChildren())
                            {
                                ArrayList<Duration> durations = new ArrayList<>();
                                for (DataSnapshot durationSnapshot : dataSnapshot.child("durations")
                                                                                 .getChildren())
                                {
                                    Duration duration = durationSnapshot.getValue(Duration.class);
                                    durations.add(duration);
                                }
                                durationsMap.put(project.getId(), durations);
                            }
                        }

                        if (HomeFragment.adapter != null)
                        {
                            HomeFragment.adapter.notifyDataSetChanged();
                        }
                        if (ProjectsDurationsActivity.adapter != null)
                        {
                            ProjectsDurationsActivity.adapter.notifyDataSetChanged();
                        }
                        if (ArchivedProjectsActivity.adapter != null)
                        {
                            ArchivedProjectsActivity.adapter.notifyDataSetChanged();
                        }

                        if (listener != null)
                        {
                            listener.onProjectArchived(archivedProjectsList.size());
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error)
                    {

                    }
                });
    }


    @Override
    public void onBackPressed()
    {
        if (bottomNavigation.getSelectedItemId() != R.id.home_menu)
        {
            bottomNavigation.setSelectedItemId(R.id.home_menu);
            return;
        }
        super.onBackPressed();
    }

    public void setProjectsChangedListener(ProjectsChangedListener listener)
    {
        this.listener = listener;
    }

    @Override
    public void onResult(String message)
    {
        Toast.makeText(this, message, Toast.LENGTH_SHORT)
             .show();
    }

    public interface ProjectsChangedListener
    {
        void onProjectArchived(int num);
    }

    @Override
    protected void onResume() {
        super.onResume();
        getAllProjects();
    }
}