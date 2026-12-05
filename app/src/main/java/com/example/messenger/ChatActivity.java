package com.example.messenger;

import static com.example.messenger.Transform.StringNoNull;
import static com.example.messenger.UserStaticInfo.MESSAGES;
import static com.example.messenger.UserStaticInfo.POSITION;
import static com.example.messenger.UserStaticInfo.users;

import androidx.appcompat.widget.PopupMenu;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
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

    // панель цитаты над полем ввода
    private LinearLayout replyPanel;
    private TextView replyAuthor, replyText;
    // сообщение, на которое сейчас отвечаем (null, если не отвечаем)
    private Message replyTo;
    // имя собеседника (для подписи цитаты)
    private String companionName;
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
        companionName = companion.getName();
        ((TextView) findViewById(R.id.chatTitle)).setText(companionName);

        messageEdit = findViewById(R.id.messageEdit);
        replyPanel = findViewById(R.id.replyPanel);
        replyAuthor = findViewById(R.id.replyAuthor);
        replyText = findViewById(R.id.replyText);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MessageAdapter(messages, UserStaticInfo.profileId, companionName);
        // долгое нажатие на сообщение открывает меню
        adapter.setOnMessageLongClickListener(this::ShowMessageMenu);
        // тап по цитате прокручивает к исходному сообщению
        adapter.setOnQuoteClickListener(this::ScrollToMessage);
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
    // Меню при долгом нажатии на сообщение
    private void ShowMessageMenu(Message message, View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, 1, 0, R.string.reply);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                ShowReply(message);
            }
            return true;
        });
        popup.show();
    }
    // Показываем цитату над полем ввода
    private void ShowReply(Message message) {
        replyTo = message;
        replyAuthor.setText(GetAuthorName(message));
        replyText.setText(message.getText());
        replyPanel.setVisibility(View.VISIBLE);

        // ставим курсор в поле и открываем клавиатуру
        messageEdit.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(messageEdit, InputMethodManager.SHOW_IMPLICIT);
    }

    // Крестик на панели цитаты: отменяем ответ
    public void CancelReply(View view) {
        CancelReply();
    }

    private void CancelReply() {
        replyTo = null;
        replyPanel.setVisibility(View.GONE);
    }
    // Подпись автора: "Вы" для своих сообщений, иначе имя собеседника
    private String GetAuthorName(Message message) {
        boolean mine = message.getSenderId() != null
                && message.getSenderId().equals(UserStaticInfo.profileId);
        return mine ? getString(R.string.chatYou) : companionName;
    }
    // Прокручиваем список к сообщению с указанным id
    private void ScrollToMessage(String id) {
        for (int i = 0; i < messages.size(); i++) {
            if (id.equals(messages.get(i).getId())) {
                ((LinearLayoutManager) recyclerView.getLayoutManager())
                        .scrollToPositionWithOffset(i, 100);
                return;
            }
        }
    }

    // Стрелка "назад" в шапке: закрываем чат и возвращаемся к списку
    public void CloseChat(View view) {
        finish();
    }
    // Кнопка "Отправить"
    public void SendMessage(View view) {
        String text = messageEdit.getText().toString().trim();
        if (!StringNoNull(text)) {
            // пустое сообщение: трясем поле, как при входе
            messageEdit.startAnimation(AnimationUtils.loadAnimation(this, R.anim.error_edit));
            return;
        }
        // если отвечаем, сохраняем id исходного сообщения
        String replyToId = (replyTo != null) ? replyTo.getId() : null;

        // id сообщения формирует сам Firebase
        String id = messagesRef.push().getKey();
        Message message = new Message(id, UserStaticInfo.profileId, text,
                System.currentTimeMillis(), replyToId);
        messagesRef.child(id).setValue(message);
        messageEdit.setText("");
        // после отправки панель цитаты закрываем
        CancelReply();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // отключаем слушатель, когда экран закрыт
        messagesRef.removeEventListener(messagesListener);
    }
}