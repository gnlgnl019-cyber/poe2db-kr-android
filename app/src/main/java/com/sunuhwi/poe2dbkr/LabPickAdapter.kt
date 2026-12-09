package com.sunuhwi.poe2dbkr

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.sunuhwi.poe2dbkr.databinding.ItemLabPickBinding

/**
 * 스킬 랩의 고르기 목록 한 줄 — 무기·스킬 젬·보조 젬을 같은 모양으로 보여 준다.
 *
 * @param tail 오른쪽에 붙는 값 (무기는 기본 수치, 스킬은 DPS, 보조 젬은 붙였을 때 증감)
 * @param color 글자 색 (고유 아이템은 보라색)
 */
data class LabPickRow(
    val id: String,
    val name: String,
    val sub: String,
    val tail: String,
    val icon: String,
    /** 이 줄을 눌렀을 때 고를 수 있는지 (적용되지 않는 보조 젬 등) */
    val enabled: Boolean = true,
    /** 검색에 쓰는 글 (이름·영문·태그) */
    val search: String = "$name $sub".lowercase(),
    val color: Int = R.color.text_primary,
    /** 고르면 이 값을 돌려준다 (무기·스킬·보조 객체) */
    val payload: Any? = null,
    /** 줄을 길게 누를 때 여는 툴팁의 카탈로그 항목 (스킬·보조 젬만) */
    val info: CatalogItem? = null,
)

class LabPickAdapter(
    private val onClick: (LabPickRow) -> Unit,
    private val onInfo: ((LabPickRow) -> Unit)? = null,
) : ListAdapter<LabPickRow, LabPickAdapter.RowHolder>(Diff) {

    class RowHolder(val binding: ItemLabPickBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder =
        RowHolder(ItemLabPickBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        val row = currentList[position]
        with(holder.binding) {
            tvLabPickName.text = row.name
            tvLabPickName.setTextColor(
                androidx.core.content.ContextCompat.getColor(root.context, row.color)
            )
            tvLabPickSub.text = row.sub
            tvLabPickTail.text = row.tail
            tvLabPickTail.alpha = if (row.enabled) 1f else 0.45f
            root.alpha = if (row.enabled) 1f else 0.5f
            if (row.icon.isNotBlank()) {
                ivLabPickIcon.load(row.icon) {
                    placeholder(R.drawable.bg_icon)
                    error(R.drawable.bg_icon)
                    crossfade(80)
                }
            } else {
                ivLabPickIcon.setImageResource(R.drawable.bg_icon)
            }
            root.setOnClickListener { if (row.enabled) onClick(row) }
            root.setOnLongClickListener {
                if (onInfo != null && row.info != null) {
                    onInfo.invoke(row)
                    true
                } else {
                    false
                }
            }
        }
    }

    private object Diff : DiffUtil.ItemCallback<LabPickRow>() {
        override fun areItemsTheSame(oldItem: LabPickRow, newItem: LabPickRow) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: LabPickRow, newItem: LabPickRow) = oldItem == newItem
    }
}
