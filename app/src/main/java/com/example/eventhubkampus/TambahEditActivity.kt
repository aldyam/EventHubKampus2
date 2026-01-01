package com.example.eventhubkampus

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.eventhubkampus.databinding.ActivityTambahEditBinding
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

class TambahEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahEditBinding
    private val acaraViewModel: AcaraViewModel by viewModels()
    private var acaraEdit: Acara? = null
    private var pathFotoTerpilih: String? = null

    private val peluncurGaleri = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            pathFotoTerpilih = simpanGambarKeInternal(it)
            Glide.with(this)
                .load(pathFotoTerpilih)
                .into(binding.idImgPreview)
            binding.idImgPreview.visibility = View.VISIBLE
            binding.imagePreviewCard.visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cekModeEdit()

        // --- OBSERVER SUKSES ---
        acaraViewModel.isSuccess.observe(this) { sukses ->
            if (sukses) {
                finish() // Tutup halaman jika berhasil simpan
            } else {
                binding.idButtonSimpan.isEnabled = true
                binding.idButtonSimpan.text = "Simpan Acara"
            }
        }

        binding.idBtnPilihGambar.setOnClickListener {
            peluncurGaleri.launch("image/*")
        }

        binding.idEditTanggal.setOnClickListener {
            tampilkanDatePicker()
        }

        binding.idButtonSimpan.setOnClickListener {
            simpanAtauUpdateAcara()
        }
    }

    private fun tampilkanDatePicker() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                calendar.set(selectedYear, selectedMonth, selectedDay)
                val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                binding.idEditTanggal.setText(dateFormat.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun simpanGambarKeInternal(uri: Uri): String? {
        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val namaFile = "acara_${System.currentTimeMillis()}.jpg"
            val file = File(filesDir, namaFile)
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            return file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun cekModeEdit() {
        if (intent.hasExtra(EXTRA_ACARA)) {
            acaraEdit = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(EXTRA_ACARA, Acara::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(EXTRA_ACARA)
            }
        }

        if (acaraEdit != null) {
            supportActionBar?.title = "Edit Acara"
            binding.idButtonSimpan.text = "Update Acara"
            binding.idEditNama.setText(acaraEdit?.namaAcara)
            binding.idEditTanggal.setText(acaraEdit?.tanggal)
            binding.idEditLokasi.setText(acaraEdit?.lokasi)
            binding.idEditPenyelenggara.setText(acaraEdit?.penyelenggara)
            binding.idEditDeskripsi.setText(acaraEdit?.deskripsi)

            // Mengambil foto lama jika ada
            pathFotoTerpilih = acaraEdit?.fotoPath
            if (!pathFotoTerpilih.isNullOrEmpty()) {
                // PERBAIKAN DI SINI:
                Glide.with(this).load(pathFotoTerpilih).into(binding.idImgPreview)
                binding.idImgPreview.visibility = View.VISIBLE
                binding.imagePreviewCard.visibility = View.VISIBLE
            }
        }
    }

    private fun simpanAtauUpdateAcara() {
        val nama = binding.idEditNama.text.toString()
        val tanggal = binding.idEditTanggal.text.toString()
        val lokasi = binding.idEditLokasi.text.toString()

        if (nama.isEmpty() || tanggal.isEmpty() || lokasi.isEmpty()) {
            Toast.makeText(this, "Nama, Tanggal, dan Lokasi wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        binding.idButtonSimpan.isEnabled = false
        binding.idButtonSimpan.text = "Sedang Menyimpan..."

        if (acaraEdit == null) {
            val acaraBaru = Acara(
                namaAcara = nama,
                tanggal = tanggal,
                lokasi = lokasi,
                penyelenggara = binding.idEditPenyelenggara.text.toString(),
                deskripsi = binding.idEditDeskripsi.text.toString(),
                fotoPath = pathFotoTerpilih
            )
            acaraViewModel.tambahAcara(acaraBaru, this)
        } else {
            val acaraUpdate = Acara(
                id = acaraEdit!!.id,
                namaAcara = nama,
                tanggal = tanggal,
                lokasi = lokasi,
                penyelenggara = binding.idEditPenyelenggara.text.toString(),
                deskripsi = binding.idEditDeskripsi.text.toString(),
                fotoPath = pathFotoTerpilih
            )
            acaraViewModel.perbaruiAcara(acaraUpdate, this)
        }
    }

    companion object {
        const val EXTRA_ACARA = "extra_acara"
    }
}