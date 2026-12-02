package com.fusetech.virtualkanban.adapters

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fusetech.virtualkanban.dataItems.KihelyezesKontenerElemek
import com.fusetech.virtualkanban.R

class KihelyezesKontenerAdapter(val lista: ArrayList<KihelyezesKontenerElemek>, val listener: KihelyezesListener):
    RecyclerView.Adapter<KihelyezesKontenerAdapter.KihelyezesViewHolder>() {
    inner class KihelyezesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView),
        View.OnClickListener {
        val cikkszam: TextView = itemView.findViewById(R.id.textView33)
        val megj1: TextView = itemView.findViewById(R.id.textView34)
        val megj2: TextView = itemView.findViewById(R.id.textView38)
        val intrem: TextView = itemView.findViewById(R.id.textView37)
        val igeny: TextView = itemView.findViewById(R.id.textView36)
        val kiadva: TextView = itemView.findViewById(R.id.textView35)

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(v: View?) {
            val position = absoluteAdapterPosition
            if(position != RecyclerView.NO_POSITION){
                listener.kihelyezesClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KihelyezesViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.kihelyezes_item, parent, false)
        return KihelyezesViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: KihelyezesViewHolder, position: Int) {
        val currentItem = lista[position]
        if (lista[position].kiadva == 0.0) {
            Log.d("BVH", "onBindViewHolder: PIROS")
            holder.itemView.setBackgroundResource(R.drawable.text_red_selector)
            holder.cikkszam.setTextColor(Color.parseColor("#FFFFFF"))
            holder.megj1.setTextColor(Color.parseColor("#FFFFFF"))
            holder.megj2.setTextColor(Color.parseColor("#FFFFFF"))
            holder.intrem.setTextColor(Color.parseColor("#FFFFFF"))
            holder.igeny.setTextColor(Color.parseColor("#FFFFFF"))
            holder.kiadva.setTextColor(Color.parseColor("#FFFFFF"))
        } else {
            Log.d("BVH", "onBindViewHolder: FEHÉR")
            holder.itemView.setBackgroundResource(R.drawable.text_white_selector)
            holder.cikkszam.setTextColor(Color.parseColor("#000000"))
            holder.megj1.setTextColor(Color.parseColor("#000000"))
            holder.megj2.setTextColor(Color.parseColor("#000000"))
            holder.intrem.setTextColor(Color.parseColor("#000000"))
            holder.igeny.setTextColor(Color.parseColor("#000000"))
            holder.kiadva.setTextColor(Color.parseColor("#000000"))
        }
        holder.cikkszam.text = currentItem.vonalkod
        holder.megj1.text = currentItem.megjegyzes1
        holder.megj2.text = currentItem.megjegyzes2
        holder.intrem.text = currentItem.intrem
        holder.igeny.text = currentItem.igenyelve
        holder.kiadva.text = currentItem.kiadva.toString()
    }

    override fun getItemCount() = lista.size

    interface KihelyezesListener{
        fun kihelyezesClick(pos: Int)
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return super.getItemViewType(position)
    }
}
