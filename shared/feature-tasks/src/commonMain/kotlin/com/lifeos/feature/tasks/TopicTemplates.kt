package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.BlockKind.*
import com.lifeos.core.domain.model.TopicBlock

enum class TopicTemplate(val title: String) {
    DAY("برنامهٔ روزانه"), PROJECT("پروژه"), MEETING("صورت‌جلسه"), STUDY("مطالعه"), REVIEW("مرور هفتگی");

    fun create(id: () -> String): List<TopicBlock> {
        val lines = when (this) {
            DAY -> listOf(HEADING to "مهم‌ترین نتیجهٔ امروز", TEXT to "", HEADING to "سه اولویت",
                CHECK to "", CHECK to "", CHECK to "", DIVIDER to "", HEADING to "یادداشت پایان روز", TEXT to "")
            PROJECT -> listOf(HEADING to "هدف و معیار موفقیت", TEXT to "", HEADING to "مراحل اجرا",
                CHECK to "تعریف محدوده", CHECK to "اجرای مرحلهٔ اول", CHECK to "بازبینی و تحویل",
                HEADING to "ریسک‌ها", BULLET to "")
            MEETING -> listOf(HEADING to "حاضران", BULLET to "", HEADING to "دستور جلسه",
                BULLET to "", HEADING to "تصمیم‌ها", TEXT to "", HEADING to "اقدام، مسئول و مهلت", CHECK to "")
            STUDY -> listOf(HEADING to "درس و منبع", TEXT to "", HEADING to "نکات کلیدی", BULLET to "",
                QUOTE to "", HEADING to "تمرین و مرور", CHECK to "حل تمرین", CHECK to "مرور بدون نگاه به جزوه")
            REVIEW -> listOf(HEADING to "دستاوردها", BULLET to "", HEADING to "چه چیزی مانع پیشرفت شد؟",
                TEXT to "", HEADING to "تغییر هفتهٔ بعد", CHECK to "", CHECK to "")
        }
        return lines.map { (kind, text) -> TopicBlock(id(), kind, text) }
    }
}
