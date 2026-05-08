package com.example.firebaseregister;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class UsersActivity extends AppCompatActivity {

    private RecyclerView recyclerUsers;
    private FirebaseFirestore db;
    private List<UserModel> userList = new ArrayList<>();
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);

        db = FirebaseFirestore.getInstance();
        recyclerUsers = findViewById(R.id.recyclerUsers);
        recyclerUsers.setLayoutManager(new LinearLayoutManager(this));

        adapter = new UserAdapter(userList);
        recyclerUsers.setAdapter(adapter);

        loadUsers();
    }

    private void loadUsers() {
        db.collection("users")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    userList.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String name = doc.getString("name");
                        String email = doc.getString("email");
                        userList.add(new UserModel(name, email));
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Xato: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // --- UserModel ---
    static class UserModel {
        String name, email;
        UserModel(String name, String email) {
            this.name = name;
            this.email = email;
        }
    }

    // --- UserAdapter ---
    static class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
        private List<UserModel> list;

        UserAdapter(List<UserModel> list) { this.list = list; }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_user, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(ViewHolder h, int pos) {
            UserModel u = list.get(pos);
            h.tvName.setText(u.name != null ? u.name : "Noma'lum");
            h.tvEmail.setText(u.email != null ? u.email : "");
            // Avatar — ismning birinchi harfi
            String letter = (u.name != null && !u.name.isEmpty())
                    ? String.valueOf(u.name.charAt(0)).toUpperCase() : "?";
            h.tvAvatar.setText(letter);
        }

        @Override
        public int getItemCount() { return list.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvEmail, tvAvatar;
            ViewHolder(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvName);
                tvEmail = v.findViewById(R.id.tvUserEmail);
                tvAvatar = v.findViewById(R.id.tvAvatar);
            }
        }
    }
}