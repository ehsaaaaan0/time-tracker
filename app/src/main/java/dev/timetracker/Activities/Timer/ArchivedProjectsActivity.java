package dev.timetracker.Activities.Timer;

import static dev.timetracker.Helpers.StaticConfig.getProjectByID;
import static dev.timetracker.Helpers.StaticConfig.mUser;
import static dev.timetracker.Helpers.StaticConfig.archivedProjectsList;
import static dev.timetracker.Helpers.StaticConfig.usersRef;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.nikhilpanju.recyclerviewenhanced.RecyclerTouchListener;

import dev.timetracker.Adapters.ArchivedProjectsAdapter;
import dev.timetracker.Helpers.StaticConfig;
import dev.timetracker.Helpers.Utils;
import dev.timetracker.LocaleUtils;
import dev.timetracker.Models.Project;
import dev.timetracker.R;
import dev.timetracker.databinding.ActivityArchivedProjectsBinding;

public class ArchivedProjectsActivity extends AppCompatActivity
{
    ActivityArchivedProjectsBinding binding;
    public static ArchivedProjectsAdapter adapter;
    private RecyclerTouchListener onTouchListener;

    public ArchivedProjectsActivity()
    {        LocaleUtils.updateConfig(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        binding = ActivityArchivedProjectsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new ArchivedProjectsAdapter(this);
        binding.archivedProjectsRv.setAdapter(adapter);
        RecyclerView.LayoutManager manager = new LinearLayoutManager(this);
        manager.setAutoMeasureEnabled(true);
        binding.archivedProjectsRv.setLayoutManager(manager);

        onTouchListener = new RecyclerTouchListener(this, binding.archivedProjectsRv);
        onTouchListener.setSwipeOptionViews(R.id.delete, R.id.edit, R.id.unarchive)
                       .setSwipeable(R.id.rowFG, R.id.rowBG, new RecyclerTouchListener.OnSwipeOptionsClickListener()
                       {
                           @Override
                           public void onSwipeOptionClicked(int viewID, int position)
                           {
                               if (viewID == R.id.delete)
                               {
                                   Project project = archivedProjectsList.get(position);
                                   Utils.showAlertDialogWithButtons(ArchivedProjectsActivity.this, "Delete Project", "Dou you really want to delete this projects. You'll lose all your durations progress.", 0, "Yes", new DialogInterface.OnClickListener()
                                   {
                                       @Override
                                       public void onClick(DialogInterface dialogInterface, int i)
                                       {
                                           ProgressDialog progressDialog = new ProgressDialog(ArchivedProjectsActivity.this);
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
                                                               Toast.makeText(ArchivedProjectsActivity.this, task.getException()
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
                               else if (viewID == R.id.unarchive)
                               {
                                   Project project = archivedProjectsList.get(position);
                                   project.setArchived(false);
                                   String id = project.getId();
                                   StaticConfig.addProject(project);
                                   if (archivedProjectsList.size() == 0)
                                   {
                                       finish();
                                   }
                                   View parentLayout = ArchivedProjectsActivity.this.findViewById(android.R.id.content);
                                   Snackbar.make(parentLayout, "Unarchived Project '" + project.getName() + "'", Snackbar.LENGTH_LONG)
                                           .setAction("Undo", new View.OnClickListener()
                                           {
                                               @Override
                                               public void onClick(View view)
                                               {
                                                   Project archivedProject = getProjectByID(id);
                                                   archivedProject.setArchived(true);
                                                   StaticConfig.addProject(archivedProject);


                                               }
                                           })
                                           .setActionTextColor(getResources().getColor(android.R.color.holo_red_light))
                                           .show();
                               }
                               else if (viewID == R.id.edit)
                               {
                                   Project project = archivedProjectsList.get(position);
                                   Dialog dialog = new Dialog(ArchivedProjectsActivity.this);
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

                                   project_name.setText(project.getName());
                                   description.setText(project.getDescription());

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
                                               return;
                                           }
                                           project.setName(name);
                                           project.setDescription(des);
                                           add_btn.setEnabled(false);
                                           usersRef.child(mUser.getUid())
                                                   .child("projects")
                                                   .child(project.getId())
                                                   .child("info")
                                                   .setValue(project)
                                                   .addOnCompleteListener(new OnCompleteListener<Void>()
                                                   {
                                                       @Override
                                                       public void onComplete(@NonNull Task<Void> task)
                                                       {
                                                           dialog.cancel();
                                                           if (!task.isSuccessful())
                                                           {
                                                               Toast.makeText(ArchivedProjectsActivity.this, task.getException()
                                                                                                 .getMessage(), Toast.LENGTH_SHORT)
                                                                    .show();
                                                           }
                                                       }
                                                   });
                                       }
                                   });
                               }
                           }
                       });


        binding.backBtn.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                onBackPressed();
            }
        });
    }



    @Override
    public void onResume()
    {
        binding.archivedProjectsRv.addOnItemTouchListener(onTouchListener);
        super.onResume();
    }

    @Override
    public void onPause()
    {
        binding.archivedProjectsRv.removeOnItemTouchListener(onTouchListener);
        super.onPause();
    }
}