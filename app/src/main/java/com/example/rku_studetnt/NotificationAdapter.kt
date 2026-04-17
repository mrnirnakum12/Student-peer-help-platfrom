package com.example.rku_studetnt

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NotificationAdapter(
    private var notifications: MutableList<Notification>,
    private val onDeleteClick: (Notification) -> Unit,
    private val onAcceptClick: (Notification) -> Unit = {}
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvNotificationTitle)
        val description: TextView = view.findViewById(R.id.tvNotificationDesc)
        val delete: ImageView = view.findViewById(R.id.ivDelete)
        val llActionButtons: LinearLayout = view.findViewById(R.id.llActionButtons)
        val btnAcceptFollow: Button = view.findViewById(R.id.btnAcceptFollow)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = notifications[position]
        holder.title.text = notification.title
        holder.description.text = notification.description
        holder.delete.setOnClickListener { onDeleteClick(notification) }

        if (notification.isFollowRequest) {
            holder.llActionButtons.visibility = View.VISIBLE
            holder.btnAcceptFollow.setOnClickListener { onAcceptClick(notification) }
        } else {
            holder.llActionButtons.visibility = View.GONE
        }
    }

    override fun getItemCount() = notifications.size

    fun updateData(newNotifications: List<Notification>) {
        notifications.clear()
        notifications.addAll(newNotifications)
        notifyDataSetChanged()
    }
}
