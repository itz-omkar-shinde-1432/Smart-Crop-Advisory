package com.example.smartcrop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartcrop.R;
import com.example.smartcrop.adapters.ChatAdapter;
import com.example.smartcrop.models.ChatMessage;
import com.example.smartcrop.viewmodels.ChatViewModel;

import java.util.ArrayList;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {
    
    private RecyclerView recyclerView;
    private ChatAdapter chatAdapter;
    private EditText etMessage;
    private ImageButton btnSend;
    private ImageButton btnVoice;
    private ImageButton btnTts;
    
    private ChatViewModel chatViewModel;
    private TextToSpeech textToSpeech;
    private SpeechRecognizer speechRecognizer;
    private boolean isListening = false;
    
    private static final int REQUEST_CODE_SPEECH_INPUT = 1000;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        
        initViews();
        setupRecyclerView();
        setupViewModel();
        setupTextToSpeech();
        setupClickListeners();
    }
    
    private void initViews() {
        recyclerView = findViewById(R.id.rv_chat);
        etMessage = findViewById(R.id.et_message);
        btnSend = findViewById(R.id.btn_send);
        btnVoice = findViewById(R.id.btn_voice);
        btnTts = findViewById(R.id.btn_tts);
        
        getSupportActionBar().setTitle(getString(R.string.chat_title));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }
    
    private void setupRecyclerView() {
        chatAdapter = new ChatAdapter(new ArrayList<>());
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(chatAdapter);
    }
    
    private void setupViewModel() {
        chatViewModel = new ViewModelProvider(this).get(ChatViewModel.class);
        
        chatViewModel.getChatMessages().observe(this, messages -> {
            chatAdapter.updateMessages(messages);
            if (!messages.isEmpty()) {
                recyclerView.scrollToPosition(messages.size() - 1);
            }
        });
        
        chatViewModel.getIsLoading().observe(this, isLoading -> {
            btnSend.setEnabled(!isLoading);
        });
        
        chatViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
        
        // Load chat history
        chatViewModel.loadChatHistory();
    }
    
    private void setupTextToSpeech() {
        textToSpeech = new TextToSpeech(this, this);
    }