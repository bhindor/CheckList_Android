package kr.ac.anu.checklist.presentation.viewmodel.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kr.ac.anu.checklist.data.model.checklist.ChecklistItemResponse
import kr.ac.anu.checklist.data.repository.ChecklistRepository
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

data class HomeCheckItem(
    val id: Int,
    val title: String,
    val isChecked: Boolean,
)

sealed class HomeState {
    data object Loading : HomeState()

    data class Success(
        val items: List<HomeCheckItem>,
    ) : HomeState()

    data class Fail(
        val message: String,
    ) : HomeState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ChecklistRepository,
) : ViewModel() {
    private val _homeState = MutableLiveData<HomeState>()
    val homeState: LiveData<HomeState> = _homeState

    private var currentItems: List<HomeCheckItem> = emptyList()

    fun loadHome() {
        viewModelScope.launch {
            _homeState.value = HomeState.Loading

            try {
                val items = repository.getChecklistItems()
                val today = repository.getTodayCheckedItems()

                val checkedIds = today.checkedItemIds.toSet()

                currentItems = items.map { item ->
                    HomeCheckItem(
                        id = item.id,
                        title = item.name,
                        isChecked = checkedIds.contains(item.id),
                    )
                }

                _homeState.value = HomeState.Success(currentItems)
            } catch (e: HttpException) {
                _homeState.value = HomeState.Fail("체크리스트를 불러오지 못했습니다. (${e.code()})")
            } catch (e: IOException) {
                _homeState.value = HomeState.Fail("서버에 연결할 수 없습니다.")
            } catch (e: Exception) {
                _homeState.value = HomeState.Fail("알 수 없는 오류가 발생했습니다.")
            }
        }
    }

    fun toggleCheck(itemId: Int) {
        val targetItem = currentItems.find { it.id == itemId } ?: return

        viewModelScope.launch {
            try {
                if (targetItem.isChecked) {
                    repository.uncheckItem(itemId)
                } else {
                    repository.checkItem(itemId)
                }

                currentItems = currentItems.map { item ->
                    if (item.id == itemId) {
                        item.copy(isChecked = !item.isChecked)
                    } else {
                        item
                    }
                }

                _homeState.value = HomeState.Success(currentItems)
            } catch (e: HttpException) {
                _homeState.value = HomeState.Fail("체크 상태 변경에 실패했습니다. (${e.code()})")
            } catch (e: IOException) {
                _homeState.value = HomeState.Fail("서버에 연결할 수 없습니다.")
            } catch (e: Exception) {
                _homeState.value = HomeState.Fail("알 수 없는 오류가 발생했습니다.")
            }
        }
    }
}