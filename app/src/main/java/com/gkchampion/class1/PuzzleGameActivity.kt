package com.gkchampion.class1

import android.os.Bundle
import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.physics.box2d.Body
import com.badlogic.gdx.physics.box2d.BodyDef
import com.badlogic.gdx.physics.box2d.Box2D
import com.badlogic.gdx.physics.box2d.CircleShape
import com.badlogic.gdx.physics.box2d.PolygonShape
import com.badlogic.gdx.physics.box2d.RayCastCallback
import com.badlogic.gdx.physics.box2d.World
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class PuzzleGameActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val config = AndroidApplicationConfiguration().apply {
            useImmersiveMode = false
            numSamples = 2
        }
        val mode = intent.getStringExtra("start_mode") ?: "maze"
        val level = intent.getIntExtra("start_level", 1).coerceIn(1, 20)
        initialize(LearningPuzzleGame(mode, level) { finish() }, config)
    }
}

private class LearningPuzzleGame(
    private val initialMode: String,
    private val initialLevel: Int,
    private val leaveGame: () -> Unit
) : Game() {
    override fun create() { setScreen(PuzzleScreen(initialMode, initialLevel, leaveGame)) }
}

private class PuzzleScreen(
    startMode: String,
    startLevel: Int,
    private val leaveGame: () -> Unit
) : com.badlogic.gdx.ScreenAdapter() {
    private val camera = OrthographicCamera()
    private val renderer = ShapeRenderer()
    private val batch = SpriteBatch()
    private val font = BitmapFont()
    private lateinit var shapeNameTextures: Array<Texture>
    private var width = 0f
    private var height = 0f
    private var mode = startMode
    private var page = "game"
    private var level = startLevel.coerceIn(1, 20)
    private var mazeSize = 9
    private lateinit var east: Array<BooleanArray>
    private lateinit var south: Array<BooleanArray>
    private var px = 0
    private var py = 0
    private var moves = 0
    private var won = false
    private var mazeWorld: World? = null
    private var playerBody: Body? = null
    private val wallBodies = ArrayList<Body>()
    private var cell = 0f
    private var mazeLeft = 0f
    private var mazeTop = 0f
    private var selected = -1
    private var lastTouchedPiece = 0
    private var dragX = 0f
    private var dragY = 0f
    private var dragStartX = 0f
    private var dragStartY = 0f
    private var placed = BooleanArray(7)
    private var pieceX = FloatArray(7)
    private var pieceY = FloatArray(7)
    private var pieceRotation = FloatArray(7)
    private var targets = Array(7) { Vector2() }
    private var rotations = FloatArray(7)
    private var shapeScale = 1f
    private var completed = false
    private val colors = arrayOf(
        Color.valueOf("#F16B83"), Color.valueOf("#55A7E8"), Color.valueOf("#F5B84B"),
        Color.valueOf("#54B88A"), Color.valueOf("#9B7BE8"), Color.valueOf("#48B9C5"), Color.valueOf("#EF8C45")
    )
    private val pieceNames = arrayOf("BIG TRIANGLE A", "BIG TRIANGLE B", "MEDIUM TRIANGLE", "SMALL TRIANGLE A", "SMALL TRIANGLE B", "SQUARE", "PARALLELOGRAM")
    private val shapeTitles = arrayOf(
        "HOUSE", "BOAT", "FISH", "BIRD", "TREE",
        "CAT", "RABBIT", "FLOWER", "KITE", "ROCKET",
        "BUTTERFLY", "TRAIN", "CAR", "DUCK", "TURTLE",
        "CASTLE", "ELEPHANT", "SHIP", "DINOSAUR", "AIRPLANE"
    )
    private val title: String
        get() = shapeTitles[(level - 1).coerceIn(0, shapeTitles.lastIndex)]
    private val pieceKinds = intArrayOf(0, 0, 1, 2, 2, 3, 4)
    private val pieceSizes = floatArrayOf(1.0f, 1.0f, .72f, .48f, .48f, .62f, .72f)

    override fun show() {
        shapeNameTextures = Array(20) { i -> Texture(Gdx.files.internal("shape_names/shape_%02d.png".format(i + 1))) }
        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                val x = screenX.toFloat(); val y = height - screenY.toFloat()
                if (page == "hub") {
                    if (y > height * .48f) { mode = if (x < width / 2f) "maze" else "shape"; level = 1; page = "game"; if (mode == "maze") createMaze() else createShape() }
                    return true
                }
                if (y < 58f) {
                    if (x < width * .35f && level > 1) { level--; if (mode == "maze") createMaze() else createShape(); return true }
                    if (x > width * .65f && (mode == "maze" || completed) && level < 20) { level++; if (mode == "maze") createMaze() else createShape(); return true }
                }
                if (y > height - 72f) {
                    when {
                        x < width * .28f -> { leaveGame(); return true }
                        x > width * .72f -> {
                            if (mode == "maze") { if (won) { level = min(20, level + 1) }; createMaze() }
                            else if (completed) { level = min(20, level + 1); createShape() }
                            else { pieceRotation[lastTouchedPiece] = (pieceRotation[lastTouchedPiece] + 45f) % 360f }
                            return true
                        }
                        else -> { if (mode == "maze") createMaze() else createShape(); return true }
                    }
                }
                if (mode == "maze") {
                    if (cell > 0f) {
                        val gx = ((x - mazeLeft) / cell).toInt(); val gy = ((y - mazeTop) / cell).toInt()
                        if (gx in 0 until mazeSize && gy in 0 until mazeSize && !won) movePlayer(gx, gy)
                    }
                } else {
                    if (completed) { level = min(20, level + 1); createShape(); return true }
                    if (y < 120f && x > width * .68f) { if (selected >= 0) pieceRotation[selected] = (pieceRotation[selected] + 45f) % 360f; return true }
                    for (i in 0 until 7) if (!placed[i] && Vector2(x - pieceX[i], y - pieceY[i]).len() < 48f) {
                        selected = i; lastTouchedPiece = i; dragX = x; dragY = y; dragStartX = pieceX[i]; dragStartY = pieceY[i]; return true
                    }
                }
                return true
            }
            override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
                val x = screenX.toFloat(); val y = height - screenY.toFloat()
                if (mode == "shape" && selected >= 0) { dragX = x; dragY = y; pieceX[selected] = dragX; pieceY[selected] = dragY }
                else if (mode == "maze" && cell > 0f && !won) {
                    val gx = ((x - mazeLeft) / cell).toInt(); val gy = ((y - mazeTop) / cell).toInt()
                    if (gx in 0 until mazeSize && gy in 0 until mazeSize) movePlayer(gx, gy)
                }
                return true
            }
            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                if (mode == "shape" && selected >= 0) {
                    val i = selected
                    val dx = pieceX[i] - targets[i].x; val dy = pieceY[i] - targets[i].y
                    if (Vector2(dx, dy).len() < max(28f, width * .055f) && angleDistance(pieceRotation[i], rotations[i]) < 46f) {
                        pieceX[i] = targets[i].x; pieceY[i] = targets[i].y; pieceRotation[i] = rotations[i]; placed[i] = true
                        completed = placed.all { it }
                    } else { pieceX[i] = dragStartX; pieceY[i] = dragStartY }
                    selected = -1
                }
                return true
            }
        }
        if (mode == "maze") createMaze() else createShape()
    }

    private fun angleDistance(a: Float, b: Float): Float { val d = abs((a - b + 540f) % 360f - 180f); return d }

    private fun createMaze() {
        disposeMaze()
        mazeSize = when (level) { in 1..5 -> 9; in 6..12 -> 13; else -> 17 }
        east = Array(mazeSize) { BooleanArray(mazeSize) }
        south = Array(mazeSize) { BooleanArray(mazeSize) }
        val visited = Array(mazeSize) { BooleanArray(mazeSize) }
        val random = Random(9109 + level * 7919)
        val stack = ArrayList<Pair<Int, Int>>()
        stack.add(0 to 0); visited[0][0] = true
        val dirs = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
        while (stack.isNotEmpty()) {
            val (x, y) = stack.last()
            val options = dirs.filter { (dx, dy) -> x + dx in 0 until mazeSize && y + dy in 0 until mazeSize && !visited[y + dy][x + dx] }
            if (options.isEmpty()) stack.removeAt(stack.lastIndex) else {
                val (dx, dy) = options[random.nextInt(options.size)]; val nx = x + dx; val ny = y + dy
                if (dx == 1) east[y][x] = true else if (dx == -1) east[y][nx] = true else if (dy == 1) south[y][x] = true else south[ny][x] = true
                visited[ny][nx] = true; stack.add(nx to ny)
            }
        }
        // Carefully add a small number of extra passages on early levels; later levels retain more dead ends.
        val extra = when (level) { in 1..5 -> 5; in 6..12 -> 3; else -> 1 }
        repeat(extra) {
            val x = random.nextInt(mazeSize); val y = random.nextInt(mazeSize)
            if (x < mazeSize - 1) east[y][x] = true else if (y < mazeSize - 1) south[y][x] = true
        }
        px = 0; py = 0; moves = 0; won = false
        buildPhysicsWorld()
    }

    private fun buildPhysicsWorld() {
        Box2D.init()
        val world = World(Vector2(0f, 0f), true); mazeWorld = world
        val staticDef = BodyDef().apply { type = BodyDef.BodyType.StaticBody }
        val wall = PolygonShape()
        // A cell-space wall is a thin static Box2D fixture. These bodies mirror the visible maze walls.
        fun addWall(x: Float, y: Float, hx: Float, hy: Float) {
            val body = world.createBody(staticDef); wall.setAsBox(hx, hy); body.createFixture(wall, 0f); wallBodies.add(body)
        }
        for (y in 0 until mazeSize) for (x in 0 until mazeSize) {
            if (x < mazeSize - 1 && !east[y][x]) addWall(x + 1f, y + .5f, .035f, .5f)
            if (y < mazeSize - 1 && !south[y][x]) addWall(x + .5f, y + 1f, .5f, .035f)
        }
        wall.dispose()
        val playerDef = BodyDef().apply { type = BodyDef.BodyType.DynamicBody; position.set(.5f, .5f); fixedRotation = true; linearDamping = 8f }
        playerBody = world.createBody(playerDef)
        val circle = CircleShape().apply { radius = .24f }
        playerBody?.createFixture(circle, 1f); circle.dispose()
    }

    private fun disposeMaze() {
        mazeWorld?.let { world -> world.dispose() }
        mazeWorld = null; wallBodies.clear(); playerBody = null
    }

    private fun canMove(nx: Int, ny: Int): Boolean {
        if (nx !in 0 until mazeSize || ny !in 0 until mazeSize) return false
        val passageOpen = when { nx > px -> east[py][px]; nx < px -> east[py][nx]; ny > py -> south[py][px]; else -> south[ny][px] }
        if (!passageOpen) return false
        // Box2D ray-casts between adjacent cell centers so a wall fixture blocks movement too.
        val world = mazeWorld ?: return false
        var hitWall = false
        world.rayCast(object : RayCastCallback {
            override fun reportRayFixture(fixture: com.badlogic.gdx.physics.box2d.Fixture, point: Vector2, normal: Vector2, fraction: Float): Float {
                hitWall = true
                return fraction
            }
        }, Vector2(px + .5f, py + .5f), Vector2(nx + .5f, ny + .5f))
        return !hitWall
    }

    private fun movePlayer(tx: Int, ty: Int) {
        // One adjacent cell per touch sample: the finger must trace corridors and cannot jump over walls.
        if (won || abs(tx - px) + abs(ty - py) != 1) return
        if (!canMove(tx, ty)) return
        px = tx; py = ty; moves++
        playerBody?.setTransform(px + .5f, py + .5f, 0f)
        if (px == mazeSize - 1 && py == mazeSize - 1) won = true
    }

    private fun createShape() {
        selected = -1; placed = BooleanArray(7); completed = false
        val centerX = width * .5f; val centerY = height * .55f
        val radius = min(width, height) * .17f
        // Twenty distinct arrangements: each level has a different target silhouette and rotation pattern.
        val pattern = level - 1
        val layouts = arrayOf(
            arrayOf(-.48f to .42f, .48f to .42f, -.48f to -.02f, .48f to -.02f, 0f to -.52f, -.15f to -.48f, .15f to -.48f), // house
            arrayOf(-.62f to .12f, -.20f to .30f, .25f to .32f, .62f to .12f, -.45f to -.32f, 0f to -.30f, .45f to -.30f), // boat
            arrayOf(-.58f to .12f, -.18f to .36f, .22f to .36f, .58f to .12f, -.32f to -.30f, .10f to -.32f, .48f to -.25f), // fish
            arrayOf(-.58f to .28f, -.15f to .42f, .30f to .28f, .58f to -.05f, .10f to -.35f, -.35f to -.28f, -.55f to -.05f), // bird
            arrayOf(0f to .52f, -.38f to .12f, .38f to .12f, -.55f to -.42f, -.18f to -.42f, .18f to -.42f, .55f to -.42f), // tree
            arrayOf(-.52f to .38f, 0f to .48f, .52f to .38f, -.45f to -.08f, .45f to -.08f, -.25f to -.48f, .25f to -.48f), // cat
            arrayOf(-.48f to .45f, .48f to .45f, -.50f to .02f, .50f to .02f, -.30f to -.42f, .30f to -.42f, 0f to -.15f), // rabbit
            arrayOf(0f to .50f, -.48f to .12f, .48f to .12f, -.48f to -.30f, .48f to -.30f, 0f to -.48f, 0f to .02f), // flower
            arrayOf(-.55f to .35f, .55f to .35f, -.55f to -.35f, .55f to -.35f, 0f to .42f, 0f to -.42f, 0f to 0f), // kite
            arrayOf(0f to .52f, -.42f to .12f, .42f to .12f, -.42f to -.30f, .42f to -.30f, 0f to -.52f, 0f to -.08f), // rocket
            arrayOf(-.55f to .22f, -.18f to .45f, .18f to .45f, .55f to .22f, -.42f to -.30f, 0f to -.42f, .42f to -.30f), // butterfly
            arrayOf(-.60f to .30f, -.20f to .30f, .20f to .30f, .60f to .30f, -.45f to -.32f, 0f to -.32f, .45f to -.32f), // train
            arrayOf(-.58f to .20f, -.18f to .40f, .22f to .40f, .58f to .20f, -.45f to -.30f, 0f to -.30f, .45f to -.30f), // car
            arrayOf(-.50f to .38f, 0f to .50f, .50f to .38f, -.45f to -.05f, .45f to -.05f, -.20f to -.45f, .20f to -.45f), // duck
            arrayOf(-.55f to .20f, -.18f to .42f, .18f to .42f, .55f to .20f, -.45f to -.30f, 0f to -.42f, .45f to -.30f), // turtle
            arrayOf(-.55f to .38f, 0f to .50f, .55f to .38f, -.55f to -.05f, .55f to -.05f, -.25f to -.45f, .25f to -.45f), // castle
            arrayOf(-.60f to .20f, -.20f to .42f, .20f to .42f, .60f to .20f, -.42f to -.30f, 0f to -.42f, .42f to -.30f), // elephant
            arrayOf(-.60f to .18f, -.20f to .40f, .20f to .40f, .60f to .18f, -.48f to -.32f, 0f to -.42f, .48f to -.32f), // ship
            arrayOf(-.58f to .32f, -.18f to .42f, .18f to .42f, .58f to .32f, -.48f to -.25f, 0f to -.42f, .48f to -.25f), // dinosaur
            arrayOf(-.60f to .25f, -.20f to .42f, .20f to .42f, .60f to .25f, -.45f to -.32f, 0f to -.42f, .45f to -.32f) // airplane
        )
        val arrangement = layouts[pattern]
        val shift = (pattern * 11) % 360
        for (i in 0 until 7) {
            targets[i] = Vector2(centerX + arrangement[i].first * radius * 1.45f, centerY + arrangement[i].second * radius * 1.45f)
            rotations[i] = ((i * 45 + shift.toInt()) % 360).toFloat()
            val col = i % 4; val row = i / 4
            pieceX[i] = width * (.17f + col * .22f); pieceY[i] = height * (.15f + row * .12f)
            pieceRotation[i] = ((i * 90) % 360).toFloat()
        }
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(.965f, .965f, 1f, 1f); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        val w = Gdx.graphics.width.toFloat(); val h = Gdx.graphics.height.toFloat()
        if (w != width || h != height) { width = w; height = h; camera.setToOrtho(false, w, h); if (mode == "maze") createMaze() else createShape() }
        camera.update(); renderer.projectionMatrix = camera.combined; batch.projectionMatrix = camera.combined
        if (mode == "maze") drawMaze(delta) else drawShape()
        drawHeader()
    }

    private fun drawHeader() {
        batch.begin(); font.color = Color.valueOf("#283354"); font.data.setScale(1.25f)
        font.draw(batch, "← BACK", 18f, height - 24f)
        font.draw(batch, "LEVEL $level / 20", width * .43f, height - 24f)
        font.draw(batch, if (mode == "maze") (if (won) "NEXT →" else "↻ RESET") else (if (completed) "NEXT →" else "↻ ROTATE"), width - 112f, height - 24f)
        font.data.setScale(1f); batch.end()
    }

    private fun drawMaze(delta: Float) {
        mazeWorld?.step(min(delta, .033f), 6, 2)
        cell = min((width - 40f) / mazeSize, (height - 170f) / mazeSize)
        mazeLeft = (width - cell * mazeSize) / 2f; mazeTop = height - 78f - cell * mazeSize
        renderer.begin(ShapeRenderer.ShapeType.Filled)
        renderer.color = Color.valueOf("#E6F0FA"); renderer.rect(mazeLeft, mazeTop, cell * mazeSize, cell * mazeSize)
        for (y in 0 until mazeSize) for (x in 0 until mazeSize) {
            renderer.color = if ((x + y) % 2 == 0) Color.valueOf("#F0F6FC") else Color.valueOf("#E3EDF7")
            renderer.rect(mazeLeft + x * cell + 1f, mazeTop + y * cell + 1f, cell - 2f, cell - 2f)
        }
        renderer.color = Color.valueOf("#34445F"); val t = max(4f, cell * .075f)
        // Thick outer border, with clear start/finish gates.
        renderer.rect(mazeLeft, mazeTop, t, cell * mazeSize)
        renderer.rect(mazeLeft, mazeTop + cell * mazeSize - t, cell * (mazeSize - 1), t)
        renderer.rect(mazeLeft + cell * mazeSize - t, mazeTop, t, cell * mazeSize)
        renderer.rect(mazeLeft + cell, mazeTop, cell * (mazeSize - 1), t)
        for (y in 0 until mazeSize) for (x in 0 until mazeSize) {
            if (x < mazeSize - 1 && !east[y][x]) renderer.rect(mazeLeft + (x + 1) * cell - t / 2f, mazeTop + y * cell, t, cell)
            if (y < mazeSize - 1 && !south[y][x]) renderer.rect(mazeLeft + x * cell, mazeTop + (y + 1) * cell - t / 2f, cell, t)
        }
        renderer.color = Color.valueOf("#77D7A3"); renderer.circle(mazeLeft + (mazeSize - .5f) * cell, mazeTop + (mazeSize - .5f) * cell, cell * .30f)
        renderer.color = Color.valueOf("#FFC83D"); renderer.circle(mazeLeft + (px + .5f) * cell, mazeTop + (py + .5f) * cell, cell * .29f)
        renderer.end()
        batch.begin(); font.color = Color.valueOf("#263653"); font.data.setScale(1f)
        val diff = if (level <= 5) "EASY" else if (level <= 12) "MEDIUM" else "HARD"
        font.draw(batch, "$diff  •  MOVES: $moves", 20f, 74f)
        font.draw(batch, if (won) "WELL DONE!" else "Trace the corridors. Walls block the way!", 20f, 48f)
        font.draw(batch, "← PREVIOUS", 20f, 20f); font.draw(batch, "NEXT →", width - 92f, 20f)
        batch.end()
        if (won) drawCelebration()
    }

    private fun drawShape() {
        renderer.begin(ShapeRenderer.ShapeType.Filled)
        // A soft target board with seven distinct geometric target silhouettes.
        renderer.color = Color.valueOf("#E9ECF8"); renderer.circle(width / 2f, height * .53f, min(width, height) * .25f)
        for (i in 0 until 7) {
            drawPiece(i, targets[i].x, targets[i].y, pieceSizes[i] * min(width, height) * .055f, rotations[i], Color.valueOf("#AAB4D0").also { it.a = .42f })
        }
        for (i in 0 until 7) if (!placed[i] && i != selected) drawPiece(i, pieceX[i], pieceY[i], pieceSizes[i] * min(width, height) * .055f, pieceRotation[i], colors[i])
        if (selected >= 0) drawPiece(selected, pieceX[selected], pieceY[selected], pieceSizes[selected] * min(width, height) * .06f, pieceRotation[selected], colors[selected])
        renderer.end()
        batch.begin(); font.color = Color.valueOf("#283354"); font.data.setScale(1.05f)
        font.draw(batch, title, 20f, height - 62f)
        font.data.setScale(.82f); font.draw(batch, "Drag the 7 pieces to the matching shadows. Tap ROTATE while holding a piece.", 20f, height - 88f)
        font.draw(batch, "PIECES", 20f, 100f)
        var count = 0; for (b in placed) if (b) count++
        font.draw(batch, "$count / 7 joined", 20f, 74f)
        font.draw(batch, "← PREVIOUS", 20f, 24f); font.draw(batch, if (completed) "NEXT →" else "FINISH TO UNLOCK →", width - 190f, 24f)
        if (selected >= 0) font.draw(batch, pieceNames[selected], width * .42f, 100f)
        if (completed) { font.color = Color.valueOf("#26965E"); font.data.setScale(1.3f); font.draw(batch, "GREAT JOB!  ★  NEXT LEVEL →", width * .20f, 44f) }
        batch.end()
        if (completed) drawCelebration()
    }

    private fun drawPiece(index: Int, x: Float, y: Float, size: Float, degrees: Float, color: Color) {
        val angle = Math.toRadians(degrees.toDouble()); val c = kotlin.math.cos(angle).toFloat(); val s = kotlin.math.sin(angle).toFloat()
        fun point(px: Float, py: Float): Vector2 = Vector2(x + (px * c - py * s) * size, y + (px * s + py * c) * size)
        val pts = when (pieceKinds[index]) {
            0 -> arrayOf(point(-1f, -1f), point(1f, -1f), point(-1f, 1f))
            1 -> arrayOf(point(-1f, -1f), point(1f, -1f), point(0f, 1f))
            2 -> arrayOf(point(-1f, -1f), point(1f, -1f), point(0f, 1f))
            3 -> arrayOf(point(-.75f, -.75f), point(.75f, -.75f), point(.75f, .75f), point(-.75f, .75f))
            else -> arrayOf(point(-1f, -.65f), point(.55f, -.65f), point(1f, .65f), point(-.55f, .65f))
        }
        renderer.color = color
        if (pts.size == 3) renderer.triangle(pts[0].x, pts[0].y, pts[1].x, pts[1].y, pts[2].x, pts[2].y)
        else { renderer.triangle(pts[0].x, pts[0].y, pts[1].x, pts[1].y, pts[2].x, pts[2].y); renderer.triangle(pts[0].x, pts[0].y, pts[2].x, pts[2].y, pts[3].x, pts[3].y) }
        renderer.color = Color.WHITE
        for (i in pts.indices) { val a = pts[i]; val b = pts[(i + 1) % pts.size]; renderer.rectLine(a, b, 2f) }
    }

    private fun drawCelebration() {
        renderer.begin(ShapeRenderer.ShapeType.Filled)
        val colors = arrayOf(Color.YELLOW, Color.CYAN, Color.PINK, Color.GREEN)
        for (i in 0 until 18) { renderer.color = colors[i % colors.size]; val x = (width * ((i * 37 % 97) / 97f)); val y = (height * ((i * 23 % 79) / 100f)); renderer.circle(x, y, 3.5f) }
        renderer.end()
    }

    override fun resize(width: Int, height: Int) { this.width = width.toFloat(); this.height = height.toFloat(); camera.setToOrtho(false, this.width, this.height); if (mode == "maze") createMaze() else createShape() }
    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() { disposeMaze(); renderer.dispose(); batch.dispose(); font.dispose(); if (::shapeNameTextures.isInitialized) shapeNameTextures.forEach { it.dispose() } }
}
