package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Orphan
import com.example.data.model.SpecialNeedService
import com.example.data.model.UserSession
import com.example.data.model.Notification
import com.example.data.repository.MithaqRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MithaqViewModel(private val repository: MithaqRepository) : ViewModel() {

    // Main navigation enums
    enum class Screen {
        SPLASH,
        AUTH,
        SPONSOR_MAIN,
        DETERMINATION_MAIN
    }

    enum class DonorTab {
        DISCOVERY,
        DASHBOARD,
        MY_SPONSORSHIPS
    }

    enum class DeterminationTab {
        TRANSPORT,
        RESTAURANTS,
        HOTELS
    }

    // UI Navigation State
    private val _currentScreen = MutableStateFlow(Screen.SPLASH)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _activeDonorTab = MutableStateFlow(DonorTab.DISCOVERY)
    val activeDonorTab: StateFlow<DonorTab> = _activeDonorTab.asStateFlow()

    private val _activeDeterminationTab = MutableStateFlow(DeterminationTab.TRANSPORT)
    val activeDeterminationTab: StateFlow<DeterminationTab> = _activeDeterminationTab.asStateFlow()

    // Session State
    val userSession: StateFlow<UserSession?> = repository.userSession
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Orphans state
    val allOrphans: StateFlow<List<Orphan>> = repository.allOrphans
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val mySponsoredOrphans: StateFlow<List<Orphan>> = repository.mySponsoredOrphans
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Specialized services matching user tabs
    val transportationServices: StateFlow<List<SpecialNeedService>> = repository.getServicesByCategory("TRANSPORT")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val restaurantServices: StateFlow<List<SpecialNeedService>> = repository.getServicesByCategory("RESTAURANT")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val hotelServices: StateFlow<List<SpecialNeedService>> = repository.getServicesByCategory("HOTEL")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allNotifications: StateFlow<List<Notification>> = repository.allNotifications
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val unreadNotificationsCount: StateFlow<Int> = repository.unreadNotificationsCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // Active Sponsor Target for dialog
    private val _focusedOrphanForSponsorship = MutableStateFlow<Orphan?>(null)
    val focusedOrphanForSponsorship: StateFlow<Orphan?> = _focusedOrphanForSponsorship.asStateFlow()

    init {
        // Prepare database and seed models if necessary
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
            
            // Auto login tracking to direct users who already signed up previously, or startup clean
            val current = repository.userSession.firstOrNull()
            if (current != null && current.isLoggedIn) {
                if (current.userRole == "DONOR") {
                    _currentScreen.value = Screen.SPONSOR_MAIN
                } else {
                    _currentScreen.value = Screen.DETERMINATION_MAIN
                }
            } else {
                _currentScreen.value = Screen.SPLASH
            }
        }
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun setDonorTab(tab: DonorTab) {
        _activeDonorTab.value = tab
    }

    fun setDeterminationTab(tab: DeterminationTab) {
        _activeDeterminationTab.value = tab
    }

    fun login(username: String, role: String) {
        viewModelScope.launch {
            repository.loginUser(username, role)
            if (role == "DONOR") {
                _currentScreen.value = Screen.SPONSOR_MAIN
                _activeDonorTab.value = DonorTab.DISCOVERY
            } else {
                _currentScreen.value = Screen.DETERMINATION_MAIN
                _activeDeterminationTab.value = DeterminationTab.TRANSPORT
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _currentScreen.value = Screen.AUTH
        }
    }

    // Sponsorship commands
    fun openSponsorshipDialog(orphan: Orphan) {
        _focusedOrphanForSponsorship.value = orphan
    }

    fun closeSponsorshipDialog() {
        _focusedOrphanForSponsorship.value = null
    }

    fun initiateSponsorship(orphanId: Int, type: String, months: Int) {
        viewModelScope.launch {
            repository.sponsorOrphan(orphanId, type, months)
            closeSponsorshipDialog()
        }
    }

    fun renewSponsorship(orphanId: Int, newType: String, newMonths: Int) {
        viewModelScope.launch {
            repository.sponsorOrphan(orphanId, newType, newMonths)
        }
    }

    fun cancelSponsorship(orphanId: Int) {
        viewModelScope.launch {
            // Disconnect/cancel covenant back to database
            viewModelScope.launch {
                repository.sponsorOrphan(orphanId, type = "دراسي", months = 0)
                // We physically update the database state in Room to false
                val allList = allOrphans.value
                val item = allList.find { it.id == orphanId }
                if (item != null) {
                    repository.updateOrphan(item.copy(isSponsoredByMe = false))
                }
            }
        }
    }

    // Notifications Management
    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    fun deleteNotificationById(id: Int) {
        viewModelScope.launch {
            repository.deleteNotificationById(id)
        }
    }

    // Simulator for incoming customized report
    fun simulateIncomingOrphanReport() {
        viewModelScope.launch {
            val sponsored = mySponsoredOrphans.value
            val targetOrphan = if (sponsored.isNotEmpty()) {
                sponsored.random()
            } else {
                allOrphans.value.randomOrNull() ?: Orphan(
                    id = 1,
                    name = "سليمان بلقاسم",
                    age = 7,
                    gender = "MALE",
                    academicStatus = "ممتاز",
                    healthStatus = "مستقر",
                    orphanBio = "سليمان طفل ذكي يحب الحساب.",
                    initialAssessment = "ذكي جدا متميز بالحساب الذهني",
                    isSponsoredByMe = true,
                    sponsorshipType = "كامل",
                    sponsorshipDurationMonths = 12,
                    avatarResName = "boy_1"
                )
            }

            val reportTypes = listOf(
                Triple("ACADEMIC", "تقرير أكاديمي جديد 📝", "نود مشاركتكم التقرير المدرسي لليتيم «${targetOrphan.name}». يظهر تقدماً رائعاً بمعدل 95% وتفاعلاً متميزاً في الأنشطة الطلابية."),
                Triple("HEALTH", "تقرير الرعاية الطبية الفصلي 🩺", "تم استكمال الفحص الدوري الشامل لليتيم «${targetOrphan.name}». الفحوصات الطبية ممتازة ومستويات الفيتامينات والنمو طبيعية تماماً والحمد لله."),
                Triple("LIFE", "تقرير المتابعة الاجتماعية والمعيشية 🏡", "تحديث من المشرف الاجتماعي حول الحالة المعيشية لـ «${targetOrphan.name}». تم توفير كسوة ومستلزمات دراسية جديدة، والطفل في حالة نفسية ممتازة ومليئة بالنشاط والامتنان لك.")
            )

            val chosenReport = reportTypes.random()
            val simulatedNotification = Notification(
                orphanId = targetOrphan.id,
                orphanName = targetOrphan.name,
                title = chosenReport.second,
                message = chosenReport.third,
                type = chosenReport.first,
                isRead = false,
                timestamp = System.currentTimeMillis()
            )

            repository.insertNotifications(listOf(simulatedNotification))
        }
    }
}
