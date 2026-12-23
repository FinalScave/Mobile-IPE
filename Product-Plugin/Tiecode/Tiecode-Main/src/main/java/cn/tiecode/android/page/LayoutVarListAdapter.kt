package cn.tiecode.android.page

import android.annotation.SuppressLint
import android.content.Context
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import cn.tiecode.R
import cn.tiecode.compiler.ide.tly.TLYEntity
import cn.tiecode.compiler.ide.tly.TLYOperator
import com.qiplat.open.ui.module.image.QiImageView
import com.qiplat.open.ui.module.text.QiTextView

class LayoutVarListAdapter(
    private val context: Context,
    private var entities: List<TLYEntity>?,
    private val varNameColor: Int,
    private val varTypeColor: Int,
) : RecyclerView.Adapter<LayoutVarViewHolder>() {

    private val spanBuilder = SpannableStringBuilder()
    var onAddEvent: ((entity: TLYEntity) -> Unit)? = null
    var onRename: ((entity: TLYEntity) -> Unit)? = null

    @SuppressLint("NotifyDataSetChanged")
    fun setData(tlyNodes: List<TLYEntity>?) {
        if (this.entities == tlyNodes) {
            return
        }
        this.entities = tlyNodes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LayoutVarViewHolder {
        val view =
            LayoutInflater.from(context).inflate(R.layout.item_tiecode_layout_var, parent, false)
        return LayoutVarViewHolder(view)
    }

    override fun getItemCount(): Int = entities?.size ?: 0

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: LayoutVarViewHolder, position: Int) {
        val finalEntities = entities ?: return
        val entity = finalEntities[position]
        val entityName = TLYOperator.getEntityName(entity)
        val entityClass = TLYOperator.getEntitySimpleClass(entity)
        spanBuilder.replace(0, spanBuilder.length, entityName + ": " + entityClass)
        highlight(spanBuilder, 0, entityName.length, varNameColor)
        highlight(spanBuilder, entityName.length + 2, spanBuilder.length, varTypeColor)
        holder.varDescView.text = spanBuilder
        holder.varAddEventView.setOnClickListener {
            onAddEvent?.invoke(entity)
        }
        /*holder.varRenameView.setOnClickListener {
            onRename?.invoke(tlyNode)
        }*/
    }

    private fun highlight(spanBuilder: SpannableStringBuilder, start: Int, end: Int, color: Int) {
        spanBuilder.clearSpans()
        if (start < 0 || end < 0) {
            return
        }
        spanBuilder.setSpan(
            ForegroundColorSpan(color),
            start,
            end,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
    }
}

class LayoutVarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val varDescView: QiTextView = itemView.findViewById(R.id.var_desc)
    val varAddEventView: QiImageView = itemView.findViewById(R.id.var_add_event)
    //val varRenameView: QiImageView = itemView.findViewById(R.id.var_rename)
}