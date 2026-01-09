package dev.timetracker.Fragmentes;


import static dev.timetracker.Helpers.StaticConfig.archivedProjectsList;
import static dev.timetracker.Helpers.StaticConfig.getProjectByID;
import static dev.timetracker.Helpers.StaticConfig.mUser;
import static dev.timetracker.Helpers.StaticConfig.projectsList;
import static dev.timetracker.Helpers.StaticConfig.usersRef;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.nikhilpanju.recyclerviewenhanced.RecyclerTouchListener;

import java.util.Comparator;
import java.util.Objects;

import dev.timetracker.Activities.OtherActivity.HomeActivity;
import dev.timetracker.Activities.Timer.ArchivedProjectsActivity;
import dev.timetracker.Adapters.ProjectsAdapter;
import dev.timetracker.Helpers.StaticConfig;
import dev.timetracker.Helpers.Utils;
import dev.timetracker.Models.Project;
import dev.timetracker.R;

public class HomeFragment extends Fragment implements HomeActivity.ProjectsChangedListener
{

    private RecyclerView projects_rv;
    public static ProjectsAdapter adapter;
    RecyclerTouchListener onTouchListener;
    private TextView archived_tv;
    private LinearLayout archived_projects_layout;
    String check;
    String check2;
    String check3;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        ((HomeActivity) getActivity()).setProjectsChangedListener(this);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        projects_rv = view.findViewById(R.id.home_rv);
        adapter = new ProjectsAdapter(getActivity());
        projects_rv.setAdapter(adapter);

        RecyclerView.LayoutManager manager = new LinearLayoutManager(getActivity());
        manager.setAutoMeasureEnabled(true);
        projects_rv.setLayoutManager(manager);
        archived_projects_layout = view.findViewById(R.id.archived_projects_layout);
        archived_tv = view.findViewById(R.id.archived_tv);



        if (archivedProjectsList.size() > 0)
        {
            archived_tv.setText("Archived (" + archivedProjectsList.size() + ")");
            archived_projects_layout.setVisibility(View.VISIBLE);
        }
        else
        {
            archived_projects_layout.setVisibility(View.GONE);
        }

        onTouchListener = new RecyclerTouchListener(getActivity(), projects_rv);

