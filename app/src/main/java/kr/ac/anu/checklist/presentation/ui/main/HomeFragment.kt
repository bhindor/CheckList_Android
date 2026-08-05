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
import kr.ac.anu.checklist.presentation.viewmodel.main.HomeState
import kr.ac.anu.checklist.presentation.viewmodel.main.HomeViewModel

@AndroidEntryPoint
class HomeFragment : Fragment(R.layout.fragment_home) {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = requireNotNull(_binding)

    private val homeViewModel: HomeViewModel by viewModels()

    private lateinit var checkItemBindings: List<ItemCheckBinding>

    private val checkTitles = listOf(
        "안전모 착용",
        "안전화 착용",
        "안전조끼 착용",
        "보호장갑 착용",
        "보호안경 착용",
        "건강 상태 이상 없음",
    )

    private val checkedList = MutableList(6) { false }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentHomeBinding.bind(view)

        initCheckItemBindings()
        initDefaultCheckItems()
        observeHomeState()
        updateHomeUi()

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

    private fun initDefaultCheckItems() {
        checkItemBindings.forEachIndexed { index, itemBinding ->
            itemBinding.tvNumber.text = "${index + 1}"
            itemBinding.tvTitle.text = checkTitles[index]

            itemBinding.root.setOnClickListener {
                checkedList[index] = !checkedList[index]
                updateHomeUi()

                // 서버 itemId가 1~6이라고 가정
                homeViewModel.toggleCheck(index + 1)
            }
        }

        binding.btnAttendance.setOnClickListener {
            val checkedCount = checkedList.count { it }

            if (checkedCount < checkedList.size) {
                Toast.makeText(
                    requireContext(),
                    "모든 항목을 체크해주세요.",
                    Toast.LENGTH_SHORT,
                ).show()
                return@setOnClickListener
            }

            Toast.makeText(
                requireContext(),
                "오늘의 안전 점검이 완료되었습니다.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    private fun observeHomeState() {
        homeViewModel.homeState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is HomeState.Loading -> Unit

                is HomeState.Success -> {
                    state.items.forEachIndexed { index, item ->
                        if (index < checkedList.size) {
                            checkedList[index] = item.isChecked
                        }
                    }

                    updateHomeUi()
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

    private fun updateHomeUi() {
        val checkedCount = checkedList.count { it }
        val totalCount = checkedList.size

        binding.tvProgressCount.text = "$checkedCount / $totalCount"

        binding.tvProgressMessage.text =
            if (checkedCount == totalCount) {
                "모든 항목을\n완료했습니다!"
            } else {
                "오늘의 점검을\n진행해 주세요!"
            }

        checkItemBindings.forEachIndexed { index, itemBinding ->
            itemBinding.ivCheck.setImageResource(
                if (checkedList[index]) {
                    R.drawable.ic_check2
                } else {
                    R.drawable.ic_check1
                },
            )
        }

        binding.btnAttendance.isEnabled = checkedCount == totalCount
        binding.btnAttendance.alpha =
            if (checkedCount == totalCount) 1f else 0.6f
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}