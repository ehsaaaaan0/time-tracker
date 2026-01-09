package dev.timetracker.Helpers;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import dev.timetracker.Models.Duration;
import dev.timetracker.Models.Project;
import dev.timetracker.Models.User;
import dev.timetracker.interfaces.DurationsListener;


public class StaticConfig
{
    public static DatabaseReference mainRef = FirebaseDatabase.getInstance()
                                                              .getReference();
    public static DatabaseReference usersRef = mainRef.child("users")
                                                      .getRef();
    public static String myID;
    public static User mUser = new User("", "User", "loading...", "https://test.com", "Email");

    public static HashMap<String, ArrayList<Duration>> durationsMap;
    public static ArrayList<String> allRegisteredUsersIds;
    public static List<Project> projectsList;
    public static List<Project> allProjectsList;
    public static List<Project> archivedProjectsList;

    private static SharedPreferences sharedPreferences;
    private static final String SHARED_PREFS_NAME = "loginSharedPrefs";


    public static void saveLoginInfo(Context context, String user_id)
    {
        sharedPreferences = context.getSharedPreferences(SHARED_PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("user_id", user_id);
        editor.apply();
    }

    public static LoginSharedPreferences getSavedLogin(Context context)
    {
        SharedPreferences loginPrefs = context.getSharedPreferences(SHARED_PREFS_NAME, MODE_PRIVATE);
        String user_id = loginPrefs.getString("user_id", "");

        return new LoginSharedPreferences(user_id);
    }

    public static void addProject(Project project)
    {
        usersRef.child(myID)
                .child("projects")
                .child(project.getId())
                .child("info")
                .setValue(project);
    }

    public static void addDurations(DurationsListener listener, String project_id, ArrayList<Duration> durations)
    {
        usersRef.child(myID)
                .child("projects")
                .child(project_id)
                .child("durations")
                .setValue(durations)
                .addOnCompleteListener(new OnCompleteListener<Void>()
                {
                    @Override
                    public void onComplete(@NonNull Task<Void> task)
                    {
                        listener.onDurationAddCompleted(task);
                    }
                });
    }


    public static void deleteProject(Context context, String project_id)
    {
        usersRef.child(myID)
                .child("projects")
                .child(project_id)
                .removeValue()
                .addOnCompleteListener(new OnCompleteListener<Void>()
                {
                    @Override
                    public void onComplete(@NonNull Task<Void> task)
                    {
                        if (task.isSuccessful())
                        {
                            Toast.makeText(context, "Project Deleted", Toast.LENGTH_SHORT)
                                 .show();
                        }
                        else
                        {
                            Toast.makeText(context, task.getException()
                                                        .getMessage(), Toast.LENGTH_SHORT)
                                 .show();
                        }
                    }
                });
    }

    public static void removeDuration(Context context, String project_id, String duration_id)
    {
        usersRef.child(myID)
                .child("projects")
                .child(project_id)
                .child("durations")
                .child(duration_id)
                .removeValue()
                .addOnCompleteListener(new OnCompleteListener<Void>()
                {
                    @Override
                    public void onComplete(@NonNull Task<Void> task)
                    {
                        if (!task.isSuccessful())
                        {
                            Toast.makeText(context, task.getException()
                                                        .getMessage(), Toast.LENGTH_SHORT)
                                 .show();
                        }
                    }
                });
    }

    public static void googleUser(User user)
    {
        if (!userAlreadyExists(user.getUid()))
        {
            usersRef.child(user.getUid())
                    .child("info")
                    .setValue(user);
        }
    }

    public static void addUser(User user)
    {
        usersRef.child(user.getUid())
                .child("info")
                .setValue(user);
    }

    private static boolean userAlreadyExists(String id)
    {
        return allRegisteredUsersIds.contains(id);
    }

    public static void getAllUsersIds()
    {
        usersRef.addValueEventListener(new ValueEventListener()
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot)
            {
                allRegisteredUsersIds.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren())
                {
                    allRegisteredUsersIds.add(snapshot.getKey());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError)
            {

            }
        });
    }

    public static Project getProjectByID(String id)
    {
        for (Project project : allProjectsList)
        {
            if (project.getId()
                       .equals(id))
            {
                return project;
            }
        }
        return null;
    }

}
