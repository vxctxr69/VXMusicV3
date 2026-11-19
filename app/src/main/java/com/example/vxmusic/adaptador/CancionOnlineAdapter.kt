package com.example.vxmusic.adaptador

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vxmusic.R
import com.example.vxmusic.modelo.CancionOnline
import com.bumptech.glide.Glide


class CancionOnlineAdapter(
    private val canciones: List<CancionOnline>,
    private val onCancionClick: (CancionOnline) -> Unit,
    private val onFavoritoClick: (CancionOnline) -> Unit
) : RecyclerView.Adapter<CancionOnlineAdapter.CancionViewHolder>() {

    class CancionViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imgPortada: ImageView =
            itemView.findViewById(R.id.imgPortada)

        val txtNombre: TextView =
            itemView.findViewById(R.id.txtNombreCancion)

        val txtArtista: TextView =
            itemView.findViewById(R.id.txtArtista)

        val btnFavorito: ImageButton =
            itemView.findViewById(R.id.btnFavorito)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CancionViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.fila_cancion_online, parent, false)

        return CancionViewHolder(vista)
    }

    override fun onBindViewHolder(holder: CancionViewHolder, position: Int) {
        val cancion = canciones[position]

        holder.txtNombre.text = cancion.trackName ?: "Sin título"
        holder.txtArtista.text = cancion.artistName ?: "Artista desconocido"

        Glide.with(holder.itemView.context)
            .load(cancion.artworkUrl100)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .into(holder.imgPortada)

        // Mostrar el estado actual del favorito
        holder.btnFavorito.setImageResource(
            if (cancion.favorito) {
                android.R.drawable.btn_star_big_on
            } else {
                android.R.drawable.btn_star_big_off
            }
        )

        // Pulsar la canción abre su detalle
        holder.itemView.setOnClickListener {
            onCancionClick(cancion)
        }

        // Pulsar la estrella gestiona el favorito
        holder.btnFavorito.setOnClickListener {
            onFavoritoClick(cancion)
        }
    }

    override fun getItemCount(): Int {
        return canciones.size
    }
}

