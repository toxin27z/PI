package com.example.pi3.fragments
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import com.example.pi3.databinding.FragmentHomeBinding
class HomeFragment: Fragment(){
 private lateinit var bind: FragmentHomeBinding
 override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
  bind=FragmentHomeBinding.inflate(inflater,container,false)
  return bind.root
 }
}