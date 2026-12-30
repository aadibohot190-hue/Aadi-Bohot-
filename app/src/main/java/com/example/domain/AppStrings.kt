package com.example.domain

data class AppStrings(
    val isHindi: Boolean,
    val appName: String = if (isHindi) "गणपति ज्वैलर्स" else "Ganpati Jewellers",
    val tagline: String = if (isHindi) "शुद्धता • विश्वास • परंपरा" else "Purity • Trust • Heritage",
    // Nav
    val navDashboard: String = if (isHindi) "डैशबोर्ड" else "Dashboard",
    val navBilling: String = if (isHindi) "बिलिंग" else "Billing",
    val navInventory: String = if (isHindi) "स्टॉक" else "Inventory",
    val navKhata: String = if (isHindi) "खाता" else "Khata",
    val navMore: String = if (isHindi) "अधिक" else "More",
    // Dashboard
    val totalSales: String = if (isHindi) "कुल बिक्री" else "Total Sales",
    val paymentsReceived: String = if (isHindi) "प्राप्त भुगतान" else "Payments Received",
    val outstandingDue: String = if (isHindi) "कुल बकाया" else "Outstanding Due",
    val totalExpenses: String = if (isHindi) "कुल खर्च" else "Total Expenses",
    val todaysSales: String = if (isHindi) "आज की बिक्री" else "Today's Sales",
    val monthlySales: String = if (isHindi) "मासिक बिक्री" else "Monthly Sales",
    val netProfit: String = if (isHindi) "शुद्ध लाभ" else "Net Profit",
    val liveRates: String = if (isHindi) "आज के भाव" else "Today's Live Rates",
    val recentTransactions: String = if (isHindi) "हाल के लेन-देन" else "Recent Transactions",
    val quickActions: String = if (isHindi) "त्वरित कार्य" else "Quick Actions",
    val editRates: String = if (isHindi) "भाव अपडेट" else "Edit Rates",
    // Modules
    val customers: String = if (isHindi) "ग्राहक" else "Customers",
    val payments: String = if (isHindi) "भुगतान" else "Payments",
    val oldGoldExchange: String = if (isHindi) "पुराना सोना बदलें" else "Old Gold Exchange",
    val reports: String = if (isHindi) "रिपोर्ट्स" else "Reports",
    val security: String = if (isHindi) "सुरक्षा एवं स्टाफ" else "Security & Staff",
    val backupRestore: String = if (isHindi) "बैकअप और रीस्टोर" else "Backup & Restore",
    val shopSettings: String = if (isHindi) "दुकान सेटिंग्स" else "Shop Settings",
    val setupGuide: String = if (isHindi) "सेटअप गाइड" else "Setup Guide",
    // Common
    val save: String = if (isHindi) "सहेजें" else "Save",
    val cancel: String = if (isHindi) "रद्द करें" else "Cancel",
    val delete: String = if (isHindi) "हटाएं" else "Delete",
    val edit: String = if (isHindi) "बदलें" else "Edit",
    val search: String = if (isHindi) "खोजें..." else "Search...",
    val add: String = if (isHindi) "जोड़ें" else "Add",
    val exportPdf: String = if (isHindi) "PDF एक्सपोर्ट" else "Export PDF",
    val exportExcel: String = if (isHindi) "Excel (CSV)" else "Excel (CSV)",
    val shareWhatsApp: String = if (isHindi) "व्हाट्सएप पर भेजें" else "Share on WhatsApp",
    val lowStock: String = if (isHindi) "कम स्टॉक" else "Low Stock",
    val jama: String = if (isHindi) "जमा" else "Jama",
    val udhar: String = if (isHindi) "उधार" else "Udhar",
    val lockApp: String = if (isHindi) "ऐप लॉक करें" else "Lock App",
    val languageLabel: String = if (isHindi) "English" else "हिंदी"
) {
    companion object {
        fun forCode(code: String): AppStrings = AppStrings(isHindi = code == "hi")
    }
}
