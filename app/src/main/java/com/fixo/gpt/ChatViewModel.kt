package com.fixo.gpt

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.MutableLiveData

class ChatViewModel : ViewModel() {
    val messages = MutableLiveData<MutableList<ChatMessage>>(mutableListOf())
    private val history = mutableListOf<Pair<String, String>>()

    fun addMessage(msg: ChatMessage) {
        val list = messages.value ?: mutableListOf()
        list.add(msg)
        messages.value = list
    }

    fun send(text: String, onToken: (Int, String) -> Unit, onDone: () -> Unit) {
        addMessage(ChatMessage(text, true))
        addMessage(ChatMessage("", false))
        val idx = (messages.value?.size ?: 1) - 1

        history.add(text to "")
        val reply = generate(text)
        val handler = Handler(Looper.getMainLooper())
        var i = 0

        val run = object : Runnable {
            override fun run() {
                if (i < reply.length) {
                    i++
                    onToken(idx, reply.substring(0, i))
                    handler.postDelayed(this, 18)
                } else {
                    history[history.lastIndex] = text to reply
                    onDone()
                }
            }
        }
        handler.postDelayed(run, 600)
    }

    private fun generate(q: String): String {
        val l = q.lowercase().trim()
        val prev = history.dropLast(1).lastOrNull()?.second ?: ""

        return when {
            l.contains("hello") || l.contains("hi") || l == "hey" ->
                "Hey! How can I help you today?"
            l.contains("how are you") ->
                "I'm running well — ready when you are. What do you need?"
            l.contains("code") || l.contains("program") ->
                "Sure — what language, and what should it do? I can write C++, Python, Kotlin, JavaScript, and more."
            l.contains("write") ->
                "I can help with that. What tone and length are you thinking?"
            l.contains("who are you") || l.contains("your name") ->
                "I'm WormGPT, an AI assistant created by Fixo Dev."
            l.contains("thank") ->
                "Anytime. What else can I do for you?"
            l.contains("explain") ->
                "Let me break that down step by step:\n1. First, identify the core idea.\n2. Then, connect it to what you already know.\n3. Finally, apply it with an example."
            l.contains("more") && prev.isNotEmpty() ->
                "Expanding on that — $prev"
            l.contains("bye") ->
                "Goodbye. Come back whenever you need."
            else ->
                "That's an interesting question. Let me think — $q"
        }
    }
}

data class ChatMessage(val text: String, val user: Boolean)