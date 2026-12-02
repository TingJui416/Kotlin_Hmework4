class MyService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val launchRunnable = Runnable {
        val intent = Intent(this, MainActivity2::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
        stopSelf()
    }

    override fun onCreate() {
        super.onCreate()
        handler.postDelayed(launchRunnable, 5000L)
    }

    override fun onDestroy() {
        handler.removeCallbacks(launchRunnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
