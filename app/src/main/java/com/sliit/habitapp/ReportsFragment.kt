package com.sliit.habitapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.sliit.habitapp.data.WellnessDatabase
import com.sliit.habitapp.reporting.ReportGenerator
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ReportsFragment : Fragment() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnGenerateWeekly: MaterialButton
    private lateinit var btnGenerateMonthly: MaterialButton
    private lateinit var btnExportCSV: MaterialButton
    private lateinit var btnExportJSON: MaterialButton
    private lateinit var btnBackupData: MaterialButton
    private lateinit var tvNoReports: TextView
    
    private lateinit var wellnessDatabase: WellnessDatabase
    private lateinit var reportGenerator: ReportGenerator
    private lateinit var reportsAdapter: ReportsAdapter
    private val reportsList = mutableListOf<ReportItem>()
    
    companion object {
        private const val STORAGE_PERMISSION_CODE = 100
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_reports, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupDatabase()
        setupRecyclerView()
        loadExistingReports()
        setupClickListeners()
    }
    
    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.recyclerView)
        btnGenerateWeekly = view.findViewById(R.id.btnGenerateWeekly)
        btnGenerateMonthly = view.findViewById(R.id.btnGenerateMonthly)
        btnExportCSV = view.findViewById(R.id.btnExportCSV)
        btnExportJSON = view.findViewById(R.id.btnExportJSON)
        btnBackupData = view.findViewById(R.id.btnBackupData)
        tvNoReports = view.findViewById(R.id.tvNoReports)
    }
    
    private fun setupDatabase() {
        wellnessDatabase = WellnessDatabase(requireContext())
        reportGenerator = ReportGenerator(requireContext())
    }
    
    private fun setupRecyclerView() {
        reportsAdapter = ReportsAdapter(reportsList) { report ->
            openReport(report)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = reportsAdapter
    }
    
    private fun setupClickListeners() {
        btnGenerateWeekly.setOnClickListener {
            generateWeeklyReport()
        }
        
        btnGenerateMonthly.setOnClickListener {
            generateMonthlyReport()
        }
        
        btnExportCSV.setOnClickListener {
            exportToCSV()
        }
        
        btnExportJSON.setOnClickListener {
            exportToJSON()
        }
        
        btnBackupData.setOnClickListener {
            backupAllData()
        }
    }
    
    private fun generateWeeklyReport() {
        if (!checkStoragePermission()) return
        
        val calendar = Calendar.getInstance()
        val endDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val startDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
        
        try {
            val data = wellnessDatabase.exportAllData()
            val reportFile = reportGenerator.generateWeeklyReport(startDate, endDate, data)
            
            val reportItem = ReportItem(
                id = UUID.randomUUID().toString(),
                title = "Weekly Report - $startDate to $endDate",
                type = ReportType.WEEKLY,
                fileName = reportFile.name,
                filePath = reportFile.absolutePath,
                createdAt = System.currentTimeMillis(),
                fileSize = reportFile.length()
            )
            
            reportsList.add(0, reportItem)
            reportsAdapter.notifyItemInserted(0)
            updateEmptyState()
            
            showSuccessMessage("Weekly report generated successfully!")
            
        } catch (e: Exception) {
            showErrorMessage("Failed to generate weekly report: ${e.message}")
        }
    }
    
    private fun generateMonthlyReport() {
        if (!checkStoragePermission()) return
        
        val calendar = Calendar.getInstance()
        val month = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.time)
        
        try {
            val data = wellnessDatabase.exportAllData()
            val reportFile = reportGenerator.generateMonthlyReport(month, data)
            
            val reportItem = ReportItem(
                id = UUID.randomUUID().toString(),
                title = "Monthly Report - $month",
                type = ReportType.MONTHLY,
                fileName = reportFile.name,
                filePath = reportFile.absolutePath,
                createdAt = System.currentTimeMillis(),
                fileSize = reportFile.length()
            )
            
            reportsList.add(0, reportItem)
            reportsAdapter.notifyItemInserted(0)
            updateEmptyState()
            
            showSuccessMessage("Monthly report generated successfully!")
            
        } catch (e: Exception) {
            showErrorMessage("Failed to generate monthly report: ${e.message}")
        }
    }
    
    private fun exportToCSV() {
        if (!checkStoragePermission()) return
        
        try {
            val data = wellnessDatabase.exportAllData()
            val csvFile = reportGenerator.exportToCSV(data)
            
            val reportItem = ReportItem(
                id = UUID.randomUUID().toString(),
                title = "CSV Export - ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}",
                type = ReportType.CSV,
                fileName = csvFile.name,
                filePath = csvFile.absolutePath,
                createdAt = System.currentTimeMillis(),
                fileSize = csvFile.length()
            )
            
            reportsList.add(0, reportItem)
            reportsAdapter.notifyItemInserted(0)
            updateEmptyState()
            
            showSuccessMessage("CSV export completed successfully!")
            
        } catch (e: Exception) {
            showErrorMessage("Failed to export CSV: ${e.message}")
        }
    }
    
    private fun exportToJSON() {
        if (!checkStoragePermission()) return
        
        try {
            val data = wellnessDatabase.exportAllData()
            val jsonFile = reportGenerator.exportToJSON(data)
            
            val reportItem = ReportItem(
                id = UUID.randomUUID().toString(),
                title = "JSON Export - ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}",
                type = ReportType.JSON,
                fileName = jsonFile.name,
                filePath = jsonFile.absolutePath,
                createdAt = System.currentTimeMillis(),
                fileSize = jsonFile.length()
            )
            
            reportsList.add(0, reportItem)
            reportsAdapter.notifyItemInserted(0)
            updateEmptyState()
            
            showSuccessMessage("JSON export completed successfully!")
            
        } catch (e: Exception) {
            showErrorMessage("Failed to export JSON: ${e.message}")
        }
    }
    
    private fun backupAllData() {
        if (!checkStoragePermission()) return
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Backup All Data")
            .setMessage("This will create a complete backup of all your wellness data. Continue?")
            .setPositiveButton("Backup") { _, _ ->
                try {
                    val data = wellnessDatabase.exportAllData()
                    val jsonFile = reportGenerator.exportToJSON(data)
                    
                    val reportItem = ReportItem(
                        id = UUID.randomUUID().toString(),
                        title = "Complete Backup - ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())}",
                        type = ReportType.BACKUP,
                        fileName = jsonFile.name,
                        filePath = jsonFile.absolutePath,
                        createdAt = System.currentTimeMillis(),
                        fileSize = jsonFile.length()
                    )
                    
                    reportsList.add(0, reportItem)
                    reportsAdapter.notifyItemInserted(0)
                    updateEmptyState()
                    
                    showSuccessMessage("Complete backup created successfully!")
                    
                } catch (e: Exception) {
                    showErrorMessage("Failed to create backup: ${e.message}")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun openReport(report: ReportItem) {
        val intent = Intent(Intent.ACTION_VIEW)
        val uri = Uri.fromFile(File(report.filePath))
        
        when (report.type) {
            ReportType.CSV -> intent.setDataAndType(uri, "text/csv")
            ReportType.JSON -> intent.setDataAndType(uri, "application/json")
            else -> intent.setDataAndType(uri, "text/plain")
        }
        
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        
        try {
            startActivity(intent)
        } catch (e: Exception) {
            showErrorMessage("No app available to open this file type")
        }
    }
    
    private fun loadExistingReports() {
        // Load existing reports from the documents directory
        val documentsDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        if (documentsDir?.exists() == true) {
            val files = documentsDir.listFiles()?.filter { 
                it.name.contains("wellness") || it.name.contains("report")
            } ?: emptyList()
            
            files.forEach { file ->
                val type = when {
                    file.name.contains("weekly") -> ReportType.WEEKLY
                    file.name.contains("monthly") -> ReportType.MONTHLY
                    file.name.contains("backup") -> ReportType.BACKUP
                    file.name.endsWith(".csv") -> ReportType.CSV
                    file.name.endsWith(".json") -> ReportType.JSON
                    else -> ReportType.OTHER
                }
                
                val reportItem = ReportItem(
                    id = UUID.randomUUID().toString(),
                    title = file.nameWithoutExtension,
                    type = type,
                    fileName = file.name,
                    filePath = file.absolutePath,
                    createdAt = file.lastModified(),
                    fileSize = file.length()
                )
                
                reportsList.add(reportItem)
            }
            
            reportsList.sortByDescending { it.createdAt }
            reportsAdapter.notifyDataSetChanged()
        }
        
        updateEmptyState()
    }
    
    private fun updateEmptyState() {
        tvNoReports.visibility = if (reportsList.isEmpty()) View.VISIBLE else View.GONE
    }
    
    private fun checkStoragePermission(): Boolean {
        return if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                STORAGE_PERMISSION_CODE
            )
            false
        } else {
            true
        }
    }
    
    private fun showSuccessMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
    
    private fun showErrorMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
    
    data class ReportItem(
        val id: String,
        val title: String,
        val type: ReportType,
        val fileName: String,
        val filePath: String,
        val createdAt: Long,
        val fileSize: Long
    )
    
    enum class ReportType(val displayName: String) {
        WEEKLY("Weekly Report"),
        MONTHLY("Monthly Report"),
        CSV("CSV Export"),
        JSON("JSON Export"),
        BACKUP("Complete Backup"),
        OTHER("Other")
    }
}
