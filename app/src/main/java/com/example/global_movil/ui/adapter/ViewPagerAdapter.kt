package com.example.global_movil.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.global_movil.ui.fragments.ArtworksFragment
import com.example.global_movil.ui.fragments.MaterialsFragment

private const val NUM_TABS = 2

class ViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return NUM_TABS
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ArtworksFragment()
            1 -> MaterialsFragment()
            else -> throw IllegalStateException("Invalid position: $position")
        }
    }
}
