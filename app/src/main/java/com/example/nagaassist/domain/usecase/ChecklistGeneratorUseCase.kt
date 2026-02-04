package com.example.nagaassist.domain.usecase

import com.example.nagaassist.domain.model.Requirement

class ChecklistGeneratorUseCase {
    
    fun generatePrintableChecklist(
        programName: String,
        requirements: List<Requirement>
    ): String {
        val builder = StringBuilder()
        
        builder.appendLine("=".repeat(50))
        builder.appendLine("NAGA ASSIST - REQUIREMENTS CHECKLIST")
        builder.appendLine("=".repeat(50))
        builder.appendLine()
        builder.appendLine("Program: $programName")
        builder.appendLine("Date: ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date())}")
        builder.appendLine()
        builder.appendLine("REQUIRED DOCUMENTS:")
        builder.appendLine("-".repeat(50))
        
        requirements.forEachIndexed { index, requirement ->
            val checkBox = "[ ]"
            builder.appendLine("$checkBox ${index + 1}. ${requirement.documentName}")
            if (requirement.description.isNotEmpty()) {
                builder.appendLine("   ${requirement.description}")
            }
            builder.appendLine()
        }
        
        builder.appendLine("=".repeat(50))
        builder.appendLine("Note: Please check all items before going to the health center.")
        builder.appendLine("=".repeat(50))
        
        return builder.toString()
    }
}

