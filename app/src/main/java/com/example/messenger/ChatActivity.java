package com.example.messenger;

import static com.example.messenger.Transform.StringNoNull;
import static com.example.messenger.UserStaticInfo.MESSAGES;
import static com.example.messenger.UserStaticInfo.POSITION;
import static com.example.messenger.UserStaticInfo.users;

import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EditText messageEdit;
    private MessageAdapter adapter;
    // список сообщений, который показывает адаптер
    private final List<Message> messages = new ArrayList<>();

    private DatabaseReference messagesRef;
    private ValueEventListener messagesListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        Init();
    }

    private void Init() {
        // какого собеседника открыли (позицию передал MainActivity)
        int position = getIntent().getIntExtra(POSITION, 0);
        User companion = users.get(position);
        ((TextView) findViewById(R.id.chatTitle)).setText(companion.getName());

        messageEdit = findViewById(R.id.messageEdit);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MessageAdapter(messages, UserStaticInfo.profileId);
        recyclerView.setAdapter(adapter);

        // узел диалога: Messages/dialog_<позиция>
        messagesRef = FirebaseDatabase.getInstance()
                .getReference(MESSAGES).child("dialog_" + position);

        // слушатель срабатывает при любом изменении сообщений (в реальном времени)
        messagesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int oldSize = messages.size();
                messages.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Message message = child.getValue(Message.class);
                    if (message != null) {
                        message.setId(child.getKey());
                        messages.add(message);
                    }
                }
                adapter.notifyDataSetChanged();
                // автоскролл вниз, только если пришли новые сообщения
                if (messages.size() > oldSize) {
                    recyclerView.scrollToPosition(messages.size() - 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };
        messagesRef.addValueEventListener(messagesListener);
    }

    // Кнопка "Отправить"
    public void SendMessage(View view) {
        String text = messageEdit.getText().toString().trim();
        if (!StringNoNull(text)) {
            // пустое сообщение: трясем поле, как при входе
            messageEdit.startAnimation(AnimationUtils.loadAnimation(this, R.anim.error_edit));
            return;
        }
        // id сообщения формирует сам Firebase
        String id = messagesRef.push().getKey();
        Message message = new Message(id, UserStaticInfo.profileId, text,
                System.currentTimeMillis(), null);
        messagesRef.child(id).setValue(message);
        messageEdit.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // отключаем слушатель, когда экран закрыт
        messagesRef.removeEventListener(messagesListener);
    }
}