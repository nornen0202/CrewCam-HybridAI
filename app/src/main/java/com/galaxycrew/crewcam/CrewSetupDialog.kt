package com.galaxycrew.crewcam

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Spinner
import crewcam.core.CrewTopology

internal class CrewSetupDialog(
    private val context: Context,
    private val currentCount: Int,
    private val currentCamera: String,
    private val apply: (Int, String) -> Unit,
) {
    private val style = CaptureStyle(context)
    private val counts = (2..CrewTopology.MAX_CAMERAS).toList()
    private val solo = option("One phone")
    private val lead = option("Lead a crew")
    private val join = option("Join a crew")
    private val roles = RadioGroup(context).apply {
        addView(solo)
        addView(lead)
        addView(join)
    }
    private val count = spinner(counts.map { "$it phones" })
    private val letter = spinner(emptyList())
    private val countGroup = labeled("Phones in the crew", count)
    private val letterGroup = labeled("This phone’s camera letter", letter)
    private val hint = style.label("", 14, style.muted).apply {
        setPadding(0, style.dp(8), 0, style.dp(5))
    }
    private var letters = emptyList<String>()

    fun show() {
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(style.dp(20), 0, style.dp(20), style.dp(12))
            addView(roles)
            addView(hint)
            addView(countGroup)
            addView(letterGroup)
        }
        val selectedMode = when {
            currentCount == 1 -> solo.id
            currentCamera == "A" -> lead.id
            else -> join.id
        }
        count.setSelection(counts.indexOf(currentCount).coerceAtLeast(0))
        roles.check(selectedMode)
        val dialog = AlertDialog.Builder(context).setTitle("Camera crew")
            .setView(ScrollView(context).apply { addView(content) })
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Continue") { _, _ ->
                when (roles.checkedRadioButtonId) {
                    solo.id -> apply(1, "A")
                    lead.id -> apply(counts[count.selectedItemPosition], "A")
                    else -> apply(counts[count.selectedItemPosition], letters[letter.selectedItemPosition.coerceAtLeast(0)])
                }
            }.create()
        fun update() {
            val mode = roles.checkedRadioButtonId
            val joined = mode == join.id
            val size = counts[count.selectedItemPosition.coerceAtLeast(0)]
            val previous = letter.selectedItem as? String ?: currentCamera
            val available = CrewTopology.names(size).drop(1)
            if (available != letters) {
                letters = available
                letter.adapter = adapter(letters)
                letter.setSelection(letters.indexOf(previous).coerceAtLeast(0))
            }
            countGroup.visibility = if (mode == solo.id) View.GONE else View.VISIBLE
            letterGroup.visibility = if (joined && size > 2) View.VISIBLE else View.GONE
            hint.text = when (mode) {
                solo.id -> "Check framing and save your original on this phone."
                lead.id -> "This is camera A. Open the crew, then have the other phones join."
                else -> if (size == 2) "This is camera B. Use the same crew size as the lead."
                else "Use the lead’s crew size and choose a different letter on each phone."
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.text = when (mode) {
                solo.id -> "Use one phone"
                lead.id -> "Open crew"
                else -> "Find crew"
            }
        }
        roles.setOnCheckedChangeListener { _, _ -> update() }
        count.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) = update()
            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
        dialog.show()
        update()
    }

    private fun option(value: String) = RadioButton(context).apply {
        id = View.generateViewId()
        text = value
        minHeight = style.dp(48)
        setTextColor(style.text)
    }

    private fun adapter(values: List<String>) = ArrayAdapter(context, android.R.layout.simple_spinner_item, values).apply {
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    }

    private fun spinner(values: List<String>) = Spinner(context).apply {
        id = View.generateViewId()
        adapter = adapter(values)
        minimumHeight = style.dp(48)
    }

    private fun labeled(value: String, spinner: Spinner) = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, style.dp(8), 0, 0)
        addView(style.label(value, 14, style.muted, "sans-serif-medium").apply { labelFor = spinner.id })
        addView(spinner, LinearLayout.LayoutParams(-1, -2))
    }
}
