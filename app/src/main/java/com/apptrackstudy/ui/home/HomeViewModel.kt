package com.apptrackstudy.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apptrackstudy.data.preferences.UserPreferencesRepository
import com.apptrackstudy.domain.model.Assignment
import com.apptrackstudy.domain.model.StudyStats
import com.apptrackstudy.domain.model.SubjectProgress
import com.apptrackstudy.domain.repository.AssignmentRepository
import com.apptrackstudy.domain.repository.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class TimePeriod(val title: String, val iconEmoji: String) {
    PAGI("Selamat Pagi", "🌅"),
    SIANG("Selamat Siang", "☀️"),
    SORE("Selamat Sore", "🌇"),
    MALAM("Selamat Malam", "🌙"),
    LARUT_MALAM("Larut Malam", "🌌")
}

data class HomeUiState(
    val userName: String = UserPreferencesRepository.DEFAULT_USER_NAME,
    val greetingTitle: String = "Beranda",
    val greetingEmoji: String = "🌅",
    val greetingMessage: String = "",
    val subjects: List<SubjectProgress> = emptyList(),
    val stats: StudyStats = StudyStats(),
    val upcomingAssignments: List<Assignment> = emptyList(),
    val isOnboardingCompleted: Boolean = true,
    val showOnboardingDialog: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val studyRepository: StudyRepository,
    private val assignmentRepository: AssignmentRepository
) : ViewModel() {

    // Simpan pesan acak di ViewModel agar TIDAK berubah saat recomposition atau rotasi layar
    private val selectedGreetingMessage: String
    private val currentPeriod: TimePeriod

    private val _dismissedOnboarding = MutableStateFlow(false)

    init {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        currentPeriod = when (hour) {
            in 4..10 -> TimePeriod.PAGI
            in 11..14 -> TimePeriod.SIANG
            in 15..17 -> TimePeriod.SORE
            in 18..21 -> TimePeriod.MALAM
            else -> TimePeriod.LARUT_MALAM
        }
        selectedGreetingMessage = getRandomGreetingTemplate(currentPeriod)
    }

    private val preferencesFlow = combine(
        preferencesRepository.userName,
        preferencesRepository.isOnboardingCompleted,
        _dismissedOnboarding
    ) { name, isOnboarded, dismissed ->
        Triple(name, isOnboarded, dismissed)
    }

    private val dataFlow = combine(
        studyRepository.getSubjectsWithProgress(),
        studyRepository.getStudyStats(),
        assignmentRepository.getUpcomingAssignments(3)
    ) { subjects, stats, upcoming ->
        Triple(subjects, stats, upcoming)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        preferencesFlow,
        dataFlow
    ) { (userName, isOnboarded, dismissedOnboarding), (subjects, stats, upcoming) ->
        val formattedMessage = selectedGreetingMessage.replace("{name}", userName)

        HomeUiState(
            userName = userName,
            greetingTitle = "${currentPeriod.title}, $userName",
            greetingEmoji = currentPeriod.iconEmoji,
            greetingMessage = formattedMessage,
            subjects = subjects,
            stats = stats,
            upcomingAssignments = upcoming,
            isOnboardingCompleted = isOnboarded,
            showOnboardingDialog = !isOnboarded && !dismissedOnboarding,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )

    fun completeOnboarding(name: String) {
        viewModelScope.launch {
            preferencesRepository.setUserName(name)
            preferencesRepository.setOnboardingCompleted(true)
            _dismissedOnboarding.value = true
        }
    }

    fun dismissOnboardingDialog() {
        _dismissedOnboarding.value = true
    }

    companion object {
        private val PagiGreetings = listOf(
            "Awali pagi ini dengan satu sesi fokus singkat untuk materi prioritasmu, {name}.",
            "Pikiran masih segar, {name}. Pilih satu sub-materi untuk diselesaikan pagi ini.",
            "Langkah kecil yang konsisten setiap pagi menjaga ritme belajarmu, {name}.",
            "Siapkan catatan dan mulai dari materi yang paling ringkas terlebih dahulu, {name}.",
            "Pagi yang tenang adalah waktu yang baik untuk menuntaskan target belajarmu, {name}."
        )

        private val SiangGreetings = listOf(
            "Luangkan waktu sejenak untuk meninjau target belajarmu siang ini, {name}.",
            "Jaga jeda istirahat agar fokus belajarmu tetap stabil hingga sore nanti, {name}.",
            "Satu checklist selesai di tengah hari sudah cukup menjaga progres tetap bergerak, {name}.",
            "Periksa kembali tenggat tugas terdekat agar ritme belajarmu tetap terukur, {name}.",
            "Selesaikan satu bagian kecil sebelum melanjutkan aktivitas berikutnya, {name}."
        )

        private val SoreGreetings = listOf(
            "Sore ini waktu yang tepat untuk mengulas kembali catatan kuliah hari ini, {name}.",
            "Cicil satu atau dua materi sore ini agar malam nanti bisa beristirahat tenang, {name}.",
            "Sesi fokus 25 menit sore ini membantu menjaga konsistensi belajarmu, {name}.",
            "Tandai materi yang sudah dipahami agar peta belajarmu tetap rapi, {name}.",
            "Rapikan daftar tugas sebelum menutup hari belajar, {name}."
        )

        private val MalamGreetings = listOf(
            "Tinjau ringkasan materi hari ini sebentar sebelum beristirahat, {name}.",
            "Malam yang tenang cocok untuk mendalami konsep yang butuh ketelitian, {name}.",
            "Tuntaskan satu target tersisa hari ini agar besok melangkah lebih ringan, {name}.",
            "Catatan yang dirapikan malam ini akan memudahkan sesi belajarmu esok hari, {name}.",
            "Pertahankan ritme belajarmu tanpa memaksakan diri, {name}."
        )

        private val LarutMalamGreetings = listOf(
            "Waktu sudah larut, {name}. Selesaikan bagian ini lalu beristirahatlah dengan cukup.",
            "Jaga kesehatanmu, {name}. Cukup tuntaskan satu poin penting sebelum tidur.",
            "Istirahat yang cukup membantu daya ingat bekerja lebih baik esok hari, {name}.",
            "Tutup catatan setelah menyelesaikan poin ini dan lanjutkan kembali besok, {name}.",
            "Jaga keseimbangan waktu belajar dan istirahat malammu, {name}."
        )

        fun getRandomGreetingTemplate(period: TimePeriod): String {
            val list = when (period) {
                TimePeriod.PAGI -> PagiGreetings
                TimePeriod.SIANG -> SiangGreetings
                TimePeriod.SORE -> SoreGreetings
                TimePeriod.MALAM -> MalamGreetings
                TimePeriod.LARUT_MALAM -> LarutMalamGreetings
            }
            return list.random()
        }
    }
}
