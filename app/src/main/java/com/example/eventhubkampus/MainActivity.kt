package com.example.eventhubkampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.eventhubkampus.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val acaraViewModel: AcaraViewModel by viewModels()
    private lateinit var acaraAdapter: AcaraAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Inisialisasi Adapter
        acaraAdapter = AcaraAdapter()

        // 2. Setup RecyclerView (Grid 2 Kolom)
        binding.idRecyclerview.apply {
            adapter = acaraAdapter
            layoutManager = GridLayoutManager(this@MainActivity, 2)
        }

        // 3. Setup Klik Item
        acaraAdapter.setOnItemClickListener { acaraYangDiklik ->
            val intent = Intent(this@MainActivity, DetailAcaraActivity::class.java)
            intent.putExtra(TambahEditActivity.EXTRA_ACARA, acaraYangDiklik)
            startActivity(intent)
        }

        // 4. Setup Swipe to Delete
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val acaraYangDihapus = acaraAdapter.currentList[position]

                // Panggil hapus di ViewModel
                acaraViewModel.hapusAcara(acaraYangDihapus)

                Snackbar.make(
                    binding.root,
                    "Acara dihapus!",
                    Snackbar.LENGTH_LONG
                ).apply {
                    setAction("Batal") {
                        // Perbaikan context 'this@MainActivity'
                        acaraViewModel.tambahAcara(acaraYangDihapus, this@MainActivity)
                    }
                    show()
                }
            }
        }
        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(binding.idRecyclerview)

        // 5. Mengamati Data (Observer)
        acaraViewModel.semuaAcara.observe(this) { daftarAcara ->
            if (daftarAcara.isNullOrEmpty()) {
                binding.idRecyclerview.visibility = View.GONE
                binding.idEmptyView.visibility = View.VISIBLE
            } else {
                binding.idRecyclerview.visibility = View.VISIBLE
                binding.idEmptyView.visibility = View.GONE
                // Update data ke adapter
                acaraAdapter.submitList(daftarAcara)
            }
        }

        // 6. Tombol Tambah
        binding.idFabTambah.setOnClickListener {
            val intent = Intent(this@MainActivity, TambahEditActivity::class.java)
            startActivity(intent)
        }
    }

    // --- BAGIAN PENTING YANG BARU ---
    // Fungsi ini dipanggil setiap kali kamu kembali ke halaman ini
    override fun onResume() {
        super.onResume()
        // Paksa aplikasi mengambil data terbaru dari Supabase
        acaraViewModel.muatData()
    }
}