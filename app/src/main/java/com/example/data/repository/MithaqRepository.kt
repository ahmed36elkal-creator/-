package com.example.data.repository

import com.example.data.dao.MithaqDao
import com.example.data.model.Orphan
import com.example.data.model.SpecialNeedService
import com.example.data.model.UserSession
import com.example.data.model.Notification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class MithaqRepository(private val dao: MithaqDao) {

    val userSession: Flow<UserSession?> = dao.getUserSessionFlow()
    val allOrphans: Flow<List<Orphan>> = dao.getAllOrphansFlow()
    val mySponsoredOrphans: Flow<List<Orphan>> = dao.getMySponsoredOrphansFlow()
    val allNotifications: Flow<List<Notification>> = dao.getAllNotificationsFlow()
    val unreadNotificationsCount: Flow<Int> = dao.getUnreadNotificationsCountFlow()

    fun getServicesByCategory(category: String): Flow<List<SpecialNeedService>> {
        return dao.getServicesByCategoryFlow(category)
    }

    suspend fun loginUser(username: String, role: String) {
        val session = UserSession(id = 1, isLoggedIn = true, username = username, userRole = role)
        dao.saveUserSession(session)
    }

    suspend fun logout() {
        dao.clearUserSession()
    }

    suspend fun sponsorOrphan(orphanId: Int, type: String, months: Int) {
        dao.updateOrphanSponsorship(orphanId, isSponsored = true, type = type, months = months)
        // Insert a success notification for sponsoring this orphan
        val dummyName = when (orphanId) {
            1 -> "سليمان بلقاسم"
            2 -> "فاطمة الزهراء بن بوزيد"
            3 -> "يزيد مخلوفي"
            4 -> "أميرة حداد"
            else -> "اليتيم"
        }
        val notif = Notification(
            orphanId = orphanId,
            orphanName = dummyName,
            title = "تم تفعيل كفالة «$dummyName» بنجاح",
            message = "شكراً لمساهمتك الكريمة. تم تفعيل الكفالة بنوع ($type) لمدة $months شهرًا. سنقوم بإبلاغك بتقرير حالة اليتيم دورياً بصورة تلقائية في هذا القسم.",
            type = "LIFE"
        )
        dao.insertNotifications(listOf(notif))
    }

    suspend fun updateOrphan(orphan: Orphan) {
        dao.updateOrphan(orphan)
    }

    suspend fun markNotificationAsRead(id: Int) {
        dao.markNotificationAsRead(id)
    }

    suspend fun markAllNotificationsAsRead() {
        dao.markAllNotificationsAsRead()
    }

    suspend fun deleteNotificationById(id: Int) {
        dao.deleteNotificationById(id)
    }

    suspend fun insertNotifications(notifications: List<Notification>) {
        dao.insertNotifications(notifications)
    }

    // Seeding initial database data if blank
    suspend fun checkAndSeedDatabase() {
        val orphans = dao.getAllOrphansFlow().firstOrNull() ?: emptyList()
        if (orphans.isEmpty()) {
            val defaultOrphans = listOf(
                Orphan(
                    name = "سليمان بلقاسم",
                    age = 7,
                    gender = "MALE",
                    academicStatus = "متفوق دراسياً - يحفظ 5 أجزاء من القرآن الكريِم",
                    healthStatus = "مستقر وحالة صحية جيدة، رعاية وقائية",
                    orphanBio = "سليمان يحب الرياضيات والقرآن، ويحلم بأن يصبح مهندساً يخدم وطنه الجزائر. يعيش مع والدته بعد وفاة والده.",
                    initialAssessment = "ملتزم دراسياً وذكي جداً في الحساب الذهني.",
                    isSponsoredByMe = true,
                    sponsorshipType = "دراسي",
                    sponsorshipDurationMonths = 12,
                    academicProgressHistory = "70,72,80,85,92,96",
                    healthProgressHistory = "85,86,88,90,92,95",
                    avatarResName = "boy_1"
                ),
                Orphan(
                    name = "فاطمة الزهراء بن بوزيد",
                    age = 9,
                    gender = "FEMALE",
                    academicStatus = "متميزة في اللغات والعلوم الأدبية",
                    healthStatus = "تحتاج رعاية بصرية ومتابعة دورية للنظر",
                    orphanBio = "فاطمة فتاة ذكية شغوفة بالقصص وكتابتها وتطمح لرفع راية الجزائر بالخارج. بعد فقدان معيلها، تأثرت دراستها، لكنها عادت الآن بكل تفوق وشغف.",
                    initialAssessment = "مستوى لغوي متميز وتجيد التعبير وصياغة الحكايات.",
                    isSponsoredByMe = true,
                    sponsorshipType = "صحي",
                    sponsorshipDurationMonths = 6,
                    academicProgressHistory = "62,65,70,78,85,90",
                    healthProgressHistory = "50,55,60,70,82,89",
                    avatarResName = "girl_1"
                ),
                Orphan(
                    name = "يزيد مخلوفي",
                    age = 5,
                    gender = "MALE",
                    academicStatus = "مستواه متقدّم في المرحلة التحضيرية",
                    healthStatus = "مستقر ومستمر بالفحوصات الوقائية الأساسية",
                    orphanBio = "يزيد طفل مرح واجتماعي للغاية يحب الألعاب التركيبية والرسم. تفقده أسرته مقومات الحياة الكريمة.",
                    initialAssessment = "يمتلك مهارات تطورية جيدة جداً لجيله وتركيز ذهني لافت.",
                    isSponsoredByMe = false,
                    sponsorshipType = "رعاية كاملة",
                    sponsorshipDurationMonths = 12,
                    academicProgressHistory = "78,80,82,85,89,92",
                    healthProgressHistory = "90,91,92,93,94,95",
                    avatarResName = "boy_2"
                ),
                Orphan(
                    name = "أميرة حداد",
                    age = 8,
                    gender = "FEMALE",
                    academicStatus = "الأولى على دفعتها في دراسة العلوم والتجربة",
                    healthStatus = "تعاني من حساسية صدرية وتحتاج بخاخات دورية",
                    orphanBio = "أميرة فتاة هادئة ومثابرة وذات ذوق رفيع. تأمل أن تكون طبيبة لمعالجة الأطفال بالجزائر من الأمراض الصدرية.",
                    initialAssessment = "تمتلك التزاماً حديدياً بالدراسة وحضور الحصص التفاعلية الصباحية.",
                    isSponsoredByMe = false,
                    sponsorshipType = "شامل",
                    sponsorshipDurationMonths = 24,
                    academicProgressHistory = "85,88,90,91,95,98",
                    healthProgressHistory = "40,45,55,70,78,85",
                    avatarResName = "girl_2"
                )
            )
            dao.insertOrphans(defaultOrphans)
        }

        // Seed Services
        val services = dao.getServicesByCategoryFlow("TRANSPORT").firstOrNull() ?: emptyList()
        if (services.isEmpty()) {
            val defaultServices = listOf(
                // Transportation
                SpecialNeedService(
                    category = "TRANSPORT",
                    name = "رضا بلقاضي",
                    details = "فان هيونداي H1 - مجهز برافعة هيدروليكية بالكامل ومنحدرات آمنة مريحة جداً للكراسي الحركية والكهربائية.",
                    rating = 4.9,
                    distanceKm = 2.4,
                    isAvailable = true,
                    locationName = "على بعد 5 دقائق"
                ),
                SpecialNeedService(
                    category = "TRANSPORT",
                    name = "أمين براهيمي",
                    details = "تويوتا هايس - مجهزة بمثبتات أرضية متطورة للكراسي المتحركة ومساند أمان وحزام ثلاثي الأوتاد.",
                    rating = 4.8,
                    distanceKm = 1.8,
                    isAvailable = true,
                    locationName = "على بعد 3 دقائق"
                ),
                SpecialNeedService(
                    category = "TRANSPORT",
                    name = "أسعد بن مهيدي",
                    details = "جمس يوكن XL - مهيأ لذوي الإعاقات البصرية مع توجيه صوتي كامل ومساعد الصعود والنزول.",
                    rating = 4.7,
                    distanceKm = 5.2,
                    isAvailable = false,
                    locationName = "على بعد 15 دقيقة (مشغول)"
                ),

                // Restaurants
                SpecialNeedService(
                    category = "RESTAURANT",
                    name = "مطعم البركة الأصيل",
                    details = "مسببات وصول ممتازة: مجهز تماماً بمنحدرات واسعة عند المداخل، دورات مياه مصممة للكراسي، دعم كامل ومتميز بلغة الإشارة وفريق ودود مستعد للمساعدة.",
                    rating = 4.9,
                    distanceKm = 1.1,
                    isAvailable = true,
                    locationName = "شارع ديدوش مراد - الجزائر"
                ),
                SpecialNeedService(
                    category = "RESTAURANT",
                    name = "كافيه النخبة والقهوة المختصة",
                    details = "طاولات عريضة قابلة لتعديل الارتفاع تناسب الكراسي المتحركة بكافة المقاسات، قوائم طعام مطبوعة بطريقة برايل وممرات دائرية فسيحة خالية من المعوقات.",
                    rating = 4.6,
                    distanceKm = 3.5,
                    isAvailable = true,
                    locationName = "حي حيدرة - الجزائر"
                ),

                // Hotels
                SpecialNeedService(
                    category = "HOTEL",
                    name = "فندق قصر ميثاق الفندقي",
                    details = "غرف فندقية متطورة مجهزة بالكامل لأصحاب الهمم، أسرّة تحكم كهربائية، أزرار استغاثة بمستوى منخفض، مصاعد ذات إرشاد صوتي ذكي ومضيء ومواقف مخصصة.",
                    rating = 5.0,
                    distanceKm = 4.2,
                    isAvailable = true,
                    locationName = "حي الأبيار - الجزائر"
                ),
                SpecialNeedService(
                    category = "HOTEL",
                    name = "أجنحة العطاء الفندقية",
                    details = "مرافق ممتازة تضم حمامات مجهزة بقضبان معدنية وتنبيهات حريق ضوئية وصوتية للدمج الكامل ومداخل بدون درجات من مواقف السيارات المعززة.",
                    rating = 4.8,
                    distanceKm = 6.0,
                    isAvailable = true,
                    locationName = "نهج أول نوفمبر - وهران"
                )
            )
            dao.insertServices(defaultServices)
        }

        // Seed default Notifications
        val notifications = dao.getAllNotificationsFlow().firstOrNull() ?: emptyList()
        if (notifications.isEmpty()) {
            val defaultNotifs = listOf(
                Notification(
                    orphanId = 1,
                    orphanName = "سليمان بلقاسم",
                    title = "تقرير دراسي جديد متوفر 📚",
                    message = "تم رفع التقرير التحصيلي والدراسي لشهر مايو 2026. سليمان حصل على العلامة الكاملة في مادة الرياضيات وحَفِظَ نصف جزء إضافي من سورة الكهف، تزامناً مع دعمه بالمنهج التعليمي الفردي المستمر.",
                    type = "ACADEMIC",
                    isRead = false,
                    timestamp = System.currentTimeMillis() - 3600000 // 1 hour ago
                ),
                Notification(
                    orphanId = 2,
                    orphanName = "فاطمة الزهراء بن بوزيد",
                    title = "تقرير صحي ومتابعة نظر 👓",
                    message = "مرحباً كفيلنا الكريم، تم استكمال فحص النظر الدوري لفاطمة الزهراء وتم تأمين وتخصيص نظارتها الطبية الجديدة لمساعدتها على مواصلة قراءة كتبها وشغفها بكل سهولة.",
                    type = "HEALTH",
                    isRead = false,
                    timestamp = System.currentTimeMillis() - 86400000 // 1 day ago
                ),
                Notification(
                    orphanId = 1,
                    orphanName = "سليمان بلقاسم",
                    title = "تقرير المتابعة الطبية الوقائية 🩺",
                    message = "تمت الفحوصات الطبية الدورية وصرف المكملات الغذائية للطفل سليمان بلقاسم، وصحته والحمد لله ممتازة ونموه يسير بالمعدل الإيجابي السليم.",
                    type = "HEALTH",
                    isRead = true,
                    timestamp = System.currentTimeMillis() - 172800000 // 2 days ago
                )
            )
            dao.insertNotifications(defaultNotifs)
        }
    }
}
