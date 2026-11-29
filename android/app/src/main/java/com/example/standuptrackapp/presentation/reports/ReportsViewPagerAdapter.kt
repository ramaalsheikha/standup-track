package com.example.standuptrackapp.presentation.reports

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

/**
 * ViewPager2 adapter for Reports tabs
 * Tab 0: My Reports
 * Tab 1: Team Reports
 */
class ReportsViewPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> MyReportsFragment()
            1 -> TeamReportsFragment()
            else -> MyReportsFragment()
        }
    }
}