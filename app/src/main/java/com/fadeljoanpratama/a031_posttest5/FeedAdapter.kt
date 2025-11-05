package com.fadeljoanpratama.a031_posttest5

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.fadeljoanpratama.a031_posttest5.databinding.LayoutFeedBinding
import java.io.File

class FeedAdapter(private val list: List<Feed>,
                  private val onEdit: (Feed) -> Unit,
                  private val onDelete: (Feed) -> Unit) :
    RecyclerView.Adapter<FeedAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: LayoutFeedBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = LayoutFeedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        with(holder.binding) {
            tvUsername.text = item.username
            tvCaption.text = item.caption

            try {
                when {
                    item.imageUri != null -> {
                        val file = File(item.imageUri.path ?: "")
                        if (file.exists()) {
                            imgPost.setImageURI(item.imageUri)
                        } else {
                            imgPost.setImageResource(R.drawable.profile_placeholder)
                        }
                    }
                    item.imageRes != null -> imgPost.setImageResource(item.imageRes)
                    else -> imgPost.setImageResource(R.drawable.profile_placeholder)
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
                imgPost.setImageResource(R.drawable.profile_placeholder)
            }

            btnMenu.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)
                popup.menuInflater.inflate(R.menu.menu_feed, popup.menu)
                popup.setOnMenuItemClickListener { menuItem ->
                    when (menuItem.itemId) {
                        R.id.action_edit -> onEdit(item)
                        R.id.action_delete -> onDelete(item)
                    }
                    true
                }
                popup.show()
            }
        }
    }

    override fun getItemCount() = list.size
}