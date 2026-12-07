package com.hvacpro.faultcodes.youtube.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hvacpro.faultcodes.youtube.databinding.ItemVideoBinding

class VideoHomeAdapter(
    private val dummyCount: Int = 6 // Hiển thị tạm 6 item mẫu để test giao diện và độ cuộn
) : RecyclerView.Adapter<VideoHomeAdapter.VH>() {

    inner class VH(val binding: ItemVideoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemVideoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        // Giữ nguyên dữ liệu mẫu đã thiết kế sẵn trong item_video.xml
    }

    override fun getItemCount(): Int = dummyCount
}