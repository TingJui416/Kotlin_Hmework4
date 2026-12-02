class MainActivity : AppCompatActivity() {
    private lateinit var tvClock: TextView
    private lateinit var btnStart: Button
    private var isRunning = false

    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "MyMessage") {
                val h = intent.getIntExtra("H", 0)
                val m = intent.getIntExtra("M", 0)
                val s = intent.getIntExtra("S", 0)
                tvClock.text = String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvClock = findViewById(R.id.tv_clock)
        btnStart = findViewById(R.id.btn_start)

        isRunning = MyService.isRunning
        updateButtonText()

        ContextCompat.registerReceiver(
            this,
            timerReceiver,
            IntentFilter("MyMessage"),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        btnStart.setOnClickListener {
            isRunning = !isRunning
            updateButtonText()
            Toast.makeText(
                this,
                if (isRunning) "計時開始" else "計時暫停",
                Toast.LENGTH_SHORT
            ).show()

            val serviceIntent = Intent(this, MyService::class.java).putExtra("flag", isRunning)
            startService(serviceIntent)
        }
    }

    private fun updateButtonText() {
        btnStart.text = if (isRunning) "暫停" else "開始"
    }

    override fun onDestroy() {
        unregisterReceiver(timerReceiver)
        super.onDestroy()
    }
}
