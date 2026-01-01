package com.example.eventhubkampus

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
@Entity(tableName = "tabel_acara")
data class Acara(
    @PrimaryKey(autoGenerate = true)
    @SerialName("id")
    val id: Long? = null,

    @SerialName("namaAcara")
    val namaAcara: String,

    @SerialName("tanggal")
    val tanggal: String,

    @SerialName("lokasi")
    val lokasi: String,

    @SerialName("penyelenggara")
    val penyelenggara: String,

    @SerialName("deskripsi")
    val deskripsi: String,

    @SerialName("fotoPath")
    val fotoPath: String? = null
) : Parcelable