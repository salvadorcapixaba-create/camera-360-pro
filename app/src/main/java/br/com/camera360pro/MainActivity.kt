package br.com.camera360pro

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.jiangdg.ausbc.base.CameraActivity
import com.jiangdg.ausbc.callback.ICamera
import com.jiangdg.ausbc.callback.ICameraStateCallBack
import com.jiangdg.ausbc.widget.AspectRatioTextureView
import com.jiangdg.ausbc.widget.IAspectRatio

class MainActivity : CameraActivity() {
 private lateinit var root: LinearLayout
 private lateinit var previewContainer: FrameLayout
 private lateinit var usbPreview: AspectRatioTextureView
 private lateinit var wifiPlayerView: PlayerView
 private lateinit var status: TextView
 private lateinit var rtspInput: EditText
 private var player: ExoPlayer? = null

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  buildInterface()
 }

 private fun buildInterface() {
  root = LinearLayout(this).apply {
   orientation = LinearLayout.VERTICAL
   setBackgroundColor(Color.rgb(8, 11, 10))
   setPadding(16, 12, 16, 12)
  }
  root.addView(TextView(this).apply {
   text = "◉  CAMERA 360 PRO"; textSize = 20f; setTextColor(Color.WHITE)
   gravity = Gravity.CENTER_VERTICAL; setPadding(4, 8, 4, 12)
  }, LinearLayout.LayoutParams(-1, 52))

  previewContainer = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
  usbPreview = AspectRatioTextureView(this)
  wifiPlayerView = PlayerView(this).apply { useController = true; visibility = View.GONE }
  previewContainer.addView(usbPreview, FrameLayout.LayoutParams(-1, -1))
  previewContainer.addView(wifiPlayerView, FrameLayout.LayoutParams(-1, -1))
  root.addView(previewContainer, LinearLayout.LayoutParams(-1, 0, 1f))

  status = TextView(this).apply {
   text = "USB: conecte uma câmera UVC/OTG"; textSize = 13f
   setTextColor(Color.LTGRAY); setPadding(4, 10, 4, 10)
  }
  root.addView(status)
  val modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
  modes.addView(actionButton("USB / OTG") { useUsb() }, LinearLayout.LayoutParams(0, 48, 1f))
  modes.addView(actionButton("Wi-Fi / RTSP") { showWifiInput() }, LinearLayout.LayoutParams(0, 48, 1f))
  root.addView(modes)
  rtspInput = EditText(this).apply {
   hint = "rtsp://IP:554/caminho"; setHintTextColor(Color.GRAY)
   setTextColor(Color.WHITE); setSingleLine(true); visibility = View.GONE
  }
  root.addView(rtspInput, LinearLayout.LayoutParams(-1, 52))
  root.addView(actionButton("CONECTAR STREAM WI-FI") { connectWifi() }, LinearLayout.LayoutParams(-1, 48))
  root.addView(actionButton("PARAR VÍDEO") { stopWifi() }, LinearLayout.LayoutParams(-1, 44))
  setContentView(root)
 }

 private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
  text = label; isAllCaps = false; setTextColor(Color.WHITE)
  setBackgroundColor(Color.rgb(0, 150, 70)); setOnClickListener { action() }
 }

 private fun useUsb() {
  player?.release(); player = null
  wifiPlayerView.visibility = View.GONE; usbPreview.visibility = View.VISIBLE
  status.text = "USB: aguardando câmera UVC e autorização do Android"
  Toast.makeText(this, "Conecte a câmera USB/OTG ao aparelho", Toast.LENGTH_LONG).show()
 }

 private fun showWifiInput() {
  usbPreview.visibility = View.GONE; wifiPlayerView.visibility = View.VISIBLE
  rtspInput.visibility = View.VISIBLE
  status.text = "Wi-Fi: informe o endereço RTSP da câmera"
 }

 private fun connectWifi() {
  val address = rtspInput.text.toString().trim()
  if (!address.startsWith("rtsp://") && !address.startsWith("rtsps://")) {
   rtspInput.error = "Informe um endereço RTSP válido"; return
  }
  player?.release()
  player = ExoPlayer.Builder(this).build().also { exo ->
   wifiPlayerView.player = exo
   exo.setMediaItem(MediaItem.fromUri(Uri.parse(address)))
   exo.addListener(object : Player.Listener {
    override fun onPlaybackStateChanged(playbackState: Int) {
     status.text = when (playbackState) {
      Player.STATE_BUFFERING -> "Wi-Fi: conectando ao stream…"
      Player.STATE_READY -> "Wi-Fi: vídeo ao vivo"
      Player.STATE_ENDED -> "Wi-Fi: transmissão encerrada"
      else -> "Wi-Fi: aguardando transmissão"
     }
    }
    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
     status.text = "Falha no stream: " + error.errorCodeName
     Toast.makeText(this@MainActivity, "Não foi possível abrir o RTSP. Confira IP, caminho e rede.", Toast.LENGTH_LONG).show()
    }
   })
   exo.prepare(); exo.playWhenReady = true
  }
 }

 private fun stopWifi() {
  player?.stop(); player?.release(); player = null
  wifiPlayerView.player = null; status.text = "Vídeo parado"
 }

 override fun getRootView(inflater: android.view.LayoutInflater, container: ViewGroup?): View = root
 override fun getCameraView(): IAspectRatio = usbPreview
 override fun getCameraViewContainer(): ViewGroup = previewContainer
 override fun getGravity(): Int = Gravity.TOP

 override fun onCameraState(self: ICamera, code: ICameraStateCallBack.State, msg: String?) {
  runOnUiThread {
   status.text = when (code) {
    ICameraStateCallBack.State.OPENED -> "USB: câmera conectada — visualização ativa"
    ICameraStateCallBack.State.CLOSED -> "USB: câmera desconectada"
    ICameraStateCallBack.State.ERROR -> "USB: erro ao abrir câmera" + (msg?.let { ": " + it } ?: "")
   }
  }
 }

 override fun onDestroy() {
  player?.release(); player = null
  super.onDestroy()
 }
}
