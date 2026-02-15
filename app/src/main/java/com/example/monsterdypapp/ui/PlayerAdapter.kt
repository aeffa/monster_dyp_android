package com.example.monsterdypapp.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import com.example.monsterdypapp.R

class PlayerAdapter(
    context: Context,
    private val players: MutableList<String>,
    private val onDelete: (String) -> Unit
) : ArrayAdapter<String>(context, R.layout.list_item_player, players) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val viewHolder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.list_item_player, parent, false)
            viewHolder = ViewHolder(view)
            view.tag = viewHolder
        } else {
            view = convertView
            viewHolder = view.tag as ViewHolder
        }

        val playerName = players[position]
        viewHolder.playerNameText.text = playerName

        viewHolder.deleteButton.setOnClickListener {
            onDelete(playerName)
        }

        return view
    }

    private class ViewHolder(view: View) {
        val playerNameText: TextView = view.findViewById(R.id.player_name_text)
        val deleteButton: ImageButton = view.findViewById(R.id.delete_player_button)
    }
}
