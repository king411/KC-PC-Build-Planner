package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.InrFormatter
import com.example.core.IntentActions
import com.example.data.DefaultRateList
import com.example.data.KingDatabase
import com.example.data.PartEntity
import com.example.data.QuoteEntity
import com.example.data.QuoteLineItem
import com.example.data.RateListCsvManager
import com.example.data.ShopSettings
import com.example.data.ShopSettingsRepository
import com.example.domain.CustomerBuildRequest
import com.example.domain.GeminiBuildPlanner
import com.example.domain.PlannedBuildOption
import com.example.domain.QuotePdfGenerator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "MainViewModel"

enum class PrimaryTab(val label: String) {
    PLAN("Plan PC"),
    HISTORY("History"),
    ADMIN("Admin"),
}

sealed interface AppScreen {
    data object MainTabs : AppScreen
    data object BuildResults : AppScreen
    data class QuoteDetail(val quote: QuoteEntity) : AppScreen
}

sealed interface PlanUiState {
    data object Idle : PlanUiState
    data object Loading : PlanUiState
    data class Success(val options: List<PlannedBuildOption>, val request: CustomerBuildRequest) : PlanUiState
    data class Error(val message: String) : PlanUiState
}

data class PlannerFormState(
    val customerName: String = "",
    val customerMobile: String = "",
    val useCase: String = "Gaming",
    val customUseNote: String = "",
    val budgetInr: Int = 65000,
    val budgetText: String = "65000",
    val preferredBrand: String = "Any",
    val needMonitor: Boolean = true,
    val needKeyboardMouse: Boolean = true,
    val needUps: Boolean = false,
    val needWifi: Boolean = false,
    val needWindows: Boolean = false,
    val formError: String? = null,
) {
    fun toRequest(): CustomerBuildRequest = CustomerBuildRequest(
        customerName = customerName.trim(),
        customerMobile = customerMobile.trim(),
        useCase = useCase,
        customUseNote = if (useCase == "Custom") customUseNote.trim() else "",
        budgetInr = budgetInr.coerceIn(15000, 300000),
        preferredBrand = preferredBrand,
        needMonitor = needMonitor,
        needKeyboardMouse = needKeyboardMouse,
        needUps = needUps,
        needWifi = needWifi,
        needWindows = needWindows,
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = KingDatabase.getInstance(application)
    private val partDao = db.partDao()
    private val quoteDao = db.quoteDao()
    private val settingsRepo = ShopSettingsRepository(application)
    private val aiPlanner = GeminiBuildPlanner()

    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    private val _activeTab = MutableStateFlow(PrimaryTab.PLAN)
    val activeTab: StateFlow<PrimaryTab> = _activeTab.asStateFlow()

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.MainTabs)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _formState = MutableStateFlow(PlannerFormState())
    val formState: StateFlow<PlannerFormState> = _formState.asStateFlow()

    private val _planUiState = MutableStateFlow<PlanUiState>(PlanUiState.Idle)
    val planUiState: StateFlow<PlanUiState> = _planUiState.asStateFlow()

    private val _selectedTierIndex = MutableStateFlow(1) // Default to Recommended
    val selectedTierIndex: StateFlow<Int> = _selectedTierIndex.asStateFlow()

    // Cached saved quotes per tier in the current AI result so PDF/WhatsApp/Save reuse the same KC-Q-XXXX number
    private val _savedQuotesByTier = MutableStateFlow<Map<String, QuoteEntity>>(emptyMap())
    val savedQuotesByTier: StateFlow<Map<String, QuoteEntity>> = _savedQuotesByTier.asStateFlow()

    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    val quotesHistory: StateFlow<List<QuoteEntity>> = _historyQuery
        .flatMapLatest { q ->
            if (q.isBlank()) quoteDao.observeAll() else quoteDao.search(q.trim())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allParts: StateFlow<List<PartEntity>> = partDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shopSettings: StateFlow<ShopSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShopSettings())

    private val _adminUnlocked = MutableStateFlow(false)
    val adminUnlocked: StateFlow<Boolean> = _adminUnlocked.asStateFlow()

    private val _adminPinError = MutableStateFlow<String?>(null)
    val adminPinError: StateFlow<String?> = _adminPinError.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun dismissSplash() {
        _showSplash.value = false
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun postToast(msg: String) {
        _toastMessage.value = msg
    }

    fun selectTab(tab: PrimaryTab) {
        _activeTab.value = tab
        _currentScreen.value = AppScreen.MainTabs
    }

    fun navigateBack(): Boolean {
        return when (_currentScreen.value) {
            AppScreen.BuildResults -> {
                _currentScreen.value = AppScreen.MainTabs
                true
            }
            is AppScreen.QuoteDetail -> {
                _currentScreen.value = AppScreen.MainTabs
                true
            }
            AppScreen.MainTabs -> false
        }
    }

    fun openQuoteDetail(quote: QuoteEntity) {
        _currentScreen.value = AppScreen.QuoteDetail(quote)
    }

    // --- Customer Form ---
    fun updateCustomerName(value: String) {
        _formState.update { it.copy(customerName = value, formError = null) }
    }

    fun updateCustomerMobile(value: String) {
        val filtered = value.filter { it.isDigit() || it == '+' || it == ' ' }.take(15)
        _formState.update { it.copy(customerMobile = filtered, formError = null) }
    }

    fun updateUseCase(value: String) {
        _formState.update { it.copy(useCase = value, formError = null) }
    }

    fun updateCustomUseNote(value: String) {
        _formState.update { it.copy(customUseNote = value) }
    }

    fun updateBudgetSlider(value: Float) {
        val rounded = ((value / 2500f).toInt() * 2500).coerceIn(15000, 300000)
        _formState.update { it.copy(budgetInr = rounded, budgetText = rounded.toString(), formError = null) }
    }

    fun updateBudgetText(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(6)
        val parsed = digits.toIntOrNull()
        val clamped = parsed?.coerceIn(15000, 300000) ?: _formState.value.budgetInr
        _formState.update { it.copy(budgetText = digits, budgetInr = clamped, formError = null) }
    }

    fun setBudgetPreset(amount: Int) {
        val clamped = amount.coerceIn(15000, 300000)
        _formState.update { it.copy(budgetInr = clamped, budgetText = clamped.toString(), formError = null) }
    }

    fun updatePreferredBrand(brand: String) {
        _formState.update { it.copy(preferredBrand = brand) }
    }

    fun toggleMonitor() = _formState.update { it.copy(needMonitor = !it.needMonitor) }
    fun toggleKeyboardMouse() = _formState.update { it.copy(needKeyboardMouse = !it.needKeyboardMouse) }
    fun toggleUps() = _formState.update { it.copy(needUps = !it.needUps) }
    fun toggleWifi() = _formState.update { it.copy(needWifi = !it.needWifi) }
    fun toggleWindows() = _formState.update { it.copy(needWindows = !it.needWindows) }

    fun selectTier(index: Int) {
        _selectedTierIndex.value = index
    }

    // --- Gemini AI Build Planning ---
    fun submitPlanRequest() {
        val current = _formState.value
        val name = current.customerName.trim()
        val mobileDigits = InrFormatter.sanitizeIndianMobile(current.customerMobile)

        if (name.isBlank()) {
            _formState.update { it.copy(formError = "Please enter customer name (Naam daalein)") }
            return
        }
        if (mobileDigits.length < 10) {
            _formState.update { it.copy(formError = "Please enter a valid 10-digit mobile number") }
            return
        }
        val budgetVal = current.budgetText.toIntOrNull() ?: current.budgetInr
        if (budgetVal < 15000 || budgetVal > 300000) {
            _formState.update { it.copy(formError = "Budget must be between ₹15,000 and ₹3,00,000") }
            return
        }
        if (current.useCase == "Custom" && current.customUseNote.trim().isBlank()) {
            _formState.update { it.copy(formError = "Please describe what you need the PC for") }
            return
        }

        _formState.update { it.copy(budgetInr = budgetVal, budgetText = budgetVal.toString(), formError = null) }
        val request = _formState.value.toRequest()
        _currentScreen.value = AppScreen.BuildResults
        runAiPlanner(request)
    }

    fun retryAiPlan() {
        runAiPlanner(_formState.value.toRequest())
    }

    private fun runAiPlanner(request: CustomerBuildRequest) {
        _planUiState.value = PlanUiState.Loading
        _savedQuotesByTier.value = emptyMap()
        viewModelScope.launch {
            try {
                val inStock = withContext(Dispatchers.IO) { partDao.getInStockOnce() }
                val settings = settingsRepo.getCurrent()
                val options = withContext(Dispatchers.IO) {
                    aiPlanner.generatePlans(request, inStock, settings)
                }
                val recIdx = options.indexOfFirst { it.tier.equals("Recommended", ignoreCase = true) }
                    .takeIf { it >= 0 } ?: (options.size / 2).coerceAtLeast(0)
                _selectedTierIndex.value = recIdx
                _planUiState.value = PlanUiState.Success(options, request)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI build planner timed out", e)
                _planUiState.value = PlanUiState.Error(
                    "AI response timed out. Please check your internet and tap Retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI build planner failed", e)
                _planUiState.value = PlanUiState.Error(
                    e.localizedMessage ?: "Could not generate PC builds. Check internet & retry."
                )
            }
        }
    }

    // --- Quote Save / PDF / WhatsApp ---
    private suspend fun ensureQuoteSaved(option: PlannedBuildOption, request: CustomerBuildRequest): QuoteEntity {
        val existing = _savedQuotesByTier.value[option.tier]
        if (existing != null) return existing

        val settings = settingsRepo.getCurrent()
        val now = System.currentTimeMillis()
        val validTill = now + settings.quoteValidityDays * 24L * 60L * 60L * 1000L
        val quoteNumber = settingsRepo.allocateNextQuoteNumber()

        val quote = QuoteEntity(
            quoteNumber = quoteNumber,
            createdAtMillis = now,
            validTillMillis = validTill,
            customerName = request.customerName,
            customerMobile = request.customerMobile,
            useCase = request.useCase,
            customUseNote = request.customUseNote,
            budgetInr = request.budgetInr,
            preferredBrand = request.preferredBrand,
            tierLabel = option.tier,
            itemsJson = QuoteLineItem.listToJson(option.items),
            compatibilityOk = option.compatibility.isCompatible,
            compatibilitySummary = option.compatibility.summaryText,
            subtotalInr = option.subtotalInr,
            assemblyChargeInr = option.assemblyChargeInr,
            gstEnabled = option.gstEnabled,
            gstPercent = option.gstPercent,
            gstAmountInr = option.gstAmountInr,
            grandTotalInr = option.grandTotalInr,
            termsSnapshot = settings.termsText,
            buildNote = option.summaryHinglish,
        )
        val id = withContext(Dispatchers.IO) { quoteDao.insert(quote) }
        val saved = quote.copy(id = id)
        _savedQuotesByTier.update { it + (option.tier to saved) }
        return saved
    }

    fun saveCurrentBuild(option: PlannedBuildOption, request: CustomerBuildRequest) {
        viewModelScope.launch {
            val saved = ensureQuoteSaved(option, request)
            postToast("Quote ${saved.quoteNumber} saved in History")
        }
    }

    fun downloadPdfForBuild(context: Context, option: PlannedBuildOption, request: CustomerBuildRequest) {
        viewModelScope.launch {
            val saved = ensureQuoteSaved(option, request)
            downloadPdfForQuote(context, saved)
        }
    }

    fun downloadPdfForQuote(context: Context, quote: QuoteEntity) {
        viewModelScope.launch {
            try {
                val (file, savedToDownloads) = withContext(Dispatchers.IO) {
                    QuotePdfGenerator.generateAndSave(context, quote)
                }
                val message = if (savedToDownloads) {
                    "PDF saved to Downloads/KingComputerQuotes/${quote.quoteNumber}.pdf"
                } else {
                    "PDF ready: ${quote.quoteNumber}.pdf"
                }
                postToast(message)
                IntentActions.openPdf(context, file)
            } catch (e: Exception) {
                Log.e(TAG, "PDF generation failed", e)
                postToast("PDF error: ${e.localizedMessage ?: "Failed to create PDF"}")
            }
        }
    }

    fun sharePdfForQuote(context: Context, quote: QuoteEntity) {
        viewModelScope.launch {
            try {
                val (file, _) = withContext(Dispatchers.IO) {
                    QuotePdfGenerator.generateAndSave(context, quote)
                }
                IntentActions.sharePdf(context, file, quote.quoteNumber)
            } catch (e: Exception) {
                Log.e(TAG, "PDF share failed", e)
                postToast("Could not share PDF: ${e.localizedMessage}")
            }
        }
    }

    fun shareWhatsAppForBuild(context: Context, option: PlannedBuildOption, request: CustomerBuildRequest) {
        viewModelScope.launch {
            val saved = ensureQuoteSaved(option, request)
            IntentActions.shareQuoteOnWhatsApp(context, saved)
        }
    }

    // --- History ---
    fun updateHistoryQuery(query: String) {
        _historyQuery.value = query
    }

    fun deleteQuote(quote: QuoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            quoteDao.delete(quote)
            withContext(Dispatchers.Main) {
                postToast("Deleted ${quote.quoteNumber}")
                if ((_currentScreen.value as? AppScreen.QuoteDetail)?.quote?.id == quote.id) {
                    _currentScreen.value = AppScreen.MainTabs
                }
            }
        }
    }

    // --- Admin PIN & Rate List CRUD ---
    fun verifyAdminPin(pin: String) {
        viewModelScope.launch {
            val currentPin = settingsRepo.getCurrent().adminPin
            if (pin.trim() == currentPin) {
                _adminUnlocked.value = true
                _adminPinError.value = null
            } else {
                _adminPinError.value = "Incorrect PIN. Try again."
            }
        }
    }

    fun lockAdmin() {
        _adminUnlocked.value = false
        _adminPinError.value = null
    }

    fun savePart(part: PartEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val enriched = part.copy(
                socket = part.socket?.takeIf { it.isNotBlank() } ?: RateListCsvManager.inferSocket(part.name),
                ramType = part.ramType?.takeIf { it.isNotBlank() } ?: RateListCsvManager.inferRamType(part.name, part.category),
                wattage = part.wattage ?: RateListCsvManager.inferWattage(part.name, part.category),
                formFactor = part.formFactor?.takeIf { it.isNotBlank() } ?: RateListCsvManager.inferFormFactor(part.name, part.category),
            )
            if (enriched.id == 0L) partDao.insert(enriched) else partDao.update(enriched)
            withContext(Dispatchers.Main) {
                postToast("Saved ${enriched.name}")
            }
        }
    }

    fun togglePartStock(part: PartEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            partDao.update(part.copy(inStock = !part.inStock))
        }
    }

    fun deletePart(part: PartEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            partDao.delete(part)
            withContext(Dispatchers.Main) {
                postToast("Deleted ${part.name}")
            }
        }
    }

    fun resetDefaultRateList() {
        viewModelScope.launch(Dispatchers.IO) {
            partDao.deleteAll()
            partDao.insertAll(DefaultRateList.parts)
            withContext(Dispatchers.Main) {
                postToast("Restored default King Computer rate list")
            }
        }
    }

    fun exportCsvToUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val csv = RateListCsvManager.exportToCsv(allParts.value)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
                withContext(Dispatchers.Main) {
                    postToast("Exported ${allParts.value.size} items to CSV")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    postToast("Export failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun importCsvFromUri(context: Context, uri: Uri, replaceExisting: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val csvText = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                } ?: ""
                val result = RateListCsvManager.importFromCsv(csvText)
                if (result.parts.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        postToast("No valid parts found in CSV file")
                    }
                    return@launch
                }
                if (replaceExisting) partDao.deleteAll()
                partDao.insertAll(result.parts)
                withContext(Dispatchers.Main) {
                    val skipNote = if (result.skippedRows > 0) " (${result.skippedRows} skipped)" else ""
                    postToast("Imported ${result.parts.size} parts$skipNote")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    postToast("Import failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun saveShopSettings(
        assemblyCharge: Int,
        gstEnabled: Boolean,
        gstPercent: Int,
        validityDays: Int,
        termsText: String,
    ) {
        viewModelScope.launch {
            settingsRepo.updateSettings(assemblyCharge, gstEnabled, gstPercent, validityDays, termsText)
            postToast("Settings saved")
        }
    }

    fun changeAdminPin(newPin: String) {
        val clean = newPin.filter { it.isDigit() }
        if (clean.length < 4) {
            postToast("PIN must be at least 4 digits")
            return
        }
        viewModelScope.launch {
            settingsRepo.updateAdminPin(clean)
            postToast("Admin PIN updated")
        }
    }
}
