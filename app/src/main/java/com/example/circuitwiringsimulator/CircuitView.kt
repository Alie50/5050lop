package com.example.circuitwiringsimulator

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat

/**
 * العرض الرئيسي لمحاكاة الدوائر الكهربائية.
 * يتعامل مع الرسم، السحب والإفلات، توصيل الأسلاك، والتفاعل باللمس.
 */
class CircuitView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val wirePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val selectionPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // حالة التطبيق
    var components: MutableList<CircuitComponent> = mutableListOf()
    var wires: MutableList<CircuitWire> = mutableListOf()

    var currentMode: Mode = Mode.PLACE
    var selectedComponentType: ComponentType = ComponentType.BATTERY
    var isSimulating: Boolean = false

    // حالة اللمس
    private var draggingComponentId: String? = null
    private var dragOffset = PointF()
    private var wireStartPoint: PointF? = null
    private var wireEndPoint: PointF? = null
    private var wireStartComponentId: String? = null
    private var wireStartTerminalId: String? = null
    var selectedComponentId: String? = null

    // listener للإشارة إلى تغيير الحالة
    var onCircuitChanged: (() -> Unit)? = null
    var onStatusUpdate: ((String) -> Unit)? = null

    // أبعاد المكونات
    private val componentSize = 60f

    enum class Mode { PLACE, WIRE, SELECT }

    constructor(context: Context) : this(context, null)

    init {
        wirePaint.color = ContextCompat.getColor(context, R.color.wire_color)
        wirePaint.strokeWidth = 6f
        wirePaint.style = Paint.Style.STROKE
        wirePaint.strokeCap = Paint.Cap.ROUND
        wirePaint.strokeJoin = Paint.Join.ROUND

        textPaint.color = ContextCompat.getColor(context, R.color.text_primary)
        textPaint.textSize = 14f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.style = Paint.Style.FILL

        selectionPaint.color = ContextCompat.getColor(context, R.color.selection_border)
        selectionPaint.strokeWidth = 3f
        selectionPaint.style = Paint.Style.STROKE
    }

    // ==================== الرسم ====================

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // رسم الأسلاك أولاً (تحت المكونات)
        wires.forEach { wire ->
            wirePaint.color = if (wire.isActive) {
                ContextCompat.getColor(context, R.color.wire_active)
            } else {
                ContextCompat.getColor(context, R.color.wire_color)
            }
            canvas.drawLine(wire.start.x, wire.start.y, wire.end.x, wire.end.y, wirePaint)
        }

        // رسم المكونات
        components.forEach { comp ->
            drawComponent(canvas, comp)
        }

        // رسم السلك الذي يتم سحبه حالياً
        val startPt = wireStartPoint
        val endPt = wireEndPoint
        if (startPt != null && endPt != null) {
            wirePaint.color = ContextCompat.getColor(context, R.color.wire_color)
            canvas.drawLine(startPt.x, startPt.y, endPt.x, endPt.y, wirePaint)
        }

        // رسم إطار التحديد حول المكون المحدد
        selectedComponentId?.let { id ->
            components.firstOrNull { it.id == id }?.let { comp ->
                selectionPaint.color = ContextCompat.getColor(context, R.color.selection_border)
                val rect = RectF(
                    comp.position.x - comp.size.x / 2 - 6,
                    comp.position.y - comp.size.y / 2 - 6,
                    comp.position.x + comp.size.x / 2 + 6,
                    comp.position.y + comp.size.y / 2 + 6
                )
                canvas.drawRoundRect(rect, 8f, 8f, selectionPaint)
            }
        }
    }

    private fun drawComponent(canvas: Canvas, comp: CircuitComponent) {
        val cx = comp.position.x
        val cy = comp.position.y
        val s = comp.size.x / 2

        paint.style = Paint.Style.FILL
        paint.strokeWidth = 4f
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeCap = Paint.Cap.ROUND

        // اختيار اللون حسب نوع الحالة
        when {
            comp.state == ComponentState.POWER -> paint.color = ContextCompat.getColor(context, R.color.battery_color)
            comp.state == ComponentState.ON -> {
                when (comp.type) {
                    ComponentType.LED -> paint.color = ContextCompat.getColor(context, R.color.led_on)
                    else -> paint.color = ContextCompat.getColor(context, R.color.wire_active)
                }
            }
            else -> paint.color = componentBaseColor(comp.type)
        }

        when (comp.type) {
            ComponentType.BATTERY -> drawBattery(canvas, cx, cy, s, comp)
            ComponentType.RESISTOR -> drawResistor(canvas, cx, cy, s, comp)
            ComponentType.LED -> drawLed(canvas, cx, cy, s, comp)
            ComponentType.SWITCH -> drawSwitch(canvas, cx, cy, s, comp)
            ComponentType.GROUND -> drawGround(canvas, cx, cy, s, comp)
            ComponentType.WIRE -> drawWireDot(canvas, cx, cy, s, comp)
        }

        // رسم التسمية
        textPaint.color = ContextCompat.getColor(context, R.color.text_primary)
        canvas.drawText(comp.label, cx, cy + s + 18, textPaint)

        // رسم נקודות الاتصال (terminals)
        drawTerminals(canvas, comp)
    }

    private fun componentBaseColor(type: ComponentType): Int = when (type) {
        ComponentType.BATTERY -> ContextCompat.getColor(context, R.color.battery_color)
        ComponentType.RESISTOR -> ContextCompat.getColor(context, R.color.resistor_color)
        ComponentType.LED -> ContextCompat.getColor(context, R.color.led_off)
        ComponentType.SWITCH -> ContextCompat.getColor(context, R.color.switch_color)
        ComponentType.GROUND -> ContextCompat.getColor(context, R.color.ground_color)
        ComponentType.WIRE -> ContextCompat.getColor(context, R.color.wire_color)
    }

    private fun drawTerminals(canvas: Canvas, comp: CircuitComponent) {
        val cx = comp.position.x
        val cy = comp.position.y
        val s = comp.size.x / 2
        paint.color = Color.BLACK
        paint.style = Paint.Style.FILL

        //ternelemain based on component type - رسم منافذ الاتصال حول المكون
        val terminals = when (comp.type) {
            ComponentType.BATTERY, ComponentType.RESISTOR, ComponentType.LED,
            ComponentType.SWITCH, ComponentType.GROUND -> listOf(
                PointF(cx - s, cy), PointF(cx + s, cy),
                PointF(cx, cy - s), PointF(cx, cy + s)
            )
            ComponentType.WIRE -> listOf(PointF(cx, cy))
        }

        terminals.forEach { p ->
            canvas.drawCircle(p.x, p.y, 5f, paint)
        }
    }

    private fun drawBattery(canvas: Canvas, cx: Float, cy: Float, s: Float, comp: CircuitComponent) {
        // جسم البطارية
        paint.style = Paint.Style.FILL
        canvas.drawRect(cx - s, cy - s / 2, cx + s, cy + s / 2, paint)

        // القطب الموجب (طويل)
        paint.color = Color.WHITE
        canvas.drawRect(cx - s, cy - s, cx - s + 6, cy + s, paint)
        // القطب السالب (قصير)
        paint.color = if (comp.state == ComponentState.POWER) Color.YELLOW else Color.WHITE
        canvas.drawRect(cx + s - 6, cy - s / 3, cx + s, cy + s / 3, paint)

        // خط وسط
        paint.color = Color.BLACK
        paint.strokeWidth = 2f
        paint.style = Paint.Style.STROKE
        canvas.drawLine(cx - s, cy - s / 2, cx + s, cy - s / 2, paint)
        canvas.drawLine(cx - s, cy + s / 2, cx + s, cy + s / 2, paint)
    }

    private fun drawResistor(canvas: Canvas, cx: Float, cy: Float, s: Float, comp: CircuitComponent) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        val path = Path()
        path.moveTo(cx - s, cy)
        path.lineTo(cx - s / 2, cy)
        path.lineTo(cx - s / 4, cy - s / 3)
        path.lineTo(cx, cy + s / 3)
        path.lineTo(cx + s / 4, cy - s / 3)
        path.lineTo(cx + s / 2, cy + s / 3)
        path.lineTo(cx + s, cy)
        canvas.drawPath(path, paint)
    }

    private fun drawLed(canvas: Canvas, cx: Float, cy: Float, s: Float, comp: CircuitComponent) {
        // دائرةLED
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        canvas.drawCircle(cx, cy, s / 2, paint)
        // semiconductors (مثلثان)
        paint.style = Paint.Style.FILL
        val path = Path()
        path.moveTo(cx - s / 3, cy - s / 3)
        path.lineTo(cx + s / 3, cy)
        path.lineTo(cx - s / 3, cy + s / 3)
        path.close()
        canvas.drawPath(path, paint)

        if (comp.state == ComponentState.ON) {
            paint.color = ContextCompat.getColor(context, R.color.led_on)
            canvas.drawCircle(cx, cy, s / 4, paint)
        }
    }

    private fun drawSwitch(canvas: Canvas, cx: Float, cy: Float, s: Float, comp: CircuitComponent) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 6f
        //触點ان
        canvas.drawLine(cx - s, cy - s / 3, cx - s + 8, cy - s / 3, paint)
        canvas.drawLine(cx + s, cy - s / 3, cx + s - 8, cy - s / 3, paint)

        // الذراع المتحركة
        if (comp.switchOn) {
            paint.color = ContextCompat.getColor(context, R.color.wire_active)
            canvas.drawLine(cx - s + 8, cy - s / 3, cx + s - 8, cy - s / 3, paint)
        } else {
            paint.color = Color.BLACK
            canvas.drawLine(cx - s + 8, cy - s / 3, cx, cy + s / 2, paint)
        }
    }

    private fun drawGround(canvas: Canvas, cx: Float, cy: Float, s: Float, comp: CircuitComponent) {
        paint.strokeWidth = 5f
        paint.style = Paint.Style.STROKE
        // خط عمودي
        canvas.drawLine(cx, cy - s / 2, cx, cy + s / 2, paint)
        // خطوط أفقية decreasing
        canvas.drawLine(cx - s / 2, cy + s / 2, cx + s / 2, cy + s / 2, paint)
        canvas.drawLine(cx - s / 3, cy + s / 2 - 10, cx + s / 3, cy + s / 2 - 10, paint)
        canvas.drawLine(cx - s / 5, cy + s / 2 - 20, cx + s / 5, cy + s / 2 - 20, paint)
    }

    private fun drawWireDot(canvas: Canvas, cx: Float, cy: Float, s: Float, comp: CircuitComponent) {
        paint.style = Paint.Style.FILL
        paint.color = ContextCompat.getColor(context, R.color.wire_color)
        canvas.drawCircle(cx, cy, s / 3, paint)
    }

    // ==================== اللمس والتفاعل ====================

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                onTouchDown(x, y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                onTouchMove(x, y)
                return true
            }
            MotionEvent.ACTION_UP -> {
                onTouchUp(x, y)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun onTouchDown(x: Float, y: Float) {
        // البحث عن مكون عند الضغط
        val tapped = components.firstOrNull { comp ->
            Math.hypot((comp.position.x - x).toDouble(), (comp.position.y - y).toDouble()) < comp.size.x / 2 + 15
        }

        when (currentMode) {
            Mode.PLACE -> {
                // إضافة مكون جديد
                addComponent(selectedComponentType, x, y)
                selectedComponentId = null
                invalidate()
                onCircuitChanged?.invoke()
            }
            Mode.SELECT -> {
                if (tapped != null) {
                    selectedComponentId = tapped.id
                    draggingComponentId = tapped.id
                    dragOffset.set(tapped.position.x - x, tapped.position.y - y)
                } else {
                    selectedComponentId = null
                    draggingComponentId = null
                }
                invalidate()
            }
            Mode.WIRE -> {
                if (tapped != null) {
                    // بدء سلك من مكون
                    wireStartComponentId = tapped.id
                    wireStartPoint = PointF(tapped.position.x, tapped.position.y)
                    wireEndPoint = PointF(tapped.position.x, tapped.position.y)
                    draggingComponentId = null
                } else {
                    wireStartPoint = PointF(x, y)
                    wireEndPoint = PointF(x, y)
                    wireStartComponentId = null
                }
                draggingComponentId = null
            }
        }
    }

    private fun onTouchMove(x: Float, y: Float) {
        when (currentMode) {
            Mode.PLACE -> { /* لا شيء */ }
            Mode.SELECT -> {
                draggingComponentId?.let { id ->
                    val comp = components.firstOrNull { it.id == id } ?: return
                    val newPos = PointF(x + dragOffset.x, y + dragOffset.y)
                    // تحديث مكان المكون وتوصيل الأسلاك المرتبطة به
                    val oldPos = comp.position
                    val dx = newPos.x - oldPos.x
                    val dy = newPos.y - oldPos.y
                    components = components.map { c ->
                        if (c.id == id) c.copy(position = newPos)
                        else c
                    }.toMutableList()
                    // تحريك الأسلاك المتصلة
                    wires = wires.map { w ->
                        var ns = w.start
                        var ne = w.end
                        if (w.start == oldPos) ns = newPos
                        if (w.end == oldPos) ne = newPos
                        w.copy(start = ns, end = ne)
                    }.toMutableList()
                    invalidate()
                }
            }
            Mode.WIRE -> {
                val endPt = wireEndPoint
                if (endPt != null) {
                    endPt.set(x, y)
                    invalidate()
                }
            }
        }
    }

    private fun onTouchUp(x: Float, y: Float) {
        when (currentMode) {
            Mode.PLACE -> { /* لا شيء */ }
            Mode.SELECT -> {
                draggingComponentId = null
            }
            Mode.WIRE -> {
                // محاولة إنهاء السلك على مكون آخر
                val target = components.firstOrNull { comp ->
                    comp.id != wireStartComponentId &&
                    Math.hypot((comp.position.x - x).toDouble(), (comp.position.y - y).toDouble()) < comp.size.x / 2 + 15
                }
                val startPt = wireStartPoint
                val endPt = wireEndPoint
                if (target != null && startPt != null && endPt != null) {
                    addWire(startPt, PointF(target.position.x, target.position.y), target.id)
                }
                wireStartPoint = null
                wireEndPoint = null
                wireStartComponentId = null
                invalidate()
                onCircuitChanged?.invoke()
            }
        }
    }

    // ==================== العمليات ====================

    fun addComponent(type: ComponentType, x: Float, y: Float) {
        val comp = CircuitComponent(
            id = CircuitComponent.nextId(),
            type = type,
            position = PointF(x, y),
            size = PointF(componentSize, componentSize),
            label = typeLabel(type),
            state = if (type == ComponentType.BATTERY) ComponentState.POWER else ComponentState.OFF
        )
        components.add(comp)
        selectedComponentId = comp.id
    }

    fun addWire(start: PointF, end: PointF, targetComponentId: String? = null) {
        val wire = CircuitWire(
            id = CircuitWire.nextId(),
            start = start,
            end = end,
            connectedComponentId = targetComponentId
        )
        wires.add(wire)
    }

    fun deleteSelected() {
        selectedComponentId?.let { id ->
            components.removeAll { it.id == id }
            wires.removeAll { w -> w.connectedComponentId == id }
            selectedComponentId = null
            invalidate()
            onCircuitChanged?.invoke()
        }
    }

    fun clearAll() {
        components.clear()
        wires.clear()
        selectedComponentId = null
        isSimulating = false
        resetStates()
        invalidate()
        onCircuitChanged?.invoke()
        onStatusUpdate?.invoke(context.resources.getString(R.string.status_stopped))
    }

    fun resetStates() {
        components = components.map { it.copy(state = ComponentState.OFF) }.toMutableList()
        wires = wires.map { it.copy(isActive = false) }.toMutableList()
    }

    fun setMode(mode: Mode) {
        currentMode = mode
        if (mode != Mode.SELECT) selectedComponentId = null
    }

    fun setComponentType(type: ComponentType) {
        selectedComponentType = type
    }

    fun toggleSimulation() {
        isSimulating = !isSimulating
        if (isSimulating) {
            runSimulation()
            onStatusUpdate?.invoke(context.resources.getString(R.string.status_running))
        } else {
            resetStates()
            onStatusUpdate?.invoke(context.resources.getString(R.string.status_stopped))
        }
        invalidate()
    }

    private fun runSimulation() {
        resetStates()

        // العثور على البطاريات
        val batteries = components.filter { it.type == ComponentType.BATTERY }
        if (batteries.isEmpty()) {
            onStatusUpdate?.invoke(context.resources.getString(R.string.msg_circuit_open))
            return
        }

        // بطارية بسيطة: وضع جميع المكونات المتصلة مباشرة بالبطارية في حالة ON
        val visited = mutableSetOf<String>()
        val queue = mutableListOf<CircuitComponent>()

        batteries.forEach { b ->
            b.state = ComponentState.POWER
            visited.add(b.id)
            queue.add(b)
        }

        while (queue.isNotEmpty()) {
            val current = queue.removeAt(0)
            // 찾.components المتصلة بالأسلاك
            val connected = components.filter { comp ->
                comp.id != current.id && wires.any { w ->
                    (w.start == current.position || w.end == current.position) &&
                    (w.start == comp.position || w.end == comp.position)
                }
            }
            connected.forEach { comp ->
                if (!visited.contains(comp.id)) {
                    visited.add(comp.id)
                    comp.state = when {
                        comp.type == ComponentType.SWITCH && !comp.switchOn -> ComponentState.OFF
                        else -> ComponentState.ON
                    }
                    queue.add(comp)
                }
            }
        }

        // تحديث الأسلاك النشطة
        wires = wires.map { w ->
            w.copy(isActive = visited.any { id ->
                components.any { c -> c.id == id && (c.position == w.start || c.position == w.end) }
            })
        }.toMutableList()

        val hasLedOn = components.any { c -> c.type == ComponentType.LED && c.state == ComponentState.ON }
        onStatusUpdate?.invoke(if (hasLedOn) context.resources.getString(R.string.msg_circuit_complete) else context.resources.getString(R.string.msg_circuit_open))
    }

    private fun typeLabel(type: ComponentType): String = when (type) {
        ComponentType.BATTERY -> context.resources.getString(R.string.tooltip_battery)
        ComponentType.RESISTOR -> context.resources.getString(R.string.tooltip_resistor)
        ComponentType.LED -> context.resources.getString(R.string.tooltip_led)
        ComponentType.SWITCH -> context.resources.getString(R.string.tooltip_switch)
        ComponentType.GROUND -> context.resources.getString(R.string.tooltip_ground)
        ComponentType.WIRE -> context.resources.getString(R.string.tooltip_wire)
    }
}
