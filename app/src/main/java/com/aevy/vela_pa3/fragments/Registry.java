package com.aevy.vela_pa3.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.aevy.vela_pa3.R;
import com.aevy.vela_pa3.Message;
import com.aevy.vela_pa3.MessageAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Registry extends Fragment {

    private EditText etNombre, etCorreo, etMensaje;
    private Button btnGuardar;
    private RecyclerView rvMensajes;
    private MessageAdapter adapter;
    private List<Message> lista = new ArrayList<>();

    private DatabaseReference dbRef;
    private ValueEventListener valueListener;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_registry, container, false);

        etNombre = view.findViewById(R.id.etNombre);
        etCorreo = view.findViewById(R.id.etCorreo);
        etMensaje = view.findViewById(R.id.etMensaje);
        btnGuardar = view.findViewById(R.id.btnGuardar);

        rvMensajes = view.findViewById(R.id.rvMensajes);
        rvMensajes.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MessageAdapter(lista);
        rvMensajes.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference("mensajes");

        valueListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                lista.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Message m = ds.getValue(Message.class);
                    if (m != null) {
                        if (m.getId() == null || m.getId().isEmpty()) {
                            m.setId(ds.getKey());
                        }
                        lista.add(m);
                    }
                }
                Collections.sort(lista, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
                adapter.setItems(lista);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Listener cancelled: " + error.getMessage());
            }
        };

        dbRef.addValueEventListener(valueListener);

        btnGuardar.setOnClickListener(v -> guardarMensaje());

        return view;
    }

    private void guardarMensaje() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String mensaje = etMensaje.getText().toString().trim();

        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(correo) || TextUtils.isEmpty(mensaje)) {
            Toast.makeText(getContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = dbRef.push().getKey();
        Message m = new Message();
        m.setId(id);
        m.setName(nombre);
        m.setEmail(correo);
        m.setMessage(mensaje);

        if (id != null) {
            dbRef.child(id).setValue(m).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    dbRef.child(id).child("timestamp").setValue(com.google.firebase.database.ServerValue.TIMESTAMP);
                    Toast.makeText(getContext(), "Mensaje guardado", Toast.LENGTH_SHORT).show();
                    etMensaje.setText("");
                } else {
                    Toast.makeText(getContext(), "Error al guardar", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(getContext(), "No se pudo generar id", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (valueListener != null) dbRef.removeEventListener(valueListener);
    }
}