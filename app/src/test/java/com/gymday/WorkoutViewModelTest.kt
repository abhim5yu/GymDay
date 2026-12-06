package com.gymday

import com.gymday.data.*
import com.gymday.ui.WorkoutViewModel
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModelTest {
    private val dao = mockk<WorkoutDao>(relaxed = true)
    private val repo = mockk<WorkoutRepository>()
    private lateinit var vm: WorkoutViewModel

    @Before fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
        every { repo.workout(any()) } returns flowOf(null)
        every { repo.workouts() } returns flowOf(emptyList())
        every { repo.exercises(any()) } returns flowOf(emptyList())
        vm = WorkoutViewModel(repo)
    }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun selectingDayUpdatesState() = runTest {
        vm.selectDay(4)
        assertEquals(4, vm.day.value)
    }
}
