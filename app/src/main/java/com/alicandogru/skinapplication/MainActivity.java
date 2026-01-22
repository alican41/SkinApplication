package com.alicandogru.skinapplication;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.alicandogru.skinapplication.databinding.ActivityMainBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;



public class MainActivity extends AppCompatActivity {

    Uri imageData;
    private ActivityMainBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore firebaseFirestore;
    private FirebaseStorage firebaseStorage;
    private StorageReference storageReference;
    private FirebaseUser user;
    ActivityResultLauncher<Intent> activityResultLauncher;
    ActivityResultLauncher<String> permissionLauncher;
    String email,label,downloadUrl;
    static final int REQUEST_IMAGE_CAPTURE = 1;
    Bitmap bitmap;





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        firebaseStorage = FirebaseStorage.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();
        storageReference = firebaseStorage.getReference();


        registerLauncher();




    }




    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.option_menu,menu);

        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        if(item.getItemId() == R.id.signOut){
            auth.signOut();
            Intent intentToLogin = new Intent(MainActivity.this,LoginActivity.class);
            startActivity(intentToLogin);
            finish();
        }else if(item.getItemId() == R.id.scans){
            Intent intentToScan = new Intent(MainActivity.this,ScanActivity.class);
            startActivity(intentToScan);
        }

        return super.onOptionsItemSelected(item);
    }

    public void imageClicked(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Image Source");
        builder.setMessage("Do you want to select image from gallery or take a photo?");
        builder.setPositiveButton("Gallery", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(MainActivity.this, Manifest.permission.READ_MEDIA_IMAGES)) {
                            Snackbar.make(view, "Permission needed for gallery", Snackbar.LENGTH_INDEFINITE).setAction("Give permission", new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    //ask permission
                                    permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
                                }
                            }).show();
                        } else {
                            //ask permission
                            permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
                        }
                    } else {
                        Intent intentToGallery = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        activityResultLauncher.launch(intentToGallery);
                    }
                } else {
                    if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(MainActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                            Snackbar.make(view, "Permission needed for gallery", Snackbar.LENGTH_INDEFINITE).setAction("Give permission", new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    //ask permission
                                    permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
                                }
                            }).show();
                        } else {
                            //ask permission
                            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
                        }
                    } else {
                        Intent intentToGallery = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        activityResultLauncher.launch(intentToGallery);
                    }
                }
            }
        });
        builder.setNegativeButton("Camera", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(MainActivity.this, Manifest.permission.CAMERA)) {
                            Snackbar.make(view, "Permission needed for camera", Snackbar.LENGTH_INDEFINITE).setAction("Give permission", new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    //ask permission
                                    permissionLauncher.launch(Manifest.permission.CAMERA);
                                }
                            }).show();
                        } else {
                            //ask permission
                            permissionLauncher.launch(Manifest.permission.CAMERA);
                        }
                    } else {
                        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
                            //activityResultLauncher.launch(takePictureIntent);

                        }
                    }
                } else {
                    // Handle devices with SDK < TIRAMISU
                }
            }
        });
        builder.show();
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_CAPTURE){
            bitmap = (Bitmap) data.getExtras().get("data");
            //binding.selectImage.setImageBitmap(bitmap);
            WeakReference<Bitmap> reference = new WeakReference<>(Bitmap.createScaledBitmap(bitmap,bitmap.getWidth(),bitmap.getHeight(),false).copy(
                    Bitmap.Config.RGB_565,true));
            Bitmap bm = reference.get();
            imageData = saveImage(bm,MainActivity.this);
            binding.selectImage.setImageURI(imageData);
        }

    }


    private Uri saveImage(Bitmap image, Context context){
        File imagesFolder = new File(context.getCacheDir(),"images");
        Uri uri=null;
        UUID uuid = UUID.randomUUID();
        try {
            imagesFolder.mkdirs();
            File file = new File(imagesFolder,uuid+".jpg");
            FileOutputStream stream = new FileOutputStream(file);
            image.compress(Bitmap.CompressFormat.JPEG,100,stream);
            stream.flush();
            stream.close();
            uri = FileProvider.getUriForFile(context.getApplicationContext(),"com.alicandogru.skinapplication" + ".provider",file);


        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return uri;
    }

    public void resultClickedTwo(View view){

        if (imageData != null){
            UUID uuid = UUID.randomUUID();
            String imageName ="images/" + uuid + ".png";

            storageReference.child(imageName).putFile(imageData).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    StorageReference newReferance = firebaseStorage.getReference(imageName);
                    newReferance.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri uri) {
                            downloadUrl = uri.toString();
                            SendPost sendPost = new SendPost(downloadUrl);


                            ApiInterface apiInterface = RetrofitClient.getRetrofitInstance().create(ApiInterface.class);
                            Call<Model> call = apiInterface.getModelInformationTwo(sendPost);
                            call.enqueue(new Callback<Model>() {
                                @Override
                                public void onResponse(@NonNull Call<Model> call, @NonNull Response<Model> response) {
                                    if (response.isSuccessful()){
                                        if (response.body() != null){
                                            System.out.println(response.code());
                                            label = response.body().getLabel();
                                            email = user.getEmail();
                                            HashMap<String,Object> scanData = new HashMap<>();
                                            scanData.put("useremail",email);
                                            scanData.put("label",label);
                                            scanData.put("downloadurl",downloadUrl);

                                            firebaseFirestore.collection("Datas").add(scanData).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                                @Override
                                                public void onSuccess(DocumentReference documentReference) {
                                                    binding.resultText.setText("The scan result is: "+ label +" but this mobile application was developed to assist in preliminary diagnosis. Please consult your doctor.");
                                                    Toast.makeText(MainActivity.this,"Scan saved successfully.", Toast.LENGTH_LONG).show();
                                                }
                                            }).addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Toast.makeText(MainActivity.this, "Scan failed!", Toast.LENGTH_LONG).show();
                                                }
                                            });

                                        }
                                    }
                                }

                                @Override
                                public void onFailure(@NonNull Call<Model> call, @NonNull Throwable t) {
                                    System.out.println(t.getLocalizedMessage());
                                }
                            });

                        }
                    });


                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {

                }
            });
        }else{
            Toast.makeText(this, "Please select an image to scan!", Toast.LENGTH_LONG).show();
        }

    }
    public void resultClicked(View view) {

        if (imageData != null){
            UUID uuid = UUID.randomUUID();
            String imageName ="images/" + uuid + ".png";

            storageReference.child(imageName).putFile(imageData).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    StorageReference newReferance = firebaseStorage.getReference(imageName);
                    newReferance.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri uri) {
                            downloadUrl = uri.toString();
                            SendPost sendPost = new SendPost(downloadUrl);


                            ApiInterface apiInterface = RetrofitClient.getRetrofitInstance().create(ApiInterface.class);
                            Call<Model> call = apiInterface.getModelInformation(sendPost);
                            call.enqueue(new Callback<Model>() {
                                @Override
                                public void onResponse(@NonNull Call<Model> call, @NonNull Response<Model> response) {
                                    if (response.isSuccessful()){
                                        if (response.body() != null){
                                            System.out.println(response.code());
                                            label = response.body().getLabel();
                                            email = user.getEmail();
                                            HashMap<String,Object> scanData = new HashMap<>();
                                            scanData.put("useremail",email);
                                            scanData.put("label",label);
                                            scanData.put("downloadurl",downloadUrl);

                                            firebaseFirestore.collection("Datas").add(scanData).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                                @Override
                                                public void onSuccess(DocumentReference documentReference) {
                                                    binding.resultText.setText("The scan result is: "+ label +" but this mobile application was developed to assist in preliminary diagnosis. Please consult your doctor.");
                                                    Toast.makeText(MainActivity.this,"Scan saved successfully.", Toast.LENGTH_LONG).show();
                                                }
                                            }).addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Toast.makeText(MainActivity.this, "Scan failed!", Toast.LENGTH_LONG).show();
                                                }
                                            });

                                        }
                                    }
                                }

                                @Override
                                public void onFailure(@NonNull Call<Model> call, @NonNull Throwable t) {
                                    System.out.println(t.getLocalizedMessage());
                                }
                            });

                        }
                    });


                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {

                }
            });
        }else{
            Toast.makeText(this, "Please select an image to scan!", Toast.LENGTH_LONG).show();
        }


    }


    private void registerLauncher(){
        activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == RESULT_OK) {
                    Intent intentFromResult = result.getData();
                    if (intentFromResult != null) {
                        imageData = intentFromResult.getData();
                        binding.selectImage.setImageURI(imageData);


                    }

                }
            }
        });

        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), new ActivityResultCallback<Boolean>() {
            @Override
            public void onActivityResult(Boolean result) {
                if(result) {
                    //permission granted
                    Intent intentToGallery = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    activityResultLauncher.launch(intentToGallery);

                } else {
                    //permission denied
                    Toast.makeText(MainActivity.this,"Permisson needed!",Toast.LENGTH_LONG).show();
                }
            }
        });
    }


}
