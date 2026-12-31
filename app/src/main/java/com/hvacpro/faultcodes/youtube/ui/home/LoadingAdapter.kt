package com.hvacpro.faultcodes.youtube.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hvacpro.faultcodes.youtube.R

class LoadingAdapter : RecyclerView.Adapter<LoadingAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view)

    var isLoading = false
    fun showLoading(show: Boolean) {
        if (show) {
            notifyItemInserted(0)   // hiện
        } else {
            notifyItemRemoved(0)    // ẩn
        }
    }

    override fun getItemCount() = if (isLoading) 1 else 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        LayoutInflater.from(parent.context).inflate(R.layout.item_loading, parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) {}
}
