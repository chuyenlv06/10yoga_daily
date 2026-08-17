package com.coolbean.dailypractice.ui.poses

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coolbean.dailypractice.data.Pose
import com.coolbean.dailypractice.data.PoseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Danh sách tư thế dùng chung cho màn hình danh sách và màn hình chi tiết. */
class PosesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PoseRepository(application)

    private val _poses = MutableStateFlow<List<Pose>>(emptyList())
    val poses: StateFlow<List<Pose>> = _poses.asStateFlow()

    init {
        viewModelScope.launch { _poses.value = repository.poses() }
    }
}
