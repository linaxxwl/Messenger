package com.example.messenger;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageHolder> {
    // слушатель долгого нажатия на сообщение
    public interface OnMessageLongClickListener {
        void onMessageLongClick(Message message, View anchor);
    }
    // слушатель нажатия на цитату
    public interface OnQuoteClickListener {
        void onQuoteClick(String originalId);
    }
    private final List<Message> messages;
    // id текущего пользователя, чтобы отличать свои сообщения
    private final String myId;
    // имя собеседника для подписи цитаты
    private final String companionName;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private OnMessageLongClickListener longClickListener;
    private OnQuoteClickListener quoteClickListener;
    public MessageAdapter(List<Message> messages, String myId, String companionName) {
        this.messages = messages;
        this.myId = myId;
        this.companionName = companionName;
    }
    public void setOnMessageLongClickListener(OnMessageLongClickListener listener) {
        this.longClickListener = listener;
    }
    public void setOnQuoteClickListener(OnQuoteClickListener listener) {
        this.quoteClickListener = listener;
    }

    // Ищем сообщение в списке по id (для цитаты)
    private Message FindMessageById(String id) {
        for (Message m : messages) {
            if (id.equals(m.getId())) {
                return m;
            }
        }
        return null;
    }

    private boolean IsMine(Message message) {
        return message.getSenderId() != null && message.getSenderId().equals(myId);
    }

    @NonNull
    @Override
    public MessageHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageHolder holder, int position) {
        Message message = messages.get(position);

        holder.messageText.setText(message.getText());
        holder.timeText.setText(timeFormat.format(new Date(message.getTimestamp())));

        // свое сообщение справа и розовое, чужое слева и белое
        boolean mine = message.getSenderId() != null && message.getSenderId().equals(myId);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) holder.bubble.getLayoutParams();
        params.gravity = mine ? Gravity.END : Gravity.START;
        holder.bubble.setLayoutParams(params);
        holder.bubble.setBackgroundResource(
                mine ? R.drawable.back_message_mine : R.drawable.back_message_other);

        String replyToId = message.getReplyToId();
        if (replyToId != null && !replyToId.isEmpty()) {
            Message original = FindMessageById(replyToId);
            if (original != null) {
                holder.quoteAuthor.setText(IsMine(original)
                        ? holder.itemView.getContext().getString(R.string.chatYou)
                        : companionName);
                holder.quoteText.setText(original.getText());
            } else {
                // исходного сообщения нет в списке
                holder.quoteAuthor.setText("");
                holder.quoteText.setText(R.string.replyNotFound);
            }
            holder.quoteBlock.setVisibility(View.VISIBLE);
            // тап по цитате: прокрутить к исходному сообщению
            holder.quoteBlock.setOnClickListener(v -> {
                if (quoteClickListener != null) {
                    quoteClickListener.onQuoteClick(replyToId);
                }
            });
        } else {
            holder.quoteBlock.setVisibility(View.GONE);
            holder.quoteBlock.setOnClickListener(null);
        }
    // долгое нажатие на пузырь
        holder.bubble.setOnLongClickListener(v -> {
        if (longClickListener != null) {
            longClickListener.onMessageLongClick(message, v);
        }
        return true;
    });
}

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageHolder extends RecyclerView.ViewHolder {
        View bubble, quoteBlock;
        TextView messageText, timeText, quoteAuthor, quoteText;

        MessageHolder(@NonNull View itemView) {
            super(itemView);
            bubble = itemView.findViewById(R.id.bubble);
            quoteBlock = itemView.findViewById(R.id.quoteBlock);
            quoteAuthor = itemView.findViewById(R.id.quoteAuthor);
            quoteText = itemView.findViewById(R.id.quoteText);
            messageText = itemView.findViewById(R.id.messageText);
            timeText = itemView.findViewById(R.id.timeText);
        }
    }
}