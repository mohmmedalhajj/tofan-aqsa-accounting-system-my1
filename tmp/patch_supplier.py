import re

filepath = "/app/src/main/java/com/example/ui/screens/SupplierScreen.kt"

with open(filepath, "r", encoding="utf-8") as f:
    code = f.read()

# Replace the header column
code = code.replace(
    'headers.add("رقم الحوالة أو الإيداع مع الملاحظات")',
    'headers.add("رقم الحوالة أو الإيداع")\n                                 headers.add("الملاحظات")'
)

# Prepare the replacement for the row mapping details
old_block = """                                    val transferDetails = buildString {
                                        if (purchase.transferNumber.isNotEmpty()) {
                                            append("رقم الحوالة: ${purchase.transferNumber}\\n")
                                        }
                                        if (purchase.bankName.isNotEmpty()) {
                                            append("البنك: ${purchase.bankName}\\n")
                                        }
                                        val notesPart = purchase.paymentMethod.substringAfter(" - ", "").ifEmpty {
                                            purchase.paymentMethod.substringAfter(" | سداد: ", "")
                                        }
                                        if (notesPart.isNotEmpty()) {
                                            append("ملاحظة: $notesPart")
                                        }
                                        if (purchase.transferNumber.isEmpty() && purchase.bankName.isEmpty() && notesPart.isEmpty()) {
                                            append("-")
                                        }
                                    }.trim()"""

new_block = """                                    val demarCell = buildString {
                                        val parts = mutableListOf<String>()
                                        if (purchase.demarYer > 0.0) {
                                            val typeSuffix = if (purchase.demarTypeYer.isNotEmpty()) " (${purchase.demarTypeYer})" else ""
                                            parts.add("يمني: ${Helpers.formatWithCurrency(purchase.demarYer, "ريال يمني")}$typeSuffix")
                                        }
                                        if (purchase.demarSar > 0.0) {
                                            val typeSuffix = if (purchase.demarTypeSar.isNotEmpty()) " (${purchase.demarTypeSar})" else ""
                                            parts.add("سعودي: ${Helpers.formatWithCurrency(purchase.demarSar, "ريال سعودي")}$typeSuffix")
                                        }
                                        if (parts.isEmpty()) {
                                            append("-")
                                        } else {
                                            append(parts.joinToString("\\n"))
                                        }
                                    }

                                    val transferNoCell = buildString {
                                        val parts = mutableListOf<String>()
                                        if (purchase.demarNumberYer.isNotEmpty()) {
                                            parts.add("يمني: ${purchase.demarNumberYer}")
                                        }
                                        if (purchase.demarNumberSar.isNotEmpty()) {
                                            parts.add("سعودي: ${purchase.demarNumberSar}")
                                        }
                                        if (parts.isEmpty() && purchase.transferNumber.isNotEmpty()) {
                                            parts.add(purchase.transferNumber)
                                        }
                                        if (parts.isEmpty()) {
                                            append("-")
                                        } else {
                                            append(parts.joinToString("\\n"))
                                        }
                                    }

                                    val notesCell = buildString {
                                        if (purchase.bankName.isNotEmpty()) {
                                            append("البنك: ${purchase.bankName}\\n")
                                        }
                                        val notesPart = purchase.paymentMethod.substringAfter(" - ", "").ifEmpty {
                                            purchase.paymentMethod.substringAfter(" | سداد: ", "")
                                        }.trim()
                                        if (notesPart.isNotEmpty()) {
                                            append(notesPart)
                                        }
                                        if (isEmpty()) {
                                            append("-")
                                        }
                                    }.trim()"""

# We also need to replace the old demarCell declaration:
old_demar_cell_block = """                                    val demarCell = if (purchase.demarSar > 0.0) {
                                        "حوالة سعودي:\\n${Helpers.formatWithCurrency(purchase.demarSar, "ريال سعودي")}\\n(يعادل: ${Helpers.formatWithCurrency(purchase.demarYer, "ريال يمني")})"
                                    } else if (purchase.demarYer > 0.0) {
                                        "إيداع يمني:\\n${Helpers.formatWithCurrency(purchase.demarYer, "ريال يمني")}"
                                    } else {
                                        "-"
                                    }"""

# Since new_block already declares demarCell, we can replace old_demar_cell_block with empty string, or we can replace the entire segment from `val transferDetails = ...` to the end of rowCells mapping.
# Let's do the exact target replacement.

# Let's do step-by-step replacements in python:
code = code.replace(old_block, new_block)
code = code.replace(old_demar_cell_block, "")

# Now replace the rowCells mapping list:
old_row_cells = """                                    val rowCells = mutableListOf<String>()
                                    rowCells.add(Helpers.formatDateTo29June2026(purchase.date)) // 1. التاريخ
                                    rowCells.add(demarCell) // 2. ضمار صافي البيعة لليوم
                                    rowCells.add(transferDetails) // 3. رقم الحوالة مع الملاحظة
                                    rowCells.add(typeStr) // 4. نوع العملية
                                    rowCells.add(if (purchase.totalAmount == 0.0) "-" else totalCell) // 5. القيمة الإجمالية
                                    rowCells.add(paidCell) // 6. المبلغ المسدد
                                    if (hasReturns) {
                                        rowCells.add(returnCell) // 7. المسترد
                                    }
                                    if (hasRemainingDebt) {
                                        rowCells.add(debtCell) // 8. الآجل المتبقي
                                    }"""

new_row_cells = """                                    val rowCells = mutableListOf<String>()
                                    rowCells.add(Helpers.formatDateTo29June2026(purchase.date)) // 1. التاريخ
                                    rowCells.add(demarCell) // 2. ضمار صافي البيعة لليوم
                                    rowCells.add(transferNoCell) // 3. رقم الحوالة أو الإيداع
                                    rowCells.add(notesCell) // 4. الملاحظات
                                    rowCells.add(typeStr) // 5. نوع العملية
                                    rowCells.add(if (purchase.totalAmount == 0.0) "-" else totalCell) // 6. القيمة الإجمالية
                                    rowCells.add(paidCell) // 7. المبلغ المسدد
                                    if (hasReturns) {
                                        rowCells.add(returnCell) // 8. المسترد
                                    }
                                    if (hasRemainingDebt) {
                                        rowCells.add(debtCell) // 9. الآجل المتبقي
                                    }"""

code = code.replace(old_row_cells, new_row_cells)

with open(filepath, "w", encoding="utf-8") as f:
    f.write(code)

print("SUCCESS")
