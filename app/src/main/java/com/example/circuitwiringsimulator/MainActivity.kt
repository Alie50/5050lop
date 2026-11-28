package com.example.circuitwiringsimulator

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var circuitView: CircuitView
    private lateinit var txtStatus: TextView

    // أزرار المكونات
    private lateinit var btnBattery: Button
    private lateinit var btnResistor: Button
    private lateinit var btnLed: Button
    private lateinit var btnSwitch: Button
    private lateinit var btnGround: Button
    private lateinit var btnWire: Button

    // أزرار التحكم
    private lateinit var btnSimulate: Button
    private lateinit var btnStop: Button
    private lateinit var btnClear: Button
    private lateinit var btnWireMode: Button
    private lateinit var btnSave: Button
    private lateinit var btnLoad: Button

    // خيارات الوضع
    private lateinit var radioPlace: RadioButton
    private lateinit var radioWire: RadioButton
    private lateinit var radioSelect: RadioButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        circuitView = findViewById(R.id.circuitView)
        txtStatus = findViewById(R.id.txtStatus)

        btnBattery = findViewById(R.id.btnComponentBattery)
        btnResistor = findViewById(R.id.btnComponentResistor)
        btnLed = findViewById(R.id.btnComponentLed)
        btnSwitch = findViewById(R.id.btnComponentSwitch)
        btnGround = findViewById(R.id.btnComponentGround)
        btnWire = findViewById(R.id.btnComponentWire)

        btnSimulate = findViewById(R.id.btnSimulate)
        btnStop = findViewById(R.id.btnStop)
        btnClear = findViewById(R.id.btnClear)
        btnWireMode = findViewById(R.id.btnWireMode)
        btnSave = findViewById(R.id.btnSave)
        btnLoad = findViewById(R.id.btnLoad)

        radioPlace = findViewById(R.id.radioPlace)
        radioWire = findViewById(R.id.radioWire)
        radioSelect = findViewById(R.id.radioSelect)

        setupListeners()
        setupCircuitViewCallbacks()
    }

    private fun setupListeners() {
        btnBattery.setOnClickListener { setComponent(ComponentType.BATTERY, btnBattery) }
        btnResistor.setOnClickListener { setComponent(ComponentType.RESISTOR, btnResistor) }
        btnLed.setOnClickListener { setComponent(ComponentType.LED, btnLed) }
        btnSwitch.setOnClickListener { setComponent(ComponentType.SWITCH, btnSwitch) }
        btnGround.setOnClickListener { setComponent(ComponentType.GROUND, btnGround) }
        btnWire.setOnClickListener { setComponent(ComponentType.WIRE, btnWire) }

        btnSimulate.setOnClickListener {
            circuitView.toggleSimulation()
            btnSimulate.isEnabled = !circuitView.isSimulating
            btnStop.isEnabled = circuitView.isSimulating
        }
        btnStop.setOnClickListener {
            circuitView.toggleSimulation()
            btnSimulate.isEnabled = !circuitView.isSimulating
            btnStop.isEnabled = circuitView.isSimulating
        }
        btnClear.setOnClickListener {
            circuitView.clearAll()
            btnSimulate.isEnabled = true
            btnStop.isEnabled = false
        }
        btnWireMode.setOnClickListener {
            circuitView.setMode(CircuitView.Mode.WIRE)
            radioWire.isChecked = true
            txtStatus.text = getString(R.string.mode_wire)
        }
        btnSave.setOnClickListener { saveCircuit() }
        btnLoad.setOnClickListener { loadCircuit() }

        val modeGroup: RadioGroup = findViewById(R.id.modeGroup)
        modeGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radioPlace -> {
                    circuitView.setMode(CircuitView.Mode.PLACE)
                    txtStatus.text = getString(R.string.mode_place)
                }
                R.id.radioWire -> {
                    circuitView.setMode(CircuitView.Mode.WIRE)
                    txtStatus.text = getString(R.string.mode_wire)
                }
                R.id.radioSelect -> {
                    circuitView.setMode(CircuitView.Mode.SELECT)
                    txtStatus.text = getString(R.string.mode_select)
                }
            }
        }
    }

    private fun setupCircuitViewCallbacks() {
        circuitView.onCircuitChanged = { }
        circuitView.onStatusUpdate = { status ->
            runOnUiThread { txtStatus.text = status }
        }
    }

    private fun setComponent(type: ComponentType, button: Button) {
        circuitView.setComponentType(type)
        circuitView.setMode(CircuitView.Mode.PLACE)
        radioPlace.isChecked = true
        txtStatus.text = getComponentName(type)

        listOf(btnBattery, btnResistor, btnLed, btnSwitch, btnGround, btnWire)
            .forEach { it.alpha = 0.6f }
        button.alpha = 1f
    }

    private fun getComponentName(type: ComponentType): String = when (type) {
        ComponentType.BATTERY -> getString(R.string.tooltip_battery)
        ComponentType.RESISTOR -> getString(R.string.tooltip_resistor)
        ComponentType.LED -> getString(R.string.tooltip_led)
        ComponentType.SWITCH -> getString(R.string.tooltip_switch)
        ComponentType.GROUND -> getString(R.string.tooltip_ground)
        ComponentType.WIRE -> getString(R.string.tooltip_wire)
    }

    // ==================== حفظ وتحميل الدائرة ====================

    private fun saveCircuit() {
        val json = buildCircuitJson()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE),
                1001
            )
            return
        }

        doSave(json)
    }

    private fun buildCircuitJson(): String {
        val root = JSONObject()
        root.put("name", "circuit_${System.currentTimeMillis()}")
        root.put("createdAt", System.currentTimeMillis())

        val compsArray = JSONArray()
        circuitView.components.forEach { c ->
            val obj = JSONObject()
            obj.put("id", c.id)
            obj.put("type", c.type.name)
            obj.put("x", c.position.x)
            obj.put("y", c.position.y)
            obj.put("state", c.state.name)
            obj.put("label", c.label)
            obj.put("rotation", c.rotation)
            obj.put("switchOn", c.switchOn)
            compsArray.put(obj)
        }
        root.put("components", compsArray)

        val wiresArray = JSONArray()
        circuitView.wires.forEach { w ->
            val obj = JSONObject()
            obj.put("id", w.id)
            obj.put("startX", w.start.x)
            obj.put("startY", w.start.y)
            obj.put("endX", w.end.x)
            obj.put("endY", w.end.y)
            obj.put("connectedComponentId", w.connectedComponentId ?: JSONObject.NULL)
            wiresArray.put(obj)
        }
        root.put("wires", wiresArray)

        return root.toString(2)
    }

    private fun doSave(json: String) {
        val fileName = "circuit_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"

        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/json")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: run {
            Toast.makeText(this, "فشل في إنشاء ملف الحفظ", Toast.LENGTH_SHORT).show()
            return
        }

        contentResolver.openOutputStream(uri)?.use { output ->
            output.write(json.toByteArray())
            Toast.makeText(this, "تم حفظ الدائرة في التنزيلات", Toast.LENGTH_SHORT).show()
        } ?: run {
            Toast.makeText(this, "فشل في فتح ملف الحفظ", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadCircuit() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            setType("application/json")
        }
        activityResultLauncher.launch(intent)
    }

    private val activityResultLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult

            contentResolver.openInputStream(uri)?.use { input ->
                val json = input.bufferedReader().readText()
                try {
                    val root = JSONObject(json)
                    val compsArray = root.getJSONArray("components")
                    val wiresArray = root.getJSONArray("wires")

                    val newComponents = mutableListOf<CircuitComponent>()
                    for (i in 0 until compsArray.length()) {
                        val obj = compsArray.getJSONObject(i)
                        val type = ComponentType.valueOf(obj.getString("type"))
                        val state = ComponentState.valueOf(obj.getString("state"))
                        val comp = CircuitComponent(
                            id = obj.getString("id"),
                            type = type,
                            position = PointF(obj.getFloat("x"), obj.getFloat("y")),
                            state = state,
                            label = obj.optString("label", ""),
                            rotation = obj.toFloat("rotation"),
                            switchOn = obj.optBoolean("switchOn", false)
                        )
                        newComponents.add(comp)
                    }

                    val newWires = mutableListOf<CircuitWire>()
                    for (i in 0 until wiresArray.length()) {
                        val obj = wiresArray.getJSONObject(i)
                        val wire = CircuitWire(
                            id = obj.getString("id"),
                            start = PointF(obj.getFloat("startX"), obj.getFloat("startY")),
                            end = PointF(obj.getFloat("endX"), obj.getFloat("endY")),
                            connectedComponentId = if (obj.isNull("connectedComponentId")) null else obj.getString("connectedComponentId")
                        )
                        newWires.add(wire)
                    }

                    circuitView.components = newComponents
                    circuitView.wires = newWires
                    circuitView.selectedComponentId = null
                    circuitView.invalidate()
                    circuitView.onCircuitChanged?.invoke()
                    txtStatus.text = "تم تحميل: ${root.optString("name", "غير معروفة")}"
                    Toast.makeText(this, "تم تحميل الدائرة بنجاح", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "فشل في تحميل الدائرة: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            if (grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                // استخدم آخر JSON محفوظ - نحتاج إعادة بنائه
                saveCircuit()
            } else {
                Toast.makeText(this, "الأذونات مطلوبة للحفظ", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

// إضافة ملحق لـ toFloat على JSONObject
private fun JSONObject.toFloat(key: String): Float {
    return optDouble(key).toFloat()
}
