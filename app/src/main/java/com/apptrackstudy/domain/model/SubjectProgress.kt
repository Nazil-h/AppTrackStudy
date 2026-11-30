package com.apptrackstudy.domain.model

/**
 * Domain model untuk SubTopic beserta daftar Task dan perhitungan progress-nya.
 * Nilai statistik dihitung sekali saat instansiasi agar akses berulang di UI berbiaya O(1).
 */
data class SubTopicProgress(
    val subTopic: SubTopic,
    val tasks: List<StudyTask> = emptyList()
) {
    val totalTasksCount: Int = tasks.size
    val completedTasksCount: Int = tasks.count { it.isDone }

    /**
     * Persentase progress (0% - 100%). Menghindari pembagian nol jika tasks kosong.
     */
    val progressPercentage: Float = if (totalTasksCount > 0) {
        (completedTasksCount.toFloat() / totalTasksCount.toFloat()) * 100f
    } else {
        0f
    }

    val isCompleted: Boolean = totalTasksCount > 0 && completedTasksCount == totalTasksCount
}

/**
 * Domain model untuk Subject beserta daftar SubTopic dan perhitungan progress akumulatif.
 * Nilai statistik dihitung sekali saat instansiasi agar akses berulang di UI berbiaya O(1).
 */
data class SubjectProgress(
    val subject: Subject,
    val subTopics: List<SubTopicProgress> = emptyList()
) {
    val totalTasksCount: Int = subTopics.sumOf { it.totalTasksCount }
    val completedTasksCount: Int = subTopics.sumOf { it.completedTasksCount }

    /**
     * Progress Subject = (jumlah Task selesai / total Task) * 100%.
     * Jika belum ada Task, hasil 0%.
     */
    val progressPercentage: Float = if (totalTasksCount > 0) {
        (completedTasksCount.toFloat() / totalTasksCount.toFloat()) * 100f
    } else {
        0f
    }

    val isCompleted: Boolean = totalTasksCount > 0 && completedTasksCount == totalTasksCount
}
