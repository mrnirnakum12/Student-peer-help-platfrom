package com.example.rku_studetnt

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PromotionsAdapter(
    private var promotions: MutableList<Promotion>
) : RecyclerView.Adapter<PromotionsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvPromoTitle)
        val description: TextView = view.findViewById(R.id.tvPromoDesc)
        val image: ImageView = view.findViewById(R.id.ivPromoMedia)
        val playIcon: ImageView = view.findViewById(R.id.ivPlayIcon)
        val mediaContainer: View = view.findViewById(R.id.flMedia)
        val likesCount: TextView = view.findViewById(R.id.tvLikesCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_promotion, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val promo = promotions[position]
        holder.title.text = promo.title
        holder.description.text = promo.description
        holder.likesCount.text = promo.likesCount.toString()

        if (promo.mediaUriStr != null) {
            holder.mediaContainer.visibility = View.VISIBLE
            holder.playIcon.visibility = if (promo.isVideo) View.VISIBLE else View.GONE
            
            try {
                holder.image.setImageURI(Uri.parse(promo.mediaUriStr))
            } catch (e: Exception) {
                // If permission denied or file missing
                holder.image.setBackgroundColor(0xFFCCCCCC.toInt())
            }
        } else {
            holder.mediaContainer.visibility = View.GONE
        }
    }

    override fun getItemCount() = promotions.size

    fun updateData(newPromotions: List<Promotion>) {
        promotions.clear()
        promotions.addAll(newPromotions)
        notifyDataSetChanged()
    }
}
