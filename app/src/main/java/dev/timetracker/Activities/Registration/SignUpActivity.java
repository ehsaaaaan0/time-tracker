package dev.timetracker.Activities.Registration;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import dev.timetracker.Activities.OtherActivity.HomeActivity;
import dev.timetracker.Activities.Timer.StopTimerActivity;
import dev.timetracker.Helpers.StaticConfig;
import dev.timetracker.LocaleUtils;
import dev.timetracker.Models.User;
import dev.timetracker.R;
import dev.timetracker.databinding.ActivitySignUpBinding;

public class SignUpActivity extends AppCompatActivity {

    ActivitySignUpBinding binding;
    GoogleSignInClient mGoogleSignInClient;
    FirebaseAuth mAuth;
    private int RC_SIGN_IN = 1;

    public SignUpActivity()
    {
        LocaleUtils.updateConfig(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestIdToken(getString(R.string.default_web_client_id))
                                                                                                      .requestEmail()
                                                                                                      .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
        mAuth = FirebaseAuth.getInstance();

        binding.logIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        findViewById(R.id.sign_up).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email = binding.email.getText().toString().trim();
                String password = binding.Password.getText().toString().trim();
                String name = binding.fullName.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty() || name.isEmpty())
                {
                    Toast.makeText(SignUpActivity.this, "All fields required", Toast.LENGTH_SHORT)
                         .show();
                    return;
                }
                ProgressDialog progressDialog = new ProgressDialog(SignUpActivity.this);
                progressDialog.setMessage("Please Wait");
                progressDialog.setCancelable(false);
                progressDialog.show();
                FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>()
                {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task)
                    {
                        progressDialog.cancel();
                        if (task.isSuccessful())
                        {
                            String placeholder_image_url = "https://www.pngitem.com/pimgs/m/421-4212617_person-placeholder-image-transparent-hd-png-download.png";
                            User user = new User(task.getResult().getUser().getUid(), name, email, placeholder_image_url, "Email");
                            StaticConfig.addUser(user);
                            startActivity(new Intent(SignUpActivity.this, HomeActivity.class));
                            finishAffinity();
                        }
                        else
                        {
                            Toast.makeText(SignUpActivity.this, task.getException().getMessage(), Toast.LENGTH_SHORT)
                                 .show();
                        }
                    }
                });
            }
        });


        binding.googleBtn.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                signInWithGoogle();
            }
        });

    }



    private void signInWithGoogle()
    {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        activityResultLauncher.launch(signInIntent);
    }

    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>()
    {
        @Override
        public void onActivityResult(ActivityResult result)
        {
            int resultCode = result.getResultCode();
            if (resultCode == RESULT_OK)
            {
                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                handleSignInResult(task);
            }
        }
    });


    private void handleSignInResult(Task<GoogleSignInAccount> completedTask)
    {
        try
        {

            GoogleSignInAccount acc = completedTask.getResult(ApiException.class);

            if (completedTask.isSuccessful())
            {
//                Toast.makeText(SignUpActivity.this, "Signed In Successfully", Toast.LENGTH_SHORT)
//                     .show();
                FirebaseGoogleAuth(acc);
            }
            else
            {
                Toast.makeText(SignUpActivity.this, completedTask.getException().getMessage(), Toast.LENGTH_SHORT)
                     .show();
            }


        } catch (ApiException e)
        {
            Toast.makeText(SignUpActivity.this, "Sign In Failed", Toast.LENGTH_SHORT)
                 .show();
            FirebaseGoogleAuth(null);
        }
    }

    private void FirebaseGoogleAuth(GoogleSignInAccount acct)
    {
        //check if the account is null
        if (acct != null)
        {
            AuthCredential authCredential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
            mAuth.signInWithCredential(authCredential)
                 .addOnCompleteListener(this, new OnCompleteListener<AuthResult>()
                 {
                     @Override
                     public void onComplete(@NonNull Task<AuthResult> task)
                     {
                         if (task.isSuccessful())
                         {
//                             Toast.makeText(SignUpActivity.this, "Successful", Toast.LENGTH_SHORT)
//                                  .show();
                             FirebaseUser user = mAuth.getCurrentUser();
                             StaticConfig.saveLoginInfo(SignUpActivity.this, user.getUid());
                             updateUI(user);
                         }
                         else
                         {
                             Toast.makeText(SignUpActivity.this, "Failed", Toast.LENGTH_SHORT)
                                  .show();
                             updateUI(null);
                         }
                     }
                 });
        }
        else
        {
            Toast.makeText(SignUpActivity.this, "acc failed", Toast.LENGTH_SHORT)
                 .show();
        }
    }

    private void updateUI(FirebaseUser fUser)
    {
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(getApplicationContext());
        if (account != null)
        {
            String personName = account.getDisplayName();
            String personGivenName = account.getGivenName();
            String personFamilyName = account.getFamilyName();
            String personEmail = account.getEmail();
            String personId = account.getId();
            Uri personPhoto = account.getPhotoUrl();

            User user = new User(fUser.getUid(), personName, personEmail, personPhoto.toString(), "Google");
            Log.d("TAG", "updateUI: " + user.getUid());
            StaticConfig.googleUser(user);

            startActivity(new Intent(SignUpActivity.this, HomeActivity.class));
            finishAffinity();
        }

    }


    @Override
    protected void onStart()
    {
        if (FirebaseAuth.getInstance().getCurrentUser() != null)
        {
            startActivity(new Intent(this, HomeActivity.class));
            finishAffinity();
        }
        super.onStart();
    }

}