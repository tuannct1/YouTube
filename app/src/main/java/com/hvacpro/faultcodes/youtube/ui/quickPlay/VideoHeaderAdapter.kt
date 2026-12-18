package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.hvacpro.faultcodes.youtube.databinding.ItemVideoHeaderBinding


class VideoHeaderAdapter : RecyclerView.Adapter<VideoHeaderAdapter.VH>() {

    private var data: VideoHeader? = null

    @SuppressLint("NotifyDataSetChanged")
    fun submit(header: VideoHeader) {
        data = header
        notifyDataSetChanged()
    }

    class VH(val binding: ItemVideoHeaderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemVideoHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data ?: return
        with(holder.binding) {
            tvTitle.text = item.title
            tvViews.text = item.views
            tvLikes.text = item.likes
            tvTime.text = item.time
            tvCommentCount.text = item.commentCount
            tvComment.text = item.topComment
        }
        Glide.with(holder.itemView)
            .load(item.channel)
            .circleCrop()
            .into(holder.binding.imgChannel)
    }

    override fun getItemCount() = if (data == null) 0 else 1
}