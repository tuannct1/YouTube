package com.hvacpro.faultcodes.youtube.ui.common

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.hvacpro.faultcodes.youtube.data.model.VideoItem
import com.hvacpro.faultcodes.youtube.databinding.ItemVideoBinding
import com.hvacpro.faultcodes.youtube.utils.FormatUtils

class VideoAdapter(
    private var list: MutableList<VideoItem>,
    val onClick:(String)-> Unit
) : RecyclerView.Adapter<VideoAdapter.VH>() {

    class VH(val binding: ItemVideoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemVideoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        val holder =  VH(binding)
        binding.root.setOnClickListener {
            val position = holder.bindingAdapterPosition
            if(position != RecyclerView.NO_POSITION){
                onClick(list[position].id)
            }
        }
        return holder
    }

    @SuppressLint("CheckResult")
    override fun onBindViewHolder(holder: VH, position: Int) {
        val videoItem = list[position]
        holder.binding.tvVideoTitle.text = videoItem.snippet.title
        holder.binding.tvChannelName.text = videoItem.snippet.channelTitle
        Glide.with(holder.itemView)
            .load(videoItem.snippet.thumbnails?.medium?.url).into(holder.binding.ibThumbnail)
        holder.binding.tvDuration.text = FormatUtils.formatDuration(videoItem.contentDetails.duration)
        holder.binding.tvUploadTime.text = FormatUtils.formatPublishedAt(videoItem.snippet.publishedAt)
        holder.binding.tvViewCount.text = FormatUtils.formatViewCount(videoItem.statistics.viewCount)
        Glide.with(holder.itemView)
            .load(videoItem.channelAvatarUrl)
            .circleCrop()
            .into(holder.binding.imgChannelAvatar)
    }

    override fun getItemCount(): Int = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<VideoItem>) {
        val oldSize = list.size
        list.clear()
        list.addAll(newList)
        notifyItemRangeInserted(oldSize,  newList.size - oldSize)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun replaceList(newList: List<VideoItem>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
    fun getListID(): ArrayList<String>{
        return ArrayList(list.map { it.id })
    }
}