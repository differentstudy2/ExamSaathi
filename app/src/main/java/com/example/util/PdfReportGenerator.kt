package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.StudentProfile
import com.example.data.model.SubjectItem
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    fun generateProgressPdf(
        context: Context,
        profile: StudentProfile,
        subjects: List<SubjectItem>,
        isBengali: Boolean
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size in points
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 14f
            isAntiAlias = true
        }

        val titlePaint = Paint().apply {
            color = android.graphics.Color.parseColor("#4F46E5") // PrimaryIndigo
            textSize = 22f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val subtitlePaint = Paint().apply {
            color = android.graphics.Color.parseColor("#4B5563")
            textSize = 12f
            isAntiAlias = true
        }

        val headerPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#1E1B4B")
            textSize = 16f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val boxPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#F3F4F6")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            color = android.graphics.Color.parseColor("#D1D5DB")
            strokeWidth = 1f
            isAntiAlias = true
        }

        var yPos = 50f
        val leftMargin = 40f
        val pageWidth = 515f

        // Title Header
        canvas.drawText("WBBSE Exam Prep - Student Performance Report", leftMargin, yPos, titlePaint)
        yPos += 22f
        canvas.drawText("Generated on: ${java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}", leftMargin, yPos, subtitlePaint)
        yPos += 20f

        canvas.drawLine(leftMargin, yPos, leftMargin + pageWidth, yPos, linePaint)
        yPos += 25f

        // Student Info Box
        canvas.drawRoundRect(leftMargin, yPos, leftMargin + pageWidth, yPos + 80f, 8f, 8f, boxPaint)
        val infoX = leftMargin + 15f
        var infoY = yPos + 22f
        
        canvas.drawText("Student Name: ${profile.name}", infoX, infoY, headerPaint)
        infoY += 20f
        canvas.drawText("School: ${profile.school}", infoX, infoY, paint)
        infoY += 18f
        canvas.drawText("Target Exam: ${profile.targetExam}  |  League: ${profile.league}  |  Level: ${profile.level}", infoX, infoY, subtitlePaint)

        yPos += 105f

        // KPI Summary Header
        canvas.drawText("Performance Summary", leftMargin, yPos, headerPaint)
        yPos += 20f

        // 4 KPI Stats in a row
        val colWidth = pageWidth / 4f
        val kpis = listOf(
            "Solved" to "${profile.totalQuestionsAnswered}",
            "Accuracy" to "${profile.overallAccuracy}%",
            "Readiness" to "${profile.examReadinessPercentage}%",
            "Study Days" to "${profile.totalStudyDays} Days"
        )

        kpis.forEachIndexed { index, (label, valStr) ->
            val x = leftMargin + (index * colWidth) + 5f
            canvas.drawRect(x, yPos, x + colWidth - 10f, yPos + 50f, boxPaint)
            
            val valPaint = Paint(headerPaint).apply { textSize = 14f; color = android.graphics.Color.parseColor("#4F46E5") }
            val lblPaint = Paint(subtitlePaint).apply { textSize = 10f }
            
            canvas.drawText(valStr, x + 10f, yPos + 22f, valPaint)
            canvas.drawText(label, x + 10f, yPos + 38f, lblPaint)
        }

        yPos += 70f

        // Subject Mastery Matrix Header
        canvas.drawText("Subject-wise Mastery Breakdown", leftMargin, yPos, headerPaint)
        yPos += 25f

        subjects.forEach { subject ->
            canvas.drawText(subject.name, leftMargin, yPos, paint)
            canvas.drawText("${subject.masteryPercentage}%", leftMargin + 380f, yPos, headerPaint)
            
            // Progress Bar background
            canvas.drawRect(leftMargin, yPos + 6f, leftMargin + 360f, yPos + 16f, boxPaint)
            // Progress bar fill
            val fillWidth = 360f * (subject.masteryPercentage.toFloat() / 100f)
            val fillPaint = Paint().apply {
                color = android.graphics.Color.parseColor("#10B981")
                style = Paint.Style.FILL
            }
            canvas.drawRect(leftMargin, yPos + 6f, leftMargin + fillWidth, yPos + 16f, fillPaint)

            yPos += 32f
        }

        yPos += 20f
        canvas.drawLine(leftMargin, yPos, leftMargin + pageWidth, yPos, linePaint)
        yPos += 30f

        // Footer note
        val footerPaint = Paint(subtitlePaint).apply { textSize = 10f; color = android.graphics.Color.parseColor("#9CA3AF") }
        canvas.drawText("This report is generated automatically by WBBSE Exam Prep App for parents & teachers.", leftMargin, yPos, footerPaint)

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "WBBSE_Student_Report_${System.currentTimeMillis()}.pdf")
        return try {
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }

    fun sharePdf(context: Context, pdfFile: File, isBengali: Boolean) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "ছাত্র-ছাত্রীর প্রোগ্রেস রিপোর্ট (WBBSE)")
            putExtra(Intent.EXTRA_TEXT, "এখানে আমার WBBSE প্রস্তুতি এবং টেস্ট স্কোর রিপোর্ট দেওয়া হলো।")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "রিপোর্ট শেয়ার করুন")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun generateWeeklyParentReportPdf(
        context: Context,
        profile: StudentProfile,
        subjects: List<SubjectItem>,
        weeklyStudyMinutes: Int,
        strongestSubjectName: String,
        weakestSubjectName: String,
        isBengali: Boolean
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val headerBg = Paint().apply {
            color = android.graphics.Color.parseColor("#282282")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val whiteTitle = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 20f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val whiteSub = Paint().apply {
            color = android.graphics.Color.parseColor("#E0E7FF")
            textSize = 11.5f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#1E1B4B")
            textSize = 15f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#1F2937")
            textSize = 13f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#6B7280")
            textSize = 11f
            isAntiAlias = true
        }
        val cardBg = Paint().apply {
            color = android.graphics.Color.parseColor("#F3F4F6")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val barFill = Paint().apply {
            color = android.graphics.Color.parseColor("#10B981")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val accentFill = Paint().apply {
            color = android.graphics.Color.parseColor("#4F46E5")
            textSize = 15f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val left = 36f
        val width = 523f

        // Header banner
        canvas.drawRoundRect(left, 32f, left + width, 112f, 12f, 12f, headerBg)
        canvas.drawText("ExamSaathi — Weekly Parent Progress Report", left + 18f, 64f, whiteTitle)
        val dateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())
        canvas.drawText("Student: ${profile.name.ifBlank { "Student" }}  |  Target: ${profile.targetExam}  |  Date: $dateStr", left + 18f, 88f, whiteSub)

        var y = 138f

        // Weekly KPI Cards
        val colW = width / 4f
        val hoursText = if (weeklyStudyMinutes >= 60) "${weeklyStudyMinutes / 60}h ${weeklyStudyMinutes % 60}m" else "${weeklyStudyMinutes}m"
        val kpis = listOf(
            "Weekly Study" to hoursText,
            "Accuracy" to "${profile.overallAccuracy}%",
            "Daily Streak" to "${profile.currentStreak} Days",
            "Readiness" to "${profile.examReadinessPercentage}%"
        )
        kpis.forEachIndexed { idx, (lbl, v) ->
            val x = left + idx * colW + 4f
            canvas.drawRoundRect(x, y, x + colW - 8f, y + 58f, 8f, 8f, cardBg)
            canvas.drawText(v, x + 10f, y + 26f, accentFill)
            canvas.drawText(lbl, x + 10f, y + 44f, mutedPaint)
        }
        y += 82f

        // Insights Highlight Box
        canvas.drawText("Weekly Highlights & Guidance", left, y, sectionPaint)
        y += 14f
        canvas.drawRoundRect(left, y, left + width, y + 72f, 10f, 10f, cardBg)
        canvas.drawText("Strongest Subject: $strongestSubjectName", left + 14f, y + 24f, bodyPaint)
        canvas.drawText("Needs Extra Revision: $weakestSubjectName", left + 14f, y + 44f, bodyPaint)
        canvas.drawText("School / District: ${profile.school.ifBlank { "-" }} (${profile.district.ifBlank { "West Bengal" }})", left + 14f, y + 62f, mutedPaint)
        y += 96f

        // Subject Mastery Bars
        canvas.drawText("Subject Mastery Overview", left, y, sectionPaint)
        y += 22f
        subjects.take(8).forEach { subject ->
            canvas.drawText(subject.nameEnglish.ifBlank { subject.name }, left, y, bodyPaint)
            canvas.drawText("${subject.masteryPercentage}%", left + 470f, y, sectionPaint)
            canvas.drawRoundRect(left, y + 6f, left + 455f, y + 16f, 5f, 5f, cardBg)
            val fillW = 455f * (subject.masteryPercentage.coerceIn(0, 100) / 100f)
            canvas.drawRoundRect(left, y + 6f, left + fillW, y + 16f, 5f, 5f, barFill)
            y += 34f
        }

        y += 18f
        canvas.drawText("Generated by ExamSaathi App — Share with parents & teachers for weekly exam tracking.", left, y.coerceAtMost(810f), mutedPaint)

        pdfDocument.finishPage(page)
        val file = File(context.cacheDir, "ExamSaathi_Weekly_Parent_Report_${System.currentTimeMillis()}.pdf")
        return try {
            FileOutputStream(file).use { pdfDocument.writeTo(it) }
            pdfDocument.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }

    fun shareWeeklyTextSummary(
        context: Context,
        profile: StudentProfile,
        weeklyStudyMinutes: Int,
        strongestSubject: String,
        weakestSubject: String,
        isBengali: Boolean
    ) {
        val hoursText = if (weeklyStudyMinutes >= 60) {
            "${weeklyStudyMinutes / 60}h ${weeklyStudyMinutes % 60}m"
        } else {
            "${weeklyStudyMinutes}m"
        }
        val text = if (isBengali) {
            """
            📊 ExamSaathi সাপ্তাহিক প্রোগ্রেস রিপোর্ট
            শিক্ষার্থী: ${profile.name.ifBlank { "শিক্ষার্থী" }}
            লক্ষ্য পরীক্ষা: ${profile.targetExam}
            ⏱️ সাপ্তাহিক পড়াশোনা: $hoursText
            🔥 বর্তমান স্ট্রিক: ${profile.currentStreak} দিন
            🎯 সঠিকতার হার: ${profile.overallAccuracy}%
            📈 পরীক্ষার প্রস্তুতি: ${profile.examReadinessPercentage}%
            ⭐ সেরা বিষয়: $strongestSubject
            📌 বেশি মনোযোগ প্রয়োজন: $weakestSubject
            """.trimIndent()
        } else {
            """
            📊 ExamSaathi Weekly Parent Progress Report
            Student: ${profile.name.ifBlank { "Student" }}
            Target Exam: ${profile.targetExam}
            ⏱️ Weekly Study Time: $hoursText
            🔥 Active Streak: ${profile.currentStreak} days
            🎯 Overall Accuracy: ${profile.overallAccuracy}%
            📈 Exam Readiness: ${profile.examReadinessPercentage}%
            ⭐ Strongest Subject: $strongestSubject
            📌 Focus Needed: $weakestSubject
            """.trimIndent()
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(
            sendIntent,
            if (isBengali) "অভিভাবকের সাথে শেয়ার করুন" else "Share Weekly Report"
        )
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
