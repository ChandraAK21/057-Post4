package com.chandra.a057_post4

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import com.chandra.a057_post4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: DatabaseWarga
    private lateinit var dao: WargaDao
    private lateinit var executor: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        executor = AppExecutor()
        db = DatabaseWarga.getDatabase(this)
        dao = db.wargaDao()

        val rg = binding.rgJenisKelamin
        val spinner = binding.spStatus

        dao.getAllWarga().observe(this, Observer { list ->
            if (list.isEmpty()) {
                binding.tvListWarga.text = "Belum ada data warga yang tersimpan."
            } else {
                val builder = StringBuilder()
                list.forEachIndexed { index, warga ->
                    builder.append("${index + 1}.")
                    builder.append(" ${warga.nama}")
                    builder.append("(${warga.jenisKelamin}) - ")
                    builder.append("${warga.statusPernikahan}\n")
                    builder.append("NIK: ${warga.nik}\n")
                    builder.append("Alamat: ${warga.rt}/${warga.rw}, ")
                    builder.append("${warga.kabupaten}, ")
                    builder.append("${warga.kecamatan}, ")
                    builder.append("${warga.desa}\n\n")

                }
                binding.tvListWarga.text = builder.toString()
            }
        })

        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNamaLengkap.text.toString()
            val nik = binding.etNIK.text.toString()
            val kab = binding.etKabupaten.text.toString()
            val kec = binding.etKecamatan.text.toString()
            val desa = binding.etDesa.text.toString()
            val rt = binding.etRT.text.toString()
            val rw = binding.etRW.text.toString()
            val jenisKelamin =
                if (rg.checkedRadioButtonId == binding.rbLaki.id) "Laki-Laki" else "Perempuan"
            val status = spinner.selectedItem.toString()

            if (nama.isBlank() || nik.isBlank()) {
                Toast.makeText(this, "Nama dan NIK wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val wargaBaru = Warga(
                nama = nama,
                nik = nik,
                kabupaten = kab,
                kecamatan = kec,
                desa = desa,
                rt = rt,
                rw = rw,
                jenisKelamin = jenisKelamin,
                statusPernikahan = status
            )

            executor.diskIO.execute {
                dao.insert(wargaBaru)
            }

            Toast.makeText(this, "Data warga berhasil disimpan", Toast.LENGTH_SHORT).show()
            resetForm()
        }

        binding.btnReset.setOnClickListener {
            resetForm()
            executor.diskIO.execute {
                dao.deleteAll()
            }
            Toast.makeText(this, "Semua data warga telah dihapus", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetForm() {
        binding.etNamaLengkap.text.clear()
        binding.etNIK.text.clear()
        binding.etKabupaten.text.clear()
        binding.etKecamatan.text.clear()
        binding.etDesa.text.clear()
        binding.etRT.text.clear()
        binding.etRW.text.clear()
        binding.rgJenisKelamin.clearCheck()
        binding.spStatus.setSelection(0)
    }
}