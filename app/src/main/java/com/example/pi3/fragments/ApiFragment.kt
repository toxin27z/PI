package com.example.pi3.fragments
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pi3.api.ApiAdapter
import com.example.pi3.api.RetrofitClient
import com.example.pi3.databinding.FragmentApiBinding
import kotlinx.coroutines.launch
class ApiFragment: Fragment(){
 private lateinit var bind: FragmentApiBinding
 override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
  bind=FragmentApiBinding.inflate(inflater,container,false)
  bind.recyclerApi.layoutManager=LinearLayoutManager(requireContext())
  lifecycleScope.launch{
   val list=RetrofitClient.api.getTodos()
   bind.recyclerApi.adapter=ApiAdapter(list.take(20))
  }
  return bind.root
 }
}