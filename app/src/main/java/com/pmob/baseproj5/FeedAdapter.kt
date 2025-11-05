package com.pmob.baseproj5

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import android.widget.PopupMenu
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.pmob.baseproj5.databinding.ItemPostBinding

class FeedAdapter(
    private val posts: MutableList<Post>
) : RecyclerView.Adapter<FeedAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val post = posts[position]

        with(holder.binding) {
            tvUsernamePost.text = post.username
            imgProfilePost.setImageResource(post.profileImageRes)
            tvCaption.text = post.caption

            when {
                post.postImageUri != null -> imgPost.setImageURI(post.postImageUri)
                post.postImageRes != null -> imgPost.setImageResource(post.postImageRes)
                else -> imgPost.setImageResource(R.drawable.ic_launcher_background)
            }

            btnMore.setOnClickListener {
                val popup = PopupMenu(holder.itemView.context, btnMore)
                popup.menuInflater.inflate(R.menu.post_options_menu, popup.menu)
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.action_edit -> {
                            showEditDialog(holder.bindingAdapterPosition)
                            true
                        }
                        R.id.action_delete -> {
                            AlertDialog.Builder(holder.itemView.context)
                                .setTitle("Hapus Postingan")
                                .setMessage("Yakin ingin menghapus postingan ini?")
                                .setPositiveButton("Hapus") { _, _ ->
                                    val idx = holder.bindingAdapterPosition
                                    if (idx != RecyclerView.NO_POSITION) {
                                        posts.removeAt(idx)
                                        notifyItemRemoved(idx)
                                    }
                                }
                                .setNegativeButton("Batal", null)
                                .show()
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }
    }

    private fun showEditDialog(position: Int) {
        if (position == RecyclerView.NO_POSITION) return
        val context = postsViewContext(position) ?: return

        val view = LayoutInflater.from(context).inflate(R.layout.dialog_edit_post, null)
        val etCaption = view.findViewById<EditText>(R.id.etCaption)

        etCaption.setText(posts[position].caption)

        AlertDialog.Builder(context)
            .setTitle("Edit Post")
            .setView(view)
            .setPositiveButton("Simpan") { _, _ ->
                val newCaption = etCaption.text.toString().trim()
                // ganti item dengan salinan baru (Post pakai 'val')
                val updated = posts[position].copy(caption = newCaption)
                posts[position] = updated
                notifyItemChanged(position)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun postsViewContext(position: Int) =
        try { (this@FeedAdapter as RecyclerView.Adapter<*>)
            .let {  null }
            null
        } catch (_: Exception) { null }

    override fun getItemCount(): Int = posts.size
}
