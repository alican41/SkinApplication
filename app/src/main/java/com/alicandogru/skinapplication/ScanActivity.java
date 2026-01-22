package com.alicandogru.skinapplication;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.alicandogru.skinapplication.databinding.ActivityScanBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Map;

public class ScanActivity extends AppCompatActivity {

    private ActivityScanBinding binding;
    private FirebaseFirestore firebaseFirestore;
    private FirebaseAuth auth;
    private FirebaseUser user;
    String userMail;
    ArrayList<Data> dataArrayList;
    DataAdapter dataAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScanBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        dataArrayList = new ArrayList<>();

        firebaseFirestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        userMail = user.getEmail();


        getData();


        binding.searchView.clearFocus();
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterList(newText);
                return true;
            }
        });

        binding.recyclerViewScan.setLayoutManager(new LinearLayoutManager(this));
        dataAdapter = new DataAdapter(dataArrayList);
        binding.recyclerViewScan.setAdapter(dataAdapter);

    }


    private void filterList(String text) {
        ArrayList<Data> filteredList = new ArrayList<>();
        for (Data data : dataArrayList){
            if(data.label.toLowerCase().contains(text.toLowerCase())){
                filteredList.add(data);
                dataAdapter.notifyDataSetChanged();
            }
        }
        if(!filteredList.isEmpty()){
            dataAdapter.setFilteredList(filteredList);
        }else{
            Toast.makeText(this, "Label is not found!", Toast.LENGTH_LONG).show();
        }
    }

    private void getData(){
        firebaseFirestore.collection("Datas").addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {

                if (error != null){
                    Toast.makeText(ScanActivity.this, error.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                }
                if (value != null){
                    for (DocumentSnapshot snapshot : value.getDocuments()){
                        Map<String,Object> scanData = snapshot.getData();
                        String userEmail = (String) scanData.get("useremail");
                        String label = (String) scanData.get("label");
                        String downloadUrl = (String) scanData.get("downloadurl");

                        Data data = new Data(userEmail,downloadUrl,label);
                        if (userMail.equals(userEmail)){
                            dataArrayList.add(data);
                        }


                    }
                    dataAdapter.notifyDataSetChanged();
                }
            }
        });
    }

}