        onTouchListener.setSwipeOptionViews(R.id.delete, R.id.edit, R.id.archive)
                       .setSwipeable(R.id.rowFG, R.id.rowBG, new RecyclerTouchListener.OnSwipeOptionsClickListener()
                       {
                           @Override
                           public void onSwipeOptionClicked(int viewID, int position)
                           {
                               if (viewID == R.id.delete)
                               {
                                   Project project = projectsList.get(position);
                                   Utils.showAlertDialogWithButtons(getActivity(), "Delete Project", "Dou you really want to delete this projects. You'll lose all your durations progress.", 0, "Yes", new DialogInterface.OnClickListener()
                                   {
                                       @Override
                                       public void onClick(DialogInterface dialogInterface, int i)
                                       {
                                           ProgressDialog progressDialog = new ProgressDialog(getActivity());
                                           progressDialog.setMessage("Please Wait");
                                           progressDialog.setCancelable(false);
                                           progressDialog.show();
                                           usersRef.child(FirebaseAuth.getInstance()
                                                                      .getCurrentUser()
                                                                      .getUid())
                                                   .child("projects")
                                                   .child(project.getId())
                                                   .removeValue()
                                                   .addOnCompleteListener(new OnCompleteListener<Void>()
                                                   {
                                                       @Override
                                                       public void onComplete(@NonNull Task<Void> task)
                                                       {
                                                           dialogInterface.cancel();
                                                           progressDialog.cancel();
                                                           if (!task.isSuccessful())
                                                           {
                                                               Toast.makeText(getActivity(), task.getException()
                                                                                                 .getMessage(), Toast.LENGTH_SHORT)
                                                                    .show();
                                                           }
                                                       }
                                                   });
                                       }
                                   }, "No", new DialogInterface.OnClickListener()
                                   {
                                       @Override
                                       public void onClick(DialogInterface dialogInterface, int i)
                                       {
                                           dialogInterface.cancel();
                                       }
                                   });
                               }
                               else if (viewID == R.id.archive)
                               {
                                   Project project = projectsList.get(position);
                                   project.setArchived(true);
                                   String id = project.getId();
                                   StaticConfig.addProject(project);
                                   View parentLayout = getActivity().findViewById(android.R.id.content);
                                   Snackbar.make(parentLayout, "Archived Project '" + project.getName() + "'", Snackbar.LENGTH_LONG)
                                           .setAction("Undo", new View.OnClickListener()
                                           {
                                               @Override
                                               public void onClick(View view)
                                               {
                                                   Project archivedProject = getProjectByID(id);
                                                   archivedProject.setArchived(false);
                                                   StaticConfig.addProject(archivedProject);
                                               }
                                           })
                                           .setActionTextColor(getResources().getColor(android.R.color.holo_red_light))
                                           .show();
                               }

                               else if (viewID == R.id.edit){
                                   Project project = projectsList.get(position);
                                   Dialog dialog = new Dialog(getActivity());
                                   dialog.setContentView(R.layout.dialog_update_project);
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

                                   project_name.setText(project.getName());
                                   description.setText(project.getDescription());

                                   if (!project.getName1().isEmpty()){
                                       add_field1.setVisibility(View.GONE);
                                       add_field2.setVisibility(View.VISIBLE);
                                       show_layout1.setVisibility(View.VISIBLE);
                                       addMoreField_bg1.setVisibility(View.GONE);
                                       liear1.setVisibility(View.VISIBLE);
                                       fileName1.setText(project.getName1());
                                       if (project.getDetails1().equals("True")||project.getDetails1().equals("False")){
                                           showEdit1.setVisibility(View.GONE);
                                           boolGetBg1.setVisibility(View.VISIBLE);

                                       }else{
                                           showEdit1.setVisibility(View.VISIBLE);
                                           boolGetBg1.setVisibility(View.GONE);
                                           filedDetails1.setText(project.getDetails1());
                                       }
                                   }

                                   if (!project.getName2().isEmpty()){
                                       add_field2.setVisibility(View.GONE);
                                       add_field3.setVisibility(View.VISIBLE);
                                       add_field1.setVisibility(View.GONE);
                                       show_layout2.setVisibility(View.VISIBLE);
                                       addMoreField_bg2.setVisibility(View.GONE);
                                       liear2.setVisibility(View.VISIBLE);
                                       fileName2.setText(project.getName2());
                                       if (project.getDetails2().equals("True")||project.getDetails2().equals("False")){
                                           showEdit2.setVisibility(View.GONE);
                                           boolGetBg2.setVisibility(View.VISIBLE);

                                       }else{
                                           showEdit2.setVisibility(View.VISIBLE);
                                           boolGetBg2.setVisibility(View.GONE);
                                           filedDetails2.setText(project.getDetails2());
                                       }
                                   }
                                   if (!project.getName3().isEmpty()){
                                       add_field2.setVisibility(View.GONE);
                                       add_field3.setVisibility(View.GONE);
                                       add_field1.setVisibility(View.GONE);
                                       show_layout3.setVisibility(View.VISIBLE);
                                       addMoreField_bg3.setVisibility(View.GONE);
                                       liear3.setVisibility(View.VISIBLE);
                                       fileName3.setText(project.getName3());
                                       if (project.getDetails3().equals("True")||project.getDetails3().equals("False")){
                                           showEdit3.setVisibility(View.GONE);
                                           boolGetBg3.setVisibility(View.VISIBLE);

                                       }else{
                                           showEdit3.setVisibility(View.VISIBLE);
                                           boolGetBg3.setVisibility(View.GONE);
                                           filedDetails3.setText(project.getDetails3());
                                       }
                                   }



                                   add_btn.setOnClickListener(new View.OnClickListener()
                                   {
                                       @Override
                                       public void onClick(View view)
                                       {
                                           String name = project_name.getText()
                                                   .toString();
                                           String des = description.getText()
                                                   .toString();

                                           if (name.isEmpty() || des.isEmpty())
                                           {
                                               Toast.makeText(getContext(), "All Fields Required", Toast.LENGTH_SHORT).show();
                                               return;
                                           }
                                               if (Objects.equals(check, "bool") && Objects.equals(check2, "bool") && Objects.equals(check3, "bool")){
                                               add_btn.setEnabled(false);
                                               String id = project.getId();
                                               Project project = new Project(id, name, des, "",false, null,fileName1.getText().toString(), boolGet1.getSelectedItem().toString(),fileName2.getText().toString(), boolGet2.getSelectedItem().toString(), fileName3.getText().toString(), boolGet3.getSelectedItem().toString());
                                               usersRef.child(mUser.getUid())
                                                       .child("projects")
                                                       .child(project.getId())
                                                       .child("info")
                                                       .setValue(project)
                                                       .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                           @Override
                                                           public void onComplete(@NonNull Task<Void> task) {
                                                               dialog.dismiss();
                                                               adapter.notifyItemChanged(position);
                                                               adapter.notifyDataSetChanged();
                                                               if (!task.isSuccessful()) {
                                                                   Toast.makeText(getContext(), task.getException()
                                                                                   .getMessage(), Toast.LENGTH_SHORT)
                                                                           .show();
                                                               }
                                                           }
                                                       });
                                           }else if (Objects.equals(check, "bool") && !Objects.equals(check2, "bool") && !Objects.equals(check2, "bool")){
                                               add_btn.setEnabled(false);
                                               String id = project.getId();
                                               Project project = new Project(id, name, des, "",false, null,fileName1.getText().toString(), boolGet1.getSelectedItem().toString(),fileName2.getText().toString(), filedDetails2.getText().toString(), fileName3.getText().toString(), filedDetails3.getText().toString());
                                               usersRef.child(mUser.getUid())
                                                       .child("projects")
                                                       .child(project.getId())
                                                       .child("info")
                                                       .setValue(project)
                                                       .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                           @Override
                                                           public void onComplete(@NonNull Task<Void> task) {
                                                               dialog.dismiss();
                                                               adapter.notifyItemChanged(position);
                                                               adapter.notifyDataSetChanged();
                                                               if (!task.isSuccessful()) {
                                                                   Toast.makeText(getContext(), task.getException()
                                                                                   .getMessage(), Toast.LENGTH_SHORT)
                                                                           .show();
                                                               }
                                                           }
                                                       });
                                           }else if (Objects.equals(check, "bool") && Objects.equals(check2, "bool") && !Objects.equals(check2, "bool")){
                                               add_btn.setEnabled(false);
                                               String id = project.getId();
                                               Project project = new Project(id, name, des, "",false, null,fileName1.getText().toString(), boolGet1.getSelectedItem().toString(),fileName2.getText().toString(), boolGet2.getSelectedItem().toString(), fileName3.getText().toString(), filedDetails3.getText().toString());
                                               usersRef.child(mUser.getUid())
                                                       .child("projects")
                                                       .child(project.getId())
                                                       .child("info")
                                                       .setValue(project)
                                                       .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                           @Override
                                                           public void onComplete(@NonNull Task<Void> task) {
                                                               dialog.dismiss();
                                                               adapter.notifyItemChanged(position);
                                                               adapter.notifyDataSetChanged();
                                                               if (!task.isSuccessful()) {
                                                                   Toast.makeText(getContext(), task.getException()
                                                                                   .getMessage(), Toast.LENGTH_SHORT)
                                                                           .show();
                                                               }
                                                           }
                                                       });
                                           }else if (Objects.equals(check, "bool") && !Objects.equals(check2, "bool") && Objects.equals(check2, "bool")){
                                               add_btn.setEnabled(false);
                                               String id =project.getId();
                                               Project project = new Project(id, name, des, "",false, null,fileName1.getText().toString(), boolGet1.getSelectedItem().toString(),fileName2.getText().toString(), filedDetails2.getText().toString(), fileName3.getText().toString(), boolGet3.getSelectedItem().toString());
                                               usersRef.child(mUser.getUid())
                                                       .child("projects")
                                                       .child(project.getId())
                                                       .child("info")
                                                       .setValue(project)
                                                       .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                           @Override
                                                           public void onComplete(@NonNull Task<Void> task) {
                                                               dialog.dismiss();
                                                               adapter.notifyItemChanged(position);
                                                               if (!task.isSuccessful()) {
                                                                   Toast.makeText(getContext(), task.getException()
                                                                                   .getMessage(), Toast.LENGTH_SHORT)
                                                                           .show();
                                                               }
                                                           }
                                                       });
                                           }else if (!Objects.equals(check, "bool") && Objects.equals(check2, "bool") && Objects.equals(check2, "bool")){
                                               add_btn.setEnabled(false);
                                               String id = project.getId();
                                               Project project = new Project(id, name, des, "",false, null,fileName1.getText().toString(), filedDetails1.getText().toString(),fileName2.getText().toString(), filedDetails2.getText().toString(), fileName3.getText().toString(), boolGet3.getSelectedItem().toString());
                                               usersRef.child(mUser.getUid())
                                                       .child("projects")
                                                       .child(project.getId())
                                                       .child("info")
                                                       .setValue(project)
                                                       .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                           @Override
                                                           public void onComplete(@NonNull Task<Void> task) {
                                                               dialog.cancel();
                                                               adapter.notifyItemChanged(position);
                                                               adapter.notifyDataSetChanged();
                                                               if (!task.isSuccessful()) {
                                                                   Toast.makeText(getContext(), task.getException()
                                                                                   .getMessage(), Toast.LENGTH_SHORT)
                                                                           .show();
                                                               }
                                                           }
                                                       });
                                           }else{
                                               add_btn.setEnabled(false);
                                               String id = project.getId();
                                               Project project = new Project(id, name, des, "",false, null,fileName1.getText().toString(), filedDetails1.getText().toString(),fileName2.getText().toString(), filedDetails2.getText().toString(), fileName3.getText().toString(), filedDetails3.getText().toString());
                                               usersRef.child(mUser.getUid())
                                                       .child("projects")
                                                       .child(project.getId())
                                                       .child("info")
                                                       .setValue(project)
                                                       .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                           @Override
                                                           public void onComplete(@NonNull Task<Void> task) {
                                                               dialog.cancel();
                                                               adapter.notifyItemChanged(position);
                                                               adapter.notifyDataSetChanged();
                                                               if (!task.isSuccessful()) {
                                                                   Toast.makeText(getContext(), task.getException()
                                                                                   .getMessage(), Toast.LENGTH_SHORT)
                                                                           .show();
                                                               }
                                                           }
                                                       });
                                           }



                                           adapter.notifyDataSetChanged();
                                       }
                                   });
                               }
                           }
                       });

        view.findViewById(R.id.ascending_sort)
            .setOnClickListener(new View.OnClickListener()
            {
                @RequiresApi (api = Build.VERSION_CODES.N)
                @Override
                public void onClick(View view)
                {
                    projectsList.sort(Comparator.comparing(Project::getId));
                    if (adapter != null)
                    {
                        adapter.notifyDataSetChanged();
                    }
                }
            });

        view.findViewById(R.id.descending_sort)
            .setOnClickListener(new View.OnClickListener()
            {
                @RequiresApi (api = Build.VERSION_CODES.N)
                @Override
                public void onClick(View view)
                {
                    projectsList.sort(Comparator.comparing(Project::getId)
                                                .reversed());
                    if (adapter != null)
                    {
                        adapter.notifyDataSetChanged();
                    }
                }
            });

        EditText search_et = view.findViewById(R.id.search_item);
        search_et.addTextChangedListener(new TextWatcher()
        {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2)
            {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2)
            {
                String text = charSequence.toString();
                adapter.getFilter()
                       .filter(text.toLowerCase());
            }

            @Override
            public void afterTextChanged(Editable editable)
            {

            }
        });

        view.findViewById(R.id.archived_projects_layout).setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                startActivity(new Intent(getActivity(), ArchivedProjectsActivity.class));
            }
        });

        return view;
    }

    @Override
    public void onResume()
    {
        projects_rv.addOnItemTouchListener(onTouchListener);
        super.onResume();
    }

    @Override
    public void onPause()
    {
        projects_rv.removeOnItemTouchListener(onTouchListener);
        super.onPause();
    }

    @Override
    public void onProjectArchived(int num)
    {
        if (num > 0)
        {
            archived_projects_layout.setVisibility(View.VISIBLE);
            archived_tv.setText("Archived (" + num + ")");
        }
        else
        {
            archived_projects_layout.setVisibility(View.GONE);
        }
    }
}