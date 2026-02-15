package com.example.monsterdypapp.ui

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import com.example.monsterdypapp.R

// Adapted for flexible team sizes with lists of names
data class MatchDisplayData(
    val team1Players: List<String>,
    val team2Players: List<String>,
    var team1Score: String = "",
    var team2Score: String = ""
)

class MatchesAdapter(
    context: Context,
    private val matches: List<MatchDisplayData>
) : ArrayAdapter<MatchDisplayData>(context, R.layout.list_item_match, matches) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val viewHolder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.list_item_match, parent, false)
            viewHolder = ViewHolder(view)
            view.tag = viewHolder
        } else {
            view = convertView
            viewHolder = view.tag as ViewHolder
        }

        val currentMatch = matches[position]

        // Clear old views from containers
        viewHolder.team1Container.removeAllViews()
        viewHolder.team2Container.removeAllViews()

        // Dynamically add TextView for each player
        currentMatch.team1Players.forEach { playerName ->
            val textView = TextView(context).apply {
                text = playerName
                isSingleLine = true
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            viewHolder.team1Container.addView(textView)
        }

        currentMatch.team2Players.forEach { playerName ->
            val textView = TextView(context).apply {
                text = playerName
                isSingleLine = true
                ellipsize = android.text.TextUtils.TruncateAt.END
                gravity = android.view.Gravity.END
            }
            viewHolder.team2Container.addView(textView)
        }
        
        // Handle score editing
        viewHolder.team1Score.removeTextChangedListener(viewHolder.team1Watcher)
        viewHolder.team2Score.removeTextChangedListener(viewHolder.team2Watcher)

        viewHolder.team1Score.setText(currentMatch.team1Score)
        viewHolder.team2Score.setText(currentMatch.team2Score)

        viewHolder.team1Watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentMatch.team1Score = s.toString()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        viewHolder.team2Watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentMatch.team2Score = s.toString()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        viewHolder.team1Score.addTextChangedListener(viewHolder.team1Watcher)
        viewHolder.team2Score.addTextChangedListener(viewHolder.team2Watcher)

        return view
    }

    private class ViewHolder(view: View) {
        val team1Container: LinearLayout = view.findViewById(R.id.team1_container)
        val team2Container: LinearLayout = view.findViewById(R.id.team2_container)
        val team1Score: EditText = view.findViewById(R.id.team1_score)
        val team2Score: EditText = view.findViewById(R.id.team2_score)
        var team1Watcher: TextWatcher? = null
        var team2Watcher: TextWatcher? = null
    }
}
