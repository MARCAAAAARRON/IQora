package com.example.thesissense

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.bumptech.glide.Glide
import com.example.thesissense.ThesisCompletionScheduler
import com.example.thesissense.notifications.NotificationScheduler
import com.example.thesissense.utils.LoadingDialog
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class MainMenuActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var cardAITipBubble: View
    private lateinit var tvFloatingTip: TextView
    private lateinit var imgFloatingTutor: ImageView
    private lateinit var tvHeroStatsLeft: TextView
    private lateinit var tvHeroStatsRight: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var notificationRunnable: Runnable? = null
    
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val motivationalQuotes = listOf(
        "Believe in your ability — your thesis is your story.",
        "Small steps lead to big results.",
        "You are smarter than your doubts.",
        "Courage begins with showing up.",
        "Your future self will thank you for not giving up."
    )

    private val thesisTips = listOf(
        "Write 10 minutes a day — consistency beats perfection.",
        "Always back your claims with credible sources.",
        "Create an outline before writing any chapter.",
        "Avoid long paragraphs — clarity is key.",
        "Always save backup copies of your work."
    )

    private val defenseTips = listOf(
        "Practice your script 3–5 times.",
        "Know your research — that gives confidence.",
        "Speak slowly and clearly.",
        "Maintain eye contact with your panel.",
        "Take a breath before answering questions."
    )

    private fun getRandomMessage(): String {
        val allMessages = motivationalQuotes + thesisTips + defenseTips
        return allMessages.random()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        // ⭐ ENABLE DAILY NOTIFICATION (9AM)
        NotificationScheduler.scheduleDailyNotification(this)
        
        // ⭐ ENABLE THESIS COMPLETION REMINDERS (6PM)
        ThesisCompletionScheduler.scheduleThesisReminders(this)

        // ⭐ RECEIVE USER DATA FROM LOGIN
        val userEmail = intent.getStringExtra("user_email") ?: FirebaseAuth.getInstance().currentUser?.email ?: "Unknown Email"
        var userName = intent.getStringExtra("user_name") ?: "Researcher"
        val userUID = intent.getStringExtra("user_uid") ?: FirebaseAuth.getInstance().currentUser?.uid ?: ""

        // ⭐ SETUP TOOLBAR
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // ⭐ SETUP DRAWER & NAV VIEW
        drawerLayout = findViewById(R.id.drawerLayout)
        val navView = findViewById<NavigationView>(R.id.nav_view)

        // ⭐ SETUP FLOATING TUTOR & TIP BUBBLE
        cardAITipBubble = findViewById(R.id.cardAITipBubble)
        tvFloatingTip = findViewById(R.id.tvFloatingTip)
        imgFloatingTutor = findViewById(R.id.imgFloatingTutor)
        val btnCloseBubble = findViewById<ImageView>(R.id.btnCloseBubble)
        
        startNotificationRotation()
        
        // Tutor Click Behavior: Toggle the bubble with animation
        imgFloatingTutor.setOnClickListener {
            toggleBubbleVisibility()
        }
        
        // Bubble Click Behavior (Go to AI Chat)
        cardAITipBubble.setOnClickListener {
            trackAISession(userUID, "AI Chat")
            openFeature(AIChatActivity::class.java, "Launching AI mentor...")
        }

        // Close Button Behavior
        btnCloseBubble.setOnClickListener {
            animateBubbleVisibility(false)
        }
        
        // ⭐ SETUP STATISTICS VIEWS
        tvHeroStatsLeft = findViewById(R.id.tvHeroStatsLeft)
        tvHeroStatsRight = findViewById(R.id.tvHeroStatsRight)
        
        // Load user statistics
        loadUserStatistics(userUID)

        // ⭐ HEADER VIEW
        val headerView = navView.getHeaderView(0)
        val txtHeaderName = headerView.findViewById<TextView>(R.id.header_user_name)
        val txtHeaderEmail = headerView.findViewById<TextView>(R.id.header_user_email)
        val headerProfile = headerView.findViewById<ImageView>(R.id.header_profile_image)

        // ⭐ SET HEADER USER DATA (initial values)
        txtHeaderName.text = userName
        txtHeaderEmail.text = userEmail
        loadUserAvatar(userUID, headerProfile)

        // ⭐ HERO AVATAR (beside greeting)
        val imgHeroAvatar = findViewById<ImageView?>(R.id.imgHeroAvatar)
        if (imgHeroAvatar != null) {
            loadUserAvatar(userUID, imgHeroAvatar)
        }

        val tvGreeting = findViewById<TextView?>(R.id.tvHomeGreeting)
        val tvSubtitle = findViewById<TextView?>(R.id.tvHeroSubtitle)
        tvGreeting?.text = "Hi, $userName 👋"
        tvSubtitle?.text = "Let's craft your next thesis milestone today."

        // ⭐ LOAD REAL NAME FROM FIREBASE (fixes missing name from SplashActivity)
        if (userUID.isNotEmpty()) {
            firestore.collection("users").document(userUID).get()
                .addOnSuccessListener { snapshot ->
                    val dbName = snapshot.getString("name")
                    if (!dbName.isNullOrEmpty()) {
                        userName = dbName
                        txtHeaderName.text = dbName
                        tvGreeting?.text = "Hi, $dbName 👋"
                        tvSubtitle?.text = "Let's craft your next thesis milestone today, $dbName."
                    }
                }
        }

        findViewById<Button?>(R.id.btnQuickAI)?.setOnClickListener {
            trackAISession(userUID, "AI Chat")
            openFeature(AIChatActivity::class.java, "Launching AI mentor...")
        }

        // ⭐ HEADER CLICK (GO TO PROFILE)
        headerView.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("user_uid", userUID)
            intent.putExtra("user_email", userEmail)
            intent.putExtra("user_name", userName)
            startActivity(intent)

            drawerLayout.closeDrawer(GravityCompat.START)
        }

        // ⭐ DRAWER TOGGLE (hamburger icon)
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.open_drawer, R.string.close_drawer
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // ⭐ NAVIGATION MENU SELECT
        navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    intent.putExtra("user_uid", userUID)
                    intent.putExtra("user_email", userEmail)
                    intent.putExtra("user_name", userName)
                    startActivity(intent)
                }

                R.id.nav_group -> {
                    startActivity(Intent(this, GroupManagementActivity::class.java))
                }

                R.id.nav_settings ->
                    startActivity(Intent(this, SettingsActivity::class.java))

                R.id.nav_saved ->
                    startActivity(Intent(this, SavedDocumentsActivity::class.java))

                R.id.nav_about ->
                    startActivity(Intent(this, AboutActivity::class.java))

                R.id.nav_logout -> {
                    AlertDialog.Builder(this)
                        .setTitle("Log Out")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Log Out") { _, _ ->
                            // Sign out from Firebase
                            auth.signOut()
                            
                            // Go to login screen and clear all activities
                            val intent = Intent(this, LoginActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            }

            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        // ⭐ FEATURE CARD ROUTING (Dashboard: 3 featured + More)
        setCardClick(R.id.cardTopicGen, TopicGeneratorActivity::class.java, "Topic Generator", userUID)
        setCardClick(R.id.cardTitleCreator, TitleCreatorActivity::class.java, "Title Creator", userUID)
        
        // My Group card
        findViewById<View?>(R.id.cardMyGroup)?.setOnClickListener {
            startActivity(Intent(this, GroupManagementActivity::class.java))
        }

        // ⭐ MORE BUTTON → TOOLS ACTIVITY
        findViewById<View?>(R.id.cardMore)?.setOnClickListener {
            startActivity(Intent(this, ToolsActivity::class.java))
        }

        // ⭐ BACK BUTTON (CLOSE DRAWER FIRST)
        onBackPressedDispatcher.addCallback(this) {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                finish()
            }
        }

        // ⭐ BOTTOM NAVIGATION
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_bottom_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_bottom_home -> {
                    // Already on dashboard
                    true
                }
                R.id.nav_bottom_chat -> {
                    // Navigate to Group Chat directly.
                    // Important: We need the Group ID to open chat.
                    // We will first check if the user is in a group
                    openGroupChatIfAvailable(userUID)
                    true
                }
                R.id.nav_bottom_profile -> {
                    val profileIntent = Intent(this, ProfileActivity::class.java)
                    profileIntent.putExtra("user_uid", userUID)
                    profileIntent.putExtra("user_email", userEmail)
                    profileIntent.putExtra("user_name", userName)
                    startActivity(profileIntent)
                    true
                }
                else -> false
            }
        }
    }

    private fun openFeature(target: Class<*>, message: String = "Opening feature...") {
        val loadingDialog = LoadingDialog(this)
        loadingDialog.show(message)

        Handler(Looper.getMainLooper()).postDelayed({
            loadingDialog.dismiss()
            startActivity(Intent(this, target))
        }, 800)
    }

    // ⭐ UNIVERSAL CARD CLICK HANDLER WITH SPLASH
    private fun setCardClick(id: Int, target: Class<*>, activityName: String, userUID: String) {
        findViewById<View?>(id)?.setOnClickListener {
            // Track AI session
            trackAISession(userUID, activityName)
            openFeature(target)
        }
    }

    private fun startNotificationRotation() {
        notificationRunnable = object : Runnable {
            override fun run() {
                tvFloatingTip.text = getRandomMessage()
                handler.postDelayed(this, 60000) // Update every 1 minute
            }
        }
        notificationRunnable?.let { handler.post(it) }
    }
    
    private fun loadUserStatistics(userUID: String) {
        if (userUID.isEmpty()) {
            tvHeroStatsLeft.text = "0 this week"
            tvHeroStatsRight.text = "0 saved"
            return
        }
        
        // Get current week start (Monday)
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val daysFromMonday = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - Calendar.MONDAY
        
        calendar.add(Calendar.DAY_OF_YEAR, -daysFromMonday)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val weekStart = calendar.time
        
        // Count AI sessions this week
        firestore.collection("users")
            .document(userUID)
            .collection("ai_sessions")
            .whereGreaterThanOrEqualTo("timestamp", weekStart)
            .get()
            .addOnSuccessListener { sessions ->
                val count = sessions.size()
                tvHeroStatsLeft.text = "$count this week"
            }
            .addOnFailureListener {
                tvHeroStatsLeft.text = "0 this week"
            }
        
        // Count saved documents (chapters)
        firestore.collection("users")
            .document(userUID)
            .collection("documents")
            .get()
            .addOnSuccessListener { documents ->
                val count = documents.size()
                tvHeroStatsRight.text = "$count saved"
            }
            .addOnFailureListener {
                tvHeroStatsRight.text = "0 saved"
            }
    }
    
    private fun trackAISession(userUID: String, activityName: String) {
        if (userUID.isEmpty()) return
        
        val sessionData = hashMapOf(
            "activity" to activityName,
            "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
            "userId" to userUID
        )
        
        firestore.collection("users")
            .document(userUID)
            .collection("ai_sessions")
            .add(sessionData)
    }

    private fun toggleBubbleVisibility() {
        if (cardAITipBubble.visibility == View.VISIBLE) {
            animateBubbleVisibility(false)
        } else {
            animateBubbleVisibility(true)
        }
    }

    private fun animateBubbleVisibility(show: Boolean) {
        if (show) {
            cardAITipBubble.visibility = View.VISIBLE
            cardAITipBubble.alpha = 0f
            cardAITipBubble.scaleX = 0f
            cardAITipBubble.scaleY = 0f
            cardAITipBubble.pivotX = cardAITipBubble.width.toFloat()
            cardAITipBubble.pivotY = cardAITipBubble.height.toFloat()

            cardAITipBubble.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300)
                .setInterpolator(android.view.animation.OvershootInterpolator())
                .start()
        } else {
            cardAITipBubble.animate()
                .alpha(0f)
                .scaleX(0f)
                .scaleY(0f)
                .setDuration(250)
                .withEndAction {
                    cardAITipBubble.visibility = View.GONE
                }
                .start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        notificationRunnable?.let { handler.removeCallbacks(it) }
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh user avatar when returning to main menu
        val userUID = intent.getStringExtra("user_uid") ?: ""
        val navView = findViewById<NavigationView>(R.id.nav_view)
        val headerView = navView.getHeaderView(0)
        val headerProfile = headerView.findViewById<ImageView>(R.id.header_profile_image)
        loadUserAvatar(userUID, headerProfile)
        
        // ⭐ RESET BOTTOM NAVIGATION (Fixes highlight bug when returning from Chat/Profile)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_bottom_home
    }
    
    private fun loadUserAvatar(userUID: String, headerProfile: ImageView) {
        if (userUID.isEmpty()) return
        
        firestore.collection("users").document(userUID).get()
            .addOnSuccessListener { snapshot ->
                val profileImageUrl = snapshot.getString("profileImage")
                
                if (!profileImageUrl.isNullOrEmpty()) {
                    if (profileImageUrl.startsWith("avatar")) {
                        // Avatar-based image
                        loadAvatar(profileImageUrl, headerProfile)
                    } else if (profileImageUrl.startsWith("http")) {
                        // URL-based image
                        Glide.with(this@MainMenuActivity)
                            .load(profileImageUrl)
                            .placeholder(R.drawable.ic_profile)
                            .error(R.drawable.ic_profile)
                            .circleCrop()
                            .into(headerProfile)
                    } else {
                        // Unknown format - show default
                        headerProfile.setImageResource(R.drawable.ic_profile)
                    }
                } else {
                    // No profile image - show default
                    headerProfile.setImageResource(R.drawable.ic_profile)
                }
            }
            .addOnFailureListener {
                // Error loading profile image - show default
                headerProfile.setImageResource(R.drawable.ic_profile)
            }
    }
    
    private fun loadAvatar(avatarId: String, imageView: ImageView) {
        imageView.clearColorFilter()
        
        val avatarDrawable = when (avatarId) {
            "avatar1" -> R.drawable.avatar_1
            "avatar2" -> R.drawable.avatar_2
            "avatar3" -> R.drawable.avatar_3
            "avatar4" -> R.drawable.avatar_4
            "avatar5" -> R.drawable.avatar_5
            "avatar6" -> R.drawable.avatar_6
            "avatar7" -> R.drawable.avatar_7
            "avatar8" -> R.drawable.avatar_8
            "avatar9" -> R.drawable.avatar_9
            "avatar10" -> R.drawable.avatar_10
            "avatar11" -> R.drawable.avatar_11
            "avatar12" -> R.drawable.avatar_12
            else -> R.drawable.ic_person
        }
        
        imageView.setImageResource(avatarDrawable)
    }

    private fun openGroupChatIfAvailable(userUID: String) {
        val loadingDialog = LoadingDialog(this)
        loadingDialog.show("Connecting to chat...")

        firestore.collection("groups")
            .whereArrayContains("memberUids", userUID)
            .get()
            .addOnSuccessListener { snapshot ->
                loadingDialog.dismiss()
                if (snapshot.isEmpty) {
                    // User is not in a group, redirect them to Group Management to create/join one
                    Toast.makeText(this, "You must join a group first!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, GroupManagementActivity::class.java))
                } else {
                    // User is in a group, open the chat
                    val groupDoc = snapshot.documents[0]
                    val groupId = groupDoc.id
                    val intent = Intent(this, GroupChatActivity::class.java)
                    intent.putExtra("GROUP_ID", groupId)
                    startActivity(intent)
                }
            }
            .addOnFailureListener {
                loadingDialog.dismiss()
                Toast.makeText(this, "Failed to load group data", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, GroupManagementActivity::class.java))
            }
    }
}
