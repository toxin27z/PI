package com.example.pi3.api
import android.view.*
import androidx.recyclerview.widget.RecyclerView
import com.example.pi3.databinding.ItemApiBinding
class ApiAdapter(private val list: List<TodoItem>):RecyclerView.Adapter<ApiAdapter.VH>(){
 inner class VH(val b:ItemApiBinding):RecyclerView.ViewHolder(b.root)
 override fun onCreateViewHolder(p:ViewGroup,v:Int)=VH(ItemApiBinding.inflate(LayoutInflater.from(p.context),p,false))
 override fun getItemCount()=list.size
 override fun onBindViewHolder(h:VH,i:Int){
  val it=list[i]; h.b.tvTitle.text=it.title; h.b.tvStatus.text= if(it.completed)"Concluída" else "Pendente"
 }
}