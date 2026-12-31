package com.hvacpro.faultcodes.youtube.ui.common

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.hvacpro.faultcodes.youtube.data.local.VideoRoomEntity
import com.hvacpro.faultcodes.youtube.databinding.ItemVideoBinding
import com.hvacpro.faultcodes.youtube.utils.FormatUtils

class VideoAdapter(
    private var list: MutableList<VideoRoomEntity>,
    val onClick: (String) -> Unit
) : RecyclerView.Adapter<VideoAdapter.VH>() {

    class VH(val binding: ItemVideoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemVideoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        val holder = VH(binding)
        binding.root.setOnClickListener {
            val position = holder.bindingAdapterPosition
            if (position != RecyclerView.NO_POSITION) {
                onClick(list[position].id)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val video = list[position]
        holder.binding.tvVideoTitle.text = video.title
        holder.binding.tvChannelName.text = video.channelTitle
        holder.binding.tvDuration.text = FormatUtils.formatDuration(video.duration)
        holder.binding.tvUploadTime.text = FormatUtils.formatPublishedAt(video.publishedAt)
        holder.binding.tvViewCount.text = FormatUtils.formatViewCount(video.viewCount)

        Glide.with(holder.itemView)
            .load(video.url)
            .into(holder.binding.ibThumbnail)

        Glide.with(holder.itemView)
            .load(video.channelAvatarUrl)
            .circleCrop()
            .into(holder.binding.imgChannelAvatar)
    }

    override fun getItemCount(): Int = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<VideoRoomEntity>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    fun replaceList(newList: List<VideoRoomEntity>) = submitList(newList)
}