package com.gkchampion.class1

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import androidx.core.view.WindowCompat
import android.content.SharedPreferences
import android.graphics.Typeface
import android.os.Build
import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random

/** Native Android implementation: no LibGDX, OpenGL or native game libraries. */
class PuzzleGameActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mode = intent.getStringExtra("start_mode") ?: "maze"
        val level = intent.getIntExtra("start_level", 1).coerceIn(1, 20)
        // Explicitly keep content inside system-bar safe areas on Android 15+
        // (targetSdk 35 enforces edge-to-edge by default).
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        setContentView(PuzzleCanvas(this, mode, level) { finish() })
    }
    override fun onBackPressed() { finish() }
}

private class PuzzleCanvas(
    context: android.content.Context,
    private var mode: String,
    startLevel: Int,
    private val exit: () -> Unit
) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val prefs: SharedPreferences = context.getSharedPreferences("brain_games_progress", android.content.Context.MODE_PRIVATE)
    private val emoji = arrayOf("🏠","⛵","🐟","🐦","🌳","🐱","🐰","🌸","🪁","🚀","🦋","🚂","🚗","🦆","🐢","🏰","🐘","🚢","🦕","✈️")
    private val hindiNames = arrayOf("घर","नाव","मछली","पक्षी","पेड़","बिल्ली","खरगोश","फूल","पतंग","रॉकेट","तितली","रेलगाड़ी","कार","बत्तख","कछुआ","महल","हाथी","जहाज़","डायनासोर","हवाई जहाज़")
    private val titles = arrayOf("HOUSE", "BOAT", "FISH", "BIRD", "TREE", "CAT", "RABBIT", "FLOWER", "KITE", "ROCKET", "BUTTERFLY", "TRAIN", "CAR", "DUCK", "TURTLE", "CASTLE", "ELEPHANT", "SHIP", "DINOSAUR", "AIRPLANE")
    private var level = startLevel.coerceIn(1,20)
    private var n = 9
    private var east = Array(9) { BooleanArray(9) }
    private var south = Array(9) { BooleanArray(9) }
    private var px = 0; private var py = 0; private var moves = 0; private var won = false
    private var cell = 1f; private var left = 0f; private var top = 0f
    private var selected = -1; private var completed = false
    private var dragMoved = false
    private var lastTouchX = 0f; private var lastTouchY = 0f
    private val placed = BooleanArray(7)
    private val pieceX = FloatArray(7); private val pieceY = FloatArray(7)
    private val startX = FloatArray(7); private val startY = FloatArray(7)
    private val rotations = FloatArray(7); private val targetX = FloatArray(7); private val targetY = FloatArray(7)
    private val targetRot = FloatArray(7)
    private val colors = intArrayOf(0xffef7188.toInt(),0xff55a7e8.toInt(),0xfff5b84b.toInt(),0xff54b88a.toInt(),0xff9b7be8.toInt(),0xff48b9c5.toInt(),0xffef8c45.toInt())
    // Twenty distinct seven-piece target arrangements. Coordinates are normalized around the board centre.
    private val layouts = arrayOf(
        arrayOf(-.48f to .38f, .48f to .38f, -.48f to -.02f, .48f to -.02f, 0f to -.48f, -.16f to -.48f, .16f to -.48f), // house
        arrayOf(-.62f to .18f, -.38f to .38f, -.12f to .44f, .16f to .44f, .43f to .35f, .62f to .16f, 0f to -.38f), // boat
        arrayOf(-.58f to 0f, -.28f to .34f, .12f to .40f, .52f to .18f, .48f to -.18f, .10f to -.38f, -.34f to -.30f), // fish
        arrayOf(-.42f to .28f, -.10f to .42f, .24f to .30f, .52f to .05f, .28f to -.30f, -.08f to -.40f, -.48f to -.10f), // bird
        arrayOf(0f to .48f, -.34f to .20f, .34f to .20f, -.48f to -.12f, 0f to -.12f, .48f to -.12f, 0f to -.48f), // tree
        arrayOf(-.46f to .28f, -.12f to .42f, .28f to .26f, .48f to -.08f, .18f to -.38f, -.24f to -.38f, -.50f to -.08f), // cat
        arrayOf(-.48f to .28f, -.12f to .42f, .30f to .26f, .50f to -.08f, .28f to -.40f, -.16f to -.40f, -.48f to -.08f), // rabbit
        arrayOf(0f to .46f, -.40f to .24f, .40f to .24f, -.52f to -.12f, 0f to -.12f, .52f to -.12f, 0f to -.48f), // flower
        arrayOf(0f to .48f, -.42f to .08f, .42f to .08f, -.42f to -.34f, .42f to -.34f, 0f to -.48f, .18f to .26f), // kite
        arrayOf(0f to .48f, -.36f to .18f, .36f to .18f, -.36f to -.18f, .36f to -.18f, -.22f to -.46f, .22f to -.46f), // rocket
        arrayOf(-.48f to .18f, -.28f to .42f, 0f to .26f, .28f to .42f, .48f to .18f, .28f to -.20f, -.28f to -.20f), // butterfly
        arrayOf(-.56f to .24f, -.28f to .34f, 0f to .34f, .28f to .34f, .56f to .24f, -.28f to -.30f, .28f to -.30f), // train
        arrayOf(-.52f to .20f, -.26f to .36f, .12f to .36f, .48f to .20f, .40f to -.18f, -.30f to -.18f, 0f to -.42f), // car
        arrayOf(-.46f to .20f, -.18f to .40f, .18f to .40f, .48f to .20f, .28f to -.20f, -.12f to -.42f, -.48f to -.12f), // duck
        arrayOf(-.48f to .20f, -.18f to .38f, .18f to .38f, .48f to .20f, .42f to -.20f, 0f to -.42f, -.42f to -.20f), // turtle
        arrayOf(-.48f to .30f, -.16f to .44f, .16f to .44f, .48f to .30f, -.48f to -.12f, 0f to -.12f, .48f to -.12f), // castle
        arrayOf(-.48f to .22f, -.20f to .40f, .18f to .40f, .48f to .18f, .42f to -.20f, 0f to -.42f, -.42f to -.20f), // elephant
        arrayOf(-.60f to .16f, -.36f to .36f, -.08f to .42f, .20f to .42f, .52f to .26f, .36f to -.26f, -.36f to -.26f), // ship
        arrayOf(-.48f to .20f, -.20f to .40f, .16f to .40f, .48f to .18f, .40f to -.20f, 0f to -.42f, -.42f to -.20f), // dinosaur
        arrayOf(-.54f to .20f, -.28f to .38f, 0f to .44f, .28f to .38f, .54f to .20f, .28f to -.22f, -.28f to -.22f) // airplane
    )
    init { isFocusable = true; if (mode == "maze") makeMaze() else makeShape() }
    private fun makeMaze() {
        n = if (level <= 5) 9 else if (level <= 12) 13 else 17
        east = Array(n) { BooleanArray(n) }; south = Array(n) { BooleanArray(n) }
        val seen = Array(n) { BooleanArray(n) }; val rnd = Random(9109 + level * 7919)
        val stack = mutableListOf(0 to 0); seen[0][0] = true
        val dirs = listOf(1 to 0,-1 to 0,0 to 1,0 to -1)
        while (stack.isNotEmpty()) {
            val (x,y) = stack.last()
            val opts = dirs.filter { (dx,dy) -> x+dx in 0 until n && y+dy in 0 until n && !seen[y+dy][x+dx] }
            if (opts.isEmpty()) stack.removeAt(stack.lastIndex) else {
                val (dx,dy) = opts[rnd.nextInt(opts.size)]; val nx=x+dx; val ny=y+dy
                if (dx==1) east[y][x]=true else if(dx == -1) east[y][nx]=true else if(dy==1) south[y][x]=true else south[ny][x]=true
                seen[ny][nx]=true; stack.add(nx to ny)
            }
        }
        repeat(if(level<=5) 5 else if(level<=12) 3 else 1) { val x=rnd.nextInt(n); val y=rnd.nextInt(n); if(x<n-1)east[y][x]=true else if(y<n-1)south[y][x]=true }
        px=0; py=0; moves=0; won=false
    }
    private fun canMove(x:Int,y:Int):Boolean = when { x>px -> east[py][px]; x<px -> east[py][x]; y>py -> south[py][px]; else -> south[y][px] }
    private fun moveTo(x:Int,y:Int) {
        if (!won && x in 0 until n && y in 0 until n && abs(x-px)+abs(y-py)==1 && canMove(x,y)) {
            px=x; py=y; moves++
            if (px==n-1 && py==n-1) {
                won=true
                prefs.edit().putInt("maze_unlocked", maxOf(level, prefs.getInt("maze_unlocked",1))).apply()
            }
            invalidate()
        }
    }
    private fun makeShape() {
        selected=-1; completed=false; for(i in 0..6) placed[i]=false
        val w=width.toFloat().coerceAtLeast(320f); val h=height.toFloat().coerceAtLeast(480f); val cx=w/2; val cy=h*.53f; val r=min(w,h)*.17f
        val a=layouts[(level-1).coerceIn(0, layouts.lastIndex)]
        for(i in 0..6) { targetX[i]=cx+a[i].first*r*1.45f; targetY[i]=cy+a[i].second*r*1.45f; targetRot[i]=0f; pieceX[i]=w*(.17f+(i%4)*.22f); pieceY[i]=h*(.15f+(i/4)*.12f); startX[i]=pieceX[i];startY[i]=pieceY[i];rotations[i]=0f }
    }
    override fun onSizeChanged(w:Int,h:Int,oldw:Int,oldh:Int) { if(mode=="shape")makeShape() }
    override fun onDraw(c:Canvas) {
        super.onDraw(c); c.drawColor(0xfff6f6ff.toInt())
        // Safe, touch-friendly header and bottom action dock. Keep controls away
        // from the status/navigation bars and give each action a generous hit area.
        p.typeface=Typeface.create("sans-serif-medium",Typeface.NORMAL)
        val density=resources.displayMetrics.density
        val pad=16f*density
        val headerH=64f*density
        p.color=0xff283354.toInt()
        p.textSize=15f*density
        p.textAlign=Paint.Align.LEFT
        val backRect=RectF(pad, pad, pad+104f*density, pad+42f*density)
        p.color=0xffe3eaf8.toInt(); c.drawRoundRect(backRect,22f*density,22f*density,p)
        p.color=0xff283354.toInt(); c.drawText("‹  BACK",backRect.left+16f*density,backRect.centerY()+5f*density,p)
        p.textAlign=Paint.Align.CENTER
        p.textSize=16f*density
        c.drawText("LEVEL $level / 20",width/2f,backRect.centerY()+5f*density,p)
        p.textAlign=Paint.Align.LEFT
        if(mode=="maze") drawMaze(c) else drawShape(c)
        drawActionDock(c, density)
    }
    private fun swipeMazeTo(tx:Int,ty:Int) {
        if(tx !in 0 until n || ty !in 0 until n || won) return
        // Walk every crossed cell, so a fast finger swipe cannot jump through walls.
        var guard=0
        while((px!=tx || py!=ty) && guard++ < n*n) {
            val dx=tx-px; val dy=ty-py
            val nx=if(dx!=0) px+(if(dx>0) 1 else -1) else px
            val ny=if(dx==0 && dy!=0) py+(if(dy>0) 1 else -1) else py
            if(!canMove(nx,ny)) break
            moveTo(nx,ny)
        }
    }
    private fun drawActionDock(c:Canvas, density:Float) {
        val h=height.toFloat()
        val y=h-76f*density
        val left=16f*density
        val right=width-16f*density
        val gap=10f*density
        val buttonW=(right-left-gap*2f)/3f
        val labels= if(mode=="maze") arrayOf("↻  RESET","HINT","${if(won) "NEXT  ›" else "GOAL  ●"}")
                    else arrayOf("↻  RESET","⟳  ROTATE","${if(completed) "NEXT  ›" else "PLACE  ✦"}")
        for(i in 0..2) {
            val r=RectF(left+i*(buttonW+gap),y,left+i*(buttonW+gap)+buttonW,y+54f*density)
            p.color=when(i){0->0xffdce8fb.toInt();1->0xffffe7ae.toInt();else->0xff8b75e8.toInt()}
            c.drawRoundRect(r,18f*density,18f*density,p)
            p.color=if(i==2) 0xffffffff.toInt() else 0xff283354.toInt()
            p.textAlign=Paint.Align.CENTER
            p.textSize=14f*density
            c.drawText(labels[i],r.centerX(),r.centerY()+5f*density,p)
        }
        p.textAlign=Paint.Align.LEFT
    }
    private fun drawMaze(c:Canvas) {
        cell=min((width-40f)/n,(height-250f)/n);left=(width-cell*n)/2;top=headerTop()+12f*densitySafe()
        p.color=0xffe7f0fa.toInt();c.drawRect(left,top,left+cell*n,top+cell*n,p)
        p.color=0xff34445f.toInt();p.strokeWidth=maxOf(4f,cell*.075f);p.strokeCap=Paint.Cap.SQUARE
        c.drawLine(left,top,left,top+cell*n,p);c.drawLine(left,top+cell*n,left+cell*(n-1),top+cell*n,p);c.drawLine(left+cell*n,top,left+cell*n,top+cell*n,p);c.drawLine(left+cell,top,left+cell*n,top,p)
        for(y in 0 until n)for(x in 0 until n){if(x<n-1&&!east[y][x])c.drawLine(left+(x+1)*cell,top+y*cell,left+(x+1)*cell,top+(y+1)*cell,p);if(y<n-1&&!south[y][x])c.drawLine(left+x*cell,top+(y+1)*cell,left+(x+1)*cell,top+(y+1)*cell,p)}
        p.style=Paint.Style.FILL;p.color=0xff77d7a3.toInt();c.drawCircle(left+(n-.5f)*cell,top+(n-.5f)*cell,cell*.30f,p);p.color=0xffffc83d.toInt();c.drawCircle(left+(px+.5f)*cell,top+(py+.5f)*cell,cell*.29f,p)
        p.color=0xff263653.toInt();p.textSize=15f* densitySafe();c.drawText("${if(level<=5)"EASY" else if(level<=12)"MEDIUM" else "HARD"}  •  MOVES: $moves",20f,top+cell*n+25f*densitySafe(),p);c.drawText(if(won)if(level<20)"WELL DONE!  Tap NEXT to continue" else "AMAZING!  ALL 20 MAZES COMPLETE!" else "Trace corridors. Walls block the way!",20f,top+cell*n+48f*densitySafe(),p)
    }
    private fun densitySafe():Float = resources.displayMetrics.density.coerceAtLeast(1f)
    private fun headerTop():Float = 70f*densitySafe()
    private fun drawShape(c:Canvas) {
        p.color=0xffe9ecf8.toInt();c.drawRoundRect(RectF(width*.08f,height*.17f,width*.92f,height*.72f),34f,34f,p)
        // Picture guide helps children understand the object they are assembling.
        p.typeface=Typeface.create("sans-serif",Typeface.NORMAL);p.textAlign=Paint.Align.CENTER;p.textSize=min(width,height)*.19f
        p.color=0x44334466;c.drawText(emoji[(level-1).coerceIn(0,19)],width/2f,height*.56f,p);p.textAlign=Paint.Align.LEFT
        for(i in 0..6){drawPiece(c,i,targetX[i],targetY[i],0x667f8da8.toInt(),targetRot[i],.42f);if(!placed[i])drawPiece(c,i,pieceX[i],pieceY[i],colors[i],rotations[i],1f)}
        p.color=0xff283354.toInt();p.textSize=24f;c.drawText(titles[(level-1).coerceIn(0,19)],20f,75f,p)
        p.textSize=17f;c.drawText(hindiNames[(level-1).coerceIn(0,19)],20f,101f,p)
        c.drawText("Drag a piece to its shadow • Tap ROTATE to turn it",20f,126f,p)
        c.drawText("${placed.count{it}} / 7 pieces placed",20f,height-92f*densitySafe(),p)
        if(completed){p.color=0xff26965e.toInt();p.textSize=28f;c.drawText(if(level<20)"GREAT JOB!  ★  Tap NEXT below" else "AMAZING!  ALL 20 DONE! ⭐",width*.08f,height-88f*densitySafe(),p)}
    }
    private fun drawPiece(c:Canvas,i:Int,x:Float,y:Float,color:Int,rotation:Float,alpha:Float) {
        val s=min(width,height)*.055f*if(i==0||i==1)1f else if(i==2||i==6).72f else if(i==3||i==4).48f else .62f
        val path=Path()
        when (i % 5) {
            0 -> { path.moveTo(-s,-s); path.lineTo(s,-s); path.lineTo(0f,s); path.close() }
            1 -> { path.addRect(-s*.82f,-s*.82f,s*.82f,s*.82f,Path.Direction.CW) }
            2 -> { path.moveTo(0f,-s); path.lineTo(s*.9f,0f); path.lineTo(0f,s); path.lineTo(-s*.9f,0f); path.close() }
            3 -> { path.moveTo(-s,-s*.65f); path.lineTo(s,-s*.65f); path.lineTo(s*.65f,s*.65f); path.lineTo(-s*.65f,s*.65f); path.close() }
            else -> { path.addOval(RectF(-s,-s,s,s),Path.Direction.CW) }
        }
        p.color=color;p.alpha=(255*alpha).toInt();c.save();c.translate(x,y);c.rotate(rotation);c.drawPath(path,p);c.restore();p.alpha=255
    }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        val x=e.x; val y=e.y
        when(e.action){
            MotionEvent.ACTION_DOWN -> {
                lastTouchX=x; lastTouchY=y; dragMoved=false
                val density=resources.displayMetrics.density.coerceAtLeast(1f)
                if(y in (16f*density)..(64f*density) && x<132f*density){exit();return true}
                if(y>height-86f*density) {
                    val slot=(x/(width/3f)).toInt().coerceIn(0,2)
                    when(slot) {
                        0 -> { if(mode=="maze") makeMaze() else makeShape() }
                        1 -> { if(mode=="shape" && selected>=0 && !completed) rotations[selected]=(rotations[selected]+45f)%360f
                               else if(mode=="maze") android.widget.Toast.makeText(context,"Follow the corridors to the green goal.",android.widget.Toast.LENGTH_SHORT).show() }
                        2 -> {
                            if(mode=="maze" && won) {
                                if(level<20){level++;makeMaze()} else {android.widget.Toast.makeText(context,"All 20 mazes completed! ⭐",android.widget.Toast.LENGTH_SHORT).show();exit();return true}
                            } else if(mode=="shape" && completed) {
                                if(level<20){level++;makeShape()} else {android.widget.Toast.makeText(context,"All 20 shape levels completed! ⭐",android.widget.Toast.LENGTH_SHORT).show();exit();return true}
                            } else android.widget.Toast.makeText(context,if(mode=="maze")"Reach the green goal first!" else "Place all 7 pieces first!",android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                    invalidate();return true
                }
                if(mode=="maze") { val gx=((x-left)/cell).toInt(); val gy=((y-top)/cell).toInt(); swipeMazeTo(gx,gy) }
                else if(!completed){
                    var hit=-1
                    for(i in 0..6) if(!placed[i] && kotlin.math.hypot((x-pieceX[i]).toDouble(),(y-pieceY[i]).toDouble())<maxOf(52f,min(width,height)*.085f)){hit=i;break}
                    if(hit>=0){selected=hit;lastTouchX=x;lastTouchY=y}
                }
                invalidate();return true
            }
            MotionEvent.ACTION_MOVE -> {
                if(mode=="maze") { val gx=((x-left)/cell).toInt(); val gy=((y-top)/cell).toInt(); swipeMazeTo(gx,gy) }
                else if(selected>=0 && !completed){
                    if(kotlin.math.hypot((x-lastTouchX).toDouble(),(y-lastTouchY).toDouble())>8.0)dragMoved=true
                    pieceX[selected]=x;pieceY[selected]=y
                }
                lastTouchX=x;lastTouchY=y;invalidate();return true
            }
            MotionEvent.ACTION_UP -> {
                if(mode=="shape" && selected>=0 && dragMoved){
                    val i=selected
                    val d=kotlin.math.hypot((pieceX[i]-targetX[i]).toDouble(),(pieceY[i]-targetY[i]).toDouble())
                    val ad=abs((rotations[i]-targetRot[i]+540f)%360f-180f)
                    if(d<maxOf(42.0,width*.085) && ad<48f){pieceX[i]=targetX[i];pieceY[i]=targetY[i];rotations[i]=targetRot[i];placed[i]=true;performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM);completed=placed.all{it};if(completed)prefs.edit().putInt("shape_unlocked",maxOf(level,prefs.getInt("shape_unlocked",1))).apply()}
                    else {pieceX[i]=startX[i];pieceY[i]=startY[i]}
                    selected=-1
                }
                invalidate();return true
            }
            MotionEvent.ACTION_CANCEL -> { if(mode=="shape" && selected>=0){pieceX[selected]=startX[selected];pieceY[selected]=startY[selected];selected=-1};invalidate();return true }
        }
        return true
    }
}
