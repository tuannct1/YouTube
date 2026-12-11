package com.hvacpro.faultcodes.youtube.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hvacpro.faultcodes.youtube.R
import com.hvacpro.faultcodes.youtube.databinding.ItemCategoryTabBinding

class CategoryHomeAdapter(
    private val categories: List<String>
) : RecyclerView.Adapter<CategoryHomeAdapter.VH>() {

    private var selectedPosition = 0

    inner class VH(val binding: ItemCategoryTabBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCategoryTabBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        val holder = VH(binding)

        binding.root.setOnClickListener {
            val currentPos = holder.bindingAdapterPosition
            if (currentPos != RecyclerView.NO_POSITION && currentPos != selectedPosition) {
                val previousPos = selectedPosition
                selectedPosition = currentPos

                notifyItemChanged(previousPos)
                notifyItemChanged(selectedPosition)
            }
        }

        return holder
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.binding.tvCategoryName.text = categories[position]

        if (position == selectedPosition) {
            holder.binding.root.setBackgroundResource(R.drawable.category_shape)
        } else {
            holder.binding.root.setBackgroundResource(0)
        }
    }

    override fun getItemCount(): Int = categories.size
}