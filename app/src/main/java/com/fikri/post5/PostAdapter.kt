package com.fikri.post5

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PostAdapter(
    private val onEditClick: (Post, Int) -> Unit,
    private val onDeleteClick: (Post, Int) -> Unit
) : ListAdapter<Post, PostAdapter.PostViewHolder>(PostDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivUserAvatar: ImageView = itemView.findViewById(R.id.ivUserAvatar)
        private val tvUsername: TextView = itemView.findViewById(R.id.tvUsername)
        private val ivPostImage: ImageView = itemView.findViewById(R.id.ivPostImage)
        private val tvCaption: TextView = itemView.findViewById(R.id.tvCaption)
        private val ivMoreOptions: ImageView = itemView.findViewById(R.id.ivMoreOptions)

        fun bind(post: Post) {
            tvUsername.text = post.username
            tvCaption.text = post.caption
            ivUserAvatar.setImageResource(post.userAvatar)

            // Load post image
            post.imageUri?.let { uri ->
                Glide.with(itemView.context)
                    .load(Uri.parse(uri))
                    .centerCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(ivPostImage)
            }

            // Setup popup menu
            ivMoreOptions.setOnClickListener {
                showPopupMenu(it, post)
            }
        }

        private fun showPopupMenu(view: View, post: Post) {
            val popupMenu = PopupMenu(view.context, view)
            popupMenu.inflate(R.menu.post_menu)

            popupMenu.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_edit -> {
                        onEditClick(post, bindingAdapterPosition)
                        true
                    }
                    R.id.action_delete -> {
                        onDeleteClick(post, bindingAdapterPosition)
                        true
                    }
                    else -> false
                }
            }

            popupMenu.show()
        }
    }

    class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem == newItem
        }
    }
}