package com.soundbox.app.ui

import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.soundbox.app.R
import com.soundbox.app.data.PaymentTransactionEntity
import com.soundbox.app.databinding.ItemTransactionBinding
import com.soundbox.app.util.CurrencyFormatter
import java.util.Date

class HistoryAdapter :
    ListAdapter<PaymentTransactionEntity, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class HistoryViewHolder(
        private val binding: ItemTransactionBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PaymentTransactionEntity) {
            binding.textAnnouncement.text = item.announcement
            binding.textAmount.text = CurrencyFormatter.format(item.amount)
            binding.textMeta.text = listOfNotNull(
                item.sender ?: binding.root.context.getString(R.string.label_sender_unknown),
                item.backendStatus,
            ).joinToString(" • ")
            binding.textMessage.text = item.rawMessage
            binding.textTimestamp.text = DateFormat.format("dd MMM yyyy, hh:mm a", Date(item.createdAt))
        }
    }

    private class HistoryDiffCallback : DiffUtil.ItemCallback<PaymentTransactionEntity>() {
        override fun areItemsTheSame(
            oldItem: PaymentTransactionEntity,
            newItem: PaymentTransactionEntity,
        ): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: PaymentTransactionEntity,
            newItem: PaymentTransactionEntity,
        ): Boolean = oldItem == newItem
    }
}
