package com.fixo.gpt

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter : RecyclerView.Adapter<ChatAdapter.VH>() {
    private val items = mutableListOf<ChatMessage>()

    fun add(m: ChatMessage) {
        items.add(m)
        notifyItemInserted(items.size - 1)
    }

    fun update(i: Int, text: String) {
        if (i in items.indices) {
            items[i] = items[i].copy(text = text)
            notifyItemChanged(i)
        }
    }

    fun all(): List<ChatMessage> = items

    override fun getItemViewType(position: Int): Int = if (items[position].user) 0 else 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val layout = if (viewType == 0) R.layout.item_msg_user else R.layout.item_msg_bot
        return VH(LayoutInflater.from(parent.context).inflate(layout, parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.tv.text = items[position].text
    }

    override fun getItemCount(): Int = items.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tv: TextView = v.findViewById(R.id.msgText)
    }
}