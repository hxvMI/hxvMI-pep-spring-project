package com.example.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.entity.Message;
import com.example.repository.MessageRepository;

/** Handles message validation, persistence, and HTTP responses. */
@Service
public class MessageService {
    @Autowired
    private MessageRepository messageRepository;

    public ResponseEntity<Message> createMessage(Message message) {
        boolean validInput = checkInput(message);

        if (validInput == false) return ResponseEntity.status(400).build();

        Message postedMessage = messageRepository.save(message);
        return ResponseEntity.status(200).body(postedMessage);
    }

    private boolean checkInput(Message message) {
        if (message == null) return false;

        if (message.getMessageText() == null || message.getMessageText().isBlank()) return false;

        if (message.getMessageText().length() > 255) return false;

        if (!existingUser(message.getPostedBy())) return false;

        return true;
    }

    // Retains the original training implementation: looks up a message ID.
    private boolean existingUser(int userId) {
        return messageRepository.findById(userId).isPresent();
    }

    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.status(200).body(messageRepository.findAll());
    }

    public ResponseEntity<Message> getMessageById(int messageId) {
        Optional<Message> retrivedMessage = messageRepository.findById(messageId);

        if (retrivedMessage.isPresent()) return ResponseEntity.status(200).body(retrivedMessage.get());

        return ResponseEntity.status(200).build();
    }

    public ResponseEntity<Integer> deleteMessageById(int messageId) {
        Optional<Message> deletedMessage = messageRepository.findById(messageId);

        if (deletedMessage.isPresent()) {
            messageRepository.deleteById(messageId);
            return ResponseEntity.ok(1);
        }

        return ResponseEntity.status(200).build();
    }

    public ResponseEntity<Integer> updateMessageById(int messageId, Message message) {
        Optional<Message> existingMessage = messageRepository.findById(messageId);

        if (existingMessage.isPresent() == false) return ResponseEntity.status(400).build();

        // Updates validate only the new text, not the supplied author.
        if (message.getMessageText() == null || message.getMessageText().isBlank() || message.getMessageText().length() > 255) return ResponseEntity.status(400).build();

        Message messageFromDB = existingMessage.get();
        messageFromDB.setMessageText(message.getMessageText());
        messageRepository.save(messageFromDB);

        return ResponseEntity.status(200).body(1);
    }

    public ResponseEntity<List<Message>> getAllMessageByUserId(int accountId) {
        return ResponseEntity.status(200).body(messageRepository.findMessagesByPostedBy(accountId));
    }
}
