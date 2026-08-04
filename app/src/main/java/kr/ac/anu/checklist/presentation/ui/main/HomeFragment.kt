package kr.ac.anu.checklist.presentation.ui.main.home

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import kr.ac.anu.checklist.R
import kr.ac.anu.checklist.databinding.FragmentHomeBinding
import kr.ac.anu.checklist.databinding.ItemCheckBinding
import kr.ac.anu.checklist.presentation.viewmodel.main.HomeCheckItem
import kr.ac.anu.checklist.presentation.viewmodel.main.HomeState
import kr.ac.anu.checklist.presentation.viewmodel.main.HomeViewModel

@AndroidEntryPoint
class HomeFragment : Fragment(R.layout.fragment_home) {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = requireNotNull(_binding)

    private val homeViewModel: HomeViewModel by viewModels()

    private lateinit var checkItemBindings: List<ItemCheckBinding>

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentHomeBinding.bind(view)

        initCheckItemBindings()
        observeHomeState()
        initClickListener()

        homeViewModel.loadHome()
    }

    private fun initCheckItemBindings() {
        checkItemBindings = listOf(
            binding.itemCheck1,
            binding.itemCheck2,
            binding.itemCheck3,
            binding.itemCheck4,
            binding.itemCheck5,
            binding.itemCheck6,
        )
    }

    private fun observeHomeState() {
        homeViewModel.homeState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is HomeState.Loading -> {
                    binding.btnAttendance.isEnabled = false
                    binding.btnAttendance.alpha = 0.6f
                }

                is HomeState.Success -> {
                    updateChecklistUi(state.items)
                    updateProgressUi(state.items)
                }

                is HomeState.Fail -> {
                    Toast.makeText(
                        requireContext(),
                        state.message,
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }
    }

    private fun updateChecklistUi(items: List<HomeCheckItem>) {
        checkItemBindings.forEachIndexed { index, itemBinding ->
            val item = items.getOrNull(index) ?: return@forEachIndexed

            itemBinding.tvNumber.text = "${index + 1}"
            itemBinding.tvTitle.text = item.title

            itemBinding.ivCheck.setImageResource(
                if (item.isChecked) {
                    R.drawable.ic_check2
                } else {
                    R.drawable.ic_check1
                },
            )

            itemBinding.root.setOnClickListener {
                homeViewModel.toggleCheck(item.id)
            }
        }
    }

    private fun updateProgressUi(items: List<HomeCheckItem>) {
        val checkedCount = items.count { it.isChecked }
        val totalCount = items.size

        binding.tvProgressCount.text = "$checkedCount / $totalCount"

        binding.tvProgressMessage.text =
            if (checkedCount == totalCount) {
                "모든 항목을\n완료했습니다!"
            } else {
                "오늘의 점검을\n진행해 주세요!"
            }

        binding.btnAttendance.isEnabled = checkedCount == totalCount
        binding.btnAttendance.alpha =
            if (checkedCount == totalCount) {
                1f
            } else {
                0.6f
            }
    }

    private fun initClickListener() {
        binding.btnAttendance.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "출근 처리 API는 이후 연결하면 됩니다.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}