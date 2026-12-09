package com.example.catchgame

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class GameView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var score = 0
    private var lives = 3
    private var gameOver = false
    private var started = false

    private val balls = mutableListOf<Ball>()
    private var lastSpawn = 0L
    private var lastFrame = 0L
    private val spawnInterval = 800L

    private var screenW = 0f
    private var screenH = 0f

    data class Ball(var x: Float, var y: Float, var r: Float, var speed: Float, val color: Int)

    init {
        paint.textSize = 60f
        lastFrame = System.currentTimeMillis()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        screenW = w.toFloat()
        screenH = h.toFloat()
    }

    override fun onDraw(canvas: Canvas) {
        val now = System.currentTimeMillis()
        val dt = (now - lastFrame) / 1000f
        lastFrame = now

        canvas.drawColor(Color.rgb(20, 20, 40))

        if (started && !gameOver) update(dt, now)

        for (b in balls) {
            paint.color = b.color
            canvas.drawCircle(b.x, b.y, b.r, paint)
        }

        paint.color = Color.WHITE
        paint.textSize = 60f
        canvas.drawText("Счёт: $score", 30f, 80f, paint)
        canvas.drawText("Жизни: $lives", 30f, 150f, paint)

        if (!started) {
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 90f
            canvas.drawText("CATCH", screenW / 2, screenH / 2 - 40, paint)
            paint.textSize = 55f
            canvas.drawText("Тапай по шарикам!", screenW / 2, screenH / 2 + 40, paint)
            canvas.drawText("Нажми, чтобы начать", screenW / 2, screenH / 2 + 120, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        if (gameOver) {
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 90f
            canvas.drawText("ИГРА ОКОНЧЕНА", screenW / 2, screenH / 2 - 40, paint)
            paint.textSize = 60f
            canvas.drawText("Очки: $score", screenW / 2, screenH / 2 + 50, paint)
            canvas.drawText("Тапни для рестарта", screenW / 2, screenH / 2 + 140, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        invalidate()
    }

    private fun update(dt: Float, now: Long) {
        if (now - lastSpawn > spawnInterval) {
            lastSpawn = now
            val colors = intArrayOf(
                Color.RED, Color.GREEN, Color.YELLOW,
                Color.CYAN, Color.MAGENTA, Color.rgb(255, 140, 0)
            )
            balls.add(
                Ball(
                    x = Random.nextFloat() * (screenW - 200f) + 100f,
                    y = -100f,
                    r = Random.nextFloat() * 30f + 70f,
                    speed = Random.nextFloat() * 200f + 400f,
                    color = colors[Random.nextInt(colors.size)]
                )
            )
        }

        val it = balls.iterator()
        while (it.hasNext()) {
            val b = it.next()
            b.y += b.speed * dt
            if (b.y - b.r > screenH) {
                it.remove()
                lives--
                if (lives <= 0) gameOver = true
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN) return true

        if (!started) { started = true; return true }
        if (gameOver) { restart(); return true }

        val it = balls.iterator()
        while (it.hasNext()) {
            val b = it.next()
            val dx = event.x - b.x
            val dy = event.y - b.y
            if (dx * dx + dy * dy <= b.r * b.r) {
                it.remove()
                score++
                break
            }
        }
        return true
    }

    private fun restart() {
        balls.clear()
        score = 0
        lives = 3
        gameOver = false
        started = true
        lastSpawn = System.currentTimeMillis()
    }
}
