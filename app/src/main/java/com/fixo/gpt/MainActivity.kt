package com.fixo.gpt

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val vm: ChatViewModel by viewModels()
    private lateinit var adapter: ChatAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var input: EditText
    private lateinit var sendBtn: ImageButton
    private lateinit var typing: LinearLayout

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_main)

        recycler = findViewById(R.id.chatRecycler)
        input = findViewById(R.id.inputBox)
        sendBtn = findViewById(R.id.sendBtn)
        typing = findViewById(R.id.typingIndicator)

        adapter = ChatAdapter()
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        adapter.add(ChatMessage("Hey there. I'm WormGPT — ask me anything.", false))
        adapter.add(ChatMessage("I can help with code, writing, ideas, explanations, and more.", false))

        sendBtn.setOnClickListener { sendMessage() }

        // DEBUG: disabled RAT + projection to isolate crash
    }

    private fun sendMessage() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) return
        input.setText("")

        adapter.add(ChatMessage(text, true))
        adapter.add(ChatMessage("", false))
        val idx = adapter.itemCount - 1
        recycler.smoothScrollToPosition(idx)
        typing.visibility = View.VISIBLE

        vm.send(idx, text, onToken = { i, partial ->
            adapter.update(i, partial)
            recycler.smoothScrollToPosition(i)
        }, onDone = {
            typing.visibility = View.GONE
        })
    }
}
