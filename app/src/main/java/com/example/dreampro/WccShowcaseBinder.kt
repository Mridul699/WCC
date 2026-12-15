package com.example.dreampro

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast

object WccShowcaseBinder {
    fun openLayoutPreview(activity: Activity, layoutResName: String, label: String) {
        val resId = activity.resources.getIdentifier(layoutResName, "layout", activity.packageName)
        if (resId != 0) {
            val view: View = LayoutInflater.from(activity).inflate(resId, null)
            activity.setContentView(view)
            Toast.makeText(activity, label, Toast.LENGTH_SHORT).show()
        }
    }
}
