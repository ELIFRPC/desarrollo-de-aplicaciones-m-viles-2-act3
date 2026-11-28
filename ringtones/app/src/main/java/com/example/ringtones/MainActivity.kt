package com.example.ringtones

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false
    private var currentPosition = -1 // Para saber qué canción está sonando

    // Arreglo con los nombres que se muestran en pantalla
    private val audioNames = arrayOf(
        "black_magic_woman", "gravity_falls_cancion", "interstellar_tono_llamada",
        "legend_ofz_elda_2", "ringtone_titanic", "spiderman_8_bit",
        "stranger_things_v2", "the_avengers_2", "the_walking_dead_2", "ultra_instinct_goku"
    )

    // Arreglo con los IDs de los audios en la carpeta raw
    private val audioResIds = intArrayOf(
        R.raw.black_magic_woman, R.raw.gravity_falls_cancion, R.raw.interestellar_tono_llamada,
        R.raw.legend_ofz_elda_2, R.raw.ringtone_titanic, R.raw.spiderman_8_bit,
        R.raw.stranger_things_v2, R.raw.the_avengers_2, R.raw.the_walking_dead_2, R.raw.ultra_instinct_goku
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val listView = findViewById<ListView>(R.id.listViewRingtones)

        // Creamos el adaptador personalizado
        val adapter = object : ArrayAdapter<String>(this, R.layout.item_ringtone, R.id.tvAudioName, audioNames) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)

                val playButton = view.findViewById<ImageButton>(R.id.btnPlayItem)
                val downloadIcon = view.findViewById<ImageView>(R.id.ivDownload)

                // AHORA SON TEXTVIEW POR LOS EMOJIS
                val shareIcon = view.findViewById<View>(R.id.ivShare)
                val bluetoothIcon = view.findViewById<View>(R.id.ivBluetooth)

                // Cambiar el icono dependiendo de si esta canción está sonando o no
                if (position == currentPosition && isPlaying) {
                    playButton.setImageResource(R.drawable.pause)
                } else {
                    playButton.setImageResource(R.drawable.play)
                }

                // Evento del botón Play/Pause de cada canción
                playButton.setOnClickListener {
                    if (position == currentPosition) {
                        if (isPlaying) {
                            mediaPlayer?.pause()
                            isPlaying = false
                        } else {
                            mediaPlayer?.start()
                            isPlaying = true
                        }
                    } else {
                        reproducirAudio(position)
                    }
                    notifyDataSetChanged()
                }

                // 1. Evento del icono de descarga
                downloadIcon.setOnClickListener {
                    Toast.makeText(context, "Descargando: ${audioNames[position]}.mp3", Toast.LENGTH_SHORT).show()
                }

                // 2. Evento del icono de Compartir (Abre tu nueva pantalla)
                shareIcon.setOnClickListener {
                    val intent = Intent(context, CompartirActivity::class.java)
                    intent.putExtra("NOMBRE_AUDIO", audioNames[position])
                    context.startActivity(intent)
                }

                // 3. Evento del icono de Bluetooth (Abre menú nativo)
                bluetoothIcon.setOnClickListener {
                    val uri = Uri.parse("android.resource://$packageName/${audioResIds[position]}")
                    val bluetoothIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "audio/mp3"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        setPackage("com.android.bluetooth")
                    }
                    try {
                        context.startActivity(bluetoothIntent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Bluetooth no disponible", Toast.LENGTH_SHORT).show()
                    }
                }

                return view
            }
        }
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            reproducirAudio(position)
            adapter.notifyDataSetChanged()
        }
    }

    private fun reproducirAudio(position: Int) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(this, audioResIds[position])
            mediaPlayer?.start()
            isPlaying = true
            currentPosition = position

            Toast.makeText(this, "Reproduciendo: ${audioNames[position]}", Toast.LENGTH_SHORT).show()

            mediaPlayer?.setOnCompletionListener {
                isPlaying = false
                currentPosition = -1
                (findViewById<ListView>(R.id.listViewRingtones).adapter as ArrayAdapter<*>).notifyDataSetChanged()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error al reproducir", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}