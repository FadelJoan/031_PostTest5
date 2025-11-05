package com.fadeljoanpratama.a031_posttest5

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fadeljoanpratama.a031_posttest5.databinding.LayoutStoryBinding

class StoryAdapter(private val list: List<Story>) :
    RecyclerView.Adapter<StoryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: LayoutStoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = LayoutStoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvUsername.text = item.username
        holder.binding.imgProfile.setImageResource(item.imageRes)
    }

    override fun getItemCount() = list.size
}