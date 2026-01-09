package dev.timetracker.Fragmentes;

import static android.app.Activity.RESULT_OK;
import static dev.timetracker.Helpers.StaticConfig.mUser;
import static dev.timetracker.Helpers.StaticConfig.myID;
import static dev.timetracker.Helpers.StaticConfig.usersRef;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.UploadTask;
import com.microprogramer.library.CircularImageView;
import com.microprogramers.library.PermissionAsker;
import com.squareup.picasso.Picasso;
import com.theartofdev.edmodo.cropper.CropImage;
import com.theartofdev.edmodo.cropper.CropImageView;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import dev.timetracker.Activities.Registration.LogInActivity;
import dev.timetracker.LocaleUtils;
import dev.timetracker.R;
import dev.timetracker.interfaces.ResultListener;

public class ProfileFragment extends Fragment implements View.OnClickListener
{
    private CircularImageView me_avatar;
    private Button edit_me_avatar;
    private ProgressBar image_loading;
    private final String[] StoragePermissions
            = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
    private ResultListener resultListener;

    public ProfileFragment(ResultListener resultListener)
    {
        this.resultListener = resultListener;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        Picasso.get()
               .load(mUser.getPic_url())
               .into((CircularImageView) view.findViewById(R.id.circularImageView));

        TextView user_name = view.findViewById(R.id.user_name), user_email
                = view.findViewById(R.id.user_email);

        me_avatar = view.findViewById(R.id.circularImageView);
        edit_me_avatar = view.findViewById(R.id.edit_me_avatar);
        image_loading = view.findViewById(R.id.image_loading);

        me_avatar.setOnClickListener(this);
        edit_me_avatar.setOnClickListener(this);


        user_email.setText(mUser.getEmail());
        user_name.setText(mUser.getName());

        view.findViewById(R.id.sign_out)
            .setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View view)
                {
                    AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
                    builder.setMessage("Do you really want to sign out?");
                    builder.setPositiveButton("Yes", new DialogInterface.OnClickListener()
                           {
                               @Override
                               public void onClick(DialogInterface dialogInterface, int i)
                               {
                                   FirebaseAuth.getInstance()
                                               .signOut();
                                   startActivity(new Intent(getActivity(), LogInActivity.class));
                                   getActivity().finishAffinity();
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
            });

        view.findViewById(R.id.change_password)
            .setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View view)
                {
                    if (mUser.getAccountType()
                             .toLowerCase()
                             .equals("google"))
                    {
                        resultListener.onResult("You can't change password because you're logged in with google account");
                    }

                    else
                    {
                        Dialog dialog = new Dialog(getActivity());
                        dialog.setContentView(R.layout.dialog_change_password);
                        dialog.setCancelable(true);
                        dialog.getWindow()
                              .setBackgroundDrawable(new ColorDrawable((Color.TRANSPARENT)));
                        dialog.getWindow()
                              .getAttributes().windowAnimations = R.style.DialogAnimation;
                        dialog.show();
                        Window window = dialog.getWindow();
                        window.setLayout(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);


                        EditText mCurrent_mail = dialog.findViewById(R.id.edt_current_email),
                                new_pass = dialog.findViewById(R.id.edt_new_password), current_passw
                                = dialog.findViewById(R.id.edt_current_password);
                        mCurrent_mail.setText(mUser.getEmail());
                        dialog.findViewById(R.id.dialog_update_btn)
                              .setOnClickListener(new View.OnClickListener()
                              {
                                  @Override
                                  public void onClick(View view)
                                  {
                                      String current_email = mCurrent_mail.getText()
                                                                          .toString(), new_password
                                              = new_pass.getText()
                                                        .toString(), current_password
                                              = current_passw.getText()
                                                             .toString();

                                      if (current_email.isEmpty() || new_password.isEmpty() ||
                                          current_password.isEmpty())
                                      {
                                          resultListener.onResult("Nothing should be empty");
                                          return;
                                      }

                                      dialog.findViewById(R.id.dialog_update_btn)
                                            .setEnabled(false);

                                      FirebaseUser user = FirebaseAuth.getInstance()
                                                                      .getCurrentUser();

// Get auth credentials from the user for re-authentication. The example below shows
// email and password credentials but there are multiple possible providers,
// such as GoogleAuthProvider or FacebookAuthProvider.
                                      AuthCredential credential
                                              = EmailAuthProvider.getCredential(current_email, current_password);
                                      user.reauthenticate(credential)
                                          .addOnCompleteListener(new OnCompleteListener<Void>()
                                          {
                                              @Override
                                              public void onComplete(@NonNull Task<Void> task)
                                              {
                                                  if (task.isSuccessful())
                                                  {
                                                      user.updatePassword(new_password)
                                                          .addOnCompleteListener(new OnCompleteListener<Void>()
                                                          {
                                                              @Override
                                                              public void onComplete(
                                                                      @NonNull Task<Void> task)
                                                              {
                                                                  dialog.cancel();

                                                                  if (task.isSuccessful())
                                                                  {
                                                                      Log.d("TAG", "Password updated");

                                                                      resultListener.onResult("Password Updated");
                                                                  }
                                                                  else
                                                                  {
                                                                      Log.d("TAG", "Error password not updated");

                                                                      resultListener.onResult(task.getException()
                                                                                                  .getMessage());
                                                                  }
                                                              }
                                                          })
                                                          .addOnFailureListener(new OnFailureListener()
                                                          {
                                                              @Override
                                                              public void onFailure(
                                                                      @NonNull Exception e)
                                                              {
                                                                  resultListener.onResult(e.getMessage());
                                                              }
                                                          });
                                                  }
                                                  else
                                                  {
                                                      String exception = task.getException()
                                                                             .getMessage();
                                                      resultListener.onResult(exception);
                                                  }
                                              }
                                          });
                                  }

                              });
                    }
                }
            });

        view.findViewById(R.id.change_language)
            .setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    PopupMenu popup = new PopupMenu(getActivity(), v);
                    popup.getMenuInflater()
                         .inflate(R.menu.language_menu, popup.getMenu());

                    popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener()
                    {
                        @SuppressLint ("NonConstantResourceId")
                        public boolean onMenuItemClick(MenuItem item)
                        {
                            switch (item.getItemId()){
                                case R.id.en:
                                    LocaleUtils.changeLocales(getActivity(), "en");
                                    break;
                                case R.id.fr:
                                    LocaleUtils.changeLocales(getActivity(), "fr");
                                    break;
                                case R.id.de:
                                    LocaleUtils.changeLocales(getActivity(), "de");
                                    break;
                            }
                            return true;
                        }
                    });

                    popup.show();
                }
            });


        return view;
    }

    @Override
    public void onClick(View view)
    {
        int id = view.getId();
        switch (id)
        {
            case R.id.edit_me_avatar:
            case R.id.circularImageView:
                if (PermissionAsker.hasPermissions(getActivity(), StoragePermissions))
                {
                    selectImage();
                }
                else
                {
                    PermissionAsker.getUserPermissions(getActivity(), StoragePermissions);
                }

                break;
        }

    }


    private void selectImage()
    {
        Intent intent
                = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, 1);
    }

    @RequiresApi (api = Build.VERSION_CODES.KITKAT)
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data)
    {

        if (resultCode == RESULT_OK && data != null)
        {
            Uri selectedImage = data.getData();
            if (selectedImage != null)
            {
                CropImage.activity(selectedImage)
                         .setGuidelines(CropImageView.Guidelines.ON)
                         .start(getContext(), this);
            }

        }
        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE)
        {
            CropImage.ActivityResult result = CropImage.getActivityResult(data);
            if (resultCode == RESULT_OK)
            {
                Uri resultUri = result.getUri();


                Bitmap bitmap = null;
                try
                {
                    bitmap
                            = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), resultUri);
                }
                catch (IOException e)
                {
                    e.printStackTrace();
                }

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 40, baos);
                final byte[] imageData = baos.toByteArray();

                image_loading.setVisibility(View.VISIBLE);
                Bitmap finalBitmap = bitmap;
                FirebaseStorage.getInstance()
                               .getReference()
                               .child("users_profile_pics")
                               .child(myID)
                               .child("profile_pic")
                               .putBytes(imageData)
                               .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>()
                               {
                                   @Override
                                   public void onSuccess(UploadTask.TaskSnapshot taskSnapshot)
                                   {

                                       taskSnapshot.getMetadata()
                                                   .getReference()
                                                   .getDownloadUrl()
                                                   .addOnCompleteListener(new OnCompleteListener<Uri>()
                                                   {
                                                       @Override
                                                       public void onComplete(
                                                               @NonNull Task<Uri> task)
                                                       {

                                                           usersRef.child(myID)
                                                                   .child("info")
                                                                   .child("pic_url")
                                                                   .setValue(task.getResult()
                                                                                 .toString());
                                                           Snackbar.make(getView(), "Profile Pic Updated Successfully", Snackbar.LENGTH_LONG)
                                                                   .setAction("Action", null)
                                                                   .show();


                                                           new Handler().postDelayed(new Runnable()
                                                           {
                                                               @Override
                                                               public void run()
                                                               {
                                                                   Picasso.get()
                                                                          .load(mUser.getPic_url())
                                                                          .into(me_avatar);
                                                                   image_loading.setVisibility(View.GONE);
                                                               }
                                                           }, 1000);
                                                       }
                                                   });
                                   }
                               });


            }
            else if (resultCode == CropImage.CROP_IMAGE_ACTIVITY_RESULT_ERROR_CODE)
            {
                Exception error = result.getError();
                resultListener.onResult(error.getMessage());
            }
        }
    }

}