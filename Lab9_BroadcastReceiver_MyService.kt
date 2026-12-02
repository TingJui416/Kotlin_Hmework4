class MyService : Service() {
    companion object {
        @Volatile
        var isRunning: Boolean = false
    }

    private var timerThread: Thread? = null
    private var h = 0
    private var m = 0
    private var s = 0

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        isRunning = intent?.getBooleanExtra("flag", false) ?: false

        timerThread?.interrupt()
        if (isRunning) {
            timerThread = Thread {
                try {
                    while (!Thread.currentThread().isInterrupted && isRunning) {
                        Thread.sleep(1000L)
                        if (!isRunning) break

                        s++
                        if (s >= 60) {
                            s = 0
                            m++
                            if (m >= 60) {
                                m = 0
                                h++
                            }
                        }

                        val broadcastIntent = Intent("MyMessage").apply {
                            setPackage(packageName)
                            putExtras(Bundle().apply {
                                putInt("H", h)
                                putInt("M", m)
                                putInt("S", s)
                            })
                        }
                        sendBroadcast(broadcastIntent)
                    }
                } catch (_: InterruptedException) {
                    // 正常中斷計時執行緒
                }
            }.apply { start() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        timerThread?.interrupt()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
