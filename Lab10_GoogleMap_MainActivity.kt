class MainActivity : AppCompatActivity(), OnMapReadyCallback {
    private var googleMap: GoogleMap? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            initMap()
            enableMyLocationSafely()
        } else {
            Toast.makeText(this, "未取得定位權限，無法顯示目前位置", Toast.LENGTH_SHORT).show()
            initMap()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (hasLocationPermission()) {
            initMap()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    private fun initMap() {
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    @SuppressLint("MissingPermission")
    private fun enableMyLocationSafely() {
        if (hasLocationPermission()) {
            googleMap?.isMyLocationEnabled = true
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        enableMyLocationSafely()

        val taipei101 = LatLng(25.033611, 121.565000)
        val midPoint = LatLng(25.032728, 121.564137)
        val taipeiStation = LatLng(25.047924, 121.517081)

        addMarker(taipei101, "台北101")
        addMarker(taipeiStation, "台北車站")

        val polyline = map.addPolyline(
            PolylineOptions()
                .add(taipei101, midPoint, taipeiStation)
                .color(Color.BLUE)
        )
        polyline.width = 10f

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(25.034, 121.545), 13f))
    }

    private fun addMarker(position: LatLng, title: String) {
        googleMap?.addMarker(
            MarkerOptions()
                .position(position)
                .title(title)
                .draggable(true)
        )
    }
}
