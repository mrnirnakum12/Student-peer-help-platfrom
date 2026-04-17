package com.example.rku_studetnt

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PromotionsActivity : AppCompatActivity() {

    private lateinit var adapter: PromotionsAdapter
    private val promotions = mutableListOf<Promotion>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promotions)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        val rvPromotions = findViewById<RecyclerView>(R.id.rvPromotions)
        rvPromotions.layoutManager = LinearLayoutManager(this)
        adapter = PromotionsAdapter(promotions)
        rvPromotions.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadPromotions()
    }

    private fun loadPromotions() {
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("promotions", null)
        
        promotions.clear()
        if (json != null) {
            val type = object : TypeToken<List<Promotion>>() {}.type
            val savedList: List<Promotion> = Gson().fromJson(json, type)
            promotions.addAll(savedList)
        }
        
        adapter.notifyDataSetChanged()
        
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        tvEmpty.visibility = if (promotions.isEmpty()) View.VISIBLE else View.GONE
    }
}